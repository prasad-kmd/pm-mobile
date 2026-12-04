package lk.prasad.kmd.blogfolio.v3.ui.shell

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmarks
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.Bookmarks
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import lk.prasad.kmd.blogfolio.v3.core.auth.AdminAuthStateHolder
import lk.prasad.kmd.blogfolio.v3.navigation.BottomNavItem
import lk.prasad.kmd.blogfolio.v3.navigation.NavRoute
import lk.prasad.kmd.blogfolio.v3.navigation.PMNavGraph

/**
 * Main app shell with bottom navigation bar.
 * Provides the persistent chrome around content screens.
 */
@Composable
fun PMApp(
    authStateHolder: AdminAuthStateHolder
) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    // Initialize auth state on app start
    LaunchedEffect(Unit) {
        authStateHolder.initialize()
    }

    // Determine which bottom nav item is selected
    val selectedBottomItem = BottomNavItem.entries.firstOrNull { item ->
        currentDestination?.hierarchy?.any { it.hasRoute(item.route::class) } == true
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Prasad M.",
                        style = MaterialTheme.typography.titleLarge
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    titleContentColor = MaterialTheme.colorScheme.onSurface
                )
            )
        },
        bottomBar = {
            NavigationBar {
                BottomNavItem.entries.forEach { item ->
                    val isSelected = selectedBottomItem == item
                    NavigationBarItem(
                        selected = isSelected,
                        onClick = {
                            navController.navigate(item.route) {
                                // Pop up to the start destination to avoid building a large stack
                                popUpTo(navController.graph.startDestinationId) {
                                    saveState = true
                                }
                                // Avoid multiple copies of the same destination
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = {
                            BottomNavIcon(item, isSelected)
                        },
                        label = { Text(item.label) }
                    )
                }
            }
        }
    ) { innerPadding ->
        PMNavGraph(
            authStateHolder = authStateHolder,
            navController = navController,
            onNavigateToBottomTab = { route ->
                navController.navigate(route) {
                    popUpTo(navController.graph.startDestinationId) { saveState = true }
                    launchSingleTop = true
                    restoreState = true
                }
            }
        )
    }
}

@Composable
private fun BottomNavIcon(item: BottomNavItem, selected: Boolean) {
    val icon = when (item) {
        BottomNavItem.HOME -> if (selected) Icons.Filled.Home else Icons.Outlined.Home
        BottomNavItem.SEARCH -> if (selected) Icons.Filled.Search else Icons.Outlined.Search
        BottomNavItem.BOOKMARKS -> if (selected) Icons.Filled.Bookmarks else Icons.Outlined.Bookmarks
        BottomNavItem.SETTINGS -> if (selected) Icons.Filled.Settings else Icons.Outlined.Settings
    }
    Icon(imageVector = icon, contentDescription = item.label)
}
