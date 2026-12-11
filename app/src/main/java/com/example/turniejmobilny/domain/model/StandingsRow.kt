package com.example.turniejmobilny.domain.model

data class StandingsRow(
    val position: Int,
    val teamId: Long,
    val teamName: String,
    val played: Int,
    val wins: Int,
    val draws: Int,
    val losses: Int,
    val goalsFor: Int,
    val goalsAgainst: Int,
    val goalDifference: Int,
    val points: Int
)
