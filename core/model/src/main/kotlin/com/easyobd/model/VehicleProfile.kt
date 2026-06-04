package com.easyobd.model

import kotlinx.serialization.Serializable

@Serializable
data class VehicleProfile(
    val id: String,                         // e.g. "m54b30"
    val name: String,                       // e.g. "M54B30 (E46)"
    val fuelingStrategy: FuelingStrategy,
    val supportedPids: Set<Pid>,
    val displayConfig: String = "{}"        // JSON blob for per-car display overrides
)
