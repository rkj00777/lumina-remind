package com.lumina.remind.data

import com.lumina.remind.alarm.ReminderScheduler
import kotlinx.coroutines.flow.Flow
import java.time.ZonedDateTime

sealed class CompletionOutcome {
    data class CompletedOneTime(val previous: ReminderEntity) : CompletionOutcome()
    data class AdvancedRecurring(val previous: ReminderEntity, val updated: ReminderEntity) : CompletionOutcome()
}

class ReminderRepository(
    private val dao: ReminderDao,
    private val scheduler: ReminderScheduler
) {
    fun observeAll(): Flow<List<ReminderEntity>> = dao.observeAll()

    suspend fun getById(id: Long): ReminderEntity? = dao.getById(id)

    suspend fun getActiveReminders(): List<ReminderEntity> = dao.getActiveReminders()

    suspend fun upsert(reminder: ReminderEntity): Long {
        val id = if (reminder.id == 0L) {
            dao.insert(reminder)
        } else {
            dao.update(reminder)
            reminder.id
        }
        val saved = reminder.copy(id = id)
        if (saved.isCompleted) {
            scheduler.cancel(saved.id)
        } else {
            scheduler.schedule(saved)
        }
        return id
    }

    suspend fun completeOrAdvance(reminder: ReminderEntity): CompletionOutcome {
        return if (reminder.recurrence == RecurrenceType.NONE) {
            val completed = reminder.copy(
                isCompleted = true,
                completedAtMillis = System.currentTimeMillis()
            )
            dao.update(completed)
            scheduler.cancel(completed.id)
            CompletionOutcome.CompletedOneTime(reminder)
        } else {
            val nextDue = RecurrenceCalculator.nextOccurrenceMillis(
                currentDueMillis = reminder.dueDateMillis,
                recurrence = reminder.recurrence
            )
            val advanced = reminder.copy(
                dueDateMillis = nextDue,
                isCompleted = false,
                completedAtMillis = System.currentTimeMillis()
            )
            dao.update(advanced)
            scheduler.schedule(advanced)
            CompletionOutcome.AdvancedRecurring(previous = reminder, updated = advanced)
        }
    }

    suspend fun restore(previous: ReminderEntity) {
        dao.update(previous)
        if (previous.isCompleted) {
            scheduler.cancel(previous.id)
        } else {
            scheduler.schedule(previous)
        }
    }

    suspend fun delete(reminder: ReminderEntity) {
        scheduler.cancel(reminder.id)
        dao.delete(reminder)
    }

    suspend fun snooze(id: Long, snoozeMinutes: Int = 60) {
        val existing = dao.getById(id) ?: return
        val newDue = System.currentTimeMillis() + snoozeMinutes * 60_000L
        val updated = existing.copy(dueDateMillis = newDue, leadMinutes = 0)
        dao.update(updated)
        scheduler.schedule(updated)
    }

    suspend fun seedInitialSamplesIfEmpty() {
        if (dao.countAll() > 0) return
        val now = ZonedDateTime.now().withSecond(0).withNano(0)
        val samples = listOf(
            ReminderEntity(
                title = "Fiber Internet Bill",
                category = ReminderCategory.BILL,
                dueDateMillis = now.plusDays(2).withHour(10).withMinute(0).toInstant().toEpochMilli(),
                recurrence = RecurrenceType.MONTHLY,
                amount = 49.99,
                currencySymbol = "$",
                isAutoPay = false,
                leadMinutes = 1440,
                notes = "Tap 'Mark Paid' to auto-schedule next month"
            ),
            ReminderEntity(
                title = "Home Electricity & Grid",
                category = ReminderCategory.BILL,
                dueDateMillis = now.plusDays(6).withHour(9).withMinute(30).toInstant().toEpochMilli(),
                recurrence = RecurrenceType.MONTHLY,
                amount = 112.50,
                currencySymbol = "$",
                isAutoPay = true,
                leadMinutes = 1440,
                notes = "Auto-pay enabled • Verify meter reading"
            ),
            ReminderEntity(
                title = "Maya's Birthday",
                category = ReminderCategory.BIRTHDAY,
                dueDateMillis = now.plusDays(4).withHour(9).withMinute(0).toInstant().toEpochMilli(),
                recurrence = RecurrenceType.YEARLY,
                milestoneYear = 1998,
                leadMinutes = 1440,
                notes = "Pick up artisan matcha cake & handwritten card"
            ),
            ReminderEntity(
                title = "Our Anniversary",
                category = ReminderCategory.ANNIVERSARY,
                dueDateMillis = now.plusDays(14).withHour(18).withMinute(0).toInstant().toEpochMilli(),
                recurrence = RecurrenceType.YEARLY,
                milestoneYear = 2021,
                leadMinutes = 4320,
                notes = "Book rooftop dinner reservation"
            ),
            ReminderEntity(
                title = "Submit Q1 Tax Documents",
                category = ReminderCategory.TASK,
                dueDateMillis = now.plusHours(5).toInstant().toEpochMilli(),
                recurrence = RecurrenceType.NONE,
                leadMinutes = 60,
                notes = "Export PDF receipts from banking portal"
            ),
            ReminderEntity(
                title = "Passport Renewal & Visa",
                category = ReminderCategory.FUTURE_ACTIVITY,
                dueDateMillis = now.plusDays(38).withHour(11).withMinute(0).toInstant().toEpochMilli(),
                recurrence = RecurrenceType.NONE,
                leadMinutes = 10080,
                notes = "Bring 2 photos and old passport to downtown center"
            )
        )
        dao.insertAll(samples)
        samples.forEachIndexed { idx, item ->
            scheduler.schedule(item.copy(id = (idx + 1).toLong()))
        }
    }
}
