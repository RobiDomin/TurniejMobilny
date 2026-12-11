package com.example.turniejmobilny.domain.validation

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ScoreParserTest {

    @Test
    fun `parses valid non-negative integer scores`() {
        val zero = ScoreParser.parseNonNegativeScore("0", "Gospodarze")
        assertTrue(zero is ScoreParseResult.Valid)
        assertEquals(0, (zero as ScoreParseResult.Valid).score)

        val five = ScoreParser.parseNonNegativeScore(" 5 ", "Goście")
        assertTrue(five is ScoreParseResult.Valid)
        assertEquals(5, (five as ScoreParseResult.Valid).score)
        assertEquals(ScoreParseResult.Valid(Int.MAX_VALUE), ScoreParser.parseNonNegativeScore("2147483647", "Goście"))
    }

    @Test
    fun `rejects negative blank and non-numeric scores`() {
        assertTrue(ScoreParser.parseNonNegativeScore("-1", "Gospodarze") is ScoreParseResult.Invalid)
        assertTrue(ScoreParser.parseNonNegativeScore("", "Gospodarze") is ScoreParseResult.Invalid)
        assertTrue(ScoreParser.parseNonNegativeScore("2.5", "Gospodarze") is ScoreParseResult.Invalid)
        assertTrue(ScoreParser.parseNonNegativeScore("abc", "Gospodarze") is ScoreParseResult.Invalid)
        assertTrue(ScoreParser.parseNonNegativeScore("2147483648", "Gospodarze") is ScoreParseResult.Invalid)
    }
}
