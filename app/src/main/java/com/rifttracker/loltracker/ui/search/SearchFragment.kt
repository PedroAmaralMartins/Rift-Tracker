package com.rifttracker.loltracker.ui.search

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.rifttracker.loltracker.R
import com.rifttracker.loltracker.core.util.collectOnLifecycle
import com.rifttracker.loltracker.databinding.FragmentSearchBinding
import com.rifttracker.loltracker.di.LolTrackerApp
import com.rifttracker.loltracker.di.ViewModelFactory
import com.rifttracker.loltracker.domain.model.RiotRegion

class SearchFragment : Fragment() {

    private var _binding: FragmentSearchBinding? = null
    private val binding get() = _binding!!

    private val viewModel: SearchViewModel by viewModels {
        ViewModelFactory(container = (requireActivity().application as LolTrackerApp).appContainer)
    }
    private lateinit var recentSearchAdapter: RecentSearchAdapter
    private lateinit var regionAdapter: RegionAdapter
    private var selectedRegion: RiotRegion = RiotRegion.DEFAULT

    private fun setupListeners() = with(binding.viewContent) {
        recentSearchAdapter = RecentSearchAdapter { recentSearch ->
            riotIdEditText.setText(recentSearch.riotId)
            riotIdInputLayout.error = null
            selectedRegion = RiotRegion.fromName(recentSearch.region)
            regionAdapter.selectedRegion = selectedRegion
            viewModel.search(recentSearch.riotId, selectedRegion)
        }
        recentSearchesRecyclerView.adapter = recentSearchAdapter

        regionAdapter = RegionAdapter { region ->
            selectedRegion = region
            regionAdapter.selectedRegion = region
        }
        regionRecyclerView.adapter = regionAdapter
        regionAdapter.selectedRegion = selectedRegion

        searchButton.setOnClickListener {
            val riotId = riotIdEditText.text?.toString().orEmpty().trim()
            if (riotId.isBlank()) {
                riotIdInputLayout.error = getString(R.string.search_name_required)
                return@setOnClickListener
            }
            riotIdInputLayout.error = null
            viewModel.search(riotId, selectedRegion)
        }
        riotIdEditText.doAfterTextChanged {
            riotIdInputLayout.error = null
            showSearchMode()
        }
    }

    private fun setupStateActions() = with(binding) {
        viewError.btnTryAgain.setOnClickListener {
            viewModel.onRetry()
        }
        viewEmptySearch.btnBackToSearch.setOnClickListener {
            viewModel.onRetry()
        }
        viewEmptySearch.btnArrowBack.setOnClickListener {
            viewModel.onRetry()
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSearchBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupListeners()
        setupStateActions()
        collectOnLifecycle(viewModel.uiState) { render(it) }
        collectOnLifecycle(viewModel.recentSearches) { recentSearchAdapter.submitList(it) }
    }



    private fun showSearchMode() = with(binding.viewContent) {
        searchButton.isVisible = true
        btnGoToProfile.isVisible = false
    }

    private fun showProfileMode(gameName: String, tagLine: String, region: RiotRegion) = with(binding.viewContent) {
        searchButton.isVisible = false
        btnGoToProfile.isVisible = true
        btnGoToProfile.setOnClickListener { navigateToProfile(gameName, tagLine, region) }
    }

    private fun navigateToProfile(gameName: String, tagLine: String, region: RiotRegion) {
        val action = SearchFragmentDirections
            .actionSearchFragmentToProfileFragment(gameName, tagLine, region.name)
        findNavController().navigate(action)
    }

    private fun render(state: SearchUiState) = with(binding) {
        viewContent.root.isVisible = false
        viewLoadingSearch.root.isVisible = false
        viewEmptySearch.root.isVisible = false
        viewError.root.isVisible = false

        when (state) {
            SearchUiState.Idle -> {
                viewContent.root.isVisible = true
                showSearchMode()
            }

            SearchUiState.Loading -> viewLoadingSearch.root.isVisible = true

            SearchUiState.Empty -> viewEmptySearch.root.isVisible = true

            is SearchUiState.Error -> viewError.root.isVisible = true

            is SearchUiState.Success -> {
                viewContent.root.isVisible = true
                showProfileMode(state.data.gameName, state.data.tagLine, state.region)
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
