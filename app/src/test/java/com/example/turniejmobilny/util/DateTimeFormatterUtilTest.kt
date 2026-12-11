package com.example.turniejmobilny.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId

class DateTimeFormatterUtilTest {
    private val zone = ZoneId.of("Europe/Warsaw")

    @Test
    fun `rejects nonexistent local hour during spring transition`() {
        assertNull(DateTimeFormatterUtil.combineDateAndTime(LocalDate.of(2026, 3, 29), LocalTime.of(2, 30), zone))
    }

    @Test
    fun `uses first occurrence during autumn transition`() {
        val actual = DateTimeFormatterUtil.combineDateAndTime(LocalDate.of(2026, 10, 25), LocalTime.of(2, 30), zone)
        assertEquals(Instant.parse("2026-10-25T00:30:00Z").toEpochMilli(), actual)
    }
}
