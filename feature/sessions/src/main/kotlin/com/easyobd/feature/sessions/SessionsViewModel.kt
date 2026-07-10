package com.easyobd.feature.sessions

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.easyobd.core.database.dao.ReadingDao
import com.easyobd.core.database.entity.SessionEntity
import com.easyobd.core.database.entity.VehicleEntity
import com.easyobd.core.data.repository.RecordingManager
import com.easyobd.core.data.repository.SessionRepository
import com.easyobd.core.data.repository.VehicleRepository
import com.easyobd.model.AdapterConfig
import com.easyobd.model.AppLogger
import com.easyobd.model.Pid
import com.easyobd.model.Transport
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class SessionsViewModel @Inject constructor(
    private val sessionRepository: SessionRepository,
    private val vehicleRepository: VehicleRepository,
    private val readingDao: ReadingDao,
    val recordingManager: RecordingManager,
    private val logger: AppLogger
) : ViewModel() {

    data class UiState(
        val sessions: List<SessionEntity> = emptyList(),
        val vehicles: Map<Long, VehicleEntity> = emptyMap(),
        val searchQuery: String = "",
        val selectedVehicleId: Long? = null,
        val recordingPhase: RecordingManager.Phase = RecordingManager.Phase.IDLE,
        val recordingElapsedMs: Long = 0,
        val recordingSampleCount: Long = 0,
        val sparklineMap: Map<Long, List<Float>> = emptyMap()
    )

    private val _uiState = MutableStateFlow(UiState())
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

    val filteredSessions: StateFlow<List<SessionWithVehicle>> = combine(
        sessionRepository.getAll(),
        _uiState.map { it.searchQuery to it.selectedVehicleId }
    ) { sessions, (query, vehicleId) ->
        sessions
            .filter { vehicleId == null || it.vehicleId == vehicleId }
            .filter { s ->
                query.isBlank() || s.label.contains(query, ignoreCase = true)
            }
            .map { session ->
                val vehicle = _uiState.value.vehicles[session.vehicleId]
                SessionWithVehicle(session, vehicle)
            }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        loadVehicles()
        observeRecording()
    }

    private fun loadVehicles() {
        viewModelScope.launch {
            val vehicles = vehicleRepository.getAll()
            _uiState.update { it.copy(vehicles = vehicles.associateBy { v -> v.id }) }
            // After vehicles load, fetch sparklines for all sessions
            loadSparklines()
        }
    }

    private fun loadSparklines() {
        viewModelScope.launch {
            try {
                val sessions = sessionRepository.getAll().first()
                // No need to wait — sparklines load asynchronously
                val sparklines = mutableMapOf<Long, List<Float>>()
                for (session in sessions) {
                    val rpm = readingDao.getBySessionAndPid(session.id, "RPM")
                    if (rpm.isNotEmpty()) {
                        sparklines[session.id] = decimate(rpm.map { it.value.toFloat() }, 30)
                    }
                }
                _uiState.update { it.copy(sparklineMap = sparklines) }
            } catch (_: Exception) { }
        }
    }

    private fun observeRecording() {
        viewModelScope.launch {
            recordingManager.state.collect { state ->
                _uiState.update {
                    it.copy(
                        recordingPhase = state.phase,
                        recordingElapsedMs = state.elapsedMs,
                        recordingSampleCount = state.sampleCount
                    )
                }
            }
        }
    }

    fun setSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun setSelectedVehicle(vehicleId: Long?) {
        _uiState.update { it.copy(selectedVehicleId = vehicleId) }
    }

    fun startConnectAndRecord(
        adapterAddress: String,
        vehicleId: Long,
        channels: Set<Pid>
    ) {
        // Derive connection config from active vehicle's connection profile.
        // Falls back to emulator loopback if no profile configured.
        val vehicle = _uiState.value.vehicles[vehicleId]
        val address = vehicle?.adapterAddress ?: adapterAddress
        val transport = when (vehicle?.adapterType) {
            "BT_CLASSIC" -> Transport.BLUETOOTH_SPP
            "BLE" -> Transport.BLUETOOTH_BLE
            else -> Transport.WIFI
        }
        logger.log("UI", "Record requested — address=$address transport=$transport channels=${channels.map { it.name }}")
        val config = AdapterConfig(
            address = address,
            transport = transport
        )
        recordingManager.connect(config)
        // The UI will observe recordingPhase → CONNECTED, then auto-start
        viewModelScope.launch {
            recordingManager.state.collect { state ->
                if (state.phase == RecordingManager.Phase.CONNECTED) {
                    recordingManager.startRecording(
                        vehicleId = vehicleId,
                        channels = channels,
                        intervalHint = 100.milliseconds
                    )
                    return@collect // one-shot
                }
                if (state.phase == RecordingManager.Phase.ERROR) {
                    return@collect
                }
            }
        }
    }

    fun stopRecording() {
        recordingManager.stopRecording()
        recordingManager.disconnect()
    }

    fun deleteSession(id: Long) {
        viewModelScope.launch {
            sessionRepository.deleteById(id)
        }
    }

    fun logPermissionDenied() {
        logger.log("UI", "Bluetooth permission denied by user")
    }

    data class SessionWithVehicle(
        val session: SessionEntity,
        val vehicle: VehicleEntity?
    )

    companion object {
        /** Evenly sample [maxPoints] from a list. */
        private fun decimate(values: List<Float>, maxPoints: Int): List<Float> {
            if (values.size <= maxPoints) return values
            val step = values.size.toFloat() / maxPoints
            return List(maxPoints) { values[(it * step).toInt().coerceIn(0, values.size - 1)] }
        }
    }
}
