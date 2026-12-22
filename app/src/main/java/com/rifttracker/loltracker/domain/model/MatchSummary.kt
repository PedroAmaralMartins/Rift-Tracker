package com.rifttracker.loltracker.domain.model

data class MatchSummary(
    val id: String,
    val championName: String,
    val championIconUrl: String,
    val win: Boolean,
    val kills: Int,
    val deaths: Int,
    val assists: Int,
    val durationSeconds: Long,
    val playedAt: Long,
    val itemUrls: List<String?>,
)
