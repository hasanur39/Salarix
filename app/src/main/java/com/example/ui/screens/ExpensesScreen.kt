package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Assessment
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Face
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.LocalHospital
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Receipt
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import com.example.data.local.entity.MiscExpenseEntity
import com.example.data.local.entity.MonthRecordEntity
import com.example.domain.FinanceCalculator
import com.example.domain.model.FinanceDashboardState
import com.example.domain.model.FixedExpenseKey
import com.example.ui.components.AdaptiveTwoColumn
import com.example.ui.components.AppFooter
import com.example.ui.components.CardSectionHeader
import com.example.ui.components.CompactActionButton
import com.example.ui.components.ConfirmActionDialog
import com.example.ui.components.EspressoHeroCard
import com.example.ui.components.GlassTextField
import com.example.ui.components.HeroChip
import com.example.ui.components.LocalScreenLayout
import com.example.ui.components.NumericInputRow
import com.example.ui.components.SilkGradientButton
import com.example.ui.components.WarmCard
import com.example.ui.components.formatEditableNumber
import com.example.ui.components.softGlassRimBrush
import com.example.ui.components.softInnerGlassBrush
import com.example.ui.components.softRoundedShadow
import com.example.ui.strings.AppStrings
import com.example.ui.theme.LocalFinanceColors
import kotlin.math.roundToInt

