package lk.prasad.kmd.blogfolio.v3.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow
import lk.prasad.kmd.blogfolio.v3.core.database.entity.BookmarkEntity

@Dao
interface BookmarkDao {

    @Query("SELECT * FROM bookmarks ORDER BY savedAt DESC")
    fun getAllBookmarks(): Flow<List<BookmarkEntity>>

    @Query("SELECT * FROM bookmarks WHERE contentSlug = :slug LIMIT 1")
    suspend fun getBookmarkBySlug(slug: String): BookmarkEntity?

    @Query("SELECT EXISTS(SELECT 1 FROM bookmarks WHERE contentSlug = :slug)")
    fun isBookmarked(slug: String): Flow<Boolean>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(bookmark: BookmarkEntity)

    @Query("DELETE FROM bookmarks WHERE contentSlug = :slug")
    suspend fun deleteBySlug(slug: String)

    @Query("DELETE FROM bookmarks")
    suspend fun deleteAll()
}
