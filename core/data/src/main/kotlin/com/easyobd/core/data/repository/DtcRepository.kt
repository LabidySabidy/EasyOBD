package com.easyobd.core.data.repository

import com.easyobd.core.database.entity.DtcEntity

interface DtcRepository {
    suspend fun insert(dtc: DtcEntity): Long
    suspend fun getBySessionId(sessionId: Long): List<DtcEntity>
    suspend fun getByCode(code: String): List<DtcEntity>
}
