package com.easyobd.core.data.repository

import com.easyobd.core.database.entity.ThresholdRuleEntity
import kotlinx.coroutines.flow.Flow

interface ThresholdRuleRepository {
    suspend fun insert(rule: ThresholdRuleEntity): Long
    fun getEnabledByVehicleId(vehicleId: Long): Flow<List<ThresholdRuleEntity>>
    suspend fun getByVehicleId(vehicleId: Long): List<ThresholdRuleEntity>
    suspend fun setEnabled(id: Long, enabled: Boolean)
    suspend fun delete(id: Long)
}
