package com.example.turniejmobilny.domain.validation

import com.example.turniejmobilny.domain.model.Team
import com.example.turniejmobilny.domain.model.ValidationResult
import java.util.Locale

object TeamValidator {
    const val MAX_TEAM_NAME_LENGTH = 60
    private val polishLocale = Locale.forLanguageTag("pl-PL")

    fun normalizeName(name: String): String = name.trim().lowercase(polishLocale)

    fun validate(
        name: String,
        existingTeams: List<Team>,
        excludeTeamId: Long? = null
    ): ValidationResult {
        val trimmed = name.trim()
        if (trimmed.isEmpty()) {
            return ValidationResult.Invalid("Nazwa drużyny nie może być pusta.")
        }
        if (trimmed.length > MAX_TEAM_NAME_LENGTH) {
            return ValidationResult.Invalid("Nazwa drużyny może mieć maksymalnie $MAX_TEAM_NAME_LENGTH znaków.")
        }

        val normalizedCandidate = normalizeName(trimmed)
        val duplicate = existingTeams.any { existing ->
            existing.id != excludeTeamId && normalizeName(existing.name) == normalizedCandidate
        }
        if (duplicate) {
            return ValidationResult.Invalid("Drużyna o nazwie „$trimmed” już istnieje w tym turnieju.")
        }

        return ValidationResult.Valid
    }
}
