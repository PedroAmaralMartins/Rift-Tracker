package com.rifttracker.loltracker.ui.profile

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import coil.load
import com.google.android.material.snackbar.Snackbar
import com.rifttracker.loltracker.R
import com.rifttracker.loltracker.core.util.collectOnLifecycle
import com.rifttracker.loltracker.databinding.FragmentProfileBinding
import com.rifttracker.loltracker.di.LolTrackerApp
import com.rifttracker.loltracker.di.ViewModelFactory
import com.rifttracker.loltracker.domain.model.MatchSummary
import com.rifttracker.loltracker.domain.model.ProfileData
import com.rifttracker.loltracker.domain.model.RiotRegion

class ProfileFragment : Fragment() {

    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!

    private lateinit var adapter: MatchAdapter

    private val args: ProfileFragmentArgs by lazy { ProfileFragmentArgs.fromBundle(requireArguments()) }
    private val selectedRegion: RiotRegion by lazy { RiotRegion.fromName(args.region) }

    private val viewModel: ProfileViewModel by viewModels {
        ViewModelFactory((requireActivity().application as LolTrackerApp).appContainer)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        adapter = MatchAdapter { matchId ->
            val success = viewModel.uiState.value as? ProfileUiState.Success
            val puuid = success?.data?.summoner?.puuid

            if (matchId.isNotBlank() && puuid != null) {
                findNavController().navigate(
                    ProfileFragmentDirections.actionProfileFragmentToMatchDetailFragment(
                        matchId = matchId,
                        puuid = puuid,
                        region = selectedRegion.name,
                    )
                )
            }
        }
        setupTopbar()
        setupMatchList()
        binding.swipeRefresh.setOnRefreshListener {
            if (!viewModel.refresh()) binding.swipeRefresh.isRefreshing = false
        }
        collectOnLifecycle(viewModel.uiState) { state -> render(state) }
        collectOnLifecycle(viewModel.isRefreshing) { isRefreshing ->
            binding.swipeRefresh.isRefreshing = isRefreshing
        }
    }

    private fun setupTopbar() {
        binding.profileTopbar.btnBack.setOnClickListener {
            findNavController().navigateUp()
        }
        binding.profileTopbar.btnMore.setOnClickListener {
        }
    }

    private fun render(state: ProfileUiState) {
        binding.profileSkeleton.root.isVisible = state is ProfileUiState.Loading
        binding.profileContent.root.isVisible = state is ProfileUiState.Success

        when (state) {
            is ProfileUiState.Loading -> Unit
            is ProfileUiState.Success -> bindProfile(state.data, state.matchesError)
            is ProfileUiState.Error -> showError(state.messenger)
        }
    }

    private fun showError(message: String) {
        binding.profileSkeleton.root.isVisible = false
        binding.profileContent.root.isVisible = false

        Snackbar.make(binding.root, message, Snackbar.LENGTH_INDEFINITE)
            .setAction(R.string.try_again) { viewModel.onRetry() }
            .show()
    }

    private fun bindProfile(data: ProfileData, matchesError: String?) {
        val summoner = data.summoner
        val rank = data.soloRank
        val content = binding.profileContent

        binding.profileTopbar.tvToolbarTitle.text =
            getString(R.string.profile_riot_id, summoner.gameName, summoner.tagLine)
        binding.profileTopbar.tvToolbarSubtitle.text = selectedRegion.label

        content.ivSummonerIcon.load(data.profileIconUrl) {
            crossfade(true)
            placeholder(R.drawable.ic_launcher_foreground)
            error(R.drawable.ic_launcher_foreground)
        }

        content.tvSummonerName.text = summoner.gameName
        content.tvTagRegion.text =
            getString(R.string.profile_tag_region, summoner.tagLine, selectedRegion.label)
        content.tvSummonerLevel.text = summoner.summonerLevel.toString()

        bindMatches(data.matches, matchesError)

        content.cardRank.isVisible = rank != null
        if (rank == null) return

        val totalGames = rank.wins + rank.losses
        val winRate = RankUi.winRatePercent(rank.wins, rank.losses)
        val tierName = RankUi.tierNameRes(rank.tier)?.let { getString(it) } ?: rank.tier

        content.tvQueueName.setText(R.string.profile_queue_solo)

        content.tvRankTier.text = getString(R.string.profile_rank_tier, tierName, rank.division)

        content.tvRankTier.backgroundTintList =
            ContextCompat.getColorStateList(requireContext(), RankUi.tierColorRes(rank.tier))

        content.tvPdl.text = getString(R.string.profile_pdl, rank.leaguePoints)

        content.tvRecord.text =
            getString(R.string.profile_record, rank.wins, rank.losses, totalGames)

        content.progressWinRate.progress = winRate
        content.tvWinRate.text = getString(R.string.profile_win_rate, winRate)

        content.groupFlex.isVisible = false
        content.tvWinStreak.isVisible = false
    }

    private fun bindMatches(matches: List<MatchSummary>, matchesError: String?) {
        val content = binding.profileContent

        adapter.submitList(matches)

        content.matchList.isVisible = matches.isNotEmpty()
        content.matchEmptyState.root.isVisible = matches.isEmpty()

        if (matchesError != null) {
            content.matchEmptyState.emptyStateTitle.setText(R.string.matches_error_title)
            content.matchEmptyState.emptyStateMessage.setText(R.string.matches_error_message)
        } else {
            content.matchEmptyState.emptyStateTitle.setText(R.string.matches_empty_title)
            content.matchEmptyState.emptyStateMessage.setText(R.string.matches_empty_message)
        }
    }

    private fun setupMatchList() {
        val content = binding.profileContent
        content.matchList.adapter = adapter
        content.matchEmptyState.emptyStateTitle.setText(R.string.matches_empty_title)
        content.matchEmptyState.emptyStateMessage.setText(R.string.matches_empty_message)
    }

    override fun onDestroyView() {
        binding.profileContent.matchList.adapter = null
        super.onDestroyView()
        _binding = null
    }
}
