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
        if (candidate.homeTeamId == candidate.awayTeamId) {
            return ValidationResult.Invalid("Drużyna nie może rozegrać meczu z samą sobą.")
        }

        val teamIds = teams.map { it.id }.toSet()
        if (candidate.homeTeamId !in teamIds || candidate.awayTeamId !in teamIds) {
            return ValidationResult.Invalid("Obie drużyny muszą należeć do aktywnego turnieju.")
        }

        val trimmedPitch = candidate.pitch.trim()
        if (trimmedPitch.isEmpty()) {
            return ValidationResult.Invalid("Podaj boisko lub miejsce rozegrania meczu.")
        }
        if (trimmedPitch.length > MAX_PITCH_LENGTH) {
            return ValidationResult.Invalid("Nazwa boiska może mieć maksymalnie $MAX_PITCH_LENGTH znaków.")
        }

        if (candidate.startTimeEpochMillis <= 0L) {
            return ValidationResult.Invalid("Wybierz poprawną datę i godzinę spotkania.")
        }

        if (matchDurationMinutes !in TournamentValidator.MIN_MATCH_DURATION_MINUTES..TournamentValidator.MAX_MATCH_DURATION_MINUTES) {
            return ValidationResult.Invalid("Niepoprawny czas trwania meczu w ustawieniach turnieju.")
        }

        val statusValidation = validateResultValues(
            homeTeamId = candidate.homeTeamId,
            awayTeamId = candidate.awayTeamId,
            status = candidate.status,
            homeScore = candidate.homeScore,
            awayScore = candidate.awayScore
        )
        if (statusValidation is ValidationResult.Invalid) {
            return statusValidation
        }

        val durationMillis = matchDurationMinutes * MILLIS_PER_MINUTE
        val candidateStart = candidate.startTimeEpochMillis
        val candidateEnd = candidateStart + durationMillis
        val candidatePair = unorderedPair(candidate.homeTeamId, candidate.awayTeamId)
        val normalizedCandidatePitch = trimmedPitch.lowercase(polishLocale)

        for (existing in existingMatches) {
            if (excludeMatchId != null && existing.id == excludeMatchId) continue

            if (unorderedPair(existing.homeTeamId, existing.awayTeamId) == candidatePair) {
                return ValidationResult.Invalid(
                    "Te dwie drużyny mają już zaplanowany lub rozegrany mecz w tym turnieju."
                )
            }

            val existingStart = existing.startTimeEpochMillis
            val existingEnd = existingStart + durationMillis
            if (!intervalsOverlap(candidateStart, candidateEnd, existingStart, existingEnd)) {
                continue
            }

            val normalizedExistingPitch = existing.pitch.trim().lowercase(polishLocale)
            if (normalizedExistingPitch == normalizedCandidatePitch) {
                return ValidationResult.Invalid(
                    "Konflikt boiska: na boisku „${existing.pitch.trim()}” w tym przedziale czasowym ($matchDurationMinutes min) odbywa się już inny mecz."
                )
            }

            val sharesTeam = existing.homeTeamId == candidate.homeTeamId ||
                existing.homeTeamId == candidate.awayTeamId ||
                existing.awayTeamId == candidate.homeTeamId ||
                existing.awayTeamId == candidate.awayTeamId
            if (sharesTeam) {
                return ValidationResult.Invalid(
                    "Konflikt czasowy drużyny: jedna z drużyn ma już zaplanowane inne spotkanie w tym czasie."
                )
            }
        }

        return ValidationResult.Valid
    }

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
        val checked = mutableListOf<Match>()
        for (match in matches) {
            val result = validateMatch(
                candidate = match,
                teams = teams,
                existingMatches = checked,
                matchDurationMinutes = matchDurationMinutes,
                excludeMatchId = null
            )
            if (result is ValidationResult.Invalid) {
                return result
            }
            checked.add(match)
        }
        return ValidationResult.Valid
    }
}
