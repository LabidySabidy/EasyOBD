package com.easyobd.model

/** Configuration needed to connect to an ELM327 adapter. */
data class AdapterConfig(
    val address: String,        // MAC address for Bluetooth, IP:port for WiFi
    val transport: Transport,
    val protocol: String? = null // Force a specific OBD protocol (e.g. "ISO 9141-2" for E46)
)
