package com.rifttracker.loltracker.ui.profile

import android.text.format.DateUtils
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import coil.dispose
import coil.load
import com.rifttracker.loltracker.R
import com.rifttracker.loltracker.databinding.ItemMatchBinding
import com.rifttracker.loltracker.domain.model.MatchSummary
import com.rifttracker.designsystem.R as DsR

class MatchViewHolder(
    private val binding: ItemMatchBinding,
    private val onMatchClick: (matchId: String) -> Unit,
) : RecyclerView.ViewHolder(binding.root) {

    private val itemSlots = listOf(
        binding.matchItem1, binding.matchItem2, binding.matchItem3,
        binding.matchItem4, binding.matchItem5, binding.matchItem6
    )

    fun bind(match: MatchSummary) {
        val context = binding.root.context
        val resultColor = if (match.win) {
            DsR.color.rift_win
        } else {
            DsR.color.rift_loss
        }

        binding.matchHistoryCard.setStrokeColor(
            ContextCompat.getColorStateList(context, resultColor),
        )
        binding.matchResultStrip.setBackgroundColor(
            ContextCompat.getColor(context, resultColor),
        )
        binding.matchChampionName.text = match.championName
        binding.matchKda.text = "${match.kills}/${match.deaths}/${match.assists}"
        binding.matchTime.text = DateUtils.getRelativeTimeSpanString(
            match.playedAt,
            System.currentTimeMillis(),
            DateUtils.MINUTE_IN_MILLIS,
        )
        binding.matchChampionIcon.load(match.championIconUrl) {
            crossfade(true)
            placeholder(R.drawable.ic_launcher_foreground)
            error(R.drawable.ic_launcher_foreground)
        }

        itemSlots.forEachIndexed { index, slot ->
            val url = match.itemUrls.getOrNull(index)
            if (url != null) {
                slot.load(url)
            } else {
                slot.dispose()
                slot.setImageDrawable(null)
            }
        }

        binding.root.setOnClickListener {
            onMatchClick(match.id)
        }
    }
}
