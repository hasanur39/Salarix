package com.example.domain

import com.example.data.local.entity.LoanWithPayments
import com.example.data.local.entity.MonthWithMisc
import com.example.data.local.entity.OtEntryEntity
import com.example.data.local.entity.UserConfigEntity
import com.example.domain.model.CategoryBreakdown
import com.example.domain.model.FinanceDashboardState
import com.example.domain.model.FixedExpenseKey
import com.example.domain.model.LoanComputed
import com.example.domain.model.LoanMonthCash
import com.example.domain.model.LoanTotals
import com.example.domain.model.MonthComputed
import com.example.domain.model.OtComputed
import com.example.domain.model.OverviewSummary
import com.example.domain.model.SmartInsightsMetrics
import java.text.NumberFormat
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone
import java.util.concurrent.TimeUnit
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToLong

object FinanceCalculator {

    private val banglaDigits = charArrayOf('০', '১', '২', '৩', '৪', '৫', '৬', '৭', '৮', '৯')
    private val indianNumberFormat = ThreadLocal.withInitial {
        NumberFormat.getNumberInstance(Locale.forLanguageTag("en-IN"))
    }

    fun currentMonthId(calendar: Calendar = Calendar.getInstance()): String {
        val y = calendar.get(Calendar.YEAR)
        val m = calendar.get(Calendar.MONTH) + 1
        return "%04d-%02d".format(Locale.US, y, m)
    }

    fun currentDateString(calendar: Calendar = Calendar.getInstance()): String {
        val y = calendar.get(Calendar.YEAR)
        val m = calendar.get(Calendar.MONTH) + 1
        val d = calendar.get(Calendar.DAY_OF_MONTH)
        return "%04d-%02d-%02d".format(Locale.US, y, m, d)
    }

    fun daysLeftInCurrentMonth(calendar: Calendar = Calendar.getInstance()): Int {
        val todayDay = calendar.get(Calendar.DAY_OF_MONTH)
        val maxDays = calendar.getActualMaximum(Calendar.DAY_OF_MONTH)
        return (maxDays - todayDay + 1).coerceAtLeast(1)
    }

    fun daysAgoDateString(daysAgo: Int, calendar: Calendar = Calendar.getInstance()): String {
        val cal = calendar.clone() as Calendar
        cal.add(Calendar.DAY_OF_YEAR, -daysAgo)
        return currentDateString(cal)
    }

    fun daysBetweenIsoDates(fromDate: String, toDate: String): Int? {
        val fromDay = epochDayFromIso(fromDate) ?: return null
        val toDay = epochDayFromIso(toDate) ?: return null
        return (toDay - fromDay)
            .coerceIn(Int.MIN_VALUE.toLong(), Int.MAX_VALUE.toLong())
            .toInt()
    }

    /**
     * Zero-allocation ISO "yyyy-MM-dd" to epoch day (days since 1970-01-01) using Howard Hinnant's algorithm.
     */
    internal fun epochDayFromIso(iso: String): Long? {
        val start = if (iso.isNotEmpty() && iso[0].isWhitespace()) iso.indexOfFirst { !it.isWhitespace() } else 0
        if (start < 0) return null
        var end = iso.length
        while (end > start && iso[end - 1].isWhitespace()) end--
        if (end - start != 10) return null
        if (iso[start + 4] != '-' || iso[start + 7] != '-') return null
        val y = parseFixedDigits(iso, start, 4) ?: return null
        val m = parseFixedDigits(iso, start + 5, 2) ?: return null
        val d = parseFixedDigits(iso, start + 8, 2) ?: return null
        if (m !in 1..12 || d !in 1..31) return null
        val yr = if (m <= 2) y - 1L else y.toLong()
        val era = if (yr >= 0L) yr / 400L else (yr - 399L) / 400L
        val yoe = yr - era * 400L
        val mp = m + if (m > 2) -3 else 9
        val doy = (153L * mp + 2L) / 5L + d - 1L
        val doe = yoe * 365L + yoe / 4L - yoe / 100L + doy
        return era * 146097L + doe - 719468L
    }

    private fun parseFixedDigits(s: String, offset: Int, count: Int): Int? {
        var value = 0
        for (i in 0 until count) {
            val ch = s[offset + i]
            if (ch !in '0'..'9') return null
            value = value * 10 + (ch - '0')
        }
        return value
    }

