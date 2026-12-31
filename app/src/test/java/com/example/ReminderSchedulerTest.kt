package com.example

import com.example.data.notifications.ReminderScheduler
import org.junit.Assert.assertEquals
import org.junit.Test
import java.util.Calendar
import java.util.TimeZone

class ReminderSchedulerTest {

    private val utc = TimeZone.getTimeZone("UTC")

    private fun utcMillis(year: Int, month: Int, day: Int, hour: Int, minute: Int): Long {
        return Calendar.getInstance(utc).apply {
            clear()
            set(year, month - 1, day, hour, minute, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }

    @Test
    fun dailyTriggerSchedulesLaterTodayWhenTimeIsInFuture() {
        val now = utcMillis(2026, 12, 26, 10, 0)
        val trigger = ReminderScheduler.nextDailyTriggerMillis(now, hour = 21, minute = 0, timeZone = utc)
        assertEquals(utcMillis(2026, 12, 26, 21, 0), trigger)
    }

    @Test
    fun dailyTriggerSchedulesTomorrowWhenTimeAlreadyPassed() {
        val now = utcMillis(2026, 12, 26, 21, 0)
        val trigger = ReminderScheduler.nextDailyTriggerMillis(now, hour = 21, minute = 0, timeZone = utc)
        assertEquals(utcMillis(2026, 12, 27, 21, 0), trigger)
    }

    @Test
    fun monthlyTriggerClampsDay31ToFeb28InNonLeapYear() {
        val now = utcMillis(2026, 2, 1, 8, 0)
        val trigger = ReminderScheduler.nextMonthlyTriggerMillis(now, dayOfMonth = 31, hour = 9, minute = 0, timeZone = utc)
        assertEquals(utcMillis(2026, 2, 28, 9, 0), trigger)
    }

    @Test
    fun monthlyTriggerRollsOverToNextMonthAndYear() {
        val now = utcMillis(2026, 12, 1, 9, 30)
        val trigger = ReminderScheduler.nextMonthlyTriggerMillis(now, dayOfMonth = 1, hour = 9, minute = 0, timeZone = utc)
        assertEquals(utcMillis(2027, 1, 1, 9, 0), trigger)
    }
}
