package com.example.turniejmobilny.util

import com.example.turniejmobilny.domain.model.MatchStatus
import com.example.turniejmobilny.domain.model.MatchWithTeams
import com.example.turniejmobilny.domain.model.StandingsRow
import com.example.turniejmobilny.domain.model.Tournament
import java.time.ZoneId

object ShareFormatter {
    fun formatStandingsText(
        tournament: Tournament,
        standings: List<StandingsRow>
    ): String = buildString {
        appendLine("${tournament.name} (${tournament.discipline}) – Tabela ligowa")
        appendLine("Data turnieju: ${DateTimeFormatterUtil.formatIsoDateToPolish(tournament.dateIso)}")
        appendLine()
        if (standings.isEmpty()) {
            append("Brak drużyn w tabeli ligowej.")
            return@buildString
        }
        standings.forEach { row ->
            val diffFormatted = if (row.goalDifference > 0) "+${row.goalDifference}" else "${row.goalDifference}"
            appendLine(
                "${row.position}. ${row.teamName} | M:${row.played} W:${row.wins} R:${row.draws} P:${row.losses} | Bramki ${row.goalsFor}:${row.goalsAgainst} ($diffFormatted) | ${row.points} pkt"
            )
        }
    }.trimEnd()

    fun formatScheduleText(
        tournament: Tournament,
        matches: List<MatchWithTeams>,
        zoneId: ZoneId = ZoneId.systemDefault()
    ): String = buildString {
        appendLine("${tournament.name} (${tournament.discipline}) – Terminarz")
        appendLine("Data turnieju: ${DateTimeFormatterUtil.formatIsoDateToPolish(tournament.dateIso)}")
        appendLine()
        if (matches.isEmpty()) {
            append("Brak zaplanowanych spotkań.")
            return@buildString
        }
        matches.forEach { item ->
            val match = item.match
            val dateTime = DateTimeFormatterUtil.formatEpochDateTime(match.startTimeEpochMillis, zoneId)
            val confrontation = if (match.status == MatchStatus.PLAYED && match.homeScore != null && match.awayScore != null) {
                "${item.homeTeamName} ${match.homeScore} : ${match.awayScore} ${item.awayTeamName} (Rozegrany)"
            } else {
                "${item.homeTeamName} vs ${item.awayTeamName} (Zaplanowany)"
            }
            appendLine("- $dateTime | ${match.pitch} | $confrontation")
        }
    }.trimEnd()
}
