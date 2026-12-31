package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.TrendingDown
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.FilterList
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Insights
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.PieChart
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.TableChart
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.entity.LoanEntity
import com.example.data.local.entity.LoanPaymentEntity
import com.example.data.local.entity.MiscExpenseEntity
import com.example.data.local.entity.OtEntryEntity
import com.example.domain.ExpenseCategoryFilter
import com.example.domain.ExpenseReportRow
import com.example.domain.FinanceCalculator
import com.example.domain.LoanReportFilter
import com.example.domain.MonthPeriodFilter
import com.example.domain.MonthStatusFilter
import com.example.domain.OtTypeFilter
import com.example.domain.ReportFilters
import com.example.domain.model.FinanceDashboardState
import com.example.domain.model.FixedExpenseKey
import com.example.domain.model.LoanComputed
import com.example.domain.model.MonthComputed
import com.example.domain.model.OtComputed
import com.example.domain.model.ReportSection
import com.example.ui.components.AdaptiveTwoColumn
import com.example.ui.components.AppFooter
import com.example.ui.components.AutoFitAmountText
import com.example.ui.components.CardSectionHeader
import com.example.ui.components.CompactActionButton
import com.example.ui.components.ConfirmActionDialog
import com.example.ui.components.DailyOtHoursChart
import com.example.ui.components.DatePickerFieldRow
import com.example.ui.components.EspressoHeroCard
import com.example.ui.components.GlassTextField
import com.example.ui.components.HeroChip
import com.example.ui.components.IncomeExpenseBarChart
import com.example.ui.components.LoanPaymentDialog
import com.example.ui.components.LoanPaymentHistoryDropdown
import com.example.ui.components.MiniStatBox
import com.example.ui.components.NumericInputRow
import com.example.ui.components.SavingsRingGauge
import com.example.ui.components.SpendingDonutChart
import com.example.ui.components.WarmCard
import com.example.ui.components.softGlassCardBrush
import com.example.ui.components.softGlassRimBrush
import com.example.ui.components.softInnerGlassBrush
import com.example.ui.components.softRoundedShadow
import com.example.ui.strings.AppStrings
import com.example.ui.theme.BurgundyDeep
import com.example.ui.theme.BurgundyMid
import com.example.ui.theme.BurgundyRich
import com.example.ui.theme.ChampagnePeach
import com.example.ui.theme.LocalFinanceColors
import com.example.ui.theme.RoseTerracotta
import java.util.Calendar
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ReportsScreen(
    state: FinanceDashboardState,
    activeSection: ReportSection,
    strings: AppStrings,
    onSelectSection: (ReportSection) -> Unit,
    onOpenMonth: (String) -> Unit,
    onDeleteMonth: (String) -> Unit,
    onUpdateFixedExpense: (String, FixedExpenseKey, Double) -> Unit,
    onAddMiscExpense: (String, String, Double) -> Unit,
    onUpdateMiscExpense: (MiscExpenseEntity) -> Unit,
    onDeleteMiscExpense: (Long) -> Unit,
    onEditOt: (OtEntryEntity) -> Unit,
    onDeleteOt: (Long) -> Unit,
    onEditLoan: (LoanEntity) -> Unit,
    onDeleteLoan: (Long) -> Unit,
    onAddLoanPayment: (Long, Double, String, String) -> Unit,
    onUpdateLoanPayment: (LoanPaymentEntity) -> Unit,
    onDeleteLoanPayment: (Long) -> Unit,
    onExportCsvClick: () -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = LocalFinanceColors.current
    val isBn = strings.isBengali

    // Months filter state
    var monthPeriod by remember { mutableStateOf(MonthPeriodFilter.ALL) }
    var monthYear by remember { mutableStateOf<String?>(null) }
    var monthStatus by remember { mutableStateOf(MonthStatusFilter.ALL) }
    var monthQuery by remember { mutableStateOf("") }
    var monthsFilterExpanded by remember { mutableStateOf(false) }
    var showInsights by remember { mutableStateOf(false) }

    // Expenses filter state
    var expPeriod by remember { mutableStateOf(MonthPeriodFilter.ALL) }
    var expYear by remember { mutableStateOf<String?>(null) }
    var expMonthFilter by remember { mutableStateOf<String?>(null) }
    var expCategory by remember { mutableStateOf(ExpenseCategoryFilter.ALL) }
    var expQuery by remember { mutableStateOf("") }
    var expFilterExpanded by remember { mutableStateOf(false) }

    // OT filter state
    var otMonthFilter by remember { mutableStateOf<String?>(null) }
    var otFrom by remember { mutableStateOf("") }
    var otTo by remember { mutableStateOf("") }
    var otType by remember { mutableStateOf(OtTypeFilter.ALL) }
    var otQuery by remember { mutableStateOf("") }
    var otFilterExpanded by remember { mutableStateOf(false) }
    var showCustomOtDates by remember { mutableStateOf(false) }

    // Loan filter state
    var loanFilter by remember { mutableStateOf(LoanReportFilter.ALL) }
    var loanQuery by remember { mutableStateOf("") }
    var loanFilterExpanded by remember { mutableStateOf(false) }
    var loanGuideExpanded by remember { mutableStateOf(false) }

    // Dialog states
    var pendingDeleteMonthId by remember { mutableStateOf<String?>(null) }
    var editingExpenseRow by remember { mutableStateOf<ExpenseReportRow?>(null) }
    var pendingDeleteExpenseRow by remember { mutableStateOf<ExpenseReportRow?>(null) }
    var addExpenseForMonthId by remember { mutableStateOf<String?>(null) }
    var pendingDeleteOtId by remember { mutableStateOf<Long?>(null) }
    var paymentDialogLoan by remember { mutableStateOf<LoanComputed?>(null) }
    var editingPaymentTarget by remember { mutableStateOf<Pair<LoanComputed, LoanPaymentEntity>?>(null) }
    var confirmClearLoan by remember { mutableStateOf<LoanComputed?>(null) }
    var pendingDeleteLoanId by remember { mutableStateOf<Long?>(null) }
    var pendingDeletePaymentId by remember { mutableStateOf<Long?>(null) }

    val availableYears = remember(state.months) {
        state.months.map { it.record.monthId.take(4) }.distinct().sortedDescending()
    }
    val availableMonthsDesc = remember(state.months) {
        state.months.map { it.record.monthId }.distinct().sortedDescending()
    }
    val filteredMonths = remember(state.months, monthPeriod, monthYear, monthStatus, monthQuery, isBn) {
        ReportFilters.filterMonths(
            months = state.months,
            period = monthPeriod,
            yearFilter = monthYear,
            status = monthStatus,
            query = monthQuery,
            monthLabelResolver = { strings.monthLabel(it) }
        )
    }
    val filteredDonutBreakdown = remember(filteredMonths) {
        ReportFilters.computeCategoryBreakdown(filteredMonths)
    }

    val expenseGroups = remember(
        state.months, expPeriod, expYear, expMonthFilter, expCategory, expQuery, isBn
    ) {
        ReportFilters.filterMonthExpenses(
            months = state.months,
            period = expPeriod,
            yearFilter = expYear,
            monthIdFilter = expMonthFilter,
            categoryFilter = expCategory,
            query = expQuery,
            monthLabelResolver = { strings.monthLabel(it) },
            fixedNameResolver = { strings.fixedExpenseName(it) }
        )
    }
    val expenseDonutBreakdown = remember(expenseGroups) {
        ReportFilters.computeCategoryBreakdown(expenseGroups.map { it.month })
    }
    val allExpenseRowsCount = remember(state.months) {
        state.months.sumOf { m ->
            val r = m.record
            val fixedCount = listOf(
                r.rentExpense, r.wifeExpense, r.electricityExpense, r.gasExpense,
                r.internetExpense, r.foodExpense, r.medicalExpense, r.shoppingExpense
            ).count { it > 0.0 }
            fixedCount + m.miscExpenses.size
        }
    }

    val otAvailableMonths = remember(state.otEntries) {
        state.otEntries.map { it.entry.date.take(7) }.distinct().sortedDescending()
    }
    val filteredOt = remember(state.otEntries, otMonthFilter, otFrom, otTo, otType, otQuery, isBn) {
        ReportFilters.filterOtEntries(
            entries = state.otEntries,
            monthIdFilter = otMonthFilter,
            fromDate = otFrom,
            toDate = otTo,
            typeFilter = otType,
            query = otQuery,
            dateLabelResolver = { strings.formatFullDate(it) }
        )
    }

    val filteredLoans = remember(state.loans, loanFilter, loanQuery) {
        ReportFilters.filterLoans(
            loans = state.loans,
            filter = loanFilter,
            query = loanQuery
        )
    }

    val listState = rememberLazyListState()

    Column(
        modifier = modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        LazyColumn(
            state = listState,
            modifier = Modifier
                .widthIn(max = 840.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 11.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item(key = "reports_section_switcher", contentType = "switcher") {
                ReportSectionSwitcher(
                    activeSection = activeSection,
                    strings = strings,
                    monthsCount = state.months.size,
                    expensesCount = allExpenseRowsCount,
                    otCount = state.otEntries.size,
                    loansCount = state.loans.size,
                    isBn = isBn,
                    onSelectSection = onSelectSection
                )
            }

            when (activeSection) {
                ReportSection.MONTHS -> {
                    monthsReportItems(
                        state = state,
                        filteredMonths = filteredMonths,
                        filteredDonutBreakdown = filteredDonutBreakdown,
                        availableYears = availableYears,
                        monthPeriod = monthPeriod,
                        monthYear = monthYear,
                        monthStatus = monthStatus,
                        monthQuery = monthQuery,
                        filtersExpanded = monthsFilterExpanded,
                        showInsights = showInsights,
                        isBn = isBn,
                        strings = strings,
                        ext = ext,
                        onToggleFilters = { monthsFilterExpanded = !monthsFilterExpanded },
                        onPeriodChange = { monthPeriod = it },
                        onYearChange = { monthYear = it },
                        onStatusChange = { monthStatus = it },
                        onQueryChange = { monthQuery = it },
                        onClearFilters = {
                            monthPeriod = MonthPeriodFilter.ALL
                            monthYear = null
                            monthStatus = MonthStatusFilter.ALL
                            monthQuery = ""
                        },
                        onToggleInsights = { showInsights = !showInsights },
                        onOpenMonth = onOpenMonth,
                        onDeleteMonthClick = { pendingDeleteMonthId = it },
                        onExportCsvClick = onExportCsvClick
                    )
                }

                ReportSection.EXPENSES -> {
                    expensesReportItems(
                        state = state,
                        expenseGroups = expenseGroups,
                        donutBreakdown = expenseDonutBreakdown,
                        availableYears = availableYears,
                        availableMonthsDesc = availableMonthsDesc,
                        period = expPeriod,
                        yearFilter = expYear,
                        monthFilter = expMonthFilter,
                        categoryFilter = expCategory,
                        query = expQuery,
                        filtersExpanded = expFilterExpanded,
                        isBn = isBn,
                        strings = strings,
                        ext = ext,
                        onToggleFilters = { expFilterExpanded = !expFilterExpanded },
                        onPeriodChange = { expPeriod = it },
                        onYearChange = { expYear = it },
                        onMonthFilterChange = { expMonthFilter = it },
                        onCategoryChange = { expCategory = it },
                        onQueryChange = { expQuery = it },
                        onClearFilters = {
                            expPeriod = MonthPeriodFilter.ALL
                            expYear = null
                            expMonthFilter = null
                            expCategory = ExpenseCategoryFilter.ALL
                            expQuery = ""
                        },
                        onExportCsvClick = onExportCsvClick,
                        onOpenMonth = onOpenMonth,
                        onDeleteMonthClick = { pendingDeleteMonthId = it },
                        onAddExpenseClick = { addExpenseForMonthId = it },
                        onEditExpenseClick = { editingExpenseRow = it },
                        onDeleteExpenseClick = { pendingDeleteExpenseRow = it }
                    )
                }

                ReportSection.OT -> {
                    otReportItems(
                        state = state,
                        filteredOt = filteredOt,
                        availableMonths = otAvailableMonths,
                        monthFilter = otMonthFilter,
                        fromDate = otFrom,
                        toDate = otTo,
                        typeFilter = otType,
                        query = otQuery,
                        filtersExpanded = otFilterExpanded,
                        showCustomDates = showCustomOtDates,
                        isBn = isBn,
                        strings = strings,
                        ext = ext,
                        onToggleFilters = { otFilterExpanded = !otFilterExpanded },
                        onMonthFilterChange = { otMonthFilter = it },
                        onDateRangeChange = { f, t -> otFrom = f; otTo = t },
                        onTypeChange = { otType = it },
                        onQueryChange = { otQuery = it },
                        onToggleCustomDates = { showCustomOtDates = !showCustomOtDates },
                        onClearFilters = {
                            otMonthFilter = null
                            otFrom = ""
                            otTo = ""
                            otType = OtTypeFilter.ALL
                            otQuery = ""
                        },
                        onEditOt = onEditOt,
                        onDeleteOtClick = { pendingDeleteOtId = it }
                    )
                }

                ReportSection.LOANS -> {
                    loansReportItems(
                        state = state,
                        filteredLoans = filteredLoans,
                        loanFilter = loanFilter,
                        loanQuery = loanQuery,
                        filtersExpanded = loanFilterExpanded,
                        guideExpanded = loanGuideExpanded,
                        isBn = isBn,
                        strings = strings,
                        ext = ext,
                        onToggleFilters = { loanFilterExpanded = !loanFilterExpanded },
                        onFilterChange = { loanFilter = it },
                        onQueryChange = { loanQuery = it },
                        onClearFilters = {
                            loanFilter = LoanReportFilter.ALL
                            loanQuery = ""
                        },
                        onToggleGuide = { loanGuideExpanded = !loanGuideExpanded },
                        onAddPayment = { paymentDialogLoan = it },
                        onQuickClearLoan = { confirmClearLoan = it },
                        onEditLoan = onEditLoan,
                        onEditPayment = { loanItem, payment -> editingPaymentTarget = loanItem to payment },
                        onDeleteLoanClick = { pendingDeleteLoanId = it },
                        onDeletePaymentClick = { pendingDeletePaymentId = it }
                    )
                }
            }

            item(key = "reports_footer", contentType = "footer") {
                AppFooter(copyrightText = strings.copyrightNotice)
            }
        }
    }

    pendingDeleteMonthId?.let { mId ->
        ConfirmActionDialog(
            message = strings.deleteMonthConfirm(mId),
            confirmLabel = strings.yes,
            cancelLabel = strings.cancel,
            onConfirm = {
                onDeleteMonth(mId)
                onShowMessage(strings.deletedMsg)
            },
            onDismiss = { pendingDeleteMonthId = null }
        )
    }

    editingExpenseRow?.let { row ->
        EditExpenseItemDialog(
            row = row,
            strings = strings,
            onSaveFixed = { mId, key, amt ->
                onUpdateFixedExpense(mId, key, amt)
                editingExpenseRow = null
                onShowMessage(strings.savedMsg)
            },
            onSaveMisc = { updated ->
                onUpdateMiscExpense(updated)
                editingExpenseRow = null
                onShowMessage(strings.savedMsg)
            },
            onInvalid = { onShowMessage(strings.enterItemAndAmount) },
            onDismiss = { editingExpenseRow = null }
        )
    }

    pendingDeleteExpenseRow?.let { row ->
        ConfirmActionDialog(
            message = strings.deleteExpenseConfirm,
            confirmLabel = strings.yes,
            cancelLabel = strings.cancel,
            onConfirm = {
                val misc = row.miscItem
                val fixed = row.fixedKey
                if (misc != null) {
                    onDeleteMiscExpense(misc.id)
                } else if (fixed != null) {
                    onUpdateFixedExpense(row.monthId, fixed, 0.0)
                }
                onShowMessage(strings.deletedMsg)
            },
            onDismiss = { pendingDeleteExpenseRow = null }
        )
    }

    addExpenseForMonthId?.let { mId ->
        AddMiscExpenseDialog(
            monthId = mId,
            strings = strings,
            onSave = { lbl, amt ->
                onAddMiscExpense(mId, lbl, amt)
                addExpenseForMonthId = null
                onShowMessage(strings.savedMsg)
            },
            onInvalid = { onShowMessage(strings.enterItemAndAmount) },
            onDismiss = { addExpenseForMonthId = null }
        )
    }

    pendingDeleteOtId?.let { id ->
        ConfirmActionDialog(
            message = strings.deleteOtConfirm,
            confirmLabel = strings.yes,
            cancelLabel = strings.cancel,
            onConfirm = {
                onDeleteOt(id)
                onShowMessage(strings.deletedMsg)
            },
            onDismiss = { pendingDeleteOtId = null }
        )
    }

    paymentDialogLoan?.let { target ->
        val isBorrowed = target.data.loan.direction == "TOOK"
        LoanPaymentDialog(
            loan = target,
            strings = strings,
            onSave = { amt, date, note ->
                val wasClamped = amt > target.remainingAmount
                val clamped = if (wasClamped) target.remainingAmount else amt
                onAddLoanPayment(target.data.loan.id, clamped, date, note)
                paymentDialogLoan = null
                val msg = when {
                    wasClamped -> strings.clampedPaymentMsg
                    isBorrowed -> strings.repaymentSavedMsg
                    else -> strings.receivedSavedMsg
                }
                onShowMessage(msg)
            },
            onInvalid = { onShowMessage(strings.enterPaymentAmount) },
            onDismiss = { paymentDialogLoan = null }
        )
    }

    editingPaymentTarget?.let { (loanTarget, payment) ->
        val maxAllowed = (loanTarget.remainingAmount + payment.amount).coerceAtLeast(0.0)
        LoanPaymentDialog(
            loan = loanTarget,
            strings = strings,
            editingPayment = payment,
            onSave = { amt, date, note ->
                val wasClamped = amt > maxAllowed
                val clamped = if (wasClamped) maxAllowed else amt
                onUpdateLoanPayment(
                    payment.copy(
                        amount = clamped,
                        date = date,
                        note = note
                    )
                )
                editingPaymentTarget = null
                onShowMessage(if (wasClamped) strings.clampedPaymentMsg else strings.paymentUpdatedMsg)
            },
            onInvalid = { onShowMessage(strings.enterPaymentAmount) },
            onDismiss = { editingPaymentTarget = null }
        )
    }

    confirmClearLoan?.let { target ->
        val isBorrowed = target.data.loan.direction == "TOOK"
        val remText = FinanceCalculator.formatTaka(target.remainingAmount, isBn)
        val confirmBody = if (isBorrowed) {
            strings.confirmMarkRepaidMsg(target.data.loan.personName, remText)
        } else {
            strings.confirmMarkPaidBackMsg(target.data.loan.personName, remText)
        }
        ConfirmActionDialog(
            message = confirmBody,
            confirmLabel = if (isBorrowed) strings.markRepaidAction else strings.markClearedAction,
            cancelLabel = strings.cancel,
            onConfirm = {
                onAddLoanPayment(
                    target.data.loan.id,
                    target.remainingAmount,
                    FinanceCalculator.currentDateString(),
                    strings.paidInFullNote
                )
                onShowMessage(strings.loanClearedMsg)
            },
            onDismiss = { confirmClearLoan = null }
        )
    }

    pendingDeleteLoanId?.let { id ->
        ConfirmActionDialog(
            message = strings.deleteLoanConfirm,
            confirmLabel = strings.yes,
            cancelLabel = strings.cancel,
            onConfirm = {
                onDeleteLoan(id)
                onShowMessage(strings.deletedMsg)
            },
            onDismiss = { pendingDeleteLoanId = null }
        )
    }

    pendingDeletePaymentId?.let { pid ->
        ConfirmActionDialog(
            message = strings.deletePaymentConfirm,
            confirmLabel = strings.yes,
            cancelLabel = strings.cancel,
            onConfirm = {
                onDeleteLoanPayment(pid)
                onShowMessage(strings.deletedMsg)
            },
            onDismiss = { pendingDeletePaymentId = null }
        )
    }
}

@Composable
private fun ReportSectionSwitcher(
    activeSection: ReportSection,
    strings: AppStrings,
    monthsCount: Int,
    expensesCount: Int,
    otCount: Int,
    loansCount: Int,
    isBn: Boolean,
    onSelectSection: (ReportSection) -> Unit
) {
    val ext = LocalFinanceColors.current
    val switcherShape = RoundedCornerShape(20.dp)
    val rows = listOf(
        listOf(
            Triple(ReportSection.MONTHS, strings.reportMonthsTab, monthsCount) to "reports_tab_months",
            Triple(ReportSection.EXPENSES, strings.reportExpensesTab, expensesCount) to "reports_tab_expenses"
        ),
        listOf(
            Triple(ReportSection.OT, strings.reportOtTab, otCount) to "reports_tab_ot",
            Triple(ReportSection.LOANS, strings.reportLoansTab, loansCount) to "reports_tab_loans"
        )
    )
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .softRoundedShadow(18.dp, ext.glassShadowSpot, 5.dp, if (ext.isDark) 0.25f else 0.07f, 2.dp)
            .clip(switcherShape)
            .background(softGlassCardBrush(ext.isDark))
            .border(1.dp, softGlassRimBrush(ext.isDark), switcherShape)
            .padding(4.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        rows.forEach { pair ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                pair.forEach { (meta, tag) ->
                    val (sec, title, count) = meta
                    val selected = sec == activeSection
                    val countStr = if (isBn) FinanceCalculator.toBanglaDigits(count.toString()) else count.toString()
                    val pillShape = RoundedCornerShape(14.dp)
                    val bg = if (selected) MaterialTheme.colorScheme.primary else Color.Transparent
                    val fg = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(pillShape)
                            .background(bg)
                            .clickable { onSelectSection(sec) }
                            .padding(vertical = 8.dp, horizontal = 6.dp)
                            .testTag(tag),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "$title ($countStr)",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            color = fg,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
private fun LazyListScope.monthsReportItems(
    state: FinanceDashboardState,
    filteredMonths: List<MonthComputed>,
    filteredDonutBreakdown: List<com.example.domain.model.CategoryBreakdown>,
    availableYears: List<String>,
    monthPeriod: MonthPeriodFilter,
    monthYear: String?,
    monthStatus: MonthStatusFilter,
    monthQuery: String,
    filtersExpanded: Boolean,
    showInsights: Boolean,
    isBn: Boolean,
    strings: AppStrings,
    ext: com.example.ui.theme.FinanceExtendedColors,
    onToggleFilters: () -> Unit,
    onPeriodChange: (MonthPeriodFilter) -> Unit,
    onYearChange: (String?) -> Unit,
    onStatusChange: (MonthStatusFilter) -> Unit,
    onQueryChange: (String) -> Unit,
    onClearFilters: () -> Unit,
    onToggleInsights: () -> Unit,
    onOpenMonth: (String) -> Unit,
    onDeleteMonthClick: (String) -> Unit,
    onExportCsvClick: () -> Unit
) {
    val hasActiveFilter = monthPeriod != MonthPeriodFilter.ALL ||
        monthYear != null ||
        monthStatus != MonthStatusFilter.ALL ||
        monthQuery.isNotBlank()

    item(key = "rep_months_filter", contentType = "filter") {
        CollapsibleReportFilterCard(
            title = strings.filtersLabel,
            countLabel = strings.showingCount(filteredMonths.size, state.months.size),
            expanded = filtersExpanded,
            hasActiveFilter = hasActiveFilter,
            clearLabel = strings.clearFilters,
            clearTestTag = "clear_month_filters_button",
            exportTestTag = "reports_export_csv_button",
            exportDescription = strings.exportCsv,
            onToggleExpanded = onToggleFilters,
            onClearFilters = onClearFilters,
            onExportCsvClick = onExportCsvClick
        ) {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                item {
                    FilterChip(
                        selected = monthPeriod == MonthPeriodFilter.ALL,
                        onClick = { onPeriodChange(MonthPeriodFilter.ALL) },
                        label = { Text(strings.allMonths) }
                    )
                }
                item {
                    FilterChip(
                        selected = monthPeriod == MonthPeriodFilter.LAST_3,
                        onClick = { onPeriodChange(MonthPeriodFilter.LAST_3) },
                        label = { Text(strings.last3Months) }
                    )
                }
                item {
                    FilterChip(
                        selected = monthPeriod == MonthPeriodFilter.LAST_6,
                        onClick = { onPeriodChange(MonthPeriodFilter.LAST_6) },
                        label = { Text(strings.last6Months) }
                    )
                }
                if (availableYears.size > 1) {
                    items(availableYears) { yr ->
                        val yrLabel = if (isBn) FinanceCalculator.toBanglaDigits(yr) else yr
                        FilterChip(
                            selected = monthYear == yr,
                            onClick = { onYearChange(if (monthYear == yr) null else yr) },
                            label = { Text(yrLabel) }
                        )
                    }
                }
            }
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                val statusChips = listOf(
                    MonthStatusFilter.ALL to strings.all,
                    MonthStatusFilter.TRACKED to strings.trackedOnly,
                    MonthStatusFilter.SURPLUS to strings.surplusOnly,
                    MonthStatusFilter.DEFICIT to strings.deficitOnly
                )
                items(statusChips) { (st, lbl) ->
                    FilterChip(
                        selected = monthStatus == st,
                        onClick = { onStatusChange(st) },
                        label = { Text(lbl) }
                    )
                }
            }
            GlassTextField(
                value = monthQuery,
                onValueChange = onQueryChange,
                placeholder = strings.searchMonthHint,
                leadingIcon = Icons.Rounded.Search,
                singleLine = true,
                minHeight = 40.dp,
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("reports_month_search")
            )
        }
    }

    if (filteredMonths.isEmpty()) {
        item(key = "rep_months_empty", contentType = "empty") {
            WarmCard {
                Text(strings.noMonthsMatch, style = MaterialTheme.typography.bodyMedium, color = ext.mutedText)
                if (hasActiveFilter) {
                    Spacer(modifier = Modifier.height(8.dp))
                    CompactActionButton(
                        text = strings.showAll,
                        onClick = onClearFilters,
                        containerColor = ext.glassInputBg,
                        contentColor = MaterialTheme.colorScheme.primary,
                        borderColor = ext.border.copy(alpha = 0.8f),
                        shape = RoundedCornerShape(999.dp),
                        visualHeight = 30.dp
                    )
                }
            }
        }
        return
    }

    item(key = "rep_months_hero", contentType = "hero") {
        val totalSalary = filteredMonths.sumOf { it.earnedThisMonth }
        val totalGross = filteredMonths.sumOf { it.grossSalary }
        val totalExp = filteredMonths.sumOf { it.totalExpenses }
        val totalOtAndBonus = filteredMonths.sumOf { it.otPay + it.tiffinTotal + it.nightTotal + it.record.attendanceBonus }
        val totalLeft = totalSalary - totalExp
        val savedFrac = if (totalSalary > 0.0) (totalLeft / totalSalary).toFloat().coerceIn(0f, 1f) else null
        val savedPct = if (totalSalary > 0.0) ((totalLeft / totalSalary) * 100.0).roundToInt().coerceIn(-999, 100) else null
        val savingsRatio = if (totalSalary > 0.0) totalLeft / totalSalary else null
        EspressoHeroCard(
            kicker = "${strings.salaryReportTitle} · ${strings.showingCount(filteredMonths.size, state.months.size)}",
            amountText = FinanceCalculator.formatTaka(totalSalary, isBn),
            isNegative = totalSalary < 0,
            pillText = "${strings.remainingBalance}: ${FinanceCalculator.formatTaka(totalLeft, isBn)}",
            runwayFraction = savedFrac,
            runwayCaption = savedPct?.let { strings.savedOfIncomePct(it) },
            trailingContent = {
                SavingsRingGauge(ratio = savingsRatio, isBengali = isBn)
            }
        ) {
            HeroChip(strings.grossAndAllowancesShort, FinanceCalculator.formatTaka(totalGross, isBn))
            HeroChip(strings.otAndBonus, FinanceCalculator.formatTaka(totalOtAndBonus, isBn))
            HeroChip(strings.expenses, FinanceCalculator.formatTaka(totalExp, isBn))
        }
    }

    item(key = "rep_months_comparison", contentType = "income_vs_expense") {
        val totalSalary = filteredMonths.sumOf { it.earnedThisMonth }
        val totalExp = filteredMonths.sumOf { it.totalExpenses }
        IncomeVsExpenseComparisonCard(
            income = totalSalary,
            expenses = totalExp,
            strings = strings,
            isBn = isBn
        )
    }

    item(key = "rep_months_table", contentType = "monthly_table") {
        MonthlySummaryTableCard(
            months = filteredMonths.reversed(),
            strings = strings,
            isBn = isBn,
            onOpenMonth = onOpenMonth,
            onDeleteMonthClick = onDeleteMonthClick
        )
    }

    item(key = "rep_months_charts", contentType = "charts") {
        val chartLabels = filteredMonths.map { strings.shortMonthLabel(it.record.monthId) }
        val chartIncomes = filteredMonths.map { it.earnedThisMonth }
        val chartExpenses = filteredMonths.map { it.totalExpenses }
        val donutSlices = filteredDonutBreakdown.map { cb ->
            val title = if (cb.isMisc) strings.miscellaneous else strings.fixedExpenseName(cb.key!!)
            title to cb.amount
        }
        val totalSpentText = FinanceCalculator.formatTaka(filteredDonutBreakdown.sumOf { it.amount }, isBn)

        AdaptiveTwoColumn(
            first = {
                WarmCard {
                    CardSectionHeader(icon = Icons.Rounded.BarChart, title = strings.salaryVsExpenses)
                    IncomeExpenseBarChart(
                        labels = chartLabels,
                        incomes = chartIncomes,
                        expenses = chartExpenses,
                        isBengali = isBn
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        ReportLegendDot(
                            color = if (ext.isDark) RoseTerracotta else BurgundyDeep,
                            label = strings.monthlySalary
                        )
                        ReportLegendDot(
                            color = if (ext.isDark) ChampagnePeach else RoseTerracotta,
                            label = strings.expenses
                        )
                    }
                }
            },
            second = {
                WarmCard {
                    CardSectionHeader(icon = Icons.Rounded.PieChart, title = strings.whereMoneyGoes)
                    SpendingDonutChart(
                        slices = donutSlices,
                        totalSpentText = totalSpentText,
                        spentLabel = strings.spent,
                        isBengali = isBn
                    )
                }
            }
        )
    }

    item(key = "rep_months_insights", contentType = "insights") {
        val ov = state.overview
        val smart = ov.smartMetrics
        WarmCard(animateSize = true) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onToggleInsights() },
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Rounded.Lightbulb, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.width(10.dp))
                Text(
                    text = strings.insights,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )
                Icon(
                    imageVector = if (showInsights) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                    contentDescription = null,
                    tint = ext.mutedText
                )
            }
            AnimatedVisibility(visible = showInsights) {
                Column(modifier = Modifier.padding(top = 8.dp)) {
                    ov.bestMonth?.let { best ->
                        ReportInsightBanner(
                            icon = Icons.Rounded.EmojiEvents,
                            iconTint = ext.positive,
                            text = if (isBn) {
                                "সেরা মাস: ${strings.monthLabel(best.record.monthId)} (${FinanceCalculator.formatTaka(best.netSurplus, true)} সঞ্চয়)"
                            } else {
                                "Best month: ${strings.monthLabel(best.record.monthId)} saved ${FinanceCalculator.formatTaka(best.netSurplus, false)}."
                            }
                        )
                    }
                    ov.worstMonth?.let { worst ->
                        ReportInsightBanner(
                            icon = Icons.Rounded.Warning,
                            iconTint = ext.negative,
                            text = if (isBn) {
                                "সবচেয়ে কঠিন মাস: ${strings.monthLabel(worst.record.monthId)} (${FinanceCalculator.formatTaka(worst.netSurplus, true)})"
                            } else {
                                "Toughest month: ${strings.monthLabel(worst.record.monthId)} (${FinanceCalculator.formatTaka(worst.netSurplus, false)})."
                            }
                        )
                    }
                    if (ov.otMonthCount > 0) {
                        ReportInsightBanner(
                            icon = Icons.Rounded.Schedule,
                            iconTint = MaterialTheme.colorScheme.primary,
                            text = if (isBn) {
                                "যেসব মাসে ওটি করেছেন, সেখানে গড়ে ${strings.hoursUnit(ov.avgOtHoursPerOtMonth)}। এক মাসে সর্বোচ্চ ${FinanceCalculator.formatTaka(ov.maxOtPaySingleMonth, true)} পর্যন্ত।"
                            } else {
                                "OT averages ${FinanceCalculator.formatNumber(ov.avgOtHoursPerOtMonth, false, 0)} hrs in months you worked it, adding up to ${FinanceCalculator.formatTaka(ov.maxOtPaySingleMonth, false)} in one month."
                            }
                        )
                    }
                    if (ov.rentShareOfIncome > 0.0) {
                        val pct = (ov.rentShareOfIncome * 100).toInt()
                        ReportInsightBanner(
                            icon = Icons.Rounded.Home,
                            iconTint = MaterialTheme.colorScheme.primary,
                            text = if (isBn) {
                                "হিসাবকৃত মাসগুলোতে আয়ের ${FinanceCalculator.toBanglaDigits(pct.toString())}% গেছে বাড়ি ভাড়ায়।"
                            } else {
                                "House rent took $pct% of income in tracked months."
                            }
                        )
                    }
                    smart.currentMonthExpenseDeltaPct?.let { delta ->
                        val absStr = FinanceCalculator.formatNumber(abs(delta), isBn, 0) + "%"
                        ReportInsightBanner(
                            icon = if (delta <= 0) Icons.AutoMirrored.Rounded.TrendingDown else Icons.AutoMirrored.Rounded.TrendingUp,
                            iconTint = if (delta <= 0) ext.positive else ext.negative,
                            text = if (isBn) {
                                if (delta <= 0) "সর্বশেষ মাসে খরচ আগের চেয়ে $absStr কমেছে।" else "সর্বশেষ মাসে খরচ আগের চেয়ে $absStr বেড়েছে।"
                            } else {
                                if (delta <= 0) "Latest month spending dropped $absStr vs prior month." else "Latest month spending rose $absStr vs prior month."
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MonthlySummaryTableCard(
    months: List<MonthComputed>,
    strings: AppStrings,
    isBn: Boolean,
    onOpenMonth: (String) -> Unit,
    onDeleteMonthClick: (String) -> Unit
) {
    val ext = LocalFinanceColors.current
    var expandedMonthId by remember { mutableStateOf(months.firstOrNull()?.record?.monthId) }

    WarmCard(animateSize = true) {
        CardSectionHeader(
            icon = Icons.Rounded.TableChart,
            title = strings.salaryReportTitle,
            trailing = {
                val cnt = if (isBn) FinanceCalculator.toBanglaDigits(months.size.toString()) else months.size.toString()
                ReportSmallTag(cnt)
            }
        )
        Text(
            text = strings.tapRowToEditHint,
            style = MaterialTheme.typography.labelSmall,
            color = ext.mutedText,
            modifier = Modifier.padding(bottom = 6.dp)
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = strings.month,
                style = MaterialTheme.typography.labelSmall,
                color = ext.mutedText,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.weight(0.29f)
            )
            Text(
                text = "${strings.reportMonthsTab} / ${strings.expenses}",
                style = MaterialTheme.typography.labelSmall,
                color = ext.mutedText,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.End,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(0.38f)
            )
            Text(
                text = strings.remainingShort,
                style = MaterialTheme.typography.labelSmall,
                color = ext.mutedText,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.End,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(0.33f)
            )
            Text(
                text = strings.colAction,
                style = MaterialTheme.typography.labelSmall,
                color = ext.mutedText,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.End,
                modifier = Modifier.width(96.dp)
            )
        }
        HorizontalDivider(color = ext.border)
        months.forEach { m ->
            val rec = m.record
            val isExpanded = expandedMonthId == rec.monthId
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        expandedMonthId = if (isExpanded) null else rec.monthId
                    }
                    .padding(vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(0.29f)) {
                    Text(
                        text = strings.monthLabel(rec.monthId),
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${strings.navOt} ${strings.hoursUnit(m.otHours)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = ext.mutedText,
                        maxLines = 1
                    )
                }
                Column(
                    modifier = Modifier.weight(0.38f),
                    horizontalAlignment = Alignment.End
                ) {
                    AutoFitAmountText(
                        text = FinanceCalculator.formatTaka(m.earnedThisMonth, isBn),
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold,
                        color = ext.positive,
                        minFontSize = 9.sp,
                        textAlign = TextAlign.End,
                        modifier = Modifier.fillMaxWidth()
                    )
                    AutoFitAmountText(
                        text = if (m.totalExpenses > 0.0) "− ${FinanceCalculator.formatTaka(m.totalExpenses, isBn)}" else "− ৳০".takeIf { isBn } ?: "− ৳0",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Medium,
                        color = if (m.totalExpenses > 0.0) ext.negative else ext.mutedText,
                        minFontSize = 9.sp,
                        textAlign = TextAlign.End,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                Box(
                    modifier = Modifier.weight(0.33f),
                    contentAlignment = Alignment.CenterEnd
                ) {
                    AutoFitAmountText(
                        text = FinanceCalculator.formatTaka(m.netSurplus, isBn),
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold,
                        color = if (m.netSurplus >= 0) ext.positive else ext.negative,
                        minFontSize = 9.sp,
                        textAlign = TextAlign.End,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                Row(
                    modifier = Modifier.width(96.dp),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = { onOpenMonth(rec.monthId) },
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            Icons.Rounded.Edit,
                            contentDescription = strings.edit,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    IconButton(
                        onClick = { onDeleteMonthClick(rec.monthId) },
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            Icons.Rounded.Delete,
                            contentDescription = strings.deleteMonth,
                            tint = ext.negative,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
            AnimatedVisibility(visible = isExpanded) {
                val detailShape = RoundedCornerShape(14.dp)
                val billsSum = m.tiffinTotal + m.nightTotal
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp)
                        .clip(detailShape)
                        .background(softInnerGlassBrush(ext.isDark))
                        .border(0.8.dp, softGlassRimBrush(ext.isDark), detailShape)
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    SalaryReportBreakdownRow(strings.grossAndAllowances, FinanceCalculator.formatTaka(m.grossSalary, isBn), MaterialTheme.colorScheme.onSurface)
                    SalaryReportBreakdownRow("${strings.overtime} (${strings.hoursUnit(m.otHours)})", "+ ${FinanceCalculator.formatTaka(m.otPay, isBn)}", ext.positive)
                    SalaryReportBreakdownRow(strings.tiffinAndNight, "+ ${FinanceCalculator.formatTaka(billsSum, isBn)}", ext.positive)
                    SalaryReportBreakdownRow(strings.attendanceBonus, "+ ${FinanceCalculator.formatTaka(rec.attendanceBonus, isBn)}", ext.positive)
                    if (m.absenceDeduction > 0.0 || rec.absentDays > 0.0) {
                        SalaryReportBreakdownRow(
                            "${strings.absentDeduction} (${strings.daysCountText(rec.absentDays)})",
                            "− ${FinanceCalculator.formatTaka(m.absenceDeduction, isBn)}",
                            ext.negative
                        )
                    }
                    HorizontalDivider(color = ext.border.copy(alpha = 0.65f))
                    SalaryReportBreakdownRow(strings.totalMonthlySalary, FinanceCalculator.formatTaka(m.earnedThisMonth, isBn), MaterialTheme.colorScheme.primary, bold = true)
                    SalaryReportBreakdownRow(strings.expenses, "− ${FinanceCalculator.formatTaka(m.totalExpenses, isBn)}", ext.negative)
                    SalaryReportBreakdownRow(strings.remainingBalance, FinanceCalculator.formatTaka(m.netSurplus, isBn), if (m.netSurplus >= 0) ext.positive else ext.negative, bold = true)
                    if (rec.note.isNotBlank()) {
                        Text(
                            text = rec.note,
                            style = MaterialTheme.typography.bodySmall,
                            color = ext.mutedText,
                            modifier = Modifier.padding(top = 2.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    CompactActionButton(
                        text = "${strings.edit} ›",
                        onClick = { onOpenMonth(rec.monthId) },
                        containerColor = ext.glassInputBg,
                        contentColor = MaterialTheme.colorScheme.primary,
                        borderColor = ext.border.copy(alpha = 0.8f),
                        shape = RoundedCornerShape(999.dp),
                        visualHeight = 30.dp,
                        modifier = Modifier.align(Alignment.End)
                    )
                }
            }
            HorizontalDivider(color = ext.border.copy(alpha = 0.55f))
        }
    }
}

@Composable
private fun SalaryReportBreakdownRow(
    label: String,
    amount: String,
    amountColor: Color,
    bold: Boolean = false
) {
    val ext = LocalFinanceColors.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = if (bold) FontWeight.Bold else FontWeight.Medium,
            color = if (bold) MaterialTheme.colorScheme.onSurface else ext.mutedText,
            modifier = Modifier.weight(1f)
        )
        AutoFitAmountText(
            text = amount,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.Bold,
            color = amountColor,
            minFontSize = 10.sp,
            textAlign = TextAlign.End,
            modifier = Modifier.widthIn(min = 72.dp, max = 140.dp)
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
private fun LazyListScope.otReportItems(
    state: FinanceDashboardState,
    filteredOt: List<OtComputed>,
    availableMonths: List<String>,
    monthFilter: String?,
    fromDate: String,
    toDate: String,
    typeFilter: OtTypeFilter,
    query: String,
    filtersExpanded: Boolean,
    showCustomDates: Boolean,
    isBn: Boolean,
    strings: AppStrings,
    ext: com.example.ui.theme.FinanceExtendedColors,
    onToggleFilters: () -> Unit,
    onMonthFilterChange: (String?) -> Unit,
    onDateRangeChange: (String, String) -> Unit,
    onTypeChange: (OtTypeFilter) -> Unit,
    onQueryChange: (String) -> Unit,
    onToggleCustomDates: () -> Unit,
    onClearFilters: () -> Unit,
    onEditOt: (OtEntryEntity) -> Unit,
    onDeleteOtClick: (Long) -> Unit
) {
    val cfg = state.config
    val hasActiveFilter = monthFilter != null ||
        fromDate.isNotEmpty() ||
        toDate.isNotEmpty() ||
        typeFilter != OtTypeFilter.ALL ||
        query.isNotBlank()

    item(key = "rep_ot_filter", contentType = "filter") {
        CollapsibleReportFilterCard(
            title = strings.filtersLabel,
            countLabel = strings.showingCount(filteredOt.size, state.otEntries.size),
            expanded = filtersExpanded,
            hasActiveFilter = hasActiveFilter,
            clearLabel = strings.clearFilters,
            clearTestTag = "clear_ot_filters_button",
            onToggleExpanded = onToggleFilters,
            onClearFilters = onClearFilters
        ) {
            if (availableMonths.isNotEmpty()) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    item {
                        FilterChip(
                            selected = monthFilter == null,
                            onClick = { onMonthFilterChange(null) },
                            label = { Text(strings.allMonths) }
                        )
                    }
                    items(availableMonths) { mId ->
                        FilterChip(
                            selected = monthFilter == mId,
                            onClick = { onMonthFilterChange(if (monthFilter == mId) null else mId) },
                            label = { Text(strings.shortMonthLabel(mId)) }
                        )
                    }
                }
            }
            val thisMonthRange = remember {
                val cal = Calendar.getInstance()
                val y = cal.get(Calendar.YEAR)
                val m = cal.get(Calendar.MONTH) + 1
                val lastDay = cal.getActualMaximum(Calendar.DAY_OF_MONTH)
                "%04d-%02d-01".format(Locale.US, y, m) to "%04d-%02d-%02d".format(Locale.US, y, m, lastDay)
            }
            val sevenDaysRange = remember {
                FinanceCalculator.daysAgoDateString(6) to FinanceCalculator.currentDateString()
            }
            val thirtyDaysRange = remember {
                FinanceCalculator.daysAgoDateString(29) to FinanceCalculator.currentDateString()
            }
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                item {
                    FilterChip(
                        selected = fromDate.isEmpty() && toDate.isEmpty(),
                        onClick = { onDateRangeChange("", "") },
                        label = { Text(strings.all) }
                    )
                }
                item {
                    FilterChip(
                        selected = fromDate == thisMonthRange.first && toDate == thisMonthRange.second,
                        onClick = { onDateRangeChange(thisMonthRange.first, thisMonthRange.second) },
                        label = { Text(strings.thisMonth) }
                    )
                }
                item {
                    FilterChip(
                        selected = fromDate == sevenDaysRange.first && toDate == sevenDaysRange.second,
                        onClick = { onDateRangeChange(sevenDaysRange.first, sevenDaysRange.second) },
                        label = { Text(strings.sevenDays) }
                    )
                }
                item {
                    FilterChip(
                        selected = fromDate == thirtyDaysRange.first && toDate == thirtyDaysRange.second,
                        onClick = { onDateRangeChange(thirtyDaysRange.first, thirtyDaysRange.second) },
                        label = { Text(strings.thirtyDays) }
                    )
                }
                item {
                    FilterChip(
                        selected = showCustomDates,
                        onClick = onToggleCustomDates,
                        label = { Text("${strings.from} / ${strings.to}") }
                    )
                }
            }
            AnimatedVisibility(visible = showCustomDates) {
                Column(modifier = Modifier.padding(top = 2.dp)) {
                    DatePickerFieldRow(
                        icon = Icons.Rounded.CalendarMonth,
                        label = strings.from,
                        dateValue = fromDate,
                        displayText = if (fromDate.isEmpty()) "—" else strings.formatShortDate(fromDate),
                        onDateSelected = { onDateRangeChange(it, toDate) },
                        clearable = true,
                        onClear = { onDateRangeChange("", toDate) }
                    )
                    DatePickerFieldRow(
                        icon = Icons.Rounded.CalendarMonth,
                        label = strings.to,
                        dateValue = toDate,
                        displayText = if (toDate.isEmpty()) "—" else strings.formatShortDate(toDate),
                        onDateSelected = { onDateRangeChange(fromDate, it) },
                        clearable = true,
                        onClear = { onDateRangeChange(fromDate, "") }
                    )
                }
            }
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                val typeChips = listOf(
                    OtTypeFilter.ALL to strings.all,
                    OtTypeFilter.NIGHT_ONLY to strings.nightOnly,
                    OtTypeFilter.TIFFIN_ONLY to strings.tiffinOnly,
                    OtTypeFilter.ABSENT_ONLY to strings.absentOnly
                )
                items(typeChips) { (tf, lbl) ->
                    FilterChip(
                        selected = typeFilter == tf,
                        onClick = { onTypeChange(tf) },
                        label = { Text(lbl) }
                    )
                }
            }
            GlassTextField(
                value = query,
                onValueChange = onQueryChange,
                placeholder = strings.searchOtHint,
                leadingIcon = Icons.Rounded.Search,
                singleLine = true,
                minHeight = 40.dp,
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("reports_ot_search")
            )
        }
    }

    if (filteredOt.isEmpty()) {
        item(key = "rep_ot_empty", contentType = "empty") {
            WarmCard {
                Text(
                    text = if (state.otEntries.isNotEmpty()) strings.noOtMatch else strings.noOtYet,
                    style = MaterialTheme.typography.bodyMedium,
                    color = ext.mutedText
                )
                if (hasActiveFilter) {
                    Spacer(modifier = Modifier.height(8.dp))
                    CompactActionButton(
                        text = strings.showAll,
                        onClick = onClearFilters,
                        containerColor = ext.glassInputBg,
                        contentColor = MaterialTheme.colorScheme.primary,
                        borderColor = ext.border.copy(alpha = 0.8f),
                        shape = RoundedCornerShape(999.dp),
                        visualHeight = 30.dp
                    )
                }
            }
        }
        return
    }

    val absCount = filteredOt.count { it.entry.isAbsent }
    val workDays = (filteredOt.size - absCount).coerceAtLeast(1)
    val filtHours = filteredOt.sumOf { it.totalHours }
    val filtPay = filtHours * cfg.otRate
    val filtTif = filteredOt.sumOf { it.tiffinAmount }
    val filtNgt = filteredOt.sumOf { it.nightAmount }
    val filtTotal = filtPay + filtTif + filtNgt
    val best = filteredOt.filter { !it.entry.isAbsent && it.totalHours > 0.0 }.maxByOrNull { it.totalHours }
    val weekStart = FinanceCalculator.daysAgoDateString(6)
    val hrs7 = state.otEntries.filter { it.entry.date >= weekStart }.sumOf { it.totalHours }
    val nightDays = filteredOt.count { it.entry.hasNightOt && !it.entry.isAbsent }
    val tiffinDaysCount = filteredOt.count { it.tiffinEligible && it.entry.hasTiffin }
    val nightHrsSum = filteredOt.sumOf { if (it.entry.hasNightOt && !it.entry.isAbsent) it.entry.nightOtHours else 0.0 }
    val chartItems = filteredOt.reversed().takeLast(14).map { item ->
        Triple(strings.dayNumber(item.entry.date), item.totalHours, item.tiffinEligible)
    }
    val grouped = filteredOt.groupBy { it.entry.date.take(7) }.toSortedMap(compareByDescending { it })

    item(key = "rep_ot_hero", contentType = "hero") {
        val rangeStr = when {
            monthFilter != null -> strings.monthLabel(monthFilter)
            fromDate.isNotEmpty() || toDate.isNotEmpty() -> "${fromDate.ifEmpty { "…" }} → ${toDate.ifEmpty { "…" }}"
            else -> strings.allTime
        }
        val absStr = if (isBn) FinanceCalculator.toBanglaDigits(absCount.toString()) else absCount.toString()
        EspressoHeroCard(
            kicker = "${strings.otAccount} · $rangeStr",
            amountText = FinanceCalculator.formatTaka(filtTotal, isBn),
            isNegative = false,
            pillText = "${strings.daysCountLabel(filteredOt.size)} · ${strings.hoursUnit(filtHours)}" + if (absCount > 0) " · 🚫 $absStr" else ""
        ) {
            HeroChip(strings.otPay, FinanceCalculator.formatTaka(filtPay, isBn))
            HeroChip(strings.tiffinBill, FinanceCalculator.formatTaka(filtTif, isBn))
            HeroChip(strings.nightBill, FinanceCalculator.formatTaka(filtNgt, isBn))
        }
    }

    item(key = "rep_ot_by_month", contentType = "by_month") {
        WarmCard {
            CardSectionHeader(icon = Icons.Rounded.TableChart, title = strings.byMonth)
            Row(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                ReportTableCell(strings.month, weight = 1.25f, alignStart = true, isHeader = true)
                ReportTableCell(strings.colDays, weight = 0.65f, isHeader = true)
                ReportTableCell(strings.navOt, weight = 0.75f, isHeader = true)
                ReportTableCell(strings.colTotal, weight = 1f, isHeader = true)
            }
            HorizontalDivider(color = ext.border)
            grouped.forEach { (mId, list) ->
                val sumH = list.sumOf { it.totalHours }
                val sumAmt = list.sumOf { it.totalAmount }
                val daysStr = if (isBn) FinanceCalculator.toBanglaDigits(list.size.toString()) else list.size.toString()
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onMonthFilterChange(if (monthFilter == mId) null else mId) }
                        .padding(vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ReportTableCell(strings.monthLabel(mId), weight = 1.25f, alignStart = true, bold = true)
                    ReportTableCell(daysStr, weight = 0.65f)
                    ReportTableCell(strings.hoursUnit(sumH), weight = 0.75f)
                    AutoFitAmountText(
                        text = FinanceCalculator.formatTaka(sumAmt, isBn),
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                        minFontSize = 9.sp,
                        textAlign = TextAlign.End,
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 4.dp)
                    )
                }
                HorizontalDivider(color = ext.border.copy(alpha = 0.5f))
            }
        }
    }

    itemsIndexed(
        items = grouped.entries.toList(),
        key = { _, entry -> "rep_ot_month_table_${entry.key}" },
        contentType = { _, _ -> "ot_month_table" }
    ) { idx, (monthId, monthEntries) ->
        MonthOtTableCard(
            monthId = monthId,
            entries = monthEntries,
            initiallyExpanded = idx == 0 || grouped.size == 1,
            strings = strings,
            isBn = isBn,
            onEditOt = onEditOt,
            onDeleteOt = onDeleteOtClick
        )
    }

    item(key = "rep_ot_summary_charts", contentType = "summary_charts") {
        val nightDaysStr = if (isBn) FinanceCalculator.toBanglaDigits(nightDays.toString()) else nightDays.toString()
        val tiffinDaysStr = if (isBn) FinanceCalculator.toBanglaDigits(tiffinDaysCount.toString()) else tiffinDaysCount.toString()

        AdaptiveTwoColumn(
            first = {
                WarmCard {
                    CardSectionHeader(icon = Icons.Rounded.Insights, title = strings.smartSummary)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        MiniStatBox(strings.avgPerDay, strings.hoursUnit(filtHours / workDays), modifier = Modifier.weight(1f))
                        MiniStatBox(
                            strings.bestDay,
                            best?.let { "${strings.hoursUnit(it.totalHours)} · ${strings.dayNumber(it.entry.date)}" } ?: "—",
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        MiniStatBox(strings.nightDaysHours, "$nightDaysStr · ${strings.hoursUnit(nightHrsSum)}", modifier = Modifier.weight(1f))
                        MiniStatBox(strings.tiffinDays, tiffinDaysStr, modifier = Modifier.weight(1f))
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        MiniStatBox(strings.last7Days, strings.hoursUnit(hrs7), modifier = Modifier.weight(1f))
                        MiniStatBox(strings.avgEarnedDay, FinanceCalculator.formatTaka(filtTotal / workDays, isBn), modifier = Modifier.weight(1f))
                    }
                }
            },
            second = {
                WarmCard {
                    CardSectionHeader(icon = Icons.Rounded.BarChart, title = strings.dailyHours)
                    DailyOtHoursChart(
                        items = chartItems,
                        isBengali = isBn,
                        tiffinTargetHours = FinanceCalculator.tiffinThresholdOtHours(state.config)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                Modifier
                                    .size(10.dp)
                                    .clip(RoundedCornerShape(3.dp))
                                    .background(if (ext.isDark) BurgundyRich else BurgundyMid)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(strings.noTiffin, style = MaterialTheme.typography.bodySmall, color = ext.mutedText)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(Modifier.size(10.dp).clip(RoundedCornerShape(3.dp)).background(ChampagnePeach))
                            Spacer(Modifier.width(6.dp))
                            Text(strings.tiffinDay, style = MaterialTheme.typography.bodySmall, color = ext.mutedText)
                        }
                    }
                }
            }
        )
    }
}

@Composable
private fun MonthOtTableCard(
    monthId: String,
    entries: List<OtComputed>,
    initiallyExpanded: Boolean,
    strings: AppStrings,
    isBn: Boolean,
    onEditOt: (OtEntryEntity) -> Unit,
    onDeleteOt: (Long) -> Unit
) {
    val ext = LocalFinanceColors.current
    var expanded by remember(monthId, entries.size) { mutableStateOf(initiallyExpanded) }
    val totalHrs = remember(entries) { entries.sumOf { it.totalHours } }
    val totalAmt = remember(entries) { entries.sumOf { it.totalAmount } }
    val countStr = if (isBn) FinanceCalculator.toBanglaDigits(entries.size.toString()) else entries.size.toString()

    WarmCard(animateSize = true) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { expanded = !expanded },
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = strings.monthLabel(monthId),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    ReportSmallTag(countStr)
                }
                Text(
                    text = "${strings.hoursUnit(totalHrs)} · ${FinanceCalculator.formatTaka(totalAmt, isBn)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = ext.mutedText
                )
            }
            Icon(
                imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                contentDescription = null,
                tint = ext.mutedText
            )
        }

        AnimatedVisibility(visible = expanded) {
            Column(modifier = Modifier.padding(top = 8.dp)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = strings.date,
                        style = MaterialTheme.typography.labelSmall,
                        color = ext.mutedText,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.weight(0.24f)
                    )
                    Text(
                        text = strings.navOt,
                        style = MaterialTheme.typography.labelSmall,
                        color = ext.mutedText,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.weight(0.32f)
                    )
                    Text(
                        text = strings.colTotal,
                        style = MaterialTheme.typography.labelSmall,
                        color = ext.mutedText,
                        fontWeight = FontWeight.SemiBold,
                        textAlign = TextAlign.End,
                        modifier = Modifier.weight(0.22f)
                    )
                    Text(
                        text = strings.colAction,
                        style = MaterialTheme.typography.labelSmall,
                        color = ext.mutedText,
                        fontWeight = FontWeight.SemiBold,
                        textAlign = TextAlign.End,
                        modifier = Modifier.width(96.dp)
                    )
                }
                HorizontalDivider(color = ext.border)

                entries.forEach { item ->
                    val e = item.entry
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(0.24f)) {
                            Text(
                                text = "${strings.dayNumber(e.date)} ${strings.dayOfWeek(e.date)}",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Column(modifier = Modifier.weight(0.32f)) {
                            if (e.isAbsent) {
                                Text(
                                    text = "🚫 ${strings.colAbsentShort}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ext.negative,
                                    fontWeight = FontWeight.Medium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            } else {
                                val extras = buildList {
                                    if (e.hasNightOt) add("🌙${strings.hoursUnit(e.nightOtHours)}")
                                    if (item.tiffinEligible && e.hasTiffin) add("🍱${FinanceCalculator.formatTaka(item.tiffinAmount, isBn)}")
                                }.joinToString(" ")
                                Text(
                                    text = if (extras.isNotEmpty()) "${strings.hoursUnit(item.totalHours)} · $extras" else strings.hoursUnit(item.totalHours),
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            if (e.note.isNotBlank()) {
                                Text(
                                    text = e.note,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ext.mutedText,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        AutoFitAmountText(
                            text = FinanceCalculator.formatTaka(item.totalAmount, isBn),
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            minFontSize = 9.sp,
                            textAlign = TextAlign.End,
                            modifier = Modifier.weight(0.22f)
                        )

                        Row(
                            modifier = Modifier.width(96.dp),
                            horizontalArrangement = Arrangement.End,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(
                                onClick = { onEditOt(e) },
                                modifier = Modifier.size(48.dp)
                            ) {
                                Icon(
                                    Icons.Rounded.Edit,
                                    contentDescription = strings.edit,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            IconButton(
                                onClick = { onDeleteOt(e.id) },
                                modifier = Modifier.size(48.dp)
                            ) {
                                Icon(
                                    Icons.Rounded.Delete,
                                    contentDescription = if (isBn) "মুছুন" else "Delete",
                                    tint = ext.negative,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                    HorizontalDivider(color = ext.border.copy(alpha = 0.45f))
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
private fun LazyListScope.loansReportItems(
    state: FinanceDashboardState,
    filteredLoans: List<LoanComputed>,
    loanFilter: LoanReportFilter,
    loanQuery: String,
    filtersExpanded: Boolean,
    guideExpanded: Boolean,
    isBn: Boolean,
    strings: AppStrings,
    ext: com.example.ui.theme.FinanceExtendedColors,
    onToggleFilters: () -> Unit,
    onFilterChange: (LoanReportFilter) -> Unit,
    onQueryChange: (String) -> Unit,
    onClearFilters: () -> Unit,
    onToggleGuide: () -> Unit,
    onAddPayment: (LoanComputed) -> Unit,
    onQuickClearLoan: (LoanComputed) -> Unit,
    onEditLoan: (LoanEntity) -> Unit,
    onEditPayment: (LoanComputed, LoanPaymentEntity) -> Unit,
    onDeleteLoanClick: (Long) -> Unit,
    onDeletePaymentClick: (Long) -> Unit
) {
    val hasActiveFilter = loanFilter != LoanReportFilter.ALL || loanQuery.isNotBlank()

    item(key = "rep_loans_filter", contentType = "filter") {
        CollapsibleReportFilterCard(
            title = strings.filtersLabel,
            countLabel = strings.showingCount(filteredLoans.size, state.loans.size),
            expanded = filtersExpanded,
            hasActiveFilter = hasActiveFilter,
            clearLabel = strings.clearFilters,
            clearTestTag = "clear_loan_filters_button",
            onToggleExpanded = onToggleFilters,
            onClearFilters = onClearFilters
        ) {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                val chips = listOf(
                    LoanReportFilter.ALL to strings.all,
                    LoanReportFilter.TOOK to strings.iTook,
                    LoanReportFilter.GAVE to strings.iGave,
                    LoanReportFilter.OPEN to strings.openStatus,
                    LoanReportFilter.SETTLED to strings.settled,
                    LoanReportFilter.OVERDUE to (if (isBn) "মেয়াদোত্তীর্ণ" else "Overdue")
                )
                items(chips) { (key, label) ->
                    FilterChip(
                        selected = loanFilter == key,
                        onClick = { onFilterChange(key) },
                        label = { Text(label) }
                    )
                }
            }
            GlassTextField(
                value = loanQuery,
                onValueChange = onQueryChange,
                placeholder = strings.searchLoanHint,
                leadingIcon = Icons.Rounded.Search,
                singleLine = true,
                minHeight = 40.dp,
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("reports_loan_search")
            )
        }
    }

    val youOwe = filteredLoans.filter { !it.isSettled && it.data.loan.direction == "TOOK" }.sumOf { it.remainingAmount }
    val youGet = filteredLoans.filter { !it.isSettled && it.data.loan.direction == "GAVE" }.sumOf { it.remainingAmount }
    val net = youGet - youOwe
    val openCount = filteredLoans.count { !it.isSettled }

    item(key = "rep_loans_hero", contentType = "hero") {
        val pill = when {
            openCount == 0 -> strings.allClear
            net > 0 -> strings.youWillGetMore
            net < 0 -> strings.youOweMore
            else -> strings.even
        }
        EspressoHeroCard(
            kicker = "${strings.loanAccount} · ${strings.showingCount(filteredLoans.size, state.loans.size)}",
            amountText = FinanceCalculator.formatTaka(net, isBn),
            isNegative = net < 0,
            pillText = pill
        ) {
            HeroChip(strings.youOwe, FinanceCalculator.formatTaka(youOwe, isBn))
            HeroChip(strings.youWillGet, FinanceCalculator.formatTaka(youGet, isBn))
            HeroChip(
                strings.openLoans,
                if (isBn) FinanceCalculator.toBanglaDigits(openCount.toString()) else openCount.toString()
            )
        }
    }

    if (filteredLoans.isEmpty()) {
        item(key = "rep_loans_empty", contentType = "empty") {
            WarmCard {
                Text(
                    text = if (state.loans.isNotEmpty()) strings.noLoansMatch else strings.noLoansYet,
                    style = MaterialTheme.typography.bodyMedium,
                    color = ext.mutedText
                )
                if (hasActiveFilter) {
                    Spacer(modifier = Modifier.height(8.dp))
                    CompactActionButton(
                        text = strings.showAll,
                        onClick = onClearFilters,
                        containerColor = ext.glassInputBg,
                        contentColor = MaterialTheme.colorScheme.primary,
                        borderColor = ext.border.copy(alpha = 0.8f),
                        shape = RoundedCornerShape(999.dp),
                        visualHeight = 30.dp
                    )
                }
            }
        }
    } else {
        val groupedLoans = filteredLoans.groupBy { it.data.loan.date.take(7) }.toSortedMap(compareByDescending { it })
        itemsIndexed(
            items = groupedLoans.entries.toList(),
            key = { _, entry -> "rep_loans_month_${entry.key}" },
            contentType = { _, _ -> "loans_month_table" }
        ) { idx, (monthId, monthLoans) ->
            MonthLoansTableCard(
                monthId = monthId,
                loans = monthLoans,
                initiallyExpanded = idx == 0 || groupedLoans.size == 1,
                strings = strings,
                isBn = isBn,
                onAddPayment = onAddPayment,
                onQuickClearLoan = onQuickClearLoan,
                onEditLoan = onEditLoan,
                onEditPayment = onEditPayment,
                onDeleteLoan = onDeleteLoanClick,
                onDeletePayment = onDeletePaymentClick
            )
        }
    }

    if (state.loanMonthlyCash.isNotEmpty()) {
        item(key = "rep_loans_monthly_cash", contentType = "cash_table") {
            WarmCard {
                CardSectionHeader(icon = Icons.Rounded.CalendarMonth, title = strings.loanCashByMonth)
                Row(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                    Text(strings.month, style = MaterialTheme.typography.labelMedium, color = ext.mutedText, modifier = Modifier.weight(1.3f))
                    Text(strings.cashIn, style = MaterialTheme.typography.labelMedium, color = ext.mutedText, modifier = Modifier.weight(1f))
                    Text(strings.cashOut, style = MaterialTheme.typography.labelMedium, color = ext.mutedText, modifier = Modifier.weight(1f))
                    Text(strings.net, style = MaterialTheme.typography.labelMedium, color = ext.mutedText, modifier = Modifier.weight(1f))
                }
                HorizontalDivider(color = ext.border)
                state.loanMonthlyCash.forEach { mc ->
                    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 7.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(strings.monthLabel(mc.monthId), style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1.3f))
                        AutoFitAmountText(FinanceCalculator.formatTaka(mc.cashIn, isBn), style = MaterialTheme.typography.bodySmall, color = ext.positive, minFontSize = 9.sp, modifier = Modifier.weight(1f))
                        AutoFitAmountText(FinanceCalculator.formatTaka(mc.cashOut, isBn), style = MaterialTheme.typography.bodySmall, color = ext.negative, minFontSize = 9.sp, modifier = Modifier.weight(1f))
                        AutoFitAmountText(FinanceCalculator.formatTaka(mc.net, isBn), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface, minFontSize = 9.sp, modifier = Modifier.weight(1f))
                    }
                    HorizontalDivider(color = ext.border.copy(alpha = 0.5f))
                }
            }
        }
    }

    item(key = "rep_loans_guide", contentType = "guide") {
        WarmCard(animateSize = true) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onToggleGuide() },
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Rounded.Info, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.width(10.dp))
                Text(
                    text = strings.howCounted,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )
                Icon(
                    imageVector = if (guideExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                    contentDescription = null,
                    tint = ext.mutedText
                )
            }
            AnimatedVisibility(visible = guideExpanded) {
                Column(
                    modifier = Modifier.padding(top = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    val bullets = if (isBn) {
                        listOf(
                            "বাকি = ঋণের পরিমাণ − এখন পর্যন্ত সব পরিশোধ।",
                            "আপনার দেনা = যেসব ঋণ নিয়েছেন তার মোট বাকি।",
                            "আপনি পাবেন = যেসব ঋণ দিয়েছেন তার মোট বাকি।",
                            "নিট = আপনি পাবেন − আপনার দেনা।",
                            strings.loansSeparateNote
                        )
                    } else {
                        listOf(
                            "Remaining = loan amount − all payments made so far.",
                            "You owe = total remaining of the loans you took.",
                            "You will get = total remaining of the loans you gave.",
                            "Net = You will get − You owe.",
                            strings.loansSeparateNote
                        )
                    }
                    bullets.forEach { b ->
                        Text("• $b", style = MaterialTheme.typography.bodySmall, color = ext.mutedText)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MonthLoansTableCard(
    monthId: String,
    loans: List<LoanComputed>,
    initiallyExpanded: Boolean,
    strings: AppStrings,
    isBn: Boolean,
    onAddPayment: (LoanComputed) -> Unit,
    onQuickClearLoan: (LoanComputed) -> Unit,
    onEditLoan: (LoanEntity) -> Unit,
    onEditPayment: (LoanComputed, LoanPaymentEntity) -> Unit,
    onDeleteLoan: (Long) -> Unit,
    onDeletePayment: (Long) -> Unit
) {
    val ext = LocalFinanceColors.current
    var expandedCard by remember(monthId, loans.size) { mutableStateOf(initiallyExpanded) }
    var expandedLoanId by remember { mutableStateOf<Long?>(null) }
    var expandedPaymentLoanId by remember { mutableStateOf<Long?>(null) }
    val countStr = if (isBn) FinanceCalculator.toBanglaDigits(loans.size.toString()) else loans.size.toString()
    val remSum = remember(loans) {
        loans.sumOf { if (it.data.loan.direction == "GAVE") it.remainingAmount else -it.remainingAmount }
    }

    WarmCard(animateSize = true) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { expandedCard = !expandedCard },
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = strings.monthLabel(monthId),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    ReportSmallTag(countStr)
                }
                Text(
                    text = "${strings.net}: ${FinanceCalculator.formatTaka(remSum, isBn)} · ${strings.tapRowToEditHint}",
                    style = MaterialTheme.typography.bodySmall,
                    color = ext.mutedText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Icon(
                imageVector = if (expandedCard) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                contentDescription = null,
                tint = ext.mutedText
            )
        }

        AnimatedVisibility(visible = expandedCard) {
            Column(modifier = Modifier.padding(top = 8.dp)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = strings.personName,
                        style = MaterialTheme.typography.labelSmall,
                        color = ext.mutedText,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.weight(0.36f)
                    )
                    Text(
                        text = strings.paid,
                        style = MaterialTheme.typography.labelSmall,
                        color = ext.mutedText,
                        fontWeight = FontWeight.SemiBold,
                        textAlign = TextAlign.End,
                        modifier = Modifier.weight(0.32f)
                    )
                    Text(
                        text = strings.remaining,
                        style = MaterialTheme.typography.labelSmall,
                        color = ext.mutedText,
                        fontWeight = FontWeight.SemiBold,
                        textAlign = TextAlign.End,
                        modifier = Modifier.weight(0.32f)
                    )
                }
                HorizontalDivider(color = ext.border)

                loans.forEach { item ->
                    val loan = item.data.loan
                    val isRowExpanded = expandedLoanId == loan.id
                    val remColor = if (item.isSettled) {
                        ext.positive
                    } else if (loan.direction == "TOOK") {
                        ext.negative
                    } else {
                        ext.positive
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { expandedLoanId = if (isRowExpanded) null else loan.id }
                            .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(0.36f)) {
                            Text(
                                text = loan.personName,
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            val dirLabel = if (loan.direction == "TOOK") "📥 ${strings.borrowed}" else "📤 ${strings.lent}"
                            Text(
                                text = "$dirLabel · ${strings.dayNumber(loan.date)} ${strings.dayOfWeek(loan.date)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = ext.mutedText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        AutoFitAmountText(
                            text = "${FinanceCalculator.formatTaka(item.paidAmount, isBn)} / ${FinanceCalculator.formatTaka(loan.amount, isBn)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = ext.mutedText,
                            minFontSize = 8.sp,
                            textAlign = TextAlign.End,
                            modifier = Modifier.weight(0.32f)
                        )
                        Column(
                            modifier = Modifier.weight(0.32f),
                            horizontalAlignment = Alignment.End
                        ) {
                            AutoFitAmountText(
                                text = if (item.isSettled) "✓ ${strings.settled}" else FinanceCalculator.formatTaka(item.remainingAmount, isBn),
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Bold,
                                color = remColor,
                                minFontSize = 9.sp,
                                textAlign = TextAlign.End,
                                modifier = Modifier.fillMaxWidth()
                            )
                            item.daysUntilDue?.let { dDays ->
                                if (!item.isSettled && dDays <= 7) {
                                    Text(
                                        text = strings.dueInDaysLabel(dDays),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (dDays < 0) ext.negative else MaterialTheme.colorScheme.primary,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }

                    AnimatedVisibility(visible = isRowExpanded) {
                        val detailShape = RoundedCornerShape(14.dp)
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 8.dp)
                                .clip(detailShape)
                                .background(softInnerGlassBrush(ext.isDark))
                                .border(0.8.dp, softGlassRimBrush(ext.isDark), detailShape)
                                .padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            LinearProgressIndicator(
                                progress = { item.progressFraction },
                                color = if (ext.isDark) ext.champagne else BurgundyDeep,
                                trackColor = ext.border,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(7.dp)
                                    .clip(RoundedCornerShape(6.dp))
                            )
                            val duePart = loan.dueDate?.let { " · ${strings.due} ${strings.formatShortDate(it)}" } ?: ""
                            Text(
                                text = "${strings.formatShortDate(loan.date)}$duePart" + if (loan.note.isNotBlank()) " · ${loan.note}" else "",
                                style = MaterialTheme.typography.bodySmall,
                                color = ext.mutedText
                            )
                            if (item.data.payments.isNotEmpty()) {
                                val isBorrowed = loan.direction == "TOOK"
                                LoanPaymentHistoryDropdown(
                                    loanId = loan.id,
                                    payments = item.data.payments,
                                    isBorrowed = isBorrowed,
                                    isSettled = item.isSettled,
                                    accent = remColor,
                                    expanded = expandedPaymentLoanId == loan.id,
                                    strings = strings,
                                    onToggleExpanded = {
                                        expandedPaymentLoanId = if (expandedPaymentLoanId == loan.id) null else loan.id
                                    },
                                    onAddPayment = if (!item.isSettled) { { onAddPayment(item) } } else null,
                                    onEditPayment = { payment -> onEditPayment(item, payment) },
                                    onDeletePayment = onDeletePayment
                                )
                            }
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(0.dp)
                            ) {
                                if (!item.isSettled) {
                                    val isBorrowed = loan.direction == "TOOK"
                                    val actionAccent = if (isBorrowed) ext.negative else ext.positive
                                    CompactActionButton(
                                        text = if (isBorrowed) strings.repayAction else strings.gotPaidAction,
                                        onClick = { onAddPayment(item) },
                                        containerColor = if (isBorrowed) MaterialTheme.colorScheme.primary else ext.positive,
                                        contentColor = Color.White,
                                        shape = RoundedCornerShape(9.dp),
                                        visualHeight = 30.dp,
                                        horizontalPadding = 12.dp
                                    )
                                    CompactActionButton(
                                        text = if (isBorrowed) strings.markRepaidAction else strings.markClearedAction,
                                        onClick = { onQuickClearLoan(item) },
                                        containerColor = ext.glassInputBg,
                                        contentColor = actionAccent,
                                        borderColor = actionAccent.copy(alpha = 0.45f),
                                        shape = RoundedCornerShape(9.dp),
                                        visualHeight = 30.dp,
                                        horizontalPadding = 12.dp
                                    )
                                }
                                CompactActionButton(
                                    text = strings.edit,
                                    onClick = { onEditLoan(loan) },
                                    containerColor = ext.glassInputBg,
                                    contentColor = MaterialTheme.colorScheme.primary,
                                    borderColor = ext.border.copy(alpha = 0.8f),
                                    shape = RoundedCornerShape(9.dp),
                                    visualHeight = 30.dp,
                                    horizontalPadding = 12.dp
                                )
                                CompactActionButton(
                                    text = "",
                                    icon = Icons.Rounded.Delete,
                                    iconContentDescription = "Delete loan",
                                    onClick = { onDeleteLoan(loan.id) },
                                    containerColor = ext.glassInputBg,
                                    contentColor = ext.negative,
                                    borderColor = ext.negative.copy(alpha = 0.40f),
                                    shape = RoundedCornerShape(9.dp),
                                    visualHeight = 30.dp,
                                    horizontalPadding = 10.dp
                                )
                            }
                        }
                    }

                    HorizontalDivider(color = ext.border.copy(alpha = 0.45f))
                }
            }
        }
    }
}

@Composable
internal fun CollapsibleReportFilterCard(
    title: String,
    countLabel: String,
    expanded: Boolean,
    hasActiveFilter: Boolean,
    clearLabel: String,
    clearTestTag: String,
    exportTestTag: String? = null,
    exportDescription: String = "",
    onToggleExpanded: () -> Unit,
    onClearFilters: () -> Unit,
    onExportCsvClick: (() -> Unit)? = null,
    content: @Composable androidx.compose.foundation.layout.ColumnScope.() -> Unit
) {
    val ext = LocalFinanceColors.current
    WarmCard(animateSize = true) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onToggleExpanded() },
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .softRoundedShadow(10.dp, ext.glassShadowSpot, 4.dp, if (ext.isDark) 0.24f else 0.08f, 1.5.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(MaterialTheme.colorScheme.primary)
                    .border(0.8.dp, Color.White.copy(alpha = 0.28f), RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.FilterList,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.size(16.dp)
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = countLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (hasActiveFilter) MaterialTheme.colorScheme.primary else ext.mutedText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (hasActiveFilter) {
                TextButton(
                    onClick = onClearFilters,
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                    modifier = Modifier.testTag(clearTestTag)
                ) {
                    Text(clearLabel, style = MaterialTheme.typography.labelMedium)
                }
            }
            if (onExportCsvClick != null) {
                IconButton(
                    onClick = onExportCsvClick,
                    modifier = Modifier
                        .size(48.dp)
                        .let { if (exportTestTag != null) it.testTag(exportTestTag) else it }
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Download,
                        contentDescription = exportDescription,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            Icon(
                imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                contentDescription = null,
                tint = ext.mutedText
            )
        }
        AnimatedVisibility(visible = expanded) {
            Column(
                modifier = Modifier.padding(top = 6.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp),
                content = content
            )
        }
    }
}

@Composable
internal fun ReportSmallTag(text: String) {
    val ext = LocalFinanceColors.current
    Surface(
        color = ext.glassInputBg,
        shape = RoundedCornerShape(999.dp),
        border = BorderStroke(0.7.dp, softGlassRimBrush(ext.isDark))
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
        )
    }
}

@Composable
private fun ReportLegendDot(color: Color, label: String) {
    val ext = LocalFinanceColors.current
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(color)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(label, style = MaterialTheme.typography.bodySmall, color = ext.mutedText)
    }
}

@Composable
private fun ReportInsightBanner(
    icon: ImageVector,
    iconTint: Color,
    text: String
) {
    val ext = LocalFinanceColors.current
    val bannerShape = RoundedCornerShape(16.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .softRoundedShadow(16.dp, ext.glassShadowSpot, 4.dp, if (ext.isDark) 0.20f else 0.06f, 2.dp)
            .clip(bannerShape)
            .background(softInnerGlassBrush(ext.isDark))
            .border(0.9.dp, softGlassRimBrush(ext.isDark), bannerShape)
            .padding(12.dp),
        verticalAlignment = Alignment.Top
    ) {
        Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(20.dp))
        Spacer(modifier = Modifier.width(10.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
private fun RowScope.ReportTableCell(
    text: String,
    weight: Float,
    alignStart: Boolean = false,
    isHeader: Boolean = false,
    bold: Boolean = false,
    color: Color = MaterialTheme.colorScheme.onSurface
) {
    val ext = LocalFinanceColors.current
    Text(
        text = text,
        style = if (isHeader) MaterialTheme.typography.labelMedium else MaterialTheme.typography.bodySmall,
        fontWeight = if (isHeader || bold) FontWeight.SemiBold else FontWeight.Normal,
        color = if (isHeader) ext.mutedText else color,
        textAlign = if (alignStart) TextAlign.Start else TextAlign.End,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = Modifier
            .weight(weight)
            .padding(horizontal = 4.dp)
    )
}
