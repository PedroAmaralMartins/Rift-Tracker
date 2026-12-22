package com.rifttracker.loltracker.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.rifttracker.loltracker.domain.model.RiotRegion

@Entity(tableName = "recent_searches")
data class RecentSearchEntity(
    @PrimaryKey val riotId: String,
    val searchedAt: Long,
    val profileIconUrl: String? = null,
    val rankTier: String? = null,
    val rankDivision: String? = null,
    val region: String = RiotRegion.BR.name,
)
