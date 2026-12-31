package com.example

import android.app.Application
import com.example.data.local.AppDatabase
import com.example.data.local.DatabaseProvider
import com.example.data.notifications.ReminderPreferences
import com.example.data.notifications.ReminderScheduler
import com.example.data.repository.FinanceRepository

class MyFinancesApp : Application() {
    val database: AppDatabase by lazy { DatabaseProvider.getDatabase(this) }
    val repository: FinanceRepository by lazy { FinanceRepository(database) }

    override fun onCreate() {
        super.onCreate()
        val settings = ReminderPreferences.load(this)
        ReminderScheduler.ensureChannels(this, settings.isBengali)
        ReminderScheduler.scheduleAll(this, settings)
    }
}
