package com.habittracker.wellness.reminder

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import java.util.*

/**
 * Manages hydration reminder notifications
 * Uses AlarmManager to schedule recurring reminders
 */
class HydrationReminderManager(private val context: Context) {

    private val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

    companion object {
        private const val REMINDER_REQUEST_CODE = 1001
        private const val REMINDER_INTERVAL_MS = 60 * 60 * 1000L // 1 hour default
    }

    /**
     * Schedule hydration reminders at specified interval
     */
    fun scheduleHydrationReminders(intervalMinutes: Int) {
        cancelHydrationReminders() // Cancel existing reminders first

        val intervalMs = intervalMinutes * 60 * 1000L
        val triggerTime = System.currentTimeMillis() + intervalMs

        val intent = Intent(context, HydrationReminderReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            REMINDER_REQUEST_CODE,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            alarmManager.setExactAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                triggerTime,
                pendingIntent
            )
        } else {
            alarmManager.setRepeating(
                AlarmManager.RTC_WAKEUP,
                triggerTime,
                intervalMs,
                pendingIntent
            )
        }
    }

    /**
     * Cancel all hydration reminders
     */
    fun cancelHydrationReminders() {
        val intent = Intent(context, HydrationReminderReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            REMINDER_REQUEST_CODE,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        alarmManager.cancel(pendingIntent)
    }
}
