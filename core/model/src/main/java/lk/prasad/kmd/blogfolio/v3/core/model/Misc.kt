package lk.prasad.kmd.blogfolio.v3.core.model

import kotlinx.serialization.Serializable

/**
 * Contact form submission payload.
 */
@Serializable
data class ContactFormData(
    val name: String = "",
    val email: String = "",
    val subject: String = "",
    val message: String = ""
)

/**
 * Contact form API response.
 */
@Serializable
data class ContactFormResponse(
    val success: Boolean = false,
    val message: String = ""
)

/**
 * Search result entry.
 */
@Serializable
data class SearchResult(
    val slug: String = "",
    val title: String = "",
    val type: String = "",
    val description: String = "",
    val date: String? = null,
    val tags: List<String> = emptyList()
)

/**
 * Search index API response.
 */
@Serializable
data class SearchIndex(
    val entries: List<SearchResult> = emptyList()
)

/**
 * Bookmark (saved item) — stored locally in Room.
 */
@Serializable
data class Bookmark(
    val id: String = "",
    val contentSlug: String = "",
    val contentType: String = "",
    val title: String = "",
    val description: String = "",
    val imageUrl: String? = null,
    val savedAt: Long = 0L
)
