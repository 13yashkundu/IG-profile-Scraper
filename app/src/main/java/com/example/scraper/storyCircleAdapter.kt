package com.example.scraper

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.scraper.databinding.ItemStoryCircleBinding

class storyCircleAdapter(
    val storyList: List<StoryItem>,
    private val onItemClick: (StoryItem) -> Unit
) : RecyclerView.Adapter<storyCircleAdapter.storyCircleViewHolder>() {

    class storyCircleViewHolder(val binding: ItemStoryCircleBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): storyCircleViewHolder {
        val binding = ItemStoryCircleBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return storyCircleViewHolder(binding)
    }

    override fun onBindViewHolder(holder: storyCircleViewHolder, position: Int) {
        val currentStory = storyList[position]
        val imageUrl = currentStory.thumbnailUrl?.ifBlank { currentStory.url } ?: currentStory.url ?: ""

        Glide.with(holder.itemView.context)
            .load(imageUrl)
            .placeholder(R.drawable.ic_spy_hat_glasses)
            .error(R.drawable.ic_spy_hat_glasses)
            .into(holder.binding.imgStoryCircle)

        holder.binding.tvStoryLabel.text = "Story ${position + 1}"

        holder.itemView.setOnClickListener {
            onItemClick(currentStory)
        }
    }

    override fun getItemCount(): Int = storyList.size
}