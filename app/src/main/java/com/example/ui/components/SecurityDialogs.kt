package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EnhancedEncryption
import androidx.compose.material.icons.rounded.Fingerprint
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Pin
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.security.EncryptedBackupCrypto
import com.example.data.security.KeyProtectionLevel
import com.example.data.security.PasswordStrength
import com.example.data.security.PinHasher
import com.example.data.security.SecurityPosture
import com.example.data.security.SecurityPreferences
import com.example.data.security.SecuritySettings
import com.example.ui.strings.AppStrings
import com.example.ui.theme.LocalFinanceColors
import com.example.ui.theme.telemetryMonoStyle

@Composable
fun SecurityCenterDialog(
    settings: SecuritySettings,
    posture: SecurityPosture,
    biometricSupported: Boolean,
    strings: AppStrings,
    onToggleBiometric: (Boolean) -> Unit,
    onRequestSetPin: () -> Unit,
    onRemovePin: () -> Unit,
    onChangeAutoLock: (Int) -> Unit,
    onTogglePrivacyScreen: (Boolean) -> Unit,
    onCreateEncryptedBackup: () -> Unit,
    onDismiss: () -> Unit
) {
    val ext = LocalFinanceColors.current
    val tierScore = (if (settings.hasPin || settings.biometricEnabled) 1 else 0) +
        (if (settings.privacyScreenEnabled) 1 else 0) +
        (if (posture.keyProtectionLevel != KeyProtectionLevel.SOFTWARE_KEYSTORE) 1 else 0)
    val healthLabel = when {
        tierScore >= 3 -> strings.securityStatusMax
        tierScore == 2 -> strings.securityStatusEnhanced
        else -> strings.securityStatusProtected
    }
    val keyLabel = when (posture.keyProtectionLevel) {
        KeyProtectionLevel.STRONGBOX -> strings.keyStrongBox
        KeyProtectionLevel.HARDWARE_TEE -> strings.keyTee
        KeyProtectionLevel.SOFTWARE_KEYSTORE -> strings.keySoftware
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(26.dp),
        containerColor = ext.glassDialogBg,
        tonalElevation = 0.dp,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Security,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = strings.securityTitle,
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Surface(
                    color = ext.positiveContainer,
                    shape = RoundedCornerShape(999.dp)
                ) {
                    Text(
                        text = healthLabel,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = ext.positive,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                    )
                }
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .testTag("security_center_content"),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // App Lock controls
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = strings.appLockSection,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Fingerprint,
                            contentDescription = null,
                            tint = if (biometricSupported) MaterialTheme.colorScheme.primary else ext.mutedText,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = strings.biometricUnlock,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Medium
                            )
                            Text(
                                text = if (biometricSupported) strings.biometricUnlockDesc else strings.biometricUnavailable,
                                style = MaterialTheme.typography.bodySmall,
                                color = ext.mutedText
                            )
                        }
                        Switch(
                            checked = settings.biometricEnabled && biometricSupported,
                            enabled = biometricSupported,
                            onCheckedChange = onToggleBiometric,
                            modifier = Modifier.testTag("security_biometric_switch")
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Pin,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = strings.pinLockTitle,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Medium
                            )
                            Text(
                                text = "PBKDF2-SHA256 · 210k",
                                style = telemetryMonoStyle(false, 11f),
                                color = ext.mutedText
                            )
                        }
                        TextButton(
                            onClick = onRequestSetPin,
                            modifier = Modifier.testTag("security_set_pin_button")
                        ) {
                            Text(if (settings.hasPin) strings.changePin else strings.setPin)
                        }
                    }

                    if (settings.hasPin) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End
                        ) {
                            TextButton(
                                onClick = onRemovePin,
                                modifier = Modifier.testTag("security_remove_pin_button")
                            ) {
                                Text(strings.removePin, color = ext.negative)
                            }
                        }
                    }

                    if (settings.appLockEnabled) {
                        Text(
                            text = strings.autoLockTitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = ext.mutedText
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            SecurityPreferences.ALLOWED_LOCK_TIMEOUTS.forEach { sec ->
                                val selected = settings.autoLockSeconds == sec
                                FilterChip(
                                    selected = selected,
                                    onClick = { onChangeAutoLock(sec) },
                                    label = { Text(strings.autoLockOptionLabel(sec)) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                                        containerColor = ext.glassInputBg
                                    ),
                                    modifier = Modifier.testTag("security_autolock_$sec")
                                )
                            }
                        }
                    }
                }

                HorizontalDivider(color = ext.border.copy(alpha = 0.45f))

                // Screen Privacy (FLAG_SECURE)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.VisibilityOff,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = strings.screenPrivacyTitle,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            text = strings.screenPrivacyDesc,
                            style = MaterialTheme.typography.bodySmall,
                            color = ext.mutedText
                        )
                    }
                    Switch(
                        checked = settings.privacyScreenEnabled,
                        onCheckedChange = onTogglePrivacyScreen,
                        modifier = Modifier.testTag("security_privacy_switch")
                    )
                }

                HorizontalDivider(color = ext.border.copy(alpha = 0.45f))

                // Direct Encrypted Backup Button
                OutlinedButton(
                    onClick = onCreateEncryptedBackup,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(0.9.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)),
                    colors = ButtonDefaults.outlinedButtonColors(containerColor = ext.glassInputBg),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("security_encrypted_backup_button")
                ) {
                    Icon(Icons.Rounded.EnhancedEncryption, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(strings.createEncryptedBackup, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }

                // Live Verification Summary
                Surface(
                    color = ext.softSurface.copy(alpha = 0.72f),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(0.75.dp, ext.border.copy(alpha = 0.55f))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        VerificationRow(
                            label = strings.dbEncryptionLabel,
                            value = strings.dbEncryptionValue,
                            ok = posture.isSqlCipherHardened
                        )
                        VerificationRow(
                            label = strings.hardwareKeyLabel,
                            value = keyLabel,
                            ok = true
                        )
                        VerificationRow(
                            label = strings.networkSecurityLabel,
                            value = strings.networkSecurityValue,
                            ok = posture.isHttpsOnlyEnforced
                        )
                        VerificationRow(
                            label = strings.deviceCheckLabel,
                            value = if (posture.isCleanDevice) strings.deviceClean else strings.deviceAdvisory,
                            ok = posture.isCleanDevice
                        )
                        if (!posture.isCleanDevice) {
                            Text(
                                text = strings.deviceAdvisoryNote,
                                style = MaterialTheme.typography.bodySmall,
                                color = ext.negative
                            )
                        }
                    }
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

@Composable
private fun VerificationRow(
    label: String,
    value: String,
    ok: Boolean
) {
    val ext = LocalFinanceColors.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.weight(1f)
        ) {
            Icon(
                imageVector = if (ok) Icons.Rounded.CheckCircle else Icons.Rounded.Warning,
                contentDescription = null,
                tint = if (ok) ext.positive else ext.negative,
                modifier = Modifier.size(15.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = ext.mutedText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = value,
            style = telemetryMonoStyle(false, 11.5f),
            fontWeight = FontWeight.SemiBold,
            color = if (ok) MaterialTheme.colorScheme.onSurface else ext.negative,
            maxLines = 1
        )
    }
}

@Composable
fun SetPinDialog(
    strings: AppStrings,
    onPinConfirmed: (CharArray) -> Unit,
    onDismiss: () -> Unit
) {
    val ext = LocalFinanceColors.current
    var firstPin by remember { mutableStateOf("") }
    var confirmPin by remember { mutableStateOf("") }
    var stepConfirm by remember { mutableStateOf(false) }
    var errorText by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(26.dp),
        containerColor = ext.glassDialogBg,
        tonalElevation = 0.dp,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Rounded.Key, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Text(if (stepConfirm) strings.confirmNewPin else strings.enterNewPin)
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                val active = if (stepConfirm) confirmPin else firstPin
                OutlinedTextField(
                    value = active,
                    onValueChange = { raw ->
                        val digits = raw.filter { it in '0'..'9' }.take(PinHasher.MAX_PIN_LENGTH)
                        errorText = null
                        if (stepConfirm) confirmPin = digits else firstPin = digits
                    },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    label = { Text(if (stepConfirm) strings.confirmNewPin else strings.enterNewPin) },
                    supportingText = { Text("${active.length} / ${PinHasher.MAX_PIN_LENGTH}") },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("set_pin_input")
                )
                if (errorText != null) {
                    Text(
                        text = errorText.orEmpty(),
                        style = MaterialTheme.typography.bodySmall,
                        color = ext.negative
                    )
                }
            }
        },
        confirmButton = {
            val active = if (stepConfirm) confirmPin else firstPin
            Button(
                enabled = active.length == PinHasher.MAX_PIN_LENGTH,
                onClick = {
                    if (!stepConfirm) {
                        stepConfirm = true
                        confirmPin = ""
                    } else if (confirmPin != firstPin) {
                        errorText = strings.pinMismatchMsg
                        confirmPin = ""
                    } else {
                        onPinConfirmed(firstPin.toCharArray())
                    }
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ),
                shape = RoundedCornerShape(999.dp),
                modifier = Modifier.testTag("set_pin_confirm_button")
            ) {
                Text(if (stepConfirm) strings.save else strings.done)
            }
        },
        dismissButton = {
            TextButton(
                onClick = {
                    if (stepConfirm) {
                        stepConfirm = false
                        confirmPin = ""
                        errorText = null
                    } else {
                        onDismiss()
                    }
                }
            ) {
                Text(strings.cancel)
            }
        }
    )
}

