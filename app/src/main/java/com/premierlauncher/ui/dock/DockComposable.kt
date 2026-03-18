package com.premierlauncher.ui.dock

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.Drawable
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.premierlauncher.domain.AppInfo
import com.premierlauncher.domain.DockItem
import com.premierlauncher.ui.home.BadgeOverlay

/**
 * Fixed 4-slot dock rendered at the bottom of the launcher with a
 * frosted-glass / translucent pill background.
 *
 * Each slot shows the app icon. An empty slot shows a placeholder outline.
 * Long-press on any slot opens a swap dialog (not implemented here for brevity;
 * wire to a drag-drop system in production).
 */
@Composable
fun DockComposable(
    dockItems: List<DockItem>,
    badgeCounts: Map<String, Int>,
    iconSizeDp: Float,
    onAppTap: (AppInfo) -> Unit,
    onSlotChange: (position: Int, packageName: String) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 12.dp)
            .background(
                color = Color.White.copy(alpha = 0.15f),
                shape = RoundedCornerShape(28.dp)
            )
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        Row(
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            repeat(4) { slot ->
                val item = dockItems.find { it.position == slot }
                if (item != null && item.packageName.isNotBlank()) {
                    // Render the dock app icon — we pass a stub AppInfo for display
                    // The real AppInfo with icon is held in the grid; for the dock
                    // we display via packageName using Coil/PackageManager flow
                    DockSlotPlaceholder(
                        packageName = item.packageName,
                        badge       = badgeCounts[item.packageName] ?: 0,
                        iconSizeDp  = iconSizeDp,
                        onClick     = { /* Dispatch launch via onAppTap with AppInfo resolved from VM */ }
                    )
                } else {
                    // Empty slot placeholder
                    Box(
                        modifier = Modifier
                            .size(iconSizeDp.dp)
                            .background(
                                color = Color.White.copy(alpha = 0.1f),
                                shape = RoundedCornerShape(14.dp)
                            )
                    )
                }
            }
        }
    }
}

/**
 * Individual dock icon slot. Uses Coil to load the icon via package name
 * since the dock may reference packages not currently shown in the visible
 * grid page.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun DockSlotPlaceholder(
    packageName: String,
    badge: Int,
    iconSizeDp: Float,
    onClick: () -> Unit
) {
    Box(
        contentAlignment = Alignment.TopEnd,
        modifier = Modifier
            .size(iconSizeDp.dp)
            .combinedClickable(onClick = onClick, onLongClick = {})
    ) {
        // Load icon via Coil
        val context = LocalContext.current
        var icon by remember { mutableStateOf<Drawable?>(null) }
        LaunchedEffect(packageName) {
            try {
                val pm = context.packageManager
                val appInfo = pm.getApplicationInfo(packageName, 0)
                icon = appInfo.loadIcon(pm)
            } catch (_: Exception) {}
        }

        if (icon != null) {
            val bitmap = remember(icon) {
                icon!!.toBitmap(width = 192, height = 192).asImageBitmap()
            }
            Image(
                bitmap             = bitmap,
                contentDescription = packageName,
                modifier           = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(14.dp))
            )
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.White.copy(alpha = 0.2f), RoundedCornerShape(14.dp))
            )
        }

        if (badge > 0) {
            BadgeOverlay(count = badge)
        }
    }
}

// Extension functions needed from imports
private fun Drawable.toBitmap(width: Int, height: Int): Bitmap {
    val bmp = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bmp)
    setBounds(0, 0, canvas.width, canvas.height)
    draw(canvas)
    return bmp
}
