package com.example.scraper

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import androidx.fragment.app.activityViewModels
import android.view.ViewGroup
import com.example.scraper.databinding.FragmentHomeFragmentBinding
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
        binding.searchButton.setOnClickListener {
            val query = binding.searchInput.text.toString()
            viewModel.getProfile(BuildConfig.API_Token ,query)
        }
    }



}