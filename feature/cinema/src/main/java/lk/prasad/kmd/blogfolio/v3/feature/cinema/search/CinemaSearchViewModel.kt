package lk.prasad.kmd.blogfolio.v3.feature.cinema.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import lk.prasad.kmd.blogfolio.v3.core.common.Result
import lk.prasad.kmd.blogfolio.v3.core.model.CinemaTitle
import lk.prasad.kmd.blogfolio.v3.core.model.repository.CinemaRepository
import javax.inject.Inject

sealed interface CinemaSearchUiState {
    data object Idle : CinemaSearchUiState
    data object Loading : CinemaSearchUiState
    data class Empty(val query: String) : CinemaSearchUiState
    data class Success(val results: List<CinemaTitle>) : CinemaSearchUiState
    data class Error(val message: String) : CinemaSearchUiState
}

@OptIn(FlowPreview::class)
@HiltViewModel
class CinemaSearchViewModel @Inject constructor(
    private val cinemaRepository: CinemaRepository
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _uiState = MutableStateFlow<CinemaSearchUiState>(CinemaSearchUiState.Idle)
    val uiState: StateFlow<CinemaSearchUiState> = _uiState.asStateFlow()

    init {
        // Debounce search queries for better UX
        _searchQuery
            .debounce(500L)
            .onEach { query ->
                if (query.length >= 2) {
                    search()
                } else {
                    _uiState.value = CinemaSearchUiState.Idle
                }
            }
            .launchIn(viewModelScope)
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun search() {
        val query = _searchQuery.value
        if (query.isBlank()) return

        viewModelScope.launch {
            _uiState.value = CinemaSearchUiState.Loading

            when (val result = cinemaRepository.searchCinema(query)) {
                is Result.Success -> {
                    _uiState.value = if (result.data.isEmpty()) {
                        CinemaSearchUiState.Empty(query)
                    } else {
                        CinemaSearchUiState.Success(result.data)
                    }
                }
                is Result.Error -> {
                    _uiState.value = CinemaSearchUiState.Error(
                        result.message ?: "Search failed"
                    )
                }
                is Result.Loading -> { /* No-op */ }
            }
        }
    }
}
