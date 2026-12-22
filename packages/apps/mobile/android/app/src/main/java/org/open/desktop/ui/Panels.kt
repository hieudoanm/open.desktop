package org.open.desktop.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Monitor
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import org.open.desktop.DesktopUiState
import org.open.desktop.DesktopViewModel
import org.open.desktop.core.AccentColour
import org.open.desktop.core.TaskbarPosition
import org.open.desktop.core.ThemeMode
import org.open.desktop.core.WallpaperStyle
import java.text.SimpleDateFormat
import java.util.Date

@Composable
fun PanelShell(
    title: String,
    onClose: () -> Unit,
    content: @Composable ColumnScope.() -> Unit,
) {
    Box(
        Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.scrim.copy(alpha = 0.22f))
            .clickable(onClick = onClose),
    ) {
        Surface(
            modifier =
                Modifier
                    .align(Alignment.CenterEnd)
                    .systemBarsPadding()
                    .padding(top = 12.dp, end = 12.dp, bottom = 68.dp)
                    .widthIn(min = 360.dp, max = 470.dp)
                    .fillMaxHeight()
                    .clickable(enabled = true) { },
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.98f),
            tonalElevation = 8.dp,
            shadowElevation = 18.dp,
        ) {
            Column(
                modifier =
                    Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.weight(1f))
                    IconButton(onClick = onClose) { Icon(Icons.Default.Close, contentDescription = "Close panel") }
                }
                content()
            }
        }
    }
}

@Composable
fun SettingsPanel(
    state: DesktopUiState,
    viewModel: DesktopViewModel,
) {
    var resetDialogOpen by remember { mutableStateOf(false) }
    PanelShell("Desktop settings", viewModel::closeOverlays) {
        SettingsSection("Appearance") {
            Text("Theme", style = MaterialTheme.typography.labelLarge)
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                ThemeMode.entries.forEach { mode ->
                    FilterChip(
                        selected = state.settings.themeMode == mode,
                        onClick = { viewModel.updateSettings { it.copy(themeMode = mode) } },
                        label = { Text(mode.name.lowercase().replaceFirstChar(Char::uppercase)) },
                    )
                }
            }
            Text("Wallpaper", style = MaterialTheme.typography.labelLarge)
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                WallpaperStyle.entries.take(2).forEach { style ->
                    FilterChip(
                        selected = state.settings.wallpaperStyle == style,
                        onClick = { viewModel.updateSettings { it.copy(wallpaperStyle = style) } },
                        label = { Text(style.displayName) },
                    )
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                WallpaperStyle.entries.drop(2).forEach { style ->
                    FilterChip(
                        selected = state.settings.wallpaperStyle == style,
                        onClick = { viewModel.updateSettings { it.copy(wallpaperStyle = style) } },
                        label = { Text(style.displayName) },
                    )
                }
            }
            Text("Accent colour", style = MaterialTheme.typography.labelLarge)
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                AccentColour.entries.forEach { colour ->
                    FilterChip(
                        selected = state.settings.accentColour == colour,
                        onClick = { viewModel.updateSettings { it.copy(accentColour = colour) } },
                        label = { Text(colour.displayName) },
                    )
                }
            }
            SettingSlider(
                title = "Icon size",
                value = state.settings.iconSizeDp.toFloat(),
                range = 40f..96f,
                suffix = "dp",
            ) { value -> viewModel.updateSettings { it.copy(iconSizeDp = value.toInt()) } }
            SettingSlider(
                title = "Desktop spacing",
                value = state.settings.desktopSpacingDp.toFloat(),
                range = 8f..32f,
                suffix = "dp",
            ) { value -> viewModel.updateSettings { it.copy(desktopSpacingDp = value.toInt()) } }
        }

        SettingsSection("Taskbar") {
            SwitchRow("Visible", state.settings.taskbarVisible) { checked ->
                viewModel.updateSettings { it.copy(taskbarVisible = checked) }
            }
            SwitchRow("Clock", state.settings.clockVisible) { checked ->
                viewModel.updateSettings { it.copy(clockVisible = checked) }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                TaskbarPosition.entries.forEach { position ->
                    FilterChip(
                        selected = state.settings.taskbarPosition == position,
                        onClick = { viewModel.updateSettings { it.copy(taskbarPosition = position) } },
                        label = { Text(position.name.lowercase().replaceFirstChar(Char::uppercase)) },
                    )
                }
            }
        }

        SettingsSection("Desktop interaction") {
            SwitchRow("Desktop icons", state.settings.desktopIconsVisible) { checked ->
                viewModel.updateSettings { it.copy(desktopIconsVisible = checked) }
            }
            SwitchRow("Double-click to open", state.settings.doubleClickToOpen) { checked ->
                viewModel.updateSettings { it.copy(doubleClickToOpen = checked) }
            }
            SwitchRow("Reduce animations", state.settings.reduceAnimations) { checked ->
                viewModel.updateSettings { it.copy(reduceAnimations = checked) }
            }
        }

        SettingsSection("System") {
            OutlinedButton(onClick = viewModel::openDisplaySettings) { Text("Display information and scaling") }
            OutlinedButton(onClick = viewModel::openFiles) { Text("Files and storage access") }
            OutlinedButton(onClick = viewModel::openNotifications) { Text("Notification access") }
            OutlinedButton(onClick = viewModel::openClipboard) { Text("Clipboard history") }
            Text(
                "OpenDesktop uses Android's application-level APIs. Moving or resizing arbitrary third-party application windows requires platform or manufacturer support.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.66f),
            )
            TextButton(onClick = { resetDialogOpen = true }) { Text("Reset OpenDesktop configuration") }
            Text("Version 0.0.1", style = MaterialTheme.typography.labelMedium)
        }
    }

    if (resetDialogOpen) {
        AlertDialog(
            onDismissRequest = { resetDialogOpen = false },
            title = { Text("Reset configuration?") },
            text = {
                Text(
                    "This removes desktop shortcuts, pinned applications, workspaces and preferences stored by OpenDesktop. Installed applications and files are not removed.",
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    resetDialogOpen = false
                    viewModel.resetConfiguration()
                }) { Text("Reset") }
            },
            dismissButton = { TextButton(onClick = { resetDialogOpen = false }) { Text("Cancel") } },
        )
    }
}

