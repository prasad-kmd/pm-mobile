package lk.prasad.kmd.blogfolio.v3.feature.home.admin.cinema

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

sealed interface CinemaAdminUiState {
    data object Loading : CinemaAdminUiState
    data class Error(val message: String) : CinemaAdminUiState
    data class Success(val titles: List<CinemaTitle>) : CinemaAdminUiState
}

@HiltViewModel
class CinemaAdminViewModel @Inject constructor(
    private val cinemaRepository: CinemaRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<CinemaAdminUiState>(CinemaAdminUiState.Loading)
    val uiState: StateFlow<CinemaAdminUiState> = _uiState.asStateFlow()

    init {
        loadLibrary()
    }

    fun refresh() = loadLibrary()

    private fun loadLibrary() {
        viewModelScope.launch {
            _uiState.value = CinemaAdminUiState.Loading
            when (val result = cinemaRepository.getCinemaHome()) {
                is Result.Success -> {
                    val allTitles = result.data.trending +
                        result.data.popular +
                        result.data.recentlyAdded
                    _uiState.value = CinemaAdminUiState.Success(allTitles.distinctBy { it.id })
                }
                is Result.Error -> _uiState.value = CinemaAdminUiState.Error(
                    result.message ?: "Failed to load library"
                )
                is Result.Loading -> { /* ignore */ }
            }
        }
    }
}
