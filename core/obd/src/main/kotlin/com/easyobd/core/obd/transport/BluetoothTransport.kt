package com.easyobd.core.obd.transport

import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothSocket
import com.easyobd.model.Transport
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.InputStream
import java.io.OutputStream
import java.util.UUID

/**
 * Bluetooth SPP transport for ELM327 adapters.
 *
 * Uses the standard SPP UUID for ELM327 devices.
 * connect() is blocking (BluetoothSocket.connect is a blocking call),
 * so it runs on [Dispatchers.IO].
 */
class BluetoothTransport(
    private val deviceAddress: String
) : ElmTransport {

    private var socket: BluetoothSocket? = null
    private var _inputStream: InputStream? = null
    private var _outputStream: OutputStream? = null

    override var isConnected: Boolean = false
        private set

    override val inputStream: InputStream?
        get() = if (isConnected) _inputStream else null

    override val outputStream: OutputStream?
        get() = if (isConnected) _outputStream else null

    override suspend fun connect(): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val adapter = BluetoothAdapter.getDefaultAdapter()
                ?: return@withContext Result.failure(Exception("Bluetooth not available"))

            val device: BluetoothDevice = try {
                adapter.getRemoteDevice(deviceAddress)
            } catch (e: IllegalArgumentException) {
                return@withContext Result.failure(
                    Exception("Invalid Bluetooth address: $deviceAddress")
                )
            }

            // Standard SPP UUID for ELM327 devices
            val uuid = UUID.fromString(ELM327_SPP_UUID)

            socket = device.createRfcommSocketToServiceRecord(uuid)
            socket?.connect()

            _inputStream = socket?.inputStream
            _outputStream = socket?.outputStream
            isConnected = true

            Result.success(Unit)
        } catch (e: Exception) {
            isConnected = false
            socket?.close()
            socket = null
            Result.failure(e)
        }
    }

    override fun disconnect() {
        isConnected = false
        try { _inputStream?.close() } catch (_: Exception) {}
        try { _outputStream?.close() } catch (_: Exception) {}
        try { socket?.close() } catch (_: Exception) {}
        _inputStream = null
        _outputStream = null
        socket = null
    }

    companion object {
        /** Standard Serial Port Profile UUID for ELM327 Bluetooth adapters. */
        const val ELM327_SPP_UUID = "00001101-0000-1000-8000-00805F9B34FB"
    }
}
