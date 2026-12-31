package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Assessment
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Event
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Handshake
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.entity.LoanEntity
import com.example.data.local.entity.LoanPaymentEntity
import com.example.domain.FinanceCalculator
import com.example.domain.model.EditLoanRequest
import com.example.domain.model.FinanceDashboardState
import com.example.domain.model.LoanComputed
import com.example.ui.components.AppFooter
import com.example.ui.components.AutoFitAmountText
import com.example.ui.components.CardSectionHeader
import com.example.ui.components.ConfirmActionDialog
import com.example.ui.components.DatePickerFieldRow
import com.example.ui.components.EspressoHeroCard
import com.example.ui.components.GlassTextField
import com.example.ui.components.HeroChip
import com.example.ui.components.LoanPaymentDialog
import com.example.ui.components.LoanPaymentHistoryDropdown
import com.example.ui.components.NumericInputRow
import com.example.ui.components.SilkGradientButton
import com.example.ui.components.WarmCard
import com.example.ui.components.softGlassRimBrush
import com.example.ui.components.softInnerGlassBrush
import com.example.ui.components.softRoundedShadow
import com.example.ui.strings.AppStrings
import com.example.ui.theme.BurgundyDeep
import com.example.ui.theme.ChampagnePeach
import com.example.ui.theme.LocalFinanceColors
import com.example.ui.theme.telemetryMonoStyle
import kotlinx.coroutines.launch

