package org.open.desktop.core

object Workspaces {
    fun create(
        existing: List<Workspace>,
        id: String,
        name: String? = null,
    ): List<Workspace> {
        val order = (existing.maxOfOrNull { it.order } ?: -1) + 1
        return existing +
            Workspace(
                id = id,
                name = name?.takeIf { it.isNotBlank() } ?: "Workspace ${order + 1}",
                order = order,
            )
    }

    fun rename(
        existing: List<Workspace>,
        id: String,
        name: String,
    ): List<Workspace> = existing.map { if (it.id == id) it.copy(name = name.ifBlank { it.name }) else it }

    fun assignApp(
        existing: List<Workspace>,
        workspaceId: String,
        packageName: String,
    ): List<Workspace> =
        existing.map { workspace ->
            val without = workspace.copy(desktopAppPackages = workspace.desktopAppPackages - packageName)
            if (workspace.id == workspaceId) without.copy(desktopAppPackages = without.desktopAppPackages + packageName) else without
        }

    fun remove(
        existing: List<Workspace>,
        id: String,
    ): List<Workspace> = existing.filterNot { it.id == id }.mapIndexed { index, workspace -> workspace.copy(order = index) }
}
