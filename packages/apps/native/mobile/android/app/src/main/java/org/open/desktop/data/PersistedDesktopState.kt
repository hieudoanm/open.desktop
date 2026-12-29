package org.open.desktop.data

import org.open.desktop.core.DesktopSettings
import org.open.desktop.core.Workspace

data class PersistedDesktopState(
    val settings: DesktopSettings = DesktopSettings(),
    val favouritePackages: Set<String> = emptySet(),
    val pinnedPackages: Set<String> = emptySet(),
    val desktopPackages: Set<String> = emptySet(),
    val recentLaunches: Map<String, Long> = emptyMap(),
    val iconPositions: Map<String, Pair<Int, Int>> = emptyMap(),
    val workspaces: List<Workspace> = listOf(Workspace("default", "Workspace 1", 0)),
    val activeWorkspaceId: String = "default",
    val fileRootUri: String? = null,
)
