package lk.prasad.kmd.blogfolio.v3.navigation

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import lk.prasad.kmd.blogfolio.v3.core.auth.AdminAuthStateHolder
import lk.prasad.kmd.blogfolio.v3.core.model.ContentType
import lk.prasad.kmd.blogfolio.v3.feature.home.HomeDashboard
import lk.prasad.kmd.blogfolio.v3.feature.home.admin.AdminDashboard
import lk.prasad.kmd.blogfolio.v3.feature.home.admin.AdminDestination
import lk.prasad.kmd.blogfolio.v3.feature.home.admin.cinema.CinemaAdminScreen
import lk.prasad.kmd.blogfolio.v3.feature.home.admin.insights.InsightsAdminScreen
import lk.prasad.kmd.blogfolio.v3.feature.home.admin.invoices.InvoicesAdminScreen
import lk.prasad.kmd.blogfolio.v3.feature.home.admin.moderation.ModerationScreen
import lk.prasad.kmd.blogfolio.v3.feature.home.auth.AdminAuthScreen
import lk.prasad.kmd.blogfolio.v3.feature.home.bookmarks.BookmarksScreen
import lk.prasad.kmd.blogfolio.v3.feature.home.contact.ContactScreen
import lk.prasad.kmd.blogfolio.v3.feature.home.content.ContentListScreen
import lk.prasad.kmd.blogfolio.v3.feature.home.detail.ContentDetailScreen
import lk.prasad.kmd.blogfolio.v3.feature.home.glossary.GlossaryScreen
import lk.prasad.kmd.blogfolio.v3.feature.home.legal.LegalPageType
import lk.prasad.kmd.blogfolio.v3.feature.home.legal.LegalScreen
import lk.prasad.kmd.blogfolio.v3.feature.home.resume.ResumeScreen
import lk.prasad.kmd.blogfolio.v3.feature.home.search.SearchScreen
import lk.prasad.kmd.blogfolio.v3.feature.home.taxonomy.TaxonomyScreen
import lk.prasad.kmd.blogfolio.v3.feature.settings.SettingsScreen

/**
 * Main navigation graph for the app.
 * All routes are type-safe via Kotlin serialization.
 */
