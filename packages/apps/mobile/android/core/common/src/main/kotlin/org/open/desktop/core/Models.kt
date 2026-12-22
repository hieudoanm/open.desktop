package org.open.desktop.core

enum class AppCategory {
    PRODUCTIVITY,
    COMMUNICATION,
    MEDIA,
    WEB,
    FILES,
    SYSTEM,
    OTHER,
}

data class DesktopApp(
    val packageName: String,
    val activityName: String,
    val label: String,
    val category: AppCategory = AppCategory.OTHER,
    val isFavorite: Boolean = false,
    val isPinned: Boolean = false,
    val isOnDesktop: Boolean = false,
    val lastLaunchedAt: Long = 0L,
) {
    val launchKey: String = "$packageName/$activityName"
}

enum class ThemeMode { SYSTEM, LIGHT, DARK }

enum class TaskbarPosition { TOP, BOTTOM }

enum class AccentColour(
    val displayName: String,
) {
    RED("Red"),
    WHITE("White"),
}

enum class WallpaperStyle(
    val displayName: String,
) {
    ONYX("Onyx"),
    GRAPHITE("Graphite"),
    CARBON("Carbon"),
    SIGNAL("Signal"),
}

data class DesktopSettings(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val taskbarPosition: TaskbarPosition = TaskbarPosition.BOTTOM,
    val taskbarVisible: Boolean = true,
    val clockVisible: Boolean = true,
    val desktopIconsVisible: Boolean = true,
    val doubleClickToOpen: Boolean = true,
    val iconSizeDp: Int = 56,
    val desktopSpacingDp: Int = 18,
    val wallpaperStyle: WallpaperStyle = WallpaperStyle.GRAPHITE,
    val accentColour: AccentColour = AccentColour.RED,
    val desktopScalingPercent: Int = 100,
    val reduceAnimations: Boolean = false,
)

data class DisplaySnapshot(
    val id: Int,
    val name: String,
    val widthPx: Int,
    val heightPx: Int,
    val densityDpi: Int,
    val refreshRate: Float,
    val isPrimary: Boolean,
    val state: String,
) {
    val isExternal: Boolean = !isPrimary
    val aspectRatio: Float = if (heightPx == 0) 0f else widthPx.toFloat() / heightPx.toFloat()
}

enum class NetworkStatus { WIFI, CELLULAR, ETHERNET, VPN, OFFLINE, UNKNOWN }

data class SystemStatus(
    val batteryPercent: Int? = null,
    val charging: Boolean = false,
    val network: NetworkStatus = NetworkStatus.UNKNOWN,
    val externalDisplayConnected: Boolean = false,
    val notificationAccessEnabled: Boolean = false,
)

data class GridPosition(
    val column: Int,
    val row: Int,
)

data class Workspace(
    val id: String,
    val name: String,
    val order: Int,
    val desktopAppPackages: Set<String> = emptySet(),
)

data class NotificationEntry(
    val key: String,
    val packageName: String,
    val applicationLabel: String,
    val title: String,
    val text: String,
    val timestamp: Long,
)

sealed interface SearchResult {
    val title: String
    val subtitle: String
    val score: Int

    data class Application(
        val app: DesktopApp,
        override val score: Int,
    ) : SearchResult {
        override val title: String = app.label
        override val subtitle: String = app.packageName
    }

    data class Setting(
        val id: String,
        override val title: String,
        override val subtitle: String,
        override val score: Int,
    ) : SearchResult

    data class File(
        val uri: String,
        override val title: String,
        override val subtitle: String,
        override val score: Int,
    ) : SearchResult
}
