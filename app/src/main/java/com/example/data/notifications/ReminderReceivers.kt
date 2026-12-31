package com.example.data.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

/**
 * Handles internal alarm triggers (exported="false") to post the reminder notification
 * and immediately schedule the next daily or monthly occurrence offline.
 */
class ReminderAlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        if (intent?.action != ReminderScheduler.ACTION_FIRE_REMINDER) return
        val type = ReminderType.fromId(intent.getStringExtra(ReminderScheduler.EXTRA_REMINDER_TYPE))
            ?: return
        val settings = ReminderPreferences.load(context)
        if (!settings.isEnabled(type)) return

        ReminderScheduler.showReminderNotification(context, type, settings.isBengali)
        ReminderScheduler.schedule(context, type, settings)
    }
}

/**
 * Re-schedules enabled reminders after device reboot, package update, or clock/timezone changes.
 */
class ReminderBootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        val action = intent?.action ?: return
        if (
            action != Intent.ACTION_BOOT_COMPLETED &&
            action != Intent.ACTION_MY_PACKAGE_REPLACED &&
            action != Intent.ACTION_TIME_CHANGED &&
            action != Intent.ACTION_TIMEZONE_CHANGED
        ) {
            return
        }
        val settings = ReminderPreferences.load(context)
        ReminderScheduler.scheduleAll(context, settings)
    }
}
