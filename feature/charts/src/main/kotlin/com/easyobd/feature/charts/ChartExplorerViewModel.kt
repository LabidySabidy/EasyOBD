package com.easyobd.feature.charts

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.easyobd.core.database.dao.ReadingDao
import com.easyobd.core.data.repository.SessionRepository
import com.easyobd.model.Pid
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class ChartExplorerViewModel @Inject constructor(
    private val sessionRepository: SessionRepository,
    private val readingDao: ReadingDao
) : ViewModel() {

    data class UiState(
        val pidData: Map<Pid, List<Pair<Long, Float>>> = emptyMap(),
        val compareData: Map<Pid, List<Pair<Long, Float>>> = emptyMap(),
        val isLoading: Boolean = true,
        val error: String? = null
    )

    private val _uiState = MutableStateFlow(UiState())
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

    fun loadSession(sessionId: Long) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            try {
                val readings = readingDao.getBySessionId(sessionId).first()
                val grouped = groupByPid(readings)
                _uiState.update { it.copy(pidData = grouped, isLoading = false) }
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, error = e.message) }
            }
        }
    }

    fun loadCompareSession(sessionId: Long) {
        viewModelScope.launch {
            try {
                val readings = readingDao.getBySessionId(sessionId).first()
                val grouped = groupByPid(readings)
                _uiState.update { it.copy(compareData = grouped) }
            } catch (_: Exception) { }
        }
    }

    fun clearCompare() {
        _uiState.update { it.copy(compareData = emptyMap()) }
    }

    private fun groupByPid(readings: List<com.easyobd.core.database.entity.ReadingEntity>): Map<Pid, List<Pair<Long, Float>>> {
        return readings
            .groupBy { it.pid }
            .mapValues { (_, list) -> list.map { it.tsMillis to it.value.toFloat() } }
            .mapKeys { (name, _) -> Pid.entries.firstOrNull { it.name == name } ?: Pid.RPM }
    }
}
