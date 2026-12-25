package com.lumina.remind.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.ZoneId
import java.time.ZonedDateTime

class RecurrenceCalculatorTest {

    private val zone = ZoneId.of("UTC")

    @Test
    fun `monthly recurrence advances month and clamps month end`() {
        val jan31 = ZonedDateTime.of(2026, 1, 31, 9, 0, 0, 0, zone).toInstant().toEpochMilli()
        val next = RecurrenceCalculator.nextOccurrenceMillis(jan31, RecurrenceType.MONTHLY, zone)
        val expected = ZonedDateTime.of(2026, 2, 28, 9, 0, 0, 0, zone).toInstant().toEpochMilli()
        assertEquals(expected, next)
    }

    @Test
    fun `yearly recurrence advances birthday by one year`() {
        val dec25 = ZonedDateTime.of(2026, 12, 25, 9, 0, 0, 0, zone).toInstant().toEpochMilli()
        val next = RecurrenceCalculator.nextOccurrenceMillis(dec25, RecurrenceType.YEARLY, zone)
        val expected = ZonedDateTime.of(2027, 12, 25, 9, 0, 0, 0, zone).toInstant().toEpochMilli()
        assertEquals(expected, next)
    }

    @Test
    fun `triggerTimeMillis subtracts lead minutes`() {
        val due = 1_700_000_000_000L
        val trigger = RecurrenceCalculator.triggerTimeMillis(due, leadMinutes = 60)
        assertEquals(due - 3_600_000L, trigger)
    }

    @Test
    fun `formatCountdown handles today tomorrow future and overdue`() {
        val now = ZonedDateTime.of(2026, 12, 25, 10, 0, 0, 0, zone).toInstant().toEpochMilli()
        val today = ZonedDateTime.of(2026, 12, 25, 18, 0, 0, 0, zone).toInstant().toEpochMilli()
        val tomorrow = ZonedDateTime.of(2026, 12, 26, 9, 0, 0, 0, zone).toInstant().toEpochMilli()
        val in4Days = ZonedDateTime.of(2026, 12, 29, 9, 0, 0, 0, zone).toInstant().toEpochMilli()
        val overdue2Days = ZonedDateTime.of(2026, 12, 23, 9, 0, 0, 0, zone).toInstant().toEpochMilli()

        assertEquals("Today", RecurrenceCalculator.formatCountdown(today, now, zone))
        assertEquals("Tomorrow", RecurrenceCalculator.formatCountdown(tomorrow, now, zone))
        assertEquals("In 4d", RecurrenceCalculator.formatCountdown(in4Days, now, zone))
        assertEquals("Overdue 2d", RecurrenceCalculator.formatCountdown(overdue2Days, now, zone))
    }

    @Test
    fun `milestoneCount calculates turning age and ignores invalid years`() {
        val due2026 = ZonedDateTime.of(2026, 12, 25, 9, 0, 0, 0, zone).toInstant().toEpochMilli()
        assertEquals(28, RecurrenceCalculator.milestoneCount(1998, due2026, zone))
        assertNull(RecurrenceCalculator.milestoneCount(2030, due2026, zone))
        assertNull(RecurrenceCalculator.milestoneCount(null, due2026, zone))
    }
}
