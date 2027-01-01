package com.example.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.rounded.Fingerprint
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.security.CryptoEncoding
import com.example.data.security.PinHasher
import com.example.domain.FinanceCalculator
import com.example.ui.components.softGlassCardBrush
import com.example.ui.components.softGlassRimBrush
import com.example.ui.components.softRoundedShadow
import com.example.ui.strings.AppStrings
import com.example.ui.theme.AppThemePalette
import com.example.ui.theme.LocalFinanceColors
import com.example.ui.theme.telemetryMonoStyle
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.ceil
import kotlin.math.roundToInt

@Composable
fun AppLockScreen(
    strings: AppStrings,
    hasPin: Boolean,
    biometricAvailable: Boolean,
    lockoutUntilEpochMs: Long,
    onVerifyPin: suspend (CharArray) -> Boolean,
    onTriggerBiometric: () -> Unit,
    onUnlocked: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = LocalFinanceColors.current
    val isBn = strings.isBengali
    var pinInput by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    var isVerifying by remember { mutableStateOf(false) }
    var nowMs by remember { mutableLongStateOf(System.currentTimeMillis()) }
    val shakeOffset = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(lockoutUntilEpochMs) {
        nowMs = System.currentTimeMillis()
        while (lockoutUntilEpochMs > System.currentTimeMillis()) {
            delay(500L)
            nowMs = System.currentTimeMillis()
        }
    }

    val remainingLockoutSec = ((lockoutUntilEpochMs - nowMs) / 1000.0)
        .let { if (it > 0.0) ceil(it).toLong() else 0L }
    val isLockedOut = remainingLockoutSec > 0L

    fun triggerErrorShake(msg: String) {
        errorMsg = msg
        pinInput = ""
        scope.launch {
            val pattern = listOf(-14f, 14f, -10f, 10f, -5f, 0f)
            pattern.forEach { target ->
                shakeOffset.animateTo(target, animationSpec = tween(durationMillis = 45))
            }
        }
    }

    fun submitDigit(digit: String) {
        if (!hasPin || isLockedOut || isVerifying || pinInput.length >= PinHasher.MAX_PIN_LENGTH) return
        errorMsg = null
        val next = pinInput + digit
        pinInput = next
        if (next.length == PinHasher.MAX_PIN_LENGTH) {
            isVerifying = true
            val chars = next.toCharArray()
            scope.launch {
                val ok = try {
                    onVerifyPin(chars)
                } finally {
                    CryptoEncoding.wipe(chars)
                    isVerifying = false
                }
                if (ok) {
                    pinInput = ""
                    onUnlocked()
                } else {
                    triggerErrorShake(strings.wrongPinMsg)
                }
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding(),
        contentAlignment = Alignment.Center
    ) {
        val bgColorFilter = remember(ext.palette) {
            if (ext.palette == AppThemePalette.SLATE_BLUE) {
                ColorFilter.colorMatrix(ColorMatrix().apply { setToSaturation(0.06f) })
            } else {
                null
            }
        }
        Image(
            painter = painterResource(
                id = if (ext.isDark) R.drawable.img_app_bg_dark else R.drawable.img_app_bg_light
            ),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            colorFilter = bgColorFilter,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            ext.backdropVeilTop.copy(alpha = (ext.backdropVeilTop.alpha + 0.16f).coerceAtMost(0.84f)),
                            ext.backdropVeilMid.copy(alpha = (ext.backdropVeilMid.alpha + 0.14f).coerceAtMost(0.76f)),
                            ext.backdropVeilBottom.copy(alpha = (ext.backdropVeilBottom.alpha + 0.16f).coerceAtMost(0.86f))
                        )
                    )
                )
        )

        val cardShape = RoundedCornerShape(28.dp)
        Column(
            modifier = Modifier
                .widthIn(max = 380.dp)
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .softRoundedShadow(
                    cornerRadius = 28.dp,
                    color = ext.glassShadowSpot,
                    elevation = 10.dp,
                    maxAlpha = if (ext.isDark) 0.34f else 0.10f,
                    offsetY = 4.dp
                )
                .clip(cardShape)
                .background(softGlassCardBrush(ext.isDark))
                .border(0.9.dp, softGlassRimBrush(ext.isDark), cardShape)
                .padding(horizontal = 20.dp, vertical = 20.dp)
                .testTag("app_lock_screen"),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Image(
                painter = painterResource(id = R.drawable.salarix_icon_fg),
                contentDescription = strings.unlockPromptTitle,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(56.dp)
                    .softRoundedShadow(
                        cornerRadius = 16.dp,
                        color = ext.burgundy,
                        elevation = 5.dp,
                        maxAlpha = if (ext.isDark) 0.28f else 0.10f,
                        offsetY = 2.dp
                    )
                    .clip(RoundedCornerShape(16.dp))
                    .border(0.9.dp, softGlassRimBrush(ext.isDark), RoundedCornerShape(16.dp))
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = strings.unlockPromptTitle,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = strings.unlockPromptSubtitle,
                style = MaterialTheme.typography.bodySmall,
                color = ext.mutedText,
                textAlign = TextAlign.Center
            )

            if (hasPin) {
                Spacer(modifier = Modifier.height(16.dp))
                Row(
                    modifier = Modifier.offset { IntOffset(shakeOffset.value.roundToInt(), 0) },
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    repeat(PinHasher.MAX_PIN_LENGTH) { idx ->
                        val filled = idx < pinInput.length
                        Box(
                            modifier = Modifier
                                .size(14.dp)
                                .clip(CircleShape)
                                .background(
                                    if (filled) MaterialTheme.colorScheme.primary
                                    else ext.border.copy(alpha = 0.45f)
                                )
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            val statusText = when {
                isLockedOut -> strings.unlockWaitSeconds(remainingLockoutSec)
                errorMsg != null -> errorMsg
                else -> null
            }
            Box(modifier = Modifier.height(20.dp), contentAlignment = Alignment.Center) {
                if (statusText != null) {
                    Text(
                        text = statusText,
                        style = MaterialTheme.typography.bodySmall,
                        color = ext.negative,
                        fontWeight = FontWeight.Medium,
                        textAlign = TextAlign.Center
                    )
                }
            }

            if (hasPin) {
                Spacer(modifier = Modifier.height(10.dp))
                val rows = listOf(
                    listOf("1", "2", "3"),
                    listOf("4", "5", "6"),
                    listOf("7", "8", "9")
                )
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    rows.forEach { row ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            row.forEach { digit ->
                                PinKeyButton(
                                    label = if (isBn) FinanceCalculator.toBanglaDigits(digit) else digit,
                                    enabled = !isLockedOut && !isVerifying,
                                    onClick = { submitDigit(digit) },
                                    testTag = "lock_pin_key_$digit"
                                )
                            }
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (biometricAvailable) {
                            Box(
                                modifier = Modifier
                                    .size(64.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f))
                                    .clickable { onTriggerBiometric() }
                                    .testTag("lock_biometric_key"),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Fingerprint,
                                    contentDescription = strings.useBiometricButton,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                        } else {
                            Spacer(modifier = Modifier.size(64.dp))
                        }

                        PinKeyButton(
                            label = if (isBn) FinanceCalculator.toBanglaDigits("0") else "0",
                            enabled = !isLockedOut && !isVerifying,
                            onClick = { submitDigit("0") },
                            testTag = "lock_pin_key_0"
                        )

                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .clip(CircleShape)
                                .clickable(enabled = pinInput.isNotEmpty() && !isLockedOut && !isVerifying) {
                                    pinInput = pinInput.dropLast(1)
                                    errorMsg = null
                                }
                                .testTag("lock_pin_backspace"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.Backspace,
                                contentDescription = "Backspace",
                                tint = if (pinInput.isNotEmpty()) MaterialTheme.colorScheme.onSurface else ext.mutedText.copy(alpha = 0.4f),
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }
            } else if (biometricAvailable) {
                Spacer(modifier = Modifier.height(14.dp))
                OutlinedButton(
                    onClick = onTriggerBiometric,
                    shape = RoundedCornerShape(999.dp),
                    border = BorderStroke(1.dp, softGlassRimBrush(ext.isDark)),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = MaterialTheme.colorScheme.primary.copy(alpha = if (ext.isDark) 0.16f else 0.08f)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("lock_biometric_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Fingerprint,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = strings.useBiometricButton,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

@Composable
private fun PinKeyButton(
    label: String,
    enabled: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    val ext = LocalFinanceColors.current
    Surface(
        onClick = onClick,
        enabled = enabled,
        shape = CircleShape,
        color = ext.glassInputBg,
        border = BorderStroke(0.75.dp, ext.border.copy(alpha = 0.55f)),
        modifier = Modifier
            .size(64.dp)
            .testTag(testTag)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = label,
                style = telemetryMonoStyle(false, 22f).copy(fontSize = 22.sp),
                fontWeight = FontWeight.SemiBold,
                color = if (enabled) MaterialTheme.colorScheme.onSurface else ext.mutedText.copy(alpha = 0.45f)
            )
        }
    }
}