    fun prevMonthId(monthId: String): String {
        val parts = monthId.split("-")
        if (parts.size != 2) return monthId
        var y = parts[0].toIntOrNull() ?: return monthId
        var m = parts[1].toIntOrNull() ?: return monthId
        m -= 1
        if (m < 1) {
            m = 12
            y -= 1
        }
        return "%04d-%02d".format(Locale.US, y, m)
    }

    fun nextMonthId(monthId: String): String {
        val parts = monthId.split("-")
        if (parts.size != 2) return monthId
        var y = parts[0].toIntOrNull() ?: return monthId
        var m = parts[1].toIntOrNull() ?: return monthId
        m += 1
        if (m > 12) {
            m = 1
            y += 1
        }
        return "%04d-%02d".format(Locale.US, y, m)
    }

    fun parseMinutes(timeStr: String?): Int? {
        if (timeStr.isNullOrBlank()) return null
        val parts = timeStr.trim().split(":")
        if (parts.size != 2) return null
        val h = parts[0].toIntOrNull() ?: return null
        val m = parts[1].toIntOrNull() ?: return null
        if (h !in 0..23 || m !in 0..59) return null
        return h * 60 + m
    }

    fun regularDutyHours(config: UserConfigEntity): Double {
        val start = parseMinutes(config.dutyStartTime) ?: (8 * 60)
        val end = parseMinutes(config.dutyEndTime) ?: (16 * 60)
        var diff = (end - start) / 60.0
        if (diff <= 0.0) diff += 24.0
        return diff
    }

    fun tiffinThresholdOtHours(config: UserConfigEntity): Double {
        val after = if (config.tiffinAfterHours > 0.0) config.tiffinAfterHours else 10.0
        return max(0.0, after - regularDutyHours(config))
    }

    fun nightWindowHours(config: UserConfigEntity): Double {
        val start = parseMinutes(config.dutyStartTime) ?: (8 * 60)
        val end = parseMinutes(config.dutyEndTime) ?: (16 * 60)
        return ((1440 - end + start).coerceAtLeast(0)) / 60.0
    }

    fun computeDayOtFromOutTime(outTime: String, config: UserConfigEntity): Double? {
        val outMin = parseMinutes(outTime) ?: return null
        val dutyEnd = parseMinutes(config.dutyEndTime) ?: (16 * 60)
        val dutyStart = parseMinutes(config.dutyStartTime) ?: (8 * 60)
        var diffMin = outMin - dutyEnd
        if (diffMin < 0 && (dutyEnd >= 20 * 60 || dutyEnd < dutyStart) && outMin < dutyStart) {
            diffMin += 1440
        }
        val raw = diffMin / 60.0
        return max(0.0, (raw * 4.0).roundToLong() / 4.0)
    }

    fun computeNightOtFromUntilTime(
        untilTime: String,
        dayOtHours: Double,
        config: UserConfigEntity
    ): Double? {
        val outMin = parseMinutes(untilTime) ?: return null
        val dutyEnd = parseMinutes(config.dutyEndTime) ?: (16 * 60)
        val dutyStart = parseMinutes(config.dutyStartTime) ?: (8 * 60)
        val endMin = if (outMin >= 720) outMin else 1440 + min(outMin, dutyStart)
        val startMin = dutyEnd + dayOtHours * 60.0
        val raw = (endMin - startMin) / 60.0
        return max(0.0, (raw * 4.0).roundToLong() / 4.0)
    }

    fun computeOtEntry(entry: OtEntryEntity, config: UserConfigEntity): OtComputed {
        val totalHours = if (entry.isAbsent) {
            0.0
        } else {
            entry.dayOtHours + if (entry.hasNightOt) entry.nightOtHours else 0.0
        }
        val threshold = tiffinThresholdOtHours(config)
        val eligible = totalHours > 0.0 && totalHours >= threshold
        val tiffinAmt = if (eligible && entry.hasTiffin) entry.tiffinBill else 0.0
        val nightAmt = if (entry.hasNightOt && !entry.isAbsent) entry.nightBill else 0.0
        val pay = totalHours * config.otRate + tiffinAmt + nightAmt
        return OtComputed(
            entry = entry,
            totalHours = totalHours,
            tiffinEligible = eligible,
            tiffinAmount = tiffinAmt,
            nightAmount = nightAmt,
            totalAmount = pay
        )
    }

