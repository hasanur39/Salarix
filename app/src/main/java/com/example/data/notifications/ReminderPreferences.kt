package com.example.data.notifications

import android.content.Context
import android.content.SharedPreferences

enum class ReminderType(
    val id: String,
    val notificationId: Int,
    val requestCode: Int,
    val targetTabName: String
) {
    DAILY_EXPENSES(
        id = "daily_expenses",
        notificationId = 4101,
        requestCode = 4101,
        targetTabName = "EXPENSES"
    ),
    DAILY_OT(
        id = "daily_ot",
        notificationId = 4102,
        requestCode = 4102,
        targetTabName = "OT"
    ),
    MONTHLY_SALARY(
        id = "monthly_salary",
        notificationId = 4103,
        requestCode = 4103,
        targetTabName = "MONTH"
    );

    companion object {
        fun fromId(id: String?): ReminderType? = entries.firstOrNull { it.id == id }
    }
}

data class ReminderSettings(
    val dailyExpensesEnabled: Boolean = true,
    val dailyExpensesHour: Int = 21,
    val dailyExpensesMinute: Int = 0,
    val dailyOtEnabled: Boolean = true,
    val dailyOtHour: Int = 20,
    val dailyOtMinute: Int = 0,
    val monthlySalaryEnabled: Boolean = true,
    val monthlySalaryDay: Int = 1,
    val monthlySalaryHour: Int = 9,
    val monthlySalaryMinute: Int = 0,
    val isBengali: Boolean = false
) {
    fun isEnabled(type: ReminderType): Boolean = when (type) {
        ReminderType.DAILY_EXPENSES -> dailyExpensesEnabled
        ReminderType.DAILY_OT -> dailyOtEnabled
        ReminderType.MONTHLY_SALARY -> monthlySalaryEnabled
    }

    fun hour(type: ReminderType): Int = when (type) {
        ReminderType.DAILY_EXPENSES -> dailyExpensesHour
        ReminderType.DAILY_OT -> dailyOtHour
        ReminderType.MONTHLY_SALARY -> monthlySalaryHour
    }

    fun minute(type: ReminderType): Int = when (type) {
        ReminderType.DAILY_EXPENSES -> dailyExpensesMinute
        ReminderType.DAILY_OT -> dailyOtMinute
        ReminderType.MONTHLY_SALARY -> monthlySalaryMinute
    }
}

object ReminderPreferences {
    private const val PREFS_NAME = "salarix_reminder_prefs"

    private const val KEY_DAILY_EXPENSES_ENABLED = "daily_expenses_enabled"
    private const val KEY_DAILY_EXPENSES_HOUR = "daily_expenses_hour"
    private const val KEY_DAILY_EXPENSES_MINUTE = "daily_expenses_minute"

    private const val KEY_DAILY_OT_ENABLED = "daily_ot_enabled"
    private const val KEY_DAILY_OT_HOUR = "daily_ot_hour"
    private const val KEY_DAILY_OT_MINUTE = "daily_ot_minute"

    private const val KEY_MONTHLY_SALARY_ENABLED = "monthly_salary_enabled"
    private const val KEY_MONTHLY_SALARY_DAY = "monthly_salary_day"
    private const val KEY_MONTHLY_SALARY_HOUR = "monthly_salary_hour"
    private const val KEY_MONTHLY_SALARY_MINUTE = "monthly_salary_minute"

    private const val KEY_IS_BENGALI = "is_bengali"

    private fun prefs(context: Context): SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun load(context: Context): ReminderSettings {
        val p = prefs(context)
        return ReminderSettings(
            dailyExpensesEnabled = p.getBoolean(KEY_DAILY_EXPENSES_ENABLED, true),
            dailyExpensesHour = p.getInt(KEY_DAILY_EXPENSES_HOUR, 21).coerceIn(0, 23),
            dailyExpensesMinute = p.getInt(KEY_DAILY_EXPENSES_MINUTE, 0).coerceIn(0, 59),
            dailyOtEnabled = p.getBoolean(KEY_DAILY_OT_ENABLED, true),
            dailyOtHour = p.getInt(KEY_DAILY_OT_HOUR, 20).coerceIn(0, 23),
            dailyOtMinute = p.getInt(KEY_DAILY_OT_MINUTE, 0).coerceIn(0, 59),
            monthlySalaryEnabled = p.getBoolean(KEY_MONTHLY_SALARY_ENABLED, true),
            monthlySalaryDay = p.getInt(KEY_MONTHLY_SALARY_DAY, 1).coerceIn(1, 31),
            monthlySalaryHour = p.getInt(KEY_MONTHLY_SALARY_HOUR, 9).coerceIn(0, 23),
            monthlySalaryMinute = p.getInt(KEY_MONTHLY_SALARY_MINUTE, 0).coerceIn(0, 59),
            isBengali = p.getBoolean(KEY_IS_BENGALI, false)
        )
    }

    fun save(context: Context, settings: ReminderSettings) {
        prefs(context).edit()
            .putBoolean(KEY_DAILY_EXPENSES_ENABLED, settings.dailyExpensesEnabled)
            .putInt(KEY_DAILY_EXPENSES_HOUR, settings.dailyExpensesHour.coerceIn(0, 23))
            .putInt(KEY_DAILY_EXPENSES_MINUTE, settings.dailyExpensesMinute.coerceIn(0, 59))
            .putBoolean(KEY_DAILY_OT_ENABLED, settings.dailyOtEnabled)
            .putInt(KEY_DAILY_OT_HOUR, settings.dailyOtHour.coerceIn(0, 23))
            .putInt(KEY_DAILY_OT_MINUTE, settings.dailyOtMinute.coerceIn(0, 59))
            .putBoolean(KEY_MONTHLY_SALARY_ENABLED, settings.monthlySalaryEnabled)
            .putInt(KEY_MONTHLY_SALARY_DAY, settings.monthlySalaryDay.coerceIn(1, 31))
            .putInt(KEY_MONTHLY_SALARY_HOUR, settings.monthlySalaryHour.coerceIn(0, 23))
            .putInt(KEY_MONTHLY_SALARY_MINUTE, settings.monthlySalaryMinute.coerceIn(0, 59))
            .putBoolean(KEY_IS_BENGALI, settings.isBengali)
            .apply()
    }

    fun saveLanguage(context: Context, isBengali: Boolean) {
        prefs(context).edit().putBoolean(KEY_IS_BENGALI, isBengali).apply()
    }
}
