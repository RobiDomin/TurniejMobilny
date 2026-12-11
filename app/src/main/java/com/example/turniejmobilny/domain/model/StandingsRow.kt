package com.example.turniejmobilny.domain.model

data class StandingsRow(
    val position: Int,
    val teamId: Long,
    val teamName: String,
    val played: Int,
    val wins: Int,
    val draws: Int,
    val losses: Int,
    val goalsFor: Long,
    val goalsAgainst: Long,
    val goalDifference: Long,
    val points: Long
)
