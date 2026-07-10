package com.easyobd.core.obd

import android.content.Context
import com.easyobd.core.obd.transport.ElmTransport
import com.easyobd.model.AdapterConfig
import com.easyobd.model.ConnectionInfo
import com.easyobd.model.ConnectionState
import com.easyobd.model.Dtc
import com.easyobd.model.FreezeFrame
import com.easyobd.model.Pid
import com.easyobd.model.Reading
import com.easyobd.model.Transport
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.time.Duration

/**
 * ELM327-backed [VehicleDataSource] implementation.
 *
 * Serializes all adapter communication through a [Elm327CommandEngine].
 * Supports Bluetooth SPP and WiFi transports.
 */
class Elm327DataSource(
    private val transportFactory: (AdapterConfig, Context) -> ElmTransport,
    private val context: Context
) : VehicleDataSource {

    private val _connectionState = MutableStateFlow<ConnectionState>(ConnectionState.Disconnected)
    override val connectionState: StateFlow<ConnectionState> = _connectionState.asStateFlow()

    private var engine: Elm327CommandEngine? = null
    private var transport: ElmTransport? = null
    private var pollingJob: Job? = null
    private var currentConfig: AdapterConfig? = null

    override suspend fun connect(config: AdapterConfig): Result<ConnectionInfo> {
        _connectionState.value = ConnectionState.Connecting

        return try {
            val t = transportFactory(config, context)
            transport = t

            t.connect().getOrThrow()
            currentConfig = config

            // Open engine I/O and run handshake
            val eng = Elm327CommandEngine(t)
            engine = eng
            eng.open()

            for (cmd in Elm327CommandEngine.HANDSHAKE_SEQUENCE) {
                eng.execute(cmd)
            }

            // Build connection info
            val info = ConnectionInfo(
                vin = "UNKNOWN",      // VIN requires Mode 09 PID 02 — deferred
                protocol = "Auto-detect", // ATDPN would give this — deferred
                supportedPids = Pid.entries.toSet()
            )

            _connectionState.value = ConnectionState.Connected(info)
            Result.success(info)
        } catch (e: Exception) {
            _connectionState.value = ConnectionState.Error(e.message ?: "Connection failed")
            transport?.disconnect()
            transport = null
            engine = null
            Result.failure(e)
        }
    }

    override suspend fun supportedPids(): Set<Pid> {
        val state = _connectionState.value
        if (state is ConnectionState.Connected) {
            return state.info.supportedPids
        }
        return emptySet()
    }

    override fun readings(
        channels: Set<Pid>,
        intervalHint: Duration
    ): Flow<Reading> = flow {
        val eng = engine ?: throw Elm327Exception("Not connected")
        val sessionId = 0L // caller sets this once persisted

        coroutineScope {
            pollingJob = launch {
                while (isActive && _connectionState.value is ConnectionState.Connected) {
                    for (pid in channels) {
                        if (!isActive) break
                        try {
                            val request = Elm327CommandEngine.mode01Request(pid)
                            val responseLines = eng.execute(request)
                            val value = Elm327CommandEngine.parseMode01Response(pid, responseLines)

                            if (value != null) {
                                emit(
                                    Reading(
                                        id = 0,
                                        sessionId = sessionId,
                                        tsMillis = System.currentTimeMillis(),
                                        pid = pid,
                                        value = value,
                                        rawHex = responseLines.firstOrNull()
                                    )
                                )
                            }
                        } catch (e: Elm327Exception) {
                            // Skip individual PID failures (NO DATA, etc.)
                            // Continue polling other channels
                        } catch (e: CancellationException) {
                            throw e
                        } catch (e: Exception) {
                            _connectionState.value = ConnectionState.Error(
                                e.message ?: "Polling error"
                            )
                            return@launch
                        }

                        delay(intervalHint.inWholeMilliseconds / channels.size.coerceAtLeast(1))
                    }
                }
            }

            // Block until cancelled externally or error
            try {
                awaitCancellation()
            } finally {
                pollingJob?.cancel()
            }
        }
    }

    override suspend fun readDtcs(): List<Dtc> {
        val eng = engine ?: return emptyList()
        return try {
            val lines = eng.execute("03") // Mode 03: request DTCs
            parseDtcResponse(lines)
        } catch (e: Exception) {
            emptyList()
        }
    }

    override suspend fun readFreezeFrame(): List<FreezeFrame> {
        // Mode 02 is freeze frame data — same format as Mode 01
        // For Phase 1, return empty. Phase 2+ can implement.
        return emptyList()
    }

    override fun disconnect() {
        pollingJob?.cancel()
        pollingJob = null

        try {
            engine?.close()
        } catch (_: Exception) { }

        transport?.disconnect()
        transport = null
        engine = null
        currentConfig = null
        _connectionState.value = ConnectionState.Disconnected
    }

    // ── DTC response parser ──

    /**
     * Parse a Mode 03 response into DTC objects.
     * Response format: `43 <A><B> <C><D> ...` where each pair is a DTC.
     */
    private fun parseDtcResponse(lines: List<String>): List<Dtc> {
        val dtcs = mutableListOf<Dtc>()
        for (line in lines) {
            val parts = line.trim().split("\\s+".toRegex())
            if (parts.isEmpty() || !parts[0].startsWith("43")) continue

            for (i in 1 until parts.size step 2) {
                if (i + 1 >= parts.size) break
                val code = decodeDtc(parts[i].toInt(16), parts[i + 1].toInt(16))
                dtcs.add(Dtc(id = 0, sessionId = 0, code = code, description = "", status = com.easyobd.model.DtcStatus.STORED))
            }
        }
        return dtcs
    }

    private fun decodeDtc(byteA: Int, byteB: Int): String {
        val type = when ((byteA shr 6) and 0x03) {
            0 -> "P" // Powertrain
            1 -> "C" // Chassis
            2 -> "B" // Body
            3 -> "U" // Network
            else -> "P"
        }
        val digit1 = ((byteA shr 4) and 0x03).toString()
        val digit2 = (byteA and 0x0F).toString(16).uppercase()
        val digit3 = ((byteB shr 4) and 0x0F).toString(16).uppercase()
        val digit4 = (byteB and 0x0F).toString(16).uppercase()
        return "$type$digit1$digit2$digit3$digit4"
    }
}

/** Suspends until cancelled. Used to keep a coroutineScope alive. */
private suspend fun awaitCancellation() {
    try {
        kotlinx.coroutines.delay(Long.MAX_VALUE)
    } catch (_: CancellationException) { }
}
