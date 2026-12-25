package com.lumina.remind

import android.app.Application
import com.lumina.remind.alarm.ReminderAlarmReceiver
import com.lumina.remind.alarm.ReminderScheduler
import com.lumina.remind.data.LuminaDatabase
import com.lumina.remind.data.ReminderRepository

class LuminaApplication : Application() {
    val database by lazy { LuminaDatabase.getInstance(this) }
    val scheduler by lazy { ReminderScheduler(this) }
    val repository by lazy { ReminderRepository(database.reminderDao(), scheduler) }

    override fun onCreate() {
        super.onCreate()
        ReminderAlarmReceiver.ensureChannel(this)
    }
}
