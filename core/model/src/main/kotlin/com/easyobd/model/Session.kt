package com.easyobd.model

import kotlinx.datetime.Instant
import kotlinx.serialization.Serializable

@Serializable
data class Session(
    val id: Long,
    val vehicleId: Long,
    val startedAt: Instant = Instant.fromEpochMilliseconds(0),
    val endedAt: Instant? = null,
    val label: String = "",
    val notes: String? = null,
    val distanceMeters: Double? = null,
    val sampleCount: Int = 0,
    val channelSet: List<Pid> = emptyList()
)
