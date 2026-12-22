package com.rifttracker.loltracker.domain.repository

import com.rifttracker.loltracker.domain.model.RecentSearch
import kotlinx.coroutines.flow.Flow

interface RecentSearchRepository {
    fun observeRecent(): Flow<List<RecentSearch>>
    suspend fun save(
        riotId: String,
        profileIconUrl: String?,
        rankTier: String?,
        rankDivision: String?,
        region: String,
    )
}
