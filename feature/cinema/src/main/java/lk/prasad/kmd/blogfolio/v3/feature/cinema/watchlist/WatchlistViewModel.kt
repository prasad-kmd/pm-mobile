package lk.prasad.kmd.blogfolio.v3.feature.cinema.watchlist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import lk.prasad.kmd.blogfolio.v3.core.common.Result
import lk.prasad.kmd.blogfolio.v3.core.model.CinemaTitle
import lk.prasad.kmd.blogfolio.v3.core.model.repository.CinemaRepository
import javax.inject.Inject

sealed interface WatchlistUiState {
    data object Loading : WatchlistUiState
    data class Empty : WatchlistUiState
    data class Success(val watchlist: List<CinemaTitle>) : WatchlistUiState
    data class Error(val message: String) : WatchlistUiState
}

@HiltViewModel
class WatchlistViewModel @Inject constructor(
    private val cinemaRepository: CinemaRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<WatchlistUiState>(WatchlistUiState.Loading)
    val uiState: StateFlow<WatchlistUiState> = _uiState.asStateFlow()

    private var watchlist: List<CinemaTitle> = emptyList()

    init {
        loadWatchlist()
    }

    fun refresh() {
        loadWatchlist()
    }

    private fun loadWatchlist() {
        viewModelScope.launch {
            _uiState.value = WatchlistUiState.Loading

            when (val result = cinemaRepository.getCinemaHome()) {
                is Result.Success -> {
                    watchlist = result.data.watchlist
                    _uiState.value = if (watchlist.isEmpty()) {
                        WatchlistUiState.Empty
                    } else {
                        WatchlistUiState.Success(watchlist)
                    }
                }
                is Result.Error -> {
                    _uiState.value = WatchlistUiState.Error(
                        result.message ?: "Failed to load watchlist"
                    )
                }
                is Result.Loading -> { /* No-op */ }
            }
        }
    }

    fun removeFromWatchlist(titleId: String) {
        viewModelScope.launch {
            // For now, just remove locally
            // In production, this would call an API
            watchlist = watchlist.filter { it.id != titleId }
            _uiState.value = if (watchlist.isEmpty()) {
                WatchlistUiState.Empty
            } else {
                WatchlistUiState.Success(watchlist)
            }
        }
    }
}
