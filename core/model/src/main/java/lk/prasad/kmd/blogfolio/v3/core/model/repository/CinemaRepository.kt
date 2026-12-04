package lk.prasad.kmd.blogfolio.v3.core.model.repository

import lk.prasad.kmd.blogfolio.v3.core.common.Result
import lk.prasad.kmd.blogfolio.v3.core.model.CinemaHome
import lk.prasad.kmd.blogfolio.v3.core.model.CinemaPerson
import lk.prasad.kmd.blogfolio.v3.core.model.CinemaTitle

/**
 * Repository for Cinema Studio features (TMDB integration).
 */
interface CinemaRepository {

    /**
     * Get cinema home page data (trending, popular, watchlist).
     */
    suspend fun getCinemaHome(): Result<CinemaHome>

    /**
     * Get a movie or series detail by type and TMDB ID.
     */
    suspend fun getCinemaTitle(type: String, id: Int): Result<CinemaTitle>

    /**
     * Search movies/series by query.
     */
    suspend fun searchCinema(query: String): Result<List<CinemaTitle>>

    /**
     * Get a person (actor/director) detail.
     */
    suspend fun getPerson(id: Int): Result<CinemaPerson>

    /**
     * Get a cinema list (trending, popular, etc.).
     */
    suspend fun getCinemaList(type: String): Result<List<CinemaTitle>>
}
