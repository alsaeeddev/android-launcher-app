package com.premierlauncher.domain

/**
 * Domain model for one of the 4 dock slots at the bottom of the launcher.
 *
 * @param position     Dock position (0–3).
 * @param packageName  App assigned to this slot; empty string = vacant slot.
 */
data class DockItem(
    val position: Int,
    val packageName: String
)
