package com.easyobd.model

data class Reading(
    val id: Long,
    val sessionId: Long,
    val tsMillis: Long,
    val pid: Pid,
    val value: Double,
    val rawHex: String? = null
)
