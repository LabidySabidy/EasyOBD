package com.easyobd.core.obd

import com.easyobd.core.obd.transport.ElmTransport
import com.easyobd.model.Pid
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withTimeout
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.OutputStreamWriter

/**
 * Serializing ELM327 command executor — one command at a time.
 *
 * Protocol: send AT/ST/OBD command terminated with `\r`, read response
 * lines until the `>` prompt, return lines. Handles echo stripping,
 * multi-line responses, and error codes.
 */
class Elm327CommandEngine(
    private val transport: ElmTransport,
    private val commandTimeoutMs: Long = 2000
) {
    private val mutex = Mutex()

    private var reader: BufferedReader? = null
    private var writer: OutputStreamWriter? = null

    /**
     * Execute a raw ELM327 command string (e.g. "ATZ", "010C").
     * Returns the response lines with echo, prompt, and blank lines stripped.
     * Throws [Elm327Exception] on timeout or I/O error.
     */
    suspend fun execute(command: String): List<String> = mutex.withLock {
        withTimeout(commandTimeoutMs) {
            val w = writer ?: throw Elm327Exception("Transport not open")
            val r = reader ?: throw Elm327Exception("Transport not open")

            w.write("$command\r")
            w.flush()

            val lines = mutableListOf<String>()

            while (true) {
                if (!r.ready()) {
                    kotlinx.coroutines.delay(10)
                    continue
                }
                val line = r.readLine() ?: break
                val trimmed = line.trim()

                if (trimmed == ">") break           // prompt
                if (trimmed == command) continue    // echo
                if (trimmed.isEmpty()) continue     // blank
                if (trimmed == "SEARCHING...") continue
                if (trimmed.startsWith("SEARCHING")) continue
                if (trimmed == "STOPPED") {
                    throw Elm327Exception("Adapter returned STOPPED")
                }
                if (trimmed == "?") {
                    throw Elm327Exception("Unknown command: $command")
                }
                if (trimmed == "NO DATA") {
                    throw Elm327Exception("NO DATA for command: $command")
                }
                if (trimmed == "UNABLE TO CONNECT") {
                    throw Elm327Exception("Unable to connect to vehicle")
                }
                if (trimmed == "BUS INIT: ERROR") {
                    throw Elm327Exception("Bus initialization error")
                }
                if (trimmed == "CAN ERROR") {
                    throw Elm327Exception("CAN bus error")
                }

                lines.add(trimmed)
            }

            lines
        }
    }

    /**
     * Open I/O wrappers on the transport. Must be called after transport.connect().
     */
    fun open() {
        val input = transport.inputStream
            ?: throw Elm327Exception("Transport input stream is null")
        val output = transport.outputStream
            ?: throw Elm327Exception("Transport output stream is null")

        reader = BufferedReader(InputStreamReader(input, Charsets.US_ASCII))
        writer = OutputStreamWriter(output, Charsets.US_ASCII)
    }

    /** Close I/O wrappers. Idempotent. */
    fun close() {
        reader?.close()
        writer?.close()
        reader = null
        writer = null
    }

    companion object {

        // ── Mode 01 PID request builder ──

        /** Build a Mode 01 request string for a single PID, e.g. "010C" for RPM. */
        fun mode01Request(pid: Pid): String {
            val hex = pid.hex.toString(16).uppercase().padStart(2, '0')
            return "01$hex"
        }

        // ── Mode 01 response parser ──

        /**
         * Parse a Mode 01 response line and extract the computed value.
         *
         * Response format: `41 <PID> <A> [<B> [<C> [<D>]]]`
         * The formula to compute the value depends on the PID per SAE J1979.
         */
        fun parseMode01Response(pid: Pid, responseLines: List<String>): Double? {
            // Find the response line that starts with "41 <pid_hex>"
            val pidHex = pid.hex.toString(16).uppercase().padStart(2, '0')
            val prefix = "41 $pidHex"
            val dataLine = responseLines.firstOrNull { line ->
                line.trim().uppercase().startsWith(prefix)
            } ?: return null

            val parts = dataLine.trim().split("\\s+".toRegex())
            if (parts.size < 3) return null

            val bytes = parts.drop(2).map { it.toInt(16) }

            return when (pid) {
                Pid.RPM -> if (bytes.size >= 2) (bytes[0] * 256 + bytes[1]) / 4.0 else null
                Pid.COOLANT_TEMP -> if (bytes.isNotEmpty()) bytes[0] - 40.0 else null
                Pid.VEHICLE_SPEED -> if (bytes.isNotEmpty()) bytes[0].toDouble() else null
                Pid.THROTTLE_POSITION -> if (bytes.isNotEmpty()) bytes[0] * 100.0 / 255.0 else null
                Pid.CALCULATED_LOAD -> if (bytes.isNotEmpty()) bytes[0] * 100.0 / 255.0 else null
                Pid.MAF -> if (bytes.size >= 2) (bytes[0] * 256 + bytes[1]) / 100.0 else null
                Pid.TIMING_ADVANCE -> if (bytes.isNotEmpty()) bytes[0] / 2.0 - 64.0 else null
                Pid.INTAKE_AIR_TEMP -> if (bytes.isNotEmpty()) bytes[0] - 40.0 else null
                Pid.INTAKE_MAP -> if (bytes.isNotEmpty()) bytes[0].toDouble() else null
                Pid.STFT_BANK1 -> if (bytes.isNotEmpty()) (bytes[0] - 128) * 100.0 / 128.0 else null
                Pid.LTFT_BANK1 -> if (bytes.isNotEmpty()) (bytes[0] - 128) * 100.0 / 128.0 else null
                Pid.STFT_BANK2 -> if (bytes.isNotEmpty()) (bytes[0] - 128) * 100.0 / 128.0 else null
                Pid.LTFT_BANK2 -> if (bytes.isNotEmpty()) (bytes[0] - 128) * 100.0 / 128.0 else null
                Pid.FUEL_PRESSURE -> if (bytes.isNotEmpty()) bytes[0] * 3.0 else null
                Pid.O2_SENSOR_B1S1 -> if (bytes.isNotEmpty()) bytes[0] / 200.0 else null
                Pid.O2_SENSOR_B1S2 -> if (bytes.isNotEmpty()) bytes[0] / 200.0 else null
                Pid.O2_SENSOR_B2S1 -> if (bytes.isNotEmpty()) bytes[0] / 200.0 else null
                Pid.O2_SENSOR_B2S2 -> if (bytes.isNotEmpty()) bytes[0] / 200.0 else null
                Pid.FUEL_LEVEL -> if (bytes.isNotEmpty()) bytes[0] * 100.0 / 255.0 else null
                Pid.BAROMETRIC_PRESSURE -> if (bytes.isNotEmpty()) bytes[0].toDouble() else null
                Pid.AMBIENT_AIR_TEMP -> if (bytes.isNotEmpty()) bytes[0] - 40.0 else null
                Pid.ENGINE_RUNTIME -> if (bytes.size >= 2) (bytes[0] * 256 + bytes[1]).toDouble() else null
                Pid.DISTANCE_WITH_MIL -> if (bytes.size >= 2) (bytes[0] * 256 + bytes[1]).toDouble() else null
                Pid.OBD_STANDARD -> if (bytes.isNotEmpty()) bytes[0].toDouble() else null
            }
        }

        // ── Handshake sequence ──

        /** The standard ELM327 init handshake. */
        val HANDSHAKE_SEQUENCE = listOf(
            "ATZ",    // Reset
            "ATE0",   // Echo off
            "ATL0",   // Linefeeds off
            "ATH0",   // Headers off
            "ATSP0",  // Auto protocol detect
            "0100"    // Supported PIDs 01-20
        )
    }
}

class Elm327Exception(message: String) : Exception(message)
