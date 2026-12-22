package com.rifttracker.loltracker.domain.model

enum class RiotRegion(
    val platformHost: String,
    val regionalHost: String,
    val label: String,
) {
    BR("br1", "americas", "BR"),
    NA("na1", "americas", "NA"),
    EUW("euw1", "europe", "EUW"),
    EUNE("eun1", "europe", "EUNE"),
    KR("kr", "asia", "KR"),
    LAN("la1", "americas", "LAN"),
    LAS("la2", "americas", "LAS"),
    JP("jp1", "asia", "JP"),
    OCE("oc1", "sea", "OCE");

    companion object {
        val DEFAULT = BR

        fun fromName(name: String?): RiotRegion =
            entries.firstOrNull { it.name == name } ?: DEFAULT
    }
}
