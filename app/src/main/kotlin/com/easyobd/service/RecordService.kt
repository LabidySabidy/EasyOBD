package com.easyobd.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.easyobd.MainActivity
import com.easyobd.R
import com.easyobd.core.data.repository.RecordingManager
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

/**
 * Foreground service for active OBD recording sessions.
 *
 * - Keeps the recording alive when the app is backgrounded
 * - Shows a persistent notification with elapsed time and sample count
 * - Type: dataSync (Android 14+) or connectedDevice
 */
@AndroidEntryPoint
class RecordService : Service() {

    @Inject lateinit var recordingManager: RecordingManager

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private var stateJob: Job? = null

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel(this)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_STOP -> {
                recordingManager.stopRecording()
                stopForeground(STOP_FOREGROUND_REMOVE)
                stopSelf()
                return START_NOT_STICKY
            }
            else -> {
                val notification = buildNotification("Recording...", 0, 0)
                startForeground(NOTIFICATION_ID, notification)
                observeState()
                return START_STICKY
            }
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        super.onDestroy()
        stateJob?.cancel()
        scope.cancel()
    }

    private fun observeState() {
        stateJob?.cancel()
        stateJob = scope.launch {
            recordingManager.state.collectLatest { state ->
                val notification = when (state.phase) {
                    RecordingManager.Phase.RECORDING -> {
                        buildNotification(
                            title = "Recording",
                            elapsedMs = state.elapsedMs,
                            sampleCount = state.sampleCount
                        )
                    }
                    RecordingManager.Phase.ERROR -> {
                        buildNotification(
                            title = "Recording error: ${state.errorMessage}",
                            elapsedMs = state.elapsedMs,
                            sampleCount = state.sampleCount
                        )
                    }
                    else -> {
                        // Not recording anymore — stop self
                        stopForeground(STOP_FOREGROUND_REMOVE)
                        stopSelf()
                        return@collectLatest
                    }
                }
                (getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager)
                    .notify(NOTIFICATION_ID, notification)
            }
        }
    }

    private fun buildNotification(
        title: String,
        elapsedMs: Long,
        sampleCount: Long
    ): Notification {
        val elapsed = formatElapsed(elapsedMs)

        val pendingIntent = PendingIntent.getActivity(
            this,
            0,
            Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val stopIntent = PendingIntent.getService(
            this,
            1,
            Intent(this, RecordService::class.java).apply { action = ACTION_STOP },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle(title)
            .setContentText("$elapsed · $sampleCount samples")
            .setSmallIcon(android.R.drawable.ic_media_play) // placeholder
            .setOngoing(true)
            .setContentIntent(pendingIntent)
            .addAction(android.R.drawable.ic_media_pause, "Stop", stopIntent)
            .setForegroundServiceBehavior(NotificationCompat.FOREGROUND_SERVICE_IMMEDIATE)
            .build()
    }

    private fun formatElapsed(ms: Long): String {
        val totalSec = ms / 1000
        val min = totalSec / 60
        val sec = totalSec % 60
        return "%d:%02d".format(min, sec)
    }

    companion object {
        private const val CHANNEL_ID = "easyobd_recording"
        private const val NOTIFICATION_ID = 1001
        private const val ACTION_STOP = "com.easyobd.action.STOP_RECORDING"

        fun createNotificationChannel(context: Context) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val channel = NotificationChannel(
                    CHANNEL_ID,
                    "EasyOBD Recording",
                    NotificationManager.IMPORTANCE_LOW
                ).apply {
                    description = "Shown during active OBD recording sessions"
                    setShowBadge(false)
                }
                val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
                nm.createNotificationChannel(channel)
            }
        }
    }
}
