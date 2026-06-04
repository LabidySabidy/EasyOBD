package com.easyobd.core.data.repository

import com.easyobd.core.database.entity.VehicleEntity

interface VehicleRepository {
    suspend fun insert(vehicle: VehicleEntity): Long
    suspend fun getById(id: Long): VehicleEntity?
    suspend fun getAll(): List<VehicleEntity>
    suspend fun getByProfileId(profileId: String): VehicleEntity?
    suspend fun count(): Int
    suspend fun deleteById(id: Long)
}
