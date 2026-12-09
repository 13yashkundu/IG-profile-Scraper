package com.example.scraper

import android.annotation.SuppressLint
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.GestureDetector
import android.view.LayoutInflater
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.VideoView
import androidx.fragment.app.Fragment
import com.bumptech.glide.Glide

class storyDetail(val selectedStory: StoryItems? = null, val initialPosition: Int = 0) : Fragment() {

    private var storyList: List<StoryItem> = emptyList()
    private var currentIndex: Int = initialPosition // Abhi konsi story play ho rahi hai (0, 1, 2...)
    private var isCurrentStoryVideo: Boolean = false
    private var isVideoPrepared: Boolean = false
    private var isVideoPaused: Boolean = false

    private val progressHandler = Handler(Looper.getMainLooper())
    private var progressRunnable: Runnable? = null

    private var pendingDownloadAction: (() -> Unit)? = null

    private val storagePermissionLauncher = registerForActivityResult(
        androidx.activity.result.contract.ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            pendingDownloadAction?.invoke()
        } else {
            android.widget.Toast.makeText(
                requireContext(),
                "Storage permission required",
                android.widget.Toast.LENGTH_SHORT
            ).show()
        }
        pendingDownloadAction = null
    }


    private fun startDownload(url: String?, isVideo: Boolean, username: String?) {
        if (android.os.Build.VERSION.SDK_INT < android.os.Build.VERSION_CODES.Q) {
            val granted = androidx.core.content.ContextCompat.checkSelfPermission(
                requireContext(),
                android.Manifest.permission.WRITE_EXTERNAL_STORAGE
            ) == android.content.pm.PackageManager.PERMISSION_GRANTED

            if (!granted) {
                pendingDownloadAction = {
                    MediaDownloader.download(requireContext(), url, isVideo, username)
                }
                storagePermissionLauncher.launch(android.Manifest.permission.WRITE_EXTERNAL_STORAGE)
                return
            }
        }
        MediaDownloader.download(requireContext(), url, isVideo, username)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.stories_screen, container, false)
    }

    @SuppressLint("ClickableViewAccessibility")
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

        val pauseButton = view.findViewById<FrameLayout>(R.id.btn_center_play_pause)
        pauseButton?.setOnClickListener {
            if (isCurrentStoryVideo) {
                toggleVideoPlayPause(view)
            }
        }

        if (storyList.isNotEmpty()) {
            displayStoryAtIndex(currentIndex, view)
        }

        // Left tap -> Previous story, Center tap -> Play/Pause video (or Next for image), Right tap -> Next story
        val gestureDetector = GestureDetector(
            requireContext(),
            object : GestureDetector.SimpleOnGestureListener() {
                override fun onDown(e: MotionEvent): Boolean = true

                override fun onSingleTapUp(e: MotionEvent): Boolean {
                    val width = view.width.takeIf { it > 0 } ?: return false
                    when {
                        e.x < width * 0.25f -> goToPreviousStory(view)
                        e.x > width * 0.75f -> goToNextStory(view)
                        isCurrentStoryVideo -> toggleVideoPlayPause(view)
                        else -> goToNextStory(view)
                    }
                    return true
                }
            }
        )

        view.setOnTouchListener { _, event ->
            gestureDetector.onTouchEvent(event)
        }

        view.findViewById<View>(R.id.btn_download_video)?.setOnClickListener {
            val currentItem = storyList.getOrNull(currentIndex) ?: return@setOnClickListener
            val isVideo = currentItem.type?.lowercase() == "video" ||
                    (currentItem.duration ?: 0.0) > 0.0
            val downloadUrl = currentItem.url?.takeIf { it.isNotBlank() }
                ?: currentItem.versions?.firstOrNull { !it.url.isNullOrBlank() }?.url
                ?: currentItem.thumbnailUrl?.takeIf { it.isNotBlank() }

            startDownload(downloadUrl, isVideo, owner?.username)
        }
    }

    private fun goToPreviousStory(view: View) {
        if (currentIndex > 0) {
            currentIndex--
            displayStoryAtIndex(currentIndex, view)
        }
    }

    private fun goToNextStory(view: View) {
        if (currentIndex < storyList.size - 1) {
            currentIndex++
            displayStoryAtIndex(currentIndex, view)
        } else if (parentFragmentManager.backStackEntryCount > 0) {
            parentFragmentManager.popBackStack()
        }
    }

    private fun toggleVideoPlayPause(view: View) {
        val videoView = view.findViewById<VideoView>(R.id.story_video_view) ?: return
        val pauseButton = view.findViewById<FrameLayout>(R.id.btn_center_play_pause)

        if (isVideoPaused || !videoView.isPlaying) {
            isVideoPaused = false
            pauseButton?.visibility = View.GONE
            if (isVideoPrepared) {
                videoView.start()
                startProgressUpdates(videoView, view)
            }
        } else {
            isVideoPaused = true
            videoView.pause()
            stopProgressUpdates()
            pauseButton?.visibility = View.VISIBLE
        }
    }



    private fun startProgressUpdates(videoView: VideoView, view: View) {
        stopProgressUpdates()
        val progressBar = view.findViewById<ProgressBar>(R.id.story_progress_1) ?: return
        val runnable = object : Runnable {
            override fun run() {
                if (!isAdded || isVideoPaused) return
                val duration = videoView.duration
                val currentPosition = videoView.currentPosition
                if (duration > 0) {
                    progressBar.progress = ((currentPosition * 100L) / duration).toInt().coerceIn(0, 100)
                }
                if (videoView.isPlaying) {
                    progressHandler.postDelayed(this, 50L)
                }
            }
        }
        progressRunnable = runnable
        progressHandler.post(runnable)
    }


    private fun stopProgressUpdates() {
        progressRunnable?.let { progressHandler.removeCallbacks(it) }
        progressRunnable = null
    }

    /**
     * Display specific index's stori from the complete list
     */
    private fun displayStoryAtIndex(index: Int, view: View) {
        if (index !in storyList.indices) return

        val currentItem = storyList[index]

        // Reset playback & progress state
        stopProgressUpdates()
        isVideoPrepared = false
        isVideoPaused = false
        view.findViewById<FrameLayout>(R.id.btn_center_play_pause)?.visibility = View.GONE
        view.findViewById<ProgressBar>(R.id.story_progress_1)?.progress = 0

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
        isCurrentStoryVideo = isVideo && mediaUrl.isNotEmpty()

        videoView?.stopPlayback()

        if (isCurrentStoryVideo) {
            imageView?.visibility = View.GONE
            videoView?.visibility = View.VISIBLE
            videoView?.setOnErrorListener { _, _, _ ->
                isCurrentStoryVideo = false
                stopProgressUpdates()
                view.findViewById<FrameLayout>(R.id.btn_center_play_pause)?.visibility = View.GONE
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
            videoView?.setOnCompletionListener {
                stopProgressUpdates()
                view.findViewById<ProgressBar>(R.id.story_progress_1)?.progress = 100
                if (currentIndex < storyList.size - 1) {
                    goToNextStory(view)
                } else {
                    isVideoPaused = true
                    view.findViewById<FrameLayout>(R.id.btn_center_play_pause)?.visibility = View.VISIBLE
                }
            }
            videoView?.setVideoURI(Uri.parse(mediaUrl))
            videoView?.setOnPreparedListener { mp ->
                mp.isLooping = false
                isVideoPrepared = true
                if (isVideoPaused) {
                    videoView.pause()
                    view.findViewById<FrameLayout>(R.id.btn_center_play_pause)?.visibility = View.VISIBLE
                } else {
                    videoView.start()
                    view.findViewById<FrameLayout>(R.id.btn_center_play_pause)?.visibility = View.GONE
                    startProgressUpdates(videoView, view)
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

    override fun onPause() {
        super.onPause()
        val root = view ?: return
        if (isCurrentStoryVideo) {
            val videoView = root.findViewById<VideoView>(R.id.story_video_view)
            if (videoView?.isPlaying == true) {
                isVideoPaused = true
                videoView.pause()
                stopProgressUpdates()
                root.findViewById<FrameLayout>(R.id.btn_center_play_pause)?.visibility = View.VISIBLE
            }
        }
    }

    override fun onDestroyView() {
        stopProgressUpdates()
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