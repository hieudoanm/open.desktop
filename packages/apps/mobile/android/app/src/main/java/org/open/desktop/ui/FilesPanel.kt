package org.open.desktop.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.InsertDriveFile
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import org.open.desktop.DesktopUiState
import org.open.desktop.DesktopViewModel
import org.open.desktop.data.FileEntry
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun FilesPanel(
    state: DesktopUiState,
    viewModel: DesktopViewModel,
) {
    var createFolderOpen by remember { mutableStateOf(false) }
    var folderName by remember { mutableStateOf("") }
    var renamingEntry by remember { mutableStateOf<FileEntry?>(null) }
    var renameText by remember { mutableStateOf("") }
    var deletingEntry by remember { mutableStateOf<FileEntry?>(null) }
    val folderPicker =
        rememberLauncherForActivityResult(ActivityResultContracts.OpenDocumentTree()) { uri ->
            uri?.let(viewModel::selectFileTree)
        }

    PanelShell("Files", viewModel::closeOverlays) {
        if (state.fileBrowser.rootUri == null) {
            Text(
                "Choose a folder to grant OpenDesktop scoped storage access. Android does not give ordinary applications unrestricted filesystem access.",
                style = MaterialTheme.typography.bodyMedium,
            )
            Button(onClick = { folderPicker.launch(null) }) { Text("Choose storage location") }
        } else {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = { folderPicker.launch(null) }) { Text("Change location") }
                OutlinedButton(onClick = { createFolderOpen = true }) { Text("New folder") }
                if (viewModel.hasFileClipboard()) {
                    OutlinedButton(onClick = viewModel::pasteFileClipboard) { Text("Paste") }
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = listOf("Storage").plus(state.fileBrowser.path.map { it.name }).joinToString(" / "),
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.labelMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (state.fileBrowser.path.isNotEmpty()) {
                    TextButton(onClick = viewModel::navigateFileUp) { Text("Up") }
                }
            }
            if (state.fileBrowser.loading) {
                Box(Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            } else if (state.fileBrowser.error != null) {
                Text(state.fileBrowser.error, color = MaterialTheme.colorScheme.error)
            } else if (state.fileBrowser.entries.isEmpty()) {
                Text(
                    "This folder is empty or its contents are not visible to OpenDesktop.",
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.66f),
                )
            } else {
                state.fileBrowser.entries.forEach { entry ->
                    FileRow(
                        entry = entry,
                        onOpen = { viewModel.openFileEntry(entry) },
                        onCopy = { viewModel.copyFileEntry(entry) },
                        onCut = { viewModel.copyFileEntry(entry, move = true) },
                        onRename = {
                            renamingEntry = entry
                            renameText = entry.name
                        },
                        onDelete = { deletingEntry = entry },
                    )
                }
            }
        }
    }

    if (createFolderOpen) {
        AlertDialog(
            onDismissRequest = { createFolderOpen = false },
            title = { Text("Create folder") },
            text = {
                OutlinedTextField(
                    value = folderName,
                    onValueChange = { folderName = it },
                    label = { Text("Folder name") },
                    singleLine = true,
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.createFolder(folderName)
                    folderName = ""
                    createFolderOpen = false
                }) { Text("Create") }
            },
            dismissButton = { TextButton(onClick = { createFolderOpen = false }) { Text("Cancel") } },
        )
    }

    renamingEntry?.let { entry ->
        AlertDialog(
            onDismissRequest = { renamingEntry = null },
            title = { Text("Rename") },
            text = {
                OutlinedTextField(value = renameText, onValueChange = { renameText = it }, label = { Text("Name") }, singleLine = true)
            },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.renameFile(entry, renameText)
                    renamingEntry = null
                }) { Text("Rename") }
            },
            dismissButton = { TextButton(onClick = { renamingEntry = null }) { Text("Cancel") } },
        )
    }

    deletingEntry?.let { entry ->
        AlertDialog(
            onDismissRequest = { deletingEntry = null },
            title = { Text("Delete ${entry.name}?") },
            text = {
                Text(
                    "This item will be deleted using Android's storage access framework. This action cannot be undone from OpenDesktop.",
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.deleteFile(entry)
                    deletingEntry = null
                }) { Text("Delete") }
            },
            dismissButton = { TextButton(onClick = { deletingEntry = null }) { Text("Cancel") } },
        )
    }
}

@Composable
private fun FileRow(
    entry: FileEntry,
    onOpen: () -> Unit,
    onCopy: () -> Unit,
    onCut: () -> Unit,
    onRename: () -> Unit,
    onDelete: () -> Unit,
) {
    var menuOpen by remember { mutableStateOf(false) }
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.34f))) {
        Box {
            Row(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .onSecondaryClick { menuOpen = true }
                        .clickable(onClick = onOpen)
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    if (entry.isDirectory) Icons.Default.Folder else Icons.AutoMirrored.Filled.InsertDriveFile,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                )
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text(entry.name, fontWeight = FontWeight.Medium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(
                        "${entry.displayType} · ${formatSize(entry.sizeBytes)} · ${formatDate(entry.lastModified)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.62f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                IconButton(onClick = { menuOpen = true }) {
                    Icon(Icons.Default.MoreVert, contentDescription = "File actions")
                }
            }
            DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                DropdownMenuItem(text = { Text("Open") }, onClick = {
                    menuOpen = false
                    onOpen()
                })
                if (!entry.isDirectory) {
                    DropdownMenuItem(text = { Text("Copy") }, onClick = {
                        menuOpen = false
                        onCopy()
                    })
                    DropdownMenuItem(text = { Text("Cut") }, onClick = {
                        menuOpen = false
                        onCut()
                    })
                }
                DropdownMenuItem(text = { Text("Rename") }, onClick = {
                    menuOpen = false
                    onRename()
                })
                DropdownMenuItem(text = { Text("Delete") }, onClick = {
                    menuOpen = false
                    onDelete()
                })
            }
        }
    }
}

private fun formatSize(bytes: Long): String =
    when {
        bytes <= 0L -> "—"
        bytes < 1_024 -> "$bytes B"
        bytes < 1_048_576 -> "${bytes / 1_024} KB"
        bytes < 1_073_741_824 -> "${bytes / 1_048_576} MB"
        else -> "${bytes / 1_073_741_824} GB"
    }

private fun formatDate(timestamp: Long): String = if (timestamp <= 0L) "unknown date" else SimpleDateFormat("d MMM yyyy", Locale.getDefault()).format(Date(timestamp))
