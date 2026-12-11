package com.example.turniejmobilny.domain.model

data class Match(
    val id: Long = 0L,
    val tournamentId: Long,
    val homeTeamId: Long,
    val awayTeamId: Long,
    val startTimeEpochMillis: Long,
    val pitch: String,
    val status: MatchStatus,
    val homeScore: Int? = null,
    val awayScore: Int? = null
)
