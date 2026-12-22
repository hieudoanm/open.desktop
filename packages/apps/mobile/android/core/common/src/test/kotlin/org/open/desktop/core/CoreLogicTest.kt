package org.open.desktop.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CoreLogicTest {
    private val apps =
        listOf(
            DesktopApp("org.example.mail", "Main", "Mail", category = AppCategory.COMMUNICATION),
            DesktopApp("org.example.maps", "Main", "Maps"),
            DesktopApp("org.example.markdown", "Main", "Markdown Editor", category = AppCategory.PRODUCTIVITY),
        )

    @Test
    fun searchRanksExactAndPrefixMatchesFirst() {
        assertEquals("Mail", AppCatalogue.search(apps, "mail").first().label)
        assertEquals("Markdown Editor", AppCatalogue.search(apps, "mark").first().label)
    }

    @Test
    fun emptySearchSortsAlphabetically() {
        assertEquals(listOf("Mail", "Maps", "Markdown Editor"), AppCatalogue.search(apps, "").map { it.label })
    }

    @Test
    fun gridPositionsWrapByColumnCount() {
        assertEquals(GridPosition(0, 0), DesktopGrid.positionForIndex(0, 4))
        assertEquals(GridPosition(3, 0), DesktopGrid.positionForIndex(3, 4))
        assertEquals(GridPosition(0, 1), DesktopGrid.positionForIndex(4, 4))
    }

    @Test
    fun nearestFreeGridPositionAvoidsOccupiedCells() {
        val occupied = setOf(GridPosition(0, 0), GridPosition(1, 0))
        assertEquals(
            GridPosition(2, 0),
            DesktopGrid.nearestFreePosition(GridPosition(0, 0), occupied, maxColumns = 3),
        )
    }

    @Test
    fun workspaceAssignmentMovesApplicationToSingleWorkspace() {
        val initial =
            listOf(
                Workspace("one", "One", 0),
                Workspace("two", "Two", 1),
            )
        val assigned = Workspaces.assignApp(Workspaces.assignApp(initial, "one", "app"), "two", "app")
        assertTrue(assigned.first { it.id == "one" }.desktopAppPackages.isEmpty())
        assertEquals(setOf("app"), assigned.first { it.id == "two" }.desktopAppPackages)
    }

    @Test
    fun shortcutConflictDetectionHandlesDistinctDefaultBindings() {
        assertTrue(ShortcutMap().conflicts().isEmpty())
        assertEquals(ShortcutAction.OPEN_SEARCH, ShortcutMap().actionFor(KeyCombination("k", ctrl = true)))
    }
}
