package lk.prasad.kmd.blogfolio.v3.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow
import lk.prasad.kmd.blogfolio.v3.core.database.entity.ContentEntity

@Dao
interface ContentDao {

    @Query("SELECT * FROM content WHERE type = :type ORDER BY date DESC")
    fun getContentByType(type: String): Flow<List<ContentEntity>>

    @Query("SELECT * FROM content WHERE slug = :slug LIMIT 1")
    suspend fun getContentBySlug(slug: String): ContentEntity?

    @Query("SELECT * FROM content WHERE title LIKE '%' || :query || '%' OR description LIKE '%' || :query || '%'")
    suspend fun searchContent(query: String): List<ContentEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<ContentEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: ContentEntity)

    @Query("DELETE FROM content WHERE type = :type")
    suspend fun deleteByType(type: String)

    @Query("DELETE FROM content")
    suspend fun deleteAll()

    @Query("SELECT COUNT(*) FROM content WHERE type = :type")
    suspend fun getCount(type: String): Int
}
