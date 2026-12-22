package org.open.desktop.notifications

import android.app.Notification
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.open.desktop.core.NotificationEntry

class OpenDesktopNotificationListenerService : NotificationListenerService() {
    override fun onListenerConnected() {
        instance = this
        refreshActiveNotifications()
    }

    override fun onListenerDisconnected() {
        if (instance === this) instance = null
    }

    override fun onNotificationPosted(sbn: StatusBarNotification) {
        NotificationCenter.upsert(sbn.toEntry())
    }

    override fun onNotificationRemoved(sbn: StatusBarNotification) {
        NotificationCenter.remove(sbn.key)
    }

    private fun refreshActiveNotifications() {
        runCatching { activeNotifications.orEmpty().map { it.toEntry() } }
            .onSuccess(NotificationCenter::replaceAll)
    }

    private fun StatusBarNotification.toEntry(): NotificationEntry {
        val extras = notification.extras
        val title = extras.getCharSequence(Notification.EXTRA_TITLE)?.toString().orEmpty()
        val text = extras.getCharSequence(Notification.EXTRA_TEXT)?.toString().orEmpty()
        val label =
            runCatching {
                val info = packageManager.getApplicationInfo(packageName, 0)
                packageManager.getApplicationLabel(info).toString()
            }.getOrDefault(packageName)
        return NotificationEntry(
            key = key,
            packageName = packageName,
            applicationLabel = label,
            title = title.ifBlank { label },
            text = text,
            timestamp = postTime,
        )
    }

    companion object {
        private var instance: OpenDesktopNotificationListenerService? = null

        fun cancelNotification(key: String) {
            instance?.cancelNotification(key)
        }
    }
}

object NotificationCenter {
    private val _notifications = MutableStateFlow<List<NotificationEntry>>(emptyList())
    val notifications: StateFlow<List<NotificationEntry>> = _notifications.asStateFlow()

    fun upsert(entry: NotificationEntry) {
        _notifications.value =
            (_notifications.value.filterNot { it.key == entry.key } + entry)
                .sortedByDescending { it.timestamp }
    }

    fun remove(key: String) {
        _notifications.value = _notifications.value.filterNot { it.key == key }
    }

    fun replaceAll(entries: List<NotificationEntry>) {
        _notifications.value = entries.sortedByDescending { it.timestamp }
    }

    fun clear() {
        _notifications.value = emptyList()
    }

    fun dismiss(key: String) {
        OpenDesktopNotificationListenerService.cancelNotification(key)
        remove(key)
    }
}
