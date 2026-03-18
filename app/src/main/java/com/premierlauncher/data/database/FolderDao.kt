package com.premierlauncher.data.database

import androidx.room.*
import com.premierlauncher.data.model.FolderEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface FolderDao {

    @Query("SELECT * FROM folders ORDER BY page ASC, position ASC")
    fun observeAll(): Flow<List<FolderEntity>>

    @Query("SELECT * FROM folders WHERE folderId = :id LIMIT 1")
    suspend fun getById(id: String): FolderEntity?

    @Upsert
    suspend fun upsert(folder: FolderEntity)

    @Delete
    suspend fun delete(folder: FolderEntity)

    @Query("DELETE FROM folders WHERE folderId = :id")
    suspend fun deleteById(id: String)

    @Query("UPDATE folders SET name = :name WHERE folderId = :id")
    suspend fun rename(id: String, name: String)

    @Query("UPDATE folders SET page = :page, position = :position WHERE folderId = :id")
    suspend fun updatePosition(id: String, page: Int, position: Int)
}
