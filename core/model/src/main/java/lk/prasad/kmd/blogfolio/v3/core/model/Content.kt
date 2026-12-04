package lk.prasad.kmd.blogfolio.v3.core.model

import kotlinx.serialization.Serializable

/**
 * The six content types served by the Notion CMS.
 */
@Serializable
enum class ContentType(val label: String, val eyebrow: String, val singular: String) {
    PROJECTS("Projects", "Selected work", "Project"),
    BLOG("Blog", "Field notes", "Post"),
    ARTICLES("Articles", "Long-form writing", "Article"),
    TUTORIALS("Tutorials", "Learn by doing", "Tutorial"),
    GLOSSARY("Glossary", "Reference", "Term"),
    NEWS("News", "Updates", "Story");

    companion object {
        fun fromString(value: String): ContentType? = entries.find {
            it.name.equals(value, ignoreCase = true)
        }
    }
}

/**
 * Author of a content item, from the Notion authors database.
 */
@Serializable
data class AuthorSummary(
    val id: String = "",
    val name: String = "",
    val slug: String = "",
    val role: String = "",
    val biography: String = "",
    val avatar: String? = null,
    val twitter: String = "",
    val github: String = "",
    val linkedin: String = ""
)

/**
 * A content item (post, article, tutorial, project, glossary term, or news story).
 * Mirrors the website's ContentItem type.
 */
@Serializable
data class ContentItem(
    val id: String = "",
    val type: ContentType = ContentType.BLOG,
    val title: String = "",
    val slug: String = "",
    val description: String = "",
    val date: String? = null,
    val lastEditedTime: String? = null,
    val tags: List<String> = emptyList(),
    val categories: List<String> = emptyList(),
    val technical: List<String> = emptyList(),
    val image: String? = null,
    val thumbnail: String? = null,
    val readTime: Int? = null,
    val aiAssisted: Boolean = false,
    val author: AuthorSummary? = null
)

/**
 * A Notion block (paragraph, heading, code, image, etc.)
 */
@Serializable
data class NotionBlock(
    val id: String = "",
    val type: String = "",
    val hasChildren: Boolean = false,
    val children: List<NotionBlock> = emptyList(),
    val content: String = "",
    val language: String? = null,
    val url: String? = null,
    val caption: String? = null
)

/**
 * Result from the content index API.
 */
@Serializable
data class ContentIndexResult(
    val items: List<ContentItem> = emptyList(),
    val configured: Boolean = true,
    val error: String? = null
)

/**
 * Result from the content detail API.
 */
@Serializable
data class ContentDetailResult(
    val items: List<ContentItem> = emptyList(),
    val item: ContentItem? = null,
    val blocks: List<NotionBlock> = emptyList(),
    val configured: Boolean = true,
    val error: String? = null
)
