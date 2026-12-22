package com.rifttracker.loltracker.ui.search

import androidx.recyclerview.widget.RecyclerView
import coil.load
import com.rifttracker.loltracker.R
import com.rifttracker.loltracker.databinding.ItemRecentSearchBinding
import com.rifttracker.loltracker.domain.model.RecentSearch
import com.rifttracker.loltracker.ui.profile.RankUi

class RecentSearchViewHolder(
    private val binding: ItemRecentSearchBinding,
    private val onRecentSearchClick: (RecentSearch) -> Unit,
) : RecyclerView.ViewHolder(binding.root) {

    fun bind(item: RecentSearch) {
        binding.tvRecentRiotId.text = item.riotId
        binding.tvRecentRank.text = formatRank(item)
        binding.ivRecentIcon.load(item.profileIconUrl) {
            crossfade(true)
            placeholder(R.drawable.ic_launcher_foreground)
            error(R.drawable.ic_launcher_foreground)
        }
        binding.root.setOnClickListener { onRecentSearchClick(item) }
    }

    private fun formatRank(item: RecentSearch): String {
        val tier = item.rankTier ?: return binding.root.context.getString(R.string.profile_rank_unranked)
        val tierName = RankUi.tierNameRes(tier)?.let { binding.root.context.getString(it) } ?: tier
        val division = item.rankDivision
        return if (division.isNullOrBlank()) tierName else "$tierName $division"
    }
}
