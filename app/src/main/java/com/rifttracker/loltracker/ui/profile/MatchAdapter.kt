package com.rifttracker.loltracker.ui.profile

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.ListAdapter
import com.rifttracker.loltracker.databinding.ItemMatchBinding
import com.rifttracker.loltracker.domain.model.MatchSummary

class MatchAdapter(
   private val onMatchClick: (matchId: String) -> Unit
) : ListAdapter<MatchSummary, MatchViewHolder>(MatchDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MatchViewHolder {
        val binding = ItemMatchBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false,
        )
        return MatchViewHolder(binding, onMatchClick)
    }

    override fun onBindViewHolder(holder: MatchViewHolder, position: Int) {
        holder.bind(getItem(position))
    }
}
