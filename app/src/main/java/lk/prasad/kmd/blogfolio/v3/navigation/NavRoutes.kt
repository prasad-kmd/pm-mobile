package lk.prasad.kmd.blogfolio.v3.navigation

import kotlinx.serialization.Serializable

/**
 * Type-safe navigation routes for the app.
 * Uses Kotlin serialization for compile-time route safety.
 */
sealed interface NavRoute {
    @Serializable data object Home : NavRoute

    @Serializable data class ContentTypeList(val typeName: String) : NavRoute

    @Serializable data class ContentDetail(val slug: String, val type: String) : NavRoute

    @Serializable data object Search : NavRoute

    @Serializable data object Glossary : NavRoute

    @Serializable data object Taxonomy : NavRoute

    @Serializable data object Bookmarks : NavRoute

    @Serializable data object Resume : NavRoute

    @Serializable data object Contact : NavRoute

    @Serializable data object Settings : NavRoute

    @Serializable data class Legal(val pageType: String) : NavRoute

    // Admin routes
    @Serializable data object AdminAuth : NavRoute

    @Serializable data object AdminDashboard : NavRoute

    @Serializable data class AdminTool(val destination: String) : NavRoute

    // Reader mode
    @Serializable data class Reader(val slug: String, val type: String) : NavRoute

    // Cinema routes
    @Serializable data object CinemaHome : NavRoute
    @Serializable data object CinemaSearch : NavRoute
    @Serializable data object CinemaWatchlist : NavRoute
    @Serializable data class CinemaDetail(val type: String, val tmdbId: Int) : NavRoute
    @Serializable data class CinemaPerson(val personId: Int) : NavRoute
}
