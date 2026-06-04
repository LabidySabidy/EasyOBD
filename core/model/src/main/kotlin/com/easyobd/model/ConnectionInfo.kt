package com.easyobd.model

/** Information reported by the adapter after a successful connection. */
data class ConnectionInfo(
    val vin: String,
    val protocol: String,           // e.g. "ISO 9141-2", "ISO 15765-4 (CAN)"
    val supportedPids: Set<Pid>
)
