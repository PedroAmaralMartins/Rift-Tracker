package com.rifttracker.loltracker.ui.profile

import androidx.annotation.ColorRes
import androidx.annotation.StringRes
import com.rifttracker.designsystem.R as DsR
import com.rifttracker.loltracker.R

private const val PERCENT = 100

internal object RankUi {

    @StringRes
    fun tierNameRes(tier: String): Int? = when (tier.uppercase()) {
        "IRON" -> R.string.tier_iron
        "BRONZE" -> R.string.tier_bronze
        "SILVER" -> R.string.tier_silver
        "GOLD" -> R.string.tier_gold
        "PLATINUM" -> R.string.tier_platinum
        "EMERALD" -> R.string.tier_emerald
        "DIAMOND" -> R.string.tier_diamond
        "MASTER" -> R.string.tier_master
        "GRANDMASTER" -> R.string.tier_grandmaster
        "CHALLENGER" -> R.string.tier_challenger
        else -> null
    }

    @ColorRes
    fun tierColorRes(tier: String): Int = when (tier.uppercase()) {
        "SILVER" -> DsR.color.rank_silver
        "GOLD" -> DsR.color.rank_gold
        "PLATINUM" -> DsR.color.rank_platinum
        "EMERALD" -> DsR.color.rank_emerald
        "DIAMOND" -> DsR.color.rank_diamond
        else -> DsR.color.rift_on_surface_muted
    }

    fun winRatePercent(wins: Int, losses: Int): Int {
        val total = wins + losses
        return if (total > 0) wins * PERCENT / total else 0
    }
}
