package com.rifttracker.loltracker.ui.search

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.ListAdapter
import com.rifttracker.loltracker.databinding.ItemRecentSearchBinding
import com.rifttracker.loltracker.domain.model.RecentSearch

class RecentSearchAdapter(
    private val onRecentSearchClick: (RecentSearch) -> Unit,
) : ListAdapter<RecentSearch, RecentSearchViewHolder>(RecentSearchDiffCallBack()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecentSearchViewHolder {
        val binding = ItemRecentSearchBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return RecentSearchViewHolder(binding, onRecentSearchClick)
    }

    override fun onBindViewHolder(holder: RecentSearchViewHolder, position: Int) {
        holder.bind(getItem(position))
    }
}
