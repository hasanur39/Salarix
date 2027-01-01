package com.example

import com.example.data.backup.BackupManager
import com.example.data.local.entity.LoanEntity
import com.example.data.local.entity.LoanPaymentEntity
import com.example.data.local.entity.LoanWithPayments
import com.example.data.local.entity.MiscExpenseEntity
import com.example.data.local.entity.MonthRecordEntity
import com.example.data.local.entity.MonthWithMisc
import com.example.data.local.entity.OtEntryEntity
import com.example.data.local.entity.UserConfigEntity
import com.example.data.notifications.ReminderScheduler
import com.example.data.repository.DatabaseSnapshot
import com.example.data.security.EncryptedBackupCrypto
import com.example.data.update.AppUpdateChecker
import com.example.data.update.InAppApkUpdater
import com.example.domain.ExpenseCategoryFilter
import com.example.domain.FinanceCalculator
import com.example.domain.LoanReportFilter
import com.example.domain.MonthPeriodFilter
import com.example.domain.MonthStatusFilter
import com.example.domain.OtTypeFilter
import com.example.domain.ReportFilters
import com.example.ui.strings.AppStrings
import com.example.ui.theme.AppThemePalette
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone
import kotlin.math.abs
import kotlin.math.round
import kotlin.random.Random

/**
 * Rigorous end-to-end stress & quickness test with 220 synthetic records strictly inside test scope.
 * Verifies add/edit/delete math integrity, report filters, v3 JSON & encrypted backup/restore,
 * update checking, offline reminder scheduling, theme palette mapping, and runtime speed.
 */
class RigorousApp200Test {

    private fun r2(v: Double): Double = round(v * 100.0) / 100.0

