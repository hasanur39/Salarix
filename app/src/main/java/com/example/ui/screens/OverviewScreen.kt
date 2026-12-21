package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ShowChart
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Assessment
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Handshake
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.Receipt
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.SystemUpdateAlt
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.update.UpdateCheckStatus
import com.example.domain.FinanceCalculator
import com.example.domain.model.FinanceDashboardState
import com.example.domain.model.ReportSection
import com.example.ui.components.AdaptiveTwoColumn
import com.example.ui.components.AppFooter
import com.example.ui.components.AutoFitAmountText
import com.example.ui.components.CardSectionHeader
import com.example.ui.components.ConfirmActionDialog
import com.example.ui.components.EspressoHeroCard
import com.example.ui.components.GlassTextField
import com.example.ui.components.HeroChip
import com.example.ui.components.HiFiCashflowChart
import com.example.ui.components.LoanEquilibriumBar
import com.example.ui.components.SavingsRingGauge
import com.example.ui.components.SilkGradientButton
import com.example.ui.components.WarmCard
import com.example.ui.strings.AppStrings
import com.example.ui.theme.BurgundyDeep
import com.example.ui.theme.ChampagneGoldAccent
import com.example.ui.theme.ChampagnePeach
import com.example.ui.theme.LocalFinanceColors
import com.example.ui.theme.RoseTerracotta
import com.example.ui.theme.telemetryMonoStyle
import java.util.Calendar
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OverviewScreen(
    state: FinanceDashboardState,
    strings: AppStrings,
    updateStatus: UpdateCheckStatus = UpdateCheckStatus.Idle,
    onOpenSalaryTab: () -> Unit,
    onOpenOt: () -> Unit,
    onOpenLoans: () -> Unit,
    onOpenReports: (ReportSection) -> Unit,
    onAddMonth: (String) -> Unit,
    onBackupClick: () -> Unit,
    onRestoreFileClick: () -> Unit,
    onRestoreText: (String) -> Unit,
    onExportCsvClick: () -> Unit,
    onCheckUpdatesClick: () -> Unit = {},
    securityBadgeText: String? = null,
    onOpenSecurityClick: () -> Unit = {},
    onResetData: () -> Unit,
    modifier: Modifier = Modifier,
    onSelectMonth: (String) -> Unit = onAddMonth
) {
    val ext = LocalFinanceColors.current
    val ov = state.overview
    val isBn = strings.isBengali

    val currentMonthId = remember { FinanceCalculator.currentMonthId() }
    val focusMonth = remember(state.months, currentMonthId) {
        state.months.find { it.record.monthId == currentMonthId } ?: state.months.lastOrNull()
    }

    var pasteExpanded by remember { mutableStateOf(false) }
    var pasteText by remember { mutableStateOf("") }
    var showAddMonthDialog by remember { mutableStateOf(false) }
    var showResetConfirm by remember { mutableStateOf(false) }
    var showPasteRestoreConfirm by remember { mutableStateOf(false) }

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
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item(key = "ov_hero", contentType = "hero") {
                if (focusMonth != null) {
                    val mId = focusMonth.record.monthId
                    val otAndBills = focusMonth.otPay + focusMonth.tiffinTotal + focusMonth.nightTotal + focusMonth.record.attendanceBonus
                    val earned = focusMonth.earnedThisMonth
                    val savedRatioFloat = if (earned > 0.0) (focusMonth.netSurplus / earned).toFloat().coerceIn(0f, 1f) else null
                    val savedPctInt = if (earned > 0.0) ((focusMonth.netSurplus / earned) * 100.0).roundToInt().coerceIn(-999, 100) else null
                    EspressoHeroCard(
                        kicker = "${strings.monthLabel(mId)} · ${strings.remainingBalance}",
                        amountText = FinanceCalculator.formatTaka(focusMonth.netSurplus, isBn),
                        isNegative = focusMonth.netSurplus < 0,
                        pillText = "${strings.monthlySalary}: ${FinanceCalculator.formatTaka(focusMonth.earnedThisMonth, isBn)}",
                        runwayFraction = savedRatioFloat,
                        runwayCaption = savedPctInt?.let { strings.savedOfIncomePct(it) },
                        trailingContent = {
                            SavingsRingGauge(ratio = focusMonth.savingsRatio, isBengali = isBn)
                        }
                    ) {
                        HeroChip(
                            label = strings.monthlySalary,
                            value = FinanceCalculator.formatTaka(focusMonth.earnedThisMonth, isBn)
                        )
                        HeroChip(
                            label = strings.expenses,
                            value = FinanceCalculator.formatTaka(focusMonth.totalExpenses, isBn)
                        )
                        HeroChip(
                            label = strings.otAndBonus,
                            value = FinanceCalculator.formatTaka(otAndBills, isBn)
                        )
                    }
                } else {
                    val earnedAll = ov.totalIncome
                    val savedRatioFloat = if (earnedAll > 0.0) (ov.totalSavedTracked / earnedAll).toFloat().coerceIn(0f, 1f) else null
                    val savedPctInt = if (earnedAll > 0.0) ((ov.totalSavedTracked / earnedAll) * 100.0).roundToInt().coerceIn(-999, 100) else null
                    EspressoHeroCard(
                        kicker = strings.totalSavedTracked,
                        amountText = FinanceCalculator.formatTaka(ov.totalSavedTracked, isBn),
                        isNegative = ov.totalSavedTracked < 0,
                        pillText = strings.monthsTrackedPill(ov.trackedCount, ov.totalMonthsCount),
                        runwayFraction = savedRatioFloat,
                        runwayCaption = savedPctInt?.let { strings.savedOfIncomePct(it) },
                        trailingContent = {
                            SavingsRingGauge(ratio = ov.smartMetrics.overallSavingsRatePct?.div(100.0), isBengali = isBn)
                        }
                    ) {
                        HeroChip(strings.monthlySalary, FinanceCalculator.formatTaka(ov.totalIncome, isBn))
                        HeroChip(strings.expenses, FinanceCalculator.formatTaka(ov.totalExpensesTracked, isBn))
                        HeroChip(strings.otTotal, FinanceCalculator.formatTaka(ov.totalOtPayAll, isBn))
                    }
                }
            }

            // Calm Horizontal Month Switcher Strip + Quick Add Month
            item(key = "ov_month_strip", contentType = "month_strip") {
                if (state.months.isNotEmpty()) {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        items(state.months.reversed(), key = { "strip_${it.record.monthId}" }) { item ->
                            val isFocus = focusMonth?.record?.monthId == item.record.monthId
                            FilterChip(
                                selected = isFocus,
                                onClick = { onSelectMonth(item.record.monthId) },
                                label = {
                                    Text(
                                        text = strings.monthLabel(item.record.monthId),
                                        fontWeight = if (isFocus) FontWeight.Bold else FontWeight.Medium
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                                    containerColor = ext.glassInputBg
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = isFocus,
                                    borderColor = ext.border.copy(alpha = 0.55f)
                                )
                            )
                        }
                        item(key = "strip_add_month") {
                            OutlinedButton(
                                onClick = { showAddMonthDialog = true },
                                shape = RoundedCornerShape(999.dp),
                                border = BorderStroke(0.85.dp, ext.border.copy(alpha = 0.7f)),
                                colors = ButtonDefaults.outlinedButtonColors(containerColor = ext.glassInputBg),
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                            ) {
                                Icon(Icons.Rounded.Add, contentDescription = strings.addMonth, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(strings.addMonth, style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }
                } else {
                    SilkGradientButton(
                        text = strings.addMonth,
                        icon = Icons.Rounded.Add,
                        onClick = { showAddMonthDialog = true },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            // Pillar Row 1: Salary & Overtime (Clean single-metric executive cards)
            item(key = "ov_salary_ot", contentType = "two_col_pillars_1") {
                AdaptiveTwoColumn(
                    first = {
                        WarmCard(
                            onClick = onOpenSalaryTab,
                            modifier = Modifier.testTag("overview_salary_card")
                        ) {
                            CardSectionHeader(
                                icon = Icons.Rounded.AccountBalanceWallet,
                                title = strings.monthlySalary,
                                trailing = {
                                    Text(
                                        text = "${strings.open} ›",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            )
                            val grossVal = focusMonth?.grossSalary ?: ov.smartMetrics.grossMonthlySalary
                            val otAndBonusVal = if (focusMonth != null) {
                                focusMonth.otPay + focusMonth.tiffinTotal + focusMonth.nightTotal + focusMonth.record.attendanceBonus
                            } else {
                                ov.totalOtPayAll
                            }
                            val totalSalVal = focusMonth?.earnedThisMonth ?: ov.totalIncome
                            val grossRatio = if (totalSalVal > 0.0) (grossVal / totalSalVal).toFloat().coerceIn(0f, 1f) else 1f

                            AutoFitAmountText(
                                text = FinanceCalculator.formatTaka(totalSalVal, isBn),
                                style = MaterialTheme.typography.headlineMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.Bold,
                                minFontSize = 14.sp,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            LinearProgressIndicator(
                                progress = { grossRatio },
                                color = MaterialTheme.colorScheme.primary,
                                trackColor = ext.border.copy(alpha = 0.4f),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(4.dp)
                                    .clip(RoundedCornerShape(999.dp))
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "${strings.grossAndAllowances} ${FinanceCalculator.formatTaka(grossVal, isBn)} · ${strings.otAndBonus} ${FinanceCalculator.formatTaka(otAndBonusVal, isBn)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = ext.mutedText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    },
                    second = {
                        WarmCard(
                            onClick = onOpenOt,
                            modifier = Modifier.testTag("overview_ot_card")
                        ) {
                            CardSectionHeader(
                                icon = Icons.Rounded.Schedule,
                                title = strings.otAccount,
                                trailing = {
                                    Text(
                                        text = "${strings.open} ›",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            )
                            AutoFitAmountText(
                                text = FinanceCalculator.formatTaka(ov.totalOtPayAll, isBn),
                                style = MaterialTheme.typography.headlineMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.Bold,
                                minFontSize = 14.sp,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${strings.hoursUnit(ov.totalOtHours)} · ${strings.daysCountLabel(state.otEntries.size)}",
                                    style = telemetryMonoStyle(isBn, 12f),
                                    color = ext.mutedText
                                )
                                Text(
                                    text = "${strings.otHourly}: ${FinanceCalculator.formatTaka(state.config.otRate, isBn)}",
                                    style = telemetryMonoStyle(isBn, 12f),
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                )
            }

            // Pillar Row 2: Expenses & Loans (Clean single-metric executive cards)
            item(key = "ov_expenses_loans", contentType = "two_col_pillars_2") {
                AdaptiveTwoColumn(
                    first = {
                        WarmCard(
                            onClick = { onOpenReports(ReportSection.EXPENSES) },
                            modifier = Modifier.testTag("overview_expenses_card")
                        ) {
                            val deltaPct = ov.smartMetrics.currentMonthExpenseDeltaPct
                            CardSectionHeader(
                                icon = Icons.Rounded.Receipt,
                                title = strings.reportExpensesTab,
                                trailing = {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        if (deltaPct != null) {
                                            val absStr = FinanceCalculator.formatNumber(abs(deltaPct), isBn, 0)
                                            val arrow = if (deltaPct <= 0.0) "▼" else "▲"
                                            Surface(
                                                color = if (deltaPct <= 0.0) ext.positiveContainer else ext.negativeContainer,
                                                shape = RoundedCornerShape(999.dp)
                                            ) {
                                                Text(
                                                    text = "$arrow $absStr%",
                                                    style = telemetryMonoStyle(isBn, 10.5f),
                                                    fontWeight = FontWeight.Bold,
                                                    color = if (deltaPct <= 0.0) ext.positive else ext.negative,
                                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                                )
                                            }
                                        }
                                        Text(
                                            text = "${strings.open} ›",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                            )
                            val curExp = focusMonth?.totalExpenses ?: 0.0
                            val curIncome = focusMonth?.earnedThisMonth ?: ov.totalIncome
                            val spentRatio = if (curIncome > 0.0) (curExp / curIncome).toFloat().coerceIn(0f, 1f) else 0f
                            val spentPct = if (curIncome > 0.0) ((curExp / curIncome) * 100.0).roundToInt().coerceIn(0, 999) else 0

                            AutoFitAmountText(
                                text = FinanceCalculator.formatTaka(curExp, isBn),
                                style = MaterialTheme.typography.headlineMedium,
                                color = if (curExp > 0.0) ext.negative else MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.Bold,
                                minFontSize = 14.sp,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            LinearProgressIndicator(
                                progress = { spentRatio },
                                color = if (spentPct > 85) ext.negative else MaterialTheme.colorScheme.primary,
                                trackColor = ext.border.copy(alpha = 0.4f),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(4.dp)
                                    .clip(RoundedCornerShape(999.dp))
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "${strings.spentOfIncomePct(spentPct)} · ${strings.allTime} ${FinanceCalculator.formatTaka(ov.totalExpensesTracked, isBn)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = ext.mutedText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    },
                    second = {
                        val lt = state.loanTotals
                        WarmCard(
                            onClick = onOpenLoans,
                            modifier = Modifier.testTag("overview_loans_card")
                        ) {
                            CardSectionHeader(
                                icon = Icons.Rounded.Handshake,
                                title = strings.loans,
                                iconTint = BurgundyDeep,
                                iconContainerColor = ChampagnePeach.copy(alpha = 0.72f),
                                trailing = {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        if (lt.overdueCount > 0 || lt.dueSoonCount > 0) {
                                            Icon(
                                                imageVector = Icons.Rounded.Warning,
                                                contentDescription = strings.dueAlertsTitle,
                                                tint = ext.negative,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                        Text(
                                            text = "${strings.open} ›",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                            )
                            AutoFitAmountText(
                                text = FinanceCalculator.formatTaka(lt.netPosition, isBn),
                                style = MaterialTheme.typography.headlineMedium,
                                color = if (lt.netPosition < 0) ext.negative else if (lt.netPosition > 0) ext.positive else MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.Bold,
                                minFontSize = 14.sp,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            LoanEquilibriumBar(
                                youOwe = lt.youOwe,
                                youWillGet = lt.youWillGet
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "${strings.youOwe}: ${FinanceCalculator.formatTaka(lt.youOwe, isBn)}",
                                    style = telemetryMonoStyle(isBn, 11.5f),
                                    color = ext.mutedText
                                )
                                Text(
                                    text = "${strings.youWillGet}: ${FinanceCalculator.formatTaka(lt.youWillGet, isBn)}",
                                    style = telemetryMonoStyle(isBn, 11.5f),
                                    color = ext.mutedText
                                )
                            }
                        }
                    }
                )
            }

            // Clean Interactive Cashflow Trend Card
            if (state.months.isNotEmpty()) {
                item(key = "ov_cashflow_river", contentType = "cashflow_river") {
                    val lastMonths = remember(state.months) { state.months.takeLast(6) }
                    val chartLabels = remember(lastMonths, isBn) {
                        lastMonths.map { strings.shortMonthLabel(it.record.monthId) }
                    }
                    val chartIncomes = remember(lastMonths) { lastMonths.map { it.earnedThisMonth } }
                    val chartExpenses = remember(lastMonths) { lastMonths.map { it.totalExpenses } }

                    WarmCard {
                        CardSectionHeader(
                            icon = Icons.AutoMirrored.Rounded.ShowChart,
                            title = strings.cashflowTrendTitle,
                            trailing = {
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Box(
                                            Modifier
                                                .size(7.dp)
                                                .clip(CircleShape)
                                                .background(if (ext.isDark) ChampagneGoldAccent else BurgundyDeep)
                                        )
                                        Text(strings.income, style = MaterialTheme.typography.labelSmall, color = ext.mutedText)
                                    }
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Box(
                                            Modifier
                                                .size(7.dp)
                                                .clip(CircleShape)
                                                .background(if (ext.isDark) RoseTerracotta else ChampagnePeach)
                                        )
                                        Text(strings.expenses, style = MaterialTheme.typography.labelSmall, color = ext.mutedText)
                                    }
                                }
                            }
                        )
                        HiFiCashflowChart(
                            labels = chartLabels,
                            incomes = chartIncomes,
                            expenses = chartExpenses,
                            isBengali = isBn,
                            incomeLabel = strings.income,
                            expenseLabel = strings.expenses,
                            netLabel = strings.net
                        )
                    }
                }
            }

            // Concise Quick Reports Card
            item(key = "ov_reports_card", contentType = "reports_summary") {
                val monthsCountText = if (isBn) FinanceCalculator.toBanglaDigits(state.months.size.toString()) else state.months.size.toString()
                val otCountText = if (isBn) FinanceCalculator.toBanglaDigits(state.otEntries.size.toString()) else state.otEntries.size.toString()
                val loansCountText = if (isBn) FinanceCalculator.toBanglaDigits(state.loans.size.toString()) else state.loans.size.toString()
                WarmCard(
                    onClick = { onOpenReports(ReportSection.MONTHS) },
                    modifier = Modifier.testTag("overview_reports_card")
                ) {
                    CardSectionHeader(
                        icon = Icons.Rounded.Assessment,
                        title = strings.reportsChartsTitle,
                        trailing = {
                            Text(
                                text = "${strings.openReports} ›",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        OutlinedButton(
                            onClick = { onOpenReports(ReportSection.MONTHS) },
                            shape = RoundedCornerShape(999.dp),
                            border = BorderStroke(0.8.dp, ext.border.copy(alpha = 0.7f)),
                            colors = ButtonDefaults.outlinedButtonColors(containerColor = ext.glassInputBg),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Icon(Icons.Rounded.Payments, contentDescription = null, modifier = Modifier.size(15.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("${strings.reportMonthsTab} ($monthsCountText)", style = MaterialTheme.typography.labelMedium)
                        }
                        OutlinedButton(
                            onClick = { onOpenReports(ReportSection.EXPENSES) },
                            shape = RoundedCornerShape(999.dp),
                            border = BorderStroke(0.8.dp, ext.border.copy(alpha = 0.7f)),
                            colors = ButtonDefaults.outlinedButtonColors(containerColor = ext.glassInputBg),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Icon(Icons.Rounded.Receipt, contentDescription = null, modifier = Modifier.size(15.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(strings.reportExpensesTab, style = MaterialTheme.typography.labelMedium)
                        }
                        OutlinedButton(
                            onClick = { onOpenReports(ReportSection.OT) },
                            shape = RoundedCornerShape(999.dp),
                            border = BorderStroke(0.8.dp, ext.border.copy(alpha = 0.7f)),
                            colors = ButtonDefaults.outlinedButtonColors(containerColor = ext.glassInputBg),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Icon(Icons.Rounded.Schedule, contentDescription = null, modifier = Modifier.size(15.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("${strings.reportOtTab} ($otCountText)", style = MaterialTheme.typography.labelMedium)
                        }
                        OutlinedButton(
                            onClick = { onOpenReports(ReportSection.LOANS) },
                            shape = RoundedCornerShape(999.dp),
                            border = BorderStroke(0.8.dp, ext.border.copy(alpha = 0.7f)),
                            colors = ButtonDefaults.outlinedButtonColors(containerColor = ext.glassInputBg),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Icon(Icons.Rounded.Handshake, contentDescription = null, modifier = Modifier.size(15.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("${strings.reportLoansTab} ($loansCountText)", style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
            }

            // Clean Unified Data & Backup Card
            item(key = "ov_add_backup", contentType = "add_backup") {
                WarmCard(animateSize = true) {
                    CardSectionHeader(
                        icon = Icons.Rounded.Lock,
                        title = strings.yourData,
                        trailing = {
                            Text(
                                text = strings.restoreTextTitle,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier
                                    .clickable { pasteExpanded = !pasteExpanded }
                                    .padding(vertical = 4.dp)
                            )
                        }
                    )
                    Text(
                        text = strings.yourDataDesc,
                        style = MaterialTheme.typography.bodySmall,
                        color = ext.mutedText
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = onBackupClick,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(0.8.dp, ext.border.copy(alpha = 0.75f)),
                            colors = ButtonDefaults.outlinedButtonColors(containerColor = ext.glassInputBg),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("backup_button")
                        ) {
                            Icon(Icons.Rounded.Save, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(strings.backupJson, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        OutlinedButton(
                            onClick = onRestoreFileClick,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(0.8.dp, ext.border.copy(alpha = 0.75f)),
                            colors = ButtonDefaults.outlinedButtonColors(containerColor = ext.glassInputBg),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("restore_button")
                        ) {
                            Icon(Icons.Rounded.Restore, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(strings.restoreFile, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                    AnimatedVisibility(visible = pasteExpanded) {
                        Column(modifier = Modifier.padding(top = 8.dp)) {
                            GlassTextField(
                                value = pasteText,
                                onValueChange = { pasteText = it },
                                placeholder = strings.pasteBackupHint,
                                singleLine = false,
                                minLines = 3,
                                maxLines = 5,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Button(
                                onClick = { showPasteRestoreConfirm = true },
                                enabled = pasteText.isNotBlank(),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.primary,
                                    contentColor = MaterialTheme.colorScheme.onPrimary
                                ),
                                shape = RoundedCornerShape(999.dp)
                            ) {
                                Text(strings.restore)
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = onExportCsvClick,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(0.8.dp, ext.border.copy(alpha = 0.75f)),
                            colors = ButtonDefaults.outlinedButtonColors(containerColor = ext.glassInputBg),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("export_csv_button")
                        ) {
                            Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(strings.exportCsv, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        OutlinedButton(
                            onClick = { showResetConfirm = true },
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(0.8.dp, ext.negative.copy(alpha = 0.35f)),
                            colors = ButtonDefaults.outlinedButtonColors(containerColor = ext.glassInputBg),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("reset_data_button")
                        ) {
                            Text(strings.resetData, color = ext.negative, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    val available = updateStatus as? UpdateCheckStatus.UpdateAvailable
                    HorizontalDivider(color = ext.border.copy(alpha = 0.4f))
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .clickable(onClick = onOpenSecurityClick)
                            .padding(vertical = 8.dp, horizontal = 4.dp)
                            .testTag("overview_security_button"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Security,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = strings.securityTitle,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    fontWeight = FontWeight.Medium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = strings.securitySummaryRow,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ext.mutedText,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        if (!securityBadgeText.isNullOrBlank()) {
                            Surface(
                                color = ext.positiveContainer,
                                shape = RoundedCornerShape(999.dp)
                            ) {
                                Text(
                                    text = securityBadgeText,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = ext.positive,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(6.dp))
                        }
                        Text(
                            text = "›",
                            style = MaterialTheme.typography.titleMedium,
                            color = ext.mutedText
                        )
                    }
                    HorizontalDivider(color = ext.border.copy(alpha = 0.35f))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .clickable(onClick = onCheckUpdatesClick)
                            .padding(vertical = 8.dp, horizontal = 4.dp)
                            .testTag("overview_update_button"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.SystemUpdateAlt,
                                contentDescription = null,
                                tint = if (available != null) ext.positive else MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = if (available != null) {
                                    "${strings.updateAvailableTitle} · ${available.release.tagName}"
                                } else {
                                    strings.checkForUpdates
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (available != null) ext.positive else MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.Medium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Text(
                            text = "›",
                            style = MaterialTheme.typography.titleMedium,
                            color = ext.mutedText
                        )
                    }
                }
            }

            item(key = "ov_footer", contentType = "footer") {
                AppFooter(copyrightText = strings.copyrightNotice)
            }
        }
    }

    if (showResetConfirm) {
        ConfirmActionDialog(
            message = strings.resetConfirm,
            confirmLabel = strings.yes,
            cancelLabel = strings.cancel,
            onConfirm = onResetData,
            onDismiss = { showResetConfirm = false }
        )
    }

    if (showPasteRestoreConfirm) {
        ConfirmActionDialog(
            message = strings.restoreConfirm,
            confirmLabel = strings.yes,
            cancelLabel = strings.cancel,
            onConfirm = {
                onRestoreText(pasteText)
                pasteText = ""
                pasteExpanded = false
            },
            onDismiss = { showPasteRestoreConfirm = false }
        )
    }

    if (showAddMonthDialog) {
        PickMonthDialog(
            strings = strings,
            onConfirm = { mId ->
                onAddMonth(mId)
                showAddMonthDialog = false
            },
            onDismiss = { showAddMonthDialog = false }
        )
    }
}

@Composable
private fun PickMonthDialog(
    strings: AppStrings,
    onConfirm: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val ext = LocalFinanceColors.current
    val cal = Calendar.getInstance()
    var year by remember { mutableIntStateOf(cal.get(Calendar.YEAR)) }
    var month by remember { mutableIntStateOf(cal.get(Calendar.MONTH) + 1) }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(26.dp),
        containerColor = ext.glassDialogBg,
        tonalElevation = 0.dp,
        title = { Text(strings.addMonth) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(onClick = { year -= 1 }) { Text("−") }
                    Text(
                        text = if (strings.isBengali) FinanceCalculator.toBanglaDigits(year.toString()) else year.toString(),
                        style = MaterialTheme.typography.titleLarge
                    )
                    OutlinedButton(onClick = { year += 1 }) { Text("+") }
                }
                val chunked = (1..12).chunked(3)
                chunked.forEach { rowMonths ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        rowMonths.forEach { m ->
                            val mId = "%04d-%02d".format(Locale.US, year, m)
                            FilterChip(
                                selected = month == m,
                                onClick = { month = m },
                                label = {
                                    Text(
                                        text = strings.shortMonthLabel(mId),
                                        maxLines = 1,
                                        softWrap = false,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val mId = "%04d-%02d".format(Locale.US, year, month)
                    onConfirm(mId)
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ),
                shape = RoundedCornerShape(999.dp)
            ) {
                Text(strings.addMonth)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(strings.cancel) }
        }
    )
}
