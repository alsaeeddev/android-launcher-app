package com.premierlauncher.ui.home

import androidx.compose.animation.core.*
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.drawable.toBitmap
import com.premierlauncher.domain.AppInfo
import com.premierlauncher.domain.FolderInfo
import com.premierlauncher.ui.theme.BadgeRed
import com.premierlauncher.ui.theme.BadgeText
import com.premierlauncher.ui.theme.WpTileColors

// ─── Full-width tile package identifiers ─────────────────────────────────────────
private val FULL_WIDTH_PACKAGES = setOf(
    "com.whatsapp",
    "com.whatsapp.w4b",
    "com.facebook.katana",
    "com.facebook.lite",
    "com.instagram.android",
    "com.google.android.gm",                // Gmail
    "com.microsoft.office.outlook",         // Outlook
    "com.samsung.android.email.provider",   // Samsung Email
    "com.android.email",                    // AOSP Email
    "com.android.mms",
)

private fun isFullWidth(packageName: String): Boolean =
    FULL_WIDTH_PACKAGES.any { packageName.startsWith(it) }

private fun tileColorFor(packageName: String): Color {
    val idx = ((packageName.hashCode() % WpTileColors.size) + WpTileColors.size) % WpTileColors.size
    return WpTileColors[idx]
}

// ─── Row model ───────────────────────────────────────────────────────────────────
/**
 * Represents a single rendered row in the grid.
 *
 * [Standard]    – 1, 2, or 3 normal app tiles.
 *                 1 app  → fills full row
 *                 2 apps → each fills half the row (weight = 1f each)
 *                 3 apps → each fills one-third (weight = 1f each)
 * [FullWidth]   – App that always spans the entire row (WhatsApp, Facebook…)
 * [FolderRow]   – 1–3 folder tiles, same width logic as Standard.
 */
private sealed class GridRow {
    data class Standard(val apps: List<AppInfo>)       : GridRow()
    data class FullWidth(val app: AppInfo)              : GridRow()
    data class FolderRow(val folders: List<FolderInfo>): GridRow()
}

/**
 * Build the ordered list of [GridRow]s from a flat list of apps + folders.
 *
 * Rules:
 * - Full-width apps flush the current normal batch and get their own row.
 * - Remaining normal apps are grouped into chunks of 3.
 *   Each chunk is one [GridRow.Standard]; a partial chunk (1 or 2) renders
 *   with equal-weight tiles that expand to fill the available width.
 * - Folders are appended at the end in groups of 3.
 */
private fun buildGridRows(apps: List<AppInfo>, folders: List<FolderInfo>): List<GridRow> {
    val rows = mutableListOf<GridRow>()
    val normalBatch = mutableListOf<AppInfo>()

    fun flushBatch() {
        normalBatch.chunked(3).forEach { chunk -> rows.add(GridRow.Standard(chunk)) }
        normalBatch.clear()
    }

    for (app in apps) {
        if (isFullWidth(app.packageName)) {
            flushBatch()
            rows.add(GridRow.FullWidth(app))
        } else {
            normalBatch.add(app)
        }
    }
    flushBatch()

    folders.chunked(3).forEach { chunk -> rows.add(GridRow.FolderRow(chunk)) }

    return rows
}

// ─── AppGrid ─────────────────────────────────────────────────────────────────────

