package com.easyobd.feature.sessiondetail

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.easyobd.core.database.dao.ReadingDao
import com.easyobd.core.database.entity.DtcEntity
import com.easyobd.core.database.entity.SessionEntity
import com.easyobd.core.database.entity.VehicleEntity
import com.easyobd.core.data.repository.DtcRepository
import com.easyobd.core.data.repository.SessionRepository
import com.easyobd.core.data.repository.VehicleRepository
import com.easyobd.model.Pid
import dagger.hilt.android.lifecycle.HiltViewModel
import java.io.OutputStreamWriter
import javax.inject.Inject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@HiltViewModel
class SessionDetailViewModel @Inject constructor(
    app: Application,
    private val sessionRepository: SessionRepository,
    private val vehicleRepository: VehicleRepository,
    private val readingDao: ReadingDao,
    private val dtcRepository: DtcRepository
) : AndroidViewModel(app) {

    private var sessionId: Long = 0

    data class UiState(
        val session: SessionEntity? = null,
        val vehicle: VehicleEntity? = null,
        val pidStats: List<ReadingDao.PidStat> = emptyList(),
        val dtcs: List<DtcEntity> = emptyList(),
        val channelSet: List<Pid> = emptyList(),
        val isExporting: Boolean = false,
        val otherSessions: List<SessionEntity> = emptyList()
    )

    private val _uiState = MutableStateFlow(UiState())
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

    fun loadSession(id: Long) {
        sessionId = id
        load()
    }

    private fun load() {
        viewModelScope.launch {
            val session = sessionRepository.getById(sessionId)
            _uiState.update { it.copy(session = session) }

            if (session != null) {
                val vehicle = vehicleRepository.getById(session.vehicleId)
                val stats = readingDao.getStatsBySession(sessionId)
                val dtcs = dtcRepository.getBySessionId(sessionId)

                // Parse channel set from JSON
                val channels = try {
                    session.channelSetJson
                        .removeSurrounding("[", "]")
                        .split(",")
                        .mapNotNull { name ->
                            try { Pid.valueOf(name.trim()) } catch (_: Exception) { null }
                        }
                } catch (_: Exception) {
                    emptyList()
                }

                // Fetch other sessions for the same vehicle (compare feature)
                val allVehicleSessions = sessionRepository.getByVehicleId(session.vehicleId).first()
                val otherSessions = allVehicleSessions.filter { it.id != sessionId && it.sampleCount > 0 }

                _uiState.update {
                    it.copy(
                        vehicle = vehicle,
                        pidStats = stats,
                        dtcs = dtcs,
                        channelSet = channels,
                        otherSessions = otherSessions
                    )
                }
            }
        }
    }

    fun formatDuration(startedAt: Long, endedAt: Long?): String {
        val end = endedAt ?: System.currentTimeMillis()
        val ms = end - startedAt
        val totalSec = ms / 1000
        val min = totalSec / 60
        val sec = totalSec % 60
        return "%d:%02d".format(min, sec)
    }

    /** Export session readings as CSV to the given URI via ContentResolver. */
    fun exportCsv(uri: Uri) {
        viewModelScope.launch {
            _uiState.update { it.copy(isExporting = true) }
            try {
                val readings = readingDao.getBySessionId(sessionId).first()
                withContext(Dispatchers.IO) {
                    getApplication<Application>().contentResolver.openOutputStream(uri)?.use { os ->
                        val writer = OutputStreamWriter(os)
                        writer.write("timestamp_ms,pid,value,raw_hex\n")
                        for (r in readings) {
                            writer.write("${r.tsMillis},${r.pid},${r.value},${r.rawHex ?: ""}\n")
                        }
                        writer.flush()
                    }
                }
            } finally {
                _uiState.update { it.copy(isExporting = false) }
            }
        }
    }
}
