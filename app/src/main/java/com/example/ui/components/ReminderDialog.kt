package com.example.ui.components

import android.Manifest
import android.app.TimePickerDialog
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.data.notifications.ReminderScheduler
import com.example.data.notifications.ReminderSettings
import com.example.domain.FinanceCalculator
import com.example.ui.strings.AppStrings
import com.example.ui.theme.LocalFinanceColors
import java.util.Locale

@Composable
fun ReminderSettingsDialog(
    initialSettings: ReminderSettings,
    strings: AppStrings,
    onSave: (ReminderSettings) -> Unit,
    onTestSent: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val ext = LocalFinanceColors.current
    var draft by remember(initialSettings) {
        mutableStateOf(initialSettings.copy(isBengali = strings.isBengali))
    }
    var hasPermission by remember {
        mutableStateOf(ReminderScheduler.hasNotificationPermission(context))
    }
    var sendTestAfterGrant by remember { mutableStateOf(false) }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner, context) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                hasPermission = ReminderScheduler.hasNotificationPermission(context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasPermission = granted || ReminderScheduler.hasNotificationPermission(context)
        if (hasPermission && sendTestAfterGrant) {
            sendTestAfterGrant = false
            val ok = ReminderScheduler.showTestNotification(context, strings.isBengali)
            if (ok) onTestSent(strings.reminderTestSentMsg)
        } else {
            sendTestAfterGrant = false
            if (!hasPermission) {
                onTestSent(strings.remindersPermissionDeniedMsg)
            }
        }
    }

    fun requestNotificationPermission(sendTest: Boolean = false) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            sendTestAfterGrant = sendTest
            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    fun openAppNotificationSettings(ctx: Context) {
        try {
            val intent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                    putExtra(Settings.EXTRA_APP_PACKAGE, ctx.packageName)
                }
            } else {
                Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                    data = Uri.fromParts("package", ctx.packageName, null)
                }
            }
            ctx.startActivity(intent)
        } catch (_: Exception) {
            onTestSent(strings.remindersPermissionDeniedMsg)
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(26.dp),
        containerColor = ext.glassDialogBg,
        tonalElevation = 0.dp,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.NotificationsActive,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Column {
                    Text(
                        text = strings.remindersTitle,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = strings.remindersSubtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = ext.mutedText
                    )
                }
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Offline badge
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = ext.positive.copy(alpha = if (ext.isDark) 0.16f else 0.10f),
                    border = BorderStroke(0.8.dp, ext.positive.copy(alpha = 0.35f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CloudOff,
                            contentDescription = null,
                            tint = ext.positive,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = strings.remindersOfflineBadge,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = ext.positive,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                // Runtime permission banner on Android 13+
                if (!hasPermission) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = ext.negative.copy(alpha = if (ext.isDark) 0.16f else 0.08f),
                        border = BorderStroke(0.9.dp, ext.negative.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.NotificationsOff,
                                    contentDescription = null,
                                    tint = ext.negative,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = strings.remindersPermissionNeeded,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Button(
                                    onClick = { requestNotificationPermission(sendTest = false) },
                                    shape = RoundedCornerShape(999.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MaterialTheme.colorScheme.primary,
                                        contentColor = MaterialTheme.colorScheme.onPrimary
                                    ),
                                    modifier = Modifier.testTag("reminder_allow_permission_btn")
                                ) {
                                    Text(strings.remindersAllowBtn, fontSize = 12.sp)
                                }
                                TextButton(
                                    onClick = { openAppNotificationSettings(context) },
                                    modifier = Modifier.testTag("reminder_open_settings_btn")
                                ) {
                                    Text(strings.remindersOpenSettingsBtn, fontSize = 12.sp)
                                }
                            }
                        }
                    }
                } else {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.padding(horizontal = 2.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            tint = ext.positive,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = strings.remindersPermissionGranted,
                            style = MaterialTheme.typography.labelSmall,
                            color = ext.positive,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }

                // 1) Daily Expenses Reminder
                ReminderOptionCard(
                    icon = Icons.Rounded.ReceiptLong,
                    title = strings.reminderDailyExpensesTitle,
                    description = strings.reminderDailyExpensesDesc,
                    enabled = draft.dailyExpensesEnabled,
                    switchTestTag = "reminder_switch_daily_expenses",
                    timeTestTag = "reminder_time_daily_expenses",
                    timeLabel = strings.reminderTimeLabel,
                    formattedTime = formatReminderTime(draft.dailyExpensesHour, draft.dailyExpensesMinute, strings.isBengali),
                    onToggle = { enabled ->
                        draft = draft.copy(dailyExpensesEnabled = enabled)
                        if (enabled && !hasPermission) requestNotificationPermission(false)
                    },
                    onPickTime = {
                        showTimePicker(context, draft.dailyExpensesHour, draft.dailyExpensesMinute) { h, m ->
                            draft = draft.copy(dailyExpensesHour = h, dailyExpensesMinute = m)
                        }
                    }
                )

                // 2) Daily OT Reminder
                ReminderOptionCard(
                    icon = Icons.Rounded.Schedule,
                    title = strings.reminderDailyOtTitle,
                    description = strings.reminderDailyOtDesc,
                    enabled = draft.dailyOtEnabled,
                    switchTestTag = "reminder_switch_daily_ot",
                    timeTestTag = "reminder_time_daily_ot",
                    timeLabel = strings.reminderTimeLabel,
                    formattedTime = formatReminderTime(draft.dailyOtHour, draft.dailyOtMinute, strings.isBengali),
                    onToggle = { enabled ->
                        draft = draft.copy(dailyOtEnabled = enabled)
                        if (enabled && !hasPermission) requestNotificationPermission(false)
                    },
                    onPickTime = {
                        showTimePicker(context, draft.dailyOtHour, draft.dailyOtMinute) { h, m ->
                            draft = draft.copy(dailyOtHour = h, dailyOtMinute = m)
                        }
                    }
                )

                // 3) Monthly Salary Review
                ReminderOptionCard(
                    icon = Icons.Rounded.AccountBalanceWallet,
                    title = strings.reminderMonthlySalaryTitle,
                    description = strings.reminderMonthlySalaryDesc,
                    enabled = draft.monthlySalaryEnabled,
                    switchTestTag = "reminder_switch_monthly_salary",
                    timeTestTag = "reminder_time_monthly_salary",
                    timeLabel = strings.reminderTimeLabel,
                    formattedTime = formatReminderTime(draft.monthlySalaryHour, draft.monthlySalaryMinute, strings.isBengali),
                    onToggle = { enabled ->
                        draft = draft.copy(monthlySalaryEnabled = enabled)
                        if (enabled && !hasPermission) requestNotificationPermission(false)
                    },
                    onPickTime = {
                        showTimePicker(context, draft.monthlySalaryHour, draft.monthlySalaryMinute) { h, m ->
                            draft = draft.copy(monthlySalaryHour = h, monthlySalaryMinute = m)
                        }
                    },
                    extraContent = {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CalendarMonth,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = strings.reminderDayOfMonthLabel,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = ext.mutedText
                                )
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                IconButton(
                                    onClick = {
                                        val next = if (draft.monthlySalaryDay <= 1) 31 else draft.monthlySalaryDay - 1
                                        draft = draft.copy(monthlySalaryDay = next)
                                    },
                                    enabled = draft.monthlySalaryEnabled,
                                    modifier = Modifier.testTag("reminder_monthly_day_dec")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Remove,
                                        contentDescription = "Decrease day",
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                Text(
                                    text = strings.reminderDayBadge(draft.monthlySalaryDay),
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                IconButton(
                                    onClick = {
                                        val next = if (draft.monthlySalaryDay >= 31) 1 else draft.monthlySalaryDay + 1
                                        draft = draft.copy(monthlySalaryDay = next)
                                    },
                                    enabled = draft.monthlySalaryEnabled,
                                    modifier = Modifier.testTag("reminder_monthly_day_inc")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Add,
                                        contentDescription = "Increase day",
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                )

                // Send Test Notification button
                OutlinedButton(
                    onClick = {
                        if (!hasPermission) {
                            requestNotificationPermission(sendTest = true)
                        } else {
                            val ok = ReminderScheduler.showTestNotification(context, strings.isBengali)
                            onTestSent(
                                if (ok) strings.reminderTestSentMsg else strings.remindersPermissionDeniedMsg
                            )
                        }
                    },
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(0.9.dp, softGlassRimBrush(ext.isDark)),
                    colors = ButtonDefaults.outlinedButtonColors(containerColor = ext.glassInputBg),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("reminder_send_test_btn")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.NotificationsActive,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = strings.reminderSendTestBtn,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(draft.copy(isBengali = strings.isBengali)) },
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ),
                shape = RoundedCornerShape(999.dp),
                modifier = Modifier.testTag("reminder_save_btn")
            ) {
                Text(strings.save)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(strings.cancel)
            }
        }
    )
}

