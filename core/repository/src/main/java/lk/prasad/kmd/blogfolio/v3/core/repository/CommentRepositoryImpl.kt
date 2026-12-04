package lk.prasad.kmd.blogfolio.v3.core.repository

import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.suspendCancellableCoroutine
import lk.prasad.kmd.blogfolio.v3.core.model.Comment
import lk.prasad.kmd.blogfolio.v3.core.model.CommentThread
import lk.prasad.kmd.blogfolio.v3.core.model.repository.CommentRepository
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.resume

@Singleton
class CommentRepositoryImpl @Inject constructor(
    private val firebaseDatabase: FirebaseDatabase
) : CommentRepository {
    
    private val commentsRef: DatabaseReference
        get() = firebaseDatabase.getReference("comments")
    
    override fun getCommentsForContent(contentSlug: String, contentType: String): Flow<List<Comment>> = callbackFlow {
        val ref = commentsRef.child(contentType).child(contentSlug)
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val comments = snapshot.children.mapNotNull { child ->
                    child.getValue(Comment::class.java)
                }.sortedByDescending { it.createdAt }
                trySend(comments)
            }
            
            override fun onCancelled(error: DatabaseError) {
                close(error.toException())
            }
        }
        
        ref.addValueEventListener(listener)
        awaitClose { ref.removeEventListener(listener) }
    }
    
    override suspend fun addComment(
        contentSlug: String,
        contentType: String,
        authorName: String,
        authorEmail: String,
        body: String,
        parentId: String?
    ): Result<Unit> = suspendCancellableCoroutine { continuation ->
        val ref = commentsRef.child(contentType).child(contentSlug).push()
        val commentId = ref.key ?: run {
            continuation.resume(Result.failure(Exception("Failed to generate comment ID")))
            return@suspendCancellableCoroutine
        }
        
        val comment = Comment(
            id = commentId,
            contentSlug = contentSlug,
            contentType = contentType,
            authorName = authorName,
            authorEmail = authorEmail,
            body = body,
            parentId = parentId,
            createdAt = System.currentTimeMillis()
        )
        
        ref.setValue(comment).addOnSuccessListener {
            continuation.resume(Result.success(Unit))
        }.addOnFailureListener { error ->
            continuation.resume(Result.failure(error))
        }
    }
    
    override suspend fun deleteComment(commentId: String): Result<Unit> = suspendCancellableCoroutine { continuation ->
        // Note: This is a simplified implementation. In production, you'd need to search across all content types
        // or maintain a separate index of comment IDs to their locations
        commentsRef.addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                for (contentTypeSnapshot in snapshot.children) {
                    for (contentSlugSnapshot in contentTypeSnapshot.children) {
                        val commentRef = contentSlugSnapshot.child(commentId)
                        if (commentRef.exists()) {
                            commentsRef.child(contentTypeSnapshot.key!!)
                                .child(contentSlugSnapshot.key!!)
                                .child(commentId)
                                .removeValue()
                                .addOnSuccessListener { continuation.resume(Result.success(Unit)) }
                                .addOnFailureListener { error -> continuation.resume(Result.failure(error)) }
                            return
                        }
                    }
                }
                continuation.resume(Result.failure(Exception("Comment not found")))
            }
            
            override fun onCancelled(error: DatabaseError) {
                continuation.resume(Result.failure(error.toException()))
            }
        })
    }
    
    override fun getCommentThread(contentSlug: String, contentType: String): Flow<CommentThread?> = callbackFlow {
        val ref = commentsRef.child(contentType).child(contentSlug)
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val comments = snapshot.children.mapNotNull { it.getValue(Comment::class.java) }
                if (comments.isEmpty()) {
                    trySend(null)
                } else {
                    val thread = CommentThread(
                        contentSlug = contentSlug,
                        contentType = contentType,
                        comments = comments,
                        totalCount = comments.size
                    )
                    trySend(thread)
                }
            }
            
            override fun onCancelled(error: DatabaseError) {
                close(error.toException())
            }
        }
        
        ref.addValueEventListener(listener)
        awaitClose { ref.removeEventListener(listener) }
    }
}
