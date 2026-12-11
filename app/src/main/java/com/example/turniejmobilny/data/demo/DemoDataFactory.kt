package com.example.turniejmobilny.data.demo

import com.example.turniejmobilny.domain.model.Match
import com.example.turniejmobilny.domain.model.MatchStatus
import com.example.turniejmobilny.domain.model.Team
import com.example.turniejmobilny.domain.model.Tournament
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId

data class DemoTournamentDataset(
    val tournament: Tournament,
    val teams: List<Team>,
    val matches: List<Match>
)

object DemoDataFactory {
    fun create(
        baseDate: LocalDate = LocalDate.now(),
        zoneId: ZoneId = ZoneId.systemDefault()
    ): DemoTournamentDataset {
        val tournament = Tournament(
            id = 1L,
            name = "Puchar Miasta",
            discipline = "Piłka nożna",
            dateIso = baseDate.toString(),
            matchDurationMinutes = Tournament.DEFAULT_MATCH_DURATION_MINUTES
        )

        val teams = listOf(
            Team(id = 1L, tournamentId = 1L, name = "FC Tychy"),
            Team(id = 2L, tournamentId = 1L, name = "Silesia FC"),
            Team(id = 3L, tournamentId = 1L, name = "Orły"),
            Team(id = 4L, tournamentId = 1L, name = "United")
        )

        fun timeAt(hour: Int, minute: Int): Long =
            baseDate.atTime(LocalTime.of(hour, minute))
                .atZone(zoneId)
                .toInstant()
                .toEpochMilli()

        val matches = listOf(
            Match(
                id = 1L,
                tournamentId = 1L,
                homeTeamId = 1L,
                awayTeamId = 2L,
                startTimeEpochMillis = timeAt(10, 0),
                pitch = "Boisko A",
                status = MatchStatus.PLAYED,
                homeScore = 2,
                awayScore = 1
            ),
            Match(
                id = 2L,
                tournamentId = 1L,
                homeTeamId = 3L,
                awayTeamId = 4L,
                startTimeEpochMillis = timeAt(10, 0),
                pitch = "Boisko B",
                status = MatchStatus.PLAYED,
                homeScore = 1,
                awayScore = 1
            ),
            Match(
                id = 3L,
                tournamentId = 1L,
                homeTeamId = 1L,
                awayTeamId = 3L,
                startTimeEpochMillis = timeAt(11, 0),
                pitch = "Boisko A",
                status = MatchStatus.PLAYED,
                homeScore = 3,
                awayScore = 0
            ),
            Match(
                id = 4L,
                tournamentId = 1L,
                homeTeamId = 2L,
                awayTeamId = 4L,
                startTimeEpochMillis = timeAt(11, 0),
                pitch = "Boisko B",
                status = MatchStatus.PLAYED,
                homeScore = 0,
                awayScore = 2
            ),
            Match(
                id = 5L,
                tournamentId = 1L,
                homeTeamId = 1L,
                awayTeamId = 4L,
                startTimeEpochMillis = timeAt(12, 0),
                pitch = "Boisko A",
                status = MatchStatus.SCHEDULED,
                homeScore = null,
                awayScore = null
            ),
            Match(
                id = 6L,
                tournamentId = 1L,
                homeTeamId = 2L,
                awayTeamId = 3L,
                startTimeEpochMillis = timeAt(12, 0),
                pitch = "Boisko B",
                status = MatchStatus.SCHEDULED,
                homeScore = null,
                awayScore = null
            )
        )

        return DemoTournamentDataset(
            tournament = tournament,
            teams = teams,
            matches = matches
        )
    }
}
