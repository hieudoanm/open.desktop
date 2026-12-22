package org.open.desktop.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import org.open.desktop.DesktopUiState
import org.open.desktop.DesktopViewModel
import org.open.desktop.core.AppCategory
import org.open.desktop.core.DesktopApp

@Composable
fun LauncherOverlay(
    state: DesktopUiState,
    viewModel: DesktopViewModel,
) {
    Box(
        Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.scrim.copy(alpha = 0.28f))
            .clickable { viewModel.closeOverlays() },
    ) {
        Surface(
            modifier =
                Modifier
                    .align(Alignment.BottomStart)
                    .systemBarsPadding()
                    .padding(start = 12.dp, bottom = 68.dp, top = 12.dp)
                    .widthIn(min = 360.dp, max = 520.dp)
                    .fillMaxHeight()
                    .clickable(enabled = true) { },
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.97f),
            tonalElevation = 8.dp,
            shadowElevation = 16.dp,
        ) {
            LauncherContent(state, viewModel)
        }
    }
}

@Composable
private fun LauncherContent(
    state: DesktopUiState,
    viewModel: DesktopViewModel,
) {
    var selectedCategory by remember { mutableStateOf<AppCategory?>(null) }
    val visibleApps = state.launcherApplications.filter { selectedCategory == null || it.category == selectedCategory }

    Column(Modifier.fillMaxSize().padding(14.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Applications", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.weight(1f))
            IconButton(onClick = viewModel::closeOverlays) {
                Icon(Icons.Default.Close, contentDescription = "Close launcher")
            }
        }
        OutlinedTextField(
            value = state.applicationQuery,
            onValueChange = viewModel::updateApplicationQuery,
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            placeholder = { Text("Search installed applications") },
        )
        if (state.applicationQuery.isBlank() && state.pinnedApplications.isNotEmpty()) {
            Spacer(Modifier.height(10.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(state.pinnedApplications, key = { "pinned-${it.packageName}" }) { app ->
                    PinnedApplicationIcon(app, viewModel)
                }
            }
        }
        Spacer(Modifier.height(10.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            item {
                FilterChip(
                    selected = selectedCategory == null,
                    onClick = { selectedCategory = null },
                    label = { Text("All") },
                )
            }
            items(AppCategory.entries.toList()) { category ->
                FilterChip(
                    selected = selectedCategory == category,
                    onClick = { selectedCategory = if (selectedCategory == category) null else category },
                    label = { Text(category.name.lowercase().replaceFirstChar { it.uppercase() }) },
                )
            }
        }
        Spacer(Modifier.height(10.dp))

        if (state.isLoadingApplications) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else if (visibleApps.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(
                    if (state.applicationQuery.isBlank()) "No launchable applications were found" else "No applications match this search",
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.68f),
                )
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                items(visibleApps, key = { it.packageName }) { app ->
                    LauncherApplicationRow(app, viewModel)
                }
            }
        }
    }
}

@Composable
private fun PinnedApplicationIcon(
    app: DesktopApp,
    viewModel: DesktopViewModel,
) {
    val icon = rememberApplicationIcon(viewModel, app.packageName)
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier =
            Modifier
                .width(64.dp)
                .clip(RoundedCornerShape(10.dp))
                .clickable { viewModel.launchApplication(app) }
                .padding(vertical = 6.dp),
    ) {
        Box(
            modifier =
                Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)),
            contentAlignment = Alignment.Center,
        ) {
            if (icon != null) {
                Image(bitmap = icon, contentDescription = null, modifier = Modifier.size(32.dp), contentScale = ContentScale.Fit)
            } else {
                Text(app.label.take(1), fontWeight = FontWeight.Bold)
            }
        }
        Spacer(Modifier.height(4.dp))
        Text(
            app.label,
            style = MaterialTheme.typography.labelSmall,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun LauncherApplicationRow(
    app: DesktopApp,
    viewModel: DesktopViewModel,
) {
    var menuOpen by remember { mutableStateOf(false) }
    val icon = rememberApplicationIcon(viewModel, app.packageName)
    Box {
        Row(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .onSecondaryClick { menuOpen = true }
                    .clickable { viewModel.launchApplication(app) }
                    .padding(horizontal = 8.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (icon != null) {
                Image(bitmap = icon, contentDescription = null, modifier = Modifier.size(34.dp), contentScale = ContentScale.Fit)
            } else {
                Text(app.label.take(1), fontWeight = FontWeight.Bold, modifier = Modifier.width(34.dp))
            }
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text(app.label, style = MaterialTheme.typography.bodyLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(
                    app.category.name.lowercase(),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.58f),
                )
            }
            IconButton(onClick = { menuOpen = true }) {
                Icon(Icons.Default.MoreVert, contentDescription = "Application actions")
            }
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
            DropdownMenuItem(text = { Text(if (app.isOnDesktop) "Remove from desktop" else "Add to desktop") }, onClick = {
                menuOpen = false
                viewModel.toggleDesktopShortcut(app)
            })
        }
    }
}
