package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Assessment
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Nightlight
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.WbTwilight
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.entity.OtEntryEntity
import com.example.domain.FinanceCalculator
import com.example.domain.model.EditOtRequest
import com.example.domain.model.FinanceDashboardState
import com.example.ui.components.AppFooter
import com.example.ui.components.AutoFitAmountText
import com.example.ui.components.CardSectionHeader
import com.example.ui.components.CompactActionButton
import com.example.ui.components.DatePickerFieldRow
import com.example.ui.components.EspressoHeroCard
import com.example.ui.components.GlassTextField
import com.example.ui.components.HeroChip
import com.example.ui.components.NumericInputRow
import com.example.ui.components.SilkGradientButton
import com.example.ui.components.TimePickerFieldRow
import com.example.ui.components.WarmCard
import com.example.ui.components.softGlassRimBrush
import com.example.ui.components.softInnerGlassBrush
import com.example.ui.components.softRoundedShadow
import com.example.ui.strings.AppStrings
import com.example.ui.theme.LocalFinanceColors
import com.example.ui.theme.telemetryMonoStyle

@Composable
fun OtScreen(
    state: FinanceDashboardState,
    editingRequest: EditOtRequest?,
    strings: AppStrings,
    onSaveOt: (OtEntryEntity) -> Unit,
    onClearEditing: () -> Unit,
    onOpenOtReport: () -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = LocalFinanceColors.current
    val cfg = state.config
    val isBn = strings.isBengali
    val focusManager = LocalFocusManager.current

    var editingId by remember { mutableStateOf<Long?>(null) }
    var formDate by remember { mutableStateOf(FinanceCalculator.currentDateString()) }
    var isAbsent by remember { mutableStateOf(false) }
    var dayHours by remember { mutableDoubleStateOf(0.0) }
    var leftOfficeAt by remember { mutableStateOf("") }
    var hasNight by remember { mutableStateOf(false) }
    var nightHours by remember { mutableDoubleStateOf(0.0) }
    var workedUntil by remember { mutableStateOf("") }
    var nightBill by remember { mutableDoubleStateOf(cfg.defaultNightBill) }
    var hasTiffin by remember { mutableStateOf(true) }
    var tiffinBill by remember { mutableDoubleStateOf(cfg.defaultTiffinBill) }
    var formNote by remember { mutableStateOf("") }

    LaunchedEffect(cfg.defaultNightBill, cfg.defaultTiffinBill, editingId) {
        if (editingId == null) {
            nightBill = cfg.defaultNightBill
            tiffinBill = cfg.defaultTiffinBill
        }
    }

    fun loadEntry(editingEntry: OtEntryEntity) {
        focusManager.clearFocus()
        editingId = editingEntry.id
        formDate = editingEntry.date
        isAbsent = editingEntry.isAbsent
        dayHours = editingEntry.dayOtHours
        leftOfficeAt = ""
        hasNight = editingEntry.hasNightOt
        nightHours = editingEntry.nightOtHours
        workedUntil = ""
        nightBill = editingEntry.nightBill
        hasTiffin = editingEntry.hasTiffin
        tiffinBill = editingEntry.tiffinBill
        formNote = editingEntry.note
    }

    LaunchedEffect(editingRequest) {
        val editingEntry = editingRequest?.entry
        if (editingEntry != null) {
            loadEntry(editingEntry)
        }
    }

    fun resetForm() {
        focusManager.clearFocus()
        editingId = null
        formDate = FinanceCalculator.currentDateString()
        isAbsent = false
        dayHours = 0.0
        leftOfficeAt = ""
        hasNight = false
        nightHours = 0.0
        workedUntil = ""
        nightBill = cfg.defaultNightBill
        hasTiffin = true
        tiffinBill = cfg.defaultTiffinBill
        formNote = ""
        onClearEditing()
    }

    val runningMonthId = remember { FinanceCalculator.currentMonthId() }
    val summary = remember(state.otEntries, cfg.otRate, runningMonthId) {
        val entries = state.otEntries.filter { it.entry.date.startsWith("$runningMonthId-") }
        val absCount = entries.count { it.entry.isAbsent }
        val totalHours = entries.sumOf { it.totalHours }
        val totalOtPay = totalHours * cfg.otRate
        val totalTif = entries.sumOf { it.tiffinAmount }
        val totalNgt = entries.sumOf { it.nightAmount }
        OtTotalsSnapshot(
            count = entries.size,
            absCount = absCount,
            totalHours = totalHours,
            totalOtPay = totalOtPay,
            totalTiffin = totalTif,
            totalNight = totalNgt,
            grandTotal = totalOtPay + totalTif + totalNgt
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
            item(key = "ot_hero", contentType = "hero") {
                val totalCountStr = if (isBn) FinanceCalculator.toBanglaDigits(state.otEntries.size.toString()) else state.otEntries.size.toString()
                val absStr = if (isBn) FinanceCalculator.toBanglaDigits(summary.absCount.toString()) else summary.absCount.toString()
                EspressoHeroCard(
                    kicker = "${strings.monthLabel(runningMonthId)} · ${strings.otAccount}",
                    amountText = FinanceCalculator.formatTaka(summary.grandTotal, isBn),
                    isNegative = false,
                    pillText = "${strings.daysCountLabel(summary.count)} · ${strings.hoursUnit(summary.totalHours)}" + if (summary.absCount > 0) " · 🚫 $absStr" else ""
                ) {
                    HeroChip(strings.otPay, FinanceCalculator.formatTaka(summary.totalOtPay, isBn))
                    HeroChip(strings.tiffinBill, FinanceCalculator.formatTaka(summary.totalTiffin, isBn))
                    HeroChip(strings.nightBill, FinanceCalculator.formatTaka(summary.totalNight, isBn))
                }
                Spacer(modifier = Modifier.height(2.dp))
                CompactActionButton(
                    text = "${strings.viewOtReport} ($totalCountStr) ›",
                    icon = Icons.Rounded.Assessment,
                    onClick = onOpenOtReport,
                    containerColor = ext.glassInputBg,
                    contentColor = MaterialTheme.colorScheme.primary,
                    borderColor = ext.border.copy(alpha = 0.75f),
                    shape = RoundedCornerShape(12.dp),
                    visualHeight = 34.dp,
                    fillWidth = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("open_ot_report_button")
                )
            }

            item(key = "ot_form", contentType = "form") {
                val totalOtPreview = if (isAbsent) 0.0 else dayHours + if (hasNight) nightHours else 0.0
                val threshold = FinanceCalculator.tiffinThresholdOtHours(cfg)
                val showTiffin = !isAbsent && totalOtPreview > 0.0 && totalOtPreview >= threshold
                val previewTif = if (showTiffin && hasTiffin) tiffinBill else 0.0
                val previewNight = if (!isAbsent && hasNight) nightBill else 0.0
                val previewPay = totalOtPreview * cfg.otRate + previewTif + previewNight
                val duplicateEntry = remember(state.otEntries, formDate, editingId) {
                    state.otEntries.find { it.entry.date == formDate && it.entry.id != editingId }
                }

                WarmCard(animateSize = true) {
                    CardSectionHeader(
                        icon = if (editingId == null) Icons.Rounded.Add else Icons.Rounded.Edit,
                        title = if (editingId == null) strings.addOtEntry else strings.editOtEntry
                    )
                    Text(
                        text = strings.otEntryGuide,
                        style = MaterialTheme.typography.bodySmall,
                        color = ext.mutedText,
                        modifier = Modifier.padding(bottom = 6.dp)
                    )
                    Text(
                        text = strings.quickPresets,
                        style = MaterialTheme.typography.labelSmall,
                        color = ext.mutedText
                    )
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.padding(top = 2.dp, bottom = 2.dp)
                    ) {
                        items(listOf(2.0, 3.0, 4.0)) { hrs ->
                            FilterChip(
                                selected = !isAbsent && !hasNight && dayHours == hrs,
                                onClick = {
                                    focusManager.clearFocus()
                                    isAbsent = false
                                    hasNight = false
                                    dayHours = hrs
                                },
                                leadingIcon = {
                                    Icon(Icons.Rounded.Bolt, contentDescription = null, modifier = Modifier.size(15.dp))
                                },
                                label = { Text("+${strings.hoursUnit(hrs)}") }
                            )
                        }
                        item {
                            FilterChip(
                                selected = !isAbsent && hasNight && nightHours == 4.0,
                                onClick = {
                                    focusManager.clearFocus()
                                    isAbsent = false
                                    hasNight = true
                                    if (dayHours == 0.0) dayHours = 4.0
                                    nightHours = 4.0
                                },
                                leadingIcon = {
                                    Icon(Icons.Rounded.NightsStay, contentDescription = null, modifier = Modifier.size(15.dp))
                                },
                                label = { Text(strings.presetNight4h) }
                            )
                        }
                        item {
                            FilterChip(
                                selected = isAbsent,
                                onClick = {
                                    focusManager.clearFocus()
                                    isAbsent = true
                                    dayHours = 0.0
                                    hasNight = false
                                },
                                leadingIcon = {
                                    Icon(Icons.Rounded.Block, contentDescription = null, modifier = Modifier.size(15.dp))
                                },
                                label = { Text(strings.absentThatDay) }
                            )
                        }
                    }
                    DatePickerFieldRow(
                        icon = Icons.Rounded.CalendarMonth,
                        label = strings.date,
                        dateValue = formDate,
                        displayText = strings.formatShortDate(formDate),
                        onDateSelected = {
                            focusManager.clearFocus()
                            formDate = it
                        }
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 2.5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .softRoundedShadow(11.dp, ext.glassShadowSpot, 3.dp, if (ext.isDark) 0.20f else 0.06f, 1.5.dp)
                                .clip(RoundedCornerShape(11.dp))
                                .background(softInnerGlassBrush(ext.isDark))
                                .border(0.8.dp, softGlassRimBrush(ext.isDark), RoundedCornerShape(11.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.Block, contentDescription = null, tint = ext.negative, modifier = Modifier.size(17.dp))
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = strings.absentThatDay,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(strings.noOtCounted, style = MaterialTheme.typography.bodySmall, color = ext.mutedText)
                        }
                        Switch(
                            checked = isAbsent,
                            onCheckedChange = {
                                focusManager.clearFocus()
                                isAbsent = it
                            }
                        )
                    }

                    AnimatedVisibility(visible = !isAbsent) {
                        Column {
                            NumericInputRow(
                                icon = Icons.Rounded.Schedule,
                                label = strings.otHours,
                                subtitle = cfg.dutyEndTime.takeIf { it.isNotBlank() }?.let { "$it →" },
                                value = dayHours,
                                onValueChange = { dayHours = it },
                                testTag = "ot_hours_input"
                            )
                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                items(listOf(1, 2, 3, 4, 5, 6)) { h ->
                                    FilterChip(
                                        selected = dayHours == h.toDouble(),
                                        onClick = {
                                            focusManager.clearFocus()
                                            dayHours = h.toDouble()
                                        },
                                        label = { Text(strings.hoursUnit(h.toDouble())) }
                                    )
                                }
                            }
                            TimePickerFieldRow(
                                icon = Icons.Rounded.Schedule,
                                label = strings.leftOfficeAt,
                                subtitle = strings.fillsOtHours,
                                timeValue = leftOfficeAt,
                                onTimeSelected = { t ->
                                    focusManager.clearFocus()
                                    leftOfficeAt = t
                                    FinanceCalculator.computeDayOtFromOutTime(t, cfg)?.let { dayHours = it }
                                }
                            )
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 2.5.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .softRoundedShadow(11.dp, ext.glassShadowSpot, 3.dp, if (ext.isDark) 0.20f else 0.06f, 1.5.dp)
                                        .clip(RoundedCornerShape(11.dp))
                                        .background(softInnerGlassBrush(ext.isDark))
                                        .border(0.8.dp, softGlassRimBrush(ext.isDark), RoundedCornerShape(11.dp)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Rounded.Nightlight, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(17.dp))
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = strings.nightOtThatDay,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Medium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(strings.pastMidnightNote, style = MaterialTheme.typography.bodySmall, color = ext.mutedText)
                                }
                                Switch(
                                    checked = hasNight,
                                    onCheckedChange = {
                                        focusManager.clearFocus()
                                        hasNight = it
                                    }
                                )
                            }
                            AnimatedVisibility(visible = hasNight) {
                                Column {
                                    NumericInputRow(
                                        icon = Icons.Rounded.Nightlight,
                                        label = strings.nightOtHours,
                                        subtitle = strings.separateFromDayOt,
                                        value = nightHours,
                                        onValueChange = { nightHours = it }
                                    )
                                    TimePickerFieldRow(
                                        icon = Icons.Rounded.WbTwilight,
                                        label = strings.workedUntil,
                                        subtitle = strings.fillsNightHours,
                                        timeValue = workedUntil,
                                        onTimeSelected = { t ->
                                            focusManager.clearFocus()
                                            workedUntil = t
                                            FinanceCalculator.computeNightOtFromUntilTime(t, dayHours, cfg)?.let { nightHours = it }
                                        }
                                    )
                                    NumericInputRow(
                                        icon = Icons.Rounded.Payments,
                                        label = strings.nightBill,
                                        value = nightBill,
                                        onValueChange = { nightBill = it }
                                    )
                                }
                            }
                            AnimatedVisibility(visible = showTiffin) {
                                Column {
                                    Row(
                                        modifier = Modifier.fillMaxWidth().padding(vertical = 2.5.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(Icons.Rounded.Restaurant, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = strings.tiffinBill,
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.Medium,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Switch(
                                            checked = hasTiffin,
                                            onCheckedChange = {
                                                focusManager.clearFocus()
                                                hasTiffin = it
                                            }
                                        )
                                    }
                                    if (hasTiffin) {
                                        NumericInputRow(
                                            icon = Icons.Rounded.Restaurant,
                                            label = strings.tiffinBill,
                                            value = tiffinBill,
                                            onValueChange = { tiffinBill = it }
                                        )
                                    }
                                }
                            }
                        }
                    }

                    GlassTextField(
                        value = formNote,
                        onValueChange = { formNote = it },
                        placeholder = strings.noteOptional,
                        leadingIcon = Icons.Rounded.Description,
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                    )

                    val previewShape = RoundedCornerShape(16.dp)
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .softRoundedShadow(16.dp, ext.glassShadowSpot, 5.dp, if (ext.isDark) 0.22f else 0.065f, 2.dp)
                            .clip(previewShape)
                            .background(softInnerGlassBrush(ext.isDark))
                            .border(1.dp, softGlassRimBrush(ext.isDark), previewShape)
                            .padding(horizontal = 12.dp, vertical = 10.dp)
                    ) {
                        Text(
                            text = if (isAbsent) {
                                strings.noOtCounted
                            } else {
                                "${strings.hoursUnit(totalOtPreview)} × ${FinanceCalculator.formatTaka(cfg.otRate, isBn)} = ${FinanceCalculator.formatTaka(totalOtPreview * cfg.otRate, isBn)}"
                            },
                            style = telemetryMonoStyle(isBn, 12f),
                            color = ext.mutedText
                        )
                        AutoFitAmountText(
                            text = FinanceCalculator.formatTaka(previewPay, isBn),
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold,
                            minFontSize = 14.sp,
                            modifier = Modifier.fillMaxWidth()
                        )
                        if (!isAbsent && threshold > 0.0) {
                            Spacer(modifier = Modifier.height(6.dp))
                            val tifProgress = (totalOtPreview / threshold).toFloat().coerceIn(0f, 1f)
                            LinearProgressIndicator(
                                progress = { tifProgress },
                                color = if (showTiffin) ext.positive else MaterialTheme.colorScheme.primary,
                                trackColor = ext.border.copy(alpha = 0.45f),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(5.dp)
                                    .clip(RoundedCornerShape(999.dp))
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = if (showTiffin) {
                                    strings.tiffinUnlocked
                                } else {
                                    strings.tiffinProgressLabel((threshold - totalOtPreview).coerceAtLeast(0.0))
                                },
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = if (showTiffin) FontWeight.Bold else FontWeight.Normal,
                                color = if (showTiffin) ext.positive else ext.mutedText
                            )
                        }
                        if (duplicateEntry != null) {
                            val existingSummary = if (duplicateEntry.entry.isAbsent) {
                                strings.absentThatDay
                            } else {
                                "${strings.hoursUnit(duplicateEntry.totalHours)} (${FinanceCalculator.formatTaka(duplicateEntry.totalAmount, isBn)})"
                            }
                            val hasPendingReplacement = isAbsent || totalOtPreview > 0.0
                            val dateLabel = strings.formatShortDate(formDate)
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = if (hasPendingReplacement) {
                                        strings.otReplaceWarning(dateLabel, existingSummary)
                                    } else {
                                        strings.otLoggedForDate(dateLabel, existingSummary)
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (hasPendingReplacement) ext.negative else ext.mutedText,
                                    modifier = Modifier.weight(1f)
                                )
                                CompactActionButton(
                                    text = strings.edit,
                                    icon = Icons.Rounded.Edit,
                                    onClick = { loadEntry(duplicateEntry.entry) },
                                    containerColor = ext.glassInputBg,
                                    contentColor = MaterialTheme.colorScheme.primary,
                                    borderColor = ext.border.copy(alpha = 0.8f),
                                    shape = RoundedCornerShape(999.dp),
                                    visualHeight = 30.dp,
                                    horizontalPadding = 10.dp,
                                    modifier = Modifier.testTag("edit_existing_ot_button")
                                )
                            }
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        SilkGradientButton(
                            text = if (editingId == null) strings.addOtEntry else strings.saveChanges,
                            onClick = {
                                focusManager.clearFocus()
                                if (!isAbsent && totalOtPreview <= 0.0) {
                                    onShowMessage(strings.enterDateAndHours)
                                    return@SilkGradientButton
                                }
                                onSaveOt(
                                    OtEntryEntity(
                                        id = editingId ?: 0L,
                                        date = formDate,
                                        isAbsent = isAbsent,
                                        dayOtHours = if (isAbsent) 0.0 else dayHours,
                                        hasNightOt = !isAbsent && hasNight,
                                        nightOtHours = if (isAbsent || !hasNight) 0.0 else nightHours,
                                        nightBill = if (isAbsent || !hasNight) 0.0 else nightBill,
                                        hasTiffin = showTiffin && hasTiffin,
                                        tiffinBill = if (showTiffin && hasTiffin) tiffinBill else 0.0,
                                        note = formNote.trim()
                                    )
                                )
                                onShowMessage(strings.otSavedMsg)
                                resetForm()
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("save_ot_button")
                        )
                        if (editingId != null) {
                            CompactActionButton(
                                text = strings.cancel,
                                onClick = { resetForm() },
                                containerColor = ext.glassInputBg,
                                contentColor = MaterialTheme.colorScheme.primary,
                                borderColor = ext.border.copy(alpha = 0.8f),
                                shape = RoundedCornerShape(999.dp),
                                visualHeight = 36.dp,
                                horizontalPadding = 14.dp
                            )
                        }
                    }
                }
            }

            item(key = "ot_footer", contentType = "footer") {
                AppFooter(copyrightText = strings.copyrightNotice)
            }
        }
    }
}

private data class OtTotalsSnapshot(
    val count: Int,
    val absCount: Int,
    val totalHours: Double,
    val totalOtPay: Double,
    val totalTiffin: Double,
    val totalNight: Double,
    val grandTotal: Double
)
