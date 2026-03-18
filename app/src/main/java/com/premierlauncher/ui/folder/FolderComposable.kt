package com.premierlauncher.ui.folder

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.premierlauncher.domain.AppInfo
import com.premierlauncher.domain.FolderInfo
import com.premierlauncher.ui.home.AppIconImage
import com.premierlauncher.ui.theme.FolderScrimDark

/**
 * Animated folder overlay.
 *
 * The folder "opens" from a small circle (scale 0 → 1) using a spring
 * animation and overlays a dimmed scrim behind it.
 *
 * The folder name is editable — tap the title to rename.
 */
@Composable
fun FolderComposable(
    folder: FolderInfo,
    badgeCounts: Map<String, Int>,
    iconSizeDp: Float,
    showLabels: Boolean,
    onAppTap: (AppInfo) -> Unit,
    onRename: (String) -> Unit,
    onDismiss: () -> Unit
) {
    // Spring-based open animation
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { visible = true }

    val scale by animateFloatAsState(
        targetValue  = if (visible) 1f else 0.3f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioLowBouncy,
            stiffness    = Spring.StiffnessMedium
        ),
        label = "folder_scale"
    )
    val alpha by animateFloatAsState(
        targetValue  = if (visible) 1f else 0f,
        animationSpec = tween(durationMillis = 200),
        label = "folder_alpha"
    )

    // Folder title editing state
    var isEditingName by remember { mutableStateOf(false) }
    var nameText by remember { mutableStateOf(folder.name) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(FolderScrimDark.copy(alpha = alpha * 0.8f))
            .clickable(onClick = onDismiss)
    ) {
        // Dismiss on scrim click; prevent clicks from passing through the card
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .fillMaxWidth(0.85f)
                .wrapContentHeight()
                .align(Alignment.Center)
                .scale(scale)
                .clip(RoundedCornerShape(28.dp))
                .background(Color.White.copy(alpha = 0.18f))
                .clickable(onClick = {}) // consume clicks
                .padding(16.dp)
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {

                // ─── Folder header ───────────────────────────────────────────
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    // Editable folder name
                    if (isEditingName) {
                        BasicTextField(
                            value         = nameText,
                            onValueChange = { nameText = it },
                            singleLine    = true,
                            textStyle     = TextStyle(
                                color      = Color.White,
                                fontSize   = 18.sp,
                                fontWeight = FontWeight.SemiBold,
                                textAlign  = TextAlign.Center
                            ),
                            modifier = Modifier.weight(1f)
                        )
                        TextButton(onClick = {
                            onRename(nameText)
                            isEditingName = false
                        }) {
                            Text("Save", color = Color.White)
                        }
                    } else {
                        Text(
                            text     = folder.name,
                            color    = Color.White,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier
                                .weight(1f)
                                .clickable { isEditingName = true },
                            textAlign = TextAlign.Center
                        )
                    }

                    // Close button
                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector        = Icons.Default.Close,
                            contentDescription = "Close Folder",
                            tint               = Color.White
                        )
                    }
                }

                Spacer(Modifier.height(12.dp))

                // ─── Apps grid inside folder ─────────────────────────────────
                LazyVerticalGrid(
                    columns = GridCells.Fixed(4),
                    contentPadding = PaddingValues(4.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 320.dp)
                ) {
                    items(folder.apps, key = { it.packageName }) { app ->
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.clickable { onAppTap(app) }
                        ) {
                            AppIconImage(app = app, sizeDp = iconSizeDp.dp)
                            if (showLabels) {
                                Text(
                                    text     = app.label,
                                    color    = Color.White,
                                    fontSize = 10.sp,
                                    maxLines = 1,
                                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                                    modifier = Modifier.padding(top = 2.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
