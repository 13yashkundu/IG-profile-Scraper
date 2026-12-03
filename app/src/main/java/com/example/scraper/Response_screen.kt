package com.example.scraper

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.lifecycleScope
import com.example.scraper.databinding.FragmentResponseScreenBinding
import kotlinx.coroutines.launch
import com.bumptech.glide.Glide

class Response_screen : Fragment() {

    private val viewModel : Home_ViewModel by activityViewModels()

    private var _viewBinding : FragmentResponseScreenBinding? = null
    val viewBinding get() = _viewBinding!!

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        _viewBinding = FragmentResponseScreenBinding.inflate(inflater, container, false)
        return viewBinding.root
    }


    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)


        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.uiState.collect { state ->
                val username = state.profileInfo?.username ?: " "
                setProfileHeader(state.profileInfo)

                when (state.selectedCategory) {
                    CategoryType.POSTS -> {
                        viewBinding.contentRecycler.adapter = postsAdapter(state.postList)
                    }
                    CategoryType.STORIES -> {
                        viewBinding.contentRecycler.adapter = storyAdapter(state.stroyList)
                    }
                    else -> {}
                }
            }
        }

        viewBinding.cardStories.setOnClickListener {
            updateSelectedPill(viewBinding.cardStories)

            viewModel.selectCategory(CategoryType.STORIES)
            viewModel.getStories()

        }

        viewBinding.cardPosts.setOnClickListener {
            updateSelectedPill(it)
            viewModel.selectCategory(CategoryType.POSTS)

            viewModel.getPosts()
        }

        viewBinding.cardReels.setOnClickListener {
            updateSelectedPill(it)

            // viewBinding.contentRecycler.adapter = reelsAdapter()
        }

        viewBinding.cardHighlights.setOnClickListener {
            updateSelectedPill(it)

            // val highlightList : List<highlightInfo> = viewModel.uiState.value.highlightList
            // viewBinding.contentRecycler.adapter = highlightAdapter(highlightList)
        }


        viewBinding.btnBack.setOnClickListener {
            if (parentFragmentManager.backStackEntryCount > 0) {
                parentFragmentManager.popBackStack()
            } else {
                parentFragmentManager.beginTransaction()
                    .replace(R.id.fragment_container, Home_fragment())
                    .commit()
            }
        }
    }

    private fun updateSelectedPill(selectedPill: View) {
        viewBinding.cardStories.isSelected = false
        viewBinding.cardPosts.isSelected = false
        viewBinding.cardReels.isSelected = false
        viewBinding.cardHighlights.isSelected = false

        selectedPill.isSelected = true
    }

    fun setProfileHeader(profileInfo: profileInfo ?){

        Glide.with(this)
            .load(profileInfo?.avatarUrl)
            .placeholder(R.drawable.ic_spy_app_logo)
            .error(R.drawable.ic_spy_app_logo)
            .into(viewBinding.profilePicture)

        viewBinding.tvHeaderUsername.text = profileInfo?.username
        viewBinding.postsCount.text = profileInfo?.postsCount.toString()
        viewBinding.followersCount.text = profileInfo?.followersCount.toString()
        viewBinding.followingCount.text = profileInfo?.followingCount.toString()
        viewBinding.fullName.text = profileInfo?.fullName
        viewBinding.bio.text = profileInfo?.biography
        viewBinding.externalLink.text = profileInfo?.externalUrl
    }



}