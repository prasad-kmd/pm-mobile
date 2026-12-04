package lk.prasad.kmd.blogfolio.v3.feature.home.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import lk.prasad.kmd.blogfolio.v3.core.common.Result
import lk.prasad.kmd.blogfolio.v3.core.model.AdminSession
import lk.prasad.kmd.blogfolio.v3.core.model.repository.AdminRepository
import javax.inject.Inject

sealed interface AdminAuthUiState {
    data object Idle : AdminAuthUiState
    data object Loading : AdminAuthUiState
    data class TotpRequired(val challengeToken: String) : AdminAuthUiState
    data object TotpVerifying : AdminAuthUiState
    data class Success(val session: AdminSession) : AdminAuthUiState
    data class Error(
        val message: String,
        val requiresTotp: Boolean = false,
        val challengeToken: String? = null
    ) : AdminAuthUiState
}

@HiltViewModel
class AdminAuthViewModel @Inject constructor(
    private val adminRepository: AdminRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<AdminAuthUiState>(AdminAuthUiState.Idle)
    val uiState: StateFlow<AdminAuthUiState> = _uiState.asStateFlow()

    fun login(username: String, password: String) {
        viewModelScope.launch {
            _uiState.value = AdminAuthUiState.Loading

            when (val result = adminRepository.login(username, password)) {
                is Result.Success -> {
                    _uiState.value = AdminAuthUiState.Success(result.data)
                }
                is Result.Error -> {
                    // Check if we need TOTP
                    val errorMessage = result.message ?: "Login failed"
                    if (errorMessage.contains("totp", ignoreCase = true) ||
                        errorMessage.contains("challenge", ignoreCase = true)) {
                        // Extract challenge token if available
                        // For now, we'll just show an error
                        _uiState.value = AdminAuthUiState.Error(
                            message = "Two-factor authentication required",
                            requiresTotp = false,
                            challengeToken = null
                        )
                    } else {
                        _uiState.value = AdminAuthUiState.Error(message = errorMessage)
                    }
                }
                is Result.Loading -> { /* ignore */ }
            }
        }
    }

    fun verifyTotp(challengeToken: String, code: String) {
        viewModelScope.launch {
            _uiState.value = AdminAuthUiState.TotpVerifying

            when (val result = adminRepository.verifyTotp(challengeToken, code)) {
                is Result.Success -> {
                    _uiState.value = AdminAuthUiState.Success(result.data)
                }
                is Result.Error -> {
                    _uiState.value = AdminAuthUiState.Error(
                        message = result.message ?: "Verification failed",
                        requiresTotp = true,
                        challengeToken = challengeToken
                    )
                }
                is Result.Loading -> { /* ignore */ }
            }
        }
    }
}
