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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.TrendingDown
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Assessment
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.PieChart
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.entity.MonthRecordEntity
import com.example.data.local.entity.UserConfigEntity
import com.example.domain.FinanceCalculator
import com.example.domain.model.FinanceDashboardState
import com.example.domain.model.MonthComputed
import com.example.ui.components.AdaptiveTwoColumn
import com.example.ui.components.AppFooter
import com.example.ui.components.AutoFitAmountText
import com.example.ui.components.CardSectionHeader
import com.example.ui.components.CompactActionButton
import com.example.ui.components.ConfirmActionDialog
import com.example.ui.components.EspressoHeroCard
import com.example.ui.components.GlassTextField
import com.example.ui.components.HeroChip
import com.example.ui.components.LocalScreenLayout
import com.example.ui.components.NumericInputRow
import com.example.ui.components.SavingsRingGauge
import com.example.ui.components.SilkGradientButton
import com.example.ui.components.WarmCard
import com.example.ui.components.softGlassRimBrush
import com.example.ui.components.softInnerGlassBrush
import com.example.ui.components.softRoundedShadow
import com.example.ui.strings.AppStrings
import com.example.ui.theme.LocalFinanceColors
import kotlin.math.roundToInt

@Composable
fun MonthDetailScreen(
    state: FinanceDashboardState,
    selectedMonthId: String,
    strings: AppStrings,
    onSelectMonth: (String) -> Unit,
    onAddNextMonth: () -> Unit,
    onDeleteMonth: (String) -> Unit,
    onOpenOtTab: () -> Unit,
    onOpenSalarySetup: () -> Unit,
    onOpenMonthlyReport: () -> Unit,
    onOpenExpenses: () -> Unit,
    onSaveEarnings: (String, Double, Double, Double, Double, Double?, Double?) -> Unit,
    onSaveNote: (String, String) -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = LocalFinanceColors.current
    val focusManager = LocalFocusManager.current
    val isBn = strings.isBengali
    val cfg = state.config
    val m = state.months.find { it.record.monthId == selectedMonthId }
        ?: state.months.lastOrNull()
        ?: return

    val rec = m.record
    val isWide = LocalScreenLayout.current.isWide
    val listState = rememberLazyListState()
    var showDeleteMonthConfirm by remember(rec.monthId) { mutableStateOf(false) }

    Column(
        modifier = modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        LazyColumn(
            state = listState,
            modifier = Modifier
                .widthIn(max = 840.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 11.dp, vertical = 5.dp),
            verticalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            item(key = "month_chips", contentType = "chips") {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    items(state.months, key = { it.record.monthId }) { item ->
                        val isSelected = item.record.monthId == rec.monthId
                        FilterChip(
                            selected = isSelected,
                            onClick = { onSelectMonth(item.record.monthId) },
                            label = {
                                Text(
                                    text = strings.monthLabel(item.record.monthId),
                                    style = MaterialTheme.typography.labelLarge
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                            )
                        )
                    }
                    item {
                        IconButton(
                            onClick = onAddNextMonth,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("add_next_month_button")
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(ext.glassInputBg)
                                    .border(1.dp, softGlassRimBrush(ext.isDark), RoundedCornerShape(10.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Rounded.Add,
                                    contentDescription = strings.addMonth,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }

            item(key = "month_hero", contentType = "hero") {
                val otAndBonus = m.otPay + m.tiffinTotal + m.nightTotal + rec.attendanceBonus
                val savedFrac = if (m.earnedThisMonth > 0.0) {
                    (m.netSurplus / m.earnedThisMonth).toFloat().coerceIn(0f, 1f)
                } else null
                val savedPct = if (m.earnedThisMonth > 0.0) {
                    ((m.netSurplus / m.earnedThisMonth) * 100.0).roundToInt().coerceIn(-999, 100)
                } else null
                EspressoHeroCard(
                    kicker = "${strings.monthLabel(rec.monthId)} · ${strings.monthlySalary}",
                    amountText = FinanceCalculator.formatTaka(m.earnedThisMonth, isBn),
                    isNegative = m.earnedThisMonth < 0,
                    pillText = "${strings.remainingBalance}: ${FinanceCalculator.formatTaka(m.netSurplus, isBn)}",
                    runwayFraction = savedFrac,
                    runwayCaption = savedPct?.let { strings.savedOfIncomePct(it) },
                    trailingContent = {
                        SavingsRingGauge(ratio = m.savingsRatio, isBengali = isBn)
                    }
                ) {
                    HeroChip(strings.grossAndAllowancesShort, FinanceCalculator.formatTaka(m.grossSalary, isBn))
                    HeroChip(strings.otAndBonus, FinanceCalculator.formatTaka(otAndBonus, isBn))
                    HeroChip(strings.expenses, FinanceCalculator.formatTaka(m.totalExpenses, isBn))
                }
                Spacer(modifier = Modifier.height(2.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CompactActionButton(
                        text = "${strings.viewMonthlyReport} ›",
                        icon = Icons.Rounded.Assessment,
                        onClick = onOpenMonthlyReport,
                        containerColor = ext.glassInputBg,
                        contentColor = MaterialTheme.colorScheme.primary,
                        borderColor = ext.border.copy(alpha = 0.75f),
                        shape = RoundedCornerShape(12.dp),
                        visualHeight = 34.dp,
                        fillWidth = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("open_month_report_button")
                    )
                    CompactActionButton(
                        text = "",
                        icon = Icons.Rounded.Delete,
                        iconContentDescription = strings.deleteMonth,
                        onClick = { showDeleteMonthConfirm = true },
                        containerColor = ext.glassInputBg,
                        contentColor = ext.negative,
                        borderColor = ext.negative.copy(alpha = 0.42f),
                        shape = RoundedCornerShape(12.dp),
                        visualHeight = 34.dp,
                        horizontalPadding = 12.dp,
                        modifier = Modifier.testTag("delete_month_button")
                    )
                }
            }

            item(key = "month_salary_sheet", contentType = "salary_sheet") {
                MonthlySalarySheetCard(
                    m = m,
                    strings = strings,
                    isBn = isBn,
                    onOpenSalarySetup = onOpenSalarySetup
                )
            }

            item(key = "month_income_vs_expense", contentType = "comparison") {
                MonthIncomeExpenseSideBySideCard(
                    income = m.earnedThisMonth,
                    expenses = m.totalExpenses,
                    strings = strings,
                    isBn = isBn,
                    onOpenExpenses = onOpenExpenses
                )
            }

            if (isWide) {
                item(key = "month_earnings_note_wide", contentType = "two_col_forms") {
                    AdaptiveTwoColumn(
                        first = {
                            MonthEarningsCard(
                                m = m,
                                rec = rec,
                                cfg = cfg,
                                strings = strings,
                                isBn = isBn,
                                onOpenOtTab = onOpenOtTab,
                                onSave = { otHrs, att, tif, absDays, recvOv, openOv ->
                                    focusManager.clearFocus()
                                    onSaveEarnings(rec.monthId, otHrs, att, tif, absDays, recvOv, openOv)
                                    onShowMessage(strings.savedMsg)
                                }
                            )
                        },
                        second = {
                            MonthNoteCard(
                                rec = rec,
                                strings = strings,
                                onSaveNote = { note ->
                                    focusManager.clearFocus()
                                    onSaveNote(rec.monthId, note)
                                    onShowMessage(strings.savedMsg)
                                }
                            )
                        }
                    )
                }
            } else {
                item(key = "month_earnings", contentType = "earnings_form") {
                    MonthEarningsCard(
                        m = m,
                        rec = rec,
                        cfg = cfg,
                        strings = strings,
                        isBn = isBn,
                        onOpenOtTab = onOpenOtTab,
                        onSave = { otHrs, att, tif, absDays, recvOv, openOv ->
                            focusManager.clearFocus()
                            onSaveEarnings(rec.monthId, otHrs, att, tif, absDays, recvOv, openOv)
                            onShowMessage(strings.savedMsg)
                        }
                    )
                }

                item(key = "month_note", contentType = "note") {
                    MonthNoteCard(
                        rec = rec,
                        strings = strings,
                        onSaveNote = { note ->
                            focusManager.clearFocus()
                            onSaveNote(rec.monthId, note)
                            onShowMessage(strings.savedMsg)
                        }
                    )
                }
            }

            item(key = "month_footer", contentType = "footer") {
                AppFooter(copyrightText = strings.copyrightNotice)
            }
        }
    }

    if (showDeleteMonthConfirm) {
        ConfirmActionDialog(
            message = strings.deleteMonthConfirm(rec.monthId),
            confirmLabel = strings.yes,
            cancelLabel = strings.cancel,
            onConfirm = {
                onDeleteMonth(rec.monthId)
                onShowMessage(strings.deletedMsg)
            },
            onDismiss = { showDeleteMonthConfirm = false }
        )
    }
}

@Composable
private fun MonthIncomeExpenseSideBySideCard(
    income: Double,
    expenses: Double,
    strings: AppStrings,
    isBn: Boolean,
    onOpenExpenses: () -> Unit
) {
    val ext = LocalFinanceColors.current
    val isExtraNarrow = LocalScreenLayout.current.isExtraNarrow
    val ratio = if (income > 0.0) (expenses / income).toFloat().coerceIn(0f, 1f) else 0f
    val pct = if (income > 0.0) ((expenses / income) * 100.0).roundToInt() else 0

    WarmCard(
        onClick = onOpenExpenses,
        modifier = Modifier.testTag("month_expenses_link_card")
    ) {
        CardSectionHeader(
            icon = Icons.Rounded.PieChart,
            title = strings.incomeAndExpenses,
            trailing = {
                CompactActionButton(
                    text = "${strings.reportExpensesTab} ›",
                    onClick = onOpenExpenses,
                    containerColor = ext.glassInputBg,
                    contentColor = MaterialTheme.colorScheme.primary,
                    borderColor = ext.border.copy(alpha = 0.78f),
                    shape = RoundedCornerShape(999.dp),
                    visualHeight = 28.dp,
                    horizontalPadding = 10.dp
                )
            }
        )
        if (isExtraNarrow) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                ComparisonPanelBox(
                    label = strings.monthlySalary,
                    amount = FinanceCalculator.formatTaka(income, isBn),
                    accentColor = ext.positive,
                    containerColor = ext.positiveContainer,
                    modifier = Modifier.fillMaxWidth()
                )
                ComparisonPanelBox(
                    label = strings.expenses,
                    amount = FinanceCalculator.formatTaka(expenses, isBn),
                    accentColor = ext.negative,
                    containerColor = ext.negativeContainer,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ComparisonPanelBox(
                    label = strings.monthlySalary,
                    amount = FinanceCalculator.formatTaka(income, isBn),
                    accentColor = ext.positive,
                    containerColor = ext.positiveContainer,
                    modifier = Modifier.weight(1f)
                )
                ComparisonPanelBox(
                    label = strings.expenses,
                    amount = FinanceCalculator.formatTaka(expenses, isBn),
                    accentColor = ext.negative,
                    containerColor = ext.negativeContainer,
                    modifier = Modifier.weight(1f)
                )
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        LinearProgressIndicator(
            progress = { ratio },
            color = if (expenses > income && income > 0.0) ext.negative else MaterialTheme.colorScheme.primary,
            trackColor = ext.border,
            modifier = Modifier
                .fillMaxWidth()
                .height(7.dp)
                .clip(RoundedCornerShape(999.dp))
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = strings.spentOfIncomePct(pct),
            style = MaterialTheme.typography.labelSmall,
            color = ext.mutedText
        )
    }
}

@Composable
private fun ComparisonPanelBox(
    label: String,
    amount: String,
    accentColor: androidx.compose.ui.graphics.Color,
    containerColor: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier
) {
    val ext = LocalFinanceColors.current
    val boxShape = RoundedCornerShape(16.dp)
    Column(
        modifier = modifier
            .softRoundedShadow(16.dp, ext.glassShadowSpot, 4.dp, if (ext.isDark) 0.20f else 0.06f, 1.5.dp)
            .clip(boxShape)
            .background(containerColor)
            .border(0.9.dp, softGlassRimBrush(ext.isDark), boxShape)
            .padding(horizontal = 12.dp, vertical = 10.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = ext.mutedText,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.height(2.dp))
        AutoFitAmountText(
            text = amount,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = accentColor,
            minFontSize = 11.sp,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun MonthEarningsCard(
    m: MonthComputed,
    rec: MonthRecordEntity,
    cfg: UserConfigEntity,
    strings: AppStrings,
    isBn: Boolean,
    onOpenOtTab: () -> Unit,
    onSave: (Double, Double, Double, Double, Double?, Double?) -> Unit
) {
    val ext = LocalFinanceColors.current
    var manualOt by remember(rec.monthId, rec.manualOtHours) { mutableDoubleStateOf(rec.manualOtHours) }
    var attBonus by remember(rec.monthId, rec.attendanceBonus) { mutableDoubleStateOf(rec.attendanceBonus) }
    var tiffinBonus by remember(rec.monthId, rec.tiffinBonus) { mutableDoubleStateOf(rec.tiffinBonus) }
    var absentDays by remember(rec.monthId, rec.absentDays) { mutableDoubleStateOf(rec.absentDays) }

    WarmCard {
        CardSectionHeader(icon = Icons.Rounded.Schedule, title = strings.earningsAndOt)
        if (m.usesDailyOt) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${strings.overtime} · ${strings.hoursUnit(m.otHours)}",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        text = strings.fromDailyOtLog,
                        style = MaterialTheme.typography.bodySmall,
                        color = ext.mutedText
                    )
                }
                CompactActionButton(
                    text = "${strings.open} ›",
                    onClick = onOpenOtTab,
                    containerColor = ext.glassInputBg,
                    contentColor = MaterialTheme.colorScheme.primary,
                    borderColor = ext.border.copy(alpha = 0.78f),
                    shape = RoundedCornerShape(999.dp),
                    visualHeight = 28.dp,
                    horizontalPadding = 10.dp
                )
            }
        } else {
            NumericInputRow(
                icon = Icons.Rounded.Schedule,
                label = strings.overtimeHours,
                subtitle = "@ ${FinanceCalculator.formatTaka(cfg.otRate, isBn)}/hr",
                value = manualOt,
                onValueChange = { manualOt = it }
            )
        }
        NumericInputRow(
            icon = Icons.Rounded.EmojiEvents,
            label = strings.attendanceBonus,
            value = attBonus,
            onValueChange = { attBonus = it },
            testTag = "month_attendance_input"
        )
        NumericInputRow(
            icon = Icons.Rounded.Restaurant,
            label = strings.extraTiffinBonus,
            value = tiffinBonus,
            onValueChange = { tiffinBonus = it },
            testTag = "month_tiffin_input"
        )
        NumericInputRow(
            icon = Icons.Rounded.Block,
            label = strings.absentDays,
            value = absentDays,
            onValueChange = { absentDays = it }
        )
        Spacer(modifier = Modifier.height(8.dp))
        SilkGradientButton(
            text = strings.saveEarnings,
            icon = Icons.Rounded.Save,
            onClick = {
                onSave(
                    manualOt,
                    attBonus,
                    tiffinBonus,
                    absentDays,
                    rec.receivedOverride,
                    rec.openingBalanceOverride
                )
            },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("save_month_earnings_button")
        )
    }
}


@Composable
private fun MonthNoteCard(
    rec: MonthRecordEntity,
    strings: AppStrings,
    onSaveNote: (String) -> Unit
) {
    var noteText by remember(rec.monthId, rec.note) { mutableStateOf(rec.note) }

    WarmCard {
        CardSectionHeader(icon = Icons.Rounded.Description, title = strings.note)
        GlassTextField(
            value = noteText,
            onValueChange = { noteText = it },
            placeholder = strings.noteOptional,
            singleLine = false,
            minLines = 2,
            maxLines = 4,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(8.dp))
        SilkGradientButton(
            text = strings.saveNote,
            icon = Icons.Rounded.Save,
            onClick = { onSaveNote(noteText) },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("save_month_note_button")
        )
    }
}

@Composable
private fun MonthlySalarySheetCard(
    m: MonthComputed,
    strings: AppStrings,
    isBn: Boolean,
    onOpenSalarySetup: () -> Unit
) {
    val ext = LocalFinanceColors.current
    val rec = m.record
    val billsTotal = m.tiffinTotal + m.nightTotal

    WarmCard(modifier = Modifier.testTag("monthly_salary_sheet_card")) {
        CardSectionHeader(
            icon = Icons.Rounded.Payments,
            title = strings.salaryPayslipTitle,
            trailing = {
                CompactActionButton(
                    text = strings.editBasicSalaryLink,
                    onClick = onOpenSalarySetup,
                    containerColor = ext.glassInputBg,
                    contentColor = MaterialTheme.colorScheme.primary,
                    borderColor = ext.border.copy(alpha = 0.78f),
                    shape = RoundedCornerShape(999.dp),
                    visualHeight = 28.dp,
                    horizontalPadding = 10.dp
                )
            }
        )
        PayslipLineRow(
            label = strings.grossAndAllowances,
            amountText = FinanceCalculator.formatTaka(m.grossSalary, isBn),
            amountColor = MaterialTheme.colorScheme.onSurface
        )
        PayslipLineRow(
            label = "${strings.overtime} (${strings.hoursUnit(m.otHours)})",
            amountText = "+ ${FinanceCalculator.formatTaka(m.otPay, isBn)}",
            amountColor = ext.positive
        )
        PayslipLineRow(
            label = strings.tiffinAndNight,
            amountText = "+ ${FinanceCalculator.formatTaka(billsTotal, isBn)}",
            amountColor = ext.positive
        )
        PayslipLineRow(
            label = strings.attendanceBonus,
            amountText = "+ ${FinanceCalculator.formatTaka(rec.attendanceBonus, isBn)}",
            amountColor = ext.positive
        )
        if (m.absenceDeduction > 0.0 || rec.absentDays > 0.0) {
            PayslipLineRow(
                label = "${strings.absentDeduction} (${strings.daysCountText(rec.absentDays)})",
                amountText = "− ${FinanceCalculator.formatTaka(m.absenceDeduction, isBn)}",
                amountColor = ext.negative
            )
        }
        HorizontalDivider(
            color = ext.border,
            modifier = Modifier.padding(vertical = 2.5.dp)
        )
        PayslipLineRow(
            label = strings.totalMonthlySalary,
            amountText = FinanceCalculator.formatTaka(m.earnedThisMonth, isBn),
            amountColor = MaterialTheme.colorScheme.primary,
            emphasized = true
        )
    }
}

@Composable
private fun PayslipLineRow(
    label: String,
    amountText: String,
    amountColor: androidx.compose.ui.graphics.Color,
    emphasized: Boolean = false
) {
    val ext = LocalFinanceColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 1.5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = label,
            style = if (emphasized) MaterialTheme.typography.titleSmall else MaterialTheme.typography.bodyMedium,
            fontWeight = if (emphasized) FontWeight.Bold else FontWeight.Medium,
            color = if (emphasized) MaterialTheme.colorScheme.onSurface else ext.mutedText,
            modifier = Modifier.weight(1f)
        )
        AutoFitAmountText(
            text = amountText,
            style = if (emphasized) MaterialTheme.typography.titleMedium else MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold,
            color = amountColor,
            minFontSize = 11.sp,
            textAlign = TextAlign.End,
            modifier = Modifier.widthIn(min = 84.dp, max = 160.dp)
        )
    }
}
