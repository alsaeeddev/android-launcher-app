package com.premierlauncher.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.premierlauncher.billing.BillingManager
import com.premierlauncher.data.model.FolderEntity
import com.premierlauncher.data.repository.AppRepository
import com.premierlauncher.domain.AppInfo
import com.premierlauncher.domain.DockItem
import com.premierlauncher.domain.FolderInfo
import com.premierlauncher.notifications.NotificationRepository
import com.premierlauncher.utils.PreferencesManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import timber.log.Timber
import java.util.UUID
import javax.inject.Inject

// ─── UI State ────────────────────────────────────────────────────────────────────

/**
 * Immutable snapshot of the entire launcher UI at any given moment.
 * The VM exposes this as a [StateFlow]; Compose collects it once and
 * only recomposes subtrees that actually read changed properties.
 */
data class LauncherUiState(
    // Grid data
    val pages: List<List<AppInfo>> = emptyList(),   // pages[pageIndex] = list of AppInfo
    val folders: List<FolderInfo>  = emptyList(),
    val dockItems: List<DockItem>  = emptyList(),

    // Overlay states
    val isEditMode: Boolean        = false,
    val openFolderId: String?      = null,          // null = no folder open
    val isSearchOpen: Boolean      = false,

    // Search
    val searchQuery: String        = "",
    val searchResults: List<AppInfo> = emptyList(),

    // Settings
    val isDarkTheme: Boolean       = false,
    val iconSizeDp: Float          = PreferencesManager.DEFAULT_ICON_SIZE_DP,
    val gridColumns: Int           = PreferencesManager.DEFAULT_GRID_COLUMNS,
    val showLabels: Boolean        = true,
    val showDock: Boolean          = true,

    // Badge counts (packageName → count)
    val badgeCounts: Map<String, Int> = emptyMap(),

    // Premium
    val isPro: Boolean             = false,

    // App lock — which app to authenticate before launching
    val pendingLockPackage: String? = null,

    // Loading flag
    val isLoading: Boolean         = true
)

// ─── UI Event (one-shot side effects) ───────────────────────────────────────────

/**
 * Sealed class for events that the UI must handle exactly ONCE
 * (navigation, toasts, launch-intent, etc.).
 */
sealed class LauncherEvent {
    data class LaunchApp(val packageName: String) : LauncherEvent()
    data class ShowToast(val message: String)     : LauncherEvent()
    object NavigateToSettings                     : LauncherEvent()
    object NavigateToSearch                       : LauncherEvent()
}

// ─── ViewModel ───────────────────────────────────────────────────────────────────

