package com.easyobd.model

data class FreezeFrame(
    val id: Long,
    val sessionId: Long,
    val dtcCode: String?,
    val pid: Pid,
    val value: Double
)
