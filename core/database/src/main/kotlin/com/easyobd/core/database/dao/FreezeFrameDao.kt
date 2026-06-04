package com.easyobd.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.easyobd.core.database.entity.FreezeFrameEntity

@Dao
interface FreezeFrameDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(freezeFrame: FreezeFrameEntity): Long

    @Query("SELECT * FROM freeze_frames WHERE session_id = :sessionId")
    suspend fun getBySessionId(sessionId: Long): List<FreezeFrameEntity>
}
