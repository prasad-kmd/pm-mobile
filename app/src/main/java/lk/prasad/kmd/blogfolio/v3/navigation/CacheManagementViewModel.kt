package lk.prasad.kmd.blogfolio.v3.navigation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import lk.prasad.kmd.blogfolio.v3.core.common.Result
import lk.prasad.kmd.blogfolio.v3.core.model.repository.AdminRepository
import javax.inject.Inject

sealed interface CacheManagementUiState {
    data object Idle : CacheManagementUiState
    data object Purging : CacheManagementUiState
    data object Success : CacheManagementUiState
    data class Error(val message: String) : CacheManagementUiState
}

@HiltViewModel
class CacheManagementViewModel @Inject constructor(
    private val adminRepository: AdminRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<CacheManagementUiState>(CacheManagementUiState.Idle)
    val uiState: StateFlow<CacheManagementUiState> = _uiState.asStateFlow()

    fun purgeCache() {
        viewModelScope.launch {
            _uiState.value = CacheManagementUiState.Purging
            when (val result = adminRepository.purgeCache()) {
                is Result.Success -> _uiState.value = CacheManagementUiState.Success
                is Result.Error -> _uiState.value = CacheManagementUiState.Error(
                    result.message ?: "Failed to purge cache"
                )
                is Result.Loading -> { /* ignore */ }
            }
        }
    }
}