@Composable
fun ExpensesScreen(
    state: FinanceDashboardState,
    selectedMonthId: String,
    strings: AppStrings,
    onBack: () -> Unit,
    onSelectMonth: (String) -> Unit,
    onAddNextMonth: () -> Unit,
    onOpenExpensesReport: () -> Unit,
    onSaveFixedExpenses: (String, Double, Double, Double, Double, Double, Double, Double, Double) -> Unit,
    onAddMisc: (String, String, Double) -> Unit,
    onUpdateMisc: (MiscExpenseEntity) -> Unit,
    onDeleteMisc: (Long) -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = LocalFinanceColors.current
    val focusManager = LocalFocusManager.current
    val isBn = strings.isBengali
    val m = state.months.find { it.record.monthId == selectedMonthId }
        ?: state.months.lastOrNull()
        ?: return

    val rec = m.record
    val isWide = LocalScreenLayout.current.isWide
    val listState = rememberLazyListState()
    var pendingDeleteMiscId by remember { mutableStateOf<Long?>(null) }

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
            item(key = "exp_header", contentType = "header") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("expenses_back_button")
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
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = strings.backLabel,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = strings.expenses,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = strings.monthLabel(rec.monthId),
                            style = MaterialTheme.typography.labelSmall,
                            color = ext.mutedText,
                            maxLines = 1
                        )
                    }
                }
            }

            item(key = "exp_month_chips", contentType = "chips") {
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
                                .testTag("expenses_add_next_month_button")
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

            item(key = "exp_hero", contentType = "hero") {
                val spentFrac = if (m.earnedThisMonth > 0.0) {
                    (m.totalExpenses / m.earnedThisMonth).toFloat().coerceIn(0f, 1f)
                } else null
                val spentPct = if (m.earnedThisMonth > 0.0) {
                    ((m.totalExpenses / m.earnedThisMonth) * 100.0).roundToInt().coerceIn(0, 999)
                } else null
                EspressoHeroCard(
                    kicker = "${strings.monthLabel(rec.monthId)} · ${strings.totalExpensesLabel}",
                    amountText = FinanceCalculator.formatTaka(m.totalExpenses, isBn),
                    isNegative = m.earnedThisMonth > 0.0 && m.totalExpenses > m.earnedThisMonth,
                    pillText = "${strings.remainingBalance}: ${FinanceCalculator.formatTaka(m.netSurplus, isBn)}",
                    runwayFraction = spentFrac,
                    runwayCaption = spentPct?.let { strings.spentOfIncomePct(it) }
                ) {
                    HeroChip(strings.monthlySalary, FinanceCalculator.formatTaka(m.earnedThisMonth, isBn))
                    HeroChip(strings.fixedTag, FinanceCalculator.formatTaka(m.fixedTotal, isBn))
                    HeroChip(strings.miscTag, FinanceCalculator.formatTaka(m.miscTotal, isBn))
                }
                Spacer(modifier = Modifier.height(2.dp))
                CompactActionButton(
                    text = "${strings.viewExpensesReport} ›",
                    icon = Icons.Rounded.Assessment,
                    onClick = onOpenExpensesReport,
                    containerColor = ext.glassInputBg,
                    contentColor = MaterialTheme.colorScheme.primary,
                    borderColor = ext.border.copy(alpha = 0.75f),
                    shape = RoundedCornerShape(12.dp),
                    visualHeight = 34.dp,
                    fillWidth = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("open_expenses_report_button")
                )
            }

            if (isWide) {
                item(key = "exp_forms_wide", contentType = "two_col_forms") {
                    AdaptiveTwoColumn(
                        first = {
                            MonthFixedExpensesCard(
                                rec = rec,
                                strings = strings,
                                onSave = { r, w, e, g, i, f, med, sh ->
                                    focusManager.clearFocus()
                                    onSaveFixedExpenses(rec.monthId, r, w, e, g, i, f, med, sh)
                                    onShowMessage(strings.savedMsg)
                                }
                            )
                        },
                        second = {
                            MiscExpenseSectionCard(
                                monthId = rec.monthId,
                                miscExpenses = m.miscExpenses,
                                strings = strings,
                                isBn = isBn,
                                onAddMisc = { lbl, amt ->
                                    focusManager.clearFocus()
                                    onAddMisc(rec.monthId, lbl, amt)
                                    onShowMessage(strings.savedMsg)
                                },
                                onUpdateMisc = { item ->
                                    focusManager.clearFocus()
                                    onUpdateMisc(item)
                                    onShowMessage(strings.savedMsg)
                                },
                                onDeleteMiscClick = { pendingDeleteMiscId = it },
                                onInvalidMisc = { onShowMessage(strings.enterItemAndAmount) }
                            )
                        }
                    )
                }
            } else {
                item(key = "exp_fixed", contentType = "fixed_form") {
                    MonthFixedExpensesCard(
                        rec = rec,
                        strings = strings,
                        onSave = { r, w, e, g, i, f, med, sh ->
                            focusManager.clearFocus()
                            onSaveFixedExpenses(rec.monthId, r, w, e, g, i, f, med, sh)
                            onShowMessage(strings.savedMsg)
                        }
                    )
                }

                item(key = "exp_misc", contentType = "misc_card") {
                    MiscExpenseSectionCard(
                        monthId = rec.monthId,
                        miscExpenses = m.miscExpenses,
                        strings = strings,
                        isBn = isBn,
                        onAddMisc = { lbl, amt ->
                            focusManager.clearFocus()
                            onAddMisc(rec.monthId, lbl, amt)
                            onShowMessage(strings.savedMsg)
                        },
                        onUpdateMisc = { item ->
                            focusManager.clearFocus()
                            onUpdateMisc(item)
                            onShowMessage(strings.savedMsg)
                        },
                        onDeleteMiscClick = { pendingDeleteMiscId = it },
                        onInvalidMisc = { onShowMessage(strings.enterItemAndAmount) }
                    )
                }
            }

            item(key = "exp_footer", contentType = "footer") {
                AppFooter(copyrightText = strings.copyrightNotice)
            }
        }
    }

    pendingDeleteMiscId?.let { miscId ->
        ConfirmActionDialog(
            message = strings.deleteExpenseConfirm,
            confirmLabel = strings.yes,
            cancelLabel = strings.cancel,
            onConfirm = {
                onDeleteMisc(miscId)
                onShowMessage(strings.deletedMsg)
            },
            onDismiss = { pendingDeleteMiscId = null }
        )
    }
}

