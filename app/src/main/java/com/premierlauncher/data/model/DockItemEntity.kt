package com.premierlauncher.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Room entity representing one of the 4 dock slots at the bottom of the launcher.
 *
 * @param position     Dock slot index (0–3).
 * @param packageName  Package name of the pinned app (empty = empty slot).
 */
@Entity(tableName = "dock_items")
data class DockItemEntity(
    @PrimaryKey val position: Int,
    val packageName: String = ""
)
