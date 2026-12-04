package lk.prasad.kmd.blogfolio.v3.feature.home.glossary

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

sealed interface GlossaryUiState {
    data object Loading : GlossaryUiState
    data class Error(val message: String) : GlossaryUiState
    data object Empty : GlossaryUiState
    data class Success(val groupedTerms: Map<Char, List<ContentItem>>) : GlossaryUiState
}

@HiltViewModel
class GlossaryViewModel @Inject constructor(
    private val contentRepository: ContentRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<GlossaryUiState>(GlossaryUiState.Loading)
    val uiState: StateFlow<GlossaryUiState> = _uiState.asStateFlow()

    init {
        loadGlossary()
    }

    fun refresh() {
        loadGlossary()
    }

    private fun loadGlossary() {
        viewModelScope.launch {
            _uiState.value = GlossaryUiState.Loading
            
            when (val result = contentRepository.refreshContent(ContentType.GLOSSARY)) {
                is Result.Success -> {
                    if (result.data.isEmpty()) {
                        _uiState.value = GlossaryUiState.Empty
                    } else {
                        // Group by first letter
                        val grouped = result.data
                            .groupBy { item ->
                                item.title.firstOrNull()?.uppercaseChar() ?: '?'
                            }
                            .toSortedMap()
                        
                        _uiState.value = GlossaryUiState.Success(grouped)
                    }
                }
                is Result.Error -> {
                    _uiState.value = GlossaryUiState.Error(
                        result.message ?: "Failed to load glossary"
                    )
                }
                is Result.Loading -> { /* skip */ }
            }
        }
    }
}
