package com.rifttracker.loltracker.ui.profile

import com.rifttracker.loltracker.domain.model.MatchSummary
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MatchDiffCallbackTest {

    private val diffCallback = MatchDiffCallback()

    private fun matchSummary(
        id: String = "match-1",
        kills: Int = 5,
        deaths: Int = 2,
        assists: Int = 7,
    ) = MatchSummary(
        id = id,
        championName = "Ahri",
        championIconUrl = "https://ddragon.leagueoflegends.com/cdn/15.1.1/img/champion/Ahri.png",
        win = true,
        kills = kills,
        deaths = deaths,
        assists = assists,
        durationSeconds = 1_800L,
        playedAt = 1_700_000_000L,
        itemUrls = listOf("1001", null, "1033"),
    )

    @Test
    fun `Same match id makes areItemsTheSame return true even when content changes`() {
        val oldItem = matchSummary()
        val newItem = matchSummary(kills = 9)

        assertTrue(diffCallback.areItemsTheSame(oldItem, newItem))
    }

    @Test
    fun `Different match ids make areItemsTheSame return false`() {
        val oldItem = matchSummary(id = "match-1")
        val newItem = matchSummary(id = "match-2")

        assertFalse(diffCallback.areItemsTheSame(oldItem, newItem))
    }

    @Test
    fun `Same match with a different KDA makes areContentsTheSame return false`() {
        val oldItem = matchSummary()
        val newItem = matchSummary(assists = 11)

        assertFalse(diffCallback.areContentsTheSame(oldItem, newItem))
    }

    @Test
    fun `Identical matches make areContentsTheSame return true`() {
        val oldItem = matchSummary()
        val newItem = matchSummary()

        assertTrue(diffCallback.areContentsTheSame(oldItem, newItem))
    }
}
