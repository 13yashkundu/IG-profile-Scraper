package com.example.scraper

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
import android.util.Log
import android.widget.Toast
import androidx.annotation.OptIn
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.DefaultHttpDataSource
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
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
    private var exoPlayer: ExoPlayer? = null

    @OptIn(UnstableApi::class)
    private fun playSound(audioUrl: String) {
        Log.d("AUDIO_DEBUG", "Playing audioUrl=$audioUrl")

        if (audioUrl.isBlank()) {
            Toast.makeText(requireContext(), "No audio available", Toast.LENGTH_SHORT).show()
            return
        }

        // Agar already created hai toh sirf Play / Pause toggle karein
        exoPlayer?.let { player ->
            if (player.isPlaying) {
                player.pause()
            } else {
                player.play()
            }
            return
        }

        val audioAttributes = AudioAttributes.Builder()
            .setUsage(C.USAGE_MEDIA)
            .setContentType(C.AUDIO_CONTENT_TYPE_MUSIC)
            .build()

        // Instagram CDN ke liye User-Agent + redirects allow karna zaroori hai
        val dataSourceFactory = DefaultHttpDataSource.Factory()
            .setUserAgent("Mozilla/5.0 (Linux; Android 13) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Mobile Safari/537.36")
            .setAllowCrossProtocolRedirects(true)

        exoPlayer = ExoPlayer.Builder(requireContext())
            .setMediaSourceFactory(DefaultMediaSourceFactory(dataSourceFactory))
            .setAudioAttributes(audioAttributes, true) // true = handle audio focus
            .build()
            .apply {
                addListener(object : Player.Listener {
                    override fun onPlayerError(error: PlaybackException) {
                        Log.e("AUDIO_DEBUG", "Audio Error: ${error.errorCodeName} - ${error.message}", error)
                        Toast.makeText(requireContext(), "Audio error: ${error.errorCodeName}", Toast.LENGTH_SHORT).show()
                    }
                })
                setMediaItem(MediaItem.fromUri(audioUrl))
                prepare()
                play()
            }
    }

    override fun onPause() {
        super.onPause()
        exoPlayer?.pause()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        exoPlayer?.release()
        exoPlayer = null
    }
}