package com.easyobd.core.obd.transport

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.InputStream
import java.io.OutputStream
import java.net.InetSocketAddress
import java.net.Socket

/**
 * TCP transport for WiFi ELM327 adapters and the Ircama emulator.
 *
 * Address format: "host:port" (e.g. "192.168.0.10:35000" or "localhost:35000").
 */
class TcpTransport(
    private val address: String
) : ElmTransport {

    private var socket: Socket? = null
    private var _inputStream: InputStream? = null
    private var _outputStream: OutputStream? = null

    override var isConnected: Boolean = false
        private set

    override val inputStream: InputStream?
        get() = if (isConnected) _inputStream else null

    override val outputStream: OutputStream?
        get() = if (isConnected) _outputStream else null

    override suspend fun connect(): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val parts = address.split(":")
            if (parts.size != 2) {
                return@withContext Result.failure(
                    Exception("Invalid address format. Expected 'host:port', got '$address'")
                )
            }

            val host = parts[0]
            val port = parts[1].toIntOrNull()
                ?: return@withContext Result.failure(
                    Exception("Invalid port: ${parts[1]}")
                )

            val s = Socket()
            s.connect(InetSocketAddress(host, port), CONNECT_TIMEOUT_MS)

            socket = s
            _inputStream = s.getInputStream()
            _outputStream = s.getOutputStream()
            isConnected = true

            Result.success(Unit)
        } catch (e: Exception) {
            isConnected = false
            socket?.close()
            socket = null
            Result.failure(e)
        }
    }

    override fun disconnect() {
        isConnected = false
        try { _inputStream?.close() } catch (_: Exception) {}
        try { _outputStream?.close() } catch (_: Exception) {}
        try { socket?.close() } catch (_: Exception) {}
        _inputStream = null
        _outputStream = null
        socket = null
    }

    companion object {
        private const val CONNECT_TIMEOUT_MS = 5000
    }
}