@HiltViewModel
class LauncherViewModel @Inject constructor(
    private val repository: AppRepository,
    private val prefs: PreferencesManager,
    private val notifRepo: NotificationRepository,
    private val billing: BillingManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(LauncherUiState())
    val uiState: StateFlow<LauncherUiState> = _uiState.asStateFlow()

    private val _events = MutableSharedFlow<LauncherEvent>(extraBufferCapacity = 8)
    val events: SharedFlow<LauncherEvent> = _events.asSharedFlow()

    // All installed apps (authoritative list from Room + PackageManager)
    private var allAppsCache: List<AppInfo> = emptyList()

    init {
        observePreferences()
        observeApps()
        observeFolders()
        observeDock()
        observeBadges()
        observeBilling()
        syncApps()
    }

    // ─── Observation ──────────────────────────────────────────────────────────

    private fun observeApps() {
        viewModelScope.launch {
            repository.visibleApps.collect { apps ->
                allAppsCache = apps
                val grouped = buildPages(apps, _uiState.value.gridColumns)
                _uiState.update { it.copy(pages = grouped, isLoading = false) }
            }
        }
    }

    private fun observeFolders() {
        viewModelScope.launch {
            repository.folders.collect { folders ->
                _uiState.update { it.copy(folders = folders) }
            }
        }
    }

    private fun observeDock() {
        viewModelScope.launch {
            repository.dockItems.collect { dock ->
                _uiState.update { it.copy(dockItems = dock) }
            }
        }
    }

    private fun observeBadges() {
        viewModelScope.launch {
            notifRepo.badgeCounts.collect { counts ->
                _uiState.update { it.copy(badgeCounts = counts) }
            }
        }
    }

    private fun observePreferences() {
        viewModelScope.launch {
            combine(
                prefs.isDarkTheme,
                prefs.iconSizeDp,
                prefs.gridColumns,
                prefs.showLabels,
                prefs.showDock
            ) { dark, iconSize, cols, labels, dock ->
                Tuple5(dark, iconSize, cols, labels, dock)
            }.collect { (dark, iconSize, cols, labels, dock) ->
                _uiState.update {
                    it.copy(
                        isDarkTheme  = dark,
                        iconSizeDp   = iconSize,
                        gridColumns  = cols,
                        showLabels   = labels,
                        showDock     = dock,
                        pages        = buildPages(allAppsCache, cols)
                    )
                }
            }
        }
    }

    private fun observeBilling() {
        viewModelScope.launch {
            billing.isPro.collect { isPro ->
                _uiState.update { it.copy(isPro = isPro) }
            }
        }
    }

    // ─── Sync ─────────────────────────────────────────────────────────────────

    private fun syncApps() {
        viewModelScope.launch {
            try {
                repository.syncInstalledApps()
            } catch (e: Exception) {
                Timber.e(e, "syncInstalledApps failed")
            }
        }
    }

    // ─── Layout paging ────────────────────────────────────────────────────────

    /**
     * Group a flat list of [AppInfo] into pages of [columns] × 5 cells.
     * Apps are sorted first by [AppInfo.page] then by [AppInfo.position].
     */
    private fun buildPages(apps: List<AppInfo>, columns: Int): List<List<AppInfo>> {
        val pageSize = columns * 5
        val sortedApps = apps.sortedWith(compareBy({ it.page }, { it.position }))
        if (sortedApps.isEmpty()) return emptyList()
        val maxPage = sortedApps.maxOf { it.page }
        return (0..maxPage).map { page ->
            sortedApps.filter { it.page == page }
        }
    }

    // ─── App actions ──────────────────────────────────────────────────────────

    /** Called when user taps an app icon. Checks lock state first. */
    fun onAppTap(app: AppInfo) {
        viewModelScope.launch {
            if (repository.isAppLocked(app.packageName)) {
                _uiState.update { it.copy(pendingLockPackage = app.packageName) }
            } else {
                _events.emit(LauncherEvent.LaunchApp(app.packageName))
            }
        }
    }

    /** Called after successful PIN/biometric auth. */
    fun onLockAuthenticated() {
        val pkg = _uiState.value.pendingLockPackage ?: return
        _uiState.update { it.copy(pendingLockPackage = null) }
        viewModelScope.launch { _events.emit(LauncherEvent.LaunchApp(pkg)) }
    }

    fun onLockDismissed() {
        _uiState.update { it.copy(pendingLockPackage = null) }
    }

    // ─── Edit mode ────────────────────────────────────────────────────────────

    fun toggleEditMode() {
        _uiState.update { it.copy(isEditMode = !it.isEditMode) }
    }

    fun exitEditMode() {
        _uiState.update { it.copy(isEditMode = false) }
    }

    // ─── Move / reorder ───────────────────────────────────────────────────────

    fun moveApp(packageName: String, toPage: Int, toPosition: Int) {
        viewModelScope.launch {
            repository.moveApp(packageName, toPage, toPosition)
        }
    }

    fun hideApp(packageName: String) {
        viewModelScope.launch {
            repository.setAppHidden(packageName, true)
        }
    }

    fun unhideApp(packageName: String) {
        viewModelScope.launch {
            repository.setAppHidden(packageName, false)
        }
    }

    // ─── Folder ───────────────────────────────────────────────────────────────

    /**
     * Create a folder containing [sourcePackage] and [targetPackage].
     * Both apps are moved inside the new folder.
     */
    fun createFolder(sourcePackage: String, targetApp: AppInfo) {
        viewModelScope.launch {
            val folderId = UUID.randomUUID().toString()
            val folder = FolderEntity(
                folderId = folderId,
                name     = "Folder",
                page     = targetApp.page,
                position = targetApp.position
            )
            repository.createFolder(folder)
            repository.moveAppToFolder(sourcePackage, folderId)
            repository.moveAppToFolder(targetApp.packageName, folderId)
        }
    }

    fun openFolder(folderId: String) {
        _uiState.update { it.copy(openFolderId = folderId) }
    }

    fun closeFolder() {
        _uiState.update { it.copy(openFolderId = null) }
    }

    fun renameFolder(folderId: String, name: String) {
        viewModelScope.launch { repository.renameFolder(folderId, name) }
    }

    // ─── Search ───────────────────────────────────────────────────────────────

    fun openSearch() {
        _uiState.update { it.copy(isSearchOpen = true, searchQuery = "", searchResults = emptyList()) }
    }

    fun closeSearch() {
        _uiState.update { it.copy(isSearchOpen = false, searchQuery = "", searchResults = emptyList()) }
    }

    fun onSearchQuery(query: String) {
        val results = if (query.isBlank()) emptyList()
        else allAppsCache.filter { it.label.contains(query, ignoreCase = true) }
        _uiState.update { it.copy(searchQuery = query, searchResults = results) }
    }

    // ─── Dock ─────────────────────────────────────────────────────────────────

    fun setDockSlot(position: Int, packageName: String) {
        viewModelScope.launch { repository.setDockSlot(position, packageName) }
    }

    // ─── Settings mutations ───────────────────────────────────────────────────

    fun setDarkTheme(value: Boolean) = viewModelScope.launch { prefs.setDarkTheme(value) }
    fun setIconSize(dp: Float)       = viewModelScope.launch { prefs.setIconSizeDp(dp) }
    fun setGridColumns(cols: Int)    = viewModelScope.launch { prefs.setGridColumns(cols) }
    fun setShowLabels(value: Boolean)= viewModelScope.launch { prefs.setShowLabels(value) }
    fun setShowDock(value: Boolean)  = viewModelScope.launch { prefs.setShowDock(value) }

    // ─── App lock ─────────────────────────────────────────────────────────────

    fun setAppLocked(packageName: String, locked: Boolean) {
        viewModelScope.launch { repository.setAppLocked(packageName, locked) }
    }
}

// Helper data class for combining 5 flows (Kotlin doesn't have Tuple5)
private data class Tuple5<A, B, C, D, E>(val a: A, val b: B, val c: C, val d: D, val e: E)

private operator fun <A, B, C, D, E> Tuple5<A, B, C, D, E>.component1() = a
private operator fun <A, B, C, D, E> Tuple5<A, B, C, D, E>.component2() = b
private operator fun <A, B, C, D, E> Tuple5<A, B, C, D, E>.component3() = c
private operator fun <A, B, C, D, E> Tuple5<A, B, C, D, E>.component4() = d
private operator fun <A, B, C, D, E> Tuple5<A, B, C, D, E>.component5() = e
