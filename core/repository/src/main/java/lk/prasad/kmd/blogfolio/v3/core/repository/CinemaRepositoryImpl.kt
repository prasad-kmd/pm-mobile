package lk.prasad.kmd.blogfolio.v3.core.repository

import lk.prasad.kmd.blogfolio.v3.core.common.NetworkMonitor
import lk.prasad.kmd.blogfolio.v3.core.common.Result
import lk.prasad.kmd.blogfolio.v3.core.model.CinemaHome
import lk.prasad.kmd.blogfolio.v3.core.model.CinemaPerson
import lk.prasad.kmd.blogfolio.v3.core.model.CinemaTitle
import lk.prasad.kmd.blogfolio.v3.core.model.repository.CinemaRepository
import lk.prasad.kmd.blogfolio.v3.core.network.api.CinemaApiService
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Cinema repository — TMDB data via the website's API proxy.
 * All cinema data is fetched from the network (no local caching for now).
 * Phase 6 will add Room caching for the cinema library.
 */
@Singleton
class CinemaRepositoryImpl @Inject constructor(
    private val cinemaApiService: CinemaApiService,
    private val networkMonitor: NetworkMonitor
) : CinemaRepository {

    override suspend fun getCinemaHome(): Result<CinemaHome> {
        return networkCall { cinemaApiService.getCinemaHome() }
    }

    override suspend fun getCinemaTitle(type: String, id: Int): Result<CinemaTitle> {
        return networkCall { cinemaApiService.getCinemaTitle(type, id) }
    }

    override suspend fun searchCinema(query: String): Result<List<CinemaTitle>> {
        return networkCall { cinemaApiService.searchCinema(query) }
    }

    override suspend fun getPerson(id: Int): Result<CinemaPerson> {
        return networkCall { cinemaApiService.getPerson(id) }
    }

    override suspend fun getCinemaList(type: String): Result<List<CinemaTitle>> {
        return networkCall { cinemaApiService.getCinemaList(type) }
    }

    /**
     * Helper: wraps network calls with Result type and network check.
     */
    private suspend fun <T> networkCall(block: suspend () -> T): Result<T> {
        if (!networkMonitor.isOnline) {
            return Result.Error(Exception("No network connection"))
        }
        return try {
            Result.Success(block())
        } catch (e: Exception) {
            Result.Error(e)
        }
    }
}
