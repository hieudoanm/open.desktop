package org.open.desktop.data

import android.content.Context
import android.hardware.display.DisplayManager
import android.view.Display
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import org.open.desktop.core.DisplaySnapshot

class DisplayRepository(
    private val context: Context,
) {
    fun displays(): Flow<List<DisplaySnapshot>> =
        callbackFlow {
            val displayManager = context.getSystemService(DisplayManager::class.java)
            if (displayManager == null) {
                trySend(emptyList())
                close()
                return@callbackFlow
            }

            fun publish() {
                trySend(displayManager.displays.map(::snapshotOf))
            }

            val listener =
                object : DisplayManager.DisplayListener {
                    override fun onDisplayAdded(displayId: Int) = publish()

                    override fun onDisplayRemoved(displayId: Int) = publish()

                    override fun onDisplayChanged(displayId: Int) = publish()
                }

            displayManager.registerDisplayListener(listener, null)
            publish()
            awaitClose { displayManager.unregisterDisplayListener(listener) }
        }

    fun currentDisplays(): List<DisplaySnapshot> =
        context
            .getSystemService(DisplayManager::class.java)
            ?.displays
            ?.map(::snapshotOf)
            .orEmpty()

    private fun snapshotOf(display: Display): DisplaySnapshot {
        val mode = display.mode
        return DisplaySnapshot(
            id = display.displayId,
            name = display.name ?: if (display.displayId == Display.DEFAULT_DISPLAY) "Built-in display" else "Display ${display.displayId}",
            widthPx = mode?.physicalWidth ?: 0,
            heightPx = mode?.physicalHeight ?: 0,
            densityDpi = context.resources.displayMetrics.densityDpi,
            refreshRate = mode?.refreshRate ?: display.refreshRate,
            isPrimary = display.displayId == Display.DEFAULT_DISPLAY,
            state = displayState(display.state),
        )
    }

    private fun displayState(state: Int): String =
        when (state) {
            Display.STATE_ON -> "On"
            Display.STATE_OFF -> "Off"
            Display.STATE_DOZE -> "Doze"
            Display.STATE_DOZE_SUSPEND -> "Doze suspended"
            Display.STATE_ON_SUSPEND -> "On suspended"
            Display.STATE_UNKNOWN -> "Unknown"
            else -> "State $state"
        }
}
