package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.PieChart
import androidx.compose.material.icons.rounded.Receipt
import androidx.compose.material.icons.rounded.Search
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.entity.MiscExpenseEntity
import com.example.domain.ExpenseCategoryFilter
import com.example.domain.ExpenseReportRow
import com.example.domain.FinanceCalculator
import com.example.domain.MonthExpenseGroup
import com.example.domain.MonthPeriodFilter
import com.example.domain.model.CategoryBreakdown
import com.example.domain.model.FinanceDashboardState
import com.example.domain.model.FixedExpenseKey
import com.example.ui.components.AutoFitAmountText
import com.example.ui.components.CardSectionHeader
import com.example.ui.components.CompactActionButton
import com.example.ui.components.EspressoHeroCard
import com.example.ui.components.GlassTextField
import com.example.ui.components.HeroChip
import com.example.ui.components.LocalScreenLayout
import com.example.ui.components.NumericInputRow
import com.example.ui.components.SpendingDonutChart
import com.example.ui.components.WarmCard
import com.example.ui.components.softGlassRimBrush
import com.example.ui.components.softInnerGlassBrush
import com.example.ui.components.softRoundedShadow
import com.example.ui.strings.AppStrings
import com.example.ui.theme.FinanceExtendedColors
import com.example.ui.theme.LocalFinanceColors
import kotlin.math.roundToInt

