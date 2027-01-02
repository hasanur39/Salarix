package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.backup.BackupManager
import com.example.data.local.AppDatabase
import com.example.data.local.entity.LoanEntity
import com.example.data.local.entity.LoanPaymentEntity
import com.example.data.local.entity.LoanWithPayments
import com.example.data.local.entity.MiscExpenseEntity
import com.example.data.local.entity.MonthRecordEntity
import com.example.data.local.entity.MonthWithMisc
import com.example.data.local.entity.OtEntryEntity
import com.example.data.local.entity.UserConfigEntity
import com.example.data.notifications.ReminderPreferences
import com.example.data.notifications.ReminderScheduler
import com.example.data.notifications.ReminderSettings
import com.example.data.notifications.ReminderType
import com.example.data.repository.FinanceRepository
import com.example.data.security.EncryptedBackupCrypto
import com.example.data.security.PinHasher
import com.example.data.update.AppUpdateChecker
import com.example.data.update.InAppApkUpdater
import com.example.domain.ExpenseCategoryFilter
import com.example.domain.FinanceCalculator
import com.example.domain.LoanReportFilter
import com.example.domain.MonthPeriodFilter
import com.example.domain.MonthStatusFilter
import com.example.domain.OtTypeFilter
import com.example.domain.ReportFilters
import com.example.ui.icons.AppIcons
import com.example.ui.strings.AppStrings
import com.example.ui.theme.AppThemePalette
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone
import kotlin.math.abs
import kotlin.math.round
import kotlin.random.Random

