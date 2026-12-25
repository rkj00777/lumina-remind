package com.lumina.remind.alarm

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.lumina.remind.LuminaApplication
import com.lumina.remind.MainActivity
import com.lumina.remind.R
import com.lumina.remind.data.ReminderCategory
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class ReminderAlarmReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val reminderId = intent.getLongExtra(EXTRA_REMINDER_ID, -1L)
        if (reminderId <= 0L) return

        val pendingResult = goAsync()
        val app = context.applicationContext as LuminaApplication

        CoroutineScope(Dispatchers.IO).launch {
            try {
                when (intent.action) {
                    ACTION_FIRE_REMINDER -> {
                        val reminder = app.repository.getById(reminderId)
                        if (reminder != null && !reminder.isCompleted) {
                            showNotification(context, reminderId, reminder.title, reminder.category, reminder.amount, reminder.currencySymbol, reminder.notes)
                        }
                    }
                    ACTION_COMPLETE_REMINDER -> {
                        val reminder = app.repository.getById(reminderId)
                        if (reminder != null) {
                            app.repository.completeOrAdvance(reminder)
                        }
                        NotificationManagerCompat.from(context).cancel(reminderId.toInt())
                    }
                    ACTION_SNOOZE_REMINDER -> {
                        app.repository.snooze(reminderId, snoozeMinutes = 60)
                        NotificationManagerCompat.from(context).cancel(reminderId.toInt())
                    }
                }
            } finally {
                pendingResult.finish()
            }
        }
    }

    private fun showNotification(
        context: Context,
        reminderId: Long,
        title: String,
        category: ReminderCategory,
        amount: Double?,
        currencySymbol: String,
        notes: String
    ) {
        ensureChannel(context)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) return
        }

        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val openPending = PendingIntent.getActivity(
            context,
            reminderId.toInt(),
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val completeIntent = Intent(context, ReminderAlarmReceiver::class.java).apply {
            action = ACTION_COMPLETE_REMINDER
            putExtra(EXTRA_REMINDER_ID, reminderId)
        }
        val completePending = PendingIntent.getBroadcast(
            context,
            (reminderId + 100_000).toInt(),
            completeIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val snoozeIntent = Intent(context, ReminderAlarmReceiver::class.java).apply {
            action = ACTION_SNOOZE_REMINDER
            putExtra(EXTRA_REMINDER_ID, reminderId)
        }
        val snoozePending = PendingIntent.getBroadcast(
            context,
            (reminderId + 200_000).toInt(),
            snoozeIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val subtitle = buildString {
            append(category.displayName)
            if (category == ReminderCategory.BILL && amount != null) {
                append(" • $currencySymbol${String.format("%.2f", amount)}")
            }
            if (notes.isNotBlank()) {
                append(" — $notes")
            }
        }

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_lumina_launcher)
            .setContentTitle(title)
            .setContentText(subtitle)
            .setStyle(NotificationCompat.BigTextStyle().bigText(subtitle))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(openPending)
            .addAction(0, category.actionVerb, completePending)
            .addAction(0, "Snooze 1h", snoozePending)
            .build()

        NotificationManagerCompat.from(context).notify(reminderId.toInt(), notification)
    }

    companion object {
        const val CHANNEL_ID = "lumina_reminders_channel"
        const val ACTION_FIRE_REMINDER = "com.lumina.remind.ACTION_FIRE_REMINDER"
        const val ACTION_COMPLETE_REMINDER = "com.lumina.remind.ACTION_COMPLETE_REMINDER"
        const val ACTION_SNOOZE_REMINDER = "com.lumina.remind.ACTION_SNOOZE_REMINDER"
        const val EXTRA_REMINDER_ID = "extra_reminder_id"

        fun ensureChannel(context: Context) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            val existing = manager.getNotificationChannel(CHANNEL_ID)
            if (existing == null) {
                val channel = NotificationChannel(
                    CHANNEL_ID,
                    "Lumina Reminders",
                    NotificationManager.IMPORTANCE_HIGH
                ).apply {
                    description = "Alerts for recurring bills, birthdays, anniversaries, tasks, and future activities"
                }
                manager.createNotificationChannel(channel)
            }
        }
    }
}
