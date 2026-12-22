package org.open.desktop.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import org.open.desktop.DesktopUiState
import org.open.desktop.DesktopViewModel
import java.text.SimpleDateFormat
import java.util.Date

@Composable
fun ClipboardPanel(
    state: DesktopUiState,
    viewModel: DesktopViewModel,
) {
    PanelShell("Clipboard", viewModel::closeOverlays) {
        Text(
            "Clipboard history is optional, memory-only and limited to content visible while OpenDesktop is allowed to read the clipboard. It is not persisted and is not monitored secretly in the background.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.72f),
        )
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text("Enable clipboard history", modifier = Modifier.weight(1f))
            Switch(
                checked = state.clipboardHistoryEnabled,
                onCheckedChange = viewModel::setClipboardHistoryEnabled,
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = viewModel::refreshClipboardPreview) { Text("Refresh preview") }
            OutlinedButton(onClick = viewModel::clearClipboardHistory) { Text("Clear history") }
        }

        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.42f))) {
            Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Current clipboard", fontWeight = FontWeight.SemiBold)
                Text(
                    state.currentClipboardText ?: "No clipboard text is currently visible",
                    maxLines = 4,
                    overflow = TextOverflow.Ellipsis,
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
        }

        if (state.clipboardEntries.isEmpty()) {
            Text(
                if (state.clipboardHistoryEnabled) "No clipboard entries have been captured yet." else "Enable history to capture clipboard entries.",
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.64f),
            )
        } else {
            state.clipboardEntries.forEach { entry ->
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.32f))) {
                    Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        Text(
                            entry.text,
                            maxLines = 3,
                            overflow = TextOverflow.Ellipsis,
                            style = MaterialTheme.typography.bodyMedium,
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                SimpleDateFormat("HH:mm:ss", LocalLocale.current.platformLocale).format(Date(entry.timestamp)),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.58f),
                            )
                            Spacer(Modifier.weight(1f))
                            TextButton(onClick = { viewModel.copyClipboardEntry(entry) }) { Text("Copy again") }
                        }
                    }
                }
            }
        }
    }
}
