package com.example.scraper

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import androidx.fragment.app.activityViewModels
import android.view.ViewGroup
import android.widget.Toast
import androidx.lifecycle.lifecycleScope
import com.example.scraper.databinding.FragmentHomeFragmentBinding
import kotlinx.coroutines.launch

class Home_fragment : Fragment() {

    private val viewModel : Home_ViewModel by activityViewModels()


    private var viewBinding : FragmentHomeFragmentBinding? = null
    private val binding get() = viewBinding!!
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        viewBinding = FragmentHomeFragmentBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.uiState.collect { state ->
                // Toggle searching animation
                if (state.isSearching) {
                    binding.imgSearchIcon.visibility = View.GONE
                    binding.progressSearch.visibility = View.VISIBLE
                    binding.searchButton.isEnabled = false
                } else {
                    binding.imgSearchIcon.visibility = View.VISIBLE
                    binding.progressSearch.visibility = View.GONE
                    binding.searchButton.isEnabled = true
                }

                if (state.errMsg.isNotEmpty()){
                    Toast.makeText(requireContext(), state.errMsg, Toast.LENGTH_SHORT).show()
                }

                if (state.shouldNavigate){
                    viewModel.onNavigated()
                    android.util.Log.d("NAV_DEBUG", "Navigating! shouldNavigate=${state.shouldNavigate}, profile=${state.profileInfo}")
                    parentFragmentManager.beginTransaction()
                        .setCustomAnimations(
                            R.anim.slide_in_right,
                            R.anim.slide_out_left,
                            R.anim.fade_in,
                            R.anim.fade_out
                        )
                        .replace(R.id.fragment_container, Response_screen())
                        .addToBackStack(null)
                        .commit()
                }
            }
        }

        binding.searchButton.setOnClickListener {

            val userName = binding.searchInput.text.toString()

            val cleanUsername = userName.trim()
            if (cleanUsername.isEmpty()) {
                binding.searchInput.error = "Enter a username"
                return@setOnClickListener
            }
            viewModel.getProfile(cleanUsername)

        }
    }



}