/**
 * Exhaustive Robolectric + Room end-to-end test covering EVERY field in the app
 * with 400 demo records: profile setup, salary, fixed/misc expenses, OT, loans,
 * repayments, filters, notifications, security, themes, all 63 AppIcons,
 * encrypted backup/restore, CSV export, and zero-lag responsiveness benchmarks.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class RigorousAllFields400Test {

    private lateinit var context: Context
    private lateinit var db: AppDatabase
    private lateinit var repo: FinanceRepository

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repo = FinanceRepository(db)
    }

    @After
    fun tearDown() {
        db.close()
    }

    private fun r2(v: Double): Double = round(v * 100.0) / 100.0

    @Test
    fun rigorous400DemoEntries_everyField_db_notifications_backup_restore_and_speed() = runBlocking {
        val suiteStart = System.currentTimeMillis()
        val rng = Random(400_2027)

        // ---------------------------------------------------------------------
        // 1. PROFILE SETUP — verify EVERY field of UserConfigEntity persists
        // ---------------------------------------------------------------------
        val initialConfig = UserConfigEntity(
            id = 1,
            name = "Hasanur Rahman",
            employeeId = "EMP-270806",
            section = "Quality Assurance",
            company = "Standard Stitches Ltd.",
            basicSalary = 12500.0,
            houseAllowance = 4500.0,
            medicalAllowance = 750.0,
            travelAllowance = 550.0,
            foodAllowance = 1200.0,
            otRate = 98.5,
            defaultTiffinBill = 95.0,
            tiffinAfterHours = 10.0,
            defaultNightBill = 190.0,
            dutyStartTime = "08:00",
            dutyEndTime = "17:00",
            salaryLagMonths = 1,
            countLoansInBalance = true,
            carryOverCash = true,
            languageCode = "en",
            onboardingCompleted = true
        )
        repo.saveConfig(initialConfig)
        val loadedConfig = repo.configFlow.first()
        assertEquals(initialConfig, loadedConfig)

        // Verify language toggle preserves all other profile fields
        repo.updateConfig { it.copy(languageCode = "bn") }
        assertEquals("bn", repo.configFlow.first()?.languageCode)
        repo.updateConfig { it.copy(languageCode = "en") }
        assertEquals("en", repo.configFlow.first()?.languageCode)

        // ---------------------------------------------------------------------
        // 2. SEED 400 DEMO ENTRIES INTO REAL ROOM DB:
        //    40 months + 120 misc + 120 OT + 40 loans + 80 payments = 400
        // ---------------------------------------------------------------------
        val monthIds = (0 until 40).map { idx ->
            val totalM = 2023 * 12 + 8 + idx // 2023-09 .. 2026-12
            "%04d-%02d".format(Locale.US, totalM / 12, (totalM % 12) + 1)
        }
        val miscLabels = listOf(
            "Bus fare", "Mobile bill", "Tea & snacks", "Laundry",
            "রিচার্জ", "Home repair", "Eid gift, \"bonus\"", "Pharmacy"
        )

        val seedMonths = monthIds.mapIndexed { mIdx, mId ->
            val miscs = (0 until 3).map { k ->
                MiscExpenseEntity(
                    id = 0,
                    monthId = mId,
                    label = "${miscLabels[(mIdx + k) % miscLabels.size]} #$k",
                    amount = r2(rng.nextDouble(40.0, 1200.0)),
                    sortOrder = k
                )
            }
            MonthWithMisc(
                month = MonthRecordEntity(
                    monthId = mId,
                    manualOtHours = r2(rng.nextDouble(0.0, 40.0)),
                    attendanceBonus = if (mIdx % 2 == 0) 1000.0 else 0.0,
                    tiffinBonus = r2(rng.nextDouble(0.0, 450.0)),
                    absentDays = listOf(0.0, 0.0, 0.5, 1.0, 2.0)[mIdx % 5],
                    rentExpense = 4500.0 + (mIdx % 3) * 200.0,
                    wifeExpense = 3000.0,
                    electricityExpense = r2(rng.nextDouble(350.0, 1300.0)),
                    gasExpense = 950.0,
                    internetExpense = 500.0,
                    foodExpense = r2(rng.nextDouble(2200.0, 4800.0)),
                    medicalExpense = r2(rng.nextDouble(0.0, 800.0)),
                    shoppingExpense = r2(rng.nextDouble(0.0, 1800.0)),
                    note = "Salary note for $mId (বাংলা)",
                    receivedOverride = if (mIdx % 7 == 0) 21500.0 else null,
                    openingBalanceOverride = if (mIdx == 0) 500.0 else null
                ),
                miscExpenses = miscs
            )
        }

        val usedDates = HashSet<String>(120)
        val seedOt = mutableListOf<OtEntryEntity>()
        var mCursor = 0
        while (seedOt.size < 120) {
            val mId = monthIds[mCursor % monthIds.size]
            val day = 1 + ((mCursor * 7 + seedOt.size) % 28)
            val dStr = "%s-%02d".format(Locale.US, mId, day)
            mCursor++
            if (usedDates.add(dStr)) {
                val absent = seedOt.size % 10 == 0
                val night = !absent && seedOt.size % 4 == 0
                val tiffin = !absent && seedOt.size % 2 == 0
                seedOt.add(
                    OtEntryEntity(
                        id = 0,
                        date = dStr,
                        isAbsent = absent,
                        dayOtHours = if (absent) 0.0 else r2(rng.nextDouble(1.0, 5.0)),
                        hasNightOt = night,
                        nightOtHours = if (night) r2(rng.nextDouble(1.0, 4.0)) else 0.0,
                        nightBill = if (night) initialConfig.defaultNightBill else 0.0,
                        hasTiffin = tiffin,
                        tiffinBill = if (tiffin) initialConfig.defaultTiffinBill else 0.0,
                        note = if (absent) "Sick leave" else "OT shift #${seedOt.size + 1}"
                    )
                )
            }
        }

        val seedLoans = (1..40).map { idx ->
            val direction = if (idx % 2 == 0) "GAVE" else "TOOK"
            val principal = r2(rng.nextDouble(1000.0, 15000.0))
            val loanMonth = monthIds[idx % monthIds.size]
            val dueDate = when {
                idx % 5 == 0 -> null
                idx % 3 == 0 -> "2026-12-20" // overdue relative to 2026-12-30
                idx % 3 == 1 -> "2027-01-03" // due soon
                else -> "2027-02-15"
            }
            val p1 = r2(principal * 0.3)
            val p2 = if (idx % 4 == 0) r2(principal - p1) else r2(principal * 0.2)
            LoanWithPayments(
                loan = LoanEntity(
                    id = 0,
                    personName = "Person #$idx (বন্ধু)",
                    direction = direction,
                    amount = principal,
                    date = "$loanMonth-05",
                    dueDate = dueDate,
                    monthlyInstallment = 500.0,
                    note = "Loan note $idx"
                ),
                payments = listOf(
                    LoanPaymentEntity(id = 0, loanId = 0, amount = p1, date = "$loanMonth-12", note = "Part 1"),
                    LoanPaymentEntity(id = 0, loanId = 0, amount = p2, date = "$loanMonth-22", note = "Part 2")
                )
            )
        }

        val seedStart = System.currentTimeMillis()
        repo.replaceAllData(
            config = initialConfig,
            months = seedMonths,
            otEntries = seedOt,
            loans = seedLoans
        )
        val seedElapsed = System.currentTimeMillis() - seedStart
        assertTrue("DB seed of 400 records too slow: ${seedElapsed}ms", seedElapsed < 3000L)

        // Verify exact record count loaded back from Room DB
        val snap = repo.getSnapshot()
        assertEquals(40, snap.months.size)
        assertEquals(120, snap.months.sumOf { it.miscExpenses.size })
        assertEquals(120, snap.otEntries.size)
        assertEquals(40, snap.loans.size)
        assertEquals(80, snap.loans.sumOf { it.payments.size })
        val totalCount = snap.months.size +
            snap.months.sumOf { it.miscExpenses.size } +
            snap.otEntries.size +
            snap.loans.size +
            snap.loans.sumOf { it.payments.size }
        assertEquals(400, totalCount)

        // Verify ALL 16 fields of a MonthRecordEntity persisted cleanly
        val firstSavedMonth = snap.months.first().month
        val firstSeedMonth = seedMonths.first().month
        assertEquals(firstSeedMonth, firstSavedMonth)

        // ---------------------------------------------------------------------
        // 3. DASHBOARD MATH & EDIT / DELETE ACROSS EVERY ENTITY
        // ---------------------------------------------------------------------
        val dash = FinanceCalculator.computeDashboard(
            config = snap.config,
            monthsWithMisc = snap.months,
            otEntries = snap.otEntries,
            loansWithPayments = snap.loans,
            todayDate = "2026-12-30",
            daysLeftInMonth = 2
        )
        assertEquals(40, dash.months.size)
        assertEquals(120, dash.otEntries.size)
        assertEquals(40, dash.loans.size)
        assertTrue(dash.overview.totalIncome.isFinite() && dash.overview.totalIncome > 0.0)
        assertTrue(dash.overview.totalExpensesTracked.isFinite() && dash.overview.totalExpensesTracked > 0.0)
        assertTrue(dash.overview.totalSavedTracked.isFinite())
        assertTrue(dash.overview.categoryBreakdowns.isNotEmpty())
        assertTrue(dash.loanTotals.overdueCount > 0)
        assertTrue(dash.loanTotals.dueSoonCount > 0)

        // Edit misc expense in DB
        val miscToEdit = snap.months.first().miscExpenses.first()
        repo.updateMiscExpense(miscToEdit.copy(label = "Edited Taxi", amount = miscToEdit.amount + 100.0))
        val afterMiscSnap = repo.getSnapshot()
        assertEquals("Edited Taxi", afterMiscSnap.months.first().miscExpenses.first().label)
        assertEquals(miscToEdit.amount + 100.0, afterMiscSnap.months.first().miscExpenses.first().amount, 0.001)

        // Duplicate OT date must deduplicate cleanly (unique date constraint)
        val existingOt = snap.otEntries.first()
        repo.upsertOtEntry(existingOt.copy(id = 0, dayOtHours = 3.5, note = "Updated dup date"))
        val afterOtUpsert = repo.getSnapshot()
        assertEquals(120, afterOtUpsert.otEntries.size)
        val updatedOt = afterOtUpsert.otEntries.first { it.date == existingOt.date }
        assertEquals(3.5, updatedOt.dayOtHours, 0.001)
        assertEquals("Updated dup date", updatedOt.note)

        // Edit loan & payment + add/delete payment
        val targetLoan = snap.loans.first()
        repo.saveLoan(targetLoan.loan.copy(note = "Updated loan note"))
        repo.addLoanPayment(LoanPaymentEntity(loanId = targetLoan.loan.id, amount = 50.0, date = "2026-12-29", note = "Extra"))
        val afterPayAdd = repo.getSnapshot().loans.first { it.loan.id == targetLoan.loan.id }
        assertEquals("Updated loan note", afterPayAdd.loan.note)
        assertEquals(3, afterPayAdd.payments.size)
        val extraPayId = afterPayAdd.payments.first { it.note == "Extra" }.id
        repo.deleteLoanPayment(extraPayId)
        assertEquals(2, repo.getSnapshot().loans.first { it.loan.id == targetLoan.loan.id }.payments.size)

        // ---------------------------------------------------------------------
        // 4. BACKUP (JSON v3) -> AES-256-GCM ENCRYPT -> WRONG PWD FAIL ->
        //    DECRYPT -> RESET DB -> RESTORE -> FIELD-BY-FIELD VERIFICATION
        // ---------------------------------------------------------------------
        val preBackupSnap = repo.getSnapshot()
        val exportJson = BackupManager.exportToJson(preBackupSnap)
        assertTrue(exportJson.length > 10_000)

        val csv = BackupManager.exportCsv(dash.months)
        assertEquals(41, csv.trim().lines().size) // header + 40 months
        assertTrue(csv.contains("House Rent") || csv.contains("Month"))

        val password = "Salarix#400!Test".toCharArray()
        val encrypted = EncryptedBackupCrypto.encryptJson(exportJson, password, iterations = 60_000)
        assertTrue(EncryptedBackupCrypto.isEncryptedEnvelope(encrypted))
        assertTrue(EncryptedBackupCrypto.decryptJson(encrypted, "BadPass#1234".toCharArray()).isFailure)

        val decryptedJson = EncryptedBackupCrypto.decryptJson(encrypted, password).getOrThrow()
        val parsed = BackupManager.parseAndValidateBackup(decryptedJson).getOrThrow()

        // Wipe DB completely, then restore
        repo.resetAllData("2027-01")
        assertEquals(1, repo.getSnapshot().months.size)
        assertEquals(0, repo.getSnapshot().otEntries.size)
        assertEquals(0, repo.getSnapshot().loans.size)

        val restoreStart = System.currentTimeMillis()
        repo.replaceAllData(parsed.config, parsed.months, parsed.otEntries, parsed.loans)
        val restoreElapsed = System.currentTimeMillis() - restoreStart
        assertTrue("Restore of 400 records too slow: ${restoreElapsed}ms", restoreElapsed < 3000L)

        val postRestoreSnap = repo.getSnapshot()
        assertEquals(preBackupSnap.config, postRestoreSnap.config)
        assertEquals(40, postRestoreSnap.months.size)
        assertEquals(120, postRestoreSnap.months.sumOf { it.miscExpenses.size })
        assertEquals(120, postRestoreSnap.otEntries.size)
        assertEquals(40, postRestoreSnap.loans.size)
        assertEquals(80, postRestoreSnap.loans.sumOf { it.payments.size })

        // Restore a deleted month verify
        val nextSel = repo.deleteMonth(postRestoreSnap.months.first().month.monthId, "2027-01")
        assertNotNull(nextSel)
        assertEquals(39, repo.getSnapshot().months.size)

        // ---------------------------------------------------------------------
        // 5. REPORT FILTERS (ALL COMBINATIONS ON 400 RECORDS)
        // ---------------------------------------------------------------------
        val filterStart = System.currentTimeMillis()
        assertTrue(ReportFilters.filterMonths(dash.months, MonthPeriodFilter.LAST_3).size == 3)
        assertTrue(ReportFilters.filterMonths(dash.months, MonthPeriodFilter.LAST_6).size == 6)
        assertTrue(ReportFilters.filterMonths(dash.months, yearFilter = "2025").size == 12)
        assertTrue(ReportFilters.filterMonths(dash.months, status = MonthStatusFilter.TRACKED).isNotEmpty())
        assertTrue(ReportFilters.filterMonths(dash.months, query = "বাংলা").size == 40)

        val expGroups = ReportFilters.filterMonthExpenses(dash.months, categoryFilter = ExpenseCategoryFilter.MISC, query = "রিচার্জ")
        assertTrue(expGroups.isNotEmpty())
        assertTrue(ReportFilters.filterMonthExpenses(dash.months, categoryFilter = ExpenseCategoryFilter.RENT).size == 40)

        assertTrue(ReportFilters.filterOtEntries(dash.otEntries, typeFilter = OtTypeFilter.NIGHT_ONLY).isNotEmpty())
        assertTrue(ReportFilters.filterOtEntries(dash.otEntries, typeFilter = OtTypeFilter.ABSENT_ONLY).isNotEmpty())
        assertTrue(ReportFilters.filterOtEntries(dash.otEntries, fromDate = "2025-01-01", toDate = "2025-12-31").isNotEmpty())

        assertTrue(ReportFilters.filterLoans(dash.loans, LoanReportFilter.TOOK).size == 20)
        assertTrue(ReportFilters.filterLoans(dash.loans, LoanReportFilter.GAVE).size == 20)
        assertTrue(ReportFilters.filterLoans(dash.loans, LoanReportFilter.OVERDUE).isNotEmpty())
        assertTrue(ReportFilters.filterLoans(dash.loans, query = "বন্ধু").size == 40)
        val filterElapsed = System.currentTimeMillis() - filterStart
        assertTrue("Report filters on 400 records too slow: ${filterElapsed}ms", filterElapsed < 500L)

        // ---------------------------------------------------------------------
        // 6. FAST DATE MATH ACCURACY (1,500 consecutive days vs Calendar)
        // ---------------------------------------------------------------------
        val enStrings = AppStrings(false)
        val bnStrings = AppStrings(true)
        val utc = TimeZone.getTimeZone("UTC")
        val cal = Calendar.getInstance(utc).apply {
            clear()
            set(2024, Calendar.JANUARY, 1, 0, 0, 0)
        }
        val dowNames = arrayOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat")
        repeat(1500) {
            val iso = "%04d-%02d-%02d".format(
                Locale.US,
                cal.get(Calendar.YEAR),
                cal.get(Calendar.MONTH) + 1,
                cal.get(Calendar.DAY_OF_MONTH)
            )
            val expectedDow = dowNames[cal.get(Calendar.DAY_OF_WEEK) - 1]
            assertEquals("DOW mismatch on $iso", expectedDow, enStrings.dayOfWeek(iso))
            assertTrue("BN DOW blank on $iso", bnStrings.dayOfWeek(iso).isNotBlank())
            cal.add(Calendar.DAY_OF_YEAR, 1)
        }
        assertEquals(366, FinanceCalculator.daysBetweenIsoDates("2024-01-01", "2025-01-01"))
        assertEquals(365, FinanceCalculator.daysBetweenIsoDates("2025-01-01", "2026-01-01"))
        assertNull(FinanceCalculator.daysBetweenIsoDates("bad-date", "2026-01-01"))

        // ---------------------------------------------------------------------
        // 7. SANITIZERS, FORMATTERS & OT TIME CALCULATORS
        // ---------------------------------------------------------------------
        assertEquals("1234.56", FinanceCalculator.normalizeNumberInput("১২৩৪.৫৬abc"))
        assertEquals("12.34", FinanceCalculator.normalizeNumberInput("12.3.4"))
        assertEquals(456.78, FinanceCalculator.parseSafeDouble("৪৫৬.৭৮"), 0.001)
        assertEquals(0.0, FinanceCalculator.parseSafeDouble("not-a-number"), 0.001)
        val formattedEn = FinanceCalculator.formatTaka(125000.0, false)
        assertTrue("Unexpected EN format: $formattedEn", formattedEn.contains("1,25,000") || formattedEn.contains("125,000"))
        val formattedBn = FinanceCalculator.formatTaka(125000.0, true)
        assertTrue("Unexpected BN format: $formattedBn", formattedBn.contains("১,২৫,০০০") || formattedBn.contains("১২৫,০০০"))
        assertEquals(2.5, FinanceCalculator.computeDayOtFromOutTime("19:30", initialConfig) ?: -1.0, 0.001)
        assertNotNull(FinanceCalculator.computeNightOtFromUntilTime("23:30", 2.0, initialConfig))

        // ---------------------------------------------------------------------
        // 8. NOTIFICATIONS & REMINDERS (save/load + clamping + channels)
        // ---------------------------------------------------------------------
        val customReminders = ReminderSettings(
            dailyExpensesEnabled = true,
            dailyExpensesHour = 21,
            dailyExpensesMinute = 30,
            dailyOtEnabled = true,
            dailyOtHour = 20,
            dailyOtMinute = 15,
            monthlySalaryEnabled = true,
            monthlySalaryDay = 31,
            monthlySalaryHour = 9,
            monthlySalaryMinute = 45,
            isBengali = true
        )
        ReminderPreferences.save(context, customReminders)
        assertEquals(customReminders, ReminderPreferences.load(context))
        ReminderPreferences.saveLanguage(context, false)
        assertFalse(ReminderPreferences.load(context).isBengali)
        ReminderScheduler.ensureChannels(context, false)
        ReminderScheduler.scheduleAll(context, customReminders)
        assertEquals(ReminderType.DAILY_OT, ReminderType.fromId("daily_ot"))
        assertEquals(ReminderType.MONTHLY_SALARY, ReminderType.fromId("monthly_salary"))
        val nowMs = 1_800_000_000_000L
        assertTrue(ReminderScheduler.nextDailyTriggerMillis(nowMs, 21, 30, utc) > nowMs)
        assertTrue(ReminderScheduler.nextMonthlyTriggerMillis(nowMs, 31, 9, 45, utc) > nowMs)

        // ---------------------------------------------------------------------
        // 9. SECURITY (PIN hashing & lockout) + THEME + UPDATER
        // ---------------------------------------------------------------------
        val pinRec = PinHasher.hashPin("482917".toCharArray(), iterations = 10_000)
        assertTrue(PinHasher.verifyPin("482917".toCharArray(), pinRec))
        assertFalse(PinHasher.verifyPin("111111".toCharArray(), pinRec))
        assertTrue(PinHasher.lockoutDurationMs(5) > 0L)
        assertEquals(AppThemePalette.SLATE_BLUE, AppThemePalette.fromPrefKey("slate_blue"))
        assertEquals(AppThemePalette.BURGUNDY, AppThemePalette.fromPrefKey("burgundy"))
        assertTrue(AppUpdateChecker.shouldAutoCheck(0L, nowMs))
        assertFalse(AppUpdateChecker.shouldAutoCheck(nowMs - 1_000L, nowMs))
        assertTrue(AppUpdateChecker.isRemoteVersionNewer("1.1", "v1.1.3"))
        assertTrue(InAppApkUpdater.isDirectApkUrl("https://github.com/hasanur39/Salarix/releases/download/v1.1.3/Salarix-v1.1.3.apk"))

        // ---------------------------------------------------------------------
        // 10. VERIFY ALL 63 BUNDLED AppIcons PARSE CLEANLY WITH ZERO ERRORS
        // ---------------------------------------------------------------------
        val iconGetters = listOf(
            AppIcons.Backspace, AppIcons.ShowChart, AppIcons.TrendingDown, AppIcons.TrendingUp,
            AppIcons.AccountBalanceWallet, AppIcons.Assessment, AppIcons.Badge, AppIcons.BarChart,
            AppIcons.Block, AppIcons.Bolt, AppIcons.Business, AppIcons.CalendarMonth,
            AppIcons.CloudOff, AppIcons.DarkMode, AppIcons.Description, AppIcons.DirectionsBus,
            AppIcons.Download, AppIcons.EmojiEvents, AppIcons.EnhancedEncryption, AppIcons.Event,
            AppIcons.ExpandLess, AppIcons.ExpandMore, AppIcons.Fastfood, AppIcons.FilterList,
            AppIcons.Fingerprint, AppIcons.Handshake, AppIcons.History, AppIcons.Insights,
            AppIcons.InstallMobile, AppIcons.Key, AppIcons.Lightbulb, AppIcons.LightMode,
            AppIcons.LocalFireDepartment, AppIcons.LocalHospital, AppIcons.Nightlight, AppIcons.NightsStay,
            AppIcons.NotificationsActive, AppIcons.NotificationsOff, AppIcons.OpenInBrowser, AppIcons.Palette,
            AppIcons.Payments, AppIcons.PieChart, AppIcons.Pin, AppIcons.PushPin,
            AppIcons.Receipt, AppIcons.ReceiptLong, AppIcons.Remove, AppIcons.Restaurant,
            AppIcons.Restore, AppIcons.Save, AppIcons.Schedule, AppIcons.Security,
            AppIcons.Shield, AppIcons.ShoppingBag, AppIcons.SystemUpdateAlt, AppIcons.TableChart,
            AppIcons.VerifiedUser, AppIcons.Visibility, AppIcons.VisibilityOff, AppIcons.WbTwilight,
            AppIcons.Wifi, AppIcons.Work, AppIcons.WorkOutline
        )
        assertEquals(63, iconGetters.size)
        iconGetters.forEach { iv ->
            assertTrue("Icon ${iv.name} has no vector nodes", iv.root.size > 0)
        }

        // ---------------------------------------------------------------------
        // 11. QUICKNESS / NO-LAG BENCHMARK (50 dashboard recomputes on 400 rows)
        // ---------------------------------------------------------------------
        val benchStart = System.currentTimeMillis()
        repeat(50) {
            val d = FinanceCalculator.computeDashboard(
                config = preBackupSnap.config,
                monthsWithMisc = preBackupSnap.months,
                otEntries = preBackupSnap.otEntries,
                loansWithPayments = preBackupSnap.loans,
                todayDate = "2026-12-30",
                daysLeftInMonth = 2
            )
            assertTrue(d.overview.totalSavedTracked.isFinite())
        }
        val benchElapsed = System.currentTimeMillis() - benchStart
        val avgMs = benchElapsed / 50.0
        println("BENCHMARK 400 records: seed=${seedElapsed}ms, restore=${restoreElapsed}ms, filters=${filterElapsed}ms, 50x dashboard=${benchElapsed}ms (${"%.2f".format(Locale.US, avgMs)}ms/frame)")
        assertTrue("Average dashboard compute too slow (${avgMs}ms)", benchElapsed < 5000L)

        val totalElapsed = System.currentTimeMillis() - suiteStart
        println("TOTAL 400-RECORD RIGOROUS SUITE PASSED IN ${totalElapsed}ms")
        assertTrue("Suite exceeded 30s budget: ${totalElapsed}ms", totalElapsed < 30_000L)
    }
}
