package com.example

import android.content.Context
import androidx.room.Room
import androidx.sqlite.db.SupportSQLiteDatabase
import androidx.sqlite.db.SupportSQLiteOpenHelper
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory
import androidx.test.core.app.ApplicationProvider
import com.example.data.backup.BackupManager
import com.example.data.local.AppDatabase
import com.example.data.local.entity.LoanEntity
import com.example.data.local.entity.LoanPaymentEntity
import com.example.data.local.entity.LoanWithPayments
import com.example.data.local.entity.MonthRecordEntity
import com.example.data.local.entity.MonthWithMisc
import com.example.data.local.entity.OtEntryEntity
import com.example.data.local.entity.UserConfigEntity
import com.example.domain.FinanceCalculator
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class FinanceSecurityAndMigrationTest {

    @Test
    fun `migration 1 to 2 preserves financial records and adds new columns and indices`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val dbName = "migration_test_${System.nanoTime()}.db"
        val config = SupportSQLiteOpenHelper.Configuration.builder(context)
            .name(dbName)
            .callback(object : SupportSQLiteOpenHelper.Callback(1) {
                override fun onCreate(db: SupportSQLiteDatabase) {
                    db.execSQL(
                        """
                        CREATE TABLE user_config (
                            id INTEGER NOT NULL PRIMARY KEY,
                            name TEXT NOT NULL,
                            employee_id TEXT NOT NULL,
                            section TEXT NOT NULL,
                            company TEXT NOT NULL,
                            basic_salary REAL NOT NULL,
                            house_allowance REAL NOT NULL,
                            medical_allowance REAL NOT NULL,
                            travel_allowance REAL NOT NULL,
                            food_allowance REAL NOT NULL,
                            ot_rate REAL NOT NULL,
                            default_tiffin_bill REAL NOT NULL,
                            default_night_bill REAL NOT NULL,
                            duty_start_time TEXT NOT NULL,
                            duty_end_time TEXT NOT NULL,
                            salary_lag_months INTEGER NOT NULL,
                            onboarding_completed INTEGER NOT NULL
                        )
                        """.trimIndent()
                    )
                    db.execSQL(
                        """
                        CREATE TABLE month_records (
                            month_id TEXT NOT NULL PRIMARY KEY,
                            manual_ot_hours REAL NOT NULL,
                            attendance_bonus REAL NOT NULL,
                            absent_days REAL NOT NULL,
                            received_override REAL,
                            opening_balance_override REAL,
                            rent_expense REAL NOT NULL,
                            electricity_expense REAL NOT NULL,
                            gas_expense REAL NOT NULL,
                            internet_expense REAL NOT NULL,
                            food_expense REAL NOT NULL,
                            medical_expense REAL NOT NULL,
                            shopping_expense REAL NOT NULL,
                            note TEXT NOT NULL
                        )
                        """.trimIndent()
                    )
                    db.execSQL(
                        """
                        CREATE TABLE misc_expenses (
                            id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                            month_id TEXT NOT NULL,
                            label TEXT NOT NULL,
                            amount REAL NOT NULL,
                            sort_order INTEGER NOT NULL
                        )
                        """.trimIndent()
                    )
                    db.execSQL(
                        """
                        CREATE TABLE ot_entries (
                            id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                            date TEXT NOT NULL,
                            is_absent INTEGER NOT NULL,
                            day_ot_hours REAL NOT NULL,
                            has_night_ot INTEGER NOT NULL,
                            night_ot_hours REAL NOT NULL,
                            night_bill REAL NOT NULL,
                            has_tiffin INTEGER NOT NULL,
                            tiffin_bill REAL NOT NULL,
                            note TEXT NOT NULL
                        )
                        """.trimIndent()
                    )
                    db.execSQL(
                        """
                        CREATE TABLE loans (
                            id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                            direction TEXT NOT NULL,
                            person_name TEXT NOT NULL,
                            amount REAL NOT NULL,
                            date TEXT NOT NULL,
                            due_date TEXT,
                            monthly_installment REAL NOT NULL,
                            note TEXT NOT NULL
                        )
                        """.trimIndent()
                    )
                    db.execSQL(
                        """
                        CREATE TABLE loan_payments (
                            id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                            loan_id INTEGER NOT NULL,
                            amount REAL NOT NULL,
                            date TEXT NOT NULL,
                            note TEXT NOT NULL
                        )
                        """.trimIndent()
                    )
                    db.execSQL(
                        """
                        INSERT INTO user_config VALUES (
                            1, 'Hasanur', 'EMP-101', 'Sewing', 'Dhaka Garments',
                            12000.0, 6000.0, 750.0, 450.0, 1250.0, 90.0,
                            100.0, 120.0, '08:00', '16:00', 1, 1
                        )
                        """.trimIndent()
                    )
                    db.execSQL(
                        """
                        INSERT INTO month_records VALUES (
                            '2026-11', 24.0, 500.0, 0.0, NULL, NULL,
                            4500.0, 600.0, 400.0, 500.0, 3500.0, 200.0, 0.0, 'Initial month'
                        )
                        """.trimIndent()
                    )
                }

                override fun onUpgrade(db: SupportSQLiteDatabase, oldVersion: Int, newVersion: Int) {}
            })
            .build()

        val helper = FrameworkSQLiteOpenHelperFactory().create(config)
        val db = helper.writableDatabase
        AppDatabase.MIGRATION_1_2.migrate(db)

        db.query("SELECT wife_expense, rent_expense FROM month_records WHERE month_id = '2026-11'").use { c ->
            assertTrue(c.moveToFirst())
            assertEquals(0.0, c.getDouble(0), 0.001)
            assertEquals(4500.0, c.getDouble(1), 0.001)
        }
        db.query("SELECT name, tiffin_after_hours, count_loans_in_balance, carry_over_cash, language_code FROM user_config WHERE id = 1").use { c ->
            assertTrue(c.moveToFirst())
            assertEquals("Hasanur", c.getString(0))
            assertEquals(10.0, c.getDouble(1), 0.001)
            assertEquals(1, c.getInt(2))
            assertEquals(1, c.getInt(3))
            assertEquals("en", c.getString(4))
        }
        helper.close()
        context.deleteDatabase(dbName)
    }

    @Test
    fun `room in-memory dao transaction and cascade delete work properly`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        try {
            val writable = db.openHelper.writableDatabase
            writable.query("PRAGMA secure_delete=ON;").use { cursor ->
                assertTrue(cursor.moveToFirst())
                assertEquals(1, cursor.getInt(0))
            }
            writable.query("PRAGMA temp_store=MEMORY;").use { it.moveToFirst() }

            val loanId = db.loanDao().upsertLoan(
                LoanEntity(direction = "TOOK", personName = "Karim", amount = 5000.0, date = "2026-11-05")
            )
            db.loanDao().insertPayment(
                LoanPaymentEntity(loanId = loanId, amount = 2000.0, date = "2026-11-20")
            )
            val before = db.loanDao().getLoansWithPaymentsOnce()
            assertEquals(1, before.size)
            assertEquals(1, before[0].payments.size)

            db.loanDao().deleteLoanById(loanId)
            val after = db.loanDao().getLoansWithPaymentsOnce()
            assertTrue(after.isEmpty())
        } finally {
            db.close()
        }
    }

    @Test
    fun `backup manager validates legacy json and rejects malformed payloads`() {
        val legacyJson = """
            {
              "p": {"name": "Rahim", "id": "42", "section": "QC", "company": "ABC"},
              "s": {"basic": 10000, "house": 5000, "med": 750, "travel": 450, "food": 1250, "rate": 85, "lag": 1},
              "months": [{"id": "2026-10", "ot": 10, "att": 500, "abs": 0, "fixed": {"rent": 4000, "wife": 1500, "elec": 500, "gas": 400, "net": 500, "food": 3000, "med": 0, "shop": 0}, "misc": [["Tea", 120]], "note": "Good"}],
              "ot": [{"date": "2026-10-05", "hrs": 3, "night": false, "tif": true, "tifAmt": 100, "note": "Busy"}],
              "loans": [{"dir": "took", "person": "Jamal", "amt": 2000, "date": "2026-10-02", "pays": [{"date": "2026-10-15", "amt": 500}]}],
              "lang": "bn"
            }
        """.trimIndent()

        val parsed = BackupManager.parseAndValidateBackup(legacyJson)
        assertTrue(parsed.isSuccess)
        val payload = parsed.getOrThrow()
        assertEquals("Rahim", payload.config.name)
        assertEquals("bn", payload.config.languageCode)
        assertEquals(1500.0, payload.months[0].month.wifeExpense, 0.001)
        assertEquals(1, payload.otEntries.size)
        assertEquals(1, payload.loans.size)
        assertEquals(1, payload.loans[0].payments.size)

        val invalidResult = BackupManager.parseAndValidateBackup("{bad json")
        assertTrue(invalidResult.isFailure)
    }

    @Test
    fun `csv exporter neutralizes formula injection prefixes`() {
        val safe1 = BackupManager.csvSafeField("=CMD|'/C calc'!A0")
        val safe2 = BackupManager.csvSafeField("+SUM(1,2)")
        val safe3 = BackupManager.csvSafeField("  =HYPERLINK(\"http://evil\")")
        val safe4 = BackupManager.csvSafeField("line1\rline2")
        assertFalse(safe1.startsWith("="))
        assertTrue(safe1.startsWith("'="))
        assertTrue(safe2 == "\"'+SUM(1,2)\"")
        assertTrue(safe3.startsWith("\"'  ="))
        assertEquals("\"line1\rline2\"", safe4)
    }

    @Test
    fun `linear finance calculator computes direct monthly salary and bangla digits`() {
        assertEquals("1250.5", FinanceCalculator.normalizeNumberInput("১২৫০.৫"))
        val config = UserConfigEntity(
            basicSalary = 12000.0,
            houseAllowance = 6000.0,
            medicalAllowance = 750.0,
            travelAllowance = 450.0,
            foodAllowance = 1250.0,
            otRate = 100.0,
            salaryLagMonths = 1,
            carryOverCash = true
        )
        val m1 = MonthWithMisc(
            month = MonthRecordEntity(monthId = "2026-10", rentExpense = 5000.0, receivedOverride = 20000.0),
            miscExpenses = emptyList()
        )
        val m2 = MonthWithMisc(
            month = MonthRecordEntity(monthId = "2026-11", rentExpense = 5000.0),
            miscExpenses = emptyList()
        )
        val ot = listOf(
            OtEntryEntity(date = "2026-10-12", dayOtHours = 4.0, hasTiffin = true, tiffinBill = 100.0)
        )
        val state = FinanceCalculator.computeDashboard(
            config = config,
            monthsWithMisc = listOf(m1, m2),
            otEntries = ot,
            loansWithPayments = listOf(
                LoanWithPayments(
                    LoanEntity(id = 1, direction = "TOOK", personName = "A", amount = 1000.0, date = "2026-11-01"),
                    emptyList()
                )
            ),
            todayDate = "2026-11-15"
        )
        assertEquals(2, state.months.size)
        val oct = state.months[0]
        val nov = state.months[1]
        assertEquals(20950.0, oct.earnedThisMonth, 0.01) // 20450 gross + 400 OT + 100 tiffin
        assertEquals(20000.0, oct.income, 0.01)
        assertEquals(15000.0, oct.closingBalance, 0.01) // 20000 - 5000
        assertEquals(20450.0, nov.income, 0.01) // direct monthly salary
        assertEquals(0.0, nov.openingBalance, 0.01)
        assertEquals(15450.0, nov.netSurplus, 0.01) // 20450 - 5000
        assertEquals(15450.0, nov.closingBalance, 0.01)
        assertEquals(1000.0, state.loanTotals.youOwe, 0.01)
    }

    @Test
    fun `tolerant backup restore handles BOM null fields missing formatVersion and variant types`() {
        val olderNativeWithNullsAndBom = "\uFEFF" + """
            {
              "profile": {"name": "Karim", "employeeId": null, "section": "QC", "company": null, "languageCode": "bn"},
              "salary": {"basic": "15000", "house": 7500, "medical": null, "travel": 450, "food": 1250, "otRate": "95", "salaryLagMonths": 1, "countLoansInBalance": "true", "carryOverCash": 0},
              "months": [{"monthId": "2026-1", "manualOtHours": 8, "rent": "4500", "misc": [{"label": "Snack", "amount": "150"}, ["Bus", 60]], "note": null}],
              "otEntries": [{"date": "2026-1-5", "isAbsent": 0, "dayOtHours": "2.5", "hasNightOt": false, "hasTiffin": 1, "tiffinBill": 100, "note": null}],
              "loans": [{"direction": "took", "personName": "Salam", "amount": "3000", "date": "2026-1-3", "dueDate": null, "payments": [{"date": "2026-1-9", "amount": "500", "note": null}]}]
            }
        """.trimIndent()

        val nativeRes = BackupManager.parseAndValidateBackup(olderNativeWithNullsAndBom)
        assertTrue("Expected older native backup to parse: ${nativeRes.exceptionOrNull()}", nativeRes.isSuccess)
        val nativePayload = nativeRes.getOrThrow()
        assertEquals("Karim", nativePayload.config.name)
        assertEquals("bn", nativePayload.config.languageCode)
        assertEquals(15000.0, nativePayload.config.basicSalary, 0.001)
        assertEquals(false, nativePayload.config.carryOverCash)
        assertEquals("2026-01", nativePayload.months[0].month.monthId)
        assertEquals(2, nativePayload.months[0].miscExpenses.size)
        assertEquals("2026-01-05", nativePayload.otEntries[0].date)
        assertEquals("2026-01-03", nativePayload.loans[0].loan.date)
        assertEquals(1, nativePayload.loans[0].payments.size)

        val legacyWithNulls = """
            {
              "p": null,
              "s": {"basic": "12000", "house": 6000, "loanOn": true, "carry": false, "lag": "0"},
              "months": [{"id": "2026-2", "ot": "5", "fixed": {"rent": "4000", "food": null}, "misc": [["Tea", "80"], {"label": "Paper", "amount": 20}], "note": null}],
              "ot": [{"date": "2026-2-4", "absent": 0, "hrs": "3", "tif": 1, "tifAmt": 100}],
              "loans": [{"dir": "gave", "person": "Rina", "amt": 1500, "date": "2026-2-1", "pays": [{"date": "2026-2-8", "amt": 300}]}],
              "lang": "en"
            }
        """.trimIndent()

        val legacyRes = BackupManager.parseAndValidateBackup(legacyWithNulls)
        assertTrue("Expected legacy backup with nulls to parse: ${legacyRes.exceptionOrNull()}", legacyRes.isSuccess)
        val legacyPayload = legacyRes.getOrThrow()
        assertEquals(12000.0, legacyPayload.config.basicSalary, 0.001)
        assertEquals(true, legacyPayload.config.countLoansInBalance)
        assertEquals(false, legacyPayload.config.carryOverCash)
        assertEquals(0, legacyPayload.config.salaryLagMonths)
        assertEquals("2026-02", legacyPayload.months[0].month.monthId)
        assertEquals(2, legacyPayload.months[0].miscExpenses.size)
        assertEquals("2026-02-04", legacyPayload.otEntries[0].date)
        assertEquals("GAVE", legacyPayload.loans[0].loan.direction)
        assertEquals(1, legacyPayload.loans[0].payments.size)
    }

    @Test
    fun `replaceAllData restores full snapshot cleanly with foreign keys enabled`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        try {
            db.openHelper.writableDatabase.execSQL("PRAGMA foreign_keys=ON;")
            val repo = com.example.data.repository.FinanceRepository(db)
            val raw = """
                {
                  "formatVersion": 1,
                  "profile": {"name": "Hasanur", "employeeId": "101", "section": "Line A", "company": "Salarix", "languageCode": "en"},
                  "salary": {"basic": 14000, "house": 7000, "medical": 750, "travel": 450, "food": 1250, "otRate": 90},
                  "months": [{"monthId": "2026-11", "rent": 4500, "wife": 2000, "misc": [{"label": "Tea", "amount": 100}]}],
                  "otEntries": [{"date": "2026-10-20", "dayOtHours": 3.0, "tiffinBill": 100.0}],
                  "loans": [{"direction": "TOOK", "personName": "Tariq", "amount": 5000.0, "date": "2026-11-02", "payments": [{"date": "2026-11-15", "amount": 1500.0}]}]
                }
            """.trimIndent()
            val payload = BackupManager.parseAndValidateBackup(raw).getOrThrow()
            repo.replaceAllData(payload.config, payload.months, payload.otEntries, payload.loans)

            val snap = repo.getSnapshot()
            assertEquals("Hasanur", snap.config.name)
            assertEquals(2, snap.months.size) // 2026-11 + auto-created 2026-10 for OT entry
            assertEquals(1, snap.otEntries.size)
            assertEquals(1, snap.loans.size)
            assertEquals(1, snap.loans[0].payments.size)
            assertEquals(1500.0, snap.loans[0].payments[0].amount, 0.001)
        } finally {
            db.close()
        }
    }
}
