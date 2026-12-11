package com.example.turniejmobilny.data.local

import com.example.turniejmobilny.data.local.entity.MatchEntity
import com.example.turniejmobilny.data.local.entity.TeamEntity
import com.example.turniejmobilny.data.local.entity.TournamentEntity
import com.example.turniejmobilny.domain.model.Match
import com.example.turniejmobilny.domain.model.Team
import com.example.turniejmobilny.domain.model.Tournament
import java.util.Locale

fun TournamentEntity.toDomain(): Tournament = Tournament(
    id = id,
    name = name,
    discipline = discipline,
    dateIso = dateIso,
    matchDurationMinutes = matchDurationMinutes
)

fun Tournament.toEntity(): TournamentEntity = TournamentEntity(
    id = id,
    name = name.trim(),
    discipline = discipline.trim(),
    dateIso = dateIso.trim(),
    matchDurationMinutes = matchDurationMinutes
)

fun TeamEntity.toDomain(): Team = Team(
    id = id,
    tournamentId = tournamentId,
    name = name
)

fun Team.toEntity(): TeamEntity {
    val trimmed = name.trim()
    return TeamEntity(
        id = id,
        tournamentId = tournamentId,
        name = trimmed,
        normalizedName = trimmed.lowercase(Locale.forLanguageTag("pl-PL"))
    )
}

fun MatchEntity.toDomain(): Match = Match(
    id = id,
    tournamentId = tournamentId,
    homeTeamId = homeTeamId,
    awayTeamId = awayTeamId,
    startTimeEpochMillis = startTimeEpochMillis,
    pitch = pitch,
    status = status,
    homeScore = homeScore,
    awayScore = awayScore
)

fun Match.toEntity(): MatchEntity = MatchEntity(
    id = id,
    tournamentId = tournamentId,
    homeTeamId = homeTeamId,
    awayTeamId = awayTeamId,
    startTimeEpochMillis = startTimeEpochMillis,
    pitch = pitch.trim(),
    status = status,
    homeScore = homeScore,
    awayScore = awayScore
)
