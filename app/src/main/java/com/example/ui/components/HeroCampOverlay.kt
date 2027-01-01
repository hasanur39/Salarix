package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.strings.AppStrings
import com.example.ui.theme.LocalFinanceColors
import kotlinx.coroutines.isActive
import kotlin.math.roundToInt

private val HeroOverlayShape = RoundedCornerShape(26.dp)

/**
 * Cozy pixel-art camper animation overlay clipped strictly to the Hero balance card.
 *
 * Timeline (~13.5 s):
 * 0.00–0.08  Theme-adaptive cracked frosted glass overlay fades in
 * 0.08–0.24  Character walks in from left carrying tent/supply pack
 * 0.24–0.36  Sets down crate & unfolds glowing white tent with puff
 * 0.36–0.47  Steps right & lights glowing spirit campfire ring
 * 0.47–0.84  Sits by fire, looks UP at user, asks to add today's expenses (BN + EN)
 * 0.84–0.93  Packs camp & walks back off left edge
 * 0.93–1.00  Frosted glass overlay dissolves and vanishes cleanly
 */
@Composable
fun HeroCampOverlay(
    strings: AppStrings,
    onAddExpenseClick: () -> Unit,
    onFinished: () -> Unit,
    modifier: Modifier = Modifier,
    playKey: Int = 0
) {
    val ext = LocalFinanceColors.current
    val currentOnFinished by rememberUpdatedState(onFinished)
    var progress by remember(playKey) { mutableFloatStateOf(0f) }
    var timeSec by remember(playKey) { mutableFloatStateOf(0f) }

    // Drive timeline from monotonic frame clock so Battery Saver / 0x animator scale
    // on other devices never skips the animation in a single frame.
    LaunchedEffect(playKey) {
        val durationSec = 13.5f
        val startNanos = withFrameNanos { it }
        var finished = false
        while (isActive && !finished) {
            withFrameNanos { frameNanos ->
                val elapsed = ((frameNanos - startNanos) / 1_000_000_000f).coerceAtLeast(0f)
                timeSec = elapsed
                val nextProgress = (elapsed / durationSec).coerceIn(0f, 1f)
                progress = nextProgress
                if (nextProgress >= 1f) {
                    finished = true
                }
            }
        }
        if (finished) {
            currentOnFinished()
        }
    }

    val p = progress
    val palette = resolveCampPalette(isDark = ext.isDark, progress = p, appPalette = ext.palette)

    val overlayAlpha = when {
        p < 0.08f -> (p / 0.08f).coerceIn(0f, 1f)
        p > 0.92f -> (1f - (p - 0.92f) / 0.08f).coerceIn(0f, 1f)
        else -> 1f
    }

    val showReminderBubble = p in 0.48f..0.84f
    val mouthTalking = showReminderBubble && ((timeSec * 6f).toInt() % 2 == 0)
    val lookUpProgress = when {
        p in 0.46f..0.51f -> ((p - 0.46f) / 0.05f).coerceIn(0f, 1f)
        p in 0.51f..0.83f -> 1f
        p in 0.83f..0.87f -> (1f - (p - 0.83f) / 0.04f).coerceIn(0f, 1f)
        else -> 0f
    }

    // Character poses & x-fraction (relative to hero card width)
    val (charXFrac, pose, facingRight) = when {
        p < 0.08f -> Triple(-0.10f, CamperPose.WALK_CARRY, true)
        p < 0.24f -> {
            val t = ((p - 0.08f) / 0.16f).coerceIn(0f, 1f)
            Triple(-0.10f + t * 0.31f, CamperPose.WALK_CARRY, true)
        }
        p < 0.36f -> Triple(0.21f, CamperPose.SET_CAMP, true)
        p < 0.45f -> {
            val t = ((p - 0.36f) / 0.09f).coerceIn(0f, 1f)
            Triple(0.21f + t * 0.14f, CamperPose.WALK_EMPTY, true)
        }
        p < 0.47f -> Triple(0.35f, CamperPose.SET_CAMP, true)
        p < 0.84f -> Triple(0.35f, CamperPose.LOOK_UP_TALK, true)
        p < 0.88f -> {
            val t = ((p - 0.84f) / 0.04f).coerceIn(0f, 1f)
            Triple(0.35f - t * 0.14f, CamperPose.WALK_EMPTY, false)
        }
        p < 0.94f -> {
            val t = ((p - 0.88f) / 0.06f).coerceIn(0f, 1f)
            Triple(0.21f - t * 0.33f, CamperPose.WALK_CARRY, false)
        }
        else -> Triple(-0.12f, CamperPose.WALK_CARRY, false)
    }

    val tentScale = when {
        p < 0.25f -> 0f
        p < 0.32f -> ((p - 0.25f) / 0.07f).coerceIn(0f, 1f)
        p < 0.87f -> 1f
        p < 0.91f -> (1f - (p - 0.87f) / 0.04f).coerceIn(0f, 1f)
        else -> 0f
    }
    val tentBurstProgress = ((p - 0.25f) / 0.08f).coerceIn(0f, 1f)

    val fireScale = when {
        p < 0.44f -> 0f
        p < 0.49f -> ((p - 0.44f) / 0.05f).coerceIn(0f, 1f)
        p < 0.84f -> 1f
        p < 0.87f -> (1f - (p - 0.84f) / 0.03f).coerceIn(0f, 1f)
        else -> 0f
    }
    val fireBurstProgress = ((p - 0.44f) / 0.06f).coerceIn(0f, 1f)

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .clip(HeroOverlayShape)
            .testTag("hero_camp_overlay")
    ) {
        val cardWidthDp = maxWidth
        val cardHeightDp = maxHeight

        // Main frosted cracked-glass + pixel camp Canvas
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cornerPx = 26.dp.toPx()
            val groundY = size.height * 0.86f
            val px = (size.height / 44f).coerceIn(2.6.dp.toPx(), 4.2.dp.toPx())

            // Theme- & animation-phase-reactive cracked frosted glass backdrop
            drawFrostedCrackedGlass(
                palette = palette,
                alpha = overlayAlpha,
                timeSec = timeSec,
                cornerRadiusPx = cornerPx
            )

            // Tiny supply crate on far left behind the tent
            drawSupplyCrate(
                centerX = size.width * 0.058f,
                groundY = groundY + px * 0.4f,
                px = px * 1.15f,
                scale = tentScale,
                alpha = overlayAlpha
            )

            // Cozy white glowing pixel tent (scaled taller than the camper)
            drawPixelTent(
                centerX = size.width * 0.185f,
                groundY = groundY + px * 0.1f,
                px = px * 1.15f,
                scale = tentScale,
                alpha = overlayAlpha,
                timeSec = timeSec
            )
            if (p in 0.25f..0.34f) {
                drawCampBurst(
                    centerX = size.width * 0.185f,
                    centerY = groundY - px * 6.5f,
                    radius = px * 13f,
                    progress = tentBurstProgress,
                    color = palette.sparkleColor
                )
            }

            // Glowing spirit campfire ring
            drawSpiritCampfire(
                centerX = size.width * 0.465f,
                groundY = groundY + px * 0.5f,
                px = px * 1.08f,
                scale = fireScale,
                palette = palette,
                timeSec = timeSec,
                alpha = overlayAlpha
            )
            if (p in 0.44f..0.50f) {
                drawCampBurst(
                    centerX = size.width * 0.465f,
                    centerY = groundY - px * 2f,
                    radius = px * 9.5f,
                    progress = fireBurstProgress,
                    color = palette.flameMid
                )
            }

            // Expressive pixel-art camper character
            drawCamperCharacter(
                centerX = size.width * charXFrac,
                groundY = groundY + px * 0.2f,
                px = px,
                pose = pose,
                facingRight = facingRight,
                timeSec = timeSec,
                alpha = overlayAlpha,
                lookUpProgress = lookUpProgress,
                mouthOpen = mouthTalking
            )
        }

        // Speech bubble #1: Reminder in Bangla & English + quick Add Expense pill
        AnimatedVisibility(
            visible = showReminderBubble,
            enter = fadeIn(tween(220)) + scaleIn(
                initialScale = 0.72f,
                transformOrigin = TransformOrigin(0.1f, 0.9f),
                animationSpec = spring(stiffness = Spring.StiffnessMediumLow, dampingRatio = 0.72f)
            ),
            exit = fadeOut(tween(180)) + scaleOut(targetScale = 0.85f),
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(top = 12.dp, end = 48.dp, start = 10.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = palette.bubbleBg,
                border = BorderStroke(1.2.dp, palette.bubbleBorder),
                shadowElevation = 6.dp,
                modifier = Modifier.widthIn(max = (cardWidthDp * 0.64f).coerceAtLeast(150.dp))
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = strings.campReminderBn,
                        style = MaterialTheme.typography.labelLarge,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = palette.bubbleTextPrimary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = strings.campReminderEn,
                        style = MaterialTheme.typography.labelSmall,
                        fontSize = 10.5.sp,
                        color = palette.bubbleTextSecondary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(999.dp))
                            .background(MaterialTheme.colorScheme.primary)
                            .clickable(onClick = onAddExpenseClick)
                            .padding(horizontal = 10.dp, vertical = 5.dp)
                            .testTag("hero_camp_add_expense")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = strings.campAddExpense,
                                style = MaterialTheme.typography.labelSmall,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimary,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }

        // Crisp translucent close/dismiss button in top-right (matching the reference video's ×)
        IconButton(
            onClick = onFinished,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .size(48.dp)
                .testTag("hero_camp_dismiss")
        ) {
            Box(
                modifier = Modifier
                    .size(26.dp)
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = if (ext.isDark) 0.48f else 0.34f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = strings.campDismissDesc,
                    tint = Color.White,
                    modifier = Modifier.size(15.dp)
                )
            }
        }
    }
}
