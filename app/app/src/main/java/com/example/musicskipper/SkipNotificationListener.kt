package com.example.musicskipper

import android.content.ComponentName
import android.content.Context
import android.media.session.MediaController
import android.media.session.MediaSessionManager
import android.service.notification.NotificationListenerService

class SkipNotificationListener : NotificationListenerService() {

    companion object {
        @Volatile
        var activeControllers: List<MediaController> = emptyList()

        fun skipToNext(context: Context): Boolean {
            val component = ComponentName(context, SkipNotificationListener::class.java)
            runCatching {
                val manager = context.getSystemService(MediaSessionManager::class.java)
                val controllers = try {
                    manager.getActiveSessions(component)
                } catch (_: SecurityException) {
                    activeControllers
                }
                controllers.firstOrNull()?.transportControls?.skipToNext()
            }
            return true
        }
    }

    override fun onListenerConnected() {
        super.onListenerConnected()
        updateControllers()
    }

    override fun onNotificationPosted(sbn: android.service.notification.StatusBarNotification?) {
        updateControllers()
    }

    private fun updateControllers() {
        val component = ComponentName(this, SkipNotificationListener::class.java)
        runCatching {
            val manager = getSystemService(MediaSessionManager::class.java)
            activeControllers = manager.getActiveSessions(component)
        }
    }
}
