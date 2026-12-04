package lk.prasad.kmd.blogfolio.v3.core.network.api

import lk.prasad.kmd.blogfolio.v3.core.model.ContentDetailResult
import lk.prasad.kmd.blogfolio.v3.core.model.ContentIndexResult
import lk.prasad.kmd.blogfolio.v3.core.model.SearchIndex
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

/**
 * API service for Notion CMS content.
 * These endpoints proxy through the website's API routes.
 */
interface NotionApiService {

    @GET("api/search-index")
    suspend fun getSearchIndex(): SearchIndex

    @GET("api/latest")
    suspend fun getLatestContent(
        @Query("limit") limit: Int = 20
    ): ContentIndexResult

    @GET("api/notion-image")
    suspend fun getNotionImage(
        @Query("url") url: String
    ): String
}
