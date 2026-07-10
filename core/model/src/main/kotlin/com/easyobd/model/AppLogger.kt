package com.easyobd.model

/** Minimal logging interface so core modules can log without depending on app-layer file I/O. */
interface AppLogger {
    fun log(tag: String, message: String)
}

/** No-op logger for when no file logger is wired (tests, previews). */
object NoOpLogger : AppLogger {
    override fun log(tag: String, message: String) {}
}