@Composable
private fun MonthFixedExpensesCard(
    rec: MonthRecordEntity,
    strings: AppStrings,
    onSave: (Double, Double, Double, Double, Double, Double, Double, Double) -> Unit
) {
    var rent by remember(rec.monthId, rec.rentExpense) { mutableDoubleStateOf(rec.rentExpense) }
    var wife by remember(rec.monthId, rec.wifeExpense) { mutableDoubleStateOf(rec.wifeExpense) }
    var elec by remember(rec.monthId, rec.electricityExpense) { mutableDoubleStateOf(rec.electricityExpense) }
    var gas by remember(rec.monthId, rec.gasExpense) { mutableDoubleStateOf(rec.gasExpense) }
    var internet by remember(rec.monthId, rec.internetExpense) { mutableDoubleStateOf(rec.internetExpense) }
    var food by remember(rec.monthId, rec.foodExpense) { mutableDoubleStateOf(rec.foodExpense) }
    var medical by remember(rec.monthId, rec.medicalExpense) { mutableDoubleStateOf(rec.medicalExpense) }
    var shopping by remember(rec.monthId, rec.shoppingExpense) { mutableDoubleStateOf(rec.shoppingExpense) }

    WarmCard {
        CardSectionHeader(icon = Icons.Rounded.PushPin, title = strings.fixedExpenses)
        NumericInputRow(
            icon = Icons.Rounded.Home,
            label = strings.fixedExpenseName(FixedExpenseKey.RENT),
            value = rent,
            onValueChange = { rent = it },
            testTag = "fixed_rent"
        )
        NumericInputRow(
            icon = Icons.Rounded.Face,
            label = strings.fixedExpenseName(FixedExpenseKey.WIFE),
            value = wife,
            onValueChange = { wife = it },
            testTag = "fixed_wife"
        )
        NumericInputRow(
            icon = Icons.Rounded.Bolt,
            label = strings.fixedExpenseName(FixedExpenseKey.ELECTRICITY),
            value = elec,
            onValueChange = { elec = it },
            testTag = "fixed_electricity"
        )
        NumericInputRow(
            icon = Icons.Rounded.LocalFireDepartment,
            label = strings.fixedExpenseName(FixedExpenseKey.GAS),
            value = gas,
            onValueChange = { gas = it },
            testTag = "fixed_gas"
        )
        NumericInputRow(
            icon = Icons.Rounded.Wifi,
            label = strings.fixedExpenseName(FixedExpenseKey.INTERNET),
            value = internet,
            onValueChange = { internet = it },
            testTag = "fixed_internet"
        )
        NumericInputRow(
            icon = Icons.Rounded.Restaurant,
            label = strings.fixedExpenseName(FixedExpenseKey.FOOD),
            value = food,
            onValueChange = { food = it },
            testTag = "fixed_food"
        )
        NumericInputRow(
            icon = Icons.Rounded.LocalHospital,
            label = strings.fixedExpenseName(FixedExpenseKey.MEDICAL),
            value = medical,
            onValueChange = { medical = it },
            testTag = "fixed_medical"
        )
        NumericInputRow(
            icon = Icons.Rounded.ShoppingBag,
            label = strings.fixedExpenseName(FixedExpenseKey.SHOPPING),
            value = shopping,
            onValueChange = { shopping = it },
            testTag = "fixed_shopping"
        )
        Spacer(modifier = Modifier.height(6.dp))
        SilkGradientButton(
            text = strings.saveExpenses,
            icon = Icons.Rounded.Save,
            onClick = {
                onSave(rent, wife, elec, gas, internet, food, medical, shopping)
            },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("save_month_fixed_button")
        )
    }
}

