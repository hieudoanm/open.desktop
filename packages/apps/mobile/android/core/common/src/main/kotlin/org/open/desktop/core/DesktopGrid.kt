package org.open.desktop.core

object DesktopGrid {
    fun columnsForWidth(
        widthDp: Int,
        cellWidthDp: Int,
    ): Int {
        if (widthDp <= 0 || cellWidthDp <= 0) return 1
        return (widthDp / cellWidthDp).coerceAtLeast(1)
    }

    fun positionForIndex(
        index: Int,
        columns: Int,
    ): GridPosition {
        val safeColumns = columns.coerceAtLeast(1)
        val safeIndex = index.coerceAtLeast(0)
        return GridPosition(
            column = safeIndex % safeColumns,
            row = safeIndex / safeColumns,
        )
    }

    fun nearestFreePosition(
        desired: GridPosition,
        occupied: Set<GridPosition>,
        maxColumns: Int,
        maxRows: Int = 100,
    ): GridPosition {
        val columns = maxColumns.coerceAtLeast(1)
        val startColumn = desired.column.coerceIn(0, columns - 1)
        val startRow = desired.row.coerceAtLeast(0)
        for (row in startRow until maxRows) {
            for (column in 0 until columns) {
                val candidate = GridPosition(column, row)
                if (candidate !in occupied) return candidate
            }
        }
        return GridPosition(startColumn, startRow)
    }

    fun clampIconSize(sizeDp: Int): Int = sizeDp.coerceIn(40, 96)

    fun clampScaling(percent: Int): Int = percent.coerceIn(75, 150)
}
