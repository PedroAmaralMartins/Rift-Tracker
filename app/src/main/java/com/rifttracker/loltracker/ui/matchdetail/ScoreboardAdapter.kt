package com.rifttracker.loltracker.ui.matchdetail

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import coil.load
import com.rifttracker.loltracker.R
import com.rifttracker.loltracker.domain.model.ParticipantInfo

class ScoreboardAdapter :
    ListAdapter<ParticipantInfo, ScoreboardAdapter.ParticipantViewHolder>(diffCallback) {
    companion object {
        private const val TYPE_ALLY = 0
        private const val TYPE_ENEMY = 1
        private val diffCallback = object : DiffUtil.ItemCallback<ParticipantInfo>() {
            override fun areItemsTheSame(oldItem: ParticipantInfo, newItem: ParticipantInfo) =
                oldItem.puuid == newItem.puuid

            override fun areContentsTheSame(oldItem: ParticipantInfo, newItem: ParticipantInfo) =
                oldItem == newItem
        }
    }

    override fun getItemViewType(position: Int): Int =
        if (getItem(position).isAlly) TYPE_ALLY else TYPE_ENEMY

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ParticipantViewHolder {
        val layout = if (viewType == TYPE_ALLY) {
            R.layout.item_participant_ally
        } else {
            R.layout.item_participant_enemy
        }
        val view = LayoutInflater.from(parent.context).inflate(layout, parent, false)
        return ParticipantViewHolder(view)
    }

    override fun onBindViewHolder(holder: ParticipantViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class ParticipantViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        private val ivChampion: ImageView = view.findViewById(R.id.ivChampion)
        private val tvPlayerName: TextView = view.findViewById(R.id.tvPlayerName)
        private val tvKda: TextView = view.findViewById(R.id.tvKda)

        fun bind(p: ParticipantInfo) {
            tvPlayerName.text = p.summonerName
            tvKda.text = "${p.kills}/${p.deaths}/${p.assists}"
            ivChampion.load(p.championIconUrl)
            itemView.forEachIndexed { index, imagemView ->
                val url = p.itemUrls.getOrNull(index)
                if (url != null) {
                    imagemView.load(url)
                } else {
                    imagemView.setImageDrawable(null)
                }
            }
        }

        private val itemView: List<ImageView> = listOf(
            view.findViewById(R.id.ivItem1),
            view.findViewById(R.id.ivItem2),
            view.findViewById(R.id.ivItem3),
            view.findViewById(R.id.ivItem4),
            view.findViewById(R.id.ivItem5),
            view.findViewById(R.id.ivItem6),
        )
    }
}
