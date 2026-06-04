package com.easyobd.feature.channels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.easyobd.core.data.repository.VehicleRepository
import com.easyobd.model.Pid
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class ChannelPreset { WOT_LIMP, AMBIENT, CUSTOM }

@HiltViewModel
class ChannelSetViewModel @Inject constructor(
    private val vehicleRepository: VehicleRepository
) : ViewModel() {

    data class ChannelItem(
        val pid: Pid,
        val hex: String,
        val enabled: Boolean,
        val priority: Boolean // in the "priority" group vs "available"
    )

    data class UiState(
        val channels: List<ChannelItem> = emptyList(),
        val preset: ChannelPreset = ChannelPreset.WOT_LIMP,
        val vehicleName: String = "",
        val transportName: String = "ISO 9141-2 (K-line)"
    )

    private val _uiState = MutableStateFlow(UiState())
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val name = vehicleRepository.getAll().firstOrNull()?.name ?: ""
            _uiState.update { it.copy(vehicleName = name) }
        }
        // WOT / Limp preset: the diagnostic set for limp-mode investigation
        val priorityPids = listOf(Pid.RPM, Pid.CALCULATED_LOAD, Pid.MAF, Pid.COOLANT_TEMP)
        val availablePids = listOf(Pid.THROTTLE_POSITION, Pid.TIMING_ADVANCE, Pid.INTAKE_AIR_TEMP, Pid.LTFT_BANK1)

        _uiState.value = UiState(
            channels = priorityPids.map { ChannelItem(it, pidToHex(it), true, true) } +
                       availablePids.map { ChannelItem(it, pidToHex(it), false, false) }
        )
    }

    fun toggleChannel(hex: String) {
        _uiState.update { state ->
            state.copy(channels = state.channels.map {
                if (it.hex == hex) it.copy(enabled = !it.enabled) else it
            })
        }
    }

    fun setPreset(preset: ChannelPreset) {
        // For now, WOT/Limp is the only fully wired preset
        _uiState.update { it.copy(preset = preset) }
    }

    val enabledCount: Int get() = _uiState.value.channels.count { it.enabled }

    companion object {
        fun pidToHex(pid: Pid): String = when (pid) {
            Pid.RPM -> "0C"
            Pid.CALCULATED_LOAD -> "04"
            Pid.MAF -> "10"
            Pid.COOLANT_TEMP -> "05"
            Pid.THROTTLE_POSITION -> "11"
            Pid.TIMING_ADVANCE -> "0E"
            Pid.INTAKE_AIR_TEMP -> "0F"
            Pid.LTFT_BANK1 -> "07"
            else -> "??"
        }
    }
}
