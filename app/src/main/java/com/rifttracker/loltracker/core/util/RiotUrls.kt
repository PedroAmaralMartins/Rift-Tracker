package com.rifttracker.loltracker.core.util

import android.net.Uri
import com.rifttracker.loltracker.domain.model.RiotRegion

object RiotUrls {
    fun accountByRiotId(region: RiotRegion, gameName: String, tagLine: String): String =
        "${regionalBase(region)}/riot/account/v1/accounts/by-riot-id/" +
            "${Uri.encode(gameName)}/${Uri.encode(tagLine)}"

    fun summonerByPuuid(region: RiotRegion, puuid: String): String =
        "${platformBase(region)}/lol/summoner/v4/summoners/by-puuid/$puuid"

    fun leagueByPuuid(region: RiotRegion, puuid: String): String =
        "${platformBase(region)}/lol/league/v4/entries/by-puuid/$puuid"

    fun matchIdsByPuuid(region: RiotRegion, puuid: String): String =
        "${regionalBase(region)}/lol/match/v5/matches/by-puuid/$puuid/ids"

    fun matchById(region: RiotRegion, matchId: String): String =
        "${regionalBase(region)}/lol/match/v5/matches/$matchId"

    private fun regionalBase(region: RiotRegion): String =
        "https://${region.regionalHost}.api.riotgames.com"

    private fun platformBase(region: RiotRegion): String =
        "https://${region.platformHost}.api.riotgames.com"
}
