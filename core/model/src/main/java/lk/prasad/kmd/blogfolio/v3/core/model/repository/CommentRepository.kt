package lk.prasad.kmd.blogfolio.v3.core.model.repository

import kotlinx.coroutines.flow.Flow
import lk.prasad.kmd.blogfolio.v3.core.model.Comment
import lk.prasad.kmd.blogfolio.v3.core.model.CommentThread

interface CommentRepository {
    
    fun getCommentsForContent(contentSlug: String, contentType: String): Flow<List<Comment>>
    
    suspend fun addComment(contentSlug: String, contentType: String, authorName: String, authorEmail: String, body: String, parentId: String? = null): Result<Unit>
    
    suspend fun deleteComment(commentId: String): Result<Unit>
    
    fun getCommentThread(contentSlug: String, contentType: String): Flow<CommentThread?>
}
