package com.abhay.grabit.ui.navigation

import android.content.Intent
import androidx.compose.animation.*
import androidx.compose.ui.unit.dp
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.abhay.grabit.data.preferences.AppTheme
import com.abhay.grabit.ui.components.MiniPlayer
import com.abhay.grabit.ui.screens.HistoryScreen
import com.abhay.grabit.ui.screens.HomeScreen
import com.abhay.grabit.ui.screens.PlayerScreen
import com.abhay.grabit.ui.screens.SettingsScreen
import com.abhay.grabit.viewmodel.HomeViewModel
import com.abhay.grabit.viewmodel.MusicPlayerViewModel
import java.io.File

sealed class Screen(
    val route: String,
    val title: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    object Home : Screen("home", "Home", Icons.Filled.Home, Icons.Outlined.Home)
    object History : Screen("history", "Library", Icons.Filled.LibraryMusic, Icons.Outlined.LibraryMusic)
    object Settings : Screen("settings", "Settings", Icons.Filled.Settings, Icons.Outlined.Settings)
}

val bottomNavItems = listOf(Screen.Home, Screen.History, Screen.Settings)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GrabItNavGraph(
    sharedUrl: String? = null,
    musicPlayerViewModel: MusicPlayerViewModel,
    currentTheme: AppTheme,
    onThemeChange: (AppTheme) -> Unit
) {
    val navController = rememberNavController()
    val homeViewModel: HomeViewModel = viewModel()
    val homeUiState by homeViewModel.uiState.collectAsStateWithLifecycle()
    val playerState by musicPlayerViewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    var isPlayerFullScreen by remember { mutableStateOf(false) }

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

    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            bottomBar = {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface,
                    contentColor = MaterialTheme.colorScheme.onSurface
                ) {
                    val navBackStackEntry by navController.currentBackStackEntryAsState()
                    val currentDestination = navBackStackEntry?.destination

                    bottomNavItems.forEach { screen ->
                        val isSelected = currentDestination?.hierarchy?.any { it.route == screen.route } == true
                        NavigationBarItem(
                            icon = {
                                Icon(
                                    imageVector = if (isSelected) screen.selectedIcon else screen.unselectedIcon,
                                    contentDescription = screen.title
                                )
                            },
                            label = {
                                Text(
                                    text = screen.title,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                )
                            },
                            selected = isSelected,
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
                                selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                selectedTextColor = MaterialTheme.colorScheme.primary,
                                indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                unselectedIconColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                                unselectedTextColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                            )
                        )
                    }
                }
            }
        ) { paddingValues ->
            NavHost(
                navController = navController,
                startDestination = Screen.Home.route,
                modifier = Modifier.padding(paddingValues),
                enterTransition = { fadeIn(animationSpec = tween(300)) },
                exitTransition = { fadeOut(animationSpec = tween(300)) }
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
                    // Assuming getAllDownloads is exposed, otherwise we use recentDownloads from state.
                    // Wait, we need to add getAllDownloads to HomeViewModel.
                    val downloads by homeViewModel.getAllDownloadsFlow().collectAsStateWithLifecycle(initialValue = emptyList())
                    HistoryScreen(
                        downloads = downloads,
                        onItemClick = { item ->
                            val intent = Intent(Intent.ACTION_VIEW).apply {
                                val uri = androidx.core.content.FileProvider.getUriForFile(
                                    context,
                                    "${context.packageName}.provider",
                                    File(item.filePath)
                                )
                                setDataAndType(uri, "video/*")
                                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                            }
                            try {
                                context.startActivity(intent)
                            } catch (e: Exception) {
                                e.printStackTrace()
                            }
                        },
                        onPlaySong = { song -> 
                            musicPlayerViewModel.playSong(song)
                        },
                        onDeleteClick = homeViewModel::deleteDownload
                    )
                }
                composable(Screen.Settings.route) {
                    SettingsScreen(
                        currentTheme = currentTheme,
                        onThemeChange = onThemeChange
                    )
                }
            }
        }

        // Global Overlay for MiniPlayer & FullScreen Player
        if (playerState.isMiniPlayerVisible && !isPlayerFullScreen) {
            MiniPlayer(
                state = playerState,
                onPlayPauseClick = { musicPlayerViewModel.playPause() },
                onPlayerClick = { isPlayerFullScreen = true },
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    // Offset above the bottom navigation bar (approx 80dp)
                    .padding(bottom = 80.dp)
            )
        }

        AnimatedVisibility(
            visible = isPlayerFullScreen,
            enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
            exit = slideOutVertically(targetOffsetY = { it }) + fadeOut(),
            modifier = Modifier.fillMaxSize()
        ) {
            PlayerScreen(
                state = playerState,
                onPlayPauseClick = { musicPlayerViewModel.playPause() },
                onSeek = { musicPlayerViewModel.seekTo(it) },
                onClose = { isPlayerFullScreen = false }
            )
        }
    }
}
