package org.open.desktop.ui

import android.app.Presentation
import android.hardware.display.DisplayManager
import android.os.Bundle
import android.view.Display
import android.view.Window
import androidx.activity.ComponentActivity
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.lifecycle.setViewTreeViewModelStoreOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import org.open.desktop.DesktopUiState
import org.open.desktop.DesktopViewModel

class ExternalDisplayPresentation(
    private val hostActivity: ComponentActivity,
    display: Display,
    private val viewModel: DesktopViewModel,
) : Presentation(hostActivity, display) {
    override fun onCreate(savedInstanceState: Bundle?) {
        requestWindowFeature(Window.FEATURE_NO_TITLE)
        super.onCreate(savedInstanceState)
        val composeView =
            ComposeView(hostActivity).apply {
                setViewTreeLifecycleOwner(hostActivity)
                setViewTreeViewModelStoreOwner(hostActivity)
                setViewTreeSavedStateRegistryOwner(hostActivity)
                setContent {
                    OpenDesktopApp(viewModel, enableExternalDisplayPresentation = false)
                }
            }
        setContentView(composeView)
    }
}

@Composable
fun ExternalDisplaySessionEffect(
    state: DesktopUiState,
    viewModel: DesktopViewModel,
) {
    val context = LocalContext.current
    val activity = context as? ComponentActivity
    val externalDisplay = state.displays.firstOrNull { it.isExternal }
    var presentation by remember { mutableStateOf<ExternalDisplayPresentation?>(null) }

    LaunchedEffect(externalDisplay?.id, activity) {
        presentation?.dismiss()
        presentation = null
        val displayId = externalDisplay?.id
        if (activity != null && displayId != null) {
            val displayManager = activity.getSystemService(DisplayManager::class.java)
            val display = displayManager?.getDisplay(displayId)
            if (display != null && (display.flags and Display.FLAG_PRESENTATION) != 0) {
                presentation =
                    ExternalDisplayPresentation(activity, display, viewModel).also { next ->
                        runCatching { next.show() }
                    }
            }
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            presentation?.dismiss()
            presentation = null
        }
    }
}
