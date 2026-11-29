package com.example.scraper

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.scraper.databinding.ItemPostGridBinding

class postsAdapter (val postsList : List<items>) : RecyclerView.Adapter<postsAdapter.postViewHolder>(){

    class postViewHolder(val view : ItemPostGridBinding) : RecyclerView.ViewHolder(view)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): postsAdapter.postViewHolder {
        val view = ItemPostGridBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,false
        )
        return postViewHolder(view)
    }

    override fun onBindViewHolder(holder: postViewHolder, position: Int) {
        val currentItem = postsList[position]

        val thumbnailUrl = currentItem.media?.firstOrNull()?.thumbnailUrl

        Glide.with(holder.view.imgPostGridThumbnail)
            .load(thumbnailUrl)
            .error(R.drawable.ic_spy_hat_glasses)
            .into(holder.view.imgPostGridThumbnail)
    }


}