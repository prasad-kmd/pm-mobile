package lk.prasad.kmd.blogfolio.v3.core.model

import kotlinx.serialization.Serializable

/**
 * Cinema movie or series entry.
 */
@Serializable
data class CinemaTitle(
    val id: String = "",
    val tmdbId: Int = 0,
    val title: String = "",
    val originalTitle: String = "",
    val type: String = "movie", // "movie" or "series"
    val overview: String = "",
    val posterPath: String? = null,
    val backdropPath: String? = null,
    val releaseDate: String? = null,
    val voteAverage: Double = 0.0,
    val voteCount: Int = 0,
    val genres: List<Genre> = emptyList(),
    val runtime: Int? = null,
    val numberOfSeasons: Int? = null,
    val status: String = "",
    val tagline: String? = null,
    val addedAt: Long? = null,
    val watchedAt: Long? = null,
    val rating: Int? = null,
    val inWatchlist: Boolean = false
)

@Serializable
data class Genre(
    val id: Int = 0,
    val name: String = ""
)

/**
 * Cinema home page data.
 */
@Serializable
data class CinemaHome(
    val trending: List<CinemaTitle> = emptyList(),
    val popular: List<CinemaTitle> = emptyList(),
    val recentlyAdded: List<CinemaTitle> = emptyList(),
    val watchlist: List<CinemaTitle> = emptyList()
)

/**
 * Person (actor/director/crew) from TMDB.
 */
@Serializable
data class CinemaPerson(
    val id: Int = 0,
    val name: String = "",
    val biography: String = "",
    val profilePath: String? = null,
    val birthday: String? = null,
    val deathday: String? = null,
    val placeOfBirth: String? = null,
    val knownForDepartment: String = "",
    val credits: List<CinemaTitle> = emptyList()
)

/**
 * Insights data for content analytics.
 */
@Serializable
data class ContentInsight(
    val slug: String = "",
    val title: String = "",
    val type: String = "",
    val viewCount: Int = 0,
    val uniqueVisitors: Int = 0,
    val averageTimeOnPage: Int = 0,
    val bounceRate: Double = 0.0,
    val trend: List<DailyMetric> = emptyList()
)

@Serializable
data class DailyMetric(
    val date: String = "",
    val views: Int = 0,
    val visitors: Int = 0
)

/**
 * Invoice data.
 */
@Serializable
data class Invoice(
    val id: String = "",
    val invoiceNumber: String = "",
    val clientId: String = "",
    val clientName: String = "",
    val amount: Double = 0.0,
    val currency: String = "USD",
    val status: String = "draft", // draft, sent, paid, overdue
    val issueDate: String = "",
    val dueDate: String = "",
    val items: List<InvoiceItem> = emptyList(),
    val notes: String = ""
)

@Serializable
data class InvoiceItem(
    val description: String = "",
    val quantity: Int = 1,
    val unitPrice: Double = 0.0,
    val total: Double = 0.0
)

/**
 * Client data for invoices.
 */
@Serializable
data class Client(
    val id: String = "",
    val name: String = "",
    val email: String = "",
    val company: String = "",
    val address: String = "",
    val phone: String = ""
)