@Composable
fun LoansScreen(
    state: FinanceDashboardState,
    editingRequest: EditLoanRequest?,
    strings: AppStrings,
    onSaveLoan: (LoanEntity) -> Unit,
    onAddLoanPayment: (Long, Double, String, String) -> Unit,
    onUpdateLoanPayment: (LoanPaymentEntity) -> Unit,
    onDeleteLoanPayment: (Long) -> Unit,
    onClearEditing: () -> Unit,
    onOpenLoansReport: () -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = LocalFinanceColors.current
    val isBn = strings.isBengali
    val totals = state.loanTotals
    val focusManager = LocalFocusManager.current
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()

    var editingId by remember { mutableStateOf<Long?>(null) }
    var direction by remember { mutableStateOf("TOOK") }
    var personName by remember { mutableStateOf("") }
    var amount by remember { mutableDoubleStateOf(0.0) }
    var loanDate by remember { mutableStateOf(FinanceCalculator.currentDateString()) }
    var dueDate by remember { mutableStateOf("") }
    var installment by remember { mutableDoubleStateOf(0.0) }
    var loanNote by remember { mutableStateOf("") }

    var activeFilter by remember { mutableStateOf("ALL") }
    var paymentDialogLoan by remember { mutableStateOf<LoanComputed?>(null) }
    var editingPaymentTarget by remember { mutableStateOf<Pair<LoanComputed, LoanPaymentEntity>?>(null) }
    var confirmClearLoan by remember { mutableStateOf<LoanComputed?>(null) }
    var pendingDeletePaymentId by remember { mutableStateOf<Long?>(null) }
    var settledSectionExpanded by remember { mutableStateOf(false) }
    val expandedPaymentLoanIds = remember { mutableStateMapOf<Long, Boolean>() }

    fun populateFormForEdit(editingLoan: LoanEntity) {
        editingId = editingLoan.id
        direction = editingLoan.direction
        personName = editingLoan.personName
        amount = editingLoan.amount
        loanDate = editingLoan.date
        dueDate = editingLoan.dueDate.orEmpty()
        installment = editingLoan.monthlyInstallment
        loanNote = editingLoan.note
    }

    LaunchedEffect(editingRequest) {
        val editingLoan = editingRequest?.loan
        if (editingLoan != null) {
            populateFormForEdit(editingLoan)
        }
    }

    fun resetForm() {
        focusManager.clearFocus()
        editingId = null
        personName = ""
        amount = 0.0
        loanDate = FinanceCalculator.currentDateString()
        dueDate = ""
        installment = 0.0
        loanNote = ""
        onClearEditing()
    }

    val openLoans = remember(state.loans) {
        state.loans.filter { !it.isSettled }
            .sortedWith(
                compareByDescending<LoanComputed> { it.isOverdue }
                    .thenBy { it.daysUntilDue ?: Int.MAX_VALUE }
                    .thenByDescending { it.data.loan.date }
            )
    }
    val settledLoans = remember(state.loans) {
        state.loans.filter { it.isSettled }
            .sortedByDescending { it.data.loan.date }
    }
    val hasTookOpen = remember(openLoans) { openLoans.any { it.data.loan.direction == "TOOK" } }
    val hasGaveOpen = remember(openLoans) { openLoans.any { it.data.loan.direction == "GAVE" } }
    val effectiveFilter = remember(activeFilter, hasTookOpen, hasGaveOpen) {
        if (hasTookOpen && hasGaveOpen) activeFilter else "ALL"
    }
    val visibleOpenLoans = remember(openLoans, effectiveFilter) {
        when (effectiveFilter) {
            "TOOK" -> openLoans.filter { it.data.loan.direction == "TOOK" }
            "GAVE" -> openLoans.filter { it.data.loan.direction == "GAVE" }
            else -> openLoans
        }
    }

    val formScrollIndex = if (settledLoans.isNotEmpty()) 3 else 2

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
            item(key = "loans_hero", contentType = "hero") {
                val pill = when {
                    totals.openCount == 0 -> strings.allClear
                    totals.netPosition > 0 -> strings.youWillGetMore
                    totals.netPosition < 0 -> strings.youOweMore
                    else -> strings.even
                }
                EspressoHeroCard(
                    kicker = strings.loanAccount,
                    amountText = FinanceCalculator.formatTaka(totals.netPosition, isBn),
                    isNegative = totals.netPosition < 0,
                    pillText = pill
                ) {
                    HeroChip(strings.youOwe, FinanceCalculator.formatTaka(totals.youOwe, isBn))
                    HeroChip(strings.youWillGet, FinanceCalculator.formatTaka(totals.youWillGet, isBn))
                    HeroChip(
                        strings.openLoans,
                        if (isBn) FinanceCalculator.toBanglaDigits(totals.openCount.toString()) else totals.openCount.toString()
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                val countStr = if (isBn) FinanceCalculator.toBanglaDigits(state.loans.size.toString()) else state.loans.size.toString()
                OutlinedButton(
                    onClick = onOpenLoansReport,
                    shape = RoundedCornerShape(13.dp),
                    border = BorderStroke(1.dp, softGlassRimBrush(ext.isDark)),
                    colors = ButtonDefaults.outlinedButtonColors(containerColor = ext.glassInputBg),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .softRoundedShadow(13.dp, ext.glassShadowSpot, 3.dp, if (ext.isDark) 0.20f else 0.06f, 1.5.dp)
                        .testTag("open_loans_report_button")
                ) {
                    Icon(Icons.Rounded.Assessment, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("${strings.viewLoansReport} ($countStr) ›", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                }
            }

            item(key = "loans_active_list", contentType = "active_loans") {
                WarmCard(modifier = Modifier.testTag("active_loans_card")) {
                    CardSectionHeader(
                        icon = Icons.Rounded.Handshake,
                        title = strings.activeLoansTitle,
                        trailing = {
                            if (openLoans.isNotEmpty()) {
                                val openStr = if (isBn) FinanceCalculator.toBanglaDigits(openLoans.size.toString()) else openLoans.size.toString()
                                LoanAlertPill(
                                    text = openStr,
                                    bg = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
                                    fg = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    )

                    if (openLoans.isEmpty()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                tint = ext.positive,
                                modifier = Modifier.size(22.dp)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = strings.noOpenLoansTitle,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = strings.noOpenLoansDesc,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ext.mutedText
                                )
                            }
                        }
                    } else {
                        if (hasTookOpen && hasGaveOpen) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.padding(bottom = 2.dp)
                            ) {
                                FilterChip(
                                    selected = effectiveFilter == "ALL",
                                    onClick = { activeFilter = "ALL" },
                                    label = { Text(strings.showAll) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                                    ),
                                    modifier = Modifier.testTag("active_loans_filter_all")
                                )
                                FilterChip(
                                    selected = effectiveFilter == "TOOK",
                                    onClick = { activeFilter = "TOOK" },
                                    label = { Text(strings.youOweBadge) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = ext.negative,
                                        selectedLabelColor = Color.White
                                    ),
                                    modifier = Modifier.testTag("active_loans_filter_took")
                                )
                                FilterChip(
                                    selected = effectiveFilter == "GAVE",
                                    onClick = { activeFilter = "GAVE" },
                                    label = { Text(strings.owesYouBadge) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = ext.positive,
                                        selectedLabelColor = Color.White
                                    ),
                                    modifier = Modifier.testTag("active_loans_filter_gave")
                                )
                            }
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            visibleOpenLoans.forEach { item ->
                                val lid = item.data.loan.id
                                LoanCardItem(
                                    item = item,
                                    strings = strings,
                                    paymentsExpanded = expandedPaymentLoanIds[lid] == true,
                                    onTogglePayments = {
                                        expandedPaymentLoanIds[lid] = !(expandedPaymentLoanIds[lid] ?: false)
                                    },
                                    onRepayOrReceive = { paymentDialogLoan = item },
                                    onQuickClear = { confirmClearLoan = item },
                                    onEditPayment = { payment -> editingPaymentTarget = item to payment },
                                    onDeletePayment = { pid -> pendingDeletePaymentId = pid },
                                    onEdit = {
                                        populateFormForEdit(item.data.loan)
                                        scope.launch { listState.animateScrollToItem(formScrollIndex) }
                                    }
                                )
                            }
                        }
                    }
                }
            }

            if (settledLoans.isNotEmpty()) {
                item(key = "loans_settled_drawer", contentType = "settled_loans") {
                    WarmCard(animateSize = true, modifier = Modifier.testTag("settled_loans_card")) {
                        val settledCountStr = if (isBn) FinanceCalculator.toBanglaDigits(settledLoans.size.toString()) else settledLoans.size.toString()
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { settledSectionExpanded = !settledSectionExpanded }
                                .padding(vertical = 4.dp)
                                .testTag("settled_loans_toggle"),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                tint = ext.positive,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "${strings.settledLoansTitle} ($settledCountStr)",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = if (settledSectionExpanded) strings.hidePaymentsHint else strings.showPaymentsHint,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = ext.positive
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(
                                imageVector = if (settledSectionExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                                contentDescription = if (settledSectionExpanded) strings.hidePaymentsHint else strings.showPaymentsHint,
                                tint = ext.positive
                            )
                        }

                        AnimatedVisibility(
                            visible = settledSectionExpanded,
                            enter = expandVertically(),
                            exit = shrinkVertically()
                        ) {
                            Column(
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.padding(top = 6.dp)
                            ) {
                                settledLoans.forEach { item ->
                                    val lid = item.data.loan.id
                                    LoanCardItem(
                                        item = item,
                                        strings = strings,
                                        paymentsExpanded = expandedPaymentLoanIds[lid] == true,
                                        onTogglePayments = {
                                            expandedPaymentLoanIds[lid] = !(expandedPaymentLoanIds[lid] ?: false)
                                        },
                                        onRepayOrReceive = { paymentDialogLoan = item },
                                        onQuickClear = { confirmClearLoan = item },
                                        onEditPayment = { payment -> editingPaymentTarget = item to payment },
                                        onDeletePayment = { pid -> pendingDeletePaymentId = pid },
                                        onEdit = {
                                            populateFormForEdit(item.data.loan)
                                            scope.launch { listState.animateScrollToItem(formScrollIndex) }
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            item(key = "loans_form", contentType = "form") {
                WarmCard {
                    CardSectionHeader(
                        icon = if (editingId == null) Icons.Rounded.Add else Icons.Rounded.Edit,
                        title = if (editingId == null) strings.addLoan else strings.editLoan
                    )
                    Text(
                        text = strings.loanEntryGuide,
                        style = MaterialTheme.typography.bodySmall,
                        color = ext.mutedText,
                        modifier = Modifier.padding(bottom = 4.dp)
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = direction == "TOOK",
                            onClick = {
                                focusManager.clearFocus()
                                direction = "TOOK"
                            },
                            label = { Text(strings.iTookLoan) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                            )
                        )
                        FilterChip(
                            selected = direction == "GAVE",
                            onClick = {
                                focusManager.clearFocus()
                                direction = "GAVE"
                            },
                            label = { Text(strings.iGaveLoan) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                            )
                        )
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    GlassTextField(
                        value = personName,
                        onValueChange = { personName = it },
                        placeholder = strings.personName,
                        leadingIcon = Icons.Rounded.Person,
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("loan_person_input")
                    )
                    NumericInputRow(
                        icon = Icons.Rounded.Payments,
                        label = strings.amount,
                        value = amount,
                        onValueChange = { amount = it },
                        testTag = "loan_amount_input"
                    )
                    DatePickerFieldRow(
                        icon = Icons.Rounded.CalendarMonth,
                        label = strings.date,
                        dateValue = loanDate,
                        displayText = strings.formatShortDate(loanDate),
                        onDateSelected = { loanDate = it }
                    )
                    DatePickerFieldRow(
                        icon = Icons.Rounded.Event,
                        label = strings.dueDateOptional,
                        dateValue = dueDate,
                        displayText = if (dueDate.isEmpty()) "—" else strings.formatShortDate(dueDate),
                        onDateSelected = { dueDate = it },
                        clearable = true,
                        onClear = { dueDate = "" }
                    )
                    NumericInputRow(
                        icon = Icons.Rounded.Schedule,
                        label = strings.instalmentOptional,
                        value = installment,
                        onValueChange = { installment = it }
                    )
                    GlassTextField(
                        value = loanNote,
                        onValueChange = { loanNote = it },
                        placeholder = strings.noteOptional,
                        leadingIcon = Icons.Rounded.Description,
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        SilkGradientButton(
                            text = if (editingId == null) strings.saveLoan else strings.saveChanges,
                            onClick = {
                                focusManager.clearFocus()
                                val p = personName.trim()
                                if (p.isEmpty() || amount <= 0.0) {
                                    onShowMessage(strings.enterPersonAmount)
                                    return@SilkGradientButton
                                }
                                onSaveLoan(
                                    LoanEntity(
                                        id = editingId ?: 0L,
                                        direction = direction,
                                        personName = p,
                                        amount = amount,
                                        date = loanDate,
                                        dueDate = dueDate.ifEmpty { null },
                                        monthlyInstallment = installment,
                                        note = loanNote.trim()
                                    )
                                )
                                onShowMessage(strings.loanSavedMsg)
                                resetForm()
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("save_loan_button")
                        )
                        if (editingId != null) {
                            OutlinedButton(
                                onClick = { resetForm() },
                                shape = RoundedCornerShape(999.dp),
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                            ) {
                                Text(strings.cancel)
                            }
                        }
                    }
                }
            }

            item(key = "loans_footer", contentType = "footer") {
                AppFooter(copyrightText = strings.copyrightNotice)
            }
        }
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
private fun LoanCardItem(
    item: LoanComputed,
    strings: AppStrings,
    paymentsExpanded: Boolean,
    onTogglePayments: () -> Unit,
    onRepayOrReceive: () -> Unit,
    onQuickClear: () -> Unit,
    onEditPayment: (LoanPaymentEntity) -> Unit,
    onDeletePayment: (Long) -> Unit,
    onEdit: () -> Unit
) {
    val ext = LocalFinanceColors.current
    val isBn = strings.isBengali
    val loan = item.data.loan
    val isBorrowed = loan.direction == "TOOK"
    val accent = when {
        item.isSettled -> ext.positive
        isBorrowed -> ext.negative
        else -> ext.positive
    }
    val accentContainer = when {
        item.isSettled -> ext.positiveContainer
        isBorrowed -> ext.negativeContainer
        else -> ext.positiveContainer
    }
    val cardShape = RoundedCornerShape(16.dp)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .softRoundedShadow(16.dp, ext.glassShadowSpot, 4.dp, if (ext.isDark) 0.22f else 0.06f, 2.dp)
            .clip(cardShape)
            .background(softInnerGlassBrush(ext.isDark))
            .border(0.9.dp, softGlassRimBrush(ext.isDark), cardShape)
            .padding(start = 11.dp, end = 5.dp, top = 8.dp, bottom = 8.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = loan.personName,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    LoanAlertPill(
                        text = if (isBorrowed) strings.youOweBadge else strings.owesYouBadge,
                        bg = accentContainer,
                        fg = accent
                    )
                    if (item.isSettled) {
                        LoanAlertPill(
                            text = "✓ ${strings.settled}",
                            bg = ext.positiveContainer,
                            fg = ext.positive
                        )
                    } else {
                        val dDays = item.daysUntilDue
                        if (dDays != null && dDays <= 7) {
                            LoanAlertPill(
                                text = strings.dueInDaysLabel(dDays),
                                bg = if (dDays < 0) ext.negativeContainer else ChampagnePeach.copy(alpha = 0.72f),
                                fg = if (dDays < 0) ext.negative else BurgundyDeep
                            )
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.width(6.dp))
            Column(horizontalAlignment = Alignment.End) {
                AutoFitAmountText(
                    text = if (item.isSettled) FinanceCalculator.formatTaka(loan.amount, isBn) else FinanceCalculator.formatTaka(item.remainingAmount, isBn),
                    style = telemetryMonoStyle(isBn, 14f).copy(fontWeight = FontWeight.Bold),
                    color = accent,
                    minFontSize = 11.sp
                )
                Text(
                    text = "${strings.paid} ${FinanceCalculator.formatTaka(item.paidAmount, isBn)} / ${FinanceCalculator.formatTaka(loan.amount, isBn)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = ext.mutedText,
                    maxLines = 1
                )
            }
            IconButton(
                onClick = onEdit,
                modifier = Modifier.testTag("loan_edit_button_${loan.id}")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Edit,
                    contentDescription = strings.edit,
                    tint = ext.mutedText,
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(end = 6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            LinearProgressIndicator(
                progress = { item.progressFraction },
                color = accent,
                trackColor = ext.border.copy(alpha = 0.55f),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(5.dp)
                    .clip(RoundedCornerShape(999.dp))
            )

            val datePrefix = if (isBorrowed) strings.takenOnLabel else strings.lentOnLabel
            val metaParts = buildList {
                add("$datePrefix ${strings.formatShortDate(loan.date)}")
                loan.dueDate?.takeIf { it.isNotBlank() }?.let {
                    add("${strings.due} ${strings.formatShortDate(it)}")
                }
                if (loan.note.isNotBlank()) add(loan.note)
            }
            Text(
                text = metaParts.joinToString(" · "),
                style = MaterialTheme.typography.labelSmall,
                color = ext.mutedText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            if (item.data.payments.isNotEmpty()) {
                LoanPaymentHistoryDropdown(
                    loanId = loan.id,
                    payments = item.data.payments,
                    isBorrowed = isBorrowed,
                    isSettled = item.isSettled,
                    accent = accent,
                    expanded = paymentsExpanded,
                    strings = strings,
                    onToggleExpanded = onTogglePayments,
                    onAddPayment = if (!item.isSettled) onRepayOrReceive else null,
                    onEditPayment = onEditPayment,
                    onDeletePayment = onDeletePayment
                )
            }

            if (!item.isSettled) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = onRepayOrReceive,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isBorrowed) MaterialTheme.colorScheme.primary else ext.positive,
                            contentColor = Color.White
                        ),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("loan_repay_button_${loan.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Payments,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isBorrowed) strings.repayAction else strings.gotPaidAction,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    OutlinedButton(
                        onClick = onQuickClear,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(0.9.dp, accent.copy(alpha = 0.45f)),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("loan_clear_button_${loan.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            tint = accent,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isBorrowed) strings.markRepaidAction else strings.markClearedAction,
                            color = accent,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LoanAlertPill(text: String, bg: Color, fg: Color) {
    val ext = LocalFinanceColors.current
    Surface(
        color = bg,
        shape = RoundedCornerShape(999.dp),
        border = BorderStroke(0.6.dp, softGlassRimBrush(ext.isDark))
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = fg,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
        )
    }
}
