package lk.prasad.kmd.blogfolio.v3.feature.home.admin.insights

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import lk.prasad.kmd.blogfolio.v3.core.common.Result
import lk.prasad.kmd.blogfolio.v3.core.model.ContentInsight
import lk.prasad.kmd.blogfolio.v3.core.model.repository.AdminRepository
import javax.inject.Inject

sealed interface InsightsAdminUiState {
    data object Loading : InsightsAdminUiState
    data class Error(val message: String) : InsightsAdminUiState
    data class Success(
        val insights: List<ContentInsight>,
        val totalViews: Int,
        val totalVisitors: Int
    ) : InsightsAdminUiState
}

@HiltViewModel
class InsightsAdminViewModel @Inject constructor(
    private val adminRepository: AdminRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<InsightsAdminUiState>(InsightsAdminUiState.Loading)
    val uiState: StateFlow<InsightsAdminUiState> = _uiState.asStateFlow()

    init {
        loadInsights()
    }

    fun refresh() = loadInsights()

    private fun loadInsights() {
        viewModelScope.launch {
            _uiState.value = InsightsAdminUiState.Loading
            when (val result = adminRepository.getInsights()) {
                is Result.Success -> {
                    _uiState.value = InsightsAdminUiState.Success(
                        insights = result.data,
                        totalViews = result.data.sumOf { it.viewCount },
                        totalVisitors = result.data.sumOf { it.uniqueVisitors }
                    )
                }
                is Result.Error -> _uiState.value = InsightsAdminUiState.Error(
                    result.message ?: "Failed to load insights"
                )
                is Result.Loading -> { /* ignore */ }
            }
        }
    }
}
