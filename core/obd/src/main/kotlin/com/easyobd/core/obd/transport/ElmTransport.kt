package com.easyobd.core.obd.transport

import java.io.InputStream
import java.io.OutputStream

/**
 * Abstraction over the physical connection to an ELM327 adapter.
 *
 * Implementations: [BluetoothTransport] (SPP), [TcpTransport] (WiFi / Ircama emulator).
 */
interface ElmTransport {

    /** Open the transport. Returns success or failure. */
    suspend fun connect(): Result<Unit>

    /** Close the transport. Idempotent. */
    fun disconnect()

    /** The input stream for reading ELM327 responses. Null if not connected. */
    val inputStream: InputStream?

    /** The output stream for sending ELM327 commands. Null if not connected. */
    val outputStream: OutputStream?

    /** Whether the transport is currently connected. */
    val isConnected: Boolean
}
