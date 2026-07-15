package com.abhay.grabit.ui.navigation

import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.abhay.grabit.ui.screens.HistoryScreen
import com.abhay.grabit.ui.screens.HomeScreen
import com.abhay.grabit.ui.screens.SettingsScreen
import com.abhay.grabit.viewmodel.HomeViewModel

sealed class Screen(
    val route: String,
    val title: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    object Home : Screen("home", "Home", Icons.Filled.Home, Icons.Outlined.Home)
    object History : Screen("history", "Downloads", Icons.Filled.Download, Icons.Outlined.Download)
    object Settings : Screen("settings", "Settings", Icons.Filled.Settings, Icons.Outlined.Settings)
}

val bottomNavItems = listOf(Screen.Home, Screen.History, Screen.Settings)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GrabItNavGraph(
    sharedUrl: String? = null
) {
    val navController = rememberNavController()
    val homeViewModel: HomeViewModel = viewModel()
    val homeUiState by homeViewModel.uiState.collectAsStateWithLifecycle()

    // Handle shared URL
    LaunchedEffect(sharedUrl) {
        sharedUrl?.let { url ->
            homeViewModel.handleShareIntent(url)
        }
    }

    // Check clipboard on resume
    LaunchedEffect(Unit) {
        homeViewModel.checkClipboard()
    }

    Scaffold(
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.95f),
                tonalElevation = 8.dp
            ) {
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentDestination = navBackStackEntry?.destination

                bottomNavItems.forEach { screen ->
                    val selected = currentDestination?.hierarchy?.any {
                        it.route == screen.route
                    } == true

                    NavigationBarItem(
                        icon = {
                            Icon(
                                if (selected) screen.selectedIcon else screen.unselectedIcon,
                                contentDescription = screen.title
                            )
                        },
                        label = {
                            Text(
                                screen.title,
                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
                            )
                        },
                        selected = selected,
                        onClick = {
                            navController.navigate(screen.route) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        colors = NavigationBarItemDefaults.colors(
                            indicatorColor = MaterialTheme.colorScheme.primaryContainer
                        )
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Home.route,
            modifier = Modifier.padding(innerPadding),
            enterTransition = { fadeIn(tween(300)) },
            exitTransition = { fadeOut(tween(300)) }
        ) {
            composable(Screen.Home.route) {
                HomeScreen(
                    uiState = homeUiState,
                    onUrlChange = homeViewModel::updateUrl,
                    onFetchInfo = homeViewModel::fetchVideoInfo,
                    onStartDownload = homeViewModel::startDownload,
                    onFormatSelect = homeViewModel::setFormat,
                    onUseClipboard = homeViewModel::useClipboardUrl,
                    onDismissClipboard = homeViewModel::dismissClipboardBanner,
                    onDeleteDownload = homeViewModel::deleteDownload
                )
            }

            composable(Screen.History.route) {
                HistoryScreen(
                    downloads = homeUiState.recentDownloads,
                    onDeleteDownload = homeViewModel::deleteDownload
                )
            }

            composable(Screen.Settings.route) {
                SettingsScreen()
            }
        }
    }
}
