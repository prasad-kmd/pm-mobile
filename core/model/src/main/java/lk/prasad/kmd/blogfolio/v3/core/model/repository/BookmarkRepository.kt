package lk.prasad.kmd.blogfolio.v3.core.model.repository

import kotlinx.coroutines.flow.Flow
import lk.prasad.kmd.blogfolio.v3.core.model.Bookmark

/**
 * Repository for bookmark management (saved items).
 * Bookmarks are stored locally in Room DB only.
 */
interface BookmarkRepository {

    /**
     * Get all bookmarks as a Flow.
     */
    fun getAllBookmarks(): Flow<List<Bookmark>>

    /**
     * Check if a content item is bookmarked.
     */
    fun isBookmarked(slug: String): Flow<Boolean>

    /**
     * Add a bookmark.
     */
    suspend fun addBookmark(bookmark: Bookmark)

    /**
     * Remove a bookmark by slug.
     */
    suspend fun removeBookmark(slug: String)

    /**
     * Clear all bookmarks.
     */
    suspend fun clearAllBookmarks()
}
