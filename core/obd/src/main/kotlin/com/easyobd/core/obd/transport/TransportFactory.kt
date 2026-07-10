package com.easyobd.core.obd.transport

import android.content.Context
import com.easyobd.model.AdapterConfig
import com.easyobd.model.Transport

/** Creates the appropriate [ElmTransport] for a given [AdapterConfig]. */
object TransportFactory {

    fun create(config: AdapterConfig, context: Context): ElmTransport {
        return when (config.transport) {
            Transport.BLUETOOTH_SPP -> BluetoothTransport(config.address)
            Transport.BLUETOOTH_BLE -> BleTransport(config.address, context)
            Transport.WIFI -> TcpTransport(config.address)
        }
    }
}
