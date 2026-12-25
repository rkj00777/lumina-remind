package com.lumina.remind.alarm

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.lumina.remind.LuminaApplication
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED) return
        val pendingResult = goAsync()
        val app = context.applicationContext as LuminaApplication

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val active = app.repository.getActiveReminders()
                active.forEach { app.scheduler.schedule(it) }
            } finally {
                pendingResult.finish()
            }
        }
    }
}
