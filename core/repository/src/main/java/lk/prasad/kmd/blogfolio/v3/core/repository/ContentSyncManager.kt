package lk.prasad.kmd.blogfolio.v3.core.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.first
import lk.prasad.kmd.blogfolio.v3.core.common.NetworkMonitor
import lk.prasad.kmd.blogfolio.v3.core.common.Result
import lk.prasad.kmd.blogfolio.v3.core.database.dao.ContentDao
import lk.prasad.kmd.blogfolio.v3.core.database.mapper.ContentMapper
import lk.prasad.kmd.blogfolio.v3.core.model.ContentType
import lk.prasad.kmd.blogfolio.v3.core.network.api.NotionApiService
import javax.inject.Inject
import javax.inject.Singleton

private val Context.syncDataStore: DataStore<Preferences> by preferencesDataStore(name = "content_sync")

/**
 * Manages content synchronization between network and local cache.
 *
 * Features:
 * - Tracks last sync time per content type
 * - Provides stale cache detection
 * - Handles background sync
 * - Respects network connectivity
 */
@Singleton
class ContentSyncManager @Inject constructor(
    @ApplicationContext private val context: Context,
    private val contentDao: ContentDao,
    private val notionApiService: NotionApiService,
    private val networkMonitor: NetworkMonitor
) {
    companion object {
        private const val CACHE_STALE_HOURS = 24L
        private const val CACHE_STALE_MS = CACHE_STALE_HOURS * 60 * 60 * 1000

        private val KEY_LAST_SYNC_PREFIX = "last_sync_"
    }

    /**
     * Check if cache for a content type is stale.
     */
    suspend fun isCacheStale(type: ContentType): Boolean {
        val lastSync = getLastSyncTime(type)
        return System.currentTimeMillis() - lastSync > CACHE_STALE_MS
    }

    /**
     * Get the last sync time for a content type.
     */
    suspend fun getLastSyncTime(type: ContentType): Long {
        val key = longPreferencesKey("${KEY_LAST_SYNC_PREFIX}${type.name.lowercase()}")
        val prefs = context.syncDataStore.data.first()
        return prefs[key] ?: 0L
    }

    /**
     * Update the last sync time for a content type.
     */
    suspend fun updateLastSyncTime(type: ContentType) {
        val key = longPreferencesKey("${KEY_LAST_SYNC_PREFIX}${type.name.lowercase()}")
        context.syncDataStore.edit { prefs ->
            prefs[key] = System.currentTimeMillis()
        }
    }

    /**
     * Sync content for a specific type.
     * Only syncs if online and cache is stale.
     */
    suspend fun syncIfNeeded(type: ContentType): Result<List<lk.prasad.kmd.blogfolio.v3.core.model.ContentItem>> {
        // Check network
        if (!networkMonitor.isOnline) {
            return Result.Error(Exception("No network connection"))
        }

        // Check if cache is stale
        if (!isCacheStale(type)) {
            // Return cached data
            val cached = contentDao.getContentByType(type.name.lowercase())
            return Result.Success(cached.map { ContentMapper.entityToDomain(it) })
        }

        // Fetch fresh data
        return try {
            val response = notionApiService.getLatestContent(100)
            val items = response.items.filter { it.type == type }

            // Update cache
            val entities = items.map { ContentMapper.domainToEntity(it) }
            contentDao.deleteByType(type.name.lowercase())
            contentDao.insertAll(entities)

            // Update sync time
            updateLastSyncTime(type)

            Result.Success(items)
        } catch (e: Exception) {
            Result.Error(e)
        }
    }

    /**
     * Force sync all content types.
     * Ignores cache staleness check.
     */
    suspend fun forceSyncAll() {
        if (!networkMonitor.isOnline) return

        ContentType.entries.forEach { type ->
            try {
                val response = notionApiService.getLatestContent(100)
                val items = response.items.filter { it.type == type }
                val entities = items.map { ContentMapper.domainToEntity(it) }

                contentDao.deleteByType(type.name.lowercase())
                contentDao.insertAll(entities)
                updateLastSyncTime(type)
            } catch (e: Exception) {
                // Continue with other types even if one fails
            }
        }
    }

    /**
     * Clear all cache and sync timestamps.
     */
    suspend fun clearAllCache() {
        contentDao.deleteAll()
        ContentType.entries.forEach { type ->
            val key = longPreferencesKey("${KEY_LAST_SYNC_PREFIX}${type.name.lowercase()}")
            context.syncDataStore.edit { prefs ->
                prefs.remove(key)
            }
        }
    }

    /**
     * Get cache statistics.
     */
    suspend fun getCacheStats(): Map<ContentType, Int> {
        return ContentType.entries.associateWith { type ->
            contentDao.getCount(type.name.lowercase())
        }
    }
}
