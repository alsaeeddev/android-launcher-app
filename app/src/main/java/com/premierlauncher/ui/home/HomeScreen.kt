package com.premierlauncher.ui.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.premierlauncher.domain.AppInfo
import com.premierlauncher.ui.dock.DockComposable
import com.premierlauncher.ui.folder.FolderComposable
import com.premierlauncher.ui.theme.DockGlassDark
import com.premierlauncher.ui.theme.WpSearchBarBg
import com.premierlauncher.ui.theme.WpSearchBarBorder
import com.premierlauncher.ui.theme.WpTileColors

/**
 * Root home screen composable — Windows Phone style.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun HomeScreen(
    viewModel: LauncherViewModel,
    onOpenSettings: () -> Unit,
    onOpenSearch: () -> Unit           // kept for nav compatibility, not used for inline search
) {
    val uiState by viewModel.uiState.collectAsState()
    val pageCount = maxOf(1, uiState.pages.size)
    val pagerState = rememberPagerState(pageCount = { pageCount })

    // Local search state — drives the inline bar (separate from the full SearchScreen)
    var inlineQuery by remember { mutableStateOf("") }
    val inlineResults = remember(inlineQuery, uiState.searchQuery) {
        if (inlineQuery.isBlank()) emptyList()
        else {
            // Reuse viewModel search logic: trigger a query update and read results
            emptyList<AppInfo>()   // filled via derivedState below
        }
    }

    // Use derivedStateOf so we don't flood the VM with no-op updates
    val derivedResults by remember {
        derivedStateOf {
            if (inlineQuery.isBlank()) emptyList()
            else uiState.searchResults
        }
    }

    // Keep VM search results in sync with local query
    LaunchedEffect(inlineQuery) {
        viewModel.onSearchQuery(inlineQuery)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {

            // ─── Status bar spacer ──────────────────────────────────────────
            //Spacer(modifier = Modifier.windowInsetsTopHeight(WindowInsets.statusBars))


            // ─── WP Inline Search Bar ───────────────────────────────────────
            WpSearchBar(
                query    = inlineQuery,
                onQuery  = { inlineQuery = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 8.dp, end = 8.dp, top = 4.dp, bottom = 4.dp)
            )


            // ─── App grid pager OR search results ────────────────────────────
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                // Pager (visible when no search query)
                this@Column.AnimatedVisibility(
                    visible = inlineQuery.isBlank(),
                    enter   = fadeIn(),
                    exit    = fadeOut()
                ) {
                    HorizontalPager(
                        state = pagerState,
                        modifier = Modifier
                            .fillMaxSize()
                            .pointerInput(Unit) {
                                detectTapGestures(
                                    onLongPress = { viewModel.toggleEditMode() }
                                )
                            }
                    ) { page ->
                        val apps = uiState.pages.getOrElse(page) { emptyList() }
                        AppGrid(
                            apps          = apps,
                            folders       = uiState.folders.filter { it.page == page },
                            isEditMode    = uiState.isEditMode,
                            badgeCounts   = uiState.badgeCounts,
                            gridColumns   = uiState.gridColumns,
                            iconSizeDp    = uiState.iconSizeDp,
                            showLabels    = uiState.showLabels,
                            onAppTap      = { viewModel.onAppTap(it) },
                            onFolderTap   = { viewModel.openFolder(it.folderId) },
                            onAppMove     = { pkg, pg, pos -> viewModel.moveApp(pkg, pg, pos) },
                            onCreateFolder= { src, target -> viewModel.createFolder(src, target) },
                            onHideApp     = { viewModel.hideApp(it) }
                        )
                    }
                }

                // Search results overlay (visible when query is non-empty)
                this@Column.AnimatedVisibility(
                    visible  = inlineQuery.isNotBlank(),
                    enter    = fadeIn(),
                    exit    = fadeOut(),
                    modifier = Modifier.fillMaxSize().zIndex(2f)
                ) {
                    WpSearchResults(
                        results = derivedResults,
                        onTap   = { app ->
                            viewModel.onAppTap(app)
                            inlineQuery = ""
                            viewModel.onSearchQuery("")
                        },
                        modifier = Modifier
                            .fillMaxSize()
                            .background(MaterialTheme.colorScheme.background.copy(alpha = 0.97f))
                    )
                }
            }





            // ─── Page indicator dots ────────────────────────────────────────
        /*    if (inlineQuery.isBlank()) {
                PageIndicator(
                    pageCount   = pageCount,
                    currentPage = pagerState.currentPage,
                    modifier    = Modifier
                        .align(Alignment.CenterHorizontally)
                        .padding(bottom = 8.dp)
                )
            }*/

            // ─── Dock ───────────────────────────────────────────────────────
         /*   if (uiState.showDock) {
                DockComposable(
                    dockItems    = uiState.dockItems,
                    badgeCounts  = uiState.badgeCounts,
                    iconSizeDp   = uiState.iconSizeDp,
                    onAppTap     = { viewModel.onAppTap(it) },
                    onSlotChange = { pos, pkg -> viewModel.setDockSlot(pos, pkg) }
                )
            }*/

            // ─── Nav bar spacer ─────────────────────────────────────────────
            Spacer(modifier = Modifier.windowInsetsBottomHeight(WindowInsets.navigationBars))
        }

        // ─── Folder overlay ─────────────────────────────────────────────────
        uiState.openFolderId?.let { folderId ->
            val folder = uiState.folders.find { it.folderId == folderId }
            folder?.let {
                FolderComposable(
                    folder      = it,
                    badgeCounts = uiState.badgeCounts,
                    iconSizeDp  = uiState.iconSizeDp,
                    showLabels  = uiState.showLabels,
                    onAppTap    = { app -> viewModel.onAppTap(app) },
                    onRename    = { name -> viewModel.renameFolder(folderId, name) },
                    onDismiss   = { viewModel.closeFolder() }
                )
            }
        }

        // ─── Edit mode indicator ────────────────────────────────────────────
        if (uiState.isEditMode) {
            EditModeTopBar(
                onDone     = { viewModel.exitEditMode() },
                onSettings = onOpenSettings,
                modifier   = Modifier.align(Alignment.TopCenter)
            )
        }
    }
}

