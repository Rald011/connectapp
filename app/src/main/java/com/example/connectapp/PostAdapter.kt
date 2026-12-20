package com.example.connectapp

import android.text.format.DateUtils
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView

class PostAdapter(
    private val onPostLongClick: (Post) -> Unit,
    private val onLikeClick: (Post) -> Unit,
    private val onCommentClick: (Post) -> Unit
) : ListAdapter<Post, PostAdapter.VH>(Diff) {

    // postId to (count, liked)
    private val likeStates = HashMap<String, Pair<Long, Boolean>>()
    private val commentCounts = HashMap<String, Long>()

    class VH(view: View) : RecyclerView.ViewHolder(view) {
        val tvAuthor: TextView = view.findViewById(R.id.tvAuthor)
        val tvTime: TextView = view.findViewById(R.id.tvTime)
        val tvText: TextView = view.findViewById(R.id.tvText)
        val tvLike: TextView = view.findViewById(R.id.tvLike)
        val tvComment: TextView = view.findViewById(R.id.tvComment)
    }

    fun likeState(postId: String): Pair<Long, Boolean>? = likeStates[postId]

    fun setLikeState(postId: String, count: Long, liked: Boolean) {
        likeStates[postId] = count to liked
        val position = currentList.indexOfFirst { it.id == postId }
        if (position >= 0) notifyItemChanged(position)
    }

    fun setCommentCount(postId: String, count: Long) {
        commentCounts[postId] = count
        val position = currentList.indexOfFirst { it.id == postId }
        if (position >= 0) notifyItemChanged(position)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH =
        VH(LayoutInflater.from(parent.context).inflate(R.layout.item_post, parent, false))

    override fun onBindViewHolder(holder: VH, position: Int) {
        val post = getItem(position)
        holder.itemView.setOnLongClickListener {
            onPostLongClick(post)
            true
        }
        holder.tvAuthor.text = post.authorName
        holder.tvText.text = post.text

        val context = holder.itemView.context
        val state = likeStates[post.id]
        val liked = state?.second == true
        holder.tvLike.text = when {
            state == null -> context.getString(R.string.like)
            liked -> context.getString(R.string.liked_count, state.first)
            state.first > 0 -> context.getString(R.string.like_count, state.first)
            else -> context.getString(R.string.like)
        }
        holder.tvLike.setTextColor(
            context.getColor(if (liked) R.color.brand_green else R.color.text_secondary)
        )
        holder.tvLike.setOnClickListener { onLikeClick(post) }
        val commentCount = commentCounts[post.id]
        holder.tvComment.text = when {
            commentCount == null || commentCount == 0L -> "Comment"
            commentCount >= 50L -> "Comment (50+)"
            else -> "Comment ($commentCount)"
        }
        holder.tvComment.setOnClickListener { onCommentClick(post) }

        val millis = post.createdAt?.toDate()?.time
        holder.tvTime.text = if (millis == null) {
            "Just now"
        } else {
            DateUtils.getRelativeTimeSpanString(
                millis,
                System.currentTimeMillis(),
                DateUtils.MINUTE_IN_MILLIS
            )
        }
    }

    private object Diff : DiffUtil.ItemCallback<Post>() {
        override fun areItemsTheSame(oldItem: Post, newItem: Post) = oldItem.id == newItem.id

        override fun areContentsTheSame(oldItem: Post, newItem: Post) = oldItem == newItem
    }
}