@Composable
fun BackupFormatDialog(
    strings: AppStrings,
    onSelectEncrypted: () -> Unit,
    onSelectPlainJson: () -> Unit,
    onDismiss: () -> Unit
) {
    val ext = LocalFinanceColors.current
    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(26.dp),
        containerColor = ext.glassDialogBg,
        tonalElevation = 0.dp,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Rounded.Shield, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Text(strings.backupFormatTitle)
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = ext.positiveContainer.copy(alpha = 0.65f),
                    border = BorderStroke(1.dp, ext.positive.copy(alpha = 0.45f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onSelectEncrypted() }
                        .testTag("backup_format_encrypted")
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(ext.positive.copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.EnhancedEncryption, contentDescription = null, tint = ext.positive, modifier = Modifier.size(20.dp))
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(strings.encryptedBackupTitle, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                            Text(strings.encryptedBackupDesc, style = MaterialTheme.typography.bodySmall, color = ext.mutedText)
                        }
                    }
                }

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = ext.glassInputBg,
                    border = BorderStroke(0.85.dp, ext.border.copy(alpha = 0.65f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onSelectPlainJson() }
                        .testTag("backup_format_plain")
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.10f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.Lock, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(strings.plainBackupTitle, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                            Text(strings.plainBackupDesc, style = MaterialTheme.typography.bodySmall, color = ext.mutedText)
                        }
                    }
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(strings.cancel) }
        }
    )
}

