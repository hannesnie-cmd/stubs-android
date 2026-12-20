package com.hannes.stubs.phone.core

import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

/**
 * Europe/Berlin timezone helpers matching iOS `BerlinTime` and TV `BerlinTime.kt`.
 * Uses `tvDay` (sports broadcast day rolling over at 06:00 local time so late-night NFL/UFC games stay on their evening).
 */
object BerlinTime {
    val zone: ZoneId = ZoneId.of("Europe/Berlin")
    private val clockFmt = DateTimeFormatter.ofPattern("HH:mm", Locale.UK)
    private val dayHeaderFmt = DateTimeFormatter.ofPattern("EEE d MMM", Locale.UK)
    private val weekdayShortFmt = DateTimeFormatter.ofPattern("EEE", Locale.UK)

    fun localDay(instant: Instant): LocalDate =
        instant.atZone(zone).toLocalDate()

    /** Sports broadcast day: games before 06:00 Berlin belong to the previous evening. */
    fun tvDay(instant: Instant): LocalDate {
        val zdt = instant.atZone(zone)
        return if (zdt.hour < 6) zdt.toLocalDate().minusDays(1) else zdt.toLocalDate()
    }

    fun clock(instant: Instant): String =
        instant.atZone(zone).format(clockFmt)

    fun homeDayLabel(day: LocalDate, now: Instant = Instant.now()): String {
        val today = tvDay(now)
        return when (day) {
            today -> "TODAY"
            today.plusDays(1) -> "TOMORROW"
            else -> day.format(dayHeaderFmt).uppercase(Locale.UK)
        }
    }

    fun shortWeekday(day: LocalDate): String =
        day.format(weekdayShortFmt).uppercase(Locale.UK)

    fun parseIsoInstant(raw: String?): Instant? {
        if (raw.isNullOrBlank()) return null
        return runCatching { Instant.parse(raw.trim()) }.getOrNull()
            ?: runCatching { ZonedDateTime.parse(raw.trim()).toInstant() }.getOrNull()
    }

    fun parseIsoDate(raw: String?): LocalDate? {
        if (raw.isNullOrBlank()) return null
        return runCatching { LocalDate.parse(raw.trim().take(10)) }.getOrNull()
    }
}
