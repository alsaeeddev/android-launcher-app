package com.premierlauncher.utils

import android.content.Context
import android.os.Environment
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import com.premierlauncher.data.database.AppDao
import com.premierlauncher.data.database.DockDao
import com.premierlauncher.data.database.FolderDao
import com.premierlauncher.data.model.AppEntity
import com.premierlauncher.data.model.DockItemEntity
import com.premierlauncher.data.model.FolderEntity
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import timber.log.Timber
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Handles export and import of the launcher layout as a JSON snapshot.
 *
 * Export path: Downloads/PremierLauncher/backup_<timestamp>.json
 *
 * The JSON structure is:
 * {
 *   "version": 1,
 *   "apps": [...],
 *   "folders": [...],
 *   "dock": [...]
 * }
 */
@Singleton
class BackupRestoreManager @Inject constructor(
    @ApplicationContext private val context: Context,
    private val appDao: AppDao,
    private val folderDao: FolderDao,
    private val dockDao: DockDao
) {
    private val gson: Gson = GsonBuilder().setPrettyPrinting().create()

    data class LayoutSnapshot(
        val version: Int = 1,
        val apps: List<AppEntity>,
        val folders: List<FolderEntity>,
        val dock: List<DockItemEntity>
    )

    /**
     * Serialises the current Room layout to a JSON file in the Downloads folder.
     * @return The [File] written, or null if the operation failed.
     */
    suspend fun exportLayout(): File? = withContext(Dispatchers.IO) {
        try {
            val snapshot = LayoutSnapshot(
                apps    = appDao.observeAll().first(),
                folders = folderDao.observeAll().first(),
                dock    = dockDao.observeAll().first()
            )
            val json = gson.toJson(snapshot)

            val dir = File(
                Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS),
                "PremierLauncher"
            ).also { it.mkdirs() }

            val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
            val file = File(dir, "backup_$timestamp.json")
            file.writeText(json)
            Timber.i("Layout exported to ${file.absolutePath}")
            file
        } catch (e: Exception) {
            Timber.e(e, "Export failed")
            null
        }
    }

    /**
     * Reads a JSON snapshot file and upserts all records into Room.
     * Existing records not in the backup are NOT deleted (additive restore).
     * @return true on success.
     */
    suspend fun importLayout(json: String): Boolean = withContext(Dispatchers.IO) {
        try {
            val snapshot = gson.fromJson(json, LayoutSnapshot::class.java)
            appDao.upsertAll(snapshot.apps)
            snapshot.folders.forEach { folderDao.upsert(it) }
            dockDao.upsertAll(snapshot.dock)
            Timber.i("Layout imported: ${snapshot.apps.size} apps, ${snapshot.folders.size} folders")
            true
        } catch (e: Exception) {
            Timber.e(e, "Import failed")
            false
        }
    }

    /** Reads a backup file from [file] and delegates to [importLayout]. */
    suspend fun importFromFile(file: File): Boolean =
        importLayout(file.readText())
}
