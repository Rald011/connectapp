package com.example.connectapp

import android.content.DialogInterface
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.widget.TextView
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.google.android.material.button.MaterialButton
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import com.google.firebase.auth.FirebaseAuth

class CommentsBottomSheet : BottomSheetDialogFragment() {

    private val repository = CommentRepository()
    private lateinit var adapter: CommentAdapter
    private lateinit var list: RecyclerView
    private lateinit var status: TextView
    private lateinit var inputLayout: TextInputLayout
    private lateinit var input: TextInputEditText
    private lateinit var sendButton: MaterialButton

    private val postId: String
        get() = requireArguments().getString(ARG_POST_ID, "")

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View = inflater.inflate(R.layout.sheet_comments, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        list = view.findViewById(R.id.commentsList)
        status = view.findViewById(R.id.commentsStatus)
        inputLayout = view.findViewById(R.id.tilComment)
        input = view.findViewById(R.id.etComment)
        sendButton = view.findViewById(R.id.btnSendComment)

        adapter = CommentAdapter { comment -> confirmDelete(comment) }
        list.adapter = adapter

        sendButton.setOnClickListener { sendComment() }
        loadComments()
    }

    override fun onStart() {
        super.onStart()
        dialog?.window?.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE)
    }

    override fun onDismiss(dialog: DialogInterface) {
        super.onDismiss(dialog)
        if (!isAdded) return
        parentFragmentManager.setFragmentResult(
            REQUEST_COMMENT_COUNT,
            Bundle().apply { putString(ARG_POST_ID, postId) }
        )
    }

    private fun loadComments() {
        if (postId.isBlank()) {
            showLoadError()
            return
        }
        repository.latest(postId)
            .addOnSuccessListener { comments ->
                if (!isAdded) return@addOnSuccessListener
                adapter.submitList(comments)
                val isEmpty = comments.isEmpty()
                status.text = "No comments yet"
                status.visibility = if (isEmpty) View.VISIBLE else View.GONE
                list.visibility = if (isEmpty) View.GONE else View.VISIBLE
            }
            .addOnFailureListener { e ->
                if (!isAdded) return@addOnFailureListener
                Log.w("CommentsBottomSheet", "Could not load comments", e)
                showLoadError()
            }
    }

    private fun showLoadError() {
        status.text = "Could not load comments"
        status.visibility = View.VISIBLE
        list.visibility = View.GONE
    }

    private fun sendComment() {
        val text = input.text.toString().trim()
        if (text.isEmpty()) {
            inputLayout.error = "Write something first"
            return
        }
        if (text.length > 300) {
            inputLayout.error = "Comment must be 1 to 300 characters"
            return
        }

        inputLayout.error = null
        sendButton.isEnabled = false
        repository.create(postId, text)
            .addOnSuccessListener {
                if (!isAdded) return@addOnSuccessListener
                sendButton.isEnabled = true
                input.text?.clear()
                loadComments()
            }
            .addOnFailureListener { e ->
                if (!isAdded) return@addOnFailureListener
                sendButton.isEnabled = true
                Log.w("CommentsBottomSheet", "Could not post comment", e)
                Toast.makeText(requireContext(), "Could not post comment", Toast.LENGTH_SHORT).show()
            }
    }

    private fun confirmDelete(comment: Comment) {
        if (comment.authorId != FirebaseAuth.getInstance().currentUser?.uid) return

        if (comment.id.isBlank()) {
            Toast.makeText(requireContext(), "Could not delete", Toast.LENGTH_SHORT).show()
            Log.w("CommentsBottomSheet", "Comment has no id")
            return
        }

        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Delete comment?")
            .setMessage("This cannot be undone.")
            .setPositiveButton("Delete") { _, _ ->
                repository.delete(postId, comment.id)
                    .addOnSuccessListener {
                        if (!isAdded) return@addOnSuccessListener
                        Toast.makeText(requireContext(), "Deleted", Toast.LENGTH_SHORT).show()
                        loadComments()
                    }
                    .addOnFailureListener { e ->
                        if (!isAdded) return@addOnFailureListener
                        Log.w("CommentsBottomSheet", "Could not delete comment", e)
                        Toast.makeText(requireContext(), "Could not delete", Toast.LENGTH_SHORT).show()
                    }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    companion object {
        const val ARG_POST_ID = "postId"
        const val REQUEST_COMMENT_COUNT = "comment_count_refresh"

        fun newInstance(postId: String): CommentsBottomSheet =
            CommentsBottomSheet().apply {
                arguments = Bundle().apply { putString(ARG_POST_ID, postId) }
            }
    }
}
