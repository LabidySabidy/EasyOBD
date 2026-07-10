package com.easyobd.logging

import android.content.Context
import java.io.File
import java.io.FileWriter
import java.io.PrintWriter
import java.io.StringWriter
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * File-based crash handler and event logger for in-field debugging.
 *
 * Writes uncaught exceptions to `files/crash-<timestamp>.txt` and
 * tagged event lines to `files/easyobd.log` (capped at ~500 KB, rolls over).
 */
object CrashLogger {

    private var logFile: File? = null
    private var originalHandler: Thread.UncaughtExceptionHandler? = null
    private val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS", Locale.US)
    private const val MAX_LOG_BYTES = 500_000L

    /** Initialize crash handling and open the event log file. Call once from Application.onCreate(). */
    fun init(context: Context) {
        logFile = File(context.filesDir, "easyobd.log")

        originalHandler = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, throwable ->
            // Write crash report before letting the app die
            writeCrashReport(context, throwable)

            // Pass to original handler (typically kills the process)
            originalHandler?.uncaughtException(thread, throwable)
        }
    }

    /** Append a tagged, timestamped line to the event log. */
    @Synchronized
    fun log(tag: String, message: String) {
        val file = logFile ?: return
        try {
            val line = "${dateFormat.format(Date())} $tag: $message\n"

            // Roll over if over limit
            if (file.length() + line.length > MAX_LOG_BYTES) {
                val backup = File(file.parent, "easyobd.log.1")
                backup.delete()
                file.renameTo(backup)
            }

            FileWriter(file, true).use { it.write(line) }
        } catch (_: Exception) {
            // Logging must never crash the app
        }
    }

    private fun writeCrashReport(context: Context, throwable: Throwable) {
        try {
            val timestamp = SimpleDateFormat("yyyyMMdd-HHmmss", Locale.US).format(Date())
            val crashFile = File(context.filesDir, "crash-$timestamp.txt")

            val sw = StringWriter()
            throwable.printStackTrace(PrintWriter(sw))

            FileWriter(crashFile).use { writer ->
                writer.write("EasyOBD Crash Report\n")
                writer.write("Time: ${dateFormat.format(Date())}\n")
                writer.write("Thread: ${Thread.currentThread().name}\n\n")
                writer.write(sw.toString())
            }
        } catch (_: Exception) {
            // Best-effort
        }
    }
}
