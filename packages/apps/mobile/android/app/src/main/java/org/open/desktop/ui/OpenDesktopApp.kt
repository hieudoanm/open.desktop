package org.open.desktop.ui

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isCtrlPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.open.desktop.DesktopUiState
import org.open.desktop.DesktopViewModel
import org.open.desktop.core.DesktopApp
import org.open.desktop.core.TaskbarPosition
import org.open.desktop.core.Workspace
import kotlin.math.roundToInt

@Composable
fun OpenDesktopApp(
    viewModel: DesktopViewModel,
    enableExternalDisplayPresentation: Boolean = true,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    if (enableExternalDisplayPresentation) {
        ExternalDisplaySessionEffect(state, viewModel)
    }
    OpenDesktopTheme(themeMode = state.settings.themeMode, accentColour = state.settings.accentColour) {
        val snackbarHostState = remember { SnackbarHostState() }
        val focusRequester = remember { FocusRequester() }

        LaunchedEffect(Unit) { focusRequester.requestFocus() }
        LaunchedEffect(state.transientMessage) {
            state.transientMessage?.let {
                snackbarHostState.showSnackbar(it)
                viewModel.showMessage(null)
            }
        }

        val baseDensity = LocalDensity.current
        val scale = state.settings.desktopScalingPercent / 100f
        val scaledDensity =
            remember(baseDensity, scale) {
                Density(baseDensity.density * scale, baseDensity.fontScale)
            }
        CompositionLocalProvider(LocalDensity provides scaledDensity) {
            Box(
                modifier =
                    Modifier
                        .fillMaxSize()
                        .focusRequester(focusRequester)
                        .focusable()
                        .onPreviewKeyEvent { event ->
                            if (event.type != KeyEventType.KeyDown) return@onPreviewKeyEvent false
                            when {
                                event.key == Key.Escape -> viewModel.handleEscape()
                                event.key == Key.MetaLeft || event.key == Key.MetaRight -> {
                                    viewModel.toggleLauncher()
                                    true
                                }
                                event.isCtrlPressed && event.key == Key.K -> {
                                    viewModel.openGlobalSearch()
                                    true
                                }
                                else -> false
                            }
                        }.background(wallpaperBrush(state.settings.wallpaperStyle)),
            ) {
                Column(Modifier.fillMaxSize().systemBarsPadding()) {
                    if (state.settings.taskbarVisible && state.settings.taskbarPosition == TaskbarPosition.TOP) {
                        Taskbar(state, viewModel)
                    }
                    Box(Modifier.weight(1f)) {
                        OpenDesktopDesktopTheme(accentColour = state.settings.accentColour) {
                            DesktopHome(state, viewModel)
                        }
                    }
                    if (state.settings.taskbarVisible && state.settings.taskbarPosition == TaskbarPosition.BOTTOM) {
                        Taskbar(state, viewModel)
                    }
                }

                if (state.launcherOpen) LauncherOverlay(state, viewModel)
                if (state.settingsOpen) SettingsPanel(state, viewModel)
                if (state.displayOpen) DisplayPanel(state, viewModel)
                if (state.notificationsOpen) NotificationsPanel(state, viewModel)
                if (state.clipboardOpen) ClipboardPanel(state, viewModel)
                if (state.filesOpen) FilesPanel(state, viewModel)
                if (state.globalSearchOpen) GlobalSearchOverlay(state, viewModel)

                SnackbarHost(
                    hostState = snackbarHostState,
                    modifier =
                        Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = if (state.settings.taskbarPosition == TaskbarPosition.BOTTOM) 68.dp else 12.dp),
                )
            }
        }
    }
}

