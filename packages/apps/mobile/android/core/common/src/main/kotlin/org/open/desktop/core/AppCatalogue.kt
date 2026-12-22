package org.open.desktop.core

object AppCatalogue {
    fun search(
        apps: List<DesktopApp>,
        query: String,
    ): List<DesktopApp> {
        val normalized = query.trim().lowercase()
        if (normalized.isEmpty()) return apps.sortedBy { it.label.lowercase() }
        return apps
            .mapNotNull { app -> score(app, normalized)?.let(app::to) }
            .sortedWith(compareByDescending<Pair<DesktopApp, Int>> { it.second }.thenBy { it.first.label.lowercase() })
            .map { it.first }
    }

    fun score(
        app: DesktopApp,
        normalizedQuery: String,
    ): Int? {
        if (normalizedQuery.isBlank()) return 1
        val label = app.label.lowercase()
        val packageName = app.packageName.lowercase()
        return when {
            label == normalizedQuery -> 1_000
            label.startsWith(normalizedQuery) -> 700 - label.length
            label.split(' ', '-', '_').any { it.startsWith(normalizedQuery) } -> 520
            label.contains(normalizedQuery) -> 320 - label.indexOf(normalizedQuery)
            packageName.contains(normalizedQuery) -> 120
            else -> null
        }
    }

    fun sortedForLauncher(
        apps: List<DesktopApp>,
        query: String,
        recentLimit: Int = 6,
    ): List<DesktopApp> {
        val searched = search(apps, query)
        if (query.isNotBlank()) return searched
        val recent =
            searched
                .filter { it.lastLaunchedAt > 0L }
                .sortedByDescending { it.lastLaunchedAt }
                .take(recentLimit)
        val recentPackages = recent.map { it.packageName }.toSet()
        return recent +
            searched
                .filterNot { it.packageName in recentPackages }
                .sortedWith(compareByDescending<DesktopApp> { it.isFavorite }.thenBy { it.label.lowercase() })
    }

    fun mapAndroidCategory(category: Int): AppCategory =
        when (category) {
            CATEGORY_GAME, CATEGORY_AUDIO, CATEGORY_VIDEO, CATEGORY_IMAGE -> AppCategory.MEDIA
            CATEGORY_SOCIAL -> AppCategory.COMMUNICATION
            CATEGORY_PRODUCTIVITY -> AppCategory.PRODUCTIVITY
            else -> AppCategory.OTHER
        }

    private const val CATEGORY_GAME = 0
    private const val CATEGORY_AUDIO = 1
    private const val CATEGORY_VIDEO = 2
    private const val CATEGORY_IMAGE = 3
    private const val CATEGORY_SOCIAL = 4
    private const val CATEGORY_PRODUCTIVITY = 7
}
