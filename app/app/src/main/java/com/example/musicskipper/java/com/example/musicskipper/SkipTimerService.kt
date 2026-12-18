package com.example.musicskipper

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import androidx.core.app.NotificationCompat

class SkipTimerService : Service() {

    private val handler = Handler(Looper.getMainLooper())
    private var remainingSeconds: Int = 0
    private var isRunning: Boolean = false

    private val tickRunnable = object : Runnable {
        override fun run() {
            if (!isRunning) return
            if (remainingSeconds > 1) {
                remainingSeconds--
                updateNotification()
                handler.postDelayed(this, 1000L)
            } else {
                isRunning = false
                SkipNotificationListener.skipToNext(this@SkipTimerService)
                stopForeground(STOP_FOREGROUND_REMOVE)
                stopSelf()
            }
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_STOP -> {
                stopTimer()
                return START_NOT_STICKY
            }
            else -> {
                val seconds = intent?.getIntExtra(EXTRA_SECONDS, 0) ?: 0
                if (seconds <= 0) {
                    stopSelf()
                    return START_NOT_STICKY
                }
                startTimer(seconds)
            }
        }
        return START_STICKY
    }

    private fun startTimer(seconds: Int) {
        handler.removeCallbacks(tickRunnable)
        remainingSeconds = seconds
        isRunning = true
        createChannelIfNeeded()
        startForeground(NOTIFICATION_ID, buildNotification())
        handler.postDelayed(tickRunnable, 1000L)
    }

    private fun stopTimer() {
        isRunning = false
        handler.removeCallbacks(tickRunnable)
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    private fun updateNotification() {
        val manager = getSystemService(NotificationManager::class.java)
        manager.notify(NOTIFICATION_ID, buildNotification())
    }

    private fun buildNotification(): Notification {
        val mins = remainingSeconds / 60
        val secs = remainingSeconds % 60
        val timeText = String.format("%02d:%02d", mins, secs)

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("Music Skipper")
            .setContentText("Next track in $timeText")
            .setSmallIcon(android.R.drawable.ic_media_next)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .build()
    }

    private fun createChannelIfNeeded() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Skip Timer",
                NotificationManager.IMPORTANCE_LOW
            )
            val manager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(channel)
        }
    }

    override fun onDestroy() {
        handler.removeCallbacks(tickRunnable)
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    companion object {
        const val CHANNEL_ID = "skip_timer_channel"
        const val NOTIFICATION_ID = 1001
        const val EXTRA_SECONDS = "extra_seconds"
        const val ACTION_STOP = "action_stop"

        fun start(context: Context, seconds: Int) {
            val intent = Intent(context, SkipTimerService::class.java).apply {
                putExtra(EXTRA_SECONDS, seconds)
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(intent)
            } else {
                context.startService(intent)
            }
        }

        fun stop(context: Context) {
            val intent = Intent(context, SkipTimerService::class.java).apply {
                action = ACTION_STOP
            }
            context.startService(intent)
        }
    }
}

