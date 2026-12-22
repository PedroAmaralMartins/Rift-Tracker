package com.rifttracker.loltracker.ui.search

import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.rifttracker.loltracker.R
import com.rifttracker.loltracker.databinding.ItemRegionSelectorBinding
import com.rifttracker.loltracker.domain.model.RiotRegion

class RegionAdapter(
    private val onRegionClick: (RiotRegion) -> Unit,
) : RecyclerView.Adapter<RegionAdapter.RegionViewHolder>() {

    private val items: List<RiotRegion> = RiotRegion.entries

    var selectedRegion: RiotRegion = RiotRegion.DEFAULT
        set(value) {
            val previous = field
            if (previous == value) return
            field = value
            val previousIndex = items.indexOf(previous)
            val newIndex = items.indexOf(value)
            if (previousIndex >= 0) notifyItemChanged(previousIndex)
            if (newIndex >= 0) notifyItemChanged(newIndex)
        }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RegionViewHolder {
        val binding = ItemRegionSelectorBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false,
        )
        return RegionViewHolder(binding)
    }

    override fun onBindViewHolder(holder: RegionViewHolder, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount(): Int = items.size

    inner class RegionViewHolder(
        private val binding: ItemRegionSelectorBinding,
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(region: RiotRegion) {
            val isSelected = region == selectedRegion
            binding.tvRegion.text = region.label
            val strokeWidthRes = if (isSelected) {
                R.dimen.region_selector_stroke_width_selected
            } else {
                R.dimen.region_selector_stroke_width
            }
            binding.cardRegion.strokeWidth =
                binding.root.resources.getDimensionPixelSize(strokeWidthRes)
            binding.cardRegion.setCardBackgroundColor(
                if (isSelected) Color.WHITE else Color.TRANSPARENT,
            )
            binding.tvRegion.setTextColor(if (isSelected) Color.BLACK else Color.WHITE)
            binding.cardRegion.setOnClickListener { onRegionClick(region) }
        }
    }
}
