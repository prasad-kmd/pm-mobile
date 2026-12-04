package lk.prasad.kmd.blogfolio.v3.core.repository

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import lk.prasad.kmd.blogfolio.v3.core.database.dao.BookmarkDao
import lk.prasad.kmd.blogfolio.v3.core.database.mapper.BookmarkMapper
import lk.prasad.kmd.blogfolio.v3.core.model.Bookmark
import lk.prasad.kmd.blogfolio.v3.core.model.repository.BookmarkRepository
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Bookmark repository — bookmarks are stored locally in Room DB only.
 * No network calls needed; bookmarks are a purely local feature.
 */
@Singleton
class BookmarkRepositoryImpl @Inject constructor(
    private val bookmarkDao: BookmarkDao
) : BookmarkRepository {

    override fun getAllBookmarks(): Flow<List<Bookmark>> =
        bookmarkDao.getAllBookmarks().map { entities ->
            entities.map { BookmarkMapper.entityToDomain(it) }
        }

    override fun isBookmarked(slug: String): Flow<Boolean> =
        bookmarkDao.isBookmarked(slug)

    override suspend fun addBookmark(bookmark: Bookmark) {
        bookmarkDao.insert(BookmarkMapper.domainToEntity(bookmark))
    }

    override suspend fun removeBookmark(slug: String) {
        bookmarkDao.deleteBySlug(slug)
    }

    override suspend fun clearAllBookmarks() {
        bookmarkDao.deleteAll()
    }
}
