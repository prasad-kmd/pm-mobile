package lk.prasad.kmd.blogfolio.v3.feature.home.content

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import lk.prasad.kmd.blogfolio.v3.core.common.Result
import lk.prasad.kmd.blogfolio.v3.core.model.ContentItem
import lk.prasad.kmd.blogfolio.v3.core.model.ContentType
import lk.prasad.kmd.blogfolio.v3.core.model.repository.ContentRepository
import javax.inject.Inject

sealed interface ContentListUiState {
    data object Loading : ContentListUiState
    data class Error(val message: String) : ContentListUiState
    data class Success(
        val items: List<ContentItem>,
        val isRefreshing: Boolean = false
    ) : ContentListUiState
}

@HiltViewModel
class ContentListViewModel @Inject constructor(
    private val contentRepository: ContentRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<ContentListUiState>(ContentListUiState.Loading)
    val uiState: StateFlow<ContentListUiState> = _uiState.asStateFlow()

    fun loadContent(type: ContentType) {
        viewModelScope.launch {
            _uiState.value = ContentListUiState.Loading
            when (val result = contentRepository.refreshContent(type)) {
                is Result.Success -> {
                    _uiState.value = ContentListUiState.Success(result.data)
                }
                is Result.Error -> {
                    _uiState.value = ContentListUiState.Error(
                        result.message ?: "Failed to load content"
                    )
                }
                is Result.Loading -> { /* skip */ }
            }
        }
    }

    fun refresh(type: ContentType) {
        viewModelScope.launch {
            val current = _uiState.value
            if (current is ContentListUiState.Success) {
                _uiState.value = current.copy(isRefreshing = true)
            }

            when (val result = contentRepository.refreshContent(type)) {
                is Result.Success -> {
                    _uiState.value = ContentListUiState.Success(
                        items = result.data,
                        isRefreshing = false
                    )
                }
                is Result.Error -> {
                    _uiState.value = ContentListUiState.Error(
                        message = result.message ?: "Failed to refresh"
                    )
                }
                is Result.Loading -> { /* skip */ }
            }
        }
    }
}
