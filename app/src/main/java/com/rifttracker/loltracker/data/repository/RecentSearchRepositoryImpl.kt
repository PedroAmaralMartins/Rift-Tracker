package com.rifttracker.loltracker.data.repository

import com.rifttracker.loltracker.data.local.RecentSearchDao
import com.rifttracker.loltracker.data.local.RecentSearchEntity
import com.rifttracker.loltracker.domain.model.RecentSearch
import com.rifttracker.loltracker.domain.repository.RecentSearchRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class RecentSearchRepositoryImpl(
    private val dao: RecentSearchDao,
) : RecentSearchRepository {
    override fun observeRecent(): Flow<List<RecentSearch>> =
        dao.observeRecent().map { entities ->
            entities.map { entity ->
                RecentSearch(
                    riotId = entity.riotId,
                    searchedAt = entity.searchedAt,
                    profileIconUrl = entity.profileIconUrl,
                    rankTier = entity.rankTier,
                    rankDivision = entity.rankDivision,
                    region = entity.region,
                )
            }
        }

    override suspend fun save(
        riotId: String,
        profileIconUrl: String?,
        rankTier: String?,
        rankDivision: String?,
        region: String,
    ) {
        dao.upsert(
            RecentSearchEntity(
                riotId = riotId,
                searchedAt = System.currentTimeMillis(),
                profileIconUrl = profileIconUrl,
                rankTier = rankTier,
                rankDivision = rankDivision,
                region = region,
            ),
        )
        dao.trimTo(MAX_RECENT_SEARCHES)
    }

    companion object {
        private const val MAX_RECENT_SEARCHES = 10
    }
}
