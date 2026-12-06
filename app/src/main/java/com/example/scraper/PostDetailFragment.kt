package com.example.scraper

import android.media.AudioAttributes
import android.media.MediaPlayer
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import com.bumptech.glide.Glide

class PostDetailFragment(val selectedPost: items? = null) : Fragment() {

    private val viewModel: Home_ViewModel by activityViewModels()
    private var mediaPlayer: MediaPlayer? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_post_detail, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // 1. Back Button Click Listener
        view.findViewById<ImageView>(R.id.btn_back)?.setOnClickListener {
            if (parentFragmentManager.backStackEntryCount > 0) {
                parentFragmentManager.popBackStack()
            }
        }

        // 2. Profile Avatar & Username
        val profileInfo = viewModel.uiState.value.profileInfo
        val usernameText = profileInfo?.username ?: viewModel.activeUser
        view.findViewById<TextView>(R.id.username)?.text = usernameText

        val avatarView = view.findViewById<ImageView>(R.id.avatar)
        if (avatarView != null) {
            Glide.with(this)
                .load(profileInfo?.avatarUrl)
                .placeholder(R.drawable.ic_spy_hat_glasses)
                .error(R.drawable.ic_spy_hat_glasses)
                .into(avatarView)
        }

        // 3. Post Image & Video/Audio Setup

        val firstMedia = selectedPost?.media?.firstOrNull()
        val mediaItems = selectedPost
        val isVideo = selectedPost?.type?.lowercase() == "video" || firstMedia?.hasAudio == true

        val postUrl = if (isVideo) {
            firstMedia?.thumbnailUrl?.ifBlank { firstMedia.url } ?: ""
        } else {
            firstMedia?.url?.ifBlank { firstMedia.thumbnailUrl } ?: firstMedia?.thumbnailUrl ?: ""
        }

        val audioUrl = firstMedia?.audio?.url?.ifBlank { firstMedia.url } ?: firstMedia?.url ?: ""

        android.util.Log.d("POST_DETAIL", "type=${selectedPost?.type}, postUrl=$postUrl")

        val postImage = view.findViewById<ImageView>(R.id.post_image)
        if (postImage != null) {
            Glide.with(this)
                .load(postUrl)
                .placeholder(R.drawable.ic_spy_hat_glasses)
                .error(R.drawable.ic_spy_hat_glasses)
                .into(postImage)
        }

        // 4. Video/Audio Play Button Listener
        val btnPlay = view.findViewById<View>(R.id.btn_play)
        if (isVideo && audioUrl.isNotEmpty()) {
            btnPlay?.visibility = View.VISIBLE
            btnPlay?.setOnClickListener {
                playSound(audioUrl)
            }
        } else {
            btnPlay?.visibility = View.GONE
        }

        // 5. Metrics (Likes & Comments)
        val likes = mediaItems?.likeCount ?: 0
        val comments = mediaItems?.commentCount ?: 0
        view.findViewById<TextView>(R.id.likes_count)?.text = if (likes > 0) likes.toString() else "0"
        view.findViewById<TextView>(R.id.comments_count)?.text = if (comments > 0) comments.toString() else "0"

        // 6. Caption
        val captionText = mediaItems?.caption ?: ""
        view.findViewById<TextView>(R.id.caption)?.text = captionText.ifEmpty { "No caption" }

        // 7. Download Button
        view.findViewById<View>(R.id.btn_download)?.setOnClickListener {
            // Handle media download action
        }
    }

    private fun playSound(audioUrl: String) {
        try {
            if (mediaPlayer?.isPlaying == true) {
                mediaPlayer?.pause()
                return
            }

            if (mediaPlayer != null) {
                mediaPlayer?.start()
                return
            }

            mediaPlayer = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .build()
                )
                setDataSource(audioUrl)
                prepareAsync()
                setOnPreparedListener { mp ->
                    mp.start()
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        mediaPlayer?.release()
        mediaPlayer = null
    }
}