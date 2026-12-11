package com.example.turniejmobilny.backup

import com.example.turniejmobilny.data.demo.DemoDataFactory
import com.example.turniejmobilny.domain.model.MatchStatus
import com.example.turniejmobilny.domain.model.ValidationResult
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class BackupValidatorTest {

    private fun validBackup(): TournamentBackup {
        val demo = DemoDataFactory.create(LocalDate.of(2026, 6, 20))
        return TournamentBackup(
            schemaVersion = TournamentBackup.CURRENT_SCHEMA_VERSION,
            exportedAt = "2026-06-20T09:00:00Z",
            tournament = BackupTournament(
                name = demo.tournament.name,
                discipline = demo.tournament.discipline,
                dateIso = demo.tournament.dateIso,
                matchDurationMinutes = demo.tournament.matchDurationMinutes
            ),
            teams = demo.teams.map { BackupTeam(it.id, it.name) },
            matches = demo.matches.map {
                BackupMatch(
                    id = it.id,
                    homeTeamId = it.homeTeamId,
                    awayTeamId = it.awayTeamId,
                    startTimeEpochMillis = it.startTimeEpochMillis,
                    pitch = it.pitch,
                    status = it.status,
                    homeScore = it.homeScore,
                    awayScore = it.awayScore
                )
            }
        )
    }

    @Test
    fun `round-trip serialization and validation succeeds for valid backup`() {
        val original = validBackup()
        val json = BackupJsonSerializer.serialize(original)
        val parsed = BackupJsonSerializer.deserialize(json)

        assertTrue(parsed is BackupParseResult.Success)
        val backup = (parsed as BackupParseResult.Success).backup
        assertEquals(original, backup)
        assertTrue(BackupValidator.validate(backup) is ValidationResult.Valid)
    }

    @Test
    fun `rejects malformed json and missing fields`() {
        assertTrue(BackupJsonSerializer.deserialize("{bad json") is BackupParseResult.Error)
        assertTrue(BackupJsonSerializer.deserialize("{}") is BackupParseResult.Error)
    }

    @Test
    fun `rejects unsupported schema version`() {
        val bad = validBackup().copy(schemaVersion = 99)
        assertTrue(BackupValidator.validate(bad) is ValidationResult.Invalid)
    }

    @Test
    fun `rejects negative score and unknown team foreign key`() {
        val original = validBackup()
        val withNegativeScore = original.copy(
            matches = original.matches.mapIndexed { idx, m ->
                if (idx == 0) m.copy(homeScore = -2) else m
            }
        )
        assertTrue(BackupValidator.validate(withNegativeScore) is ValidationResult.Invalid)

        val withUnknownTeam = original.copy(
            matches = original.matches.mapIndexed { idx, m ->
                if (idx == 0) m.copy(awayTeamId = 999L) else m
            }
        )
        assertTrue(BackupValidator.validate(withUnknownTeam) is ValidationResult.Invalid)
    }

    @Test
    fun `rejects scheduled match with score and duplicate match pair`() {
        val original = validBackup()
        val badScheduled = original.copy(
            matches = original.matches.mapIndexed { idx, m ->
                if (idx == 4) m.copy(status = MatchStatus.SCHEDULED, homeScore = 1, awayScore = 0) else m
            }
        )
        assertTrue(BackupValidator.validate(badScheduled) is ValidationResult.Invalid)

        val duplicatePair = original.copy(
            matches = original.matches + original.matches.first().copy(
                id = 99L,
                homeTeamId = original.matches.first().awayTeamId,
                awayTeamId = original.matches.first().homeTeamId,
                startTimeEpochMillis = original.matches.last().startTimeEpochMillis + 3_600_000L
            )
        )
        assertTrue(BackupValidator.validate(duplicatePair) is ValidationResult.Invalid)
    }
}
