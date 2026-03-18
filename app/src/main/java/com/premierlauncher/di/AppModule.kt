package com.premierlauncher.di

import android.content.Context
import androidx.room.Room
import com.premierlauncher.data.database.AppDao
import com.premierlauncher.data.database.AppLockDao
import com.premierlauncher.data.database.DockDao
import com.premierlauncher.data.database.FolderDao
import com.premierlauncher.data.database.LauncherDatabase
import com.premierlauncher.notifications.NotificationRepository
import com.premierlauncher.utils.IconCache
import com.premierlauncher.utils.PackageUtils
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Hilt module providing all application-scoped singletons.
 *
 * Installed in [SingletonComponent] so each binding lives for the entire app lifetime.
 */
@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    // ─── Room Database ──────────────────────────────────────────────────────────

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): LauncherDatabase =
        Room.databaseBuilder(
            context,
            LauncherDatabase::class.java,
            LauncherDatabase.DATABASE_NAME
        )
            // Use migration strategies in production; destructive for MVP/dev.
            .fallbackToDestructiveMigration()
            .build()

    @Provides fun provideAppDao(db: LauncherDatabase): AppDao = db.appDao()
    @Provides fun provideFolderDao(db: LauncherDatabase): FolderDao = db.folderDao()
    @Provides fun provideDockDao(db: LauncherDatabase): DockDao = db.dockDao()
    @Provides fun provideAppLockDao(db: LauncherDatabase): AppLockDao = db.appLockDao()

    // ─── Utilities ──────────────────────────────────────────────────────────────

    @Provides
    @Singleton
    fun provideIconCache(): IconCache = IconCache(maxSize = 80)

    @Provides
    @Singleton
    fun providePackageUtils(@ApplicationContext context: Context): PackageUtils =
        PackageUtils(context)

    // ─── Notification Repository ────────────────────────────────────────────────

    @Provides
    @Singleton
    fun provideNotificationRepository(): NotificationRepository = NotificationRepository()
}