    /**
     * Computes all dashboard, monthly, OT, loan, and smart advisor metrics in a single O(M + O + L + P) linear pass.
     */
    fun computeDashboard(
        config: UserConfigEntity,
        monthsWithMisc: List<MonthWithMisc>,
        otEntries: List<OtEntryEntity>,
        loansWithPayments: List<LoanWithPayments>,
        todayDate: String = currentDateString(),
        daysLeftInMonth: Int = daysLeftInCurrentMonth()
    ): FinanceDashboardState {
        val computedOt = otEntries.map { computeOtEntry(it, config) }
        val otByMonth = computedOt.groupBy { it.entry.date.take(7) }

        val loanCashInByMonth = mutableMapOf<String, Double>()
        val loanCashOutByMonth = mutableMapOf<String, Double>()
        val loanMonthsSet = mutableSetOf<String>()

        var oweTotal = 0.0
        var getTotal = 0.0
        var openCount = 0
        var overdueCount = 0
        var dueSoonCount = 0

        val computedLoans = loansWithPayments.map { lwp ->
            val loan = lwp.loan
            val loanMonth = loan.date.take(7)
            if (loanMonth.length == 7) {
                loanMonthsSet.add(loanMonth)
                if (loan.direction == "TOOK") {
                    loanCashInByMonth[loanMonth] = (loanCashInByMonth[loanMonth] ?: 0.0) + loan.amount
                } else {
                    loanCashOutByMonth[loanMonth] = (loanCashOutByMonth[loanMonth] ?: 0.0) + loan.amount
                }
            }

            var paid = 0.0
            lwp.payments.forEach { p ->
                paid += p.amount
                val pMonth = p.date.take(7)
                if (pMonth.length == 7) {
                    loanMonthsSet.add(pMonth)
                    if (loan.direction == "TOOK") {
                        loanCashOutByMonth[pMonth] = (loanCashOutByMonth[pMonth] ?: 0.0) + p.amount
                    } else {
                        loanCashInByMonth[pMonth] = (loanCashInByMonth[pMonth] ?: 0.0) + p.amount
                    }
                }
            }

            val remaining = max(0.0, loan.amount - paid)
            if (remaining > 0.0) openCount++
            if (loan.direction == "TOOK") oweTotal += remaining else getTotal += remaining

            val progress = if (loan.amount > 0.0) min(1f, (paid / loan.amount).toFloat()) else 0f
            val daysUntil = if (remaining > 0.0 && !loan.dueDate.isNullOrBlank()) {
                daysBetweenIsoDates(todayDate, loan.dueDate)
            } else null
            val overdue = remaining > 0.0 && !loan.dueDate.isNullOrBlank() && loan.dueDate < todayDate
            if (overdue) {
                overdueCount++
            } else if (daysUntil != null && daysUntil in 0..7) {
                dueSoonCount++
            }
            val monthsLeft = if (loan.monthlyInstallment > 0.0 && remaining > 0.0) {
                ceil(remaining / loan.monthlyInstallment)
                    .coerceAtMost(Int.MAX_VALUE.toDouble())
                    .toInt()
            } else 0

            LoanComputed(
                data = lwp,
                paidAmount = paid,
                remainingAmount = remaining,
                progressFraction = progress,
                isSettled = remaining == 0.0,
                isOverdue = overdue,
                daysUntilDue = daysUntil,
                monthsLeftEstimate = monthsLeft
            )
        }.sortedWith(
            compareByDescending<LoanComputed> { it.remainingAmount > 0.0 }
                .thenByDescending { it.isOverdue }
                .thenByDescending { it.data.loan.date }
        )

        val loanTotals = LoanTotals(
            youOwe = oweTotal,
            youWillGet = getTotal,
            netPosition = getTotal - oweTotal,
            openCount = openCount,
            overdueCount = overdueCount,
            dueSoonCount = dueSoonCount
        )

        val loanMonthlyCash = loanMonthsSet.sortedDescending().map { mId ->
            LoanMonthCash(
                monthId = mId,
                cashIn = loanCashInByMonth[mId] ?: 0.0,
                cashOut = loanCashOutByMonth[mId] ?: 0.0
            )
        }

        val sortedMonths = monthsWithMisc.sortedBy { it.month.monthId }
        val gross = config.basicSalary +
            config.houseAllowance +
            config.medicalAllowance +
            config.travelAllowance +
            config.foodAllowance

        // Single clean pass per month: Direct Monthly Salary − Expenses = Remaining
        val computedMonths = ArrayList<MonthComputed>(sortedMonths.size)
        var lastTrackedExpenses: Double? = null

        sortedMonths.forEach { mwm ->
            val m = mwm.month
            val dailyList = otByMonth[m.monthId].orEmpty()
            val usesDaily = dailyList.isNotEmpty()
            var otHours = m.manualOtHours
            var tifTotal = m.tiffinBonus
            var ngtTotal = 0.0
            if (usesDaily) {
                otHours = 0.0
                dailyList.forEach { ot ->
                    otHours += ot.totalHours
                    tifTotal += ot.tiffinAmount
                    ngtTotal += ot.nightAmount
                }
            }
            val otPay = otHours * config.otRate
            val ded = m.absentDays * config.basicSalary / 30.0
            val earned = gross + otPay + tifTotal + ngtTotal + m.attendanceBonus - ded
            val income = m.receivedOverride ?: earned

            val fixedPairs = listOf(
                FixedExpenseKey.RENT to m.rentExpense,
                FixedExpenseKey.WIFE to m.wifeExpense,
                FixedExpenseKey.ELECTRICITY to m.electricityExpense,
                FixedExpenseKey.GAS to m.gasExpense,
                FixedExpenseKey.INTERNET to m.internetExpense,
                FixedExpenseKey.FOOD to m.foodExpense,
                FixedExpenseKey.MEDICAL to m.medicalExpense,
                FixedExpenseKey.SHOPPING to m.shoppingExpense
            )
            val fixedTotal = fixedPairs.sumOf { it.second }
            val sortedMisc = mwm.miscExpenses.sortedBy { it.sortOrder }
            val miscTotal = sortedMisc.sumOf { it.amount }
            val totalExp = fixedTotal + miscTotal

            val topFixed = fixedPairs.maxByOrNull { it.second }
            val topFixedAmt = topFixed?.second ?: 0.0
            val topIsMisc = miscTotal > topFixedAmt
            val topCatKey = if (topIsMisc) null else topFixed?.takeIf { it.second > 0.0 }?.first
            val topCatAmt = if (topIsMisc) miscTotal else topFixedAmt

            val lcIn = loanCashInByMonth[m.monthId] ?: 0.0
            val lcOut = loanCashOutByMonth[m.monthId] ?: 0.0
            val net = income - totalExp
            val tracked = totalExp > 0.0 || m.receivedOverride != null || otHours > 0.0 || m.attendanceBonus > 0.0 || tifTotal > 0.0 || ngtTotal > 0.0

            val ratio = if (income > 0.0) net / income else null
            val prevExp = lastTrackedExpenses
            val deltaPct = if (totalExp > 0.0 && prevExp != null && prevExp > 0.0) {
                ((totalExp - prevExp) / prevExp) * 100.0
            } else null
            if (totalExp > 0.0) {
                lastTrackedExpenses = totalExp
            }

            computedMonths.add(
                MonthComputed(
                    record = m,
                    miscExpenses = sortedMisc,
                    grossSalary = gross,
                    otHours = otHours,
                    otPay = otPay,
                    tiffinTotal = tifTotal,
                    nightTotal = ngtTotal,
                    usesDailyOt = usesDaily,
                    absenceDeduction = ded,
                    earnedThisMonth = earned,
                    recvAuto = earned,
                    hasPreviousMonth = true,
                    receivedOverride = m.receivedOverride != null,
                    income = income,
                    fixedTotal = fixedTotal,
                    miscTotal = miscTotal,
                    totalExpenses = totalExp,
                    loanCashIn = lcIn,
                    loanCashOut = lcOut,
                    loanNet = 0.0,
                    netSurplus = net,
                    tracked = tracked,
                    carryAuto = 0.0,
                    openingOverride = false,
                    openingBalance = 0.0,
                    closingBalance = net,
                    savingsRatio = ratio,
                    expenseDeltaVsPrevPct = deltaPct,
                    topCategoryKey = topCatKey,
                    topCategoryIsMisc = topIsMisc && topCatAmt > 0.0,
                    topCategoryAmount = topCatAmt
                )
            )
        }

        var sumRent = 0.0
        var sumWife = 0.0
        var sumElec = 0.0
        var sumGas = 0.0
        var sumNet = 0.0
        var sumFood = 0.0
        var sumMed = 0.0
        var sumShop = 0.0
        var totalMiscAll = 0.0
        var totalIncome = 0.0
        var trackedIncome = 0.0
        var trackedExpenses = 0.0
        var totalSaved = 0.0
        var totalOtHours = 0.0
        var totalOtPayAll = 0.0
        var trackedCount = 0
        var otMonthCount = 0
        var maxOtPaySingle = 0.0
        var trackedRentSum = 0.0
        var best: MonthComputed? = null
        var worst: MonthComputed? = null
        var lastTracked: MonthComputed? = null

        computedMonths.forEach { m ->
            val r = m.record
            sumRent += r.rentExpense
            sumWife += r.wifeExpense
            sumElec += r.electricityExpense
            sumGas += r.gasExpense
            sumNet += r.internetExpense
            sumFood += r.foodExpense
            sumMed += r.medicalExpense
            sumShop += r.shoppingExpense
            totalMiscAll += m.miscTotal
            totalIncome += m.income
            totalOtHours += m.otHours
            totalOtPayAll += m.otPay + m.tiffinTotal + m.nightTotal
            if (m.otHours > 0.0) {
                otMonthCount++
                if (m.otPay > maxOtPaySingle) maxOtPaySingle = m.otPay
            }
            if (m.tracked) {
                trackedCount++
                trackedIncome += m.income
                trackedExpenses += m.totalExpenses
                totalSaved += m.netSurplus
                trackedRentSum += r.rentExpense
                lastTracked = m
                val curBest = best
                if (curBest == null || m.netSurplus > curBest.netSurplus) best = m
                val curWorst = worst
                if (curWorst == null || m.netSurplus < curWorst.netSurplus) worst = m
            }
        }
        if (worst == best) worst = null

        val lastMonth = computedMonths.lastOrNull()
        val rawCats = arrayOf(
            CategoryBreakdown(FixedExpenseKey.RENT, false, sumRent, 0.0),
            CategoryBreakdown(FixedExpenseKey.WIFE, false, sumWife, 0.0),
            CategoryBreakdown(FixedExpenseKey.ELECTRICITY, false, sumElec, 0.0),
            CategoryBreakdown(FixedExpenseKey.GAS, false, sumGas, 0.0),
            CategoryBreakdown(FixedExpenseKey.INTERNET, false, sumNet, 0.0),
            CategoryBreakdown(FixedExpenseKey.FOOD, false, sumFood, 0.0),
            CategoryBreakdown(FixedExpenseKey.MEDICAL, false, sumMed, 0.0),
            CategoryBreakdown(FixedExpenseKey.SHOPPING, false, sumShop, 0.0),
            CategoryBreakdown(null, true, totalMiscAll, 0.0)
        )
        val nonZeroCats = rawCats.filter { it.amount > 0.0 }.sortedByDescending { it.amount }
        val catSum = nonZeroCats.sumOf { it.amount }.takeIf { it > 0.0 } ?: 1.0
        val breakdowns = nonZeroCats.map { it.copy(percentage = it.amount / catSum * 100.0) }
        val rentShare = if (trackedIncome > 0.0) trackedRentSum / trackedIncome else 0.0

        val dutyHrs = regularDutyHours(config).coerceAtLeast(1.0)
        val effectiveHourly = if (gross > 0.0) gross / (26.0 * dutyHrs) else 0.0
        val safeDaysLeft = daysLeftInMonth.coerceAtLeast(1)
        val currentMonthId = todayDate.take(7)
        val currentMonthComputed = computedMonths.find { it.record.monthId == currentMonthId } ?: lastMonth
        val availableCashForDaily = when {
            currentMonthComputed != null && currentMonthComputed.netSurplus > 0.0 -> currentMonthComputed.netSurplus
            lastTracked != null && lastTracked.netSurplus > 0.0 -> lastTracked.netSurplus
            else -> 0.0
        }
        val overallSavingsRate = if (trackedIncome > 0.0) (totalSaved / trackedIncome) * 100.0 else null

        return FinanceDashboardState(
            isLoaded = true,
            config = config,
            months = computedMonths,
            otEntries = computedOt,
            loans = computedLoans,
            loanTotals = loanTotals,
            loanMonthlyCash = loanMonthlyCash,
            overview = OverviewSummary(
                totalSavedTracked = totalSaved,
                trackedCount = trackedCount,
                totalMonthsCount = computedMonths.size,
                totalIncome = totalIncome,
                totalExpensesTracked = trackedExpenses,
                totalOtHours = totalOtHours,
                totalOtPayAll = totalOtPayAll,
                pendingPayAmount = 0.0,
                pendingSourceMonthId = null,
                pendingPayMonthId = null,
                cashInHand = lastTracked?.netSurplus,
                cashInHandMonthId = lastTracked?.record?.monthId,
                bestMonth = best,
                worstMonth = worst,
                otMonthCount = otMonthCount,
                avgOtHoursPerOtMonth = if (otMonthCount > 0) totalOtHours / otMonthCount else 0.0,
                maxOtPaySingleMonth = maxOtPaySingle,
                rentShareOfIncome = rentShare,
                categoryBreakdowns = breakdowns,
                smartMetrics = SmartInsightsMetrics(
                    grossMonthlySalary = gross,
                    effectiveHourlyWage = effectiveHourly,
                    daysLeftInCurrentMonth = safeDaysLeft,
                    dailySafeBudget = availableCashForDaily / safeDaysLeft,
                    overallSavingsRatePct = overallSavingsRate,
                    currentMonthExpenseDeltaPct = lastTracked?.expenseDeltaVsPrevPct
                )
            )
        )
    }

