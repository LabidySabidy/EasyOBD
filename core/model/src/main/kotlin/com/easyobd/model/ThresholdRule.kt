package com.easyobd.model

data class ThresholdRule(
    val id: Long,
    val vehicleId: Long,
    val pid: Pid,
    val operatingState: OperatingState,   // ANY unused in v1; implementation casts to relevant OS
    val greenLow: Double,
    val greenHigh: Double,
    val yellowLow: Double,
    val yellowHigh: Double,
    val redLow: Double,
    val redHigh: Double,
    val explanationHigh: String? = null,
    val explanationLow: String? = null,
    val enabled: Boolean = true
)
