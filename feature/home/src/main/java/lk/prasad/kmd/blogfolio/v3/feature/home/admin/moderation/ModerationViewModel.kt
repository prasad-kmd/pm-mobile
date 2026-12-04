package lk.prasad.kmd.blogfolio.v3.feature.home.admin.moderation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import lk.prasad.kmd.blogfolio.v3.core.common.Result
import lk.prasad.kmd.blogfolio.v3.core.model.Comment
import lk.prasad.kmd.blogfolio.v3.core.model.repository.AdminRepository
import javax.inject.Inject

sealed interface ModerationUiState {
    data object Loading : ModerationUiState
    data class Error(val message: String) : ModerationUiState
    data object Empty : ModerationUiState
    data class Success(val comments: List<Comment>) : ModerationUiState
}

@HiltViewModel
class ModerationViewModel @Inject constructor(
    private val adminRepository: AdminRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<ModerationUiState>(ModerationUiState.Loading)
    val uiState: StateFlow<ModerationUiState> = _uiState.asStateFlow()

    init {
        loadPendingComments()
    }

    fun refresh() = loadPendingComments()

    private fun loadPendingComments() {
        viewModelScope.launch {
            _uiState.value = ModerationUiState.Loading
            when (val result = adminRepository.getPendingComments()) {
                is Result.Success -> {
                    _uiState.value = if (result.data.isEmpty()) {
                        ModerationUiState.Empty
                    } else {
                        ModerationUiState.Success(result.data)
                    }
                }
                is Result.Error -> _uiState.value = ModerationUiState.Error(
                    result.message ?: "Failed to load comments"
                )
                is Result.Loading -> { /* ignore */ }
            }
        }
    }

    fun approveComment(commentId: String) {
        viewModelScope.launch {
            when (adminRepository.moderateComment(commentId, true)) {
                is Result.Success -> loadPendingComments()
                is Result.Error -> { /* show snackbar */ }
                is Result.Loading -> { /* ignore */ }
            }
        }
    }

    fun rejectComment(commentId: String) {
        viewModelScope.launch {
            when (adminRepository.moderateComment(commentId, false)) {
                is Result.Success -> loadPendingComments()
                is Result.Error -> { /* show snackbar */ }
                is Result.Loading -> { /* ignore */ }
            }
        }
    }
}
