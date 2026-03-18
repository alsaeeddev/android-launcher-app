package com.premierlauncher.data.database

import androidx.room.*
import com.premierlauncher.data.model.AppEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface AppDao {

    /** Observe all apps, ordered by page then position. */
    @Query("SELECT * FROM apps ORDER BY page ASC, position ASC")
    fun observeAll(): Flow<List<AppEntity>>

    /** Observe only visible (non-hidden) apps outside any folder. */
    @Query("SELECT * FROM apps WHERE isHidden = 0 AND folderId IS NULL ORDER BY page ASC, position ASC")
    fun observeVisible(): Flow<List<AppEntity>>

    /** Observe apps inside a specific folder. */
    @Query("SELECT * FROM apps WHERE folderId = :folderId")
    fun observeByFolder(folderId: String): Flow<List<AppEntity>>

    /** Find a single app. */
    @Query("SELECT * FROM apps WHERE packageName = :packageName LIMIT 1")
    suspend fun getByPackage(packageName: String): AppEntity?

    /** Insert or replace (upsert). */
    @Upsert
    suspend fun upsert(app: AppEntity)

    /** Upsert a batch of apps — used during initial load. */
    @Upsert
    suspend fun upsertAll(apps: List<AppEntity>)

    /** Delete an app record (e.g., when it's uninstalled). */
    @Delete
    suspend fun delete(app: AppEntity)

    /** Remove an uninstalled app by package name. */
    @Query("DELETE FROM apps WHERE packageName = :packageName")
    suspend fun deleteByPackage(packageName: String)

    /** Update position after drag-and-drop. */
    @Query("UPDATE apps SET page = :page, position = :position WHERE packageName = :packageName")
    suspend fun updatePosition(packageName: String, page: Int, position: Int)

    /** Move app into / out of a folder. */
    @Query("UPDATE apps SET folderId = :folderId WHERE packageName = :packageName")
    suspend fun updateFolder(packageName: String, folderId: String?)

    /** Toggle hidden flag. */
    @Query("UPDATE apps SET isHidden = :hidden WHERE packageName = :packageName")
    suspend fun setHidden(packageName: String, hidden: Boolean)
}
