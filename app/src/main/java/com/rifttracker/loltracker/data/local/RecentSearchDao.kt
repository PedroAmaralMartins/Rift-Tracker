package com.rifttracker.loltracker.data.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface RecentSearchDao {

    @Upsert
    suspend fun upsert(entity: RecentSearchEntity)

    @Query(
        """
        SELECT * FROM recent_searches
        ORDER BY searchedAt DESC, riotId ASC
        LIMIT 10
        """,
    )
    fun observeRecent(): Flow<List<RecentSearchEntity>>

    @Query(
        """
        DELETE FROM recent_searches
        WHERE riotId NOT IN (
            SELECT riotId FROM recent_searches
            ORDER BY searchedAt DESC
            LIMIT :keep
        )
        """,
    )
    suspend fun trimTo(keep: Int)
}
