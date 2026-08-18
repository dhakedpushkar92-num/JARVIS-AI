package com.jarvis.ai.service

import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class JarvisNotificationListener : NotificationListenerService() {

    companion object {
        private val _notifications = MutableStateFlow<List<JarvisNotification>>(emptyList())
        val notifications: StateFlow<List<JarvisNotification>> = _notifications
        var instance: JarvisNotificationListener? = null
    }

    override fun onListenerConnected() {
        super.onListenerConnected()
        instance = this
    }

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        sbn?.let { notification ->
            val extras = notification.notification.extras
            val title = extras.getString("android.title") ?: ""
            val text = extras.getCharSequence("android.text")?.toString() ?: ""
            val packageName = notification.packageName

            if (title.isNotBlank() || text.isNotBlank()) {
                val newNotification = JarvisNotification(
                    id = notification.id.toString(),
                    packageName = packageName,
                    title = title,
                    text = text,
                    timestamp = notification.postTime
                )
                val current = _notifications.value.toMutableList()
                current.add(0, newNotification)
                if (current.size > 50) current.removeAt(current.size - 1)
                _notifications.value = current
            }
        }
    }

    override fun onNotificationRemoved(sbn: StatusBarNotification?) {
        sbn?.let { notification ->
            _notifications.value = _notifications.value.filter {
                it.id != notification.id.toString()
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        instance = null
    }
}

data class JarvisNotification(
    val id: String,
    val packageName: String,
    val title: String,
    val text: String,
    val timestamp: Long
)
