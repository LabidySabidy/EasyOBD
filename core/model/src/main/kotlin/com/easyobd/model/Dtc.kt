package com.easyobd.model

data class Dtc(
    val id: Long,
    val sessionId: Long,
    val code: String,
    val description: String,
    val status: DtcStatus
)
