package com.example.connectapp

import com.google.android.gms.tasks.Task
import com.google.android.gms.tasks.Tasks
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.AggregateSource
import com.google.firebase.firestore.DocumentReference
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query

class PostRepository {
    private val db = FirebaseFirestore.getInstance()
    private val posts = db.collection("posts")

    fun latest(limit: Long = 50): Task<List<Post>> =
        posts.orderBy("createdAt", Query.Direction.DESCENDING)
            .limit(limit.coerceAtMost(50))
            .get()
            .continueWith { task ->
                task.result.documents.mapNotNull { it.toObject(Post::class.java) }
            }

    fun create(text: String): Task<DocumentReference> {
        val user = FirebaseAuth.getInstance().currentUser
            ?: return Tasks.forException(IllegalStateException("Not signed in"))

        val trimmed = text.trim()
        if (trimmed.isEmpty() || trimmed.length > 500) {
            return Tasks.forException(
                IllegalArgumentException("Post text must be 1 to 500 characters")
            )
        }

        val rawName = user.displayName?.takeIf { it.isNotBlank() }
            ?: user.email?.substringBefore("@")?.takeIf { it.isNotBlank() }
            ?: "User"
        val authorName = rawName.trim().take(30)

        val post = hashMapOf<String, Any>(
            "authorId" to user.uid,
            "authorName" to authorName,
            "text" to trimmed,
            "createdAt" to FieldValue.serverTimestamp()
        )
        return posts.add(post)
    }

    fun delete(postId: String): Task<Void> =
        posts.document(postId).delete()

    fun like(postId: String): Task<Void> {
        val uid = FirebaseAuth.getInstance().currentUser?.uid
            ?: return Tasks.forException(IllegalStateException("Not signed in"))
        return likes(postId).document(uid)
            .set(mapOf("createdAt" to FieldValue.serverTimestamp()))
    }

    fun unlike(postId: String): Task<Void> {
        val uid = FirebaseAuth.getInstance().currentUser?.uid
            ?: return Tasks.forException(IllegalStateException("Not signed in"))
        return likes(postId).document(uid).delete()
    }

    fun likeCount(postId: String): Task<Long> {
        if (FirebaseAuth.getInstance().currentUser == null) {
            return Tasks.forException(IllegalStateException("Not signed in"))
        }
        return likes(postId).count(AggregateSource.SERVER).get()
            .continueWith { it.result.count }
    }

    fun isLiked(postId: String): Task<Boolean> {
        val uid = FirebaseAuth.getInstance().currentUser?.uid
            ?: return Tasks.forException(IllegalStateException("Not signed in"))
        return likes(postId).document(uid).get()
            .continueWith { it.result.exists() }
    }

    private fun likes(postId: String) = posts.document(postId).collection("likes")
}