@Composable
private fun ReminderOptionCard(
    icon: ImageVector,
    title: String,
    description: String,
    enabled: Boolean,
    switchTestTag: String,
    timeTestTag: String,
    timeLabel: String,
    formattedTime: String,
    onToggle: (Boolean) -> Unit,
    onPickTime: () -> Unit,
    extraContent: (@Composable () -> Unit)? = null
) {
    val ext = LocalFinanceColors.current
    val shape = RoundedCornerShape(18.dp)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(ext.glassInputBg)
            .border(0.85.dp, ext.border.copy(alpha = if (enabled) 0.7f else 0.35f), shape)
            .padding(horizontal = 12.dp, vertical = 10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(
                        MaterialTheme.colorScheme.primary.copy(alpha = if (enabled) 0.14f else 0.06f)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (enabled) MaterialTheme.colorScheme.primary else ext.mutedText,
                    modifier = Modifier.size(18.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = if (enabled) MaterialTheme.colorScheme.onSurface else ext.mutedText
                )
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = ext.mutedText,
                    lineHeight = 15.sp
                )
            }
            Switch(
                checked = enabled,
                onCheckedChange = onToggle,
                modifier = Modifier.testTag(switchTestTag)
            )
        }

        Spacer(modifier = Modifier.height(6.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = timeLabel,
                style = MaterialTheme.typography.labelMedium,
                color = ext.mutedText
            )
            Box(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(999.dp))
                    .background(
                        if (enabled) MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
                        else ext.border.copy(alpha = 0.18f)
                    )
                    .border(
                        0.8.dp,
                        if (enabled) MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)
                        else ext.border.copy(alpha = 0.3f),
                        RoundedCornerShape(999.dp)
                    )
                    .clickable(enabled = enabled, onClick = onPickTime)
                    .padding(horizontal = 12.dp, vertical = 6.dp)
                    .testTag(timeTestTag),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = formattedTime,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = if (enabled) MaterialTheme.colorScheme.primary else ext.mutedText
                )
            }
        }

        extraContent?.invoke()
    }
}

private fun showTimePicker(
    context: Context,
    hour: Int,
    minute: Int,
    onSelected: (Int, Int) -> Unit
) {
    TimePickerDialog(
        context,
        { _, selectedHour, selectedMinute ->
            onSelected(selectedHour, selectedMinute)
        },
        hour,
        minute,
        false
    ).show()
}

private fun formatReminderTime(hour24: Int, minute: Int, isBengali: Boolean): String {
    val isPm = hour24 >= 12
    val hour12 = when {
        hour24 == 0 -> 12
        hour24 > 12 -> hour24 - 12
        else -> hour24
    }
    val raw = String.format(Locale.US, "%d:%02d", hour12, minute)
    return if (isBengali) {
        val period = when {
            hour24 in 5..11 -> "সকাল"
            hour24 in 12..15 -> "দুপুর"
            hour24 in 16..18 -> "বিকাল"
            else -> "রাত"
        }
        "$period ${FinanceCalculator.toBanglaDigits(raw)}"
    } else {
        "$raw ${if (isPm) "PM" else "AM"}"
    }
}
