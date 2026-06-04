package com.easyobd.core.data.repository

import com.easyobd.core.database.entity.SessionEntity
import kotlinx.coroutines.flow.Flow

interface SessionRepository {
    suspend fun insert(session: SessionEntity): Long
    suspend fun getById(id: Long): SessionEntity?
    fun getByVehicleId(vehicleId: Long): Flow<List<SessionEntity>>
    fun getAll(): Flow<List<SessionEntity>>
    suspend fun finalize(id: Long, endedAt: Long, sampleCount: Int)
    suspend fun deleteById(id: Long)
}