@Composable
private fun DesktopHome(
    state: DesktopUiState,
    viewModel: DesktopViewModel,
) {
    var desktopMenuOpen by remember { mutableStateOf(false) }
    Box(Modifier.fillMaxSize().onSecondaryClick { desktopMenuOpen = true }) {
        Column(Modifier.fillMaxSize().padding(horizontal = 20.dp, vertical = 14.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                if (state.settings.clockVisible) {
                    Clock()
                }
                WorkspaceSwitcher(state, viewModel, modifier = Modifier.weight(1f))
            }
            Spacer(Modifier.height(12.dp))
            if (state.settings.desktopIconsVisible) {
                DesktopIconGrid(state, viewModel, modifier = Modifier.weight(1f))
            } else {
                Spacer(Modifier.weight(1f))
            }
        }

        DropdownMenu(expanded = desktopMenuOpen, onDismissRequest = { desktopMenuOpen = false }) {
            DropdownMenuItem(text = { Text("Refresh applications") }, onClick = {
                desktopMenuOpen = false
                viewModel.refreshApplications()
            })
            DropdownMenuItem(text = { Text("Display settings") }, onClick = {
                desktopMenuOpen = false
                viewModel.openDisplaySettings()
            })
            DropdownMenuItem(text = { Text("Desktop settings") }, onClick = {
                desktopMenuOpen = false
                viewModel.openSettings()
            })
        }

        if (state.desktopApplications.isEmpty() && state.settings.desktopIconsVisible) {
            Card(
                modifier =
                    Modifier
                        .align(Alignment.Center)
                        .width(420.dp)
                        .padding(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.88f)),
            ) {
                Column(Modifier.padding(22.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Welcome to OpenDesktop", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.SemiBold)
                    Text(
                        "Open the launcher, then use an application's menu to pin it or add it to this workspace. Connect a keyboard and mouse for desktop-style interaction.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.78f),
                    )
                    TextButton(onClick = viewModel::toggleLauncher) { Text("Browse applications") }
                }
            }
        }
    }
}

@Composable
private fun WorkspaceSwitcher(
    state: DesktopUiState,
    viewModel: DesktopViewModel,
    modifier: Modifier = Modifier,
) {
    var menuWorkspaceId by remember { mutableStateOf<String?>(null) }
    var renamingWorkspace by remember { mutableStateOf<Workspace?>(null) }
    var deletingWorkspace by remember { mutableStateOf<Workspace?>(null) }
    var renameText by remember { mutableStateOf("") }

    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.End,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
            state.workspaces.forEach { workspace ->
                Box {
                    FilterChip(
                        selected = workspace.id == state.activeWorkspaceId,
                        onClick = { viewModel.selectWorkspace(workspace.id) },
                        label = { Text(workspace.name) },
                        modifier = Modifier.onSecondaryClick { menuWorkspaceId = workspace.id },
                    )
                    DropdownMenu(
                        expanded = menuWorkspaceId == workspace.id,
                        onDismissRequest = { menuWorkspaceId = null },
                    ) {
                        DropdownMenuItem(text = { Text("Rename workspace") }, onClick = {
                            menuWorkspaceId = null
                            renameText = workspace.name
                            renamingWorkspace = workspace
                        })
                        DropdownMenuItem(text = { Text("Delete workspace") }, onClick = {
                            menuWorkspaceId = null
                            deletingWorkspace = workspace
                        })
                    }
                }
            }
            state.workspaces.firstOrNull { it.id == state.activeWorkspaceId }?.let { activeWorkspace ->
                IconButton(onClick = { menuWorkspaceId = activeWorkspace.id }) {
                    Icon(Icons.Default.MoreVert, contentDescription = "Workspace actions")
                }
            }
            IconButton(onClick = viewModel::createWorkspace) {
                Icon(Icons.Default.Add, contentDescription = "Create workspace")
            }
        }
    }

    renamingWorkspace?.let { workspace ->
        AlertDialog(
            onDismissRequest = { renamingWorkspace = null },
            title = { Text("Rename workspace") },
            text = {
                OutlinedTextField(
                    value = renameText,
                    onValueChange = { renameText = it },
                    label = { Text("Workspace name") },
                    singleLine = true,
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.renameWorkspace(workspace.id, renameText)
                    renamingWorkspace = null
                }) { Text("Rename") }
            },
            dismissButton = { TextButton(onClick = { renamingWorkspace = null }) { Text("Cancel") } },
        )
    }

    deletingWorkspace?.let { workspace ->
        AlertDialog(
            onDismissRequest = { deletingWorkspace = null },
            title = { Text("Delete ${workspace.name}?") },
            text = { Text("This removes the workspace and its OpenDesktop shortcut assignments. Applications and files are not deleted.") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.removeWorkspace(workspace.id)
                    deletingWorkspace = null
                }) { Text("Delete") }
            },
            dismissButton = { TextButton(onClick = { deletingWorkspace = null }) { Text("Cancel") } },
        )
    }
}

