package com.example.scraper

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.scraper.databinding.ItemPostBinding

class postsAdapter(val postsList: List<items>, private val onItemClick : (items) -> Unit) :
    RecyclerView.Adapter<postsAdapter.postViewHolder>() {

    class postViewHolder(val view: ItemPostBinding) : RecyclerView.ViewHolder(view.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): postViewHolder {
        val view = ItemPostBinding.inflate(
            LayoutInflater.from(parent.context),
            parent, false
        )
        return postViewHolder(view)
    }

    override fun onBindViewHolder(holder: postViewHolder, position: Int) {
        val currentItem = postsList[position]
        val firstMedia = currentItem.media?.firstOrNull()
        val mediaItems = currentItem
        val thumbnailUrl = firstMedia?.thumbnailUrl ?: firstMedia?.url ?: ""

        holder.itemView.setOnClickListener {
            onItemClick(currentItem)
        }

        Glide.with(holder.itemView.context)
            .load(thumbnailUrl)
            .placeholder(R.drawable.ic_spy_hat_glasses)
            .error(R.drawable.ic_spy_hat_glasses)
            .into(holder.view.imgPostGridThumbnail)

        val likes = mediaItems?.likeCount
        holder.view.tvPostLikes.text = if (likes != null && likes > 0) formatCount(likes) else " "

        holder.view.imgPostTypeBadge.apply {
            when (currentItem.type?.lowercase()) {
                "video" -> {
                    visibility = View.VISIBLE
                    setImageResource(R.drawable.ic_play)
                }
                "image", "carousel" -> {
                    visibility = View.VISIBLE
                    setImageResource(R.drawable.ic_carousel)
                }
                else -> {
                    visibility = View.GONE
                }
            }
        }
    }

    override fun getItemCount(): Int = postsList.size

    private fun formatCount(count: Int?): String {
        if (count == null || count <= 0) return "0"
        return when {
            count >= 1_000_000_000 -> String.format(java.util.Locale.US, "%.1fB", count / 1_000_000_000.0).replace(".0B", "B")
            count >= 1_000_000 -> String.format(java.util.Locale.US, "%.1fM", count / 1_000_000.0).replace(".0M", "M")
            count >= 1_000 -> String.format(java.util.Locale.US, "%.1fK", count / 1000.0).replace(".0K", "K")
            else -> count.toString()
        }
    }
}