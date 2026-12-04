package lk.prasad.kmd.blogfolio.v3.feature.home.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import lk.prasad.kmd.blogfolio.v3.core.common.Result
import lk.prasad.kmd.blogfolio.v3.core.model.ContentItem
import lk.prasad.kmd.blogfolio.v3.core.model.repository.ContentRepository
import javax.inject.Inject

sealed interface SearchUiState {
    data object Idle : SearchUiState
    data object Loading : SearchUiState
    data class Empty(val query: String) : SearchUiState
    data class Success(val results: List<ContentItem>) : SearchUiState
}

@OptIn(FlowPreview::class)
@HiltViewModel
class SearchViewModel @Inject constructor(
    private val contentRepository: ContentRepository
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _uiState = MutableStateFlow<SearchUiState>(SearchUiState.Idle)
    val uiState: StateFlow<SearchUiState> = _uiState.asStateFlow()

    init {
        // Debounce search queries
        _searchQuery
            .debounce(300L)
            .onEach { query ->
                if (query.isNotBlank()) {
                    performSearch(query)
                } else {
                    _uiState.value = SearchUiState.Idle
                }
            }
            .launchIn(viewModelScope)
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun search() {
        val query = _searchQuery.value
        if (query.isNotBlank()) {
            viewModelScope.launch {
                performSearch(query)
            }
        }
    }

    private suspend fun performSearch(query: String) {
        _uiState.value = SearchUiState.Loading
        
        when (val result = contentRepository.searchContent(query)) {
            is Result.Success -> {
                _uiState.value = if (result.data.isEmpty()) {
                    SearchUiState.Empty(query)
                } else {
                    SearchUiState.Success(result.data)
                }
            }
            is Result.Error -> {
                _uiState.value = SearchUiState.Empty(query)
            }
            is Result.Loading -> { /* skip */ }
        }
    }
}
