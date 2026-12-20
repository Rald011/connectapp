package com.example.connectapp

import com.google.android.gms.tasks.Task
import com.google.android.gms.tasks.Tasks
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.AggregateSource
import com.google.firebase.firestore.DocumentReference
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query

class CommentRepository {
    private val db = FirebaseFirestore.getInstance()
    private val posts = db.collection("posts")

    fun latest(postId: String, limit: Long = 50): Task<List<Comment>> =
        comments(postId).orderBy("createdAt", Query.Direction.DESCENDING)
            .limit(limit.coerceAtMost(50))
            .get()
            .continueWith { task ->
                task.result.documents.mapNotNull { it.toObject(Comment::class.java) }
            }

    fun create(postId: String, text: String): Task<DocumentReference> {
        val user = FirebaseAuth.getInstance().currentUser
            ?: return Tasks.forException(IllegalStateException("Not signed in"))

        val trimmed = text.trim()
        if (trimmed.isEmpty() || trimmed.length > 300) {
            return Tasks.forException(
                IllegalArgumentException("Comment text must be 1 to 300 characters")
            )
        }

        val rawName = user.displayName?.takeIf { it.isNotBlank() }
            ?: user.email?.substringBefore("@")?.takeIf { it.isNotBlank() }
            ?: "User"
        val authorName = rawName.trim().take(30)

        val comment = hashMapOf<String, Any>(
            "authorId" to user.uid,
            "authorName" to authorName,
            "text" to trimmed,
            "createdAt" to FieldValue.serverTimestamp()
        )
        return comments(postId).add(comment)
    }

    fun delete(postId: String, commentId: String): Task<Void> =
        comments(postId).document(commentId).delete()

    fun commentCount(postId: String): Task<Long> {
        if (FirebaseAuth.getInstance().currentUser == null) {
            return Tasks.forException(IllegalStateException("Not signed in"))
        }
        return comments(postId).limit(50).count().get(AggregateSource.SERVER)
            .continueWith { it.result.count }
    }

    private fun comments(postId: String) = posts.document(postId).collection("comments")
}