    @Test
    fun stress220Records_crudBackupEncryptUpdateRemindersAndQuickness() {
        val startedMs = System.currentTimeMillis()
        val rng = Random(20270101)

        val config = UserConfigEntity(
            id = 1,
            name = "Hasanur Rahman",
            employeeId = "270806",
            section = "Quality",
            company = "Standard Stitches",
            basicSalary = 12000.0,
            houseAllowance = 4000.0,
            medicalAllowance = 750.0,
            travelAllowance = 550.0,
            foodAllowance = 1200.0,
            otRate = 95.0,
            defaultTiffinBill = 90.0,
            tiffinAfterHours = 10.0,
            defaultNightBill = 180.0,
            dutyStartTime = "08:00",
            dutyEndTime = "17:00",
            salaryLagMonths = 0,
            countLoansInBalance = true,
            carryOverCash = true,
            languageCode = "en",
            onboardingCompleted = true
        )

        // 1. Create 220 synthetic records:
        //    24 months + 72 misc expenses + 60 OT entries + 24 loans + 40 loan payments = 220 records
        val monthIds = (0 until 24).map { idx ->
            val totalM = 2025 * 12 + idx // 2025-01 .. 2026-12
            "%04d-%02d".format(Locale.US, totalM / 12, (totalM % 12) + 1)
        }

        val miscLabels = listOf(
            "Bus fare", "Mobile bill", "Tea & snacks", "Laundry", "Medicine",
            "রিচার্জ", "Home repair", "Eid gift & \"bonus\""
        )

        var miscId = 1L
        val months = monthIds.map { mId ->
            val miscs = (0 until 3).map { k ->
                MiscExpenseEntity(
                    id = miscId++,
                    monthId = mId,
                    label = miscLabels[(miscId.toInt() + k) % miscLabels.size],
                    amount = r2(rng.nextDouble(50.0, 950.0)),
                    sortOrder = k
                )
            }
            MonthWithMisc(
                month = MonthRecordEntity(
                    monthId = mId,
                    manualOtHours = r2(rng.nextDouble(4.0, 48.0)),
                    attendanceBonus = if (rng.nextBoolean()) 1000.0 else 0.0,
                    tiffinBonus = r2(rng.nextDouble(0.0, 500.0)),
                    absentDays = listOf(0.0, 0.0, 0.5, 1.0)[rng.nextInt(4)],
                    rentExpense = 4500.0,
                    wifeExpense = 3000.0,
                    electricityExpense = r2(rng.nextDouble(400.0, 1100.0)),
                    gasExpense = 950.0,
                    internetExpense = 500.0,
                    foodExpense = r2(rng.nextDouble(2200.0, 4500.0)),
                    medicalExpense = r2(rng.nextDouble(0.0, 600.0)),
                    shoppingExpense = r2(rng.nextDouble(0.0, 1400.0)),
                    note = "Auto stress $mId",
                    receivedOverride = null,
                    openingBalanceOverride = null
                ),
                miscExpenses = miscs
            )
        }.toMutableList()

        val usedDates = mutableSetOf<String>()
        var otId = 1L
        val otEntries = mutableListOf<OtEntryEntity>()
        while (otEntries.size < 60) {
            val mId = monthIds[rng.nextInt(monthIds.size)]
            val day = rng.nextInt(1, 29)
            val dStr = "%s-%02d".format(Locale.US, mId, day)
            if (usedDates.add(dStr)) {
                val absent = rng.nextInt(12) == 0
                val night = !absent && rng.nextInt(4) == 0
                val tiffin = !absent && rng.nextBoolean()
                otEntries.add(
                    OtEntryEntity(
                        id = otId++,
                        date = dStr,
                        isAbsent = absent,
                        dayOtHours = if (absent) 0.0 else r2(rng.nextDouble(1.0, 4.5)),
                        hasNightOt = night,
                        nightOtHours = if (night) r2(rng.nextDouble(1.5, 4.0)) else 0.0,
                        nightBill = if (night) config.defaultNightBill else 0.0,
                        hasTiffin = tiffin,
                        tiffinBill = if (tiffin) config.defaultTiffinBill else 0.0,
                        note = if (absent) "Leave" else "Shift OT"
                    )
                )
            }
        }

        var paymentId = 1L
        val loans = (1..24).map { idx ->
            val direction = if (idx % 2 == 0) "GAVE" else "TOOK"
            val principal = r2(rng.nextDouble(1000.0, 12000.0))
            val dueMonth = monthIds[idx % monthIds.size]
            val payCount = if (idx <= 16) 2 else 1 // 16*2 + 8*1 = 40 payments
            val payments = (0 until payCount).map {
                LoanPaymentEntity(
                    id = paymentId++,
                    loanId = idx.toLong(),
                    amount = r2(principal * 0.25),
                    date = "$dueMonth-15",
                    note = "Installment ${it + 1}"
                )
            }
            LoanWithPayments(
                loan = LoanEntity(
                    id = idx.toLong(),
                    personName = "Contact #$idx",
                    direction = direction,
                    amount = principal,
                    date = "$dueMonth-05",
                    dueDate = "$dueMonth-28",
                    monthlyInstallment = 500.0,
                    note = "Stress loan $idx"
                ),
                payments = payments
            )
        }.toMutableList()

        val totalRecords = months.size +
            months.sumOf { it.miscExpenses.size } +
            otEntries.size +
            loans.size +
            loans.sumOf { it.payments.size }
        assertEquals(220, totalRecords)

        // 2. Compute dashboard & assert finite math
        val computeStart = System.currentTimeMillis()
        val initialDash = FinanceCalculator.computeDashboard(
            config = config,
            monthsWithMisc = months,
            otEntries = otEntries,
            loansWithPayments = loans,
            todayDate = "2026-12-30",
            daysLeftInMonth = 2
        )
        val computeElapsed = System.currentTimeMillis() - computeStart
        assertTrue("Initial compute too slow: ${computeElapsed}ms", computeElapsed < 1000L)
        assertEquals(24, initialDash.months.size)
        assertEquals(60, initialDash.otEntries.size)
        assertEquals(24, initialDash.loans.size)
        assertTrue(initialDash.overview.totalSavedTracked.isFinite())
        assertTrue(initialDash.overview.totalIncome.isFinite())
        assertTrue(initialDash.overview.totalExpensesTracked.isFinite())

        // 3. Test Add, Edit, and Delete mutations (mirroring Salary, Expenses, OT, Loans screens)
        // Edit misc expense
        val targetMonth = months.first()
        val firstMisc = targetMonth.miscExpenses.first()
        val editedMisc = firstMisc.copy(label = "Updated Taxi", amount = firstMisc.amount + 250.0)
        months[0] = targetMonth.copy(
            miscExpenses = targetMonth.miscExpenses.map { if (it.id == firstMisc.id) editedMisc else it }
        )
        val afterMiscEdit = FinanceCalculator.computeDashboard(
            config = config,
            monthsWithMisc = months,
            otEntries = otEntries,
            loansWithPayments = loans,
            todayDate = "2026-12-30",
            daysLeftInMonth = 2
        )
        assertTrue(
            abs((afterMiscEdit.months.first().miscTotal - initialDash.months.first().miscTotal) - 250.0) < 0.01
        )

        // Delete month (Expenses delete month button & Salary delete month button share deleteMonth)
        val deletedMonthId = months.last().month.monthId
        val deletedMonthExpenses = afterMiscEdit.months.last().totalExpenses
        months.removeAt(months.lastIndex)
        val afterMonthDelete = FinanceCalculator.computeDashboard(
            config = config,
            monthsWithMisc = months,
            otEntries = otEntries,
            loansWithPayments = loans,
            todayDate = "2026-12-30",
            daysLeftInMonth = 2
        )
        assertEquals(23, afterMonthDelete.months.size)
        assertFalse(afterMonthDelete.months.any { it.record.monthId == deletedMonthId })
        assertTrue(
            abs((afterMiscEdit.overview.totalExpensesTracked - afterMonthDelete.overview.totalExpensesTracked) - deletedMonthExpenses) < 0.05
        )

        // Delete OT entry
        val removedOt = otEntries.removeAt(0)
        val afterOtDelete = FinanceCalculator.computeDashboard(
            config = config,
            monthsWithMisc = months,
            otEntries = otEntries,
            loansWithPayments = loans,
            todayDate = "2026-12-30",
            daysLeftInMonth = 2
        )
        assertEquals(59, afterOtDelete.otEntries.size)
        assertFalse(afterOtDelete.otEntries.any { it.entry.id == removedOt.id })

        // Delete loan payment & loan
        val firstLoan = loans.first()
        val remainingPayments = firstLoan.payments.drop(1)
        loans[0] = firstLoan.copy(payments = remainingPayments)
        val removedLoan = loans.removeAt(loans.lastIndex)
        val afterLoanMutation = FinanceCalculator.computeDashboard(
            config = config,
            monthsWithMisc = months,
            otEntries = otEntries,
            loansWithPayments = loans,
            todayDate = "2026-12-30",
            daysLeftInMonth = 2
        )
        assertEquals(23, afterLoanMutation.loans.size)
        assertFalse(afterLoanMutation.loans.any { it.data.loan.id == removedLoan.loan.id })

        // 4. Exercise Report filters + strings (EN & BN)
        val filteredMonths = ReportFilters.filterMonths(
            months = afterLoanMutation.months,
            query = "2025",
            period = MonthPeriodFilter.ALL,
            status = MonthStatusFilter.ALL
        )
        assertTrue(filteredMonths.isNotEmpty())
        val filteredExp = ReportFilters.filterMonthExpenses(
            months = afterLoanMutation.months,
            query = "",
            categoryFilter = ExpenseCategoryFilter.ALL
        )
        assertEquals(23, filteredExp.size)
        val filteredOt = ReportFilters.filterOtEntries(
            entries = afterLoanMutation.otEntries,
            query = "",
            typeFilter = OtTypeFilter.ALL
        )
        assertEquals(59, filteredOt.size)
        val filteredLoans = ReportFilters.filterLoans(
            loans = afterLoanMutation.loans,
            query = "Contact",
            filter = LoanReportFilter.ALL
        )
        assertEquals(23, filteredLoans.size)

        val en = AppStrings(false)
        val bn = AppStrings(true)
        assertTrue(en.copyrightNotice.contains("Hasanur Rahman"))
        assertTrue(bn.copyrightNotice.contains("Hasanur Rahman"))
        assertTrue(en.themeSlateBlue.isNotBlank() && bn.themeSlateBlue.isNotBlank())

        // 5. Exercise Backup JSON v3 export/restore & AES-256-GCM encrypted round-trip
        val snapshot = DatabaseSnapshot(
            config = config,
            months = months,
            otEntries = otEntries,
            loans = loans
        )
        val backupJson = BackupManager.exportToJson(snapshot)
        assertTrue(backupJson.contains("\"formatVersion\": 3") || backupJson.contains("\"formatVersion\":3"))

        val parsedPlain = BackupManager.parseAndValidateBackup(backupJson)
        assertTrue("Plain backup parse failed: ${parsedPlain.exceptionOrNull()}", parsedPlain.isSuccess)
        val payload = parsedPlain.getOrThrow()
        assertEquals(23, payload.months.size)
        assertEquals(59, payload.otEntries.size)
        assertEquals(23, payload.loans.size)
        assertEquals(69, payload.months.sumOf { it.miscExpenses.size })

        val pwd = "StrongPassword#2027".toCharArray()
        val encrypted = EncryptedBackupCrypto.encryptJson(backupJson, pwd, iterations = 60_000)
        assertTrue(EncryptedBackupCrypto.isEncryptedEnvelope(encrypted))
        val wrongPwd = EncryptedBackupCrypto.decryptJson(encrypted, "WrongPassword#00".toCharArray())
        assertTrue(wrongPwd.isFailure)
        val decrypted = EncryptedBackupCrypto.decryptJson(encrypted, pwd)
        assertTrue(decrypted.isSuccess)
        val parsedEnc = BackupManager.parseAndValidateBackup(decrypted.getOrThrow())
        assertTrue(parsedEnc.isSuccess)
        assertEquals(23, parsedEnc.getOrThrow().months.size)

        // 6. Exercise CSV export
        val csv = BackupManager.exportCsv(afterLoanMutation.months)
        assertTrue(csv.isNotBlank())
        assertTrue(csv.trim().lines().size == 24) // header + 23 months

        // 7. Exercise Update checker (24h auto-check, update.json, atom, APK URL safety)
        val now = 1_800_000_000_000L
        assertTrue(AppUpdateChecker.shouldAutoCheck(0L, now))
        assertFalse(AppUpdateChecker.shouldAutoCheck(now - 3_600_000L, now))
        assertTrue(AppUpdateChecker.shouldAutoCheck(now - AppUpdateChecker.AUTO_CHECK_INTERVAL_MS, now))
        assertTrue(AppUpdateChecker.isRemoteVersionNewer("1.1", "v1.1.2"))
        assertFalse(AppUpdateChecker.isRemoteVersionNewer("1.1.2", "v1.1.2"))
        val staticJson = """
            {
              "tag_name": "v1.2.0",
              "name": "Salarix v1.2.0",
              "body": "Slate Blue theme & polish",
              "published_at": "2027-01-01T00:00:00Z",
              "html_url": "https://github.com/hasanur39/Salarix/releases/tag/v1.2.0",
              "assets": [
                {
                  "name": "Salarix-v1.2.0.apk",
                  "browser_download_url": "https://github.com/hasanur39/Salarix/releases/download/v1.2.0/Salarix-v1.2.0.apk"
                }
              ]
            }
        """.trimIndent()
        val release = AppUpdateChecker.parseLatestReleaseJson(staticJson, "hasanur39/Salarix")
        assertNotNull(release)
        assertEquals("v1.2.0", release?.tagName)
        assertTrue(InAppApkUpdater.isDirectApkUrl(release!!.downloadUrl))
        assertNull(AppUpdateChecker.buildReleaseInfoFromTag("hasanur39/Salarix", "../../bad"))

        // 8. Exercise offline ReminderScheduler (daily + monthly + leap year)
        val utc = TimeZone.getTimeZone("UTC")
        val febNow = Calendar.getInstance(utc).apply {
            clear()
            set(2028, Calendar.FEBRUARY, 1, 8, 0, 0)
        }.timeInMillis
        val leapTrigger = ReminderScheduler.nextMonthlyTriggerMillis(febNow, dayOfMonth = 31, hour = 9, minute = 0, timeZone = utc)
        val leapCal = Calendar.getInstance(utc).apply { timeInMillis = leapTrigger }
        assertEquals(2028, leapCal.get(Calendar.YEAR))
        assertEquals(Calendar.FEBRUARY, leapCal.get(Calendar.MONTH))
        assertEquals(29, leapCal.get(Calendar.DAY_OF_MONTH))

        val dailyTrigger = ReminderScheduler.nextDailyTriggerMillis(febNow, hour = 21, minute = 30, timeZone = utc)
        assertTrue(dailyTrigger > febNow)

        // 9. Verify AppThemePalette preference mapping
        assertEquals(AppThemePalette.BURGUNDY, AppThemePalette.fromPrefKey(null))
        assertEquals(AppThemePalette.BURGUNDY, AppThemePalette.fromPrefKey("burgundy"))
        assertEquals(AppThemePalette.SLATE_BLUE, AppThemePalette.fromPrefKey("slate_blue"))
        assertEquals(AppThemePalette.SLATE_BLUE, AppThemePalette.fromPrefKey("SLATE_BLUE"))
        assertEquals(AppThemePalette.BURGUNDY, AppThemePalette.fromPrefKey("unknown"))

        // 10. Quickness benchmark: 25 repeated dashboard cycles must finish comfortably fast
        val benchStart = System.currentTimeMillis()
        repeat(25) {
            val d = FinanceCalculator.computeDashboard(
                config = config,
                monthsWithMisc = months,
                otEntries = otEntries,
                loansWithPayments = loans,
                todayDate = "2026-12-30",
                daysLeftInMonth = 2
            )
            assertTrue(d.overview.totalSavedTracked.isFinite())
        }
        val benchElapsed = System.currentTimeMillis() - benchStart
        assertTrue("25-cycle benchmark too slow: ${benchElapsed}ms", benchElapsed < 5000L)

        val totalElapsed = System.currentTimeMillis() - startedMs
        assertTrue("Total 220-record stress suite too slow: ${totalElapsed}ms", totalElapsed < 15000L)
    }
}
