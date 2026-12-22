package org.open.desktop.data

import android.content.Context

class AppContainer(
    context: Context,
) {
    val applicationContext: Context = context.applicationContext
    val settingsRepository = SettingsRepository(context.applicationContext)
    val installedAppsRepository = InstalledAppsRepository(context.applicationContext)
    val displayRepository = DisplayRepository(context.applicationContext)
    val systemStatusRepository = SystemStatusRepository(context.applicationContext)
    val fileRepository = FileRepository(context.applicationContext)
    val notificationRepository = NotificationRepository(context.applicationContext)
    val clipboardRepository = ClipboardRepository(context.applicationContext)
}
