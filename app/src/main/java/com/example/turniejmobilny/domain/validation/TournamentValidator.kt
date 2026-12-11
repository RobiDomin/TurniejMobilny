package com.example.turniejmobilny.domain.validation

import com.example.turniejmobilny.domain.model.ValidationResult
import java.time.LocalDate
import java.time.format.DateTimeParseException

object TournamentValidator {
    const val MAX_NAME_LENGTH = 80
    const val MAX_DISCIPLINE_LENGTH = 50
    const val MIN_MATCH_DURATION_MINUTES = 10
    const val MAX_MATCH_DURATION_MINUTES = 240

    fun validate(
        name: String,
        discipline: String,
        dateIso: String,
        matchDurationMinutes: Int
    ): ValidationResult {
        val trimmedName = name.trim()
        if (trimmedName.isEmpty()) {
            return ValidationResult.Invalid("Nazwa turnieju nie może być pusta.")
        }
        if (trimmedName.length > MAX_NAME_LENGTH) {
            return ValidationResult.Invalid("Nazwa turnieju może mieć maksymalnie $MAX_NAME_LENGTH znaków.")
        }

        val trimmedDiscipline = discipline.trim()
        if (trimmedDiscipline.isEmpty()) {
            return ValidationResult.Invalid("Dyscyplina sportowa nie może być pusta.")
        }
        if (trimmedDiscipline.length > MAX_DISCIPLINE_LENGTH) {
            return ValidationResult.Invalid("Dyscyplina może mieć maksymalnie $MAX_DISCIPLINE_LENGTH znaków.")
        }

        if (!isValidIsoDate(dateIso.trim())) {
            return ValidationResult.Invalid("Data turnieju musi mieć poprawny format RRRR-MM-DD.")
        }

        if (matchDurationMinutes !in MIN_MATCH_DURATION_MINUTES..MAX_MATCH_DURATION_MINUTES) {
            return ValidationResult.Invalid(
                "Czas trwania meczu musi mieścić się w przedziale od $MIN_MATCH_DURATION_MINUTES do $MAX_MATCH_DURATION_MINUTES minut."
            )
        }

        return ValidationResult.Valid
    }

    fun isValidIsoDate(dateIso: String): Boolean {
        if (!Regex("""^\d{4}-\d{2}-\d{2}$""").matches(dateIso)) return false
        return try {
            LocalDate.parse(dateIso)
            true
        } catch (_: DateTimeParseException) {
            false
        }
    }
}
