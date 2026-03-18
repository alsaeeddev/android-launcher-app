package com.premierlauncher.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Room entity representing a single app's position in the launcher grid.
 *
 * @param packageName  Unique identifier; also the primary key.
 * @param label        Display name of the app.
 * @param page         Which home screen page (0-indexed) the app sits on.
 * @param position     Grid cell index within the page (0-indexed, row-major).
 * @param isHidden     Whether the app is hidden from the grid.
 * @param folderId     Non-null if the app is inside a folder; else null.
 */
@Entity(tableName = "apps")
data class AppEntity(
    @PrimaryKey val packageName: String,
    val label: String = "",
    val page: Int = 0,
    val position: Int = 0,
    val isHidden: Boolean = false,
    val folderId: String? = null
)
