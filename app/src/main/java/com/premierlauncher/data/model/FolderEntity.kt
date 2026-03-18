package com.premierlauncher.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Room entity representing a folder on the home screen.
 *
 * @param folderId   UUID string — primary key.
 * @param name       User-editable folder title.
 * @param page       Home screen page the folder sits on.
 * @param position   Grid position of the folder icon on its page.
 */
@Entity(tableName = "folders")
data class FolderEntity(
    @PrimaryKey val folderId: String,
    val name: String = "Folder",
    val page: Int = 0,
    val position: Int = 0
)
