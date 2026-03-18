package com.premierlauncher.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.premierlauncher.ui.home.HomeScreen
import com.premierlauncher.ui.home.LauncherEvent
import com.premierlauncher.ui.home.LauncherViewModel
import com.premierlauncher.ui.lock.LockScreen
import com.premierlauncher.ui.search.SearchScreen
import com.premierlauncher.ui.settings.SettingsScreen
import android.content.Intent
import androidx.compose.ui.platform.LocalContext

object NavRoutes {
    const val HOME     = "home"
    const val SEARCH   = "search"
    const val SETTINGS = "settings"
    const val LOCK     = "lock/{packageName}"
    fun lockRoute(pkg: String) = "lock/$pkg"
}

@Composable
fun LauncherNavHost(viewModel: LauncherViewModel) {
    val navController  = rememberNavController()
    val uiState        by viewModel.uiState.collectAsState()
    val context        = LocalContext.current

    // Consume one-shot events from the ViewModel
    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                is LauncherEvent.LaunchApp -> {
                    val intent = context.packageManager.getLaunchIntentForPackage(event.packageName)
                    intent?.let {
                        it.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        context.startActivity(it)
                    }
                }
                is LauncherEvent.NavigateToSettings -> navController.navigate(NavRoutes.SETTINGS)
                is LauncherEvent.NavigateToSearch   -> navController.navigate(NavRoutes.SEARCH)
                else -> Unit
            }
        }
    }

    NavHost(navController = navController, startDestination = NavRoutes.HOME) {

        composable(NavRoutes.HOME) {
            HomeScreen(
                viewModel    = viewModel,
                onOpenSettings = { navController.navigate(NavRoutes.SETTINGS) },
                onOpenSearch   = { navController.navigate(NavRoutes.SEARCH) }
            )
        }

        composable(NavRoutes.SEARCH) {
            SearchScreen(
                viewModel = viewModel,
                onBack    = { navController.popBackStack() }
            )
        }

        composable(NavRoutes.SETTINGS) {
            SettingsScreen(
                viewModel = viewModel,
                onBack    = { navController.popBackStack() }
            )
        }

        composable(NavRoutes.LOCK) { backStack ->
            val packageName = backStack.arguments?.getString("packageName") ?: return@composable
            LockScreen(
                viewModel         = viewModel,
                packageName       = packageName,
                onAuthenticated   = {
                    viewModel.onLockAuthenticated()
                    navController.popBackStack()
                },
                onDismiss         = {
                    viewModel.onLockDismissed()
                    navController.popBackStack()
                }
            )
        }
    }

    // React to pending lock from ViewModel
    LaunchedEffect(uiState.pendingLockPackage) {
        uiState.pendingLockPackage?.let { pkg ->
            navController.navigate(NavRoutes.lockRoute(pkg))
        }
    }
}
