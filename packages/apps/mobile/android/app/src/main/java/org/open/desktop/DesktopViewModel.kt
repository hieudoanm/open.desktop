package org.open.desktop

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import androidx.core.net.toUri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.open.desktop.core.AppCatalogue
import org.open.desktop.core.DesktopApp
import org.open.desktop.core.DesktopGrid
import org.open.desktop.core.DesktopSettings
import org.open.desktop.core.DisplaySnapshot
import org.open.desktop.core.NetworkStatus
import org.open.desktop.core.NotificationEntry
import org.open.desktop.core.SearchResult
import org.open.desktop.core.SystemStatus
import org.open.desktop.core.Workspace
import org.open.desktop.core.Workspaces
import org.open.desktop.data.AppContainer
import org.open.desktop.data.ClipboardEntry
import org.open.desktop.data.FileEntry
import org.open.desktop.data.PersistedDesktopState
import java.util.UUID

data class FileBrowserState(
    val rootUri: String? = null,
    val currentUri: String? = null,
    val path: List<FileEntry> = emptyList(),
    val entries: List<FileEntry> = emptyList(),
    val loading: Boolean = false,
    val error: String? = null,
)

data class DesktopUiState(
    val isLoadingApplications: Boolean = true,
    val applications: List<DesktopApp> = emptyList(),
    val launcherApplications: List<DesktopApp> = emptyList(),
    val desktopApplications: List<DesktopApp> = emptyList(),
    val pinnedApplications: List<DesktopApp> = emptyList(),
    val applicationQuery: String = "",
    val selectedApplicationPackage: String? = null,
    val favouritePackages: Set<String> = emptySet(),
    val pinnedPackages: Set<String> = emptySet(),
    val desktopPackages: Set<String> = emptySet(),
    val iconPositions: Map<String, Pair<Int, Int>> = emptyMap(),
    val settings: DesktopSettings = DesktopSettings(),
    val workspaces: List<Workspace> = listOf(Workspace("default", "Workspace 1", 0)),
    val activeWorkspaceId: String = "default",
    val displays: List<DisplaySnapshot> = emptyList(),
    val systemStatus: SystemStatus = SystemStatus(),
    val launcherOpen: Boolean = false,
    val settingsOpen: Boolean = false,
    val filesOpen: Boolean = false,
    val notificationsOpen: Boolean = false,
    val displayOpen: Boolean = false,
    val globalSearchOpen: Boolean = false,
    val globalQuery: String = "",
    val globalResults: List<SearchResult> = emptyList(),
    val fileBrowser: FileBrowserState = FileBrowserState(),
    val notifications: List<NotificationEntry> = emptyList(),
    val clipboardOpen: Boolean = false,
    val clipboardHistoryEnabled: Boolean = false,
    val clipboardEntries: List<ClipboardEntry> = emptyList(),
    val currentClipboardText: String? = null,
    val transientMessage: String? = null,
)

