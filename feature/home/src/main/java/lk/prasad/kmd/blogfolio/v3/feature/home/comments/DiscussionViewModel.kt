package lk.prasad.kmd.blogfolio.v3.feature.home.comments

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import lk.prasad.kmd.blogfolio.v3.core.model.Comment
import lk.prasad.kmd.blogfolio.v3.core.model.repository.CommentRepository
import javax.inject.Inject

sealed interface DiscussionUiState {
    data object Loading : DiscussionUiState
    data class Empty(val contentSlug: String) : DiscussionUiState
    data class Success(val contentSlug: String, val comments: List<Comment>) : DiscussionUiState
    data class Error(val message: String) : DiscussionUiState
}

@HiltViewModel
class DiscussionViewModel @Inject constructor(
    private val commentRepository: CommentRepository
) : ViewModel() {
    
    private val _uiState = MutableStateFlow<DiscussionUiState>(DiscussionUiState.Loading)
    val uiState: StateFlow<DiscussionUiState> = _uiState.asStateFlow()
    
    private var currentContentSlug: String = ""
    private var currentContentType: String = ""
    
    fun loadComments(contentSlug: String, contentType: String) {
        currentContentSlug = contentSlug
        currentContentType = contentType
        
        viewModelScope.launch {
            _uiState.value = DiscussionUiState.Loading
            
            commentRepository.getCommentsForContent(contentSlug, contentType)
                .collect { comments ->
                    if (comments.isEmpty()) {
                        _uiState.value = DiscussionUiState.Empty(contentSlug)
                    } else {
                        _uiState.value = DiscussionUiState.Success(contentSlug, comments)
                    }
                }
        }
    }
    
    fun postComment(authorName: String, authorEmail: String, body: String) {
        viewModelScope.launch {
            val result = commentRepository.addComment(
                contentSlug = currentContentSlug,
                contentType = currentContentType,
                authorName = authorName,
                authorEmail = authorEmail,
                body = body
            )
            
            result.onFailure { error ->
                _uiState.value = DiscussionUiState.Error(error.message ?: "Failed to post comment")
            }
            // On success, the Flow will automatically update the UI
        }
    }
}
