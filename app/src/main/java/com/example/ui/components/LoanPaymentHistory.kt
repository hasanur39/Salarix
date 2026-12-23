package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.History
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.entity.LoanPaymentEntity
import com.example.domain.FinanceCalculator
import com.example.ui.strings.AppStrings
import com.example.ui.theme.LocalFinanceColors
import com.example.ui.theme.telemetryMonoStyle

@Composable
fun LoanPaymentHistoryDropdown(
    loanId: Long,
    payments: List<LoanPaymentEntity>,
    isBorrowed: Boolean,
    isSettled: Boolean,
    accent: Color,
    expanded: Boolean,
    strings: AppStrings,
    onToggleExpanded: () -> Unit,
    onAddPayment: (() -> Unit)? = null,
    onEditPayment: (LoanPaymentEntity) -> Unit,
    onDeletePayment: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = LocalFinanceColors.current
    val isBn = strings.isBengali
    val sortedPayments = remember(payments) {
        payments.sortedWith(compareByDescending<LoanPaymentEntity> { it.date }.thenByDescending { it.id })
    }
    if (sortedPayments.isEmpty()) return

    val containerShape = RoundedCornerShape(12.dp)
    val countLabel = strings.paymentCountLabel(sortedPayments.size, isBorrowed)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(containerShape)
            .background(MaterialTheme.colorScheme.surface.copy(alpha = if (ext.isDark) 0.35f else 0.55f))
            .border(BorderStroke(0.75.dp, ext.border.copy(alpha = 0.55f)), containerShape)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .clickable(onClick = onToggleExpanded)
                .padding(horizontal = 10.dp, vertical = 8.dp)
                .testTag("loan_payments_toggle_$loanId"),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Rounded.History,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = countLabel,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = if (expanded) strings.hidePaymentsHint else strings.showPaymentsHint,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = accent
            )
            Spacer(modifier = Modifier.width(4.dp))
            Icon(
                imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                contentDescription = if (expanded) strings.hidePaymentsHint else strings.showPaymentsHint,
                tint = accent,
                modifier = Modifier.size(18.dp)
            )
        }

        AnimatedVisibility(
            visible = expanded,
            enter = expandVertically(),
            exit = shrinkVertically()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 4.dp)
            ) {
                HorizontalDivider(color = ext.border.copy(alpha = 0.45f))
                sortedPayments.forEachIndexed { idx, payment ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 10.dp, end = 2.dp, top = 2.dp, bottom = 2.dp)
                            .testTag("loan_payment_row_${payment.id}"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = strings.formatShortDate(payment.date),
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            if (payment.note.isNotBlank()) {
                                Text(
                                    text = payment.note,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ext.mutedText,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        Surface(
                            color = accent.copy(alpha = 0.12f),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = FinanceCalculator.formatTaka(payment.amount, isBn),
                                style = telemetryMonoStyle(isBn, 12f).copy(fontWeight = FontWeight.Bold),
                                color = accent,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                        IconButton(
                            onClick = { onEditPayment(payment) },
                            modifier = Modifier.testTag("loan_payment_edit_${payment.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Edit,
                                contentDescription = strings.editPaymentTitle,
                                tint = ext.mutedText,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        IconButton(
                            onClick = { onDeletePayment(payment.id) },
                            modifier = Modifier.testTag("loan_payment_delete_${payment.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Delete,
                                contentDescription = strings.deletePaymentConfirm,
                                tint = ext.negative,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                    if (idx < sortedPayments.lastIndex) {
                        HorizontalDivider(
                            color = ext.border.copy(alpha = 0.30f),
                            modifier = Modifier.padding(horizontal = 10.dp)
                        )
                    }
                }
                if (!isSettled && onAddPayment != null) {
                    HorizontalDivider(color = ext.border.copy(alpha = 0.35f))
                    TextButton(
                        onClick = onAddPayment,
                        modifier = Modifier
                            .align(Alignment.End)
                            .padding(horizontal = 6.dp)
                            .testTag("loan_payments_add_more_$loanId")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                            tint = accent
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (isBorrowed) strings.repayAction else strings.gotPaidAction,
                            color = accent,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }
}
