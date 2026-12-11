package com.example.turniejmobilny.domain.validation

import com.example.turniejmobilny.domain.model.Match
import com.example.turniejmobilny.domain.model.MatchStatus
import com.example.turniejmobilny.domain.model.Team
import com.example.turniejmobilny.domain.model.ValidationResult
import org.junit.Assert.assertTrue
import org.junit.Test

class MatchValidatorTest {

    private val teams = listOf(
        Team(1L, 1L, "FC Tychy"),
        Team(2L, 1L, "Silesia FC"),
        Team(3L, 1L, "Orły"),
        Team(4L, 1L, "United")
    )

    private val baseTime = 1_700_000_000_000L
    private val oneMinute = 60_000L

    @Test
    fun `rejects match whose end exceeds timestamp range`() {
        val match = Match(1L, 1L, 1L, 2L, Long.MAX_VALUE, "Boisko A", MatchStatus.SCHEDULED)
        assertTrue(MatchValidator.validateMatch(match, teams, emptyList(), 60) is ValidationResult.Invalid)
    }

    @Test
    fun `rejects team from another tournament even in a mixed input list`() {
        val mixedTeams = teams.map { if (it.id == 2L) it.copy(tournamentId = 20L) else it }
        val match = Match(1L, 1L, 1L, 2L, baseTime, "Boisko A", MatchStatus.SCHEDULED)
        assertTrue(MatchValidator.validateMatch(match, mixedTeams, emptyList(), 60) is ValidationResult.Invalid)
    }

    @Test
    fun `checks reverse order and midnight conflicts while allowing exact boundary and self edit`() {
        val start = java.time.Instant.parse("2026-07-01T23:30:00Z").toEpochMilli()
        val first = Match(1L, 1L, 1L, 2L, start, "Boisko A", MatchStatus.SCHEDULED)
        val second = Match(2L, 1L, 3L, 4L, start + 40 * oneMinute, " boisko a ", MatchStatus.SCHEDULED)
        assertTrue(MatchValidator.validateEntireSchedule(teams, listOf(second, first), 60) is ValidationResult.Invalid)
        assertTrue(MatchValidator.validateEntireSchedule(teams, listOf(first.copy(id = 3L, homeTeamId = 3L, awayTeamId = 4L), first), 60) is ValidationResult.Invalid)
        val adjacent = second.copy(startTimeEpochMillis = start + 60 * oneMinute)
        assertTrue(MatchValidator.validateEntireSchedule(teams, listOf(adjacent, first), 60) is ValidationResult.Valid)
        assertTrue(MatchValidator.validateMatch(first, teams, listOf(first, adjacent), 60, excludeMatchId = first.id) is ValidationResult.Valid)
        assertTrue(MatchValidator.validateMatch(first.copy(pitch = "   "), teams, emptyList(), 60) is ValidationResult.Invalid)
    }

    @Test
    fun `rejects match of a team against itself`() {
        val match = Match(1L, 1L, 1L, 1L, baseTime, "Boisko A", MatchStatus.SCHEDULED)
        val result = MatchValidator.validateMatch(match, teams, emptyList(), 60)
        assertTrue(result is ValidationResult.Invalid)
    }

    @Test
    fun `rejects duplicate team pair regardless of home and away order`() {
        val existing = listOf(
            Match(1L, 1L, 1L, 2L, baseTime, "Boisko A", MatchStatus.SCHEDULED)
        )
        val reversedPair = Match(2L, 1L, 2L, 1L, baseTime + 120 * oneMinute, "Boisko B", MatchStatus.SCHEDULED)
        val result = MatchValidator.validateMatch(reversedPair, teams, existing, 60)
        assertTrue(result is ValidationResult.Invalid)
    }

    @Test
    fun `rejects overlapping matches on the same pitch`() {
        val existing = listOf(
            Match(1L, 1L, 1L, 2L, baseTime, "Boisko A", MatchStatus.SCHEDULED)
        )
        val overlapping = Match(2L, 1L, 3L, 4L, baseTime + 30 * oneMinute, "boisko a", MatchStatus.SCHEDULED)
        val result = MatchValidator.validateMatch(overlapping, teams, existing, 60)
        assertTrue(result is ValidationResult.Invalid)
    }

    @Test
    fun `rejects team playing two overlapping matches on different pitches`() {
        val existing = listOf(
            Match(1L, 1L, 1L, 2L, baseTime, "Boisko A", MatchStatus.SCHEDULED)
        )
        val overlappingTeam = Match(2L, 1L, 1L, 3L, baseTime + 45 * oneMinute, "Boisko B", MatchStatus.SCHEDULED)
        val result = MatchValidator.validateMatch(overlappingTeam, teams, existing, 60)
        assertTrue(result is ValidationResult.Invalid)
    }

    @Test
    fun `allows match starting exactly when previous match ends`() {
        val existing = listOf(
            Match(1L, 1L, 1L, 2L, baseTime, "Boisko A", MatchStatus.SCHEDULED)
        )
        val backToBack = Match(2L, 1L, 1L, 3L, baseTime + 60 * oneMinute, "Boisko A", MatchStatus.SCHEDULED)
        val result = MatchValidator.validateMatch(backToBack, teams, existing, 60)
        assertTrue(result is ValidationResult.Valid)
    }

    @Test
    fun `rejects negative score and score on scheduled match`() {
        val negative = MatchValidator.validateResultValues(1L, 2L, MatchStatus.PLAYED, -1, 2)
        assertTrue(negative is ValidationResult.Invalid)

        val scheduledWithScore = MatchValidator.validateResultValues(1L, 2L, MatchStatus.SCHEDULED, 1, 0)
        assertTrue(scheduledWithScore is ValidationResult.Invalid)

        val validPlayed = MatchValidator.validateResultValues(1L, 2L, MatchStatus.PLAYED, 0, 3)
        assertTrue(validPlayed is ValidationResult.Valid)
    }

    @Test
    fun `revalidates schedule when increasing match duration creates conflict`() {
        val matches = listOf(
            Match(1L, 1L, 1L, 2L, baseTime, "Boisko A", MatchStatus.SCHEDULED),
            Match(2L, 1L, 3L, 4L, baseTime + 60 * oneMinute, "Boisko A", MatchStatus.SCHEDULED)
        )
        assertTrue(MatchValidator.validateEntireSchedule(teams, matches, 60) is ValidationResult.Valid)
        assertTrue(MatchValidator.validateEntireSchedule(teams, matches, 75) is ValidationResult.Invalid)
    }
}
