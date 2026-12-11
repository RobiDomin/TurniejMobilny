package com.example.turniejmobilny.domain.validation

import com.example.turniejmobilny.domain.model.Match
import com.example.turniejmobilny.domain.model.MatchStatus
import com.example.turniejmobilny.domain.model.Team
import com.example.turniejmobilny.domain.model.ValidationResult
import java.util.Locale

object MatchValidator {
    const val MAX_PITCH_LENGTH = 60
    private const val MILLIS_PER_MINUTE = 60_000L
    private val polishLocale = Locale.forLanguageTag("pl-PL")

    fun unorderedPair(firstTeamId: Long, secondTeamId: Long): Pair<Long, Long> =
        minOf(firstTeamId, secondTeamId) to maxOf(firstTeamId, secondTeamId)

    fun intervalsOverlap(
        startA: Long,
        endA: Long,
        startB: Long,
        endB: Long
    ): Boolean = startA < endB && startB < endA

    fun validateMatch(
        candidate: Match,
        teams: List<Team>,
        existingMatches: List<Match>,
        matchDurationMinutes: Int,
        excludeMatchId: Long? = null
    ): ValidationResult {
        val durationMillis = matchDurationMinutes * MILLIS_PER_MINUTE
        val validation = validateFixture(
            candidate, teams.associateBy { it.id }, matchDurationMinutes, durationMillis
        )
        if (validation is ValidationResult.Invalid) return validation

        val candidateStart = candidate.startTimeEpochMillis
        val candidateEnd = candidateStart + durationMillis
        val candidatePair = unorderedPair(candidate.homeTeamId, candidate.awayTeamId)
        val normalizedCandidatePitch = normalizePitch(candidate.pitch)

        for (existing in existingMatches) {
            if (existing.id == excludeMatchId || existing.tournamentId != candidate.tournamentId) continue
            if (unorderedPair(existing.homeTeamId, existing.awayTeamId) == candidatePair) return duplicatePair()

            val existingStart = existing.startTimeEpochMillis
            val existingEnd = existingStart.coerceAtMost(Long.MAX_VALUE - durationMillis) + durationMillis
            if (!intervalsOverlap(candidateStart, candidateEnd, existingStart, existingEnd)) continue

            if (normalizePitch(existing.pitch) == normalizedCandidatePitch) {
                return pitchConflict(existing.pitch, matchDurationMinutes)
            }
            if (existing.homeTeamId in candidatePair || existing.awayTeamId in candidatePair) {
                return teamConflict()
            }
        }

        return ValidationResult.Valid
    }

    private fun validateFixture(
        candidate: Match,
        teams: Map<Long, Team>,
        matchDurationMinutes: Int,
        durationMillis: Long
    ): ValidationResult {
        if (candidate.homeTeamId == candidate.awayTeamId) {
            return ValidationResult.Invalid("Drużyna nie może rozegrać meczu z samą sobą.")
        }

        if (teams[candidate.homeTeamId]?.tournamentId != candidate.tournamentId ||
            teams[candidate.awayTeamId]?.tournamentId != candidate.tournamentId
        ) {
            return ValidationResult.Invalid("Obie drużyny muszą należeć do aktywnego turnieju.")
        }

        val trimmedPitch = candidate.pitch.trim()
        if (trimmedPitch.isEmpty()) {
            return ValidationResult.Invalid("Podaj boisko lub miejsce rozegrania meczu.")
        }
        if (trimmedPitch.length > MAX_PITCH_LENGTH) {
            return ValidationResult.Invalid("Nazwa boiska może mieć maksymalnie $MAX_PITCH_LENGTH znaków.")
        }

        if (matchDurationMinutes !in TournamentValidator.MIN_MATCH_DURATION_MINUTES..TournamentValidator.MAX_MATCH_DURATION_MINUTES) {
            return ValidationResult.Invalid("Niepoprawny czas trwania meczu w ustawieniach turnieju.")
        }
        if (candidate.startTimeEpochMillis !in 1L..(Long.MAX_VALUE - durationMillis)) {
            return ValidationResult.Invalid("Wybierz poprawną datę i godzinę spotkania.")
        }

        return validateResultValues(
            homeTeamId = candidate.homeTeamId,
            awayTeamId = candidate.awayTeamId,
            status = candidate.status,
            homeScore = candidate.homeScore,
            awayScore = candidate.awayScore
        )
    }

