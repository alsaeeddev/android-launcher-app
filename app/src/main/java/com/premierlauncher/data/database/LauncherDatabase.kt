package com.premierlauncher.data.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.premierlauncher.data.model.AppEntity
import com.premierlauncher.data.model.AppLockEntity
import com.premierlauncher.data.model.DockItemEntity
import com.premierlauncher.data.model.FolderEntity

/**
 * Room database that persists the entire launcher layout.
 *
 * Version history:
 *   1 — initial schema
 *
 * Tip: Use a migration strategy (or fallbackToDestructiveMigration for dev) when
 * bumping [version] after changing entities.
 */
@Database(
    entities = [
        AppEntity::class,
        FolderEntity::class,
        DockItemEntity::class,
        AppLockEntity::class
    ],
    version = 1,
    exportSchema = true
)
abstract class LauncherDatabase : RoomDatabase() {
    abstract fun appDao(): AppDao
    abstract fun folderDao(): FolderDao
    abstract fun dockDao(): DockDao
    abstract fun appLockDao(): AppLockDao

    companion object {
        const val DATABASE_NAME = "launcher_db"
    }
}
