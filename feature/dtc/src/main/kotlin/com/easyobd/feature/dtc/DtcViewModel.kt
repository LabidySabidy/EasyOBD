package com.easyobd.feature.dtc

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.easyobd.core.database.dao.FreezeFrameDao
import com.easyobd.core.database.entity.DtcEntity
import com.easyobd.core.database.entity.FreezeFrameEntity
import com.easyobd.core.data.repository.DtcRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class DtcViewModel @Inject constructor(
    private val dtcRepository: DtcRepository,
    private val freezeFrameDao: FreezeFrameDao
) : ViewModel() {

    data class UiState(
        val dtcs: List<DtcEntity> = emptyList(),
        val freezeFrames: Map<String, List<FreezeFrameEntity>> = emptyMap(),
        val expandedCode: String? = null,
        val sessionLabel: String = "Session",
        val vehicleName: String = "Vehicle"
    )

    private val _uiState = MutableStateFlow(UiState())
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

    fun loadDtc(sessionId: Long) {
        viewModelScope.launch {
            try {
                val dtcs = dtcRepository.getBySessionId(sessionId)
                val ffs = freezeFrameDao.getBySessionId(sessionId)
                val ffMap = ffs.groupBy { it.dtcCode ?: "" }
                _uiState.update { it.copy(dtcs = dtcs, freezeFrames = ffMap) }
            } catch (_: Exception) {
                _uiState.update { it.copy(dtcs = emptyList()) }
            }
        }
    }

    fun toggleExpand(code: String) {
        _uiState.update {
            if (it.expandedCode == code) it.copy(expandedCode = null)
            else it.copy(expandedCode = code)
        }
    }
}
