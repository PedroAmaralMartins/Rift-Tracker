package com.rifttracker.loltracker.core.util

object DDragonUrls {
    private const val BASE = "https://ddragon.leagueoflegends.com/cdn"

    fun profileIcon(version: String, iconId: Int): String =
        "$BASE/$version/img/profileicon/$iconId.png"

    fun championIcon(version: String, championId: String): String =
        "$BASE/$version/img/champion/$championId.png"

    fun item(version: String, itemId: Int): String =
        "$BASE/$version/img/item/$itemId.png"
}
