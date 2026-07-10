package com.easyobd.core.obd.transport

import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothGatt
import android.bluetooth.BluetoothGattCallback
import android.bluetooth.BluetoothGattCharacteristic
import android.bluetooth.BluetoothGattDescriptor
import android.bluetooth.BluetoothProfile
import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import java.io.InputStream
import java.io.OutputStream
import java.io.PipedInputStream
import java.io.PipedOutputStream
import java.util.UUID
import kotlin.coroutines.resume

/**
 * BLE GATT transport for ELM327 adapters like the Veepeak OBDCheck BLE.
 *
 * ELM327 BLE adapters expose a Nordic UART Service (NUS) with two characteristics:
 * - TX (write): app writes AT/OBD commands here
 * - RX (notify): adapter sends responses here
 *
 * Since [ElmTransport] exposes raw [InputStream]/[OutputStream], this class
 * bridges GATT ↔ piped streams so [Elm327CommandEngine] works unchanged.
 */
class BleTransport(
    private val deviceAddress: String,
    private val context: Context
) : ElmTransport {

    private var gatt: BluetoothGatt? = null
    private var txCharacteristic: BluetoothGattCharacteristic? = null

    // Piped streams bridge: GATT notifications → pipedOut → pipedIn → engine reads
    private var pipedIn: PipedInputStream? = null
    private var pipedOut: PipedOutputStream? = null

    // Custom OutputStream that sends bytes to the BLE TX characteristic
    private var gattOutputStream: GattOutputStream? = null

    override var isConnected: Boolean = false
        private set

    override val inputStream: InputStream?
        get() = if (isConnected) pipedIn else null

    override val outputStream: OutputStream?
        get() = if (isConnected) gattOutputStream else null

    override suspend fun connect(): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val adapter = BluetoothAdapter.getDefaultAdapter()
                ?: return@withContext Result.failure(Exception("Bluetooth not available"))

            val device: BluetoothDevice = try {
                adapter.getRemoteDevice(deviceAddress)
            } catch (e: IllegalArgumentException) {
                return@withContext Result.failure(Exception("Invalid Bluetooth address: $deviceAddress"))
            }

            // Set up piped streams before connecting — GATT notifications may arrive immediately
            val pOut = PipedOutputStream()
            val pIn = PipedInputStream(pOut, 4096)
            pipedOut = pOut
            pipedIn = pIn

            // Connect GATT, discover services, enable notifications — all in one coroutine bridge
            val result = connectGattAndSetup(device, pOut)

            result.getOrElse {
                pipedIn = null
                pipedOut = null
                return@withContext result
            }

            gattOutputStream = GattOutputStream()
            isConnected = true
            Result.success(Unit)
        } catch (e: Exception) {
            cleanup()
            Result.failure(e)
        }
    }

    override fun disconnect() {
        cleanup()
    }

    // ── Internal ──

    /**
     * Single coroutine bridge for the entire BLE setup sequence:
     * connectGatt → discoverServices → find NUS → enable notifications.
     */
    private suspend fun connectGattAndSetup(
        device: BluetoothDevice,
        rxOutputStream: PipedOutputStream
    ): Result<Unit> = suspendCancellableCoroutine { cont ->
        var notificationsEnabled = false

        val callback = object : BluetoothGattCallback() {

            override fun onConnectionStateChange(gatt: BluetoothGatt, status: Int, newState: Int) {
                if (status != BluetoothGatt.GATT_SUCCESS) {
                    cont.resume(Result.failure(Exception("GATT error: status=$status")))
                    return
                }
                when (newState) {
                    BluetoothProfile.STATE_CONNECTED -> gatt.discoverServices()
                    BluetoothProfile.STATE_DISCONNECTED -> {
                        if (!cont.isCompleted) {
                            cont.resume(Result.failure(Exception("BLE disconnected during setup")))
                        }
                    }
                }
            }

            override fun onServicesDiscovered(gatt: BluetoothGatt, status: Int) {
                if (status != BluetoothGatt.GATT_SUCCESS) {
                    cont.resume(Result.failure(Exception("Service discovery failed")))
                    return
                }

                val service = gatt.getService(NUS_SERVICE_UUID)
                if (service == null) {
                    cont.resume(Result.failure(Exception("Nordic UART Service not found on adapter")))
                    return
                }

                val rx = service.getCharacteristic(RX_CHAR_UUID)
                val tx = service.getCharacteristic(TX_CHAR_UUID)
                if (rx == null || tx == null) {
                    cont.resume(Result.failure(Exception("NUS RX/TX characteristics not found")))
                    return
                }

                txCharacteristic = tx
                tx.writeType = BluetoothGattCharacteristic.WRITE_TYPE_NO_RESPONSE

                // Enable notifications on RX characteristic
                gatt.setCharacteristicNotification(rx, true)
                val descriptor = rx.getDescriptor(CLIENT_CHAR_CONFIG_UUID)
                if (descriptor == null) {
                    cont.resume(Result.failure(Exception("CCC descriptor not found on RX characteristic")))
                    return
                }
                descriptor.value = BluetoothGattDescriptor.ENABLE_NOTIFICATION_VALUE
                val writeOk = gatt.writeDescriptor(descriptor)
                if (!writeOk) {
                    cont.resume(Result.failure(Exception("Failed to write CCC descriptor")))
                }
                // Wait for onDescriptorWrite callback
            }

            override fun onDescriptorWrite(
                gatt: BluetoothGatt,
                descriptor: BluetoothGattDescriptor,
                status: Int
            ) {
                if (status == BluetoothGatt.GATT_SUCCESS && !notificationsEnabled) {
                    notificationsEnabled = true
                    cont.resume(Result.success(Unit))
                } else if (status != BluetoothGatt.GATT_SUCCESS && !notificationsEnabled) {
                    cont.resume(Result.failure(Exception("Failed to enable notifications: status=$status")))
                }
            }

            override fun onCharacteristicChanged(
                gatt: BluetoothGatt,
                characteristic: BluetoothGattCharacteristic
            ) {
                // Feed incoming BLE data into the piped stream
                characteristic.value?.let { data ->
                    try {
                        rxOutputStream.write(data)
                        rxOutputStream.flush()
                    } catch (_: Exception) {
                        // Reader closed — app is disconnecting
                    }
                }
            }
        }

        val g = device.connectGatt(context, false, callback)
        this@BleTransport.gatt = g

        cont.invokeOnCancellation {
            g.disconnect()
            g.close()
        }
    }

    private fun cleanup() {
        isConnected = false
        try { pipedIn?.close() } catch (_: Exception) {}
        try { pipedOut?.close() } catch (_: Exception) {}
        try { gatt?.disconnect() } catch (_: Exception) {}
        try { gatt?.close() } catch (_: Exception) {}
        pipedIn = null
        pipedOut = null
        gattOutputStream = null
        txCharacteristic = null
        gatt = null
    }

    // ── OutputStream that writes to BLE TX characteristic ──

    private inner class GattOutputStream : OutputStream() {
        override fun write(b: Int) {
            write(byteArrayOf(b.toByte()))
        }

        override fun write(bytes: ByteArray, off: Int, len: Int) {
            val g = gatt ?: return
            val tx = txCharacteristic ?: return
            val chunk = if (off == 0 && len == bytes.size) bytes else bytes.copyOfRange(off, off + len)

            // BLE MTU is typically 20 bytes; split if needed
            var offset = 0
            while (offset < chunk.size) {
                val end = minOf(offset + MAX_BLE_WRITE, chunk.size)
                tx.value = chunk.copyOfRange(offset, end)
                g.writeCharacteristic(tx)
                offset = end
            }
        }

        override fun flush() {
            // BLE writes are fire-and-forget (WRITE_TYPE_NO_RESPONSE)
        }

        override fun close() {
            // No BLE-level close needed; transport cleanup handles it
        }
    }

    companion object {
        /** Nordic UART Service — standard for ELM327 BLE adapters including Veepeak OBDCheck BLE. */
        private val NUS_SERVICE_UUID: UUID =
            UUID.fromString("6E400001-B5A3-F393-E0A9-E50E24DCCA9E")

        /** TX characteristic — app writes AT/OBD commands here. */
        private val TX_CHAR_UUID: UUID =
            UUID.fromString("6E400002-B5A3-F393-E0A9-E50E24DCCA9E")

        /** RX characteristic — adapter sends responses here (notifications). */
        private val RX_CHAR_UUID: UUID =
            UUID.fromString("6E400003-B5A3-F393-E0A9-E50E24DCCA9E")

        /** Standard Client Characteristic Configuration descriptor. */
        private val CLIENT_CHAR_CONFIG_UUID: UUID =
            UUID.fromString("00002902-0000-1000-8000-00805F9B34FB")

        /** Max bytes per BLE write (conservative; actual MTU negotiated later). */
        private const val MAX_BLE_WRITE = 20
    }
}
