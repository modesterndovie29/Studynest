package com.example.study_nest.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.study_nest.util.ReminderScheduler

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED ||
            intent.action == "android.intent.action.QUICKBOOT_POWERON"
        ) {
            ReminderScheduler.rescheduleAllActiveReminders(context)
        }
    }
}
