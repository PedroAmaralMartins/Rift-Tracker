package com.rifttracker.loltracker.ui.profile

import androidx.recyclerview.widget.DiffUtil
import com.rifttracker.loltracker.domain.model.MatchSummary

class MatchDiffCallback : DiffUtil.ItemCallback<MatchSummary>() {

    override fun areItemsTheSame(oldItem: MatchSummary, newItem: MatchSummary): Boolean =
        oldItem.id == newItem.id

    override fun areContentsTheSame(oldItem: MatchSummary, newItem: MatchSummary): Boolean =
        oldItem == newItem
}
