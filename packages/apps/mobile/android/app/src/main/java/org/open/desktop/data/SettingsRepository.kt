package org.open.desktop.data

import android.content.Context
import android.net.Uri
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.open.desktop.core.AccentColour
import org.open.desktop.core.DesktopSettings
import org.open.desktop.core.TaskbarPosition
import org.open.desktop.core.ThemeMode
import org.open.desktop.core.WallpaperStyle
import org.open.desktop.core.Workspace

private val Context.desktopDataStore by preferencesDataStore(name = "opendesktop_settings")

class SettingsRepository(
    private val context: Context,
) {
    private object Keys {
        val themeMode = stringPreferencesKey("theme_mode")
        val taskbarPosition = stringPreferencesKey("taskbar_position")
        val taskbarVisible = booleanPreferencesKey("taskbar_visible")
        val clockVisible = booleanPreferencesKey("clock_visible")
        val desktopIconsVisible = booleanPreferencesKey("desktop_icons_visible")
        val doubleClickToOpen = booleanPreferencesKey("double_click_to_open")
        val iconSizeDp = intPreferencesKey("icon_size_dp")
        val desktopSpacingDp = intPreferencesKey("desktop_spacing_dp")
        val wallpaperStyle = stringPreferencesKey("wallpaper_style")
        val accentColour = stringPreferencesKey("accent_colour")
        val desktopScalingPercent = intPreferencesKey("desktop_scaling_percent")
        val reduceAnimations = booleanPreferencesKey("reduce_animations")
        val favourites = stringSetPreferencesKey("favourite_packages")
        val pinned = stringSetPreferencesKey("pinned_packages")
        val desktop = stringSetPreferencesKey("desktop_packages")
        val recents = stringPreferencesKey("recent_launches")
        val positions = stringPreferencesKey("icon_positions")
        val workspaces = stringPreferencesKey("workspaces")
        val activeWorkspace = stringPreferencesKey("active_workspace")
        val fileRoot = stringPreferencesKey("file_root_uri")
    }

    val state: Flow<PersistedDesktopState> =
        context.desktopDataStore.data.map { preferences ->
            PersistedDesktopState(
                settings =
                    DesktopSettings(
                        themeMode = enumValueOr(preferences[Keys.themeMode], ThemeMode.SYSTEM),
                        taskbarPosition = enumValueOr(preferences[Keys.taskbarPosition], TaskbarPosition.BOTTOM),
                        taskbarVisible = preferences[Keys.taskbarVisible] ?: true,
                        clockVisible = preferences[Keys.clockVisible] ?: true,
                        desktopIconsVisible = preferences[Keys.desktopIconsVisible] ?: true,
                        doubleClickToOpen = preferences[Keys.doubleClickToOpen] ?: true,
                        iconSizeDp = preferences[Keys.iconSizeDp] ?: 56,
                        desktopSpacingDp = preferences[Keys.desktopSpacingDp] ?: 18,
                        wallpaperStyle = enumValueOr(preferences[Keys.wallpaperStyle], WallpaperStyle.GRAPHITE),
                        accentColour = enumValueOr(preferences[Keys.accentColour], AccentColour.RED),
                        desktopScalingPercent = preferences[Keys.desktopScalingPercent] ?: 100,
                        reduceAnimations = preferences[Keys.reduceAnimations] ?: false,
                    ),
                favouritePackages = preferences[Keys.favourites] ?: emptySet(),
                pinnedPackages = preferences[Keys.pinned] ?: emptySet(),
                desktopPackages = preferences[Keys.desktop] ?: emptySet(),
                recentLaunches = parseLongMap(preferences[Keys.recents].orEmpty()),
                iconPositions = parsePositions(preferences[Keys.positions].orEmpty()),
                workspaces = parseWorkspaces(preferences[Keys.workspaces].orEmpty()),
                activeWorkspaceId = preferences[Keys.activeWorkspace] ?: "default",
                fileRootUri = preferences[Keys.fileRoot],
            )
        }

    suspend fun updateSettings(transform: (DesktopSettings) -> DesktopSettings) {
        context.desktopDataStore.edit { preferences ->
            val current =
                DesktopSettings(
                    themeMode = enumValueOr(preferences[Keys.themeMode], ThemeMode.SYSTEM),
                    taskbarPosition = enumValueOr(preferences[Keys.taskbarPosition], TaskbarPosition.BOTTOM),
                    taskbarVisible = preferences[Keys.taskbarVisible] ?: true,
                    clockVisible = preferences[Keys.clockVisible] ?: true,
                    desktopIconsVisible = preferences[Keys.desktopIconsVisible] ?: true,
                    doubleClickToOpen = preferences[Keys.doubleClickToOpen] ?: true,
                    iconSizeDp = preferences[Keys.iconSizeDp] ?: 56,
                    desktopSpacingDp = preferences[Keys.desktopSpacingDp] ?: 18,
                    wallpaperStyle = enumValueOr(preferences[Keys.wallpaperStyle], WallpaperStyle.GRAPHITE),
                    accentColour = enumValueOr(preferences[Keys.accentColour], AccentColour.RED),
                    desktopScalingPercent = preferences[Keys.desktopScalingPercent] ?: 100,
                    reduceAnimations = preferences[Keys.reduceAnimations] ?: false,
                )
            val next = transform(current)
            preferences[Keys.themeMode] = next.themeMode.name
            preferences[Keys.taskbarPosition] = next.taskbarPosition.name
            preferences[Keys.taskbarVisible] = next.taskbarVisible
            preferences[Keys.clockVisible] = next.clockVisible
            preferences[Keys.desktopIconsVisible] = next.desktopIconsVisible
            preferences[Keys.doubleClickToOpen] = next.doubleClickToOpen
            preferences[Keys.iconSizeDp] = next.iconSizeDp
            preferences[Keys.desktopSpacingDp] = next.desktopSpacingDp
            preferences[Keys.wallpaperStyle] = next.wallpaperStyle.name
            preferences[Keys.accentColour] = next.accentColour.name
            preferences[Keys.desktopScalingPercent] = next.desktopScalingPercent
            preferences[Keys.reduceAnimations] = next.reduceAnimations
        }
    }

    suspend fun toggleFavourite(packageName: String) = toggleInSet(Keys.favourites, packageName)

    suspend fun togglePinned(packageName: String) = toggleInSet(Keys.pinned, packageName)

    suspend fun toggleDesktop(packageName: String) = toggleInSet(Keys.desktop, packageName)

    suspend fun recordLaunch(
        packageName: String,
        timestamp: Long,
    ) {
        context.desktopDataStore.edit { preferences ->
            val current = parseLongMap(preferences[Keys.recents].orEmpty()).toMutableMap()
            current[packageName] = timestamp
            preferences[Keys.recents] =
                current.entries
                    .sortedByDescending { it.value }
                    .take(20)
                    .joinToString("\n") { "${it.key}:${it.value}" }
        }
    }

    suspend fun saveIconPositions(positions: Map<String, Pair<Int, Int>>) {
        context.desktopDataStore.edit { preferences ->
            preferences[Keys.positions] =
                positions.entries.joinToString("\n") { (packageName, position) ->
                    "$packageName:${position.first}:${position.second}"
                }
        }
    }

    suspend fun saveWorkspaces(
        workspaces: List<Workspace>,
        activeWorkspaceId: String,
    ) {
        context.desktopDataStore.edit { preferences ->
            preferences[Keys.workspaces] =
                workspaces.joinToString("\n") { workspace ->
                    listOf(
                        Uri.encode(workspace.id),
                        Uri.encode(workspace.name),
                        workspace.order.toString(),
                        workspace.desktopAppPackages.joinToString(",") { Uri.encode(it) },
                    ).joinToString("\t")
                }
            preferences[Keys.activeWorkspace] = activeWorkspaceId
        }
    }

    suspend fun setFileRoot(uri: String?) {
        context.desktopDataStore.edit { preferences ->
            if (uri == null) preferences.remove(Keys.fileRoot) else preferences[Keys.fileRoot] = uri
        }
    }

    suspend fun reset() {
        context.desktopDataStore.edit { it.clear() }
    }

    private suspend fun toggleInSet(
        key: androidx.datastore.preferences.core.Preferences.Key<Set<String>>,
        packageName: String,
    ) {
        context.desktopDataStore.edit { preferences ->
            val current = preferences[key] ?: emptySet()
            preferences[key] = if (packageName in current) current - packageName else current + packageName
        }
    }

    private inline fun <reified T : Enum<T>> enumValueOr(
        raw: String?,
        fallback: T,
    ): T = enumValues<T>().firstOrNull { it.name == raw } ?: fallback

    private fun parseLongMap(serialized: String): Map<String, Long> =
        serialized
            .lineSequence()
            .mapNotNull { line ->
                val index = line.lastIndexOf(':')
                if (index <= 0) null else line.substring(0, index) to (line.substring(index + 1).toLongOrNull() ?: return@mapNotNull null)
            }.toMap()

    private fun parsePositions(serialized: String): Map<String, Pair<Int, Int>> =
        serialized
            .lineSequence()
            .mapNotNull { line ->
                val parts = line.split(':')
                if (parts.size != 3) {
                    null
                } else {
                    val column = parts[1].toIntOrNull() ?: return@mapNotNull null
                    val row = parts[2].toIntOrNull() ?: return@mapNotNull null
                    parts[0] to (column to row)
                }
            }.toMap()

    private fun parseWorkspaces(serialized: String): List<Workspace> {
        val parsed =
            serialized
                .lineSequence()
                .mapNotNull { line ->
                    val parts = line.split('\t')
                    if (parts.size < 4) return@mapNotNull null
                    Workspace(
                        id = Uri.decode(parts[0]),
                        name = Uri.decode(parts[1]),
                        order = parts[2].toIntOrNull() ?: 0,
                        desktopAppPackages =
                            parts[3]
                                .split(',')
                                .filter { it.isNotBlank() }
                                .map(Uri::decode)
                                .toSet(),
                    )
                }.sortedBy { it.order }
                .toList()
        return parsed.ifEmpty { listOf(Workspace("default", "Workspace 1", 0)) }
    }
}
