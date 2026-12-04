package lk.prasad.kmd.blogfolio.v3.usecase

import kotlinx.coroutines.flow.Flow
import lk.prasad.kmd.blogfolio.v3.core.common.Result
import lk.prasad.kmd.blogfolio.v3.core.model.ContentItem
import lk.prasad.kmd.blogfolio.v3.core.model.ContentType
import lk.prasad.kmd.blogfolio.v3.core.model.repository.ContentRepository
import javax.inject.Inject

/**
 * Use case: Get content items by type with offline-first caching.
 * Emits cached data immediately, then fetches fresh data if online.
 */
class GetContentByTypeUseCase @Inject constructor(
    private val contentRepository: ContentRepository
) {
    operator fun invoke(type: ContentType): Flow<Result<List<ContentItem>>> =
        contentRepository.getContentByType(type)
}

/**
 * Use case: Get a single content item by slug.
 */
class GetContentDetailUseCase @Inject constructor(
    private val contentRepository: ContentRepository
) {
    suspend operator fun invoke(slug: String, type: ContentType): Result<ContentItem> =
        contentRepository.getContentBySlug(slug, type)
}

/**
 * Use case: Refresh content from network.
 */
class RefreshContentUseCase @Inject constructor(
    private val contentRepository: ContentRepository
) {
    suspend operator fun invoke(type: ContentType): Result<List<ContentItem>> =
        contentRepository.refreshContent(type)
}

/**
 * Use case: Search content by query.
 */
class SearchContentUseCase @Inject constructor(
    private val contentRepository: ContentRepository
) {
    suspend operator fun invoke(query: String): Result<List<ContentItem>> =
        contentRepository.searchContent(query)
}
