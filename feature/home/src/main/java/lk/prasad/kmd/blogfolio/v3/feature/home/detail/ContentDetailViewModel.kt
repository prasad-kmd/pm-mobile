package lk.prasad.kmd.blogfolio.v3.feature.home.detail

import androidx.lifecycle.SavedStateHandle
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
import lk.prasad.kmd.blogfolio.v3.core.model.NotionBlock
import lk.prasad.kmd.blogfolio.v3.core.model.repository.ContentRepository
import javax.inject.Inject

sealed interface ContentDetailUiState {
    data object Loading : ContentDetailUiState
    data class Error(val message: String) : ContentDetailUiState
    data class Success(
        val item: ContentItem,
        val blocks: List<NotionBlock>
    ) : ContentDetailUiState
}

@HiltViewModel
class ContentDetailViewModel @Inject constructor(
    private val contentRepository: ContentRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<ContentDetailUiState>(ContentDetailUiState.Loading)
    val uiState: StateFlow<ContentDetailUiState> = _uiState.asStateFlow()

    fun loadContent(slug: String, contentType: ContentType) {
        viewModelScope.launch {
            _uiState.value = ContentDetailUiState.Loading
            
            when (val result = contentRepository.getContentBySlug(slug, contentType)) {
                is Result.Success -> {
                    _uiState.value = ContentDetailUiState.Success(
                        item = result.data,
                        blocks = emptyList() // TODO: Fetch blocks from API
                    )
                }
                is Result.Error -> {
                    _uiState.value = ContentDetailUiState.Error(
                        result.message ?: "Failed to load content"
                    )
                }
                is Result.Loading -> { /* skip */ }
            }
        }
    }
}
