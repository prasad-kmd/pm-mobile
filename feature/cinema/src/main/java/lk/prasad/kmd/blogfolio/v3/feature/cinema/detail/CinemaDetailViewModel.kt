package lk.prasad.kmd.blogfolio.v3.feature.cinema.detail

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

sealed interface CinemaDetailUiState {
    data object Loading : CinemaDetailUiState
    data class Error(val message: String) : CinemaDetailUiState
    data class Success(val title: CinemaTitle) : CinemaDetailUiState
}

@HiltViewModel
class CinemaDetailViewModel @Inject constructor(
    private val cinemaRepository: CinemaRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<CinemaDetailUiState>(CinemaDetailUiState.Loading)
    val uiState: StateFlow<CinemaDetailUiState> = _uiState.asStateFlow()

    fun loadDetail(type: String, tmdbId: Int) {
        viewModelScope.launch {
            _uiState.value = CinemaDetailUiState.Loading

            when (val result = cinemaRepository.getCinemaTitle(type, tmdbId)) {
                is Result.Success -> {
                    _uiState.value = CinemaDetailUiState.Success(result.data)
                }
                is Result.Error -> {
                    _uiState.value = CinemaDetailUiState.Error(
                        result.message ?: "Failed to load details"
                    )
                }
                is Result.Loading -> { /* No-op */ }
            }
        }
    }
}
