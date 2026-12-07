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
                        viewBinding.contentRecycler.adapter = postsAdapter(state.postList) { selectedPost ->
                            parentFragmentManager.beginTransaction()
                                .setCustomAnimations(R.anim.slide_in_right, R.anim.slide_out_left, R.anim.fade_in, R.anim.fade_out)
                                .replace(R.id.fragment_container, PostDetailFragment(selectedPost))
                                .addToBackStack(null)
                                .commit()
                        }
                    }

                    CategoryType.STORIES -> {
                        val storiesData = state.storiesData
                        viewBinding.contentRecycler.adapter = storyCircleAdapter(storiesData) { completeData, clickedPosition ->
                            parentFragmentManager.beginTransaction()
                                .setCustomAnimations(R.anim.slide_in_right, R.anim.slide_out_left, R.anim.fade_in, R.anim.fade_out)
                                .replace(R.id.fragment_container, storyDetail(completeData, clickedPosition))
                                .addToBackStack(null)
                                .commit()
                        }
                    }

                    CategoryType.REELS ->{
                        viewModel.getPosts()
                        val reelsList = state.postList.filter{ it.type?.lowercase() == "video"}
                        viewBinding.contentRecycler.adapter = postsAdapter(reelsList){ reels ->
                            parentFragmentManager.beginTransaction()
                                .setCustomAnimations(R.anim.slide_in_right, R.anim.slide_out_left, R.anim.fade_in, R.anim.fade_out)
                                .replace(R.id.fragment_container, PostDetailFragment(reels))
                                .addToBackStack(null)
                                .commit()
                        }
                    }

                    CategoryType.HIGHLIGHTS -> {
                        val highlightList = state.highlightData?.result?.items ?: emptyList()
                        val mappedItems = highlightList.map { highlight ->
                            StoryItem(
                                id = highlight.id,
                                thumbnailUrl = highlight.coverImageUrl,
                                title = highlight.title
                            )
                        }
                        val highlightContainer = StoryItems(items = mappedItems, owner = null)

                        viewBinding.contentRecycler.adapter = storyCircleAdapter(highlightContainer) { clickedHighlight, position ->
                            val highlightId = clickedHighlight.items?.getOrNull(position)?.id ?: ""
                            if (highlightId.isNotEmpty()) {
                                viewModel.getSpecificHighlight(highlightId)
                            }
                        }

                        if (state.selectedHighlightData != null) {
                            val highlightData = state.selectedHighlightData
                            parentFragmentManager.beginTransaction()
                                .setCustomAnimations(R.anim.slide_in_right, R.anim.slide_out_left, R.anim.fade_in, R.anim.fade_out)
                                .replace(R.id.fragment_container, storyDetail(highlightData))
                                .addToBackStack(null)
                                .commit()
                        }
                    }

                    else -> {}
                }

//                when (state.selectedCategory) {
//                    CategoryType.POSTS -> {
//                        val hasPosts = state.postList.isNotEmpty()
//                        viewBinding.emptyStateContainer.visibility = if (hasPosts) View.GONE else View.VISIBLE
//                        viewBinding.contentRecycler.visibility = if (hasPosts) View.VISIBLE else View.GONE
//                        if (hasPosts) {
//                            viewBinding.contentRecycler.adapter = postsAdapter(state.postList)
//                        } else {
//                            viewBinding.tvEmptyTitle.text = "No posts found"
//                            viewBinding.tvEmptySubtitle.text = "This account has no posts or is private"
//                        }
//                    }
//                    CategoryType.STORIES -> {
//                        val hasStories = state.stroyList.isNotEmpty()
//                        viewBinding.emptyStateContainer.visibility = if (hasStories) View.GONE else View.VISIBLE
//                        viewBinding.contentRecycler.visibility = if (hasStories) View.VISIBLE else View.GONE
//                        if (hasStories) {
//                            viewBinding.contentRecycler.adapter = storyAdapter(state.stroyList)
//                        } else {
//                            viewBinding.tvEmptyTitle.text = "No active stories"
//                            viewBinding.tvEmptySubtitle.text = "No stories available for the last 24 hours"
//                        }
//                    }
//                    else -> {
//                        viewBinding.emptyStateContainer.visibility = View.VISIBLE
//                        viewBinding.contentRecycler.visibility = View.GONE
//                    }
//                }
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

             viewModel.selectCategory(CategoryType.REELS)

        }

        viewBinding.cardHighlights.setOnClickListener {
            updateSelectedPill(it)

             viewModel.selectCategory(CategoryType.HIGHLIGHTS)
            viewModel.getHighlightList()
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


    override fun onDestroy() {
        super.onDestroy()
        viewModel.clearProfileData()
        _viewBinding = null
    }

}