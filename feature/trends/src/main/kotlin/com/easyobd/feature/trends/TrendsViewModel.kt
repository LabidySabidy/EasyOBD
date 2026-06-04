package com.easyobd.feature.trends

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.easyobd.core.database.dao.ReadingDao
import com.easyobd.core.data.repository.SessionRepository
import com.easyobd.core.data.repository.ThresholdRuleRepository
import com.easyobd.core.data.repository.VehicleRepository
import com.easyobd.core.rules.RuleEvaluator
import com.easyobd.model.OperatingState
import com.easyobd.model.Pid
import com.easyobd.model.RuleStatus
import com.easyobd.model.ThresholdRule
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class TrendsViewModel @Inject constructor(
    private val vehicleRepository: VehicleRepository,
    private val sessionRepository: SessionRepository,
    private val readingDao: ReadingDao,
    private val ruleRepository: ThresholdRuleRepository,
    private val ruleEvaluator: RuleEvaluator
) : ViewModel() {

    data class PidTrend(
        val pid: Pid,
        val latestValue: Double,
        val avgValue: Double,
        val status: RuleStatus,
        val sessionCount: Int
    )

    data class UiState(
        val vehicles: List<Long> = emptyList(),
        val selectedVehicleId: Long = 0,
        val vehicleName: String = "",
        val trends: List<PidTrend> = emptyList(),
        val isLoading: Boolean = true,
        val selectedRangeMs: Long = 30L * 24 * 60 * 60 * 1000  // default: Month
    )

    private val _uiState = MutableStateFlow(UiState())
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val vehicles = vehicleRepository.getAll()
            val firstVehicle = vehicles.firstOrNull()
            val firstId = firstVehicle?.id ?: 0
            _uiState.update { it.copy(
                vehicles = vehicles.map { v -> v.id },
                selectedVehicleId = firstId,
                vehicleName = firstVehicle?.name ?: ""
            ) }
            if (firstId != 0L) loadTrends(firstId)
        }
    }

    fun selectVehicle(vehicleId: Long) {
        _uiState.update { it.copy(selectedVehicleId = vehicleId) }
        loadTrends(vehicleId)
    }

    fun setRange(rangeMs: Long) {
        _uiState.update { it.copy(selectedRangeMs = rangeMs) }
        loadTrends(_uiState.value.selectedVehicleId)
    }

    private fun loadTrends(vehicleId: Long) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            try {
                val allSessions = sessionRepository.getByVehicleId(vehicleId).first()
                val rangeMs = _uiState.value.selectedRangeMs
                val cutoffMs = System.currentTimeMillis() - rangeMs
                val sessions = allSessions.filter { it.startedAt >= cutoffMs }
                val rules = ruleRepository.getEnabledByVehicleId(vehicleId).first()
                    .map { it.toDomain() }

                val trends = Pid.entries
                    .filter { it != Pid.OBD_STANDARD }
                    .mapNotNull { pid ->
                        val sessionIds = sessions.map { it.id }
                        if (sessionIds.isEmpty()) return@mapNotNull null

                        // Get latest readings for this PID across all sessions
                        val readings = mutableListOf<com.easyobd.core.database.entity.ReadingEntity>()
                        for (sid in sessionIds.takeLast(10)) {
                            readings.addAll(readingDao.getBySessionAndPid(sid, pid.name))
                        }

                        if (readings.isEmpty()) return@mapNotNull null

                        val avg = readings.map { it.value }.average()
                        val latest = readings.lastOrNull()?.value ?: avg

                        // Evaluate against rules
                        val domainReadings = readings.takeLast(1).map {
                            com.easyobd.model.Reading(id = 0, sessionId = 0, tsMillis = 0, pid = pid, value = it.value)
                        }
                        val evaluations = ruleEvaluator.evaluate(domainReadings, rules)

                        PidTrend(
                            pid = pid,
                            latestValue = latest,
                            avgValue = avg,
                            status = evaluations.firstOrNull()?.status ?: RuleStatus.HEALTHY,
                            sessionCount = sessions.size
                        )
                    }

                _uiState.update { it.copy(trends = trends, isLoading = false) }
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false) }
            }
        }
    }
}

private fun com.easyobd.core.database.entity.ThresholdRuleEntity.toDomain() = ThresholdRule(
    id = id, vehicleId = vehicleId, pid = Pid.valueOf(pid),
    operatingState = try { OperatingState.valueOf(operatingState) } catch (_: Exception) { OperatingState.WARM },
    greenLow = greenLow, greenHigh = greenHigh,
    yellowLow = yellowLow, yellowHigh = yellowHigh,
    redLow = redLow, redHigh = redHigh,
    explanationHigh = explanationHigh, explanationLow = explanationLow,
    enabled = enabled
)
