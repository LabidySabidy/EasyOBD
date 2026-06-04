package com.easyobd.core.data.repository

import com.easyobd.core.database.dao.DtcDao
import com.easyobd.core.database.dao.SessionDao
import com.easyobd.core.database.dao.ThresholdRuleDao
import com.easyobd.core.database.dao.VehicleDao
import com.easyobd.core.database.entity.DtcEntity
import com.easyobd.core.database.entity.SessionEntity
import com.easyobd.core.database.entity.ThresholdRuleEntity
import com.easyobd.core.database.entity.VehicleEntity
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

// ── Room-backed implementations ──

class RoomVehicleRepository @Inject constructor(
    private val dao: VehicleDao
) : VehicleRepository {
    override suspend fun insert(vehicle: VehicleEntity) = dao.insert(vehicle)
    override suspend fun getById(id: Long) = dao.getById(id)
    override suspend fun getAll() = dao.getAll()
    override suspend fun getByProfileId(profileId: String) = dao.getByProfileId(profileId)
    override suspend fun count() = dao.count()
    override suspend fun deleteById(id: Long) = dao.deleteById(id)
}

class RoomSessionRepository @Inject constructor(
    private val dao: SessionDao
) : SessionRepository {
    override suspend fun insert(session: SessionEntity) = dao.insert(session)
    override suspend fun getById(id: Long) = dao.getById(id)
    override fun getByVehicleId(vehicleId: Long): Flow<List<SessionEntity>> = dao.getByVehicleId(vehicleId)
    override fun getAll(): Flow<List<SessionEntity>> = dao.getAll()
    override suspend fun finalize(id: Long, endedAt: Long, sampleCount: Int) = dao.finalize(id, endedAt, sampleCount)
    override suspend fun deleteById(id: Long) = dao.deleteById(id)
}

class RoomThresholdRuleRepository @Inject constructor(
    private val dao: ThresholdRuleDao
) : ThresholdRuleRepository {
    override suspend fun insert(rule: ThresholdRuleEntity) = dao.insert(rule)
    override fun getEnabledByVehicleId(vehicleId: Long) = dao.getEnabledByVehicleId(vehicleId)
    override suspend fun getByVehicleId(vehicleId: Long) = dao.getByVehicleId(vehicleId)
    override suspend fun setEnabled(id: Long, enabled: Boolean) = dao.setEnabled(id, enabled)
    override suspend fun delete(id: Long) = dao.deleteById(id)
}

class RoomDtcRepository @Inject constructor(
    private val dao: DtcDao
) : DtcRepository {
    override suspend fun insert(dtc: DtcEntity) = dao.insert(dtc)
    override suspend fun getBySessionId(sessionId: Long) = dao.getBySessionId(sessionId)
    override suspend fun getByCode(code: String) = dao.getByCode(code)
}
