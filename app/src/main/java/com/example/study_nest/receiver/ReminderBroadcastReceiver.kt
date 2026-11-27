package com.example.study_nest.receiver

import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import com.example.study_nest.MainActivity
import com.example.study_nest.util.ReminderScheduler

class ReminderBroadcastReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val reminderId = intent.getIntExtra(ReminderScheduler.EXTRA_REMINDER_ID, 0)
        val topicId = intent.getIntExtra(ReminderScheduler.EXTRA_TOPIC_ID, 0)
        val topicName = intent.getStringExtra(ReminderScheduler.EXTRA_TOPIC_NAME) ?: "Study Topic"
        val courseName = intent.getStringExtra(ReminderScheduler.EXTRA_COURSE_NAME) ?: "Course"

        ReminderScheduler.createNotificationChannel(context)

        // PendingIntent to launch MainActivity and open the relevant topic
        val launchIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(ReminderScheduler.EXTRA_TOPIC_ID, topicId)
            putExtra(ReminderScheduler.EXTRA_COURSE_NAME, courseName)
        }

        val pendingIntent = PendingIntent.getActivity(
            context,
            reminderId,
            launchIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, ReminderScheduler.CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_popup_reminder)
            .setContentTitle("⏰ Study Revision: $topicName")
            .setContentText("Time to revise $topicName in $courseName!")
            .setStyle(NotificationCompat.BigTextStyle().bigText("Time to revise $topicName in $courseName! Open StudyNest to review materials, notes, and AI questions."))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
        notificationManager?.notify(reminderId, notification)
    }
}
