package lk.prasad.kmd.blogfolio.v3.core.network.api

import lk.prasad.kmd.blogfolio.v3.core.model.CinemaHome
import lk.prasad.kmd.blogfolio.v3.core.model.CinemaTitle
import lk.prasad.kmd.blogfolio.v3.core.model.CinemaPerson
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

/**
 * API service for Cinema Studio — movie/series data via TMDB proxy.
 */
interface CinemaApiService {

    @GET("api/cinema/home")
    suspend fun getCinemaHome(): CinemaHome

    @GET("api/cinema/title/{type}/{id}")
    suspend fun getCinemaTitle(
        @Path("type") type: String,
        @Path("id") id: Int
    ): CinemaTitle

    @GET("api/cinema/search")
    suspend fun searchCinema(
        @Query("query") query: String
    ): List<CinemaTitle>

    @GET("api/cinema/person/{id}")
    suspend fun getPerson(
        @Path("id") id: Int
    ): CinemaPerson

    @GET("api/cinema/list")
    suspend fun getCinemaList(
        @Query("type") type: String
    ): List<CinemaTitle>
}
