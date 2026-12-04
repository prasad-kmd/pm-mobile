package lk.prasad.kmd.blogfolio.v3.usecase

import kotlinx.coroutines.flow.Flow
import lk.prasad.kmd.blogfolio.v3.core.model.Bookmark
import lk.prasad.kmd.blogfolio.v3.core.model.repository.BookmarkRepository
import javax.inject.Inject

/**
 * Use case: Get all bookmarks.
 */
class GetBookmarksUseCase @Inject constructor(
    private val bookmarkRepository: BookmarkRepository
) {
    operator fun invoke(): Flow<List<Bookmark>> =
        bookmarkRepository.getAllBookmarks()
}

/**
 * Use case: Check if content is bookmarked.
 */
class IsBookmarkedUseCase @Inject constructor(
    private val bookmarkRepository: BookmarkRepository
) {
    operator fun invoke(slug: String): Flow<Boolean> =
        bookmarkRepository.isBookmarked(slug)
}

/**
 * Use case: Toggle bookmark status.
 */
class ToggleBookmarkUseCase @Inject constructor(
    private val bookmarkRepository: BookmarkRepository
) {
    suspend operator fun invoke(bookmark: Bookmark, isCurrentlyBookmarked: Boolean) {
        if (isCurrentlyBookmarked) {
            bookmarkRepository.removeBookmark(bookmark.contentSlug)
        } else {
            bookmarkRepository.addBookmark(bookmark.copy(
                savedAt = System.currentTimeMillis()
            ))
        }
    }
}
