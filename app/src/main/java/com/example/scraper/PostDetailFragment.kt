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

        view.findViewById<TextView>(R.id.username).text = viewModel.activeUser

        val postImage = view.findViewById<ImageView>(R.id.post_image)
        val postUrl = selectedPost?.media?.firstOrNull()?.url

        if (postImage != null) {
            Glide.with(this)
                .load(postUrl)
                .placeholder(R.drawable.ic_spy_hat_glasses)
                .error(R.drawable.ic_spy_hat_glasses)
                .into(postImage)
        }


    }
}