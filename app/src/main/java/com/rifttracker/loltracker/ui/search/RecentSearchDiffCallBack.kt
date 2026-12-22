package com.rifttracker.loltracker.ui.search

import androidx.recyclerview.widget.DiffUtil
import com.rifttracker.loltracker.domain.model.RecentSearch

class RecentSearchDiffCallBack : DiffUtil.ItemCallback<RecentSearch>() {

    override fun areItemsTheSame(oldItem: RecentSearch, newItem: RecentSearch): Boolean =
        oldItem.riotId == newItem.riotId

    override fun areContentsTheSame(oldItem: RecentSearch, newItem: RecentSearch): Boolean =
        oldItem == newItem
}
