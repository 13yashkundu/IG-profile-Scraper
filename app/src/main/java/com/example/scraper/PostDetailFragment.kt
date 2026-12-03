package com.example.scraper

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

        // 3. Post Image & Video Overlay
        val firstMedia = selectedPost?.media?.firstOrNull()
        val postUrl = firstMedia?.thumbnailUrl ?: firstMedia?.url ?: ""
        val postImage = view.findViewById<ImageView>(R.id.post_image)

        if (postImage != null) {
            Glide.with(this)
                .load(postUrl)
                .placeholder(R.drawable.ic_spy_hat_glasses)
                .error(R.drawable.ic_spy_hat_glasses)
                .into(postImage)
        }

        val btnPlay = view.findViewById<View>(R.id.btn_play)
        if (selectedPost?.type?.lowercase() == "video") {
            btnPlay?.visibility = View.VISIBLE
        } else {
            btnPlay?.visibility = View.GONE
        }

        // 4. Metrics (Likes & Comments)
        val likes = firstMedia?.likeCount ?: 0
        val comments = firstMedia?.commentCount ?: 0
        view.findViewById<TextView>(R.id.likes_count)?.text = if (likes > 0) likes.toString() else "0"
        view.findViewById<TextView>(R.id.comments_count)?.text = if (comments > 0) comments.toString() else "0"

        // 5. Caption
        val captionText = firstMedia?.caption ?: ""
        view.findViewById<TextView>(R.id.caption)?.text = captionText.ifEmpty { "No caption" }

        // 6. Download Button
        view.findViewById<View>(R.id.btn_download)?.setOnClickListener {
            // Handle media download action
        }
    }
}