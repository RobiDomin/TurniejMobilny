package com.example.turniejmobilny.domain.validation

import com.example.turniejmobilny.domain.model.ValidationResult
import org.junit.Assert.assertTrue
import org.junit.Test

class TournamentValidatorTest {

    @Test
    fun `accepts valid tournament metadata`() {
        val result = TournamentValidator.validate("Puchar Miasta", "Piłka nożna", "2026-06-15", 60)
        assertTrue(result is ValidationResult.Valid)
    }

    @Test
    fun `rejects blank name invalid date or out-of-range match duration`() {
        assertTrue(TournamentValidator.validate(" ", "Piłka nożna", "2026-06-15", 60) is ValidationResult.Invalid)
        assertTrue(TournamentValidator.validate("Turniej", "Piłka nożna", "15.06.2026", 60) is ValidationResult.Invalid)
        assertTrue(TournamentValidator.validate("Turniej", "Piłka nożna", "2026-02-30", 60) is ValidationResult.Invalid)
        assertTrue(TournamentValidator.validate("Turniej", "Piłka nożna", "2026-06-15", 5) is ValidationResult.Invalid)
    }
}
