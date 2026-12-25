package com.lumina.remind.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "reminders")
data class ReminderEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val category: ReminderCategory,
    val dueDateMillis: Long,
    val recurrence: RecurrenceType = RecurrenceType.NONE,
    val amount: Double? = null,
    val currencySymbol: String = "₹",
    val isAutoPay: Boolean = false,
    val leadMinutes: Int = 60,
    val milestoneYear: Int? = null,
    val notes: String = "",
    val isCompleted: Boolean = false,
    val completedAtMillis: Long? = null,
    val createdAtMillis: Long = System.currentTimeMillis()
)
