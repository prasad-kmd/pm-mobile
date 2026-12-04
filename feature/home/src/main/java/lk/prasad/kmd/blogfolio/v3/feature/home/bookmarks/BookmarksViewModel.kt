package lk.prasad.kmd.blogfolio.v3.feature.home.bookmarks

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import lk.prasad.kmd.blogfolio.v3.core.model.Bookmark
import lk.prasad.kmd.blogfolio.v3.core.model.repository.BookmarkRepository
import javax.inject.Inject

sealed interface BookmarksUiState {
    data object Loading : BookmarksUiState
    data class Empty(val message: String = "No bookmarks yet") : BookmarksUiState
    data class Success(val bookmarks: List<Bookmark>) : BookmarksUiState
    data class Error(val message: String) : BookmarksUiState
}

@HiltViewModel
class BookmarksViewModel @Inject constructor(
    private val bookmarkRepository: BookmarkRepository
) : ViewModel() {
    
    private val _uiState = MutableStateFlow<BookmarksUiState>(BookmarksUiState.Loading)
    val uiState: StateFlow<BookmarksUiState> = _uiState.asStateFlow()
    
    init {
        loadBookmarks()
    }
    
    fun loadBookmarks() {
        viewModelScope.launch {
            _uiState.value = BookmarksUiState.Loading
            
            bookmarkRepository.getAllBookmarks()
                .collect { bookmarks ->
                    if (bookmarks.isEmpty()) {
                        _uiState.value = BookmarksUiState.Empty()
                    } else {
                        _uiState.value = BookmarksUiState.Success(bookmarks)
                    }
                }
        }
    }
    
    fun removeBookmark(bookmarkId: String) {
        viewModelScope.launch {
            bookmarkRepository.removeBookmark(bookmarkId)
        }
    }
}