/**
 * Windows Phone–style app grid rendered as a [LazyColumn] of manually built rows.
 *
 * Using [LazyColumn] instead of [LazyVerticalGrid] gives exact control over tile
 * widths for partial rows:
 *   - 3 apps  → each at 1/3 width
 *   - 2 apps  → each at 1/2 width (no empty gap at end)
 *   - 1 app   → full row width
 *   - Full-width apps → always full row, regardless of surrounding content
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun AppGrid(
    apps: List<AppInfo>,
    folders: List<FolderInfo>,
    isEditMode: Boolean,
    badgeCounts: Map<String, Int>,
    gridColumns: Int,       // kept for API compatibility, WP always uses 3 columns
    iconSizeDp: Float,
    showLabels: Boolean,
    onAppTap: (AppInfo) -> Unit,
    onFolderTap: (FolderInfo) -> Unit,
    onAppMove: (packageName: String, page: Int, position: Int) -> Unit,
    onCreateFolder: (sourcePackage: String, targetApp: AppInfo) -> Unit,
    onHideApp: (packageName: String) -> Unit,
    modifier: Modifier = Modifier
) {
    // Jiggle animation (edit mode)
    val infiniteTransition = rememberInfiniteTransition(label = "jiggle")
    val jiggleAngle by infiniteTransition.animateFloat(
        initialValue = -2f,
        targetValue  = 2f,
        animationSpec = infiniteRepeatable(
            animation  = tween(durationMillis = 120, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "jiggle_angle"
    )

    val rows = remember(apps, folders) { buildGridRows(apps, folders) }

    LazyColumn(
        contentPadding = PaddingValues(start = 8.dp, end = 8.dp, top = 0.dp, bottom = 8.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
        modifier = modifier.fillMaxSize()
    ) {
        itemsIndexed(rows, key = { index, row ->
            when (row) {
                is GridRow.FullWidth  -> "fw_${row.app.packageName}"
                is GridRow.Standard   -> "std_${index}_${row.apps.firstOrNull()?.packageName}"
                is GridRow.FolderRow  -> "folder_${index}"
            }
        }) { _, row ->
            when (row) {
                is GridRow.FullWidth -> {
                    FullWidthTileRow(
                        app        = row.app,
                        badgeCount = badgeCounts[row.app.packageName] ?: 0,
                        isEditMode = isEditMode,
                        jiggleAngle = jiggleAngle,
                        onTap      = { onAppTap(row.app) }
                    )
                }

                is GridRow.Standard -> {
                    StandardTileRow(
                        apps        = row.apps,
                        badgeCounts = badgeCounts,
                        isEditMode  = isEditMode,
                        jiggleAngle = jiggleAngle,
                        iconSizeDp  = iconSizeDp.dp,
                        onTap       = onAppTap
                    )
                }

                is GridRow.FolderRow -> {
                    FolderTileRow(
                        folders     = row.folders,
                        isEditMode  = isEditMode,
                        jiggleAngle = jiggleAngle,
                        iconSizeDp  = iconSizeDp.dp,
                        showLabel   = showLabels,
                        onTap       = onFolderTap
                    )
                }
            }
        }
    }
}

// ─── Standard tile row (1, 2 or 3 apps) ─────────────────────────────────────────

@Composable
private fun StandardTileRow(
    apps: List<AppInfo>,
    badgeCounts: Map<String, Int>,
    isEditMode: Boolean,
    jiggleAngle: Float,
    iconSizeDp: Dp,
    onTap: (AppInfo) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        apps.forEach { app ->
            WpTileCell(
                app         = app,
                badgeCount  = badgeCounts[app.packageName] ?: 0,
                isEditMode  = isEditMode,
                jiggleAngle = jiggleAngle,
                isFullWidth = false,
                iconSizeDp  = iconSizeDp,
                onTap       = { onTap(app) },
                onLongPress = {},
                // Each tile gets equal weight → fills its share of the row
                modifier    = Modifier.weight(1f)
            )
        }
    }
}

// ─── Full-width tile row ─────────────────────────────────────────────────────────

@Composable
private fun FullWidthTileRow(
    app: AppInfo,
    badgeCount: Int,
    isEditMode: Boolean,
    jiggleAngle: Float,
    onTap: () -> Unit,
    modifier: Modifier = Modifier
) {
    WpTileCell(
        app         = app,
        badgeCount  = badgeCount,
        isEditMode  = isEditMode,
        jiggleAngle = jiggleAngle,
        isFullWidth = true,
        iconSizeDp  = 48.dp,   // fixed icon size for banner tiles
        onTap       = onTap,
        onLongPress = {},
        modifier    = modifier.fillMaxWidth()
    )
}

// ─── Folder tile row ─────────────────────────────────────────────────────────────

@Composable
private fun FolderTileRow(
    folders: List<FolderInfo>,
    isEditMode: Boolean,
    jiggleAngle: Float,
    iconSizeDp: Dp,
    showLabel: Boolean,
    onTap: (FolderInfo) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        folders.forEach { folder ->
            FolderTileCell(
                folder      = folder,
                isEditMode  = isEditMode,
                jiggleAngle = jiggleAngle,
                iconSizeDp  = iconSizeDp,
                showLabel   = showLabel,
                onTap       = { onTap(folder) },
                modifier    = Modifier.weight(1f)
            )
        }
    }
}

// ─── WpTileCell ──────────────────────────────────────────────────────────────────

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun WpTileCell(
    app: AppInfo,
    badgeCount: Int,
    isEditMode: Boolean,
    jiggleAngle: Float,
    isFullWidth: Boolean,
    iconSizeDp: Dp,
    onTap: () -> Unit,
    onLongPress: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tileColor = remember(app.packageName) { tileColorFor(app.packageName) }

    var isPressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue   = if (isPressed) 0.93f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label         = "tile_scale"
    )
    val rotation = if (isEditMode) jiggleAngle else 0f

    val tileModifier = if (isFullWidth) {
        modifier
            .fillMaxWidth()
            .height(90.dp)
    } else {
        // square: fill the weight-allocated width and match height to it
        modifier.aspectRatio(1f)
    }

    Box(
        modifier = tileModifier
            .scale(scale)
            .graphicsLayer { rotationZ = rotation }
            .background(color = tileColor, shape = RectangleShape)
            .combinedClickable(
                onClick     = onTap,
                onLongClick = onLongPress
            )
    ) {
        if (isFullWidth) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp)
            ) {
                AppIconImageNative(app = app, sizeDp = 48.dp)
                Spacer(Modifier.width(16.dp))
                Text(
                    text       = app.label,
                    color      = Color.White,
                    fontSize   = 18.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines   = 1,
                    overflow   = TextOverflow.Ellipsis
                )
            }
        } else {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.fillMaxSize()
            ) {
                AppIconImageNative(app = app, sizeDp = iconSizeDp * 0.55f)
            }

            Text(
                text       = app.label,
                color      = Color.White,
                fontSize   = 11.sp,
                fontWeight = FontWeight.Medium,
                maxLines   = 1,
                overflow   = TextOverflow.Ellipsis,
                modifier   = Modifier
                    .align(Alignment.BottomStart)
                    .padding(horizontal = 6.dp, vertical = 5.dp)
            )
        }

        if (badgeCount > 0) {
            BadgeOverlay(
                count    = badgeCount,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(4.dp)
            )
        }
    }
}

// ─── Folder tile cell ─────────────────────────────────────────────────────────────

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun FolderTileCell(
    folder: FolderInfo,
    isEditMode: Boolean,
    jiggleAngle: Float,
    iconSizeDp: Dp,
    showLabel: Boolean,
    onTap: () -> Unit,
    modifier: Modifier = Modifier
) {
    val rotation  = if (isEditMode) jiggleAngle else 0f
    val tileColor = remember(folder.folderId) { tileColorFor(folder.folderId) }

    Box(
        modifier = modifier
            .aspectRatio(1f)
            .graphicsLayer { rotationZ = rotation }
            .background(color = tileColor.copy(alpha = 0.85f), shape = RectangleShape)
            .combinedClickable(onClick = onTap, onLongClick = {})
    ) {
        val previewApps = folder.apps.take(4)
        val miniSize    = iconSizeDp * 0.35f
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.fillMaxSize()
        ) {
            if (previewApps.isEmpty()) {
                Box(modifier = Modifier.size(miniSize * 2))
            } else {
                Column(
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                        previewApps.getOrNull(0)?.let { AppIconImageNative(app = it, sizeDp = miniSize) }
                        previewApps.getOrNull(1)?.let { AppIconImageNative(app = it, sizeDp = miniSize) }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                        previewApps.getOrNull(2)?.let { AppIconImageNative(app = it, sizeDp = miniSize) }
                        previewApps.getOrNull(3)?.let { AppIconImageNative(app = it, sizeDp = miniSize) }
                    }
                }
            }
        }

        if (showLabel) {
            Text(
                text       = folder.name,
                color      = Color.White,
                fontSize   = 11.sp,
                fontWeight = FontWeight.Medium,
                maxLines   = 1,
                overflow   = TextOverflow.Ellipsis,
                modifier   = Modifier
                    .align(Alignment.BottomStart)
                    .padding(horizontal = 6.dp, vertical = 5.dp)
            )
        }
    }
}

// ─── App icon image (no rounded corners) ─────────────────────────────────────────

@Composable
fun AppIconImageNative(
    app: AppInfo,
    sizeDp: Dp,
    rotation: Float = 0f,
    modifier: Modifier = Modifier
) {
    val bitmap = remember(app.packageName) {
        app.icon?.toBitmap(width = 192, height = 192)?.asImageBitmap()
    }
    if (bitmap != null) {
        Image(
            bitmap             = bitmap,
            contentDescription = app.label,
            modifier           = modifier
                .size(sizeDp)
                .graphicsLayer { rotationZ = rotation }
        )
    } else {
        Box(
            modifier = modifier
                .size(sizeDp)
                .background(Color.White.copy(alpha = 0.25f))
        )
    }
}

/**
 * Legacy [AppIconImage] kept for [SearchScreen] and [FolderComposable] which render
 * icons outside the tile grid where a light rounded clip is still appropriate.
 */
