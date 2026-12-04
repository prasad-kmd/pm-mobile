package lk.prasad.kmd.blogfolio.v3.core.model.repository

import kotlinx.coroutines.flow.Flow
import lk.prasad.kmd.blogfolio.v3.core.common.Result
import lk.prasad.kmd.blogfolio.v3.core.model.ContentItem
import lk.prasad.kmd.blogfolio.v3.core.model.ContentType

/**
 * Repository for content management (Blog, Articles, Tutorials, Projects, Glossary, News).
 * Implements offline-first strategy with Room cache + Notion API fallback.
 */
interface ContentRepository {

    /**
     * Get content items by type.
     * Emits cached data first, then fetches from network and updates cache.
     */
    fun getContentByType(type: ContentType): Flow<Result<List<ContentItem>>>

    /**
     * Get a single content item by slug.
     */
    suspend fun getContentBySlug(slug: String, type: ContentType): Result<ContentItem>

    /**
     * Refresh content from network (force update).
     */
    suspend fun refreshContent(type: ContentType): Result<List<ContentItem>>

    /**
     * Get latest content across all types.
     */
    suspend fun getLatestContent(limit: Int = 20): Result<List<ContentItem>>

    /**
     * Search content by query.
     */
    suspend fun searchContent(query: String): Result<List<ContentItem>>

    /**
     * Clear all cached content.
     */
    suspend fun clearCache()
}
