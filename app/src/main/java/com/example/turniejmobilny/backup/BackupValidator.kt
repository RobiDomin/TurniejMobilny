package com.example.turniejmobilny.backup

import com.example.turniejmobilny.domain.model.Match
import com.example.turniejmobilny.domain.model.Team
import com.example.turniejmobilny.domain.model.ValidationResult
import com.example.turniejmobilny.domain.validation.MatchValidator
import com.example.turniejmobilny.domain.validation.TeamValidator
import com.example.turniejmobilny.domain.validation.TournamentValidator

object BackupValidator {

    fun validate(backup: TournamentBackup): ValidationResult {
        if (backup.schemaVersion != TournamentBackup.CURRENT_SCHEMA_VERSION) {
            return ValidationResult.Invalid(
                "Nieobsługiwana wersja schematu kopii zapasowej: ${backup.schemaVersion}."
            )
        }

        val tournamentResult = TournamentValidator.validate(
            name = backup.tournament.name,
            discipline = backup.tournament.discipline,
            dateIso = backup.tournament.dateIso,
            matchDurationMinutes = backup.tournament.matchDurationMinutes
        )
        if (tournamentResult is ValidationResult.Invalid) {
            return tournamentResult
        }

        val seenTeamIds = mutableSetOf<Long>()
        val seenTeamNames = mutableSetOf<String>()
        val validatedTeams = mutableListOf<Team>()
        for (team in backup.teams) {
            if (team.id <= 0L) {
                return ValidationResult.Invalid("Niepoprawny identyfikator drużyny w kopii zapasowej (${team.id}).")
            }
            if (!seenTeamIds.add(team.id)) {
                return ValidationResult.Invalid("Zduplikowany identyfikator drużyny w kopii zapasowej (${team.id}).")
            }
            val teamResult = TeamValidator.validate(team.name, existingTeams = emptyList())
            if (teamResult is ValidationResult.Invalid) {
                return teamResult
            }
            if (!seenTeamNames.add(TeamValidator.normalizeName(team.name))) {
                return ValidationResult.Invalid("Drużyna o nazwie „${team.name.trim()}” już istnieje w tym turnieju.")
            }
            validatedTeams.add(
                Team(
                    id = team.id,
                    tournamentId = 1L,
                    name = team.name.trim()
                )
            )
        }

        val seenMatchIds = mutableSetOf<Long>()
        val domainMatches = mutableListOf<Match>()
        for (match in backup.matches) {
            if (match.id <= 0L) {
                return ValidationResult.Invalid("Niepoprawny identyfikator meczu w kopii zapasowej (${match.id}).")
            }
            if (!seenMatchIds.add(match.id)) {
                return ValidationResult.Invalid("Zduplikowany identyfikator meczu w kopii zapasowej (${match.id}).")
            }
            domainMatches.add(
                Match(
                    id = match.id,
                    tournamentId = 1L,
                    homeTeamId = match.homeTeamId,
                    awayTeamId = match.awayTeamId,
                    startTimeEpochMillis = match.startTimeEpochMillis,
                    pitch = match.pitch.trim(),
                    status = match.status,
                    homeScore = match.homeScore,
                    awayScore = match.awayScore
                )
            )
        }

        return MatchValidator.validateEntireSchedule(
            teams = validatedTeams,
            matches = domainMatches,
            matchDurationMinutes = backup.tournament.matchDurationMinutes
        )
    }
}
