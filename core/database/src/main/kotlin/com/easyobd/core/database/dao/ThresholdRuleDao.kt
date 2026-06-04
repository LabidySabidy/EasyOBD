package com.easyobd.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.easyobd.core.database.entity.ThresholdRuleEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ThresholdRuleDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(rule: ThresholdRuleEntity): Long

    @Query("SELECT * FROM threshold_rules WHERE vehicle_id = :vehicleId AND enabled = 1")
    fun getEnabledByVehicleId(vehicleId: Long): Flow<List<ThresholdRuleEntity>>

    @Query("SELECT * FROM threshold_rules WHERE vehicle_id = :vehicleId")
    suspend fun getByVehicleId(vehicleId: Long): List<ThresholdRuleEntity>

    @Query("UPDATE threshold_rules SET enabled = :enabled WHERE id = :id")
    suspend fun setEnabled(id: Long, enabled: Boolean)

    @Query("DELETE FROM threshold_rules WHERE id = :id")
    suspend fun deleteById(id: Long)
}
