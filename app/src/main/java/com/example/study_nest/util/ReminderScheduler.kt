package com.example.study_nest.util

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.example.study_nest.data.StorageManager
import com.example.study_nest.model.Reminder
import com.example.study_nest.receiver.ReminderBroadcastReceiver
import java.util.Calendar

object ReminderScheduler {
    const val CHANNEL_ID = "studynest_reminders_channel"
    private const val CHANNEL_NAME = "Study Revision Reminders"
    const val EXTRA_REMINDER_ID = "extra_reminder_id"
    const val EXTRA_TOPIC_ID = "extra_topic_id"
    const val EXTRA_TOPIC_NAME = "extra_topic_name"
    const val EXTRA_COURSE_NAME = "extra_course_name"

    fun createNotificationChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                CHANNEL_NAME,
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Notifications for scheduled StudyNest revision reminders"
                enableVibration(true)
            }
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
            manager?.createNotificationChannel(channel)
        }
    }

    fun scheduleAlarm(context: Context, reminder: Reminder, timeInMillis: Long) {
        createNotificationChannel(context)
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return

        val intent = Intent(context, ReminderBroadcastReceiver::class.java).apply {
            putExtra(EXTRA_REMINDER_ID, reminder.id)
            putExtra(EXTRA_TOPIC_ID, reminder.topicId)
            putExtra(EXTRA_TOPIC_NAME, reminder.topicName)
            putExtra(EXTRA_COURSE_NAME, reminder.courseName)
        }

        val pendingIntent = PendingIntent.getBroadcast(
            context,
            reminder.id,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    timeInMillis,
                    pendingIntent
                )
            } else {
                alarmManager.setExact(
                    AlarmManager.RTC_WAKEUP,
                    timeInMillis,
                    pendingIntent
                )
            }
        } catch (_: Exception) {
            alarmManager.set(
                AlarmManager.RTC_WAKEUP,
                timeInMillis,
                pendingIntent
            )
        }
    }

    fun cancelAlarm(context: Context, reminderId: Int) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val intent = Intent(context, ReminderBroadcastReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            reminderId,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        alarmManager.cancel(pendingIntent)
    }

    fun parseTimeStringToMillis(timeStr: String): Long {
        val calendar = Calendar.getInstance()
        when {
            timeStr.contains("Today, 6:00 PM", ignoreCase = true) -> {
                calendar.set(Calendar.HOUR_OF_DAY, 18)
                calendar.set(Calendar.MINUTE, 0)
                calendar.set(Calendar.SECOND, 0)
                if (calendar.timeInMillis <= System.currentTimeMillis()) {
                    calendar.add(Calendar.DAY_OF_YEAR, 1)
                }
            }
            timeStr.contains("Tomorrow, 7:30 AM", ignoreCase = true) -> {
                calendar.add(Calendar.DAY_OF_YEAR, 1)
                calendar.set(Calendar.HOUR_OF_DAY, 7)
                calendar.set(Calendar.MINUTE, 30)
                calendar.set(Calendar.SECOND, 0)
            }
            timeStr.contains("Thu, 8:00 AM", ignoreCase = true) -> {
                calendar.set(Calendar.DAY_OF_WEEK, Calendar.THURSDAY)
                calendar.set(Calendar.HOUR_OF_DAY, 8)
                calendar.set(Calendar.MINUTE, 0)
                calendar.set(Calendar.SECOND, 0)
                if (calendar.timeInMillis <= System.currentTimeMillis()) {
                    calendar.add(Calendar.WEEK_OF_YEAR, 1)
                }
            }
            timeStr.contains("Sat, 10:00 AM", ignoreCase = true) -> {
                calendar.set(Calendar.DAY_OF_WEEK, Calendar.SATURDAY)
                calendar.set(Calendar.HOUR_OF_DAY, 10)
                calendar.set(Calendar.MINUTE, 0)
                calendar.set(Calendar.SECOND, 0)
                if (calendar.timeInMillis <= System.currentTimeMillis()) {
                    calendar.add(Calendar.WEEK_OF_YEAR, 1)
                }
            }
            else -> {
                calendar.add(Calendar.MINUTE, 5)
            }
        }
        return calendar.timeInMillis
    }

    fun rescheduleAllActiveReminders(context: Context) {
        val reminders = StorageManager.loadReminders(context)
        val now = System.currentTimeMillis()
        reminders.filter { it.isEnabled }.forEach { reminder ->
            val timeMillis = parseTimeStringToMillis(reminder.whenTime)
            if (timeMillis > now) {
                scheduleAlarm(context, reminder, timeMillis)
            }
        }
    }
}
