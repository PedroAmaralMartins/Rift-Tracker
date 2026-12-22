package com.rifttracker.loltracker.ui.matchdetail

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.rifttracker.loltracker.core.util.collectOnLifecycle
import com.rifttracker.loltracker.databinding.FragmentMatchDetailBinding
import com.rifttracker.loltracker.di.LolTrackerApp
import com.rifttracker.loltracker.di.ViewModelFactory

class MatchDetailFragment : Fragment() {
    private var _binding: FragmentMatchDetailBinding? = null
    private val binding get() = _binding!!

    private val scoreboardAdapter = ScoreboardAdapter()

    private val viewModel: MatchDetailViewModel by viewModels {
        ViewModelFactory((requireActivity().application as LolTrackerApp).appContainer)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentMatchDetailBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.rvScoreboard.layoutManager = LinearLayoutManager(requireContext())
        binding.rvScoreboard.adapter = scoreboardAdapter
        binding.detailTopbar.btnBack.setOnClickListener {
            findNavController().navigateUp()
        }
        binding.btnRetry.setOnClickListener { viewModel.onRetry() }

        collectOnLifecycle(viewModel.uiState) { state -> render(state) }
    }

    private fun render(state: MatchDetailUiState) {
        binding.progressBar.visibility =
            if (state is MatchDetailUiState.Loading) View.VISIBLE else View.GONE
        binding.errorGroup.visibility =
            if (state is MatchDetailUiState.Error) View.VISIBLE else View.GONE
        binding.rvScoreboard.visibility =
            if (state is MatchDetailUiState.Success) View.VISIBLE else View.GONE

        when (state) {
            is MatchDetailUiState.Loading -> Unit
            is MatchDetailUiState.Success ->
                scoreboardAdapter.submitList(state.matchDetail.participants)

            is MatchDetailUiState.Error -> binding.tvError.text = state.message
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        binding.rvScoreboard.adapter = null
        _binding = null
    }
}
