package com.example.scraper

import android.animation.ObjectAnimator
import android.animation.ValueAnimator
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.animation.DecelerateInterpolator
import android.view.animation.OvershootInterpolator
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.lifecycleScope
import com.example.scraper.databinding.FragmentHomeFragmentBinding
import kotlinx.coroutines.launch

class Home_fragment : Fragment() {

    private val viewModel: Home_ViewModel by activityViewModels()

    private var viewBinding: FragmentHomeFragmentBinding? = null
    private val binding get() = viewBinding!!

    private var searchPulseAnimator: ObjectAnimator? = null
    private var statusPulseAnimator: ObjectAnimator? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        viewBinding = FragmentHomeFragmentBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        playEntranceAnimation()

        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.uiState.collect { state ->
                updateSearchingAnimation(state.isSearching)

                if (state.errMsg.isNotEmpty()) {
                    Toast.makeText(requireContext(), state.errMsg, Toast.LENGTH_SHORT).show()
                }

                if (state.shouldNavigate) {
                    viewModel.onNavigated()
                    parentFragmentManager.beginTransaction()
                        .setCustomAnimations(
                            R.anim.slide_in_right,
                            R.anim.slide_out_left,
                            R.anim.slide_in_left,
                            R.anim.slide_out_right
                        )
                        .replace(R.id.fragment_container, Response_screen())
                        .addToBackStack(null)
                        .commit()
                }
            }
        }

        binding.searchButton.setOnClickListener { button ->
            // Tactile spring press feedback
            button.animate()
                .scaleX(0.88f)
                .scaleY(0.88f)
                .setDuration(90)
                .withEndAction {
                    button.animate()
                        .scaleX(1f)
                        .scaleY(1f)
                        .setDuration(180)
                        .setInterpolator(OvershootInterpolator(2f))
                        .start()
                }
                .start()

            val cleanUsername = binding.searchInput.text.toString().trim()
            if (cleanUsername.isEmpty()) {
                binding.searchInput.error = "Enter a username"
                shakeView(binding.searchBar) // Subtle error shake
                return@setOnClickListener
            }
            viewModel.getProfile(cleanUsername)
        }
    }

    private fun playEntranceAnimation() {
        val viewsToAnimate = listOf(
            binding.metricsTilesContainer,
            binding.searchBar,
            binding.boxyCardsScrollContainer,
            binding.historyContainer
        )
        viewsToAnimate.forEachIndexed { index, target ->
            target.alpha = 0f
            target.translationY = 36f
            target.animate()
                .alpha(1f)
                .translationY(0f)
                .setStartDelay(index * 70L)
                .setDuration(360)
                .setInterpolator(DecelerateInterpolator())
                .start()
        }
    }

    private fun updateSearchingAnimation(isSearching: Boolean) {
        if (isSearching) {
            binding.searchButton.isEnabled = false
            binding.searchInput.isEnabled = false

            // Smooth crossfade: search icon -> spinner
            binding.imgSearchIcon.animate().alpha(0f).scaleX(0.5f).scaleY(0.5f).setDuration(150)
                .withEndAction { binding.imgSearchIcon.visibility = View.GONE }.start()

            binding.progressSearch.apply {
                alpha = 0f
                scaleX = 0.5f
                scaleY = 0.5f
                visibility = View.VISIBLE
                animate().alpha(1f).scaleX(1f).scaleY(1f).setDuration(200).start()
            }

            binding.progressSearchHorizontal.visibility = View.VISIBLE

            // Show pulsing scanning label
            val query = binding.searchInput.text.toString().trim().replace("@", "")
            binding.tvSearchStatus.text = "Scanning @$query..."
            binding.tvSearchStatus.visibility = View.VISIBLE

            if (statusPulseAnimator == null) {
                statusPulseAnimator = ObjectAnimator.ofFloat(binding.tvSearchStatus, View.ALPHA, 1f, 0.35f).apply {
                    duration = 650
                    repeatMode = ValueAnimator.REVERSE
                    repeatCount = ValueAnimator.INFINITE
                    start()
                }
            }

            if (searchPulseAnimator == null) {
                searchPulseAnimator = ObjectAnimator.ofFloat(binding.searchBar, View.ALPHA, 1f, 0.78f).apply {
                    duration = 700
                    repeatMode = ValueAnimator.REVERSE
                    repeatCount = ValueAnimator.INFINITE
                    start()
                }
            }
        } else {
            binding.searchButton.isEnabled = true
            binding.searchInput.isEnabled = true

            stopSearchAnimators()
            binding.searchBar.alpha = 1f
            binding.tvSearchStatus.visibility = View.GONE
            binding.progressSearchHorizontal.visibility = View.GONE

            binding.progressSearch.visibility = View.GONE
            binding.imgSearchIcon.apply {
                visibility = View.VISIBLE
                animate().alpha(1f).scaleX(1f).scaleY(1f).setDuration(200).start()
            }
        }
    }

    private fun shakeView(target: View) {
        ObjectAnimator.ofFloat(target, View.TRANSLATION_X, 0f, -14f, 14f, -10f, 10f, -5f, 5f, 0f)
            .setDuration(350)
            .start()
    }

    private fun stopSearchAnimators() {
        searchPulseAnimator?.cancel()
        searchPulseAnimator = null
        statusPulseAnimator?.cancel()
        statusPulseAnimator = null
    }




    override fun onDestroyView() {
        super.onDestroyView()
        stopSearchAnimators()
        viewBinding = null
    }
}