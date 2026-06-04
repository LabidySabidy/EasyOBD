package com.easyobd.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.easyobd.core.database.entity.SessionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SessionDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(session: SessionEntity): Long

    @Query("SELECT * FROM sessions WHERE id = :id")
    suspend fun getById(id: Long): SessionEntity?

    @Query("SELECT * FROM sessions WHERE vehicle_id = :vehicleId ORDER BY started_at DESC")
    fun getByVehicleId(vehicleId: Long): Flow<List<SessionEntity>>

    @Query("SELECT * FROM sessions ORDER BY started_at DESC")
    fun getAll(): Flow<List<SessionEntity>>

    @Query("SELECT COUNT(*) FROM sessions")
    suspend fun count(): Int

    @Query("UPDATE sessions SET ended_at = :endedAt WHERE id = :id")
    suspend fun updateEndedAt(id: Long, endedAt: Long)

    @Query("UPDATE sessions SET sample_count = :sampleCount WHERE id = :id")
    suspend fun updateSampleCount(id: Long, sampleCount: Int)

    @Query("UPDATE sessions SET ended_at = :endedAt, sample_count = :sampleCount WHERE id = :id")
    suspend fun finalize(id: Long, endedAt: Long, sampleCount: Int)

    @Query("DELETE FROM sessions WHERE id = :id")
    suspend fun deleteById(id: Long)
}
