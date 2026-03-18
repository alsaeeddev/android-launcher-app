package com.premierlauncher.data.repository

import android.content.Context
import android.content.pm.PackageManager
import com.premierlauncher.data.database.AppDao
import com.premierlauncher.data.database.AppLockDao
import com.premierlauncher.data.database.DockDao
import com.premierlauncher.data.database.FolderDao
import com.premierlauncher.data.model.AppEntity
import com.premierlauncher.data.model.AppLockEntity
import com.premierlauncher.data.model.DockItemEntity
import com.premierlauncher.data.model.FolderEntity
import com.premierlauncher.domain.AppInfo
import com.premierlauncher.domain.DockItem
import com.premierlauncher.domain.FolderInfo
import com.premierlauncher.utils.IconCache
import com.premierlauncher.utils.PackageUtils
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import timber.log.Timber
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Single source of truth for all launcher data.
 *
 * Merges live data from:
 *  - Room (persisted layout/positions)
 *  - PackageManager (installed apps + icons)
 *  - IconCache (in-memory bitmap LRU)
 *
 * All public methods are safe to call from any coroutine context — heavy
 * work is dispatched to [Dispatchers.IO].
 */
@Singleton
class AppRepository @Inject constructor(
    @ApplicationContext private val context: Context,
    private val appDao: AppDao,
    private val folderDao: FolderDao,
    private val dockDao: DockDao,
    private val appLockDao: AppLockDao,
    private val iconCache: IconCache,
    private val packageUtils: PackageUtils
) {

    // ─── App Grid ──────────────────────────────────────────────────────────────

    /**
     * Reactive stream of [AppInfo] objects visible in the home grid.
     * Combines Room layout data with live PackageManager icon loads.
     */
    val visibleApps: Flow<List<AppInfo>> = appDao.observeVisible().map { entities ->
        entities.mapNotNull { entity ->
            buildAppInfo(entity)
        }
    }

    /**
     * Reactive stream of ALL apps (including hidden), used in Settings > App Hide.
     */
    val allApps: Flow<List<AppInfo>> = appDao.observeAll().map { entities ->
        entities.mapNotNull { entity -> buildAppInfo(entity) }
    }

    /**
     * Build an [AppInfo] domain model from an [AppEntity] + PackageManager.
     * Returns null if the package is no longer installed.
     */
    private suspend fun buildAppInfo(entity: AppEntity): AppInfo? {
        return withContext(Dispatchers.IO) {
            try {
                val pm = context.packageManager
                val appInfo = pm.getApplicationInfo(entity.packageName, 0)
                val label = pm.getApplicationLabel(appInfo).toString()
                val icon = iconCache.getOrLoad(entity.packageName) {
                    appInfo.loadIcon(pm)
                }
                AppInfo(
                    packageName = entity.packageName,
                    label = label,
                    icon = icon,
                    page = entity.page,
                    position = entity.position,
                    isHidden = entity.isHidden,
                    folderId = entity.folderId
                )
            } catch (e: PackageManager.NameNotFoundException) {
                Timber.w("Package removed: ${entity.packageName}")
                // Clean up stale record
                appDao.deleteByPackage(entity.packageName)
                null
            }
        }
    }

    // ─── Sync installed apps ────────────────────────────────────────────────────

    /**
     * Queries PackageManager for ALL launchable apps and upserts them into Room.
     * Existing position data is preserved; new apps are appended to the last page.
     *
     * Call this on app start and when receiving [Intent.ACTION_PACKAGE_ADDED].
     */
    suspend fun syncInstalledApps() = withContext(Dispatchers.IO) {
        val installed = packageUtils.getInstalledApps()
        val existing = appDao.observeAll()
        // Upsert ensures we don't overwrite existing position data
        installed.forEach { pkg ->
            val existing = appDao.getByPackage(pkg)
            if (existing == null) {
                appDao.upsert(AppEntity(packageName = pkg))
            }
        }
        Timber.d("Synced ${installed.size} installed apps")
    }

    // ─── Layout management ──────────────────────────────────────────────────────

    suspend fun moveApp(packageName: String, page: Int, position: Int) =
        withContext(Dispatchers.IO) {
            appDao.updatePosition(packageName, page, position)
        }

    suspend fun setAppHidden(packageName: String, hidden: Boolean) =
        withContext(Dispatchers.IO) {
            appDao.setHidden(packageName, hidden)
        }

    suspend fun moveAppToFolder(packageName: String, folderId: String?) =
        withContext(Dispatchers.IO) {
            appDao.updateFolder(packageName, folderId)
        }

    // ─── Folders ────────────────────────────────────────────────────────────────

    val folders: Flow<List<FolderInfo>> = combine(
        folderDao.observeAll(),
        appDao.observeAll()
    ) { folderEntities, appEntities ->
        folderEntities.map { folder ->
            val folderApps = appEntities
                .filter { it.folderId == folder.folderId }
                .mapNotNull { buildAppInfo(it) }
            FolderInfo(
                folderId = folder.folderId,
                name = folder.name,
                apps = folderApps,
                page = folder.page,
                position = folder.position
            )
        }
    }

    suspend fun createFolder(folder: FolderEntity) = withContext(Dispatchers.IO) {
        folderDao.upsert(folder)
    }

    suspend fun renameFolder(folderId: String, name: String) = withContext(Dispatchers.IO) {
        folderDao.rename(folderId, name)
    }

    suspend fun deleteFolder(folderId: String) = withContext(Dispatchers.IO) {
        // Move all contained apps back to the grid first
        appDao.observeByFolder(folderId).collect { apps ->
            apps.forEach { appDao.updateFolder(it.packageName, null) }
        }
        folderDao.deleteById(folderId)
    }

    // ─── Dock ───────────────────────────────────────────────────────────────────

    val dockItems: Flow<List<DockItem>> = dockDao.observeAll().map { entities ->
        entities.map { DockItem(position = it.position, packageName = it.packageName) }
    }

    suspend fun setDockSlot(position: Int, packageName: String) = withContext(Dispatchers.IO) {
        dockDao.setSlot(position, packageName)
    }

    suspend fun initDefaultDock(packages: List<String>) = withContext(Dispatchers.IO) {
        packages.take(4).forEachIndexed { index, pkg ->
            dockDao.upsert(DockItemEntity(position = index, packageName = pkg))
        }
    }

    // ─── App Lock ───────────────────────────────────────────────────────────────

    val lockedApps: Flow<List<AppLockEntity>> = appLockDao.observeAll()

    suspend fun setAppLocked(packageName: String, locked: Boolean) = withContext(Dispatchers.IO) {
        if (locked) {
            appLockDao.upsert(AppLockEntity(packageName = packageName, isLocked = true))
        } else {
            appLockDao.deleteByPackage(packageName)
        }
    }

    suspend fun isAppLocked(packageName: String): Boolean = withContext(Dispatchers.IO) {
        appLockDao.isLocked(packageName) ?: false
    }
}
