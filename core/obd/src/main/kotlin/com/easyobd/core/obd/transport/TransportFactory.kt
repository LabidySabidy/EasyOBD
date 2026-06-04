package com.easyobd.core.obd.transport

import com.easyobd.model.AdapterConfig
import com.easyobd.model.Transport

/** Creates the appropriate [ElmTransport] for a given [AdapterConfig]. */
object TransportFactory {

    fun create(config: AdapterConfig): ElmTransport {
        return when (config.transport) {
            Transport.BLUETOOTH_SPP -> BluetoothTransport(config.address)
            Transport.BLUETOOTH_BLE -> BluetoothTransport(config.address) // BLE uses different profile in future
            Transport.WIFI -> TcpTransport(config.address)
        }
    }
}
