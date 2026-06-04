package com.easyobd.model

/** Transport layer used by the ELM327 adapter. */
enum class Transport {
    BLUETOOTH_SPP,  // Bluetooth Classic Serial Port Profile
    BLUETOOTH_BLE,  // Bluetooth Low Energy
    WIFI            // WiFi (TCP/IP)
}
