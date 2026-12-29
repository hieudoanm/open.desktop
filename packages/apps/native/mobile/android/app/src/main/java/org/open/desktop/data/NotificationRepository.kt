package org.open.desktop.data

import android.content.Context
import android.content.Intent
import android.provider.Settings
import kotlinx.coroutines.flow.StateFlow
import org.open.desktop.core.NotificationEntry
import org.open.desktop.notifications.NotificationCenter

class NotificationRepository(
    private val context: Context,
) {
    val notifications: StateFlow<List<NotificationEntry>> = NotificationCenter.notifications

    fun notificationAccessEnabled(): Boolean {
        val enabledListeners = Settings.Secure.getString(context.contentResolver, "enabled_notification_listeners").orEmpty()
        return enabledListeners.split(':').any { it.contains(context.packageName) }
    }

    fun notificationAccessSettingsIntent(): Intent = Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)

    fun clearLocalNotifications() = NotificationCenter.clear()

    fun dismiss(key: String) = NotificationCenter.dismiss(key)
}
