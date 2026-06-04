package com.easyobd.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.easyobd.core.database.entity.ReadingEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ReadingDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(reading: ReadingEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(readings: List<ReadingEntity>): List<Long>

    @Query("SELECT * FROM readings WHERE session_id = :sessionId ORDER BY ts_millis ASC")
    fun getBySessionId(sessionId: Long): Flow<List<ReadingEntity>>

    @Query("SELECT * FROM readings WHERE session_id = :sessionId AND ts_millis BETWEEN :startMs AND :endMs ORDER BY ts_millis ASC")
    suspend fun getBySessionAndTimeRange(sessionId: Long, startMs: Long, endMs: Long): List<ReadingEntity>

    @Query("SELECT * FROM readings WHERE session_id = :sessionId AND pid = :pid ORDER BY ts_millis ASC")
    suspend fun getBySessionAndPid(sessionId: Long, pid: String): List<ReadingEntity>

    @Query("SELECT COUNT(*) FROM readings WHERE session_id = :sessionId")
    suspend fun countBySession(sessionId: Long): Int

    @Query("SELECT pid, MIN(value) as min_val, MAX(value) as max_val, AVG(value) as avg_val FROM readings WHERE session_id = :sessionId GROUP BY pid")
    suspend fun getStatsBySession(sessionId: Long): List<PidStat>

    data class PidStat(
        val pid: String,
        val min_val: Double,
        val max_val: Double,
        val avg_val: Double
    )
}
