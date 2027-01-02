package com.example.ui.components

import com.example.ui.icons.AppIcons
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.data.local.entity.UserConfigEntity
import com.example.domain.FinanceCalculator
import com.example.domain.model.LoanTotals
import com.example.ui.strings.AppStrings
import com.example.ui.theme.LocalFinanceColors

@Composable
fun SalarySetupDialog(
    config: UserConfigEntity,
    strings: AppStrings,
    onSave: (UserConfigEntity) -> Unit,
    onDismiss: () -> Unit
) {
    val ext = LocalFinanceColors.current
    var draft by remember(config) { mutableStateOf(config) }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(26.dp),
        containerColor = ext.glassDialogBg,
        tonalElevation = 0.dp,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(AppIcons.Work, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.width(8.dp))
                Text(strings.salarySetup)
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                NumericInputRow(
                    icon = AppIcons.Work,
                    label = strings.basicSalary,
                    value = draft.basicSalary,
                    onValueChange = { draft = draft.copy(basicSalary = it) },
                    testTag = "dialog_basic_salary_input"
                )
                NumericInputRow(
                    icon = Icons.Rounded.Home,
                    label = strings.houseAllowance,
                    value = draft.houseAllowance,
                    onValueChange = { draft = draft.copy(houseAllowance = it) }
                )
                NumericInputRow(
                    icon = AppIcons.LocalHospital,
                    label = strings.medAllowance,
                    value = draft.medicalAllowance,
                    onValueChange = { draft = draft.copy(medicalAllowance = it) }
                )
                NumericInputRow(
                    icon = AppIcons.DirectionsBus,
                    label = strings.travelAllowance,
                    value = draft.travelAllowance,
                    onValueChange = { draft = draft.copy(travelAllowance = it) }
                )
                NumericInputRow(
                    icon = AppIcons.Fastfood,
                    label = strings.foodAllowance,
                    value = draft.foodAllowance,
                    onValueChange = { draft = draft.copy(foodAllowance = it) }
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(draft) },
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
fun OtSetupDialog(
    config: UserConfigEntity,
    strings: AppStrings,
    onSave: (UserConfigEntity) -> Unit,
    onOpenOtPage: () -> Unit,
    onDismiss: () -> Unit
) {
    val ext = LocalFinanceColors.current
    var draft by remember(config) { mutableStateOf(config) }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(26.dp),
        containerColor = ext.glassDialogBg,
        tonalElevation = 0.dp,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(AppIcons.Schedule, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.width(8.dp))
                Text(strings.otSetup)
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                NumericInputRow(
                    icon = AppIcons.Schedule,
                    label = strings.otRatePerHour,
                    value = draft.otRate,
                    onValueChange = { draft = draft.copy(otRate = it) },
                    testTag = "dialog_ot_rate_input"
                )
                NumericInputRow(
                    icon = AppIcons.Restaurant,
                    label = strings.defaultTiffinBill,
                    value = draft.defaultTiffinBill,
                    onValueChange = { draft = draft.copy(defaultTiffinBill = it) }
                )
                NumericInputRow(
                    icon = AppIcons.Schedule,
                    label = strings.tiffinAfterLabel,
                    value = draft.tiffinAfterHours,
                    onValueChange = { draft = draft.copy(tiffinAfterHours = it) }
                )
                NumericInputRow(
                    icon = AppIcons.Nightlight,
                    label = strings.defaultNightBill,
                    value = draft.defaultNightBill,
                    onValueChange = { draft = draft.copy(defaultNightBill = it) }
                )
                TimePickerFieldRow(
                    icon = AppIcons.Schedule,
                    label = strings.dutyStartTime,
                    timeValue = draft.dutyStartTime,
                    onTimeSelected = { draft = draft.copy(dutyStartTime = it) }
                )
                TimePickerFieldRow(
                    icon = AppIcons.Schedule,
                    label = strings.dutyEndTime,
                    subtitle = strings.otStartsAfter,
                    timeValue = draft.dutyEndTime,
                    onTimeSelected = { draft = draft.copy(dutyEndTime = it) }
                )
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedButton(
                    onClick = onOpenOtPage,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(AppIcons.Schedule, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(strings.openOtPage)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(draft) },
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
fun LoanSetupDialog(
    loanTotals: LoanTotals,
    strings: AppStrings,
    onOpenLoansPage: () -> Unit,
    onDismiss: () -> Unit
) {
    val ext = LocalFinanceColors.current
    val isBn = strings.isBengali

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(26.dp),
        containerColor = ext.glassDialogBg,
        tonalElevation = 0.dp,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(AppIcons.Handshake, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.width(8.dp))
                Text(strings.loanSetup)
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    MiniStatBox(
                        label = strings.youOwe,
                        value = FinanceCalculator.formatTaka(loanTotals.youOwe, isBn),
                        valueColor = ext.negative,
                        modifier = Modifier.weight(1f)
                    )
                    MiniStatBox(
                        label = strings.youWillGet,
                        value = FinanceCalculator.formatTaka(loanTotals.youWillGet, isBn),
                        valueColor = ext.positive,
                        modifier = Modifier.weight(1f)
                    )
                }
                Text(
                    text = strings.loansSeparateNote,
                    style = MaterialTheme.typography.bodySmall,
                    color = ext.mutedText
                )
                OutlinedButton(
                    onClick = onOpenLoansPage,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(AppIcons.Handshake, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(strings.openLoansPage)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ),
                shape = RoundedCornerShape(999.dp)
            ) {
                Text(strings.done)
            }
        }
    )
}
