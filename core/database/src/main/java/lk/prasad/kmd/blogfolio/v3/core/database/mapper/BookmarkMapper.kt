package lk.prasad.kmd.blogfolio.v3.core.database.mapper

import lk.prasad.kmd.blogfolio.v3.core.database.entity.BookmarkEntity
import lk.prasad.kmd.blogfolio.v3.core.model.Bookmark

/**
 * Maps between BookmarkEntity (Room) and Bookmark (domain).
 */
object BookmarkMapper {

    fun entityToDomain(entity: BookmarkEntity): Bookmark = Bookmark(
        id = entity.id,
        contentSlug = entity.contentSlug,
        contentType = entity.contentType,
        title = entity.title,
        description = entity.description,
        imageUrl = entity.imageUrl,
        savedAt = entity.savedAt
    )

    fun domainToEntity(bookmark: Bookmark): BookmarkEntity = BookmarkEntity(
        id = bookmark.id,
        contentSlug = bookmark.contentSlug,
        contentType = bookmark.contentType,
        title = bookmark.title,
        description = bookmark.description,
        imageUrl = bookmark.imageUrl,
        savedAt = bookmark.savedAt
    )
}
