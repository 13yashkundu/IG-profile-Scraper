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

class storyDetail(val selectedStory: StoryItems? = null) : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.stories_screen, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        view.findViewById<View>(R.id.btn_close_story)?.setOnClickListener {
            if (parentFragmentManager.backStackEntryCount > 0) {
                parentFragmentManager.popBackStack()
            }
        }

        // 2. Owner Avatar & Username
        val owner = selectedStory?.owner
        val avatarView = view.findViewById<ImageView>(R.id.img_story_avatar)
        if (avatarView != null) {
            Glide.with(this)
                .load(owner?.avatarUrl)
                .placeholder(R.drawable.ic_spy_hat_glasses)
                .error(R.drawable.ic_spy_hat_glasses)
                .into(avatarView)
        }

        view.findViewById<TextView>(R.id.tv_story_username)?.text = owner?.username ?: ""

        // 3. Story Media Item & Time Ago Formatting
        val firstItem = selectedStory?.items?.firstOrNull()
        val timeAgoText = formatTimeAgo(firstItem?.takenAt)
        view.findViewById<TextView>(R.id.tv_story_time)?.text = timeAgoText

        // 4. Handle Media (Image vs Video)
        val mediaUrl = firstItem?.url ?: firstItem?.thumbnailUrl ?: ""
        val imageView = view.findViewById<ImageView>(R.id.story_image_view)
        val videoView = view.findViewById<VideoView>(R.id.story_video_view)

        if (firstItem?.type?.lowercase() == "video") {
            imageView?.visibility = View.GONE
            videoView?.visibility = View.VISIBLE
            if (mediaUrl.isNotEmpty()) {
                videoView?.setVideoURI(Uri.parse(mediaUrl))
                videoView?.setOnPreparedListener { mp ->
                    mp.isLooping = true
                    videoView.start()
                }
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

    /**
     * Converts milliseconds / seconds timestamp into human-readable "2h ago", "15m ago", "1d ago"
     */
    private fun formatTimeAgo(takenAt: Long?): String {
        if (takenAt == null || takenAt <= 0L) return ""

        // Handle seconds vs milliseconds timestamps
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