// ─── WP Inline Search Bar ────────────────────────────────────────────────────────

@Composable
private fun WpSearchBar(
    query: String,
    onQuery: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val cornerRadius = 8.dp // adjust as needed
   /* Box(
        modifier = modifier
            .background(color = WpSearchBarBg, shape = RectangleShape)
            // Simulate a 1 dp border on all sides using a nested background trick
            .padding(1.dp)
             .background(color = WpSearchBarBg.copy(alpha = 0.5f), shape = RectangleShape)
    )*/
    Box(
        modifier = modifier
            .border(width = 1.dp, color = WpSearchBarBorder, shape = RoundedCornerShape(cornerRadius))
            .background(color = WpSearchBarBg, shape = RoundedCornerShape(cornerRadius))
            .padding(vertical = 3.dp)
    ){
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 6.dp)
        ) {
            Icon(
                imageVector        = Icons.Default.Search,
                contentDescription = null,
                tint               = Color.Black.copy(alpha = 0.8f),
                modifier           = Modifier.size(20.dp)
            )
            Spacer(Modifier.width(10.dp))
            BasicTextField(
                value         = query,
                onValueChange = onQuery,
                singleLine    = true,
                textStyle     = TextStyle(
                    color      = Color.Black,
                    fontSize   = 15.sp,
                    fontWeight = FontWeight.Normal
                ),
                cursorBrush = SolidColor(Color.White),
                modifier    = Modifier.weight(1f),
                decorationBox = { inner ->
                    if (query.isEmpty()) {
                        Text(
                            text     = "Search apps…",
                            color    = Color.Black.copy(alpha = 0.5f),
                            fontSize = 15.sp
                        )
                    }
                    inner()
                }
            )
            if (query.isNotEmpty()) {
                IconButton(
                    onClick  = { onQuery("") },
                    modifier = Modifier.size(24.dp)
                ) {
                    Icon(
                        imageVector        = Icons.Default.Close,
                        contentDescription = "Clear search",
                        tint               = Color.Black.copy(alpha = 0.8f),
                        modifier           = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

// ─── WP Search Results ──────────────────────────────────────────────────────────

@Composable
private fun WpSearchResults(
    results: List<AppInfo>,
    onTap: (AppInfo) -> Unit,
    modifier: Modifier = Modifier
) {
    if (results.isEmpty()) {
        Box(
            contentAlignment = Alignment.Center,
            modifier         = modifier
        ) {
            Text(
                text     = "No apps found",
                color    = Color.White.copy(alpha = 0.5f),
                fontSize = 14.sp
            )
        }
    } else {
        LazyColumn(
            contentPadding      = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
            modifier            = modifier
        ) {
            items(results, key = { it.packageName }) { app ->
                WpSearchResultRow(app = app, onTap = { onTap(app) })
            }
        }
    }
}

@Composable
private fun WpSearchResultRow(
    app: AppInfo,
    onTap: () -> Unit
) {
    // Reuse the same tile color the app would have on the grid
    val tileColor = remember(app.packageName) {
        val idx = ((app.packageName.hashCode() % WpTileColors.size) + WpTileColors.size) % WpTileColors.size
        WpTileColors[idx]
    }

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .height(60.dp)
            .background(color = tileColor, shape = RectangleShape)
            .clickable(onClick = onTap)
            .padding(horizontal = 14.dp)
    ) {
        AppIconImageNative(app = app, sizeDp = 36.dp)
        Spacer(Modifier.width(14.dp))
        Text(
            text       = app.label,
            color      = Color.White,
            fontSize   = 16.sp,
            fontWeight = FontWeight.Medium,
            maxLines   = 1,
            overflow   = TextOverflow.Ellipsis
        )
    }
}

// ─── Page indicator ────────────────────────────────────────────────────────────

@Composable
private fun PageIndicator(
    pageCount: Int,
    currentPage: Int,
    modifier: Modifier = Modifier
) {
    Row(
        modifier              = modifier,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment     = Alignment.CenterVertically
    ) {
        repeat(pageCount) { index ->
            val isSelected = index == currentPage
            val size by animateFloatAsState(
                targetValue  = if (isSelected) 8f else 5f,
                animationSpec = spring(),
                label        = "dot_size"
            )
            Box(
                modifier = Modifier
                    .size(size.dp)
                    .background(
                        color = if (isSelected) Color.White else Color.White.copy(alpha = 0.4f),
                        shape = CircleShape
                    )
            )
        }
    }
}
