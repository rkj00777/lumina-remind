package com.lumina.remind.data

import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.temporal.ChronoUnit

object RecurrenceCalculator {

    fun nextOccurrenceMillis(
        currentDueMillis: Long,
        recurrence: RecurrenceType,
        zoneId: ZoneId = ZoneId.systemDefault()
    ): Long {
        if (recurrence == RecurrenceType.NONE) return currentDueMillis
        val currentZdt = Instant.ofEpochMilli(currentDueMillis).atZone(zoneId)
        val nextZdt: ZonedDateTime = when (recurrence) {
            RecurrenceType.NONE -> currentZdt
            RecurrenceType.WEEKLY -> currentZdt.plusWeeks(1)
            RecurrenceType.MONTHLY -> currentZdt.plusMonths(1)
            RecurrenceType.QUARTERLY -> currentZdt.plusMonths(3)
            RecurrenceType.YEARLY -> currentZdt.plusYears(1)
        }
        return nextZdt.toInstant().toEpochMilli()
    }

    fun triggerTimeMillis(dueDateMillis: Long, leadMinutes: Int): Long {
        return dueDateMillis - leadMinutes.toLong() * 60_000L
    }

    fun daysUntil(
        dueDateMillis: Long,
        nowMillis: Long = System.currentTimeMillis(),
        zoneId: ZoneId = ZoneId.systemDefault()
    ): Long {
        val dueDate: LocalDate = Instant.ofEpochMilli(dueDateMillis).atZone(zoneId).toLocalDate()
        val today: LocalDate = Instant.ofEpochMilli(nowMillis).atZone(zoneId).toLocalDate()
        return ChronoUnit.DAYS.between(today, dueDate)
    }

    fun formatCountdown(
        dueDateMillis: Long,
        nowMillis: Long = System.currentTimeMillis(),
        zoneId: ZoneId = ZoneId.systemDefault()
    ): String {
        val days = daysUntil(dueDateMillis, nowMillis, zoneId)
        return when {
            days < -1 -> "Overdue ${-days}d"
            days == -1L -> "Yesterday"
            days == 0L -> "Today"
            days == 1L -> "Tomorrow"
            days < 7 -> "In ${days}d"
            days < 30 -> "In ${days / 7}w ${days % 7}d".replace(" 0d", "")
            days < 365 -> "In ${days / 30}mo"
            else -> "In ${days / 365}y"
        }
    }

    fun milestoneCount(
        milestoneYear: Int?,
        dueDateMillis: Long,
        zoneId: ZoneId = ZoneId.systemDefault()
    ): Int? {
        if (milestoneYear == null || milestoneYear <= 0) return null
        val dueYear = Instant.ofEpochMilli(dueDateMillis).atZone(zoneId).year
        val diff = dueYear - milestoneYear
        return if (diff > 0) diff else null
    }
}
