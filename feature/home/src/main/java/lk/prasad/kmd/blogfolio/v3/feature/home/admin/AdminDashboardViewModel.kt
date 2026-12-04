package lk.prasad.kmd.blogfolio.v3.feature.home.admin

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import lk.prasad.kmd.blogfolio.v3.core.auth.AdminAuthStateHolder
import lk.prasad.kmd.blogfolio.v3.core.common.Result
import lk.prasad.kmd.blogfolio.v3.core.model.repository.AdminRepository
import javax.inject.Inject

data class AdminDashboardUiState(
    val username: String = "",
    val pendingComments: Int = 0,
    val isLoading: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class AdminDashboardViewModel @Inject constructor(
    private val adminRepository: AdminRepository,
    private val authStateHolder: AdminAuthStateHolder
) : ViewModel() {

    private val _uiState = MutableStateFlow(AdminDashboardUiState())
    val uiState: StateFlow<AdminDashboardUiState> = _uiState.asStateFlow()

    init {
        loadDashboardData()
    }

    private fun loadDashboardData() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)

            // Get current session
            val session = authStateHolder.currentSession()
            if (session != null) {
                _uiState.value = _uiState.value.copy(username = session.username)
            }

            // Load pending comments count
            when (val result = adminRepository.getPendingComments()) {
                is Result.Success -> {
                    _uiState.value = _uiState.value.copy(
                        pendingComments = result.data.size,
                        isLoading = false
                    )
                }
                is Result.Error -> {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = result.message
                    )
                }
                is Result.Loading -> { /* ignore */ }
            }
        }
    }

    fun logout() {
        viewModelScope.launch {
            adminRepository.logout()
            authStateHolder.onLogout()
        }
    }
}
