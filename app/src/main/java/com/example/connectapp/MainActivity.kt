package com.example.connectapp

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.RecyclerView
import com.google.android.gms.tasks.Tasks
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import com.google.firebase.auth.FirebaseAuth

class MainActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private lateinit var feedAdapter: PostAdapter
    private val postRepository = PostRepository()
    private val commentRepository = CommentRepository()
    private val likeRequests = mutableSetOf<String>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        auth = FirebaseAuth.getInstance()

        // Not signed in? Send the user to the login screen.
        if (auth.currentUser == null) {
            goToLogin()
            return
        }

        enableEdgeToEdge()
        setContentView(R.layout.activity_home)
        applyInsets()

        feedAdapter = PostAdapter(
            { post -> confirmDelete(post) },
            { post -> toggleLike(post) },
            { post -> showComments(post) }
        )
        findViewById<RecyclerView>(R.id.feedList).adapter = feedAdapter
        loadFeed()

        supportFragmentManager.setFragmentResultListener(
            CommentsBottomSheet.REQUEST_COMMENT_COUNT,
            this
        ) { _, result ->
            loadCommentCount(result.getString(CommentsBottomSheet.ARG_POST_ID, ""))
        }

        // LOGOUT: sign out of Firebase, then go back to the login screen
        findViewById<ImageButton>(R.id.btnLogout).setOnClickListener {
            auth.signOut()
            Toast.makeText(this, "Signed out", Toast.LENGTH_SHORT).show()
            goToLogin()
        }

        findViewById<View>(R.id.fabNewPost).setOnClickListener {
            showNewPostDialog()
        }
    }

    private fun showNewPostDialog() {
        val view = layoutInflater.inflate(R.layout.dialog_new_post, null)
        val inputLayout = view.findViewById<TextInputLayout>(R.id.tilPostText)
        val input = view.findViewById<TextInputEditText>(R.id.etPostText)

        val dialog = MaterialAlertDialogBuilder(this)
            .setTitle("New post")
            .setView(view)
            .setPositiveButton("Post", null)
            .setNegativeButton("Cancel", null)
            .create()
        dialog.show()

        // Set after show() so a blank post keeps the dialog open
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
            val text = input.text.toString().trim()
            if (text.isEmpty()) {
                inputLayout.error = "Write something first"
                return@setOnClickListener
            }

            inputLayout.error = null
            val postButton = dialog.getButton(AlertDialog.BUTTON_POSITIVE)
            postButton.isEnabled = false
            postRepository.create(text)
                .addOnSuccessListener {
                    dialog.dismiss()
                    Toast.makeText(this, "Posted", Toast.LENGTH_SHORT).show()
                    loadFeed()
                }
                .addOnFailureListener { e ->
                    postButton.isEnabled = true
                    Log.w("MainActivity", "Could not post", e)
                    Toast.makeText(this, "Could not post", Toast.LENGTH_SHORT).show()
                }
        }
    }

    private fun confirmDelete(post: Post) {
        if (post.authorId != auth.currentUser?.uid) return

        if (post.id.isBlank()) {
            Toast.makeText(this, "Could not delete", Toast.LENGTH_SHORT).show()
            Log.w("MainActivity", "Post has no id")
            return
        }

        MaterialAlertDialogBuilder(this)
            .setTitle("Delete post?")
            .setMessage("This cannot be undone.")
            .setPositiveButton("Delete") { _, _ ->
                postRepository.delete(post.id)
                    .addOnSuccessListener {
                        Toast.makeText(this, "Deleted", Toast.LENGTH_SHORT).show()
                        loadFeed()
                    }
                    .addOnFailureListener { e ->
                        Log.w("MainActivity", "Could not delete", e)
                        Toast.makeText(this, "Could not delete", Toast.LENGTH_SHORT).show()
                    }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun showComments(post: Post) {
        if (post.id.isBlank()) return
        CommentsBottomSheet.newInstance(post.id)
            .show(supportFragmentManager, "comments")
    }

    private fun loadFeed() {
        val feedList = findViewById<RecyclerView>(R.id.feedList)
        val feedStatus = findViewById<TextView>(R.id.feedStatus)

        postRepository.latest()
            .addOnSuccessListener { posts ->
                feedAdapter.submitList(posts)
                posts.forEach {
                    loadLikeState(it.id)
                    loadCommentCount(it.id)
                }
                val isEmpty = posts.isEmpty()
                feedStatus.text = "No posts yet"
                feedStatus.visibility = if (isEmpty) View.VISIBLE else View.GONE
                feedList.visibility = if (isEmpty) View.GONE else View.VISIBLE
            }
            .addOnFailureListener { e ->
                Log.w("MainActivity", "Could not load posts", e)
                feedStatus.text = "Could not load posts"
                feedStatus.visibility = View.VISIBLE
                feedList.visibility = View.GONE
            }
    }

    private fun toggleLike(post: Post) {
        val postId = post.id
        val state = feedAdapter.likeState(postId) ?: return
        if (postId.isBlank() || postId in likeRequests) return

        likeRequests.add(postId)
        feedAdapter.setLikeState(postId, state.first + if (state.second) -1 else 1, !state.second)
        val request = if (state.second) {
            postRepository.unlike(postId)
        } else {
            postRepository.like(postId)
        }
        request
            .addOnSuccessListener { loadLikeState(postId) }
            .addOnFailureListener { e ->
                Log.w("MainActivity", "Could not update like", e)
                feedAdapter.setLikeState(postId, state.first, state.second)
                Toast.makeText(this, R.string.like_error, Toast.LENGTH_SHORT).show()
                loadLikeState(postId)
            }
    }

    private fun loadLikeState(postId: String) {
        if (postId.isBlank()) {
            likeRequests.remove(postId)
            return
        }
        val count = postRepository.likeCount(postId)
        val liked = postRepository.isLiked(postId)
        Tasks.whenAllSuccess<Any>(count, liked)
            .addOnSuccessListener { values ->
                feedAdapter.setLikeState(postId, values[0] as Long, values[1] as Boolean)
                likeRequests.remove(postId)
            }
            .addOnFailureListener { e ->
                Log.w("MainActivity", "Could not load like state", e)
                likeRequests.remove(postId)
            }
    }

    private fun loadCommentCount(postId: String) {
        if (postId.isBlank()) return
        commentRepository.commentCount(postId)
            .addOnSuccessListener { count -> feedAdapter.setCommentCount(postId, count) }
            .addOnFailureListener { e ->
                Log.w("MainActivity", "Could not load comment count", e)
            }
    }

    private fun goToLogin() {
        startActivity(Intent(this, LoginActivity::class.java))
        finish()
    }

    // Keeps the top bar, bottom nav and "+" button clear of the system bars
    private fun applyInsets() {
        val topBar = findViewById<View>(R.id.topBar)
        val bottomNav = findViewById<View>(R.id.bottomNav)
        val fab = findViewById<View>(R.id.fabNewPost)

        val topPadding = topBar.paddingTop
        val navHeight = bottomNav.layoutParams.height
        val fabBottomMargin = (fab.layoutParams as ViewGroup.MarginLayoutParams).bottomMargin

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.homeRoot)) { _, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())

            topBar.setPadding(topBar.paddingLeft, topPadding + bars.top, topBar.paddingRight, topBar.paddingBottom)

            bottomNav.layoutParams = bottomNav.layoutParams.apply { height = navHeight + bars.bottom }
            bottomNav.setPadding(0, 0, 0, bars.bottom)

            fab.layoutParams = (fab.layoutParams as ViewGroup.MarginLayoutParams).apply {
                bottomMargin = fabBottomMargin + bars.bottom
            }
            insets
        }
    }
}
