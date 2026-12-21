package com.example.seriestrack.ui.detail

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDateTime
import java.time.ZoneId
import java.util.Locale

class AirDateFormatterTest {

    @Test
    fun toZonedDateTime_convertsFromGmtToTheGivenZone() {
        val paris = AirDateFormatter.toZonedDateTime("2024-07-01 20:00:00", ZoneId.of("Europe/Paris"))
        assertEquals(LocalDateTime.of(2024, 7, 1, 22, 0), paris?.toLocalDateTime())

        val newYork = AirDateFormatter.toZonedDateTime("2024-07-01 02:00:00", ZoneId.of("America/New_York"))
        assertEquals(LocalDateTime.of(2024, 6, 30, 22, 0), newYork?.toLocalDateTime())
    }

    @Test
    fun formatDate_usesTheLocalDayAfterConversion() {
        val formatted = AirDateFormatter.formatDate(
            "2014-10-08 00:00:00",
            ZoneId.of("America/Los_Angeles"),
            Locale.US
        )
        assertEquals("Oct 7, 2014", formatted)
    }

    @Test
    fun missingDate_returnsNull() {
        assertNull(AirDateFormatter.toZonedDateTime(null))
        assertNull(AirDateFormatter.toZonedDateTime(""))
        assertNull(AirDateFormatter.formatDateTime("   "))
    }

    @Test
    fun invalidDate_returnsNull() {
        assertNull(AirDateFormatter.toZonedDateTime("not a date"))
        assertNull(AirDateFormatter.toZonedDateTime("2024-13-40 00:00:00"))
        assertNull(AirDateFormatter.formatDate("2024-07-01"))
    }
}
