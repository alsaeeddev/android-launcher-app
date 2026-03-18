package com.premierlauncher.domain

/**
 * Domain model for a launcher folder.
 *
 * @param folderId   UUID string identifying this folder.
 * @param name       User-assigned title ("Folder", "Games", etc.)
 * @param apps       Ordered list of apps inside the folder.
 * @param page       Home screen page where the folder icon lives.
 * @param position   Grid position of the folder icon on its page.
 */
data class FolderInfo(
    val folderId: String,
    val name: String,
    val apps: List<AppInfo>,
    val page: Int,
    val position: Int
)
