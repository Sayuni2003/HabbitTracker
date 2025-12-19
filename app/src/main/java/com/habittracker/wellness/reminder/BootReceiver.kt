package com.habittracker.wellness.reminder

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.habittracker.wellness.data.DataManager

/**
 * Broadcast receiver for device boot completion
 * Restarts hydration reminders after device reboot
 */
class BootReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            val dataManager = DataManager(context)
            val reminderManager = HydrationReminderManager(context)
            
            // Restart reminders if they were enabled
            if (dataManager.isHydrationEnabled()) {
                val interval = dataManager.getHydrationInterval()
                reminderManager.scheduleHydrationReminders(interval)
            }
        }
    }
}
