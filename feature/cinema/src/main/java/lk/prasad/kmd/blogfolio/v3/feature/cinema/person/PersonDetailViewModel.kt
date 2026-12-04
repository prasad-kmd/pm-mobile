package lk.prasad.kmd.blogfolio.v3.feature.cinema.person

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import lk.prasad.kmd.blogfolio.v3.core.common.Result
import lk.prasad.kmd.blogfolio.v3.core.model.CinemaPerson
import lk.prasad.kmd.blogfolio.v3.core.model.repository.CinemaRepository
import javax.inject.Inject

sealed interface PersonDetailUiState {
    data object Loading : PersonDetailUiState
    data class Error(val message: String) : PersonDetailUiState
    data class Success(val person: CinemaPerson) : PersonDetailUiState
}

@HiltViewModel
class PersonDetailViewModel @Inject constructor(
    private val cinemaRepository: CinemaRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<PersonDetailUiState>(PersonDetailUiState.Loading)
    val uiState: StateFlow<PersonDetailUiState> = _uiState.asStateFlow()

    fun loadPerson(personId: Int) {
        viewModelScope.launch {
            _uiState.value = PersonDetailUiState.Loading

            when (val result = cinemaRepository.getPerson(personId)) {
                is Result.Success -> {
                    _uiState.value = PersonDetailUiState.Success(result.data)
                }
                is Result.Error -> {
                    _uiState.value = PersonDetailUiState.Error(
                        result.message ?: "Failed to load person details"
                    )
                }
                is Result.Loading -> { /* No-op */ }
            }
        }
    }
}