class DesktopViewModel(
    private val container: AppContainer,
) : ViewModel() {
    private val _uiState = MutableStateFlow(DesktopUiState())
    val uiState: StateFlow<DesktopUiState> = _uiState.asStateFlow()

    private var persistedState = PersistedDesktopState()
    private var baseApplications: List<DesktopApp> = emptyList()
    private var searchJob: Job? = null
    private var fileClipboard: Pair<FileEntry, Boolean>? = null

    init {
        observePersistedState()
        observePlatformState()
        refreshApplications()
    }

    private fun observePersistedState() {
        viewModelScope.launch {
            container.settingsRepository.state.collectLatest { state ->
                persistedState = state
                decorateApplications()
                _uiState.update {
                    it.copy(
                        settings = state.settings,
                        workspaces = state.workspaces,
                        activeWorkspaceId = state.activeWorkspaceId,
                        favouritePackages = state.favouritePackages,
                        pinnedPackages = state.pinnedPackages,
                        desktopPackages = state.desktopPackages,
                        iconPositions = state.iconPositions,
                        fileBrowser = it.fileBrowser.copy(rootUri = state.fileRootUri),
                    )
                }
                if (state.fileRootUri != null && _uiState.value.fileBrowser.currentUri == null) {
                    browseFiles(state.fileRootUri.toUri(), clearPath = true)
                }
            }
        }
    }

    private fun observePlatformState() {
        viewModelScope.launch {
            container.displayRepository.displays().collectLatest { displays ->
                _uiState.update { it.copy(displays = displays) }
            }
        }
        viewModelScope.launch {
            container.systemStatusRepository.status().collectLatest { status ->
                _uiState.update { it.copy(systemStatus = status) }
            }
        }
        viewModelScope.launch {
            container.notificationRepository.notifications.collectLatest { notifications ->
                _uiState.update { it.copy(notifications = notifications) }
            }
        }
        viewModelScope.launch {
            container.clipboardRepository.entries.collectLatest { entries ->
                _uiState.update {
                    it.copy(
                        clipboardEntries = entries,
                        currentClipboardText = container.clipboardRepository.readCurrentText(),
                    )
                }
            }
        }
        viewModelScope.launch {
            container.installedAppsRepository.packageChanges.collectLatest {
                refreshApplications()
            }
        }
    }

    fun refreshApplications() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingApplications = true) }
            runCatching { container.installedAppsRepository.loadApplications() }
                .onSuccess { loaded ->
                    baseApplications = loaded.map { it.app }
                    decorateApplications()
                }.onFailure { error ->
                    _uiState.update {
                        it.copy(
                            isLoadingApplications = false,
                            transientMessage = error.message ?: "Installed applications could not be loaded",
                        )
                    }
                }
        }
    }

    private fun decorateApplications() {
        val persisted = persistedState
        val decorated =
            baseApplications.map { app ->
                app.copy(
                    isFavorite = app.packageName in persisted.favouritePackages,
                    isPinned = app.packageName in persisted.pinnedPackages,
                    isOnDesktop = app.packageName in persisted.desktopPackages,
                    lastLaunchedAt = persisted.recentLaunches[app.packageName] ?: 0L,
                )
            }
        val launcher = AppCatalogue.sortedForLauncher(decorated, _uiState.value.applicationQuery)
        val activeWorkspace =
            persisted.workspaces.firstOrNull { it.id == persisted.activeWorkspaceId }
                ?: persisted.workspaces.firstOrNull()
        val workspacePackages = activeWorkspace?.desktopAppPackages.orEmpty()
        val desktop =
            decorated
                .filter { it.packageName in workspacePackages }
                .sortedBy { it.label.lowercase() }
        val pinned = decorated.filter { it.packageName in persisted.pinnedPackages }
        _uiState.update {
            it.copy(
                isLoadingApplications = false,
                applications = decorated,
                launcherApplications = launcher,
                desktopApplications = desktop,
                pinnedApplications = pinned,
            )
        }
    }

    fun iconFor(packageName: String) = container.installedAppsRepository.iconFor(packageName)

    fun updateApplicationQuery(query: String) {
        _uiState.update {
            it.copy(
                applicationQuery = query,
                launcherApplications = AppCatalogue.sortedForLauncher(it.applications, query),
            )
        }
    }

    fun selectApplication(packageName: String?) {
        _uiState.update { it.copy(selectedApplicationPackage = packageName) }
    }

    fun launchApplication(app: DesktopApp) {
        val intent = container.installedAppsRepository.launchIntent(app.packageName)
        if (intent == null) {
            showMessage("${app.label} does not expose a launchable activity")
            return
        }
        try {
            container.applicationContext.startActivity(intent)
            viewModelScope.launch { container.settingsRepository.recordLaunch(app.packageName, System.currentTimeMillis()) }
            closeOverlays()
        } catch (error: ActivityNotFoundException) {
            showMessage("${app.label} cannot be launched on this device")
        } catch (error: SecurityException) {
            showMessage("Android prevented ${app.label} from being launched")
        }
    }

    fun toggleFavourite(app: DesktopApp) {
        viewModelScope.launch { container.settingsRepository.toggleFavourite(app.packageName) }
    }

    fun togglePinned(app: DesktopApp) {
        viewModelScope.launch { container.settingsRepository.togglePinned(app.packageName) }
    }

    fun toggleDesktopShortcut(app: DesktopApp) {
        viewModelScope.launch {
            val adding = app.packageName !in persistedState.desktopPackages
            container.settingsRepository.toggleDesktop(app.packageName)
            val workspaces =
                if (adding) {
                    Workspaces.assignApp(persistedState.workspaces, persistedState.activeWorkspaceId, app.packageName)
                } else {
                    persistedState.workspaces.map { workspace ->
                        workspace.copy(desktopAppPackages = workspace.desktopAppPackages - app.packageName)
                    }
                }
            container.settingsRepository.saveWorkspaces(workspaces, persistedState.activeWorkspaceId)
        }
    }

    fun moveDesktopIcon(
        packageName: String,
        column: Int,
        row: Int,
        maxColumns: Int = 8,
    ) {
        viewModelScope.launch {
            val occupied =
                persistedState.iconPositions
                    .filterKeys { it != packageName }
                    .values
                    .map {
                        org.open.desktop.core
                            .GridPosition(it.first, it.second)
                    }.toSet()
            val position =
                DesktopGrid.nearestFreePosition(
                    org.open.desktop.core
                        .GridPosition(column, row),
                    occupied,
                    maxColumns,
                )
            val next = persistedState.iconPositions + (packageName to (position.column to position.row))
            container.settingsRepository.saveIconPositions(next)
        }
    }

    fun updateSettings(transform: (DesktopSettings) -> DesktopSettings) {
        viewModelScope.launch {
            container.settingsRepository.updateSettings { current ->
                val next = transform(current)
                next.copy(
                    iconSizeDp = DesktopGrid.clampIconSize(next.iconSizeDp),
                    desktopScalingPercent = DesktopGrid.clampScaling(next.desktopScalingPercent),
                )
            }
        }
    }

    fun resetConfiguration() {
        viewModelScope.launch {
            container.settingsRepository.reset()
            showMessage("OpenDesktop configuration was reset")
        }
    }

    fun createWorkspace() {
        viewModelScope.launch {
            val next = Workspaces.create(persistedState.workspaces, UUID.randomUUID().toString())
            container.settingsRepository.saveWorkspaces(next, next.last().id)
        }
    }

    fun selectWorkspace(id: String) {
        viewModelScope.launch {
            container.settingsRepository.saveWorkspaces(persistedState.workspaces, id)
        }
    }

    fun renameWorkspace(
        id: String,
        name: String,
    ) {
        viewModelScope.launch {
            container.settingsRepository.saveWorkspaces(
                Workspaces.rename(persistedState.workspaces, id, name),
                persistedState.activeWorkspaceId,
            )
        }
    }

    fun removeWorkspace(id: String) {
        if (persistedState.workspaces.size <= 1) {
            showMessage("At least one workspace is required")
            return
        }
        viewModelScope.launch {
            val next = Workspaces.remove(persistedState.workspaces, id)
            val active = if (persistedState.activeWorkspaceId == id) next.first().id else persistedState.activeWorkspaceId
            container.settingsRepository.saveWorkspaces(next, active)
        }
    }

    fun toggleLauncher() {
        val open = !_uiState.value.launcherOpen
        closeOverlays()
        _uiState.update { it.copy(launcherOpen = open) }
    }

    fun openSettings() = openOnly { it.copy(settingsOpen = true) }

    fun openFiles() = openOnly { it.copy(filesOpen = true) }

    fun openNotifications() = openOnly { it.copy(notificationsOpen = true) }

    fun openClipboard() {
        openOnly {
            it.copy(
                clipboardOpen = true,
                clipboardHistoryEnabled = container.clipboardRepository.historyEnabled,
                currentClipboardText = container.clipboardRepository.readCurrentText(),
            )
        }
    }

    fun openDisplaySettings() = openOnly { it.copy(displayOpen = true) }

    fun openGlobalSearch() = openOnly { it.copy(globalSearchOpen = true) }

    private fun openOnly(transform: (DesktopUiState) -> DesktopUiState) {
        closeOverlays()
        _uiState.update(transform)
    }

    fun closeOverlays() {
        _uiState.update {
            it.copy(
                launcherOpen = false,
                settingsOpen = false,
                filesOpen = false,
                notificationsOpen = false,
                clipboardOpen = false,
                displayOpen = false,
                globalSearchOpen = false,
            )
        }
    }

    fun handleEscape(): Boolean {
        val state = _uiState.value
        val handled = state.launcherOpen || state.settingsOpen || state.filesOpen || state.notificationsOpen || state.clipboardOpen || state.displayOpen || state.globalSearchOpen
        if (handled) closeOverlays()
        return handled
    }

    fun updateGlobalQuery(query: String) {
        _uiState.update { it.copy(globalQuery = query) }
        searchJob?.cancel()
        searchJob =
            viewModelScope.launch {
                val normalized = query.trim().lowercase()
                if (normalized.isBlank()) {
                    _uiState.update { it.copy(globalResults = emptyList()) }
                    return@launch
                }
                val applicationResults =
                    _uiState.value.applications.mapNotNull { app ->
                        AppCatalogue.score(app, normalized)?.let { score -> SearchResult.Application(app, score + 100) }
                    }
                val settingsResults =
                    settingsSearchEntries.mapNotNull { entry ->
                        val haystack = "${entry.title} ${entry.subtitle}".lowercase()
                        if (haystack.contains(normalized)) entry.copy(score = 180 - haystack.indexOf(normalized)) else null
                    }
                val fileResults =
                    _uiState.value.fileBrowser.rootUri
                        ?.let { root ->
                            container.fileRepository.search(root.toUri(), normalized).getOrDefault(emptyList()).map { file ->
                                SearchResult.File(
                                    uri = file.uri.toString(),
                                    title = file.name,
                                    subtitle = file.displayType,
                                    score = 80,
                                )
                            }
                        }.orEmpty()
                val results =
                    (applicationResults + settingsResults + fileResults)
                        .sortedByDescending { it.score }
                        .take(30)
                _uiState.update { it.copy(globalResults = results) }
            }
    }

    fun openSearchResult(result: SearchResult) {
        when (result) {
            is SearchResult.Application -> launchApplication(result.app)
            is SearchResult.Setting -> openSettings()
            is SearchResult.File -> openFileUri(result.uri.toUri())
        }
    }

    fun selectFileTree(uri: Uri) {
        val flags = Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION
        runCatching { container.applicationContext.contentResolver.takePersistableUriPermission(uri, flags) }
            .recoverCatching { container.applicationContext.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION) }
        viewModelScope.launch {
            container.settingsRepository.setFileRoot(uri.toString())
            browseFiles(uri, clearPath = true)
        }
    }

    fun browseFiles(
        uri: Uri,
        clearPath: Boolean = false,
    ) {
        val browser = _uiState.value.fileBrowser
        _uiState.update {
            it.copy(fileBrowser = browser.copy(currentUri = uri.toString(), loading = true, error = null, path = if (clearPath) emptyList() else browser.path))
        }
        viewModelScope.launch {
            container.fileRepository
                .listChildren(uri)
                .onSuccess { entries ->
                    _uiState.update {
                        it.copy(fileBrowser = it.fileBrowser.copy(currentUri = uri.toString(), entries = entries, loading = false, error = null))
                    }
                }.onFailure { error ->
                    _uiState.update {
                        it.copy(fileBrowser = it.fileBrowser.copy(loading = false, error = error.message ?: "Files could not be read"))
                    }
                }
        }
    }

    fun openFileEntry(entry: FileEntry) {
        if (entry.isDirectory) {
            _uiState.update { it.copy(fileBrowser = it.fileBrowser.copy(path = it.fileBrowser.path + entry)) }
            browseFiles(entry.uri)
        } else {
            openFileUri(entry.uri)
        }
    }

    fun openFileUri(uri: Uri) {
        val entry =
            _uiState.value.fileBrowser.entries
                .firstOrNull { it.uri == uri }
        val intent =
            Intent(Intent.ACTION_VIEW)
                .setDataAndType(uri, entry?.mimeType ?: "*/*")
                .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
        try {
            container.applicationContext.startActivity(intent)
        } catch (error: ActivityNotFoundException) {
            showMessage("No installed application can open this file")
        }
    }

    fun navigateFileUp() {
        val path = _uiState.value.fileBrowser.path
        if (path.isEmpty()) return
        val nextPath = path.dropLast(1)
        val target =
            nextPath.lastOrNull()?.uri ?: _uiState.value.fileBrowser.rootUri
                ?.let(Uri::parse) ?: return
        _uiState.update { it.copy(fileBrowser = it.fileBrowser.copy(path = nextPath)) }
        browseFiles(target)
    }

    fun createFolder(name: String) {
        val current =
            _uiState.value.fileBrowser.currentUri
                ?.let(Uri::parse) ?: return
        viewModelScope.launch {
            container.fileRepository
                .createFolder(current, name)
                .onSuccess { browseFiles(current) }
                .onFailure { showMessage(it.message ?: "Folder could not be created") }
        }
    }

    fun renameFile(
        entry: FileEntry,
        name: String,
    ) {
        viewModelScope.launch {
            container.fileRepository
                .rename(entry.uri, name)
                .onSuccess { refreshCurrentFolder() }
                .onFailure { showMessage(it.message ?: "Item could not be renamed") }
        }
    }

    fun deleteFile(entry: FileEntry) {
        viewModelScope.launch {
            container.fileRepository
                .delete(entry.uri)
                .onSuccess { refreshCurrentFolder() }
                .onFailure { showMessage(it.message ?: "Item could not be deleted") }
        }
    }

    fun copyFileEntry(
        entry: FileEntry,
        move: Boolean = false,
    ) {
        fileClipboard = entry to move
        showMessage((if (move) "Cut " else "Copied ") + entry.name)
    }

    fun pasteFileClipboard() {
        val clipboard = fileClipboard ?: return
        val entry = clipboard.first
        val move = clipboard.second
        val target =
            _uiState.value.fileBrowser.currentUri
                ?.let(Uri::parse) ?: return
        viewModelScope.launch {
            container.fileRepository
                .copyInto(entry.uri, target)
                .onSuccess {
                    if (move) container.fileRepository.delete(entry.uri)
                    fileClipboard = null
                    refreshCurrentFolder()
                }.onFailure { showMessage(it.message ?: "Item could not be pasted") }
        }
    }

    fun hasFileClipboard(): Boolean = fileClipboard != null

    private fun refreshCurrentFolder() {
        _uiState.value.fileBrowser.currentUri
            ?.let { browseFiles(it.toUri()) }
    }

    fun setClipboardHistoryEnabled(enabled: Boolean) {
        container.clipboardRepository.setHistoryEnabled(enabled)
        _uiState.update {
            it.copy(
                clipboardHistoryEnabled = enabled,
                currentClipboardText = container.clipboardRepository.readCurrentText(),
            )
        }
    }

    fun refreshClipboardPreview() {
        container.clipboardRepository.captureCurrentClipboard()
        _uiState.update { it.copy(currentClipboardText = container.clipboardRepository.readCurrentText()) }
    }

    fun clearClipboardHistory() = container.clipboardRepository.clearHistory()

    fun copyClipboardEntry(entry: ClipboardEntry) {
        container.clipboardRepository.copyText(entry.text)
        showMessage("Copied to clipboard")
    }

    override fun onCleared() {
        container.clipboardRepository.close()
        super.onCleared()
    }

    fun clearNotifications() = container.notificationRepository.clearLocalNotifications()

    fun dismissNotification(key: String) = container.notificationRepository.dismiss(key)

    fun openNotificationAccessSettings() {
        try {
            container.applicationContext.startActivity(container.notificationRepository.notificationAccessSettingsIntent())
        } catch (error: ActivityNotFoundException) {
            showMessage("Android notification settings are unavailable")
        }
    }

    fun showMessage(message: String?) {
        _uiState.update { it.copy(transientMessage = message) }
    }

    private val settingsSearchEntries =
        listOf(
            SearchResult.Setting("appearance", "Appearance", "Theme, wallpaper, icon size and desktop spacing", 0),
            SearchResult.Setting("taskbar", "Taskbar", "Position, visibility, pinned applications and clock", 0),
            SearchResult.Setting("display", "Display", "External display information and scaling", 0),
            SearchResult.Setting("files", "Files", "Storage access and file manager", 0),
            SearchResult.Setting("notifications", "Notifications", "Notification access and desktop notification centre", 0),
            SearchResult.Setting("diagnostics", "Diagnostics", "Version, compatibility and permissions", 0),
        )

    companion object {
        fun factory(container: AppContainer): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T = DesktopViewModel(container) as T
            }
    }
}
