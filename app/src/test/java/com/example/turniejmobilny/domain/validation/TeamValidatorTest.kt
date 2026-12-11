package com.example.turniejmobilny.domain.validation

import com.example.turniejmobilny.domain.model.Team
import com.example.turniejmobilny.domain.model.ValidationResult
import org.junit.Assert.assertTrue
import org.junit.Test

class TeamValidatorTest {

    private val existing = listOf(
        Team(1L, 1L, "FC Tychy"),
        Team(2L, 1L, "Orły")
    )

    @Test
    fun `rejects empty or blank team name`() {
        assertTrue(TeamValidator.validate("", existing) is ValidationResult.Invalid)
        assertTrue(TeamValidator.validate("   ", existing) is ValidationResult.Invalid)
    }

    @Test
    fun `rejects duplicate name ignoring case and surrounding spaces`() {
        assertTrue(TeamValidator.validate(" fc tychy ", existing) is ValidationResult.Invalid)
        assertTrue(TeamValidator.validate("ORŁY", existing) is ValidationResult.Invalid)
    }

    @Test
    fun `allows keeping own name when editing existing team`() {
        assertTrue(
            TeamValidator.validate("FC Tychy", existing, excludeTeamId = 1L) is ValidationResult.Valid
        )
        assertTrue(
            TeamValidator.validate("United", existing, excludeTeamId = 1L) is ValidationResult.Valid
        )
    }
}
