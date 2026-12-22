package com.rifttracker.loltracker.domain.model

data class RecentSearch(
    val riotId: String,
    val searchedAt: Long,
    val profileIconUrl: String? = null,
    val rankTier: String? = null,
    val rankDivision: String? = null,
    val region: String = RiotRegion.BR.name,
)
