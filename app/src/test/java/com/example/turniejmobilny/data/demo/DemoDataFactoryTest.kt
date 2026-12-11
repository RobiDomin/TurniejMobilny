package com.example.turniejmobilny.data.demo

import com.example.turniejmobilny.domain.model.MatchStatus
import com.example.turniejmobilny.domain.model.ValidationResult
import com.example.turniejmobilny.domain.standings.StandingsCalculator
import com.example.turniejmobilny.domain.validation.MatchValidator
import com.example.turniejmobilny.domain.validation.TournamentValidator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class DemoDataFactoryTest {

    @Test
    fun `demo dataset satisfies all domain rules and standings calculations`() {
        val dataset = DemoDataFactory.create(LocalDate.of(2026, 6, 20))

        assertEquals("Puchar Miasta", dataset.tournament.name)
        assertEquals(4, dataset.teams.size)
        assertEquals(6, dataset.matches.size)

        assertTrue(
            TournamentValidator.validate(
                dataset.tournament.name,
                dataset.tournament.discipline,
                dataset.tournament.dateIso,
                dataset.tournament.matchDurationMinutes
            ) is ValidationResult.Valid
        )

        assertTrue(
            MatchValidator.validateEntireSchedule(
                teams = dataset.teams,
                matches = dataset.matches,
                matchDurationMinutes = dataset.tournament.matchDurationMinutes
            ) is ValidationResult.Valid
        )

        assertTrue(dataset.matches.any { it.status == MatchStatus.SCHEDULED })
        assertTrue(dataset.matches.any {
            it.status == MatchStatus.PLAYED && it.homeScore == it.awayScore
        })
        assertTrue(dataset.matches.any {
            it.status == MatchStatus.PLAYED && it.homeScore != it.awayScore
        })

        val standings = StandingsCalculator().calculate(dataset.teams, dataset.matches)
        assertEquals(4, standings.size)
        assertEquals("FC Tychy", standings[0].teamName)
        assertEquals(6L, standings[0].points)
        assertEquals("United", standings[1].teamName)
        assertEquals(4L, standings[1].points)
    }
}
