package com.lumina.remind.data

import androidx.room.TypeConverter

class Converters {
    @TypeConverter
    fun fromCategory(value: ReminderCategory): String = value.name

    @TypeConverter
    fun toCategory(value: String): ReminderCategory = ReminderCategory.valueOf(value)

    @TypeConverter
    fun fromRecurrence(value: RecurrenceType): String = value.name

    @TypeConverter
    fun toRecurrence(value: String): RecurrenceType = RecurrenceType.valueOf(value)
}
