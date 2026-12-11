package com.example.turniejmobilny.domain.standings

import com.example.turniejmobilny.domain.model.Match
import com.example.turniejmobilny.domain.model.MatchStatus
import com.example.turniejmobilny.domain.model.StandingsRow
import com.example.turniejmobilny.domain.model.Team
import java.text.Collator
import java.util.Locale

class StandingsCalculator {

    private val polishCollator: Collator = Collator.getInstance(Locale.forLanguageTag("pl-PL")).apply {
        strength = Collator.SECONDARY
    }

    fun calculate(teams: List<Team>, matches: List<Match>): List<StandingsRow> {
        if (teams.isEmpty()) return emptyList()

        val statsByTeamId = teams.associate { team ->
            team.id to MutableTeamStats(teamId = team.id, teamName = team.name)
        }

        for (match in matches) {
            if (match.status != MatchStatus.PLAYED) continue
            if (match.homeTeamId == match.awayTeamId) continue

            val homeScore = match.homeScore ?: continue
            val awayScore = match.awayScore ?: continue
            if (homeScore < 0 || awayScore < 0) continue

            val homeStats = statsByTeamId[match.homeTeamId] ?: continue
            val awayStats = statsByTeamId[match.awayTeamId] ?: continue

            homeStats.played += 1
            awayStats.played += 1
            homeStats.goalsFor += homeScore
            homeStats.goalsAgainst += awayScore
            awayStats.goalsFor += awayScore
            awayStats.goalsAgainst += homeScore

            when {
                homeScore > awayScore -> {
                    homeStats.wins += 1
                    homeStats.points += POINTS_WIN
                    awayStats.losses += 1
                    awayStats.points += POINTS_LOSS
                }
                homeScore < awayScore -> {
                    awayStats.wins += 1
                    awayStats.points += POINTS_WIN
                    homeStats.losses += 1
                    homeStats.points += POINTS_LOSS
                }
                else -> {
                    homeStats.draws += 1
                    awayStats.draws += 1
                    homeStats.points += POINTS_DRAW
                    awayStats.points += POINTS_DRAW
                }
            }
        }

        val sorted = statsByTeamId.values.sortedWith { a, b ->
            compareByDescending<MutableTeamStats> { it.points }
                .thenByDescending { it.goalDifference }
                .thenByDescending { it.goalsFor }
                .thenComparator { left, right ->
                    polishCollator.compare(left.teamName, right.teamName)
                }
                .thenBy { it.teamId }
                .compare(a, b)
        }

        return sorted.mapIndexed { index, stats ->
            StandingsRow(
                position = index + 1,
                teamId = stats.teamId,
                teamName = stats.teamName,
                played = stats.played,
                wins = stats.wins,
                draws = stats.draws,
                losses = stats.losses,
                goalsFor = stats.goalsFor,
                goalsAgainst = stats.goalsAgainst,
                goalDifference = stats.goalDifference,
                points = stats.points
            )
        }
    }

    private data class MutableTeamStats(
        val teamId: Long,
        val teamName: String,
        var played: Int = 0,
        var wins: Int = 0,
        var draws: Int = 0,
        var losses: Int = 0,
        var goalsFor: Int = 0,
        var goalsAgainst: Int = 0,
        var points: Int = 0
    ) {
        val goalDifference: Int
            get() = goalsFor - goalsAgainst
    }

    companion object {
        const val POINTS_WIN = 3
        const val POINTS_DRAW = 1
        const val POINTS_LOSS = 0
    }
}
