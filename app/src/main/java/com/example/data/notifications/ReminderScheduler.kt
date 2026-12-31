package com.example.data.notifications

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.ui.strings.AppStrings
import java.util.Calendar
import java.util.TimeZone

/**
 * Pure offline local notification scheduler using inexact Doze-safe AlarmManager alarms.
 * Requires no internet connection and no restricted exact-alarm permissions.
 */
object ReminderScheduler {

    const val ACTION_FIRE_REMINDER = "com.example.action.FIRE_REMINDER"
    const val EXTRA_REMINDER_TYPE = "extra_reminder_type"
    const val EXTRA_TARGET_TAB = "extra_target_tab"

    const val CHANNEL_DAILY_ID = "salarix_daily_reminders"
    const val CHANNEL_MONTHLY_ID = "salarix_monthly_reminders"

    private const val TEST_NOTIFICATION_ID = 4199

    fun ensureChannels(context: Context, isBengali: Boolean = ReminderPreferences.load(context).isBengali) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val strings = AppStrings(isBengali)
        val manager = context.getSystemService(NotificationManager::class.java) ?: return

        val dailyChannel = NotificationChannel(
            CHANNEL_DAILY_ID,
            strings.notifChannelDailyName,
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = strings.notifChannelDailyDesc
        }

        val monthlyChannel = NotificationChannel(
            CHANNEL_MONTHLY_ID,
            strings.notifChannelMonthlyName,
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = strings.notifChannelMonthlyDesc
        }

