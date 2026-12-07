package com.example.scraper

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.scraper.databinding.ItemStoryCircleBinding

class storyCircleAdapter(
    val storyData: StoryItems? = null,
    private val onItemClick: (storyData: StoryItems, position: Int) -> Unit // 👈 Passes StoryItems + Position!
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
        val currentStory = storyData?.items?.getOrNull(position) ?: return
        val imageUrl = currentStory.thumbnailUrl?.ifBlank { currentStory.url } ?: currentStory.url ?: ""

        Glide.with(holder.itemView.context)
            .load(imageUrl)
            .placeholder(R.drawable.ic_spy_hat_glasses)
            .error(R.drawable.ic_spy_hat_glasses)
            .into(holder.binding.imgStoryCircle)

        holder.binding.tvStoryLabel.text = currentStory.title ?: "Story ${position + 1}"

        holder.itemView.setOnClickListener {
            storyData?.let { data ->
                onItemClick(data, position) // 👈 Complete StoryItems + Clicked Position passed!
            }
        }
    }

    override fun getItemCount(): Int = storyData?.items?.size ?: 0
}