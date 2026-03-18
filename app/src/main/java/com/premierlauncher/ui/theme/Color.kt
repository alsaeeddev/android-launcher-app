package com.premierlauncher.ui.theme

import androidx.compose.ui.graphics.Color

// ─── Premier Dark Palette ────────────────────────────────────────────────────
val PrimaryDark        = Color(0xFF6E8EFF)     // vibrant indigo-blue
val OnPrimaryDark      = Color(0xFF000D60)
val PrimaryContDark    = Color(0xFF2340B8)
val SecondaryDark      = Color(0xFFB3C5FF)
val BackgroundDark     = Color(0xFF0A0A0F)     // near-black
val SurfaceDark        = Color(0xFF141420)     // elevated dark surface
val SurfaceVarDark     = Color(0xFF1E1E30)
val OnBackgroundDark   = Color(0xFFE8E9FF)
val OnSurfaceDark      = Color(0xFFE0E0FF)
val AccentDark         = Color(0xFF9C6FFF)     // purple accent

// ─── Premier Light Palette ────────────────────────────────────────────────────
val PrimaryLight       = Color(0xFF3456D0)
val OnPrimaryLight     = Color(0xFFFFFFFF)
val PrimaryContLight   = Color(0xFFDDE3FF)
val SecondaryLight     = Color(0xFF445894)
val BackgroundLight    = Color(0xFFF5F5FF)
val SurfaceLight       = Color(0xFFFFFFFF)
val SurfaceVarLight    = Color(0xFFE7E8FF)
val OnBackgroundLight  = Color(0xFF0B0F2B)
val OnSurfaceLight     = Color(0xFF181C34)
val AccentLight        = Color(0xFF6C4FBA)

// ─── Common ───────────────────────────────────────────────────────────────────
val DockGlassDark      = Color(0x66FFFFFF)    // frosted-glass translucent white
val DockGlassLight     = Color(0x66FFFFFF)
val FolderScrimDark    = Color(0xCC000000)    // 80% black scrim behind folder
val BadgeRed           = Color(0xFFFF3B30)
val BadgeText          = Color(0xFFFFFFFF)

// ─── Windows Phone Live Tile Palette ─────────────────────────────────────────
// 12 vibrant, visually distinct tile background colors. Assigned deterministically
// by packageName.hashCode() so each app always gets the same color.
val WpTileColors = listOf(
    Color(0xFF0050EF), // Cobalt Blue
    Color(0xFF1BA1E2), // Mango / Sky Blue
    Color(0xFF339933), // Emerald Green
    Color(0xFF911D10), // Crimson Red
    Color(0xFF76608A), // Mauve / Purple
    Color(0xFFE3A21A), // Amber
    Color(0xFF008A00), // Dark Green
    Color(0xFFD80073), // Magenta Pink
    Color(0xFF00ABA9), // Teal
    Color(0xFFAA00FF), // Deep Violet
    Color(0xFFFA6800), // Vivid Orange
    Color(0xFF647687), // Steel Blue-Grey
)

// ─── WP Search Bar tokens ────────────────────────────────────────────────────
val WpSearchBarBg     = Color(0x33FFFFFF)   // semi-transparent white
//val WpSearchBarBg     = Color(0x33E30000)   // semi-transparent white
val WpSearchBarBorder = Color(0xFF3B3B3B)   // lighter border