@Composable
fun EncryptBackupPasswordDialog(
    strings: AppStrings,
    onConfirmPassword: (CharArray) -> Unit,
    onDismiss: () -> Unit
) {
    val ext = LocalFinanceColors.current
    var password by remember { mutableStateOf("") }
    var confirm by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }
    var errorText by remember { mutableStateOf<String?>(null) }

    val strength = remember(password) { PinHasher.evaluatePasswordStrength(password) }
    val (strengthProgress, strengthColor, strengthText) = when (strength) {
        PasswordStrength.WEAK -> Triple(0.25f, ext.negative, strings.strengthWeak)
        PasswordStrength.FAIR -> Triple(0.50f, MaterialTheme.colorScheme.tertiary, strings.strengthFair)
        PasswordStrength.STRONG -> Triple(0.75f, ext.positive.copy(alpha = 0.85f), strings.strengthStrong)
        PasswordStrength.EXCELLENT -> Triple(1.0f, ext.positive, strings.strengthExcellent)
    }
    val visual = if (showPassword) VisualTransformation.None else PasswordVisualTransformation()

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(26.dp),
        containerColor = ext.glassDialogBg,
        tonalElevation = 0.dp,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Rounded.EnhancedEncryption, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Text(strings.createEncryptedBackup)
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(strings.encryptedBackupDesc, style = MaterialTheme.typography.bodySmall, color = ext.mutedText)
                OutlinedTextField(
                    value = password,
                    onValueChange = {
                        password = it
                        errorText = null
                    },
                    singleLine = true,
                    visualTransformation = visual,
                    label = { Text(strings.backupPasswordLabel) },
                    trailingIcon = {
                        IconButton(onClick = { showPassword = !showPassword }) {
                            Icon(
                                imageVector = if (showPassword) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                contentDescription = null
                            )
                        }
                    },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("backup_password_input")
                )
                if (password.isNotEmpty()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        LinearProgressIndicator(
                            progress = { strengthProgress },
                            color = strengthColor,
                            trackColor = ext.border.copy(alpha = 0.4f),
                            modifier = Modifier
                                .weight(1f)
                                .height(5.dp)
                                .clip(RoundedCornerShape(999.dp))
                        )
                        Text(
                            text = strengthText,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = strengthColor
                        )
                    }
                }
                OutlinedTextField(
                    value = confirm,
                    onValueChange = {
                        confirm = it
                        errorText = null
                    },
                    singleLine = true,
                    visualTransformation = visual,
                    label = { Text(strings.confirmPasswordLabel) },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("backup_password_confirm_input")
                )
                if (errorText != null) {
                    Text(
                        text = errorText.orEmpty(),
                        style = MaterialTheme.typography.bodySmall,
                        color = ext.negative
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    when {
                        password.length < EncryptedBackupCrypto.MIN_PASSWORD_LENGTH ->
                            errorText = strings.passwordTooShortMsg
                        password != confirm ->
                            errorText = strings.passwordMismatchMsg
                        else -> onConfirmPassword(password.toCharArray())
                    }
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ),
                shape = RoundedCornerShape(999.dp),
                modifier = Modifier.testTag("backup_password_submit")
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
fun DecryptBackupDialog(
    strings: AppStrings,
    errorMessage: String?,
    onDecrypt: (CharArray) -> Unit,
    onDismiss: () -> Unit
) {
    val ext = LocalFinanceColors.current
    var password by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(26.dp),
        containerColor = ext.glassDialogBg,
        tonalElevation = 0.dp,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Rounded.Lock, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Text(strings.unlockBackupTitle)
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(strings.unlockBackupDesc, style = MaterialTheme.typography.bodySmall, color = ext.mutedText)
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    singleLine = true,
                    visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                    label = { Text(strings.backupPasswordLabel) },
                    trailingIcon = {
                        IconButton(onClick = { showPassword = !showPassword }) {
                            Icon(
                                imageVector = if (showPassword) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                contentDescription = null
                            )
                        }
                    },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("decrypt_backup_password_input")
                )
                if (!errorMessage.isNullOrBlank()) {
                    Text(
                        text = errorMessage,
                        style = MaterialTheme.typography.bodySmall,
                        color = ext.negative
                    )
                }
            }
        },
        confirmButton = {
            Button(
                enabled = password.isNotEmpty(),
                onClick = { onDecrypt(password.toCharArray()) },
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ),
                shape = RoundedCornerShape(999.dp),
                modifier = Modifier.testTag("decrypt_backup_submit")
            ) {
                Text(strings.unlockAndRestore)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(strings.cancel) }
        }
    )
}
