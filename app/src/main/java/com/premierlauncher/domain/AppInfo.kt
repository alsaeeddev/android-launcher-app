package com.premierlauncher.domain

import android.graphics.drawable.Drawable

/**
 * Domain model for a single installed app that appears on the launcher grid.
 *
 * @param packageName  Unique package identifier.
 * @param label        Human-readable app name.
 * @param icon         Loaded [Drawable] (nullable while loading / on first frame).
 * @param page         Home screen page index (0-based).
 * @param position     Grid cell index within the page (row-major, 0-based).
 * @param isHidden     True → app is hidden from the primary grid.
 * @param folderId     Non-null → the app is inside the named folder.
 * @param badgeCount   Unread notification count; 0 = no badge shown.
 */
data class AppInfo(
    val packageName: String,
    val label: String,
    val icon: Drawable? = null,
    val page: Int = 0,
    val position: Int = 0,
    val isHidden: Boolean = false,
    val folderId: String? = null,
    val badgeCount: Int = 0
)
