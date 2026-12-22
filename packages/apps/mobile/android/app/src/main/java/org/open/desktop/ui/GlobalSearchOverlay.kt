package org.open.desktop.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.InsertDriveFile
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import org.open.desktop.DesktopUiState
import org.open.desktop.DesktopViewModel
import org.open.desktop.core.SearchResult

@Composable
fun GlobalSearchOverlay(
    state: DesktopUiState,
    viewModel: DesktopViewModel,
) {
    Box(
        Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.scrim.copy(alpha = 0.30f))
            .clickable { viewModel.closeOverlays() },
    ) {
        Surface(
            modifier =
                Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 72.dp)
                    .widthIn(min = 360.dp, max = 620.dp)
                    .fillMaxWidth(0.72f)
                    .clickable(enabled = true) { },
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.98f),
            tonalElevation = 8.dp,
            shadowElevation = 20.dp,
        ) {
            Column(Modifier.padding(14.dp)) {
                val focusRequester = remember { FocusRequester() }
                LaunchedEffect(Unit) { focusRequester.requestFocus() }
                OutlinedTextField(
                    value = state.globalQuery,
                    onValueChange = viewModel::updateGlobalQuery,
                    modifier = Modifier.fillMaxWidth().focusRequester(focusRequester),
                    singleLine = true,
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    placeholder = { Text("Search apps, settings, files", maxLines = 1) },
                )
                Spacer(Modifier.size(10.dp))
                if (state.globalQuery.isBlank()) {
                    Text(
                        "File results are limited to shared folders.",
                        style = MaterialTheme.typography.bodySmall,
                        maxLines = 1,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.64f),
                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 8.dp),
                    )
                } else if (state.globalResults.isEmpty()) {
                    Text(
                        "No results",
                        modifier = Modifier.padding(16.dp),
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.64f),
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier.heightIn(max = 430.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        items(state.globalResults, key = { it.title + it.subtitle + it.score }) { result ->
                            SearchResultRow(result, viewModel)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SearchResultRow(
    result: SearchResult,
    viewModel: DesktopViewModel,
) {
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .clickable { viewModel.openSearchResult(result) }
                .padding(horizontal = 9.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        when (result) {
            is SearchResult.Application -> {
                val icon = rememberApplicationIcon(viewModel, result.app.packageName)
                if (icon != null) {
                    Image(bitmap = icon, contentDescription = null, modifier = Modifier.size(30.dp), contentScale = ContentScale.Fit)
                } else {
                    Text(result.title.take(1), fontWeight = FontWeight.Bold, modifier = Modifier.width(30.dp))
                }
            }
            is SearchResult.Setting -> Icon(Icons.Default.Settings, contentDescription = null, modifier = Modifier.size(26.dp))
            is SearchResult.File ->
                Icon(
                    Icons.AutoMirrored.Filled.InsertDriveFile,
                    contentDescription = null,
                    modifier = Modifier.size(26.dp),
                )
        }
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Text(result.title, style = MaterialTheme.typography.bodyLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(
                result.subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.58f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
