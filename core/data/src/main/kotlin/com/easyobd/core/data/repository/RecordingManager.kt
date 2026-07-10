package com.easyobd.core.data.repository

import android.content.Context
import android.content.Intent
import android.util.Log
import com.easyobd.core.database.entity.ReadingEntity
import com.easyobd.core.obd.VehicleDataSource
import com.easyobd.model.AdapterConfig
import com.easyobd.model.AppLogger
import com.easyobd.model.ConnectionState
import com.easyobd.model.Pid
import com.easyobd.model.Reading
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.util.concurrent.atomic.AtomicLong
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds

/**
 * Orchestrates the full recording lifecycle: connect → record → persist → stop.
 *
 * Owns the connection state machine, coordinates between [VehicleDataSource]
 * and [RecordingRepository], and exposes UI-observable [RecordingManager.State].
 */
@Singleton
class RecordingManager @Inject constructor(
    private val dataSource: VehicleDataSource,
    private val recordingRepository: RecordingRepository,
    @ApplicationContext private val appContext: Context,
    private val logger: AppLogger
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var recordJob: Job? = null

    private val _state = MutableStateFlow(State())
    val state: StateFlow<State> = _state.asStateFlow()

    /**
     * Connect to an adapter. Non-blocking — updates [state] as phases progress.
     * Does NOT start recording. Call [startRecording] after successful connection.
     */
    fun connect(config: AdapterConfig) {
        Log.d("EasyOBD", "connect called, phase=${_state.value.phase}")
        if (_state.value.phase != Phase.IDLE) {
            Log.d("EasyOBD", "connect ignored - not IDLE")
            return
        }

        logger.log("CONNECT", "Attempting ${config.transport} to ${config.address}")
        _state.value = _state.value.copy(phase = Phase.CONNECTING)

        scope.launch {
            val result = dataSource.connect(config)
            if (result.isSuccess) {
                val info = result.getOrNull()
                logger.log("CONNECT", "OK — protocol=${info?.protocol}")
                _state.value = _state.value.copy(
                    phase = Phase.CONNECTED,
                    connectionInfo = info
                )
            } else {
                val err = result.exceptionOrNull()?.message ?: "unknown"
                logger.log("CONNECT", "FAIL — $err")
                _state.value = _state.value.copy(
                    phase = Phase.ERROR,
                    errorMessage = err
                )
            }
        }
    }

    /**
     * Start recording from the currently connected data source.
     * Creates a session row and begins polling + persisting.
     */
    fun startRecording(vehicleId: Long, channels: Set<Pid>, intervalHint: Duration) {
        if (_state.value.phase != Phase.CONNECTED) return

        logger.log("RECORD", "Start — vehicleId=$vehicleId channels=${channels.map { it.name }}")
        _state.value = _state.value.copy(phase = Phase.RECORDING)

        // Start foreground service so recording survives backgrounding
        val serviceIntent = Intent().setClassName(appContext, RECORD_SERVICE_CLASS)
        appContext.startForegroundService(serviceIntent)

        recordJob = scope.launch {
            try {
                val sessionId = recordingRepository.startSession(vehicleId, channels.toList())
                _state.value = _state.value.copy(sessionId = sessionId, sampleCount = 0L)
                val startTime = System.currentTimeMillis()

                dataSource.readings(channels, intervalHint).collect { reading ->
                    _state.value = _state.value.copy(
                        sampleCount = _state.value.sampleCount + 1,
                        elapsedMs = System.currentTimeMillis() - startTime
                    )

                    recordingRepository.buffer(
                        ReadingEntity(
                            sessionId = sessionId,
                            tsMillis = reading.tsMillis,
                            pid = reading.pid.name,
                            value = reading.value,
                            rawHex = reading.rawHex
                        )
                    )
                }
            } catch (e: CancellationException) {
                // Normal stop — don't set error
            } catch (e: Exception) {
                logger.log("RECORD", "ERROR — ${e.message}")
                _state.value = _state.value.copy(
                    phase = Phase.ERROR,
                    errorMessage = e.message
                )
            }
        }
    }

    /** Stop recording. Flushes remaining buffer and finalizes the session. */
    fun stopRecording() {
        logger.log("RECORD", "Stop — sessionId=${_state.value.sessionId} samples=${_state.value.sampleCount}")
        recordJob?.cancel()
        recordJob = null

        stopRecordService()

        scope.launch {
            recordingRepository.stopSession()
            _state.value = _state.value.copy(phase = Phase.CONNECTED)
        }
    }

    /** Disconnect from the adapter and reset to IDLE. */
    fun disconnect() {
        logger.log("CONNECT", "Disconnect")
        recordJob?.cancel()
        recordJob = null

        stopRecordService()
        dataSource.disconnect()

        scope.launch {
            if (recordingRepository.isRecording) {
                recordingRepository.stopSession()
            }
            _state.value = State()
        }
    }

    // ── State ──

    data class State(
        val phase: Phase = Phase.IDLE,
        val connectionInfo: com.easyobd.model.ConnectionInfo? = null,
        val sessionId: Long = 0,
        val elapsedMs: Long = 0,
        val sampleCount: Long = 0,
        val errorMessage: String? = null
    )

    enum class Phase { IDLE, CONNECTING, CONNECTED, RECORDING, ERROR }

    private fun stopRecordService() {
        val intent = Intent().setClassName(appContext, RECORD_SERVICE_CLASS)
        appContext.stopService(intent)
    }

    companion object {
        private const val RECORD_SERVICE_CLASS = "com.easyobd.service.RecordService"
    }
}
