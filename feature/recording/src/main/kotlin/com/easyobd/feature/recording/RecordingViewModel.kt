package com.easyobd.feature.recording

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.easyobd.core.data.repository.RecordingManager
import com.easyobd.core.data.repository.RecordingRepository
import com.easyobd.core.data.repository.VehicleRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class RecordingViewModel @Inject constructor(
    val recordingManager: RecordingManager,
    private val recordingRepository: RecordingRepository,
    private val vehicleRepository: VehicleRepository
) : ViewModel() {

    data class UiState(
        val phase: RecordingManager.Phase = RecordingManager.Phase.IDLE,
        val elapsedMs: Long = 0,
        val sampleCount: Long = 0,
        val sessionId: Long = 0,
        val latestReadings: Map<String, Float> = emptyMap(),
        val channelNames: List<String> = emptyList(),
        val droppedFrames: Long = 0,
        val adapterName: String = "VEI-327",
        val vehicleName: String = ""
    )

    private val _uiState = MutableStateFlow(UiState())
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val name = vehicleRepository.getAll().firstOrNull()?.name ?: ""
            _uiState.update { it.copy(vehicleName = name) }
        }
        viewModelScope.launch {
            recordingManager.state.collect { state ->
                _uiState.update { u ->
                    u.copy(
                        phase = state.phase,
                        elapsedMs = state.elapsedMs,
                        sampleCount = state.sampleCount,
                        sessionId = state.sessionId,
                        droppedFrames = 0
                    )
                }
            }
        }
    }

    fun stopRecording() {
        recordingManager.stopRecording()
        recordingManager.disconnect()
    }
}