    /**
     * Normalizes both English and Bangla numerals (০-৯) into a clean decimal input string.
     */
    fun normalizeNumberInput(raw: String): String {
        val sb = StringBuilder(raw.length)
        var dotSeen = false
        for (ch in raw) {
            val mapped = when (ch) {
                in '০'..'৯' -> ('0'.code + (ch - '০')).toChar()
                in '0'..'9' -> ch
                '.' -> if (!dotSeen) {
                    dotSeen = true
                    '.'
                } else continue
                else -> continue
            }
            sb.append(mapped)
        }
        return sb.toString()
    }

    fun parseSafeDouble(raw: String): Double {
        val normalized = normalizeNumberInput(raw)
        val v = normalized.toDoubleOrNull() ?: 0.0
        return if (v.isFinite() && v >= 0.0) v else 0.0
    }

    fun toBanglaDigits(text: String): String {
        val sb = StringBuilder(text.length)
        for (ch in text) {
            if (ch in '0'..'9') {
                sb.append(banglaDigits[ch - '0'])
            } else {
                sb.append(ch)
            }
        }
        return sb.toString()
    }

    fun formatTaka(amount: Double, isBengali: Boolean): String {
        val safe = if (amount.isFinite()) amount else 0.0
        val sign = if (safe < -0.5) "−" else ""
        val rounded = abs(safe).roundToLong()
        val nf = indianNumberFormat.get() ?: NumberFormat.getNumberInstance(Locale.forLanguageTag("en-IN"))
        val numStr = nf.format(rounded)
        val result = "${sign}৳$numStr"
        return if (isBengali) toBanglaDigits(result) else result
    }

    fun formatCompactK(amount: Double, isBengali: Boolean): String {
        val safe = if (amount.isFinite()) max(0.0, amount) else 0.0
        val str = if (safe >= 1000.0) {
            val k = safe / 1000.0
            val formatted = String.format(Locale.US, "%.1f", k).removeSuffix(".0")
            if (isBengali) "${formatted}হা" else "${formatted}k"
        } else {
            safe.roundToLong().toString()
        }
        return if (isBengali) toBanglaDigits(str) else str
    }

    fun formatNumber(value: Double, isBengali: Boolean, decimals: Int = 1): String {
        val safe = if (value.isFinite()) value else 0.0
        val formatted = if (decimals == 0 || abs(safe - safe.roundToLong()) < 1e-6) {
            safe.roundToLong().toString()
        } else {
            String.format(Locale.US, "%.${decimals}f", safe)
        }
        return if (isBengali) toBanglaDigits(formatted) else formatted
    }
}
