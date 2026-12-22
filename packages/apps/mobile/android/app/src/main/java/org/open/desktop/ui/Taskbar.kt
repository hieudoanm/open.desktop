package org.open.desktop.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import org.open.desktop.DesktopUiState
import org.open.desktop.DesktopViewModel
import java.text.SimpleDateFormat
import java.util.Date

@Composable
fun Taskbar(
    state: DesktopUiState,
    viewModel: DesktopViewModel,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier =
            modifier
                .fillMaxWidth()
                .height(56.dp),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
        tonalElevation = 4.dp,
    ) {
        Row(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceEvenly,
        ) {
            TaskbarIconButton(
                imageVector = Icons.Default.Apps,
                description = "Open application launcher",
                selected = state.launcherOpen,
                onClick = viewModel::toggleLauncher,
            )
            TaskbarIconButton(
                imageVector = Icons.Default.Search,
                description = "Open desktop search",
                selected = state.globalSearchOpen,
                onClick = viewModel::openGlobalSearch,
            )
            TaskbarIconButton(
                imageVector = Icons.Default.Notifications,
                description = "Open notification centre",
                selected = state.notificationsOpen,
                onClick = viewModel::openNotifications,
            )
            TaskbarIconButton(
                imageVector = Icons.Default.Folder,
                description = "Open file manager",
                selected = state.filesOpen,
                onClick = viewModel::openFiles,
            )
            TaskbarIconButton(
                imageVector = Icons.Default.Settings,
                description = "Open desktop settings",
                selected = state.settingsOpen,
                onClick = viewModel::openSettings,
            )
        }
    }
}

@Composable
private fun TaskbarIconButton(
    imageVector: ImageVector,
    description: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Box(
        modifier =
            Modifier
                .fillMaxHeight()
                .width(44.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.18f) else Color.Transparent)
                .clickable(onClick = onClick)
                .semantics { contentDescription = description },
        contentAlignment = Alignment.Center,
    ) {
        Icon(imageVector, contentDescription = null, tint = MaterialTheme.colorScheme.onSurface)
    }
}

@Composable
fun Clock() {
    val now by produceState(initialValue = System.currentTimeMillis()) {
        while (true) {
            value = System.currentTimeMillis()
            delay(1_000)
        }
    }
    val locale = LocalLocale.current.platformLocale
    val time = SimpleDateFormat("HH:mm", locale).format(Date(now))
    val date = SimpleDateFormat("EEE d MMM", locale).format(Date(now))
    Row(
        modifier = Modifier.padding(horizontal = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(time, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
        Text(date, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.72f))
    }
}
