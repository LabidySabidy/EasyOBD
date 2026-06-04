package com.easyobd.model

import kotlinx.datetime.Instant
import kotlinx.serialization.Serializable

@Serializable
data class Vehicle(
    val id: Long,
    val name: String,
    val make: String,
    val model: String,
    val year: Int,
    val engineCode: String,
    val profileId: String,
    val photoUri: String? = null,
    val createdAt: Instant = Instant.fromEpochMilliseconds(0)
)
