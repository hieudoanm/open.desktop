package org.open.desktop

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import org.open.desktop.ui.OpenDesktopApp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val container = (application as OpenDesktopApplication).container
        setContent {
            val desktopViewModel: DesktopViewModel = viewModel(factory = DesktopViewModel.factory(container))
            OpenDesktopApp(desktopViewModel)
        }
    }
}