@Composable
fun AppIconImage(
    app: AppInfo,
    sizeDp: Dp,
    rotation: Float = 0f,
    modifier: Modifier = Modifier
) {
    val bitmap = remember(app.packageName) {
        app.icon?.toBitmap(width = 192, height = 192)?.asImageBitmap()
    }
    if (bitmap != null) {
        Image(
            bitmap             = bitmap,
            contentDescription = app.label,
            modifier           = modifier
                .size(sizeDp)
                .clip(RoundedCornerShape(14.dp))
                .graphicsLayer { rotationZ = rotation }
        )
    } else {
        Box(
            modifier = modifier
                .size(sizeDp)
                .clip(RoundedCornerShape(14.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant)
        )
    }
}

// ─── Badge overlay ───────────────────────────────────────────────────────────────

@Composable
fun BadgeOverlay(count: Int, modifier: Modifier = Modifier) {
    Box(
        contentAlignment = Alignment.Center,
        modifier         = modifier
            .defaultMinSize(minWidth = 16.dp, minHeight = 16.dp)
            .clip(CircleShape)
            .background(BadgeRed)
            .padding(horizontal = 3.dp)
    ) {
        Text(
            text       = if (count > 99) "99+" else count.toString(),
            color      = BadgeText,
            fontSize   = 9.sp,
            lineHeight = 10.sp
        )
    }
}
