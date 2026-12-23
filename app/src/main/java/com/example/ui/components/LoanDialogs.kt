package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Payments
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
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.entity.LoanPaymentEntity
import com.example.domain.FinanceCalculator
import com.example.domain.model.LoanComputed
import com.example.ui.strings.AppStrings
import com.example.ui.theme.LocalFinanceColors

@Composable
fun LoanPaymentDialog(
    loan: LoanComputed,
    strings: AppStrings,
    editingPayment: LoanPaymentEntity? = null,
    onSave: (Double, String, String) -> Unit,
    onInvalid: () -> Unit,
    onDismiss: () -> Unit
) {
    val ext = LocalFinanceColors.current
    val isBn = strings.isBengali
    val isBorrowed = loan.data.loan.direction == "TOOK"
    val maxAllowed = if (editingPayment != null) {
        (loan.remainingAmount + editingPayment.amount).coerceAtLeast(0.0)
    } else {
        loan.remainingAmount
    }
    var payAmt by remember(loan.data.loan.id, editingPayment?.id) {
        mutableDoubleStateOf(editingPayment?.amount ?: 0.0)
    }
    var payDate by remember(loan.data.loan.id, editingPayment?.id) {
        mutableStateOf(editingPayment?.date ?: FinanceCalculator.currentDateString())
    }
    var payNote by remember(loan.data.loan.id, editingPayment?.id) {
        mutableStateOf(editingPayment?.note ?: "")
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(26.dp),
        containerColor = ext.glassDialogBg,
        tonalElevation = 0.dp,
        title = {
            Text(
                text = when {
                    editingPayment != null -> strings.editPaymentTitle
                    isBorrowed -> strings.repayLoanTitle
                    else -> strings.recordReceivedTitle
                },
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "${loan.data.loan.personName} · ${strings.remaining} ${FinanceCalculator.formatTaka(maxAllowed, isBn)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = ext.mutedText
                )
                NumericInputRow(
                    icon = Icons.Rounded.Payments,
                    label = strings.amount,
                    value = payAmt,
                    onValueChange = { payAmt = it },
                    testTag = "loan_payment_amount_input"
                )
                DatePickerFieldRow(
                    icon = Icons.Rounded.CalendarMonth,
                    label = strings.date,
                    dateValue = payDate,
                    displayText = strings.formatShortDate(payDate),
                    onDateSelected = { payDate = it }
                )
                GlassTextField(
                    value = payNote,
                    onValueChange = { payNote = it },
                    placeholder = strings.paymentNoteHint,
                    leadingIcon = Icons.Rounded.Description,
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("loan_payment_note_input")
                )
                if (maxAllowed > 0.0) {
                    OutlinedButton(
                        onClick = { payAmt = maxAllowed },
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(0.9.dp, (if (isBorrowed) MaterialTheme.colorScheme.primary else ext.positive).copy(alpha = 0.45f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("loan_payment_full_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            tint = if (isBorrowed) MaterialTheme.colorScheme.primary else ext.positive,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "${strings.fillFullRemaining} (${FinanceCalculator.formatTaka(maxAllowed, isBn)})",
                            color = if (isBorrowed) MaterialTheme.colorScheme.primary else ext.positive,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (payAmt <= 0.0) onInvalid() else onSave(payAmt, payDate, payNote.trim())
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ),
                shape = RoundedCornerShape(999.dp),
                modifier = Modifier.testTag("loan_payment_save_button")
            ) {
                Text(
                    text = when {
                        editingPayment != null -> strings.updatePayment
                        isBorrowed -> strings.saveRepayment
                        else -> strings.saveReceived
                    }
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(strings.cancel) }
        }
    )
}