@Composable
fun DisplayPanel(
    state: DesktopUiState,
    viewModel: DesktopViewModel,
) {
    PanelShell("Displays", viewModel::closeOverlays) {
        state.displays.forEach { display ->
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.42f))) {
                Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Monitor, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(display.name, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    Text("ID ${display.id} · ${display.widthPx} × ${display.heightPx} · ${display.refreshRate.toInt()} Hz")
                    Text("Density ${display.densityDpi} dpi · ${display.state} · " + if (display.isPrimary) "primary" else "external")
                }
            }
        }
        if (state.displays.none { it.isExternal }) {
            Text(
                "No external display is currently visible to Android. Wired USB-C video requires DisplayPort Alt Mode, which most phones - including all Nothing and CMF phones - do not have. A wireless display (Chromecast, Miracast or a smart TV) connected through Android's Cast setting will appear here automatically.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.68f),
            )
        }
        SettingSlider(
            title = "Desktop scaling",
            value = state.settings.desktopScalingPercent.toFloat(),
            range = 75f..150f,
            suffix = "%",
        ) { value -> viewModel.updateSettings { it.copy(desktopScalingPercent = value.toInt()) } }
        Text(
            "This preference scales OpenDesktop's own interface. Ordinary Android applications cannot reliably change a physical monitor's resolution or density.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.66f),
        )
    }
}

@Composable
fun NotificationsPanel(
    state: DesktopUiState,
    viewModel: DesktopViewModel,
) {
    PanelShell("Notifications", viewModel::closeOverlays) {
        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f))) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                state.systemStatus.batteryPercent?.let { percent ->
                    Text(
                        "Battery $percent%" + if (state.systemStatus.charging) " (charging)" else "",
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
                Text(
                    "Network ${state.systemStatus.network.name.lowercase()}",
                    style = MaterialTheme.typography.labelLarge,
                )
                if (state.systemStatus.externalDisplayConnected) {
                    Text("External display", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
        if (!state.systemStatus.notificationAccessEnabled) {
            Text(
                "Notification access is disabled. OpenDesktop can only present notifications after Android's notification listener permission is explicitly enabled.",
                style = MaterialTheme.typography.bodyMedium,
            )
            Button(onClick = viewModel::openNotificationAccessSettings) { Text("Open notification access settings") }
        } else {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = viewModel::clearNotifications) { Text("Clear local list") }
            }
        }
        if (state.notifications.isEmpty()) {
            Text(
                "No notifications are currently visible.",
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.66f),
            )
        } else {
            state.notifications.forEach { notification ->
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.42f))) {
                    Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(notification.applicationLabel, style = MaterialTheme.typography.labelMedium)
                            Spacer(Modifier.weight(1f))
                            Text(
                                SimpleDateFormat("HH:mm", LocalLocale.current.platformLocale).format(Date(notification.timestamp)),
                                style = MaterialTheme.typography.labelSmall,
                            )
                        }
                        Text(notification.title, fontWeight = FontWeight.SemiBold)
                        if (notification.text.isNotBlank()) Text(notification.text, style = MaterialTheme.typography.bodyMedium)
                        TextButton(onClick = { viewModel.dismissNotification(notification.key) }) { Text("Dismiss") }
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsSection(
    title: String,
    content: @Composable ColumnScope.() -> Unit,
) {
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f))) {
        Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            content()
        }
    }
}

@Composable
private fun SwitchRow(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(title, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun SettingSlider(
    title: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    suffix: String,
    onChange: (Float) -> Unit,
) {
    Column {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(title, modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
            Text("${value.toInt()} $suffix", style = MaterialTheme.typography.labelMedium)
        }
        Slider(value = value, onValueChange = onChange, valueRange = range)
    }
}
