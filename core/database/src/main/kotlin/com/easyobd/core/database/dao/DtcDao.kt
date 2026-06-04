package com.easyobd.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.easyobd.core.database.entity.DtcEntity

@Dao
interface DtcDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(dtc: DtcEntity): Long

    @Query("SELECT * FROM dtcs WHERE session_id = :sessionId")
    suspend fun getBySessionId(sessionId: Long): List<DtcEntity>

    @Query("SELECT * FROM dtcs WHERE code = :code")
    suspend fun getByCode(code: String): List<DtcEntity>
}
