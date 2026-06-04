package com.easyobd.core.obd

import com.easyobd.core.obd.transport.ElmTransport
import java.io.InputStream
import java.io.OutputStream
import java.io.PipedInputStream
import java.io.PipedOutputStream
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * In-memory transport for testing the command engine.
 * Uses piped streams so the test can write simulated ELM327 responses
 * and read the commands sent by the engine.
 */
class MockElmTransport : ElmTransport {

    private val commandInput = PipedInputStream()
    private val commandOutput = PipedOutputStream(commandInput)

    private val responseInput = PipedInputStream()
    private val responseOutput = PipedOutputStream(responseInput)

    override var isConnected: Boolean = false
        private set

    /** Stream the engine writes commands TO. Test reads FROM this. */
    val sentCommandsStream: InputStream = commandInput

    /** Stream the test writes responses TO. Engine reads FROM [inputStream]. */
    val responseWriter: OutputStream = responseOutput

    override val inputStream: InputStream?
        get() = if (isConnected) responseInput else null

    override val outputStream: OutputStream?
        get() = if (isConnected) commandOutput else null

    override suspend fun connect(): Result<Unit> {
        isConnected = true
        return Result.success(Unit)
    }

    override fun disconnect() {
        isConnected = false
        try { commandInput.close() } catch (_: Exception) {}
        try { commandOutput.close() } catch (_: Exception) {}
        try { responseInput.close() } catch (_: Exception) {}
        try { responseOutput.close() } catch (_: Exception) {}
    }

    /** Write a simulated ELM327 response to the engine. */
    fun writeResponse(vararg lines: String) {
        val text = lines.joinToString("\r\n") + "\r\n>\r\n"
        responseOutput.write(text.toByteArray(Charsets.US_ASCII))
        responseOutput.flush()
    }

    /** Read the raw bytes the engine sent as a command string. */
    fun readSentCommand(): String {
        val sb = StringBuilder()
        // Read byte by byte until \r
        while (true) {
            val b = commandInput.read()
            if (b == -1) break
            val c = b.toChar()
            if (c == '\r') break
            if (c == '\n') continue
            sb.append(c)
        }
        return sb.toString()
    }
}
