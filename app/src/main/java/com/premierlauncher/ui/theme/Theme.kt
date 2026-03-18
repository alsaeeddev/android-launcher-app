package com.premierlauncher.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val DarkColorScheme = darkColorScheme(
    primary          = PrimaryDark,
    onPrimary        = OnPrimaryDark,
    primaryContainer = PrimaryContDark,
    secondary        = SecondaryDark,
    background       = BackgroundDark,
    surface          = SurfaceDark,
    surfaceVariant   = SurfaceVarDark,
    onBackground     = OnBackgroundDark,
    onSurface        = OnSurfaceDark,
    tertiary         = AccentDark
)

private val LightColorScheme = lightColorScheme(
    primary          = PrimaryLight,
    onPrimary        = OnPrimaryLight,
    primaryContainer = PrimaryContLight,
    secondary        = SecondaryLight,
    background       = BackgroundLight,
    surface          = SurfaceLight,
    surfaceVariant   = SurfaceVarLight,
    onBackground     = OnBackgroundLight,
    onSurface        = OnSurfaceLight,
    tertiary         = AccentLight
)

/**
 * Premier Launcher theme wrapper.
 *
 * [darkTheme] is controlled by the user's setting stored in DataStore.
 * On Android 12+ we also support dynamic color, but only as a fallback
 * when the user hasn't explicitly chosen a theme.
 */
@Composable
fun PremierLauncherTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else      -> LightColorScheme
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            // Make status bar transparent so the launcher draws behind it
            window.statusBarColor = colorScheme.background.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography  = LauncherTypography,
        content     = content
    )
}
