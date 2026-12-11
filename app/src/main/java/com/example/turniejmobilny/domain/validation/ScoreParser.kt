package com.example.turniejmobilny.domain.validation

sealed class ScoreParseResult {
    data class Valid(val score: Int) : ScoreParseResult()
    data class Invalid(val message: String) : ScoreParseResult()
}

object ScoreParser {
    fun parseNonNegativeScore(raw: String, fieldLabel: String = "Wynik"): ScoreParseResult {
        val trimmed = raw.trim()
        if (trimmed.isEmpty()) {
            return ScoreParseResult.Invalid("$fieldLabel nie może być pusty dla rozegranego meczu.")
        }
        val parsed = trimmed.toIntOrNull()
            ?: return ScoreParseResult.Invalid("$fieldLabel musi być liczbą całkowitą.")
        if (parsed < 0) {
            return ScoreParseResult.Invalid("$fieldLabel nie może być liczbą ujemną.")
        }
        return ScoreParseResult.Valid(parsed)
    }
}
