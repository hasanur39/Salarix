package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.Business
import androidx.compose.material.icons.rounded.DirectionsBus
import androidx.compose.material.icons.rounded.Fastfood
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LocalHospital
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Work
import androidx.compose.material.icons.rounded.WorkOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.entity.UserConfigEntity
import com.example.ui.components.AppFooter
import com.example.ui.components.CardSectionHeader
import com.example.ui.components.ConfirmActionDialog
import com.example.ui.components.EspressoHeroCard
import com.example.ui.components.GlassTextField
import com.example.ui.components.NumericInputRow
import com.example.ui.components.SilkGradientButton
import com.example.ui.components.TimePickerFieldRow
import com.example.ui.components.WarmCard
import com.example.ui.components.softGlassRimBrush
import com.example.ui.components.softRoundedShadow
import com.example.ui.strings.AppStrings
import com.example.ui.theme.LocalFinanceColors

@Composable
fun OnboardingScreen(
    initialConfig: UserConfigEntity,
    strings: AppStrings,
    onComplete: (UserConfigEntity) -> Unit,
    onBackupClick: () -> Unit,
    onRestoreFileClick: () -> Unit,
    onRestoreText: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var draft by remember(initialConfig) { mutableStateOf(initialConfig) }
    var pasteExpanded by remember { mutableStateOf(false) }
    var pasteText by remember { mutableStateOf("") }
    var showPasteRestoreConfirm by remember { mutableStateOf(false) }
    val ext = LocalFinanceColors.current

    Column(
        modifier = modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 840.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 11.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item(key = "onb_brand") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp, vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.salarix_icon_fg),
                        contentDescription = strings.appTitle,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(56.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .border(1.dp, softGlassRimBrush(ext.isDark), RoundedCornerShape(16.dp))
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = strings.appTitle,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = strings.appSubtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = ext.mutedText
                        )
                    }
                }
            }

            item(key = "onb_hero") {
                EspressoHeroCard(
                    kicker = strings.welcome,
                    amountText = strings.welcomeHero,
                    isNegative = false,
                    pillText = strings.localDataPill,
                    isHeadlineText = true,
                    showBottomChips = false,
                    bottomChips = {}
                )
            }

            item(key = "onb_backup_restore") {
                WarmCard(animateSize = true) {
                    CardSectionHeader(icon = Icons.Rounded.Lock, title = strings.yourData)
                    Text(
                        text = strings.onboardingBackupDesc,
                        style = MaterialTheme.typography.bodySmall,
                        color = ext.mutedText
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = onBackupClick,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, softGlassRimBrush(ext.isDark)),
                            colors = ButtonDefaults.outlinedButtonColors(containerColor = ext.glassInputBg),
                            modifier = Modifier
                                .weight(1f)
                                .softRoundedShadow(
                                    14.dp,
                                    ext.glassShadowSpot,
                                    3.dp,
                                    if (ext.isDark) 0.20f else 0.06f,
                                    1.5.dp
                                )
                                .testTag("onboarding_backup_button")
                        ) {
                            Icon(Icons.Rounded.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(strings.backupJson, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        OutlinedButton(
                            onClick = onRestoreFileClick,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, softGlassRimBrush(ext.isDark)),
                            colors = ButtonDefaults.outlinedButtonColors(containerColor = ext.glassInputBg),
                            modifier = Modifier
                                .weight(1f)
                                .softRoundedShadow(
                                    14.dp,
                                    ext.glassShadowSpot,
                                    3.dp,
                                    if (ext.isDark) 0.20f else 0.06f,
                                    1.5.dp
                                )
                                .testTag("onboarding_restore_button")
                        ) {
                            Icon(Icons.Rounded.Restore, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(strings.restoreFile, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = strings.restoreTextTitle,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .clickable { pasteExpanded = !pasteExpanded }
                            .padding(vertical = 4.dp)
                            .testTag("onboarding_restore_paste_toggle")
                    )
                    AnimatedVisibility(visible = pasteExpanded) {
                        Column(modifier = Modifier.padding(top = 6.dp)) {
                            GlassTextField(
                                value = pasteText,
                                onValueChange = { pasteText = it },
                                placeholder = strings.pasteBackupHint,
                                singleLine = false,
                                minLines = 3,
                                maxLines = 5,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("onboarding_restore_paste_input")
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Button(
                                onClick = { showPasteRestoreConfirm = true },
                                enabled = pasteText.isNotBlank(),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.primary,
                                    contentColor = MaterialTheme.colorScheme.onPrimary
                                ),
                                shape = RoundedCornerShape(999.dp),
                                modifier = Modifier.testTag("onboarding_restore_paste_button")
                            ) {
                                Text(strings.restore)
                            }
                        }
                    }
                }
            }

            item(key = "onb_about") {
                WarmCard {
                    CardSectionHeader(icon = Icons.Rounded.Person, title = strings.aboutYou)
                    GlassTextField(
                        value = draft.name,
                        onValueChange = { draft = draft.copy(name = it) },
                        placeholder = strings.yourName,
                        leadingIcon = Icons.Rounded.Person,
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    GlassTextField(
                        value = draft.company,
                        onValueChange = { draft = draft.copy(company = it) },
                        placeholder = strings.companyOptional,
                        leadingIcon = Icons.Rounded.Business,
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    GlassTextField(
                        value = draft.section,
                        onValueChange = { draft = draft.copy(section = it) },
                        placeholder = strings.sectionOptional,
                        leadingIcon = Icons.Rounded.WorkOutline,
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    GlassTextField(
                        value = draft.employeeId,
                        onValueChange = { draft = draft.copy(employeeId = it) },
                        placeholder = strings.idOptional,
                        leadingIcon = Icons.Rounded.Badge,
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            item(key = "onb_salary") {
                WarmCard {
                    CardSectionHeader(icon = Icons.Rounded.Work, title = strings.monthlySalaryLater)
                    NumericInputRow(
                        icon = Icons.Rounded.Work,
                        label = strings.basicSalary,
                        value = draft.basicSalary,
                        onValueChange = { draft = draft.copy(basicSalary = it) },
                        testTag = "onboarding_basic_input"
                    )
                    NumericInputRow(
                        icon = Icons.Rounded.Home,
                        label = strings.houseAllowance,
                        value = draft.houseAllowance,
                        onValueChange = { draft = draft.copy(houseAllowance = it) }
                    )
                    NumericInputRow(
                        icon = Icons.Rounded.LocalHospital,
                        label = strings.medAllowance,
                        value = draft.medicalAllowance,
                        onValueChange = { draft = draft.copy(medicalAllowance = it) }
                    )
                    NumericInputRow(
                        icon = Icons.Rounded.DirectionsBus,
                        label = strings.travelAllowance,
                        value = draft.travelAllowance,
                        onValueChange = { draft = draft.copy(travelAllowance = it) }
                    )
                    NumericInputRow(
                        icon = Icons.Rounded.Fastfood,
                        label = strings.foodAllowance,
                        value = draft.foodAllowance,
                        onValueChange = { draft = draft.copy(foodAllowance = it) }
                    )
                    NumericInputRow(
                        icon = Icons.Rounded.Schedule,
                        label = strings.otRatePerHour,
                        value = draft.otRate,
                        onValueChange = { draft = draft.copy(otRate = it) }
                    )
                    NumericInputRow(
                        icon = Icons.Rounded.Fastfood,
                        label = strings.defaultTiffinBill,
                        value = draft.defaultTiffinBill,
                        onValueChange = { draft = draft.copy(defaultTiffinBill = it) }
                    )
                    NumericInputRow(
                        icon = Icons.Rounded.Schedule,
                        label = strings.tiffinAfterLabel,
                        value = draft.tiffinAfterHours,
                        onValueChange = { draft = draft.copy(tiffinAfterHours = it) }
                    )
                    NumericInputRow(
                        icon = Icons.Rounded.Schedule,
                        label = strings.defaultNightBill,
                        value = draft.defaultNightBill,
                        onValueChange = { draft = draft.copy(defaultNightBill = it) }
                    )
                    TimePickerFieldRow(
                        icon = Icons.Rounded.Schedule,
                        label = strings.dutyStartTime,
                        timeValue = draft.dutyStartTime,
                        onTimeSelected = { draft = draft.copy(dutyStartTime = it) }
                    )
                    TimePickerFieldRow(
                        icon = Icons.Rounded.Schedule,
                        label = strings.dutyEndTime,
                        subtitle = strings.otStartsAfter,
                        timeValue = draft.dutyEndTime,
                        onTimeSelected = { draft = draft.copy(dutyEndTime = it) }
                    )
                }
            }

            item(key = "onb_get_started") {
                SilkGradientButton(
                    text = strings.getStarted,
                    icon = Icons.AutoMirrored.Rounded.ArrowForward,
                    onClick = { onComplete(draft) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("get_started_button")
                )
            }

            item(key = "onb_footer") {
                AppFooter(copyrightText = strings.copyrightNotice)
            }
        }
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
}
