package com.example.scraper

import android.net.Uri
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.os.postDelayed
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.scraper.databinding.StoriesScreenBinding
import android.os.Handler
import android.os.Looper

class storyAdapter(val storyList: List<StoryItem>) :
    RecyclerView.Adapter<storyAdapter.storyViewHolder>() {

    // 1. Pass StoriesScreenBinding to ViewHolder
    class storyViewHolder(val binding: StoriesScreenBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): storyViewHolder {
        val binding = StoriesScreenBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return storyViewHolder(binding)
    }

    override fun onBindViewHolder(holder: storyViewHolder, position: Int) {
        val currentStory = storyList[position]

        // 1. Play Video in VideoView
        val videoUrl = currentStory.url ?: ""
        if (videoUrl.isNotEmpty()) {
            holder.binding.storyVideoView.setVideoURI(Uri.parse(videoUrl))
            holder.binding.storyVideoView.setOnPreparedListener { mp ->
                mp.isLooping = false
                holder.binding.storyVideoView.start()

                val handler = Handler(Looper.getMainLooper())
                val updateProgress = object : Runnable{
                    override fun run() {
                        val currentPos = holder.binding.storyVideoView.currentPosition
                        val totalDuration = holder.binding.storyVideoView.duration

                        if (totalDuration>0){
                            val progressPercent = (currentPos * 100) / totalDuration
                            holder.binding.storyProgress1.progress = progressPercent
                        }
                        if (holder.binding.storyVideoView.isPlaying){
                            handler.postDelayed(this,30)
                        }
                    }
                }
                handler.post(updateProgress)
            }
            holder.binding.storyVideoView.setOnCompletionListener {
                holder.binding.storyProgress1.progress = 100
            }
        }

        // 2. Load Avatar with Glide
        Glide.with(holder.itemView.context)
            .load(currentStory.thumbnailUrl)
            .placeholder(R.drawable.ic_spy_hat_glasses)
            .error(R.drawable.ic_spy_hat_glasses)
            .into(holder.binding.imgStoryAvatar)

        holder.binding.storyProgress1.progress
    }

    override fun getItemCount(): Int {
        return storyList.size
    }
}