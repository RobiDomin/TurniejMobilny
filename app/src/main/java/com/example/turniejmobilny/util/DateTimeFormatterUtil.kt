package com.example.turniejmobilny.util

import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException

object DateTimeFormatterUtil {
    private val polishDateFormatter: DateTimeFormatter = DateTimeFormatter.ofPattern("dd.MM.yyyy")
    private val polishTimeFormatter: DateTimeFormatter = DateTimeFormatter.ofPattern("HH:mm")
    private val polishDateTimeFormatter: DateTimeFormatter = DateTimeFormatter.ofPattern("dd.MM.yyyy, HH:mm")

    fun formatIsoDateToPolish(dateIso: String): String =
        try {
            LocalDate.parse(dateIso.trim()).format(polishDateFormatter)
        } catch (_: DateTimeParseException) {
            dateIso
        }

    fun formatEpochDateTime(
        epochMillis: Long,
        zoneId: ZoneId = ZoneId.systemDefault()
    ): String = Instant.ofEpochMilli(epochMillis).atZone(zoneId).format(polishDateTimeFormatter)

    fun formatLocalTime(time: LocalTime): String = time.format(polishTimeFormatter)

    fun combineDateAndTime(
        date: LocalDate,
        time: LocalTime,
        zoneId: ZoneId = ZoneId.systemDefault()
    ): Long? {
        val local = date.atTime(time)
        val offset = zoneId.rules.getValidOffsets(local).firstOrNull() ?: return null
        return local.toInstant(offset).toEpochMilli()
    }

    fun extractLocalDate(
        epochMillis: Long,
        zoneId: ZoneId = ZoneId.systemDefault()
    ): LocalDate = Instant.ofEpochMilli(epochMillis).atZone(zoneId).toLocalDate()

    fun extractLocalTime(
        epochMillis: Long,
        zoneId: ZoneId = ZoneId.systemDefault()
    ): LocalTime = Instant.ofEpochMilli(epochMillis).atZone(zoneId).toLocalTime()
}
