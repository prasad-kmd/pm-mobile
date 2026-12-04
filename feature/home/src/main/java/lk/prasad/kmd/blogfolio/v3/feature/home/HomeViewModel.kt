package lk.prasad.kmd.blogfolio.v3.feature.home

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

sealed interface HomeUiState {
    data object Loading : HomeUiState
    data class Error(val message: String) : HomeUiState
    data class Success(
        val recentContent: List<ContentItem>,
        val isRefreshing: Boolean = false
    ) : HomeUiState
}

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val contentRepository: ContentRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<HomeUiState>(HomeUiState.Loading)
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        loadContent()
    }

    fun refresh() {
        viewModelScope.launch {
            // Show refreshing state
            val current = _uiState.value
            if (current is HomeUiState.Success) {
                _uiState.value = current.copy(isRefreshing = true)
            }

            // Fetch latest from all content types
            val recentItems = mutableListOf<ContentItem>()
            val types = listOf(
                ContentType.BLOG,
                ContentType.ARTICLES,
                ContentType.PROJECTS,
                ContentType.NEWS
            )

            for (type in types) {
                when (val result = contentRepository.refreshContent(type)) {
                    is Result.Success -> recentItems.addAll(result.data.take(3))
                    is Result.Error -> { /* skip failed types */ }
                    is Result.Loading -> { /* skip */ }
                }
            }

            // Sort by date descending
            recentItems.sortByDescending { it.date }

            _uiState.value = HomeUiState.Success(
                recentContent = recentItems.take(20),
                isRefreshing = false
            )
        }
    }

    private fun loadContent() {
        viewModelScope.launch {
            try {
                val recentItems = mutableListOf<ContentItem>()
                val types = listOf(
                    ContentType.BLOG,
                    ContentType.ARTICLES,
                    ContentType.PROJECTS,
                    ContentType.NEWS
                )

                for (type in types) {
                    val result = contentRepository.refreshContent(type)
                    if (result is Result.Success) {
                        recentItems.addAll(result.data.take(3))
                    }
                }

                recentItems.sortByDescending { it.date }

                _uiState.value = HomeUiState.Success(
                    recentContent = recentItems.take(20)
                )
            } catch (e: Exception) {
                _uiState.value = HomeUiState.Error(
                    message = e.localizedMessage ?: "Failed to load content"
                )
            }
        }
    }
}
