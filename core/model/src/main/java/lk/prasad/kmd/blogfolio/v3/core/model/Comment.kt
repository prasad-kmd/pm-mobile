package lk.prasad.kmd.blogfolio.v3.core.model

import kotlinx.serialization.Serializable

/**
 * A comment on a content item, stored in Firebase Realtime Database.
 */
@Serializable
data class Comment(
    val id: String = "",
    val contentSlug: String = "",
    val contentType: String = "",
    val author: CommentAuthor = CommentAuthor(),
    val body: String = "",
    val parentId: String? = null,
    val createdAt: Long = 0L,
    val approved: Boolean = false,
    val flagged: Boolean = false
)

/**
 * Identity of a comment author.
 */
@Serializable
data class CommentAuthor(
    val name: String = "",
    val email: String = "",
    val avatarUrl: String? = null,
    val isAnonymous: Boolean = true
)

/**
 * A comment thread for a piece of content.
 */
@Serializable
data class CommentThread(
    val contentSlug: String = "",
    val contentType: String = "",
    val comments: List<Comment> = emptyList(),
    val totalCount: Int = 0
)
