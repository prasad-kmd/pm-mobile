package lk.prasad.kmd.blogfolio.v3.core.repository

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import lk.prasad.kmd.blogfolio.v3.core.common.NetworkMonitor
import lk.prasad.kmd.blogfolio.v3.core.common.Result
import lk.prasad.kmd.blogfolio.v3.core.database.dao.ContentDao
import lk.prasad.kmd.blogfolio.v3.core.database.mapper.ContentMapper
import lk.prasad.kmd.blogfolio.v3.core.model.ContentItem
import lk.prasad.kmd.blogfolio.v3.core.model.ContentType
import lk.prasad.kmd.blogfolio.v3.core.model.repository.ContentRepository
import lk.prasad.kmd.blogfolio.v3.core.network.api.NotionApiService
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Content repository with offline-first strategy.
 *
 * Flow:
 * 1. Emit cached data from Room (immediate)
 * 2. If online, fetch from Notion API via website proxy
 * 3. Update Room cache
 * 4. Emit fresh data
 *
 * If offline, only cached data is available.
 *
 * Cache invalidation:
 * - Manual refresh via refreshContent()
 * - Automatic on app restart (TODO: implement stale check)
 */
@Singleton
class ContentRepositoryImpl @Inject constructor(
    private val contentDao: ContentDao,
    private val notionApiService: NotionApiService,
    private val networkMonitor: NetworkMonitor
) : ContentRepository {

    override fun getContentByType(type: ContentType): Flow<Result<List<ContentItem>>> = flow {
        // Emit cached data first (immediate)
        emit(Result.Loading)
        contentDao.getContentByType(type.name.lowercase())
            .collect { entities ->
                val cached = entities.map { ContentMapper.entityToDomain(it) }
                if (cached.isNotEmpty()) {
                    emit(Result.Success(cached))
                }
            }

        // Fetch fresh data if online
        if (networkMonitor.isOnline) {
            try {
                val freshItems = fetchContentByType(type)
                // Cache to Room
                val entities = freshItems.map { ContentMapper.domainToEntity(it) }
                contentDao.deleteByType(type.name.lowercase())
                contentDao.insertAll(entities)
                emit(Result.Success(freshItems))
            } catch (e: Exception) {
                // If we already emitted cached data, just log the error
                // If no cached data was available, emit the error
                if (!contentDao.getCount(type.name.lowercase()).let { it > 0 }) {
                    emit(Result.Error(e))
                }
            }
        }
    }

    override suspend fun getContentBySlug(slug: String, type: ContentType): Result<ContentItem> {
        return try {
            // Try cache first
            val cached = contentDao.getContentBySlug(slug)
            if (cached != null) {
                // Refresh from network if online
                if (networkMonitor.isOnline) {
                    try {
                        val freshItems = fetchContentByType(type)
                        val freshItem = freshItems.find { it.slug == slug }
                        if (freshItem != null) {
                            contentDao.insert(ContentMapper.domainToEntity(freshItem))
                            return Result.Success(freshItem)
                        }
                    } catch (_: Exception) { }
                }
                Result.Success(ContentMapper.entityToDomain(cached))
            } else {
                Result.Error(Exception("Content not found: $slug"))
            }
        } catch (e: Exception) {
            Result.Error(e)
        }
    }

    override suspend fun refreshContent(type: ContentType): Result<List<ContentItem>> {
        if (!networkMonitor.isOnline) {
            return Result.Error(Exception("No network connection"))
        }
        return try {
            val freshItems = fetchContentByType(type)
            val entities = freshItems.map { ContentMapper.domainToEntity(it) }
            contentDao.deleteByType(type.name.lowercase())
            contentDao.insertAll(entities)
            Result.Success(freshItems)
        } catch (e: Exception) {
            Result.Error(e)
        }
    }

    override suspend fun getLatestContent(limit: Int): Result<List<ContentItem>> {
        return try {
            // Try network first for fresh data
            if (networkMonitor.isOnline) {
                try {
                    val response = notionApiService.getLatestContent(limit)
                    val items = response.items
                    if (items.isNotEmpty()) {
                        // Cache all items
                        val entities = items.map { ContentMapper.domainToEntity(it) }
                        contentDao.insertAll(entities)
                        return Result.Success(items)
                    }
                } catch (_: Exception) { }
            }
            // Fall back to cache
            val allTypes = ContentType.entries.map { it.name.lowercase() }
            val cached = mutableListOf<ContentItem>()
            for (type in allTypes) {
                val entities = contentDao.getContentByType(type)
                entities.collect { list ->
                    cached.addAll(list.map { ContentMapper.entityToDomain(it) })
                }.let { /* collect is a terminal op, we need to cancel */ }
            }
            // If cache is also empty, return empty success
            Result.Success(cached.take(limit))
        } catch (e: Exception) {
            Result.Error(e)
        }
    }

    override suspend fun searchContent(query: String): Result<List<ContentItem>> {
        return try {
            val results = contentDao.searchContent(query)
            Result.Success(results.map { ContentMapper.entityToDomain(it) })
        } catch (e: Exception) {
            Result.Error(e)
        }
    }

    override suspend fun clearCache() {
        contentDao.deleteAll()
    }

    /**
     * Fetch content by type from the Notion API proxy.
     * The website's API routes serve as a proxy to Notion.
     */
    private suspend fun fetchContentByType(type: ContentType): List<ContentItem> {
        // Use the latest endpoint and filter by type
        // In production, this would call type-specific endpoints
        val response = notionApiService.getLatestContent(limit = 100)
        return response.items.filter { it.type == type }
    }
}