        manager.createNotificationChannel(dailyChannel)
        manager.createNotificationChannel(monthlyChannel)
    }

    fun hasNotificationPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    fun scheduleAll(context: Context, settings: ReminderSettings = ReminderPreferences.load(context)) {
        ensureChannels(context, settings.isBengali)
        ReminderType.entries.forEach { type ->
            if (settings.isEnabled(type)) {
                schedule(context, type, settings)
            } else {
                cancel(context, type)
            }
        }
    }

    fun schedule(
        context: Context,
        type: ReminderType,
        settings: ReminderSettings = ReminderPreferences.load(context)
    ) {
        val alarmManager = context.getSystemService(AlarmManager::class.java) ?: return
        val nowMillis = System.currentTimeMillis()
        val triggerAtMillis = computeNextTriggerMillis(type, settings, nowMillis)
        val pendingIntent = buildAlarmPendingIntent(context, type)

        // Inexact Doze-safe alarm: avoids restricted SCHEDULE_EXACT_ALARM permission
        // while reliably delivering reminders offline once per day/month.
        try {
            alarmManager.setAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                triggerAtMillis,
                pendingIntent
            )
        } catch (_: SecurityException) {
            alarmManager.set(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent)
        }
    }

    fun cancel(context: Context, type: ReminderType) {
        val alarmManager = context.getSystemService(AlarmManager::class.java) ?: return
        val pendingIntent = buildAlarmPendingIntent(context, type)
        alarmManager.cancel(pendingIntent)
        pendingIntent.cancel()
    }

    fun showReminderNotification(
        context: Context,
        type: ReminderType,
        isBengali: Boolean = ReminderPreferences.load(context).isBengali
    ) {
        if (!hasNotificationPermission(context)) return
        ensureChannels(context, isBengali)

        val strings = AppStrings(isBengali)
        val (channelId, title, body) = when (type) {
            ReminderType.DAILY_EXPENSES -> Triple(
                CHANNEL_DAILY_ID,
                strings.notifDailyExpenseTitle,
                strings.notifDailyExpenseBody
            )
            ReminderType.DAILY_OT -> Triple(
                CHANNEL_DAILY_ID,
                strings.notifDailyOtTitle,
                strings.notifDailyOtBody
            )
            ReminderType.MONTHLY_SALARY -> Triple(
                CHANNEL_MONTHLY_ID,
                strings.notifMonthlySalaryTitle,
                strings.notifMonthlySalaryBody
            )
        }

        val launchIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                Intent.FLAG_ACTIVITY_CLEAR_TOP or
                Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra(EXTRA_TARGET_TAB, type.targetTabName)
        }
        val contentIntent = PendingIntent.getActivity(
            context,
            type.requestCode,
            launchIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val priority = if (type == ReminderType.MONTHLY_SALARY) {
            NotificationCompat.PRIORITY_HIGH
        } else {
            NotificationCompat.PRIORITY_DEFAULT
        }

        val largeIcon = runCatching {
            android.graphics.BitmapFactory.decodeResource(context.resources, R.drawable.salarix_icon_fg)
        }.getOrNull()

        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.drawable.ic_stat_reminder)
            .apply { if (largeIcon != null) setLargeIcon(largeIcon) }
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setContentIntent(contentIntent)
            .setAutoCancel(true)
            .setPriority(priority)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .build()

        try {
            NotificationManagerCompat.from(context).notify(type.notificationId, notification)
        } catch (_: SecurityException) {
            // Permission revoked between check and notify; ignore safely.
        }
    }

    fun showTestNotification(
        context: Context,
        isBengali: Boolean = ReminderPreferences.load(context).isBengali
    ): Boolean {
        if (!hasNotificationPermission(context)) return false
        ensureChannels(context, isBengali)

        val strings = AppStrings(isBengali)
        val launchIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                Intent.FLAG_ACTIVITY_CLEAR_TOP or
                Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra(EXTRA_TARGET_TAB, ReminderType.DAILY_EXPENSES.targetTabName)
        }
        val contentIntent = PendingIntent.getActivity(
            context,
            TEST_NOTIFICATION_ID,
            launchIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val largeIcon = runCatching {
            android.graphics.BitmapFactory.decodeResource(context.resources, R.drawable.salarix_icon_fg)
        }.getOrNull()

        val notification = NotificationCompat.Builder(context, CHANNEL_DAILY_ID)
            .setSmallIcon(R.drawable.ic_stat_reminder)
            .apply { if (largeIcon != null) setLargeIcon(largeIcon) }
            .setContentTitle(strings.notifTestTitle)
            .setContentText(strings.notifTestBody)
            .setStyle(NotificationCompat.BigTextStyle().bigText(strings.notifTestBody))
            .setContentIntent(contentIntent)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .build()

        return try {
            NotificationManagerCompat.from(context).notify(TEST_NOTIFICATION_ID, notification)
            true
        } catch (_: SecurityException) {
            false
        }
    }

    internal fun computeNextTriggerMillis(
        type: ReminderType,
        settings: ReminderSettings,
        nowMillis: Long,
        timeZone: TimeZone = TimeZone.getDefault()
    ): Long = when (type) {
        ReminderType.DAILY_EXPENSES -> nextDailyTriggerMillis(
            nowMillis = nowMillis,
            hour = settings.dailyExpensesHour,
            minute = settings.dailyExpensesMinute,
            timeZone = timeZone
        )
        ReminderType.DAILY_OT -> nextDailyTriggerMillis(
            nowMillis = nowMillis,
            hour = settings.dailyOtHour,
            minute = settings.dailyOtMinute,
            timeZone = timeZone
        )
        ReminderType.MONTHLY_SALARY -> nextMonthlyTriggerMillis(
            nowMillis = nowMillis,
            dayOfMonth = settings.monthlySalaryDay,
            hour = settings.monthlySalaryHour,
            minute = settings.monthlySalaryMinute,
            timeZone = timeZone
        )
    }

    fun nextDailyTriggerMillis(
        nowMillis: Long,
        hour: Int,
        minute: Int,
        timeZone: TimeZone = TimeZone.getDefault()
    ): Long {
        val safeHour = hour.coerceIn(0, 23)
        val safeMinute = minute.coerceIn(0, 59)
        val cal = Calendar.getInstance(timeZone).apply {
            timeInMillis = nowMillis
            set(Calendar.HOUR_OF_DAY, safeHour)
            set(Calendar.MINUTE, safeMinute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        // Buffer by 5 seconds so an alarm firing right at its target time schedules tomorrow.
        if (cal.timeInMillis <= nowMillis + 5_000L) {
            cal.add(Calendar.DAY_OF_YEAR, 1)
        }
        return cal.timeInMillis
    }

    fun nextMonthlyTriggerMillis(
        nowMillis: Long,
        dayOfMonth: Int,
        hour: Int,
        minute: Int,
        timeZone: TimeZone = TimeZone.getDefault()
    ): Long {
        val safeDay = dayOfMonth.coerceIn(1, 31)
        val safeHour = hour.coerceIn(0, 23)
        val safeMinute = minute.coerceIn(0, 59)
        val cal = Calendar.getInstance(timeZone).apply {
            timeInMillis = nowMillis
            set(Calendar.DAY_OF_MONTH, 1)
            set(Calendar.HOUR_OF_DAY, safeHour)
            set(Calendar.MINUTE, safeMinute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            val maxDayThisMonth = getActualMaximum(Calendar.DAY_OF_MONTH)
            set(Calendar.DAY_OF_MONTH, safeDay.coerceAtMost(maxDayThisMonth))
        }
        if (cal.timeInMillis <= nowMillis + 5_000L) {
            cal.set(Calendar.DAY_OF_MONTH, 1)
            cal.add(Calendar.MONTH, 1)
            val maxDayNextMonth = cal.getActualMaximum(Calendar.DAY_OF_MONTH)
            cal.set(Calendar.DAY_OF_MONTH, safeDay.coerceAtMost(maxDayNextMonth))
        }
        return cal.timeInMillis
    }

    private fun buildAlarmPendingIntent(context: Context, type: ReminderType): PendingIntent {
        val intent = Intent(context, ReminderAlarmReceiver::class.java).apply {
            action = ACTION_FIRE_REMINDER
            putExtra(EXTRA_REMINDER_TYPE, type.id)
        }
        return PendingIntent.getBroadcast(
            context,
            type.requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }
}
