package com.premierlauncher

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.hilt.navigation.compose.hiltViewModel
import com.premierlauncher.ui.home.HomeScreen
import com.premierlauncher.ui.home.LauncherViewModel
import com.premierlauncher.ui.navigation.LauncherNavHost
import com.premierlauncher.ui.theme.PremierLauncherTheme
import dagger.hilt.android.AndroidEntryPoint

/**
 * Single-activity host for the entire launcher UI tree.
 */
@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        // Install splash screen BEFORE super.onCreate()
        installSplashScreen()

        super.onCreate(savedInstanceState)

        // Edge-to-edge: draw content behind status + nav bars
        enableEdgeToEdge()

        setContent {
            val viewModel: LauncherViewModel = hiltViewModel()
            val uiState by viewModel.uiState.collectAsState()

            PremierLauncherTheme(
                darkTheme = uiState.isDarkTheme
            ) {
                Surface(
                    modifier = Modifier.fillMaxSize()
                ) {
                    // Single NavHost drives all screens (Home, Search, Settings, Lock)
                    LauncherNavHost(viewModel = viewModel)
                }
            }
        }
    }

    /**
     * Intercept back press at the activity level.
     * On a launcher, the back button should NOT exit the app —
     * it should dismiss any open overlays or navigate back to home.
     */
    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        // Let the NavHost / composables handle back navigation.
        // Only call super if no composable consumed it.
        super.onBackPressed()
    }
}
