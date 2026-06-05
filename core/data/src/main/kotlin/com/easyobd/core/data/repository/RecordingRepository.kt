package com.easyobd.core.data.repository

import com.easyobd.core.database.dao.ReadingDao
import com.easyobd.core.database.dao.SessionDao
import com.easyobd.core.database.entity.ReadingEntity
import com.easyobd.core.database.entity.SessionEntity
import com.easyobd.model.Pid
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Manages buffered persistence of readings during an active recording session.
 *
 * Strategy:
 * - Readings buffered in-memory (ArrayDeque, max 200 for UI preview)
 * - Auto-flush every [FLUSH_INTERVAL_MS] or [FLUSH_BATCH_SIZE] readings
 * - On stop: final flush + session metadata update
 * - Crash-safe: last committed flush survives; unflushed buffer is lost
 */
@Singleton
class RecordingRepository @Inject constructor(
    private val sessionDao: SessionDao,
    private val readingDao: ReadingDao
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val bufferMutex = Mutex()

    private val buffer = ArrayDeque<ReadingEntity>(BUFFER_CAPACITY)
    private var flushJob: Job? = null
    private var sessionId: Long = 0
    private var totalCount: Int = 0

    /** Whether a recording session is currently active. */
    val isRecording: Boolean get() = sessionId != 0L

    /**
     * Start a new recording session. Creates the session row and starts
     * the auto-flush timer. Returns the new session ID.
     */
    suspend fun startSession(
        vehicleId: Long,
        channels: List<Pid>,
        alignmentSpecId: Long? = null,
        suspensionSpecId: Long? = null
    ): Long {
        val channelJson = channels.joinToString(",") { it.name }
        val session = SessionEntity(
            vehicleId = vehicleId,
            startedAt = System.currentTimeMillis(),
            channelSetJson = "[$channelJson]",
            alignmentSpecId = alignmentSpecId,
            suspensionSpecId = suspensionSpecId
        )
        sessionId = sessionDao.insert(session)
        totalCount = 0
        buffer.clear()
        startFlushTimer()
        return sessionId
    }

    /**
     * Buffer a reading for batch persistence. Thread-safe.
     * If buffer exceeds [BUFFER_CAPACITY], oldest reading is dropped (ring-buffer behavior
     * for UI preview; all readings are persisted on flush regardless).
     */
    suspend fun buffer(reading: ReadingEntity) {
        bufferMutex.withLock {
            buffer.addLast(reading)
            if (buffer.size > BUFFER_CAPACITY) {
                buffer.removeFirst()
            }
            totalCount++

            if (buffer.size >= FLUSH_BATCH_SIZE) {
                flush()
            }
        }
    }

    /** Get the most recent buffered readings for UI preview. */
    suspend fun getRecentReadings(limit: Int = 200): List<ReadingEntity> {
        return bufferMutex.withLock {
            buffer.takeLast(limit.coerceAtMost(buffer.size))
        }
    }

    /**
     * Stop recording: flush remaining buffer, finalize session metadata.
     */
    suspend fun stopSession() {
        flushJob?.cancel()
        flushJob = null

        flush()

        val endedAt = System.currentTimeMillis()
        sessionDao.finalize(sessionId, endedAt, totalCount)

        sessionId = 0
        totalCount = 0
        buffer.clear()
    }

    // ── Internal ──

    private suspend fun flush() {
        if (buffer.isEmpty()) return

        val batch = buffer.toList()
        buffer.clear()

        readingDao.insertAll(batch.map { it.copy(sessionId = sessionId) })
    }

    private fun startFlushTimer() {
        flushJob?.cancel()
        flushJob = scope.launch {
            while (isActive) {
                delay(FLUSH_INTERVAL_MS)
                bufferMutex.withLock {
                    if (buffer.isNotEmpty()) {
                        flush()
                    }
                }
            }
        }
    }

    companion object {
        private const val FLUSH_BATCH_SIZE = 50
        private const val FLUSH_INTERVAL_MS = 5_000L
        private const val BUFFER_CAPACITY = 200
    }
}
