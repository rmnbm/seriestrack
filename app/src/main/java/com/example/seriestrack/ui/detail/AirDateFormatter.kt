package com.example.seriestrack.ui.detail

import java.time.LocalDateTime
import java.time.ZoneId
import java.time.ZoneOffset
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException
import java.time.format.FormatStyle
import java.util.Locale

// EpisoDate gives air dates in GMT, as "2014-10-08 00:00:00".
object AirDateFormatter {

    private val apiFormat: DateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")

    // Converts an API air date to the given time zone, or returns null if it is missing or invalid.
    fun toZonedDateTime(airDate: String?, zone: ZoneId = ZoneId.systemDefault()): ZonedDateTime? {
        if (airDate.isNullOrBlank()) return null
        return try {
            LocalDateTime.parse(airDate.trim(), apiFormat)
                .atZone(ZoneOffset.UTC)
                .withZoneSameInstant(zone)
        } catch (e: DateTimeParseException) {
            null
        }
    }

    fun formatDateTime(
        airDate: String?,
        zone: ZoneId = ZoneId.systemDefault(),
        locale: Locale = Locale.getDefault()
    ): String? = toZonedDateTime(airDate, zone)?.format(
        DateTimeFormatter.ofLocalizedDateTime(FormatStyle.MEDIUM, FormatStyle.SHORT).withLocale(locale)
    )

    fun formatDate(
        airDate: String?,
        zone: ZoneId = ZoneId.systemDefault(),
        locale: Locale = Locale.getDefault()
    ): String? = toZonedDateTime(airDate, zone)?.format(
        DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM).withLocale(locale)
    )
}
