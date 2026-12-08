package com.example.scraper

import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import android.widget.VideoView
import androidx.fragment.app.Fragment
import com.bumptech.glide.Glide

class storyDetail(val selectedStory: StoryItems? = null, val initialPosition: Int = 0) : Fragment() {

    private var storyList: List<StoryItem> = emptyList()
    private var currentIndex: Int = initialPosition // Abhi konsi story play ho rahi hai (0, 1, 2...)

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.stories_screen, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        storyList = selectedStory?.items ?: emptyList()

        val owner = selectedStory?.owner
        view.findViewById<TextView>(R.id.tv_story_username)?.text = owner?.username ?: ""

        val avatarView = view.findViewById<ImageView>(R.id.img_story_avatar)
        if (avatarView != null) {
            Glide.with(this)
                .load(owner?.avatarUrl)
                .placeholder(R.drawable.ic_spy_hat_glasses)
                .error(R.drawable.ic_spy_hat_glasses)
                .into(avatarView)
        }

        // Close 'X' Button
        view.findViewById<View>(R.id.btn_close_story)?.setOnClickListener {
            if (parentFragmentManager.backStackEntryCount > 0) {
                parentFragmentManager.popBackStack()
            }
        }

        if (storyList.isNotEmpty()) {
            displayStoryAtIndex(currentIndex, view)
        }

        // 5. Next / Previous Tap Gesture Handler (Complete List Cycle)
        view.setOnClickListener {
            if (currentIndex < storyList.size - 1) {
                currentIndex++
                displayStoryAtIndex(currentIndex, view)
            } else {
                parentFragmentManager.popBackStack()
            }
        }
    }

    /**
     * Display specific index's stori from the complete list
     */
    private fun displayStoryAtIndex(index: Int, view: View) {
        if (index !in storyList.indices) return

        val currentItem = storyList[index]

        // Timestamp Set Karein
        val timeAgoText = formatTimeAgo(currentItem.takenAt)
        view.findViewById<TextView>(R.id.tv_story_time)?.text = timeAgoText

        // Media Load Karein (Image vs Video)
        val mediaUrl = currentItem.url?.takeIf { it.isNotBlank() }
            ?: currentItem.versions?.firstOrNull { !it.url.isNullOrBlank() }?.url
            ?: currentItem.thumbnailUrl?.takeIf { it.isNotBlank() }
            ?: ""
        val imageView = view.findViewById<ImageView>(R.id.story_image_view)
        val videoView = view.findViewById<VideoView>(R.id.story_video_view)

        val isVideo = currentItem.type?.lowercase() == "video" ||
            (currentItem.duration ?: 0.0) > 0.0

        videoView?.stopPlayback()

        if (isVideo && mediaUrl.isNotEmpty()) {
            imageView?.visibility = View.GONE
            videoView?.visibility = View.VISIBLE
            videoView?.setOnErrorListener { _, _, _ ->
                videoView.visibility = View.GONE
                imageView?.visibility = View.VISIBLE
                val fallbackThumb = currentItem.thumbnailUrl?.takeIf { it.isNotBlank() }
                if (imageView != null && fallbackThumb != null) {
                    Glide.with(this)
                        .load(fallbackThumb)
                        .placeholder(R.drawable.ic_spy_hat_glasses)
                        .error(R.drawable.ic_spy_hat_glasses)
                        .into(imageView)
                }
                true
            }
            videoView?.setVideoURI(Uri.parse(mediaUrl))
            videoView?.setOnPreparedListener { mp ->
                mp.isLooping = false
                videoView.start()
            }
        } else {
            videoView?.visibility = View.GONE
            imageView?.visibility = View.VISIBLE
            if (imageView != null && mediaUrl.isNotEmpty()) {
                Glide.with(this)
                    .load(mediaUrl)
                    .placeholder(R.drawable.ic_spy_hat_glasses)
                    .error(R.drawable.ic_spy_hat_glasses)
                    .into(imageView)
            }
        }
    }

    override fun onDestroyView() {
        view?.findViewById<VideoView>(R.id.story_video_view)?.stopPlayback()
        super.onDestroyView()
    }

    private fun formatTimeAgo(takenAt: Long?): String {
        if (takenAt == null || takenAt <= 0L) return ""
        val timestampMs = if (takenAt < 10_000_000_000L) takenAt * 1000L else takenAt
        val diffMs = System.currentTimeMillis() - timestampMs
        if (diffMs < 0) return "Just now"

        val minutes = diffMs / (1000 * 60)
        val hours = minutes / 60
        val days = hours / 24

        return when {
            days > 0 -> "${days}d ago"
            hours > 0 -> "${hours}h ago"
            minutes > 0 -> "${minutes}m ago"
            else -> "Just now"
        }
    }
}