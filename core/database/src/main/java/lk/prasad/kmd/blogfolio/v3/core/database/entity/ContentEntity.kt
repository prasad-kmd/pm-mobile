package lk.prasad.kmd.blogfolio.v3.core.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Room entity for cached content items.
 */
@Entity(tableName = "content")
data class ContentEntity(
    @PrimaryKey val id: String,
    val type: String,
    val title: String,
    val slug: String,
    val description: String,
    val date: String?,
    val lastEditedTime: String?,
    val tags: String, // JSON-encoded list
    val categories: String, // JSON-encoded list
    val technical: String, // JSON-encoded list
    val image: String?,
    val thumbnail: String?,
    val readTime: Int?,
    val aiAssisted: Boolean,
    val authorName: String?,
    val authorAvatar: String?,
    val cachedAt: Long = System.currentTimeMillis()
)