internal fun LazyListScope.expensesReportItems(
    state: FinanceDashboardState,
    expenseGroups: List<MonthExpenseGroup>,
    donutBreakdown: List<CategoryBreakdown>,
    availableYears: List<String>,
    availableMonthsDesc: List<String>,
    period: MonthPeriodFilter,
    yearFilter: String?,
    monthFilter: String?,
    categoryFilter: ExpenseCategoryFilter,
    query: String,
    filtersExpanded: Boolean,
    isBn: Boolean,
    strings: AppStrings,
    ext: FinanceExtendedColors,
    onToggleFilters: () -> Unit,
    onPeriodChange: (MonthPeriodFilter) -> Unit,
    onYearChange: (String?) -> Unit,
    onMonthFilterChange: (String?) -> Unit,
    onCategoryChange: (ExpenseCategoryFilter) -> Unit,
    onQueryChange: (String) -> Unit,
    onClearFilters: () -> Unit,
    onExportCsvClick: () -> Unit,
    onOpenMonth: (String) -> Unit,
    onDeleteMonthClick: (String) -> Unit,
    onAddExpenseClick: (String) -> Unit,
    onEditExpenseClick: (ExpenseReportRow) -> Unit,
    onDeleteExpenseClick: (ExpenseReportRow) -> Unit
) {
    val hasActiveFilter = period != MonthPeriodFilter.ALL ||
        yearFilter != null ||
        monthFilter != null ||
        categoryFilter != ExpenseCategoryFilter.ALL ||
        query.isNotBlank()

    val totalFilteredRows = expenseGroups.sumOf { it.rows.size }
    val totalAllRows = state.months.sumOf { m ->
        val r = m.record
        val fixedCount = listOf(
            r.rentExpense, r.wifeExpense, r.electricityExpense, r.gasExpense,
            r.internetExpense, r.foodExpense, r.medicalExpense, r.shoppingExpense
        ).count { it > 0.0 }
        fixedCount + m.miscExpenses.size
    }

    item(key = "rep_exp_filter", contentType = "filter") {
        CollapsibleReportFilterCard(
            title = strings.filtersLabel,
            countLabel = strings.showingCount(totalFilteredRows, totalAllRows),
            expanded = filtersExpanded,
            hasActiveFilter = hasActiveFilter,
            clearLabel = strings.clearFilters,
            clearTestTag = "clear_expense_filters_button",
            exportTestTag = "reports_expense_export_csv",
            exportDescription = strings.exportCsv,
            onToggleExpanded = onToggleFilters,
            onClearFilters = onClearFilters,
            onExportCsvClick = onExportCsvClick
        ) {
            if (availableMonthsDesc.isNotEmpty()) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    item {
                        FilterChip(
                            selected = monthFilter == null,
                            onClick = { onMonthFilterChange(null) },
                            label = { Text(strings.allMonths) }
                        )
                    }
                    items(availableMonthsDesc) { mId ->
                        FilterChip(
                            selected = monthFilter == mId,
                            onClick = { onMonthFilterChange(if (monthFilter == mId) null else mId) },
                            label = { Text(strings.shortMonthLabel(mId)) }
                        )
                    }
                }
            }

            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                item {
                    FilterChip(
                        selected = period == MonthPeriodFilter.ALL,
                        onClick = { onPeriodChange(MonthPeriodFilter.ALL) },
                        label = { Text(strings.all) }
                    )
                }
                item {
                    FilterChip(
                        selected = period == MonthPeriodFilter.LAST_3,
                        onClick = { onPeriodChange(MonthPeriodFilter.LAST_3) },
                        label = { Text(strings.last3Months) }
                    )
                }
                item {
                    FilterChip(
                        selected = period == MonthPeriodFilter.LAST_6,
                        onClick = { onPeriodChange(MonthPeriodFilter.LAST_6) },
                        label = { Text(strings.last6Months) }
                    )
                }
                if (availableYears.size > 1) {
                    items(availableYears) { yr ->
                        val yrLabel = if (isBn) FinanceCalculator.toBanglaDigits(yr) else yr
                        FilterChip(
                            selected = yearFilter == yr,
                            onClick = { onYearChange(if (yearFilter == yr) null else yr) },
                            label = { Text(yrLabel) }
                        )
                    }
                }
            }

            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                item {
                    FilterChip(
                        selected = categoryFilter == ExpenseCategoryFilter.ALL,
                        onClick = { onCategoryChange(ExpenseCategoryFilter.ALL) },
                        label = { Text(strings.all) }
                    )
                }
                val fixedCatFilters = listOf(
                    ExpenseCategoryFilter.RENT to FixedExpenseKey.RENT,
                    ExpenseCategoryFilter.FOOD to FixedExpenseKey.FOOD,
                    ExpenseCategoryFilter.WIFE to FixedExpenseKey.WIFE,
                    ExpenseCategoryFilter.ELECTRICITY to FixedExpenseKey.ELECTRICITY,
                    ExpenseCategoryFilter.GAS to FixedExpenseKey.GAS,
                    ExpenseCategoryFilter.INTERNET to FixedExpenseKey.INTERNET,
                    ExpenseCategoryFilter.MEDICAL to FixedExpenseKey.MEDICAL,
                    ExpenseCategoryFilter.SHOPPING to FixedExpenseKey.SHOPPING
                )
                items(fixedCatFilters) { (cat, key) ->
                    FilterChip(
                        selected = categoryFilter == cat,
                        onClick = { onCategoryChange(if (categoryFilter == cat) ExpenseCategoryFilter.ALL else cat) },
                        label = { Text(strings.fixedExpenseName(key)) }
                    )
                }
                item {
                    FilterChip(
                        selected = categoryFilter == ExpenseCategoryFilter.MISC,
                        onClick = {
                            onCategoryChange(
                                if (categoryFilter == ExpenseCategoryFilter.MISC) ExpenseCategoryFilter.ALL
                                else ExpenseCategoryFilter.MISC
                            )
                        },
                        label = { Text(strings.miscellaneous) }
                    )
                }
            }

            GlassTextField(
                value = query,
                onValueChange = onQueryChange,
                placeholder = strings.searchExpenseHint,
                leadingIcon = Icons.Rounded.Search,
                singleLine = true,
                minHeight = 40.dp,
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("reports_expense_search")
            )
        }
    }

    if (expenseGroups.isEmpty()) {
        item(key = "rep_exp_empty", contentType = "empty") {
            WarmCard {
                Text(strings.noExpensesMatch, style = MaterialTheme.typography.bodyMedium, color = ext.mutedText)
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

    val totalIncome = expenseGroups.sumOf { it.month.earnedThisMonth }
    val totalFilteredExpenses = expenseGroups.sumOf { it.filteredExpenseTotal }
    val totalMonthExpenses = expenseGroups.sumOf { it.month.totalExpenses }
    val shownExpTotal = if (categoryFilter == ExpenseCategoryFilter.ALL && query.isBlank()) totalMonthExpenses else totalFilteredExpenses
    val net = totalIncome - totalMonthExpenses

    item(key = "rep_exp_hero", contentType = "hero") {
        val mCountStr = if (isBn) FinanceCalculator.toBanglaDigits(expenseGroups.size.toString()) else expenseGroups.size.toString()
        val rCountStr = if (isBn) FinanceCalculator.toBanglaDigits(totalFilteredRows.toString()) else totalFilteredRows.toString()
        EspressoHeroCard(
            kicker = "${strings.monthlyExpensesTable} · $mCountStr ${strings.reportMonthsTab}",
            amountText = FinanceCalculator.formatTaka(shownExpTotal, isBn),
            isNegative = false,
            pillText = "$rCountStr ${strings.reportExpensesTab}"
        ) {
            HeroChip(strings.monthlySalary, FinanceCalculator.formatTaka(totalIncome, isBn))
            HeroChip(strings.expenses, FinanceCalculator.formatTaka(shownExpTotal, isBn))
            HeroChip(strings.remainingShort, FinanceCalculator.formatTaka(net, isBn))
        }
    }

    item(key = "rep_exp_comparison", contentType = "income_vs_expense") {
        IncomeVsExpenseComparisonCard(
            income = totalIncome,
            expenses = totalMonthExpenses,
            strings = strings,
            isBn = isBn
        )
    }

    itemsIndexed(
        items = expenseGroups,
        key = { _, grp -> "rep_exp_month_${grp.month.record.monthId}" },
        contentType = { _, _ -> "expense_month_table" }
    ) { idx, grp ->
        MonthExpensesTableCard(
            group = grp,
            initiallyExpanded = idx == 0 || expenseGroups.size == 1,
            strings = strings,
            isBn = isBn,
            onOpenMonth = { onOpenMonth(grp.month.record.monthId) },
            onDeleteMonth = { onDeleteMonthClick(grp.month.record.monthId) },
            onAddExpense = { onAddExpenseClick(grp.month.record.monthId) },
            onEditRow = onEditExpenseClick,
            onDeleteRow = onDeleteExpenseClick
        )
    }

    if (donutBreakdown.isNotEmpty()) {
        item(key = "rep_exp_donut", contentType = "donut") {
            val donutSlices = donutBreakdown.map { cb ->
                val title = if (cb.isMisc) strings.miscellaneous else strings.fixedExpenseName(cb.key!!)
                title to cb.amount
            }
            val totalSpentText = FinanceCalculator.formatTaka(donutBreakdown.sumOf { it.amount }, isBn)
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
    }
}

@Composable
internal fun IncomeVsExpenseComparisonCard(
    income: Double,
    expenses: Double,
    strings: AppStrings,
    isBn: Boolean
) {
    val ext = LocalFinanceColors.current
    val isExtraNarrow = LocalScreenLayout.current.isExtraNarrow
    val ratio = if (income > 0.0) (expenses / income).toFloat().coerceIn(0f, 1f) else 0f
    val pct = if (income > 0.0) ((expenses / income) * 100.0).roundToInt() else 0

    WarmCard {
        CardSectionHeader(icon = Icons.Rounded.PieChart, title = strings.salaryVsExpenses)
        if (isExtraNarrow) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                ExpenseComparisonTile(
                    label = strings.monthlySalary,
                    value = FinanceCalculator.formatTaka(income, isBn),
                    accent = ext.positive,
                    bg = ext.positiveContainer,
                    modifier = Modifier.fillMaxWidth()
                )
                ExpenseComparisonTile(
                    label = strings.expenses,
                    value = FinanceCalculator.formatTaka(expenses, isBn),
                    accent = ext.negative,
                    bg = ext.negativeContainer,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ExpenseComparisonTile(
                    label = strings.monthlySalary,
                    value = FinanceCalculator.formatTaka(income, isBn),
                    accent = ext.positive,
                    bg = ext.positiveContainer,
                    modifier = Modifier.weight(1f)
                )
                ExpenseComparisonTile(
                    label = strings.expenses,
                    value = FinanceCalculator.formatTaka(expenses, isBn),
                    accent = ext.negative,
                    bg = ext.negativeContainer,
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
private fun ExpenseComparisonTile(
    label: String,
    value: String,
    accent: Color,
    bg: Color,
    modifier: Modifier = Modifier
) {
    val ext = LocalFinanceColors.current
    val shape = RoundedCornerShape(16.dp)
    Column(
        modifier = modifier
            .softRoundedShadow(16.dp, ext.glassShadowSpot, 4.dp, if (ext.isDark) 0.20f else 0.06f, 1.5.dp)
            .clip(shape)
            .background(bg)
            .border(0.9.dp, softGlassRimBrush(ext.isDark), shape)
            .padding(horizontal = 10.dp, vertical = 8.dp)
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
            text = value,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = accent,
            minFontSize = 11.sp,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun MonthExpensesTableCard(
    group: MonthExpenseGroup,
    initiallyExpanded: Boolean,
    strings: AppStrings,
    isBn: Boolean,
    onOpenMonth: () -> Unit,
    onDeleteMonth: () -> Unit,
    onAddExpense: () -> Unit,
    onEditRow: (ExpenseReportRow) -> Unit,
    onDeleteRow: (ExpenseReportRow) -> Unit
) {
    val ext = LocalFinanceColors.current
    val m = group.month
    val monthId = m.record.monthId
    var expanded by remember(monthId, group.rows.size) { mutableStateOf(initiallyExpanded) }
    val countStr = if (isBn) FinanceCalculator.toBanglaDigits(group.rows.size.toString()) else group.rows.size.toString()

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
                // Up-down stacked Salary vs Expenses summary inside header so nothing clips
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(top = 2.dp)
                ) {
                    Text(
                        text = "↑ ${FinanceCalculator.formatTaka(m.earnedThisMonth, isBn)}",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = ext.positive,
                        maxLines = 1
                    )
                    Text(
                        text = "↓ ${FinanceCalculator.formatTaka(m.totalExpenses, isBn)}",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = ext.negative,
                        maxLines = 1
                    )
                }
            }
            IconButton(onClick = onOpenMonth, modifier = Modifier.size(48.dp)) {
                Icon(Icons.Rounded.Edit, contentDescription = strings.edit, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
            }
            IconButton(onClick = onDeleteMonth, modifier = Modifier.size(48.dp)) {
                Icon(Icons.Rounded.Delete, contentDescription = strings.deleteMonth, tint = ext.negative, modifier = Modifier.size(18.dp))
            }
            Icon(
                imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                contentDescription = null,
                tint = ext.mutedText
            )
        }

        AnimatedVisibility(visible = expanded) {
            Column(modifier = Modifier.padding(top = 6.dp)) {
                // Side-by-side summary strip inside month card
                val stripShape = RoundedCornerShape(12.dp)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 6.dp)
                        .clip(stripShape)
                        .background(softInnerGlassBrush(ext.isDark))
                        .border(0.8.dp, softGlassRimBrush(ext.isDark), stripShape)
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(strings.monthlySalary, style = MaterialTheme.typography.labelSmall, color = ext.mutedText, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        AutoFitAmountText(
                            text = FinanceCalculator.formatTaka(m.earnedThisMonth, isBn),
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Bold,
                            color = ext.positive,
                            minFontSize = 9.sp,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(strings.expenses, style = MaterialTheme.typography.labelSmall, color = ext.mutedText, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        AutoFitAmountText(
                            text = FinanceCalculator.formatTaka(m.totalExpenses, isBn),
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Bold,
                            color = ext.negative,
                            minFontSize = 9.sp,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.End) {
                        Text(strings.remainingShort, style = MaterialTheme.typography.labelSmall, color = ext.mutedText, maxLines = 1, overflow = TextOverflow.Ellipsis)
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
                }

                if (group.rows.isEmpty()) {
                    Text(
                        text = strings.noExpensesYet,
                        style = MaterialTheme.typography.bodySmall,
                        color = ext.mutedText,
                        modifier = Modifier.padding(vertical = 6.dp)
                    )
                } else {
                    val isNarrow = LocalScreenLayout.current.isNarrow
                    val amtColWidth = if (isNarrow) 76.dp else 86.dp
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = strings.colCategory,
                            style = MaterialTheme.typography.labelSmall,
                            color = ext.mutedText,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = strings.colAmount,
                            style = MaterialTheme.typography.labelSmall,
                            color = ext.mutedText,
                            fontWeight = FontWeight.SemiBold,
                            textAlign = TextAlign.End,
                            modifier = Modifier.width(amtColWidth)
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

                    group.rows.forEach { row ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = row.label.ifBlank { strings.item },
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = if (row.fixedKey != null) strings.fixedTag else strings.miscTag,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ext.mutedText
                                )
                            }
                            AutoFitAmountText(
                                text = FinanceCalculator.formatTaka(row.amount, isBn),
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                minFontSize = 9.sp,
                                textAlign = TextAlign.End,
                                modifier = Modifier.width(amtColWidth)
                            )
                            Row(
                                modifier = Modifier.width(96.dp),
                                horizontalArrangement = Arrangement.End,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                IconButton(
                                    onClick = { onEditRow(row) },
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
                                    onClick = { onDeleteRow(row) },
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

                Spacer(modifier = Modifier.height(2.dp))
                CompactActionButton(
                    text = strings.addExpenseItem,
                    icon = Icons.Rounded.Add,
                    onClick = onAddExpense,
                    containerColor = ext.glassInputBg,
                    contentColor = MaterialTheme.colorScheme.primary,
                    borderColor = ext.border.copy(alpha = 0.78f),
                    shape = RoundedCornerShape(999.dp),
                    visualHeight = 32.dp,
                    fillWidth = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
internal fun EditExpenseItemDialog(
    row: ExpenseReportRow,
    strings: AppStrings,
    onSaveFixed: (String, FixedExpenseKey, Double) -> Unit,
    onSaveMisc: (MiscExpenseEntity) -> Unit,
    onInvalid: () -> Unit,
    onDismiss: () -> Unit
) {
    val ext = LocalFinanceColors.current
    var label by remember(row) { mutableStateOf(row.label) }
    var amount by remember(row) { mutableDoubleStateOf(row.amount) }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(26.dp),
        containerColor = ext.glassDialogBg,
        tonalElevation = 0.dp,
        title = { Text(strings.editExpenseTitle) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = strings.monthLabel(row.monthId),
                    style = MaterialTheme.typography.bodySmall,
                    color = ext.mutedText
                )
                if (row.miscItem != null) {
                    GlassTextField(
                        value = label,
                        onValueChange = { label = it },
                        placeholder = strings.item,
                        leadingIcon = Icons.Rounded.Receipt,
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                } else if (row.fixedKey != null) {
                    Text(
                        text = strings.fixedExpenseName(row.fixedKey),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                NumericInputRow(
                    icon = Icons.Rounded.Payments,
                    label = strings.amount,
                    value = amount,
                    onValueChange = { amount = it }
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val fixedKey = row.fixedKey
                    val misc = row.miscItem
                    if (fixedKey != null) {
                        onSaveFixed(row.monthId, fixedKey, amount)
                    } else if (misc != null) {
                        if (label.isBlank() || amount <= 0.0) {
                            onInvalid()
                        } else {
                            onSaveMisc(misc.copy(label = label.trim(), amount = amount))
                        }
                    }
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ),
                shape = RoundedCornerShape(999.dp)
            ) {
                Text(strings.save)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(strings.cancel) }
        }
    )
}

@Composable
internal fun AddMiscExpenseDialog(
    monthId: String,
    strings: AppStrings,
    onSave: (String, Double) -> Unit,
    onInvalid: () -> Unit,
    onDismiss: () -> Unit
) {
    val ext = LocalFinanceColors.current
    var label by remember(monthId) { mutableStateOf("") }
    var amountText by remember(monthId) { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(26.dp),
        containerColor = ext.glassDialogBg,
        tonalElevation = 0.dp,
        title = { Text(strings.addExpenseItem) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = strings.monthLabel(monthId),
                    style = MaterialTheme.typography.bodySmall,
                    color = ext.mutedText
                )
                GlassTextField(
                    value = label,
                    onValueChange = { label = it },
                    placeholder = strings.item,
                    leadingIcon = Icons.Rounded.Receipt,
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                GlassTextField(
                    value = amountText,
                    onValueChange = { amountText = FinanceCalculator.normalizeNumberInput(it) },
                    placeholder = strings.amount,
                    leadingIcon = Icons.Rounded.Payments,
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val amt = FinanceCalculator.parseSafeDouble(amountText)
                    if (label.isBlank() || amt <= 0.0) {
                        onInvalid()
                    } else {
                        onSave(label.trim(), amt)
                    }
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ),
                shape = RoundedCornerShape(999.dp)
            ) {
                Text(strings.saveItem)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(strings.cancel) }
        }
    )
}
