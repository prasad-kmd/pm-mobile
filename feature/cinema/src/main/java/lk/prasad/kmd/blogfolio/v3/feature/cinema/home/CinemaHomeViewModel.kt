package lk.prasad.kmd.blogfolio.v3.feature.cinema.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import lk.prasad.kmd.blogfolio.v3.core.common.Result
import lk.prasad.kmd.blogfolio.v3.core.model.CinemaHome
import lk.prasad.kmd.blogfolio.v3.core.model.repository.CinemaRepository
import javax.inject.Inject

sealed interface CinemaHomeUiState {
    data object Loading : CinemaHomeUiState
    data class Error(val message: String) : CinemaHomeUiState
    data class Success(val data: CinemaHome) : CinemaHomeUiState
}

@HiltViewModel
class CinemaHomeViewModel @Inject constructor(
    private val cinemaRepository: CinemaRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<CinemaHomeUiState>(CinemaHomeUiState.Loading)
    val uiState: StateFlow<CinemaHomeUiState> = _uiState.asStateFlow()

    init {
        loadCinemaHome()
    }

    fun refresh() {
        loadCinemaHome()
    }

    private fun loadCinemaHome() {
        viewModelScope.launch {
            _uiState.value = CinemaHomeUiState.Loading

            when (val result = cinemaRepository.getCinemaHome()) {
                is Result.Success -> {
                    _uiState.value = CinemaHomeUiState.Success(result.data)
                }
                is Result.Error -> {
                    _uiState.value = CinemaHomeUiState.Error(
                        result.message ?: "Failed to load cinema data"
                    )
                }
                is Result.Loading -> { /* No-op */ }
            }
        }
    }
}
