package com.example.turniejmobilny.domain.standings

import com.example.turniejmobilny.domain.model.Match
import com.example.turniejmobilny.domain.model.MatchStatus
import com.example.turniejmobilny.domain.model.Team
import org.junit.Assert.assertEquals
import org.junit.Test

class StandingsCalculatorTest {

    private val calculator = StandingsCalculator()

    @Test
    fun `keeps totals and tie breaking correct beyond maximum single score`() {
        val teams = (1L..4L).map { Team(it, 1L, "Drużyna $it") }
        val matches = listOf(
            Match(1L, 1L, 1L, 3L, 1_000L, "A", MatchStatus.PLAYED, Int.MAX_VALUE, 0),
            Match(2L, 1L, 4L, 1L, 2_000L, "A", MatchStatus.PLAYED, 1, Int.MAX_VALUE),
            Match(3L, 1L, 2L, 3L, 3_000L, "A", MatchStatus.PLAYED, 1, 0),
            Match(4L, 1L, 2L, 4L, 4_000L, "A", MatchStatus.PLAYED, 1, 0)
        )

        val standings = calculator.calculate(teams, matches)
        assertEquals(listOf(1L, 2L, 4L, 3L), standings.map { it.teamId })
        assertEquals(4_294_967_294L, standings.first().goalsFor.toLong())
        assertEquals(4_294_967_293L, standings.first().goalDifference.toLong())
        assertEquals(2_147_483_648L, standings.last().goalsAgainst.toLong())
    }

    @Test
    fun `calculates points for win draw and loss correctly`() {
        val teams = listOf(
            Team(id = 1L, tournamentId = 1L, name = "FC Tychy"),
            Team(id = 2L, tournamentId = 1L, name = "Silesia FC"),
            Team(id = 3L, tournamentId = 1L, name = "Orły")
        )
        val matches = listOf(
            Match(1L, 1L, 1L, 2L, 1_000L, "Boisko A", MatchStatus.PLAYED, 2, 0),
            Match(2L, 1L, 2L, 3L, 2_000L, "Boisko A", MatchStatus.PLAYED, 1, 1)
        )

        val standings = calculator.calculate(teams, matches)

        assertEquals(3, standings.size)
        assertEquals("FC Tychy", standings[0].teamName)
        assertEquals(3L, standings[0].points)
        assertEquals(1, standings[0].wins)
        assertEquals(2L, standings[0].goalDifference)

        assertEquals("Orły", standings[1].teamName)
        assertEquals(1L, standings[1].points)
        assertEquals(1, standings[1].draws)
        assertEquals(0L, standings[1].goalDifference)

        assertEquals("Silesia FC", standings[2].teamName)
        assertEquals(1L, standings[2].points)
        assertEquals(2, standings[2].played)
        assertEquals(1, standings[2].draws)
        assertEquals(1, standings[2].losses)
        assertEquals(-2L, standings[2].goalDifference)
    }

    @Test
    fun `recalculates standings after updating previous match score`() {
        val teams = listOf(
            Team(1L, 1L, "FC Tychy"),
            Team(2L, 1L, "Silesia FC")
        )
        val initial = listOf(
            Match(1L, 1L, 1L, 2L, 1_000L, "Boisko A", MatchStatus.PLAYED, 2, 0)
        )
        val initialTable = calculator.calculate(teams, initial)
        assertEquals("FC Tychy", initialTable[0].teamName)
        assertEquals(3L, initialTable[0].points)

        val corrected = listOf(
            Match(1L, 1L, 1L, 2L, 1_000L, "Boisko A", MatchStatus.PLAYED, 1, 3)
        )
        val updatedTable = calculator.calculate(teams, corrected)
        assertEquals("Silesia FC", updatedTable[0].teamName)
        assertEquals(3L, updatedTable[0].points)
        assertEquals(2L, updatedTable[0].goalDifference)
        assertEquals("FC Tychy", updatedTable[1].teamName)
        assertEquals(0L, updatedTable[1].points)
        assertEquals(-2L, updatedTable[1].goalDifference)
    }

    @Test
    fun `sorts tied points by goal difference then goals for then alphabetical then id`() {
        val teams = listOf(
            Team(10L, 1L, "Delta"),
            Team(5L, 1L, "Alfa"),
            Team(6L, 1L, "Bravo"),
            Team(7L, 1L, "Charlie"),
            Team(8L, 1L, "Echo")
        )
        val matches = listOf(
            // Alfa: 3 pkt, +3 GD, 3 GF
            Match(1L, 1L, 5L, 10L, 1_000L, "A", MatchStatus.PLAYED, 3, 0),
            // Bravo: 3 pkt, +1 GD, 4 GF
            Match(2L, 1L, 6L, 8L, 2_000L, "A", MatchStatus.PLAYED, 4, 3),
            // Charlie: 3 pkt, +1 GD, 2 GF
            Match(3L, 1L, 7L, 10L, 3_000L, "A", MatchStatus.PLAYED, 2, 1)
        )

        val standings = calculator.calculate(teams, matches)
        assertEquals(listOf("Alfa", "Bravo", "Charlie", "Echo", "Delta"), standings.map { it.teamName })
        assertEquals(listOf(1, 2, 3, 4, 5), standings.map { it.position })
    }

    @Test
    fun `sorts identical stats alphabetically and uses team id as final tiebreaker`() {
        val teams = listOf(
            Team(9L, 1L, "United"),
            Team(2L, 1L, "Orły"),
            Team(4L, 1L, "united"),
            Team(1L, 1L, "united")
        )
        val standings = calculator.calculate(teams, emptyList())
        assertEquals(listOf(2L, 1L, 4L, 9L), standings.map { it.teamId })
    }

    @Test
    fun `ignores scheduled matches and reflects team removal`() {
        val teams = listOf(
            Team(1L, 1L, "FC Tychy"),
            Team(2L, 1L, "Silesia FC"),
            Team(3L, 1L, "Orły")
        )
        val matches = listOf(
            Match(1L, 1L, 1L, 2L, 1_000L, "A", MatchStatus.PLAYED, 2, 0),
            Match(2L, 1L, 2L, 3L, 2_000L, "A", MatchStatus.SCHEDULED, null, null)
        )

        val withAllTeams = calculator.calculate(teams, matches)
        assertEquals(0, withAllTeams.first { it.teamId == 3L }.played)
        assertEquals(1, withAllTeams.first { it.teamId == 2L }.played)

        // Po usunięciu drużyny 1 i jej meczu pozostają drużyny 2 i 3 z bilansem 0
        val remainingTeams = teams.filterNot { it.id == 1L }
        val remainingMatches = matches.filterNot { it.homeTeamId == 1L || it.awayTeamId == 1L }
        val afterRemoval = calculator.calculate(remainingTeams, remainingMatches)

        assertEquals(2, afterRemoval.size)
        assertEquals(0, afterRemoval[0].played)
        assertEquals(0L, afterRemoval[0].points)
        assertEquals(0, afterRemoval[1].played)
        assertEquals(0L, afterRemoval[1].points)
    }
}
