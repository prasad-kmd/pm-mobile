package lk.prasad.kmd.blogfolio.v3.feature.home.taxonomy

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

sealed interface TaxonomyUiState {
    data object Loading : TaxonomyUiState
    data class Error(val message: String) : TaxonomyUiState
    data object Empty : TaxonomyUiState
    data class Success(
        val categories: List<Pair<String, Int>>,
        val tags: List<Pair<String, Int>>,
        val selectedCategory: String? = null,
        val selectedTag: String? = null,
        val filteredContent: List<ContentItem> = emptyList()
    ) : TaxonomyUiState
}

@HiltViewModel
class TaxonomyViewModel @Inject constructor(
    private val contentRepository: ContentRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<TaxonomyUiState>(TaxonomyUiState.Loading)
    val uiState: StateFlow<TaxonomyUiState> = _uiState.asStateFlow()

    private var allContent: List<ContentItem> = emptyList()

    init {
        loadAllContent()
    }

    fun refresh() {
        loadAllContent()
    }

    fun selectCategory(category: String?) {
        val current = _uiState.value
        if (current is TaxonomyUiState.Success) {
            val filtered = if (category == null) {
                allContent
            } else {
                allContent.filter { it.categories.contains(category) }
            }
            _uiState.value = current.copy(
                selectedCategory = category,
                selectedTag = null,
                filteredContent = filtered
            )
        }
    }

    fun selectTag(tag: String?) {
        val current = _uiState.value
        if (current is TaxonomyUiState.Success) {
            val filtered = if (tag == null) {
                allContent
            } else {
                allContent.filter { it.tags.contains(tag) }
            }
            _uiState.value = current.copy(
                selectedTag = tag,
                selectedCategory = null,
                filteredContent = filtered
            )
        }
    }

    private fun loadAllContent() {
        viewModelScope.launch {
            _uiState.value = TaxonomyUiState.Loading

            val allItems = mutableListOf<ContentItem>()
            val types = listOf(
                ContentType.BLOG,
                ContentType.ARTICLES,
                ContentType.TUTORIALS,
                ContentType.PROJECTS
            )

            for (type in types) {
                when (val result = contentRepository.refreshContent(type)) {
                    is Result.Success -> allItems.addAll(result.data)
                    is Result.Error -> { /* skip */ }
                    is Result.Loading -> { /* skip */ }
                }
            }

            if (allItems.isEmpty()) {
                _uiState.value = TaxonomyUiState.Empty
                return@launch
            }

            allContent = allItems

            // Extract categories
            val categoryCounts = allItems
                .flatMap { it.categories }
                .groupingBy { it }
                .eachCount()
                .toList()
                .sortedByDescending { it.second }

            // Extract tags
            val tagCounts = allItems
                .flatMap { it.tags }
                .groupingBy { it }
                .eachCount()
                .toList()
                .sortedByDescending { it.second }

            _uiState.value = TaxonomyUiState.Success(
                categories = categoryCounts,
                tags = tagCounts,
                filteredContent = allItems
            )
        }
    }
}
