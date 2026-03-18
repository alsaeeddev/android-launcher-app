package com.premierlauncher.data.database

import androidx.room.*
import com.premierlauncher.data.model.DockItemEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface DockDao {

    @Query("SELECT * FROM dock_items ORDER BY position ASC")
    fun observeAll(): Flow<List<DockItemEntity>>

    @Upsert
    suspend fun upsert(item: DockItemEntity)

    @Upsert
    suspend fun upsertAll(items: List<DockItemEntity>)

    @Query("UPDATE dock_items SET packageName = :packageName WHERE position = :position")
    suspend fun setSlot(position: Int, packageName: String)

    @Query("UPDATE dock_items SET packageName = '' WHERE packageName = :packageName")
    suspend fun clearByPackage(packageName: String)
}
