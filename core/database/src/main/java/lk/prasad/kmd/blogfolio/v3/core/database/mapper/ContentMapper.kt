package lk.prasad.kmd.blogfolio.v3.core.database.mapper

import lk.prasad.kmd.blogfolio.v3.core.database.entity.ContentEntity
import lk.prasad.kmd.blogfolio.v3.core.model.AuthorSummary
import lk.prasad.kmd.blogfolio.v3.core.model.ContentItem
import lk.prasad.kmd.blogfolio.v3.core.model.ContentType

/**
 * Maps between ContentEntity (Room) and ContentItem (domain).
 */
object ContentMapper {

    fun entityToDomain(entity: ContentEntity): ContentItem = ContentItem(
        id = entity.id,
        type = ContentType.fromString(entity.type) ?: ContentType.BLOG,
        title = entity.title,
        slug = entity.slug,
        description = entity.description,
        date = entity.date,
        lastEditedTime = entity.lastEditedTime,
        tags = lk.prasad.kmd.blogfolio.v3.core.database.converter.JsonConverters.decodeStringList(entity.tags),
        categories = lk.prasad.kmd.blogfolio.v3.core.database.converter.JsonConverters.decodeStringList(entity.categories),
        technical = lk.prasad.kmd.blogfolio.v3.core.database.converter.JsonConverters.decodeStringList(entity.technical),
        image = entity.image,
        thumbnail = entity.thumbnail,
        readTime = entity.readTime,
        aiAssisted = entity.aiAssisted,
        author = if (entity.authorName != null) AuthorSummary(
            name = entity.authorName,
            avatar = entity.authorAvatar
        ) else null
    )

    fun domainToEntity(item: ContentItem): ContentEntity = ContentEntity(
        id = item.id,
        type = item.type.name.lowercase(),
        title = item.title,
        slug = item.slug,
        description = item.description,
        date = item.date,
        lastEditedTime = item.lastEditedTime,
        tags = lk.prasad.kmd.blogfolio.v3.core.database.converter.JsonConverters.encodeStringList(item.tags),
        categories = lk.prasad.kmd.blogfolio.v3.core.database.converter.JsonConverters.encodeStringList(item.categories),
        technical = lk.prasad.kmd.blogfolio.v3.core.database.converter.JsonConverters.encodeStringList(item.technical),
        image = item.image,
        thumbnail = item.thumbnail,
        readTime = item.readTime,
        aiAssisted = item.aiAssisted,
        authorName = item.author?.name,
        authorAvatar = item.author?.avatar,
        cachedAt = System.currentTimeMillis()
    )
}
