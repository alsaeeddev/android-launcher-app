package com.premierlauncher.data.database

import androidx.room.*
import com.premierlauncher.data.model.AppLockEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface AppLockDao {

    @Query("SELECT * FROM app_locks")
    fun observeAll(): Flow<List<AppLockEntity>>

    @Query("SELECT * FROM app_locks WHERE packageName = :packageName LIMIT 1")
    suspend fun getByPackage(packageName: String): AppLockEntity?

    @Upsert
    suspend fun upsert(lock: AppLockEntity)

    @Query("DELETE FROM app_locks WHERE packageName = :packageName")
    suspend fun deleteByPackage(packageName: String)

    @Query("SELECT isLocked FROM app_locks WHERE packageName = :packageName LIMIT 1")
    suspend fun isLocked(packageName: String): Boolean?
}