@Composable
fun PMNavGraph(
    authStateHolder: AdminAuthStateHolder,
    navController: NavHostController = rememberNavController(),
    onNavigateToBottomTab: (NavRoute) -> Unit
) {
    NavHost(
        navController = navController,
        startDestination = NavRoute.Home
    ) {
        // ─── Home Dashboard ───────────────────────────────────
        composable<NavRoute.Home> {
            HomeDashboard(
                onContentTypeClick = { type ->
                    navController.navigate(NavRoute.ContentTypeList(type.name))
                },
                onContentClick = { slug ->
                    navController.navigate(NavRoute.ContentDetail(slug, "blog"))
                },
                onNavigateToResume = {
                    navController.navigate(NavRoute.Resume)
                },
                onNavigateToGlossary = {
                    navController.navigate(NavRoute.Glossary)
                },
                onNavigateToTaxonomy = {
                    navController.navigate(NavRoute.Taxonomy)
                },
                onNavigateToCinema = {
                    navController.navigate(NavRoute.CinemaHome)
                }
            )
        }

        // ─── Content Type Lists ───────────────────────────────
        composable<NavRoute.ContentTypeList> { backStackEntry ->
            val route = backStackEntry.toRoute<NavRoute.ContentTypeList>()
            val contentType = ContentType.fromString(route.typeName) ?: ContentType.BLOG
            ContentListScreen(
                contentType = contentType,
                onNavigateToDetail = { slug ->
                    navController.navigate(NavRoute.ContentDetail(slug, route.typeName))
                }
            )
        }

        // ─── Content Detail ───────────────────────────────────
        composable<NavRoute.ContentDetail> { backStackEntry ->
            val route = backStackEntry.toRoute<NavRoute.ContentDetail>()
            val contentType = ContentType.fromString(route.type) ?: ContentType.BLOG
            ContentDetailScreen(
                slug = route.slug,
                contentType = contentType,
                onBack = { navController.popBackStack() },
                onOpenReader = { content ->
                    navController.navigate(NavRoute.Reader(content.slug, contentType.name.lowercase()))
                }
            )
        }

        // ─── Search ───────────────────────────────────────────
        composable<NavRoute.Search> {
            SearchScreen(
                onNavigateToContent = { slug, type ->
                    navController.navigate(NavRoute.ContentDetail(slug, type))
                }
            )
        }

        // ─── Glossary ─────────────────────────────────────────
        composable<NavRoute.Glossary> {
            GlossaryScreen(
                onNavigateToTerm = { slug ->
                    navController.navigate(NavRoute.ContentDetail(slug, "glossary"))
                }
            )
        }

        // ─── Taxonomy (Categories + Tags) ─────────────────────
        composable<NavRoute.Taxonomy> {
            TaxonomyScreen(
                onNavigateToContent = { slug, type ->
                    navController.navigate(NavRoute.ContentDetail(slug, type))
                }
            )
        }

        // ─── Bookmarks ────────────────────────────────────────
        composable<NavRoute.Bookmarks> {
            BookmarksScreen(
                onNavigateToContent = { slug, type ->
                    navController.navigate(NavRoute.ContentDetail(slug, type))
                }
            )
        }

        // ─── Resume ───────────────────────────────────────────
        composable<NavRoute.Resume> {
            ResumeScreen(onBack = { navController.popBackStack() })
        }

        // ─── Contact ──────────────────────────────────────────
        composable<NavRoute.Contact> {
            ContactScreen(onBack = { navController.popBackStack() })
        }

        // ─── Settings ─────────────────────────────────────────
        composable<NavRoute.Settings> {
            SettingsScreen(
                onNavigateToLegal = { pageType ->
                    navController.navigate(NavRoute.Legal(pageType.name))
                },
                onNavigateToAdmin = {
                    navController.navigate(NavRoute.AdminAuth)
                },
                authStateHolder = authStateHolder
            )
        }

        // ─── Legal Pages ──────────────────────────────────────
        composable<NavRoute.Legal> { backStackEntry ->
            val route = backStackEntry.toRoute<NavRoute.Legal>()
            val pageType = try {
                LegalPageType.valueOf(route.pageType)
            } catch (e: Exception) {
                LegalPageType.PRIVACY
            }
            LegalScreen(
                pageType = pageType,
                onBack = { navController.popBackStack() }
            )
        }

        // ─── Admin Auth ───────────────────────────────────────
        composable<NavRoute.AdminAuth> {
            AdminAuthScreen(
                onAuthSuccess = { session ->
                    authStateHolder.onLoginSuccess(session)
                    navController.navigate(NavRoute.AdminDashboard) {
                        popUpTo(NavRoute.AdminAuth) { inclusive = true }
                    }
                },
                onBack = { navController.popBackStack() }
            )
        }

        // ─── Admin Dashboard ──────────────────────────────────
        composable<NavRoute.AdminDashboard> {
            AdminDashboard(
                onNavigate = { destination ->
                    navController.navigate(NavRoute.AdminTool(destination.name))
                },
                onLogout = {
                    authStateHolder.onLogout()
                    navController.popBackStack(NavRoute.Home, false)
                }
            )
        }

        // ─── Admin Tools ──────────────────────────────────────
        composable<NavRoute.AdminTool> { backStackEntry ->
            val route = backStackEntry.toRoute<NavRoute.AdminTool>()
            val destination = try {
                AdminDestination.valueOf(route.destination)
            } catch (e: Exception) {
                AdminDestination.CACHE
            }
            val onBack = { navController.popBackStack() }
            when (destination) {
                AdminDestination.CINEMA -> CinemaAdminScreen(onBack = onBack)
                AdminDestination.INSIGHTS -> InsightsAdminScreen(onBack = onBack)
                AdminDestination.INVOICES -> InvoicesAdminScreen(onBack = onBack)
                AdminDestination.MODERATION -> ModerationScreen(onBack = onBack)
                AdminDestination.CACHE -> CacheManagementScreen(onBack = onBack)
                AdminDestination.SETTINGS -> PlaceholderScreen(
                    "Admin Settings",
                    "Configuration coming soon"
                )
            }
        }

        // ─── Reader Mode ──────────────────────────────────────
        composable<NavRoute.Reader> { backStackEntry ->
            val route = backStackEntry.toRoute<NavRoute.Reader>()
            lk.prasad.kmd.blogfolio.v3.core.designsystem.components.EmptyState(
                message = "Reader Mode for ${route.slug}\n\n(Content rendering in progress)"
            )
        }

        // ─── Cinema Home ──────────────────────────────────────
        composable<NavRoute.CinemaHome> {
            lk.prasad.kmd.blogfolio.v3.feature.cinema.home.CinemaHomeScreen(
                onNavigateToSearch = {
                    navController.navigate(NavRoute.CinemaSearch)
                },
                onNavigateToDetail = { type, tmdbId ->
                    navController.navigate(NavRoute.CinemaDetail(type, tmdbId))
                },
                onNavigateToPerson = { personId ->
                    navController.navigate(NavRoute.CinemaPerson(personId))
                }
            )
        }

        // ─── Cinema Search ────────────────────────────────────
        composable<NavRoute.CinemaSearch> {
            lk.prasad.kmd.blogfolio.v3.feature.cinema.search.CinemaSearchScreen(
                onNavigateToDetail = { type, tmdbId ->
                    navController.navigate(NavRoute.CinemaDetail(type, tmdbId))
                },
                onBack = { navController.popBackStack() }
            )
        }

        // ─── Cinema Detail ────────────────────────────────────
        composable<NavRoute.CinemaDetail> { backStackEntry ->
            val route = backStackEntry.toRoute<NavRoute.CinemaDetail>()
            lk.prasad.kmd.blogfolio.v3.feature.cinema.detail.CinemaDetailScreen(
                type = route.type,
                tmdbId = route.tmdbId,
                onBack = { navController.popBackStack() },
                onNavigateToPerson = { personId ->
                    navController.navigate(NavRoute.CinemaPerson(personId))
                }
            )
        }

        // ─── Cinema Person ────────────────────────────────────
        composable<NavRoute.CinemaPerson> { backStackEntry ->
            val route = backStackEntry.toRoute<NavRoute.CinemaPerson>()
            lk.prasad.kmd.blogfolio.v3.feature.cinema.person.PersonDetailScreen(
                personId = route.personId,
                onBack = { navController.popBackStack() },
                onNavigateToTitle = { type, tmdbId ->
                    navController.navigate(NavRoute.CinemaDetail(type, tmdbId))
                }
            )
        }

        // ─── Cinema Watchlist ─────────────────────────────────
        composable<NavRoute.CinemaWatchlist> {
            lk.prasad.kmd.blogfolio.v3.feature.cinema.watchlist.WatchlistScreen(
                onNavigateToDetail = { type, tmdbId ->
                    navController.navigate(NavRoute.CinemaDetail(type, tmdbId))
                }
            )
        }
    }
}

@Composable
private fun PlaceholderScreen(title: String, subtitle: String) {
    lk.prasad.kmd.blogfolio.v3.core.designsystem.components.EmptyState(
        message = "$title\n$subtitle"
    )
}

@Composable
private fun CacheManagementScreen(onBack: () -> Unit) {
    val viewModel: CacheManagementViewModel = hiltViewModel()
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Cache Management") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
        ) {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Content Cache",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = "Purge all cached content data. This will force a fresh fetch on next access.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = { viewModel.purgeCache() },
                        enabled = uiState !is CacheManagementUiState.Purging
                    ) {
                        if (uiState is CacheManagementUiState.Purging) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                strokeWidth = 2.dp
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                        }
                        Text("Purge Cache")
                    }

                    when (val state = uiState) {
                        is CacheManagementUiState.Success -> {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "✓ Cache purged successfully",
                                color = MaterialTheme.colorScheme.primary,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                        is CacheManagementUiState.Error -> {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "✗ ${state.message}",
                                color = MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                        else -> { /* no-op */ }
                    }
                }
            }
        }
    }
}
