package com.easyobd.feature.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.easyobd.core.database.entity.ThresholdRuleEntity
import com.easyobd.core.data.repository.ThresholdRuleRepository
import com.easyobd.core.data.repository.VehicleRepository
import com.easyobd.model.Pid
import com.easyobd.model.OperatingState
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val vehicleRepository: VehicleRepository,
    private val ruleRepository: ThresholdRuleRepository
) : ViewModel() {

    data class UiState(
        val vehicles: List<Pair<Long, String>> = emptyList(),
        val selectedVehicleId: Long = 0,
        val rules: List<ThresholdRuleEntity> = emptyList()
    )

    private val _uiState = MutableStateFlow(UiState())
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val vehicles = vehicleRepository.getAll()
            _uiState.update { it.copy(vehicles = vehicles.map { v -> v.id to v.name }) }
            val firstId = vehicles.firstOrNull()?.id ?: 0
            if (firstId != 0L) loadRules(firstId)
        }
    }

    fun selectVehicle(vehicleId: Long) {
        _uiState.update { it.copy(selectedVehicleId = vehicleId) }
        loadRules(vehicleId)
    }

    fun toggleRule(ruleId: Long) {
        viewModelScope.launch {
            val rule = uiState.value.rules.first { it.id == ruleId }
            ruleRepository.setEnabled(ruleId, !rule.enabled)
            loadRules(uiState.value.selectedVehicleId)
        }
    }

    fun addDefaultRule(pid: Pid) {
        viewModelScope.launch {
            val rule = ThresholdRuleEntity(
                vehicleId = uiState.value.selectedVehicleId,
                pid = pid.name,
                operatingState = "WARM",
                greenLow = pidDefault(pid).first, greenHigh = pidDefault(pid).second,
                yellowLow = pidDefault(pid).first * 0.8, yellowHigh = pidDefault(pid).second * 1.2,
                redLow = pidDefault(pid).first * 0.5, redHigh = pidDefault(pid).second * 1.5,
                enabled = true
            )
            ruleRepository.insert(rule)
            loadRules(uiState.value.selectedVehicleId)
        }
    }

    fun deleteRule(ruleId: Long) {
        viewModelScope.launch {
            ruleRepository.delete(ruleId)
            loadRules(uiState.value.selectedVehicleId)
        }
    }

    private fun loadRules(vehicleId: Long) {
        viewModelScope.launch {
            val rules = ruleRepository.getByVehicleId(vehicleId)
            _uiState.update { it.copy(rules = rules, selectedVehicleId = vehicleId) }
        }
    }

    private fun pidDefault(pid: Pid): Pair<Double, Double> = when (pid) {
        Pid.RPM -> 600.0 to 4000.0
        Pid.COOLANT_TEMP -> 85.0 to 100.0
        Pid.CALCULATED_LOAD -> 10.0 to 80.0
        Pid.VEHICLE_SPEED -> 0.0 to 120.0
        Pid.MAF -> 2.0 to 30.0
        Pid.TIMING_ADVANCE -> -10.0 to 40.0
        Pid.STFT_BANK1 -> -5.0 to 5.0
        Pid.LTFT_BANK1 -> -5.0 to 5.0
        else -> 0.0 to 100.0
    }
}