@Composable
private fun MiscExpenseSectionCard(
    monthId: String,
    miscExpenses: List<MiscExpenseEntity>,
    strings: AppStrings,
    isBn: Boolean,
    onAddMisc: (String, Double) -> Unit,
    onUpdateMisc: (MiscExpenseEntity) -> Unit,
    onDeleteMiscClick: (Long) -> Unit,
    onInvalidMisc: () -> Unit
) {
    val ext = LocalFinanceColors.current
    var newLabel by remember(monthId) { mutableStateOf("") }
    var newAmountText by remember(monthId) { mutableStateOf("") }

    WarmCard(animateSize = true) {
        CardSectionHeader(icon = Icons.Rounded.Receipt, title = strings.miscellaneous)
        if (miscExpenses.isEmpty()) {
            Text(
                text = strings.noItemsYet,
                style = MaterialTheme.typography.bodySmall,
                color = ext.mutedText,
                modifier = Modifier.padding(bottom = 6.dp)
            )
        } else {
            miscExpenses.forEachIndexed { idx, misc ->
                MiscExpenseItemRow(
                    item = misc,
                    strings = strings,
                    isBn = isBn,
                    onUpdate = onUpdateMisc,
                    onDeleteClick = { onDeleteMiscClick(misc.id) },
                    onInvalid = onInvalidMisc
                )
                if (idx < miscExpenses.lastIndex) {
                    HorizontalDivider(color = ext.border.copy(alpha = 0.55f))
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
        }

        val addBoxShape = RoundedCornerShape(14.dp)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(addBoxShape)
                .background(softInnerGlassBrush(ext.isDark))
                .border(0.9.dp, softGlassRimBrush(ext.isDark), addBoxShape)
                .padding(9.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = strings.addExpenseItem,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                GlassTextField(
                    value = newLabel,
                    onValueChange = { newLabel = it },
                    placeholder = strings.item,
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    minHeight = 42.dp,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("add_misc_label_input")
                )
                GlassTextField(
                    value = newAmountText,
                    onValueChange = { newAmountText = FinanceCalculator.normalizeNumberInput(it) },
                    placeholder = strings.amount,
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    textStyle = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.End,
                    shape = RoundedCornerShape(12.dp),
                    minHeight = 42.dp,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    modifier = Modifier
                        .widthIn(min = 90.dp, max = 112.dp)
                        .testTag("add_misc_amount_input")
                )
            }
            SilkGradientButton(
                text = strings.saveItem,
                icon = Icons.Rounded.Add,
                onClick = {
                    val amt = FinanceCalculator.parseSafeDouble(newAmountText)
                    if (newLabel.isBlank() || amt <= 0.0) {
                        onInvalidMisc()
                    } else {
                        onAddMisc(newLabel.trim(), amt)
                        newLabel = ""
                        newAmountText = ""
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("add_misc_button")
            )
        }
    }
}

@Composable
private fun MiscExpenseItemRow(
    item: MiscExpenseEntity,
    strings: AppStrings,
    isBn: Boolean,
    onUpdate: (MiscExpenseEntity) -> Unit,
    onDeleteClick: () -> Unit,
    onInvalid: () -> Unit
) {
    val ext = LocalFinanceColors.current
    var isEditing by remember(item.id) { mutableStateOf(false) }
    var editLabel by remember(item.id, item.label, isEditing) { mutableStateOf(item.label) }
    var editAmtText by remember(item.id, item.amount, isEditing) {
        mutableStateOf(formatEditableNumber(item.amount))
    }

    if (isEditing) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                GlassTextField(
                    value = editLabel,
                    onValueChange = { editLabel = it },
                    placeholder = strings.item,
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    minHeight = 44.dp,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    modifier = Modifier.weight(1f)
                )
                GlassTextField(
                    value = editAmtText,
                    onValueChange = { editAmtText = FinanceCalculator.normalizeNumberInput(it) },
                    placeholder = "0",
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    textStyle = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.End,
                    shape = RoundedCornerShape(12.dp),
                    minHeight = 44.dp,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    modifier = Modifier.widthIn(min = 84.dp, max = 106.dp)
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                CompactActionButton(
                    text = strings.cancel,
                    icon = Icons.Rounded.Close,
                    onClick = { isEditing = false },
                    containerColor = ext.glassInputBg,
                    contentColor = ext.mutedText,
                    borderColor = ext.border.copy(alpha = 0.75f),
                    shape = RoundedCornerShape(999.dp),
                    visualHeight = 29.dp,
                    horizontalPadding = 10.dp
                )
                Spacer(modifier = Modifier.width(6.dp))
                CompactActionButton(
                    text = strings.save,
                    icon = Icons.Rounded.Check,
                    onClick = {
                        val amt = FinanceCalculator.parseSafeDouble(editAmtText)
                        if (editLabel.isBlank() || amt <= 0.0) {
                            onInvalid()
                        } else {
                            onUpdate(item.copy(label = editLabel.trim(), amount = amt))
                            isEditing = false
                        }
                    },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    shape = RoundedCornerShape(999.dp),
                    visualHeight = 29.dp,
                    horizontalPadding = 12.dp
                )
            }
        }
    } else {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = item.label.ifBlank { strings.item },
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = FinanceCalculator.formatTaka(item.amount, isBn),
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            IconButton(
                onClick = { isEditing = true },
                modifier = Modifier.size(48.dp)
            ) {
                Icon(
                    Icons.Rounded.Edit,
                    contentDescription = strings.edit,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
            }
            IconButton(
                onClick = onDeleteClick,
                modifier = Modifier.size(48.dp)
            ) {
                Icon(
                    Icons.Rounded.Delete,
                    contentDescription = strings.deleteExpenseConfirm,
                    tint = ext.negative,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}