    private operator fun Pair<Long, Long>.contains(teamId: Long): Boolean =
        teamId == first || teamId == second

    private fun normalizePitch(pitch: String): String = pitch.trim().lowercase(polishLocale)

    private fun duplicatePair() = ValidationResult.Invalid(
        "Te dwie drużyny mają już zaplanowany lub rozegrany mecz w tym turnieju."
    )

    private fun pitchConflict(pitch: String, duration: Int) = ValidationResult.Invalid(
        "Konflikt boiska: na boisku „${pitch.trim()}” w tym przedziale czasowym ($duration min) odbywa się już inny mecz."
    )

    private fun teamConflict() = ValidationResult.Invalid(
        "Konflikt czasowy drużyny: jedna z drużyn ma już zaplanowane inne spotkanie w tym czasie."
    )

    fun validateResultValues(
        homeTeamId: Long,
        awayTeamId: Long,
        status: MatchStatus,
        homeScore: Int?,
        awayScore: Int?
    ): ValidationResult {
        if (homeTeamId == awayTeamId) {
            return ValidationResult.Invalid("Nie można zapisać wyniku dla meczu tej samej drużyny z sobą.")
        }

        return when (status) {
            MatchStatus.SCHEDULED -> {
                if (homeScore != null || awayScore != null) {
                    ValidationResult.Invalid("Dla zaplanowanego meczu wynik nie może być zapisany.")
                } else {
                    ValidationResult.Valid
                }
            }
            MatchStatus.PLAYED -> {
                if (homeScore == null || awayScore == null) {
                    ValidationResult.Invalid("Dla rozegranego meczu należy podać wyniki obu drużyn.")
                } else if (homeScore < 0 || awayScore < 0) {
                    ValidationResult.Invalid("Wynik bramkowy nie może być liczbą ujemną.")
                } else {
                    ValidationResult.Valid
                }
            }
        }
    }

    fun validateEntireSchedule(
        teams: List<Team>,
        matches: List<Match>,
        matchDurationMinutes: Int
    ): ValidationResult {
        val teamsById = teams.associateBy { it.id }
        val durationMillis = matchDurationMinutes * MILLIS_PER_MINUTE
        val pairs = mutableSetOf<Pair<Long, Long>>()
        val endsByPitch = mutableMapOf<Pair<Long, String>, Long>()
        val endsByTeam = mutableMapOf<Long, Long>()
        for (match in matches.sortedBy { it.startTimeEpochMillis }) {
            val result = validateFixture(match, teamsById, matchDurationMinutes, durationMillis)
            if (result is ValidationResult.Invalid) return result
            if (!pairs.add(unorderedPair(match.homeTeamId, match.awayTeamId))) return duplicatePair()

            val pitch = match.tournamentId to normalizePitch(match.pitch)
            val start = match.startTimeEpochMillis
            val end = start + durationMillis
            // Mecze są uporządkowane według początku i mają jednakową długość.
            if (start < endsByPitch.getOrDefault(pitch, 0L)) return pitchConflict(match.pitch, matchDurationMinutes)
            if (start < endsByTeam.getOrDefault(match.homeTeamId, 0L) ||
                start < endsByTeam.getOrDefault(match.awayTeamId, 0L)
            ) return teamConflict()

            endsByPitch[pitch] = end
            endsByTeam[match.homeTeamId] = end
            endsByTeam[match.awayTeamId] = end
        }
        return ValidationResult.Valid
    }
}
