package com.example.connectapp

import android.text.format.DateUtils
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView

class CommentAdapter(
    private val onCommentLongClick: (Comment) -> Unit
) : ListAdapter<Comment, CommentAdapter.VH>(Diff) {

    class VH(view: View) : RecyclerView.ViewHolder(view) {
        val tvAuthor: TextView = view.findViewById(R.id.tvAuthor)
        val tvTime: TextView = view.findViewById(R.id.tvTime)
        val tvText: TextView = view.findViewById(R.id.tvText)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH =
        VH(LayoutInflater.from(parent.context).inflate(R.layout.item_comment, parent, false))

    override fun onBindViewHolder(holder: VH, position: Int) {
        val comment = getItem(position)
        holder.itemView.setOnLongClickListener {
            onCommentLongClick(comment)
            true
        }
        holder.tvAuthor.text = comment.authorName
        holder.tvText.text = comment.text

        val millis = comment.createdAt?.toDate()?.time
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

    private object Diff : DiffUtil.ItemCallback<Comment>() {
        override fun areItemsTheSame(oldItem: Comment, newItem: Comment) = oldItem.id == newItem.id

        override fun areContentsTheSame(oldItem: Comment, newItem: Comment) = oldItem == newItem
    }
}
