package com.premierlauncher.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Room entity tracking which apps are locked behind PIN/biometric.
 *
 * @param packageName  Unique ID of the locked app.
 * @param isLocked     Toggle; true = requires auth before launch.
 */
@Entity(tableName = "app_locks")
data class AppLockEntity(
    @PrimaryKey val packageName: String,
    val isLocked: Boolean = true
)