@Composable
private fun DesktopIconGrid(
    state: DesktopUiState,
    viewModel: DesktopViewModel,
    modifier: Modifier = Modifier,
) {
    val density = LocalDensity.current
    val cellWidthPx = with(density) { (state.settings.iconSizeDp + 48 + state.settings.desktopSpacingDp).dp.toPx() }
    val cellHeightPx = with(density) { (state.settings.iconSizeDp + 82 + state.settings.desktopSpacingDp).dp.toPx() }

    BoxWithConstraints(
        modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState()),
    ) {
        val columns = (constraints.maxWidth / cellWidthPx).toInt().coerceAtLeast(1)
        val rowsNeededForApps = (state.desktopApplications.size + columns - 1) / columns
        val furthestStoredRow = state.iconPositions.values.maxOfOrNull { it.second } ?: 0
        val rows = maxOf(rowsNeededForApps, furthestStoredRow + 2, 2)
        val canvasHeight = with(density) { (rows * cellHeightPx).toDp() }

        Box(Modifier.fillMaxWidth().height(canvasHeight)) {
            state.desktopApplications.forEachIndexed { index, app ->
                val fallbackPosition = (index % columns) to (index / columns)
                val persistedPosition = state.iconPositions[app.packageName] ?: fallbackPosition
                val column = persistedPosition.first.coerceIn(0, columns - 1)
                val row = persistedPosition.second.coerceIn(0, rows - 1)
                val baseX = column * cellWidthPx
                val baseY = row * cellHeightPx
                var dragOffset by remember(app.packageName) { mutableStateOf(Offset.Zero) }

                Box(
                    modifier =
                        Modifier
                            .offset {
                                IntOffset(
                                    (baseX + dragOffset.x).roundToInt(),
                                    (baseY + dragOffset.y).roundToInt(),
                                )
                            }.pointerInput(app.packageName, columns, rows) {
                                detectDragGestures(
                                    onDrag = { change, amount ->
                                        change.consume()
                                        dragOffset += amount
                                    },
                                    onDragEnd = {
                                        val targetColumn = ((baseX + dragOffset.x) / cellWidthPx).roundToInt().coerceIn(0, columns - 1)
                                        val targetRow = ((baseY + dragOffset.y) / cellHeightPx).roundToInt().coerceIn(0, rows - 1)
                                        dragOffset = Offset.Zero
                                        viewModel.moveDesktopIcon(app.packageName, targetColumn, targetRow, columns)
                                    },
                                    onDragCancel = { dragOffset = Offset.Zero },
                                )
                            },
                ) {
                    DesktopIcon(
                        app = app,
                        state = state,
                        viewModel = viewModel,
                        selected = state.selectedApplicationPackage == app.packageName,
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun DesktopIcon(
    app: DesktopApp,
    state: DesktopUiState,
    viewModel: DesktopViewModel,
    selected: Boolean,
) {
    var menuOpen by remember { mutableStateOf(false) }
    val icon = rememberApplicationIcon(viewModel, app.packageName)
    Box {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier =
                Modifier
                    .width((state.settings.iconSizeDp + 48).dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(
                        if (selected) {
                            MaterialTheme.colorScheme.primary.copy(
                                alpha = 0.18f,
                            )
                        } else {
                            MaterialTheme.colorScheme.surface.copy(alpha = 0.0f)
                        },
                    ).onSecondaryClick { menuOpen = true }
                    .combinedClickable(
                        onClick = {
                            viewModel.selectApplication(app.packageName)
                            if (!state.settings.doubleClickToOpen) viewModel.launchApplication(app)
                        },
                        onDoubleClick = { if (state.settings.doubleClickToOpen) viewModel.launchApplication(app) },
                        onLongClick = { menuOpen = true },
                    ).padding(8.dp)
                    .semantics { contentDescription = "Desktop application ${app.label}" },
        ) {
            Box(
                modifier =
                    Modifier
                        .size((state.settings.iconSizeDp + 12).dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.35f)),
                contentAlignment = Alignment.Center,
            ) {
                if (icon != null) {
                    Image(
                        bitmap = icon,
                        contentDescription = null,
                        modifier = Modifier.size(state.settings.iconSizeDp.dp),
                        contentScale = ContentScale.Fit,
                    )
                } else {
                    Text(app.label.take(1), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                }
            }
            Spacer(Modifier.height(6.dp))
            Text(
                app.label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
            )
        }

        DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
            DropdownMenuItem(text = { Text("Open") }, onClick = {
                menuOpen = false
                viewModel.launchApplication(app)
            })
            DropdownMenuItem(text = { Text(if (app.isFavorite) "Remove favourite" else "Add favourite") }, onClick = {
                menuOpen = false
                viewModel.toggleFavourite(app)
            })
            DropdownMenuItem(text = { Text(if (app.isPinned) "Unpin from launcher" else "Pin to launcher") }, onClick = {
                menuOpen = false
                viewModel.togglePinned(app)
            })
            DropdownMenuItem(text = { Text("Remove from desktop") }, onClick = {
                menuOpen = false
                viewModel.toggleDesktopShortcut(app)
            })
        }
    }
}
