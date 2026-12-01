package com.pg.oneosui

import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification

class OneOsNotificationListener : NotificationListenerService() {
    override fun onListenerConnected() {
        super.onListenerConnected()
        refreshCount()
    }
    override fun onNotificationPosted(sbn: StatusBarNotification?) = refreshCount()
    override fun onNotificationRemoved(sbn: StatusBarNotification?) = refreshCount()

    private fun refreshCount() {
        notificationCount = try { activeNotifications?.size ?: 0 } catch (_: Exception) { 0 }
    }

    companion object {
        @Volatile var notificationCount: Int = 0
            private set
    }
}
