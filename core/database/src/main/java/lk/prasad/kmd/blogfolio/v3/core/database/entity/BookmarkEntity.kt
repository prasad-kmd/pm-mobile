package lk.prasad.kmd.blogfolio.v3.core.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Room entity for user-saved bookmarks.
 */
@Entity(tableName = "bookmarks")
data class BookmarkEntity(
    @PrimaryKey val id: String,
    val contentSlug: String,
    val contentType: String,
    val title: String,
    val description: String,
    val imageUrl: String?,
    val savedAt: Long = System.currentTimeMillis()
)
