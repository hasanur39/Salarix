package com.example.ui.components

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.indication
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.scale
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.FinanceCalculator
import com.example.ui.theme.BurgundyDeep
import com.example.ui.theme.BurgundyMid
import com.example.ui.theme.BurgundyRich
import com.example.ui.theme.ChampagneBright
import com.example.ui.theme.ChampagneGoldAccent
import com.example.ui.theme.ChampagnePeach
import com.example.ui.theme.ChampagneSoft
import com.example.ui.theme.ChartPalette
import com.example.ui.theme.GlassDarkBottom
import com.example.ui.theme.GlassDarkInnerBottom
import com.example.ui.theme.GlassDarkInnerTop
import com.example.ui.theme.GlassDarkRimEnd
import com.example.ui.theme.GlassDarkRimStart
import com.example.ui.theme.GlassDarkTop
import com.example.ui.theme.GlassLightBottom
import com.example.ui.theme.GlassLightInnerBottom
import com.example.ui.theme.GlassLightInnerTop
import com.example.ui.theme.GlassLightRimEnd
import com.example.ui.theme.GlassLightRimStart
import com.example.ui.theme.GlassLightTop
import com.example.ui.theme.HeroObsidianDeep
import com.example.ui.theme.HeroShimmerBurgundy
import com.example.ui.theme.HeroShimmerRose
import com.example.ui.theme.LocalFinanceColors
import com.example.ui.theme.NegativeChampagneTint
import com.example.ui.theme.NegativeCrimson
import com.example.ui.theme.RoseTerracotta
import com.example.ui.theme.telemetryMonoStyle
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.roundToLong
import kotlin.math.sin

@Immutable
data class ScreenLayoutInfo(
    val isWide: Boolean = false,
    val isNarrow: Boolean = false,
    val isExtraNarrow: Boolean = false
)

val LocalScreenLayout = compositionLocalOf { ScreenLayoutInfo() }

// Cached static brushes & shapes to prevent per-frame allocations during scrolling
private val HeroShape = RoundedCornerShape(28.dp)
private val CardShape = RoundedCornerShape(24.dp)
private val ActionTileShape = RoundedCornerShape(18.dp)
private val StatBoxShape = RoundedCornerShape(16.dp)
private val InputBoxShape = RoundedCornerShape(14.dp)
private val PillShape = RoundedCornerShape(999.dp)

private val HeroGradientBrush = Brush.linearGradient(
    colors = listOf(HeroObsidianDeep, BurgundyDeep, HeroShimmerBurgundy, HeroShimmerRose)
)
private val HeroRimBrush = Brush.linearGradient(
    colors = listOf(ChampagneBright.copy(alpha = 0.62f), ChampagneGoldAccent.copy(alpha = 0.34f), BurgundyDeep.copy(alpha = 0.55f))
)
private val DarkCardSheenBrush = Brush.verticalGradient(listOf(GlassDarkTop, GlassDarkBottom))
private val LightCardSheenBrush = Brush.verticalGradient(listOf(GlassLightTop, GlassLightBottom))
private val DarkGlassRimBrush = Brush.linearGradient(listOf(GlassDarkRimStart, GlassDarkRimEnd))
private val LightGlassRimBrush = Brush.linearGradient(listOf(GlassLightRimStart, GlassLightRimEnd))
private val DarkInnerGlassBrush = Brush.verticalGradient(listOf(GlassDarkInnerTop, GlassDarkInnerBottom))
private val LightInnerGlassBrush = Brush.verticalGradient(listOf(GlassLightInnerTop, GlassLightInnerBottom))
private val DarkButtonBrush = Brush.horizontalGradient(listOf(ChampagnePeach, Color(0xFFF3B38F)))
private val LightButtonBrush = Brush.horizontalGradient(listOf(BurgundyDeep, BurgundyRich, Color(0xFF96373B)))
private val DarkBadgeBrush = Brush.linearGradient(listOf(ChampagnePeach, RoseTerracotta))
private val LightBadgeBrush = Brush.linearGradient(listOf(BurgundyDeep, BurgundyMid))
private val RingSweepBrush = Brush.sweepGradient(listOf(ChampagneBright, ChampagnePeach, RoseTerracotta, ChampagneBright))
private val BarIncomeBrush = Brush.verticalGradient(listOf(RoseTerracotta, BurgundyDeep))
private val BarExpenseBrush = Brush.verticalGradient(listOf(ChampagnePeach, NegativeCrimson.copy(alpha = 0.85f)))
private val OtTiffinBrush = Brush.verticalGradient(listOf(ChampagnePeach, RoseTerracotta))
private val OtNoTiffinBrush = Brush.verticalGradient(listOf(BurgundyMid, BurgundyDeep))
private val HeroChipBg = Color(0xFF3A0B0F).copy(alpha = 0.34f)
private val HeroChipBorderBrush = Brush.linearGradient(
    listOf(ChampagneBright.copy(alpha = 0.44f), ChampagnePeach.copy(alpha = 0.16f))
)
private val HeroOrbDarkCenter = Color(0xFF360A0D).copy(alpha = 0.65f)
private val HeroOrbLightCenter = ChampagnePeach.copy(alpha = 0.62f)
private val HeroGlassSheenCenter = Color.White.copy(alpha = 0.14f)
private val PillNegBg = Color(0x52C92A42)
private val PillPosBg = Color(0xFF3B0C10).copy(alpha = 0.34f)

fun softGlassCardBrush(isDark: Boolean): Brush = if (isDark) DarkCardSheenBrush else LightCardSheenBrush
fun softGlassRimBrush(isDark: Boolean): Brush = if (isDark) DarkGlassRimBrush else LightGlassRimBrush
fun softInnerGlassBrush(isDark: Boolean): Brush = if (isDark) DarkInnerGlassBrush else LightInnerGlassBrush

private val ShadowLayerSpreadFactors = floatArrayOf(1.0f, 0.78f, 0.56f, 0.36f, 0.20f, 0.08f)
private val ShadowLayerAlphaWeights = floatArrayOf(0.06f, 0.09f, 0.14f, 0.20f, 0.24f, 0.27f)

/**
 * Pure Canvas feathered rounded drop shadow.
 * Avoids Android HWUI RenderNode elevation bounding-box artifacts on translucent glass cards.
 */
fun Modifier.softRoundedShadow(
    cornerRadius: Dp,
    color: Color,
    elevation: Dp = 8.dp,
    maxAlpha: Float = 0.09f,
    offsetY: Dp = 3.dp
): Modifier = if (elevation <= 0.dp || maxAlpha <= 0f) {
    this
} else {
    this.drawWithCache {
        val elevPx = elevation.toPx()
        val yShiftPx = offsetY.toPx()
        val baseRadiusPx = cornerRadius.toPx().coerceAtMost(minOf(size.width, size.height) / 2f)
        val count = ShadowLayerSpreadFactors.size
        val topLefts = Array(count) { i ->
            val spread = elevPx * ShadowLayerSpreadFactors[i]
            val yRatio = 1f - i / count.toFloat() * 0.45f
            Offset(-spread, -spread * 0.45f + yShiftPx * yRatio)
        }
        val sizes = Array(count) { i ->
            val spread = elevPx * ShadowLayerSpreadFactors[i]
            Size(size.width + spread * 2f, size.height + spread * 1.45f)
        }
        val radii = Array(count) { i ->
            val spread = elevPx * ShadowLayerSpreadFactors[i]
            val c = (baseRadiusPx + spread * 0.78f).coerceAtLeast(0f)
            CornerRadius(c, c)
        }
        val colors = Array(count) { i ->
            val a = (color.alpha * maxAlpha * ShadowLayerAlphaWeights[i]).coerceIn(0f, 1f)
            color.copy(alpha = a)
        }
        onDrawBehind {
            for (i in 0 until count) {
                drawRoundRect(
                    color = colors[i],
                    topLeft = topLefts[i],
                    size = sizes[i],
                    cornerRadius = radii[i]
                )
            }
        }
    }
}

@Composable
fun AutoFitAmountText(
    text: String,
    style: TextStyle,
    color: Color,
    modifier: Modifier = Modifier,
    minFontSize: TextUnit = 10.sp,
    textAlign: TextAlign = TextAlign.Start,
    fontWeight: FontWeight? = style.fontWeight
) {
    val textMeasurer = rememberTextMeasurer()
    val baseStyle = style.copy(
        color = color,
        fontWeight = fontWeight,
        letterSpacing = if (text.any { it in '\u0980'..'\u09FF' }) 0.sp else style.letterSpacing
    )
    BoxWithConstraints(
        modifier = modifier,
        contentAlignment = when (textAlign) {
            TextAlign.End -> Alignment.CenterEnd
            TextAlign.Center -> Alignment.Center
            else -> Alignment.CenterStart
        }
    ) {
        val maxPx = constraints.maxWidth
        val fittedStyle = remember(text, baseStyle, maxPx, minFontSize) {
            if (maxPx <= 0 || maxPx == Constraints.Infinity) {
                baseStyle
            } else {
                val startSp = if (baseStyle.fontSize.isSp) baseStyle.fontSize.value else 16f
                val minSp = minFontSize.value.coerceAtMost(startSp)
                var currentSp = startSp
                var chosen: TextStyle? = null
                while (currentSp >= minSp) {
                    val candidate = baseStyle.copy(
                        fontSize = currentSp.sp,
                        lineHeight = (currentSp * 1.18f).sp
                    )
                    val measured = textMeasurer.measure(
                        text = AnnotatedString(text),
                        style = candidate,
                        maxLines = 1,
                        softWrap = false
                    )
                    if (measured.size.width <= maxPx) {
                        chosen = candidate
                        break
                    }
                    currentSp -= if (currentSp <= 14f) 0.5f else 1f
                }
                chosen ?: baseStyle.copy(fontSize = minSp.sp, lineHeight = (minSp * 1.18f).sp)
            }
        }
        Text(
            text = text,
            style = fittedStyle,
            color = color,
            textAlign = textAlign,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Clip
        )
    }
}

@Composable
fun EspressoHeroCard(
    kicker: String,
    amountText: String,
    isNegative: Boolean,
    pillText: String,
    modifier: Modifier = Modifier,
    isHeadlineText: Boolean = false,
    runwayFraction: Float? = null,
    runwayCaption: String? = null,
    showBottomChips: Boolean = true,
    trailingContent: (@Composable () -> Unit)? = null,
    bottomChips: @Composable RowScope.() -> Unit
) {
    val ext = LocalFinanceColors.current
    val compactHero = LocalScreenLayout.current.isNarrow
    val hasBengaliKicker = kicker.any { it in '\u0980'..'\u09FF' }
    Box(
        modifier = modifier
            .fillMaxWidth()
            .softRoundedShadow(
                cornerRadius = 26.dp,
                color = if (ext.isDark) ext.glassShadowSpot else BurgundyDeep,
                elevation = 10.dp,
                maxAlpha = if (ext.isDark) 0.30f else 0.12f,
                offsetY = 4.dp
            )
            .clip(HeroShape)
            .background(HeroGradientBrush)
            .border(0.9.dp, HeroRimBrush, HeroShape)
            .drawWithCache {
                val glowCenter = Offset(size.width * 0.92f, size.height * 0.08f)
                val glowRadius = size.width * 0.65f
                val glowBrush = Brush.radialGradient(
                    colors = listOf(HeroOrbLightCenter.copy(alpha = 0.24f), Color.Transparent),
                    center = glowCenter,
                    radius = glowRadius
                )
                val specLine = Brush.linearGradient(
                    colors = listOf(Color.Transparent, ChampagneGoldAccent.copy(alpha = 0.22f), Color.Transparent)
                )
                onDrawBehind {
                    drawCircle(brush = glowBrush, center = glowCenter, radius = glowRadius)
                    drawLine(
                        brush = specLine,
                        start = Offset(0f, 0.5.dp.toPx()),
                        end = Offset(size.width, 0.5.dp.toPx()),
                        strokeWidth = 1.dp.toPx()
                    )
                }
            }
            .padding(horizontal = 12.dp, vertical = 10.dp)
    ) {
        CompositionLocalProvider(LocalContentColor provides ChampagneBright) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = kicker,
                    style = MaterialTheme.typography.labelSmall,
                    color = ChampagnePeach.copy(alpha = 0.92f),
                    letterSpacing = if (hasBengaliKicker) 0.sp else 0.35.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(3.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        val amountColor = if (isNegative) NegativeChampagneTint else ChampagneBright
                        if (isHeadlineText) {
                            Text(
                                text = amountText,
                                style = MaterialTheme.typography.headlineMedium,
                                color = amountColor,
                                maxLines = 3,
                                overflow = TextOverflow.Clip
                            )
                        } else {
                            AutoFitAmountText(
                                text = amountText,
                                style = if (compactHero) MaterialTheme.typography.headlineLarge else MaterialTheme.typography.displayLarge,
                                color = amountColor,
                                minFontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        Spacer(modifier = Modifier.height(5.dp))
                        val pillBg = if (isNegative) PillNegBg else PillPosBg
                        val pillBorder = if (isNegative) {
                            NegativeChampagneTint.copy(alpha = 0.65f)
                        } else {
                            ChampagneGoldAccent.copy(alpha = 0.50f)
                        }
                        Surface(
                            color = pillBg,
                            shape = PillShape,
                            border = BorderStroke(1.dp, pillBorder)
                        ) {
                            Text(
                                text = pillText,
                                style = MaterialTheme.typography.labelSmall,
                                color = ChampagneSoft,
                                fontWeight = FontWeight.Bold,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                            )
                        }
                    }
                    if (trailingContent != null) {
                        Spacer(modifier = Modifier.width(if (compactHero) 6.dp else 8.dp))
                        trailingContent()
                    }
                }
                if (runwayFraction != null) {
                    Spacer(modifier = Modifier.height(8.dp))
                    val animFrac by animateFloatAsState(
                        targetValue = runwayFraction.coerceIn(0f, 1f),
                        animationSpec = spring(stiffness = 220f),
                        label = "hero_runway"
                    )
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(5.5.dp)
                                .clip(PillShape)
                                .background(Color.Black.copy(alpha = 0.28f))
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(animFrac.coerceAtLeast(0.02f))
                                    .fillMaxHeight()
                                    .clip(PillShape)
                                    .background(
                                        Brush.horizontalGradient(
                                            if (isNegative) {
                                                listOf(NegativeChampagneTint, NegativeCrimson)
                                            } else {
                                                listOf(ChampagneGoldAccent, ChampagneBright)
                                            }
                                        )
                                    )
                            )
                        }
                        if (!runwayCaption.isNullOrBlank()) {
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                text = runwayCaption,
                                style = telemetryMonoStyle(hasBengaliKicker, 10f),
                                color = ChampagnePeach.copy(alpha = 0.88f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
                if (showBottomChips) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        content = bottomChips
                    )
                }
            }
        }
    }
}

@Composable
fun RowScope.HeroChip(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .weight(1f)
            .clip(StatBoxShape)
            .background(HeroChipBg)
            .border(1.dp, HeroChipBorderBrush, StatBoxShape)
            .padding(horizontal = 7.dp, vertical = 4.5.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, lineHeight = 13.sp),
            color = ChampagnePeach.copy(alpha = 0.88f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.height(1.dp))
        AutoFitAmountText(
            text = value,
            style = MaterialTheme.typography.titleSmall,
            color = ChampagneBright,
            fontWeight = FontWeight.Bold,
            minFontSize = 8.5.sp,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
fun WarmCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    animateSize: Boolean = false,
    horizontalPadding: Dp = 10.dp,
    verticalPadding: Dp = 8.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    val ext = LocalFinanceColors.current
    val sheenBrush = softGlassCardBrush(ext.isDark)
    val rimBrush = softGlassRimBrush(ext.isDark)
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val pressScale by animateFloatAsState(
        targetValue = if (pressed && onClick != null) 0.985f else 1f,
        animationSpec = spring(stiffness = 500f),
        label = "card_press_scale"
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .scale(pressScale)
            .softRoundedShadow(
                cornerRadius = 22.dp,
                color = ext.glassShadowSpot,
                elevation = 6.dp,
                maxAlpha = if (ext.isDark) 0.24f else 0.06f,
                offsetY = 2.5.dp
            )
            .clip(CardShape)
            .background(sheenBrush)
            .border(0.85.dp, rimBrush, CardShape)
            .let { m ->
                if (onClick != null) {
                    m.clickable(
                        interactionSource = interactionSource,
                        indication = androidx.compose.material3.ripple(),
                        onClick = onClick
                    )
                } else m
            }
            .let { m -> if (animateSize) m.animateContentSize(animationSpec = spring(stiffness = 380f)) else m }
            .padding(horizontal = horizontalPadding, vertical = verticalPadding)
    ) {
        CompositionLocalProvider(LocalContentColor provides MaterialTheme.colorScheme.onSurface) {
            content()
        }
    }
}

@Composable
fun SilkGradientButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    enabled: Boolean = true
) {
    val ext = LocalFinanceColors.current
    val brush = if (ext.isDark) DarkButtonBrush else LightButtonBrush
    val contentColor = if (ext.isDark) BurgundyDeep else ChampagneBright
    val buttonElevation = if (enabled) 7.dp else 0.dp
    Button(
        onClick = onClick,
        enabled = enabled,
        shape = PillShape,
        elevation = null,
        colors = ButtonDefaults.buttonColors(
            containerColor = Color.Transparent,
            contentColor = contentColor
        ),
        contentPadding = PaddingValues(0.dp),
        modifier = modifier.softRoundedShadow(
            cornerRadius = 999.dp,
            color = if (ext.isDark) ext.glassShadowSpot else BurgundyDeep,
            elevation = buttonElevation,
            maxAlpha = if (ext.isDark) 0.28f else 0.14f,
            offsetY = 3.dp
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(PillShape)
                .background(brush)
                .border(
                    width = 1.dp,
                    brush = Brush.verticalGradient(
                        listOf(
                            Color.White.copy(alpha = if (ext.isDark) 0.50f else 0.32f),
                            Color.Transparent
                        )
                    ),
                    shape = PillShape
                )
                .padding(horizontal = 14.dp, vertical = 7.dp),
            contentAlignment = Alignment.Center
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                if (icon != null) {
                    Icon(icon, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                }
                Text(
                    text = text,
                    style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp),
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

/**
 * Sleek compact action button with a small visual pill (default 31.dp high)
 * wrapped in a 48.dp minimum interactive touch target.
 */
@Composable
fun CompactActionButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    containerColor: Color = MaterialTheme.colorScheme.primary,
    contentColor: Color = MaterialTheme.colorScheme.onPrimary,
    borderColor: Color? = null,
    borderWidth: Dp = 0.9.dp,
    shape: Shape = RoundedCornerShape(10.dp),
    visualHeight: Dp = 31.dp,
    horizontalPadding: Dp = 11.dp,
    fillWidth: Boolean = false,
    enabled: Boolean = true,
    iconContentDescription: String? = null
) {
    val interactionSource = remember { MutableInteractionSource() }
    val alpha = if (enabled) 1f else 0.45f
    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = enabled,
                role = Role.Button,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Row(
            modifier = Modifier
                .then(if (fillWidth) Modifier.fillMaxWidth() else Modifier)
                .height(visualHeight)
                .clip(shape)
                .background(containerColor.copy(alpha = containerColor.alpha * alpha))
                .then(
                    if (borderColor != null) {
                        Modifier.border(borderWidth, borderColor.copy(alpha = borderColor.alpha * alpha), shape)
                    } else {
                        Modifier
                    }
                )
                .indication(
                    interactionSource = interactionSource,
                    indication = androidx.compose.material3.ripple(bounded = true, color = contentColor)
                )
                .padding(horizontal = horizontalPadding),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = iconContentDescription,
                    tint = contentColor.copy(alpha = contentColor.alpha * alpha),
                    modifier = Modifier.size(14.dp)
                )
                if (text.isNotEmpty()) {
                    Spacer(modifier = Modifier.width(5.dp))
                }
            }
            if (text.isNotEmpty()) {
                Text(
                    text = text,
                    style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.5.sp),
                    fontWeight = FontWeight.SemiBold,
                    color = contentColor.copy(alpha = contentColor.alpha * alpha),
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun CardSectionHeader(
    icon: ImageVector,
    title: String,
    iconTint: Color? = null,
    iconContainerColor: Color? = null,
    trailing: (@Composable () -> Unit)? = null
) {
    val ext = LocalFinanceColors.current
    val resolvedTint = iconTint ?: MaterialTheme.colorScheme.primary
    val resolvedContainer = iconContainerColor ?: ext.softSurface.copy(alpha = if (ext.isDark) 0.75f else 0.85f)
    val iconShape = RoundedCornerShape(10.dp)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(28.dp)
                .clip(iconShape)
                .background(resolvedContainer),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = resolvedTint,
                modifier = Modifier.size(15.dp)
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f)
        )
        if (trailing != null) {
            trailing()
        }
    }
}

@Composable
fun MiniStatBox(
    label: String,
    value: String,
    valueColor: Color = MaterialTheme.colorScheme.onSurface,
    containerColor: Color = Color.Transparent,
    modifier: Modifier = Modifier
) {
    val ext = LocalFinanceColors.current
    val resolvedBg = if (containerColor == Color.Transparent) {
        ext.softSurface.copy(alpha = if (ext.isDark) 0.45f else 0.55f)
    } else containerColor
    Column(
        modifier = modifier
            .clip(StatBoxShape)
            .background(resolvedBg)
            .border(0.7.dp, ext.border.copy(alpha = 0.55f), StatBoxShape)
            .padding(horizontal = 9.dp, vertical = 7.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = ext.mutedText,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.height(2.dp))
        AutoFitAmountText(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            color = valueColor,
            fontWeight = FontWeight.Bold,
            minFontSize = 8.5.sp,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

/**
 * Instant-themed soft-glass text input backed by BasicTextField.
 * Avoids Material 3 OutlinedTextField's internal container/border color animation lag on theme switches.
 */
@Composable
fun GlassTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    leadingIcon: ImageVector? = null,
    singleLine: Boolean = true,
    minLines: Int = 1,
    maxLines: Int = if (singleLine) 1 else Int.MAX_VALUE,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    textStyle: TextStyle = MaterialTheme.typography.bodyMedium,
    textAlign: TextAlign = TextAlign.Start,
    shape: Shape = InputBoxShape,
    minHeight: Dp = 44.dp,
    contentPadding: PaddingValues = PaddingValues(horizontal = 12.dp, vertical = 9.dp),
    onFocusChanged: ((Boolean) -> Unit)? = null
) {
    val ext = LocalFinanceColors.current
    var isFocused by remember { mutableStateOf(false) }
    val containerColor = if (isFocused) ext.glassSurfaceTop else ext.glassInputBg
    val borderColor = if (isFocused) MaterialTheme.colorScheme.primary else ext.border.copy(alpha = 0.85f)
    val borderWidth = if (isFocused) 1.4.dp else 1.dp
    val resolvedTextStyle = textStyle.copy(
        color = MaterialTheme.colorScheme.onSurface,
        textAlign = textAlign
    )

    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        singleLine = singleLine,
        minLines = minLines,
        maxLines = maxLines,
        keyboardOptions = keyboardOptions,
        textStyle = resolvedTextStyle,
        cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
        modifier = modifier.onFocusChanged { focusState ->
            isFocused = focusState.isFocused
            onFocusChanged?.invoke(focusState.isFocused)
        },
        decorationBox = { innerTextField ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = minHeight)
                    .clip(shape)
                    .background(containerColor)
                    .border(borderWidth, borderColor, shape)
                    .padding(contentPadding),
                verticalAlignment = if (singleLine) Alignment.CenterVertically else Alignment.Top
            ) {
                if (leadingIcon != null) {
                    Icon(
                        imageVector = leadingIcon,
                        contentDescription = null,
                        tint = if (isFocused) MaterialTheme.colorScheme.primary else ext.mutedText,
                        modifier = Modifier
                            .padding(end = 10.dp)
                            .size(20.dp)
                    )
                }
                Box(
                    modifier = Modifier.weight(1f),
                    contentAlignment = when {
                        !singleLine -> Alignment.TopStart
                        textAlign == TextAlign.End -> Alignment.CenterEnd
                        textAlign == TextAlign.Center -> Alignment.Center
                        else -> Alignment.CenterStart
                    }
                ) {
                    if (value.isEmpty() && placeholder.isNotEmpty()) {
                        Text(
                            text = placeholder,
                            style = textStyle.copy(color = ext.mutedText, textAlign = textAlign),
                            maxLines = if (singleLine) 1 else maxLines,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    innerTextField()
                }
            }
        }
    )
}

/**
 * Buffered numeric input field supporting English & Bangla digits without cursor jitter.
 */
@Composable
fun NumericInputRow(
    icon: ImageVector,
    label: String,
    value: Double,
    onValueChange: (Double) -> Unit,
    subtitle: String? = null,
    placeholder: String = "0",
    allowEmptyNull: Boolean = false,
    isNullableValue: Boolean = false,
    onNullableChange: ((Double?) -> Unit)? = null,
    testTag: String = "",
    trailingAction: (@Composable () -> Unit)? = null
) {
    val ext = LocalFinanceColors.current
    var isFocused by remember { mutableStateOf(false) }
    var lastEmittedValue by remember { mutableDoubleStateOf(value) }
    var lastEmittedIsNull by remember { mutableStateOf(allowEmptyNull && isNullableValue) }
    var textBuffer by remember {
        mutableStateOf(
            if ((allowEmptyNull && isNullableValue) || value == 0.0) "" else formatEditableNumber(value)
        )
    }

    LaunchedEffect(value, isNullableValue, isFocused) {
        val currentIsNull = allowEmptyNull && isNullableValue
        val externalChange = abs(value - lastEmittedValue) > 1e-6 || currentIsNull != lastEmittedIsNull
        if (externalChange || !isFocused) {
            lastEmittedValue = value
            lastEmittedIsNull = currentIsNull
            textBuffer = if (currentIsNull || value == 0.0) {
                ""
            } else {
                formatEditableNumber(value)
            }
        }
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .softRoundedShadow(
                    cornerRadius = 11.dp,
                    color = ext.glassShadowSpot,
                    elevation = 3.dp,
                    maxAlpha = if (ext.isDark) 0.20f else 0.06f,
                    offsetY = 1.5.dp
                )
                .clip(RoundedCornerShape(11.dp))
                .background(softInnerGlassBrush(ext.isDark))
                .border(0.8.dp, softGlassRimBrush(ext.isDark), RoundedCornerShape(11.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(17.dp)
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = ext.mutedText
                )
            }
        }
        Spacer(modifier = Modifier.width(8.dp))
        GlassTextField(
            value = textBuffer,
            onValueChange = { raw ->
                val cleaned = FinanceCalculator.normalizeNumberInput(raw)
                textBuffer = cleaned
                if (allowEmptyNull && onNullableChange != null) {
                    if (cleaned.isEmpty()) {
                        lastEmittedIsNull = true
                        lastEmittedValue = 0.0
                        onNullableChange(null)
                    } else {
                        val parsed = FinanceCalculator.parseSafeDouble(cleaned)
                        lastEmittedIsNull = false
                        lastEmittedValue = parsed
                        onNullableChange(parsed)
                    }
                } else {
                    val parsed = FinanceCalculator.parseSafeDouble(cleaned)
                    lastEmittedIsNull = false
                    lastEmittedValue = parsed
                    onValueChange(parsed)
                }
            },
            placeholder = placeholder,
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            textStyle = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
            textAlign = TextAlign.End,
            shape = InputBoxShape,
            minHeight = 42.dp,
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
            onFocusChanged = { isFocused = it },
            modifier = Modifier
                .widthIn(min = 120.dp, max = 152.dp)
                .let { m -> if (testTag.isNotEmpty()) m.testTag(testTag) else m }
        )
        if (trailingAction != null) {
            Spacer(modifier = Modifier.width(4.dp))
            trailingAction()
        }
    }
}

fun formatEditableNumber(value: Double): String {
    if (!value.isFinite() || value == 0.0) return ""
    return if (abs(value - value.roundToLong()) < 1e-6) {
        value.roundToLong().toString()
    } else {
        value.toString()
    }
}

@Composable
fun SavingsRingGauge(
    ratio: Double?,
    isBengali: Boolean,
    modifier: Modifier = Modifier
) {
    val pct = ratio?.let { (it * 100.0).coerceIn(0.0, 100.0) } ?: 0.0
    val animatedSweep by animateFloatAsState(
        targetValue = (pct / 100.0 * 360.0).toFloat(),
        animationSpec = spring(stiffness = 210f),
        label = "ring_sweep"
    )
    val labelText = if (ratio == null) {
        "—"
    } else {
        val rounded = (ratio * 100).roundToLong().toString() + "%"
        if (isBengali) FinanceCalculator.toBanglaDigits(rounded) else rounded
    }

    Box(
        modifier = modifier.size(66.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val stroke = 7.5.dp.toPx()
            val inset = stroke / 2f + 2.dp.toPx()
            val arcSize = Size(size.width - inset * 2f, size.height - inset * 2f)
            val topLeft = Offset(inset, inset)

            drawArc(
                color = ChampagnePeach.copy(alpha = 0.22f),
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = stroke, cap = StrokeCap.Round)
            )
            if (animatedSweep > 1f) {
                drawArc(
                    brush = RingSweepBrush,
                    startAngle = -90f,
                    sweepAngle = animatedSweep,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = stroke, cap = StrokeCap.Round)
                )
            }
        }
        Text(
            text = labelText,
            style = telemetryMonoStyle(isBengali, 14f),
            color = ChampagneBright,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun IncomeExpenseBarChart(
    labels: List<String>,
    incomes: List<Double>,
    expenses: List<Double>,
    isBengali: Boolean,
    modifier: Modifier = Modifier
) {
    HiFiCashflowChart(
        labels = labels,
        incomes = incomes,
        expenses = expenses,
        isBengali = isBengali,
        incomeLabel = if (isBengali) "আয়" else "In",
        expenseLabel = if (isBengali) "খরচ" else "Out",
        netLabel = if (isBengali) "জমা" else "Net",
        modifier = modifier
    )
}

@Composable
fun SpendingDonutChart(
    slices: List<Pair<String, Double>>,
    totalSpentText: String,
    spentLabel: String,
    isBengali: Boolean = false,
    modifier: Modifier = Modifier
) {
    val ext = LocalFinanceColors.current
    val total = remember(slices) { slices.sumOf { it.second }.takeIf { it > 0.0 } ?: 1.0 }
    val stackVertically = LocalScreenLayout.current.isExtraNarrow
    var selectedSlice by remember(slices) { mutableIntStateOf(-1) }
    val sweepReveal by animateFloatAsState(
        targetValue = 1f,
        animationSpec = spring(stiffness = 175f),
        label = "donut_reveal"
    )

    val centerTitle = if (selectedSlice in slices.indices) {
        FinanceCalculator.formatCompactK(slices[selectedSlice].second, isBengali)
    } else {
        totalSpentText
    }
    val centerSub = if (selectedSlice in slices.indices) {
        slices[selectedSlice].first
    } else {
        spentLabel
    }

    val donutBox: @Composable () -> Unit = {
        Box(
            modifier = Modifier
                .size(130.dp)
                .clickable { selectedSlice = -1 },
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val baseStroke = 17.dp.toPx()
                val inset = baseStroke / 2f + 6.dp.toPx()
                val sz = Size(size.width - inset * 2f, size.height - inset * 2f)
                val tl = Offset(inset, inset)
                if (slices.isEmpty()) {
                    drawArc(
                        color = ext.border,
                        startAngle = 0f,
                        sweepAngle = 360f,
                        useCenter = false,
                        topLeft = tl,
                        size = sz,
                        style = Stroke(width = baseStroke)
                    )
                } else {
                    var startAngle = -90f
                    val gap = if (slices.size > 1) 4f else 0f
                    slices.forEachIndexed { idx, (_, value) ->
                        val rawSweep = ((value / total) * 360.0).toFloat() * sweepReveal
                        val sweep = (rawSweep - gap).coerceAtLeast(2f)
                        val isSel = selectedSlice == idx
                        val stroke = if (isSel) baseStroke + 4.dp.toPx() else baseStroke
                        val sliceColor = ChartPalette[idx % ChartPalette.size]
                        if (isSel) {
                            drawArc(
                                color = sliceColor.copy(alpha = 0.25f),
                                startAngle = startAngle + gap / 2f,
                                sweepAngle = sweep,
                                useCenter = false,
                                topLeft = tl,
                                size = sz,
                                style = Stroke(width = stroke + 6.dp.toPx(), cap = StrokeCap.Round)
                            )
                        }
                        drawArc(
                            color = if (selectedSlice == -1 || isSel) sliceColor else sliceColor.copy(alpha = 0.38f),
                            startAngle = startAngle + gap / 2f,
                            sweepAngle = sweep,
                            useCenter = false,
                            topLeft = tl,
                            size = sz,
                            style = Stroke(width = stroke, cap = StrokeCap.Round)
                        )
                        startAngle += rawSweep
                    }
                }
            }
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(horizontal = 20.dp)
            ) {
                AutoFitAmountText(
                    text = centerTitle,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    minFontSize = 9.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    text = centerSub,
                    style = MaterialTheme.typography.labelSmall,
                    color = ext.mutedText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }

    val legendCol: @Composable (Modifier) -> Unit = { colMod ->
        Column(
            modifier = colMod,
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            slices.forEachIndexed { idx, (name, amt) ->
                val pct = ((amt / total) * 100.0).roundToLong()
                val pctStr = if (isBengali) FinanceCalculator.toBanglaDigits("$pct%") else "$pct%"
                val isSel = selectedSlice == idx
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (isSel) MaterialTheme.colorScheme.primary.copy(alpha = 0.12f) else Color.Transparent)
                        .clickable { selectedSlice = if (selectedSlice == idx) -1 else idx }
                        .padding(horizontal = 6.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(9.dp)
                            .clip(CircleShape)
                            .background(ChartPalette[idx % ChartPalette.size])
                    )
                    Spacer(modifier = Modifier.width(7.dp))
                    Text(
                        text = name,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = if (isSel) FontWeight.Bold else FontWeight.Normal,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = pctStr,
                        style = telemetryMonoStyle(isBengali, 11.5f),
                        fontWeight = FontWeight.Bold,
                        color = if (isSel) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }

    if (stackVertically) {
        Column(
            modifier = modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            donutBox()
            legendCol(Modifier.fillMaxWidth())
        }
    } else {
        Row(
            modifier = modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            donutBox()
            legendCol(Modifier.weight(1f))
        }
    }
}

@Composable
fun DailyOtHoursChart(
    items: List<Triple<String, Double, Boolean>>,
    isBengali: Boolean,
    modifier: Modifier = Modifier,
    tiffinTargetHours: Double = 2.0
) {
    val ext = LocalFinanceColors.current
    val maxHours = remember(items, tiffinTargetHours) {
        maxOf(8.0, tiffinTargetHours + 1.5, items.maxOfOrNull { it.second } ?: 8.0)
    }
    val thresholdColor = if (ext.isDark) ChampagneGoldAccent.copy(alpha = 0.72f) else BurgundyMid.copy(alpha = 0.55f)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(142.dp)
            .padding(top = 6.dp)
    ) {
        // Horizontal Tiffin Threshold Reference Line
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(92.dp)
                .align(Alignment.TopCenter)
                .padding(top = 18.dp)
        ) {
            val frac = (tiffinTargetHours / maxHours).toFloat().coerceIn(0.05f, 0.95f)
            val y = size.height * (1f - frac)
            drawLine(
                color = thresholdColor,
                start = Offset(0f, y),
                end = Offset(size.width, y),
                strokeWidth = 1.dp.toPx(),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f), 0f)
            )
        }

        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.Bottom
        ) {
            items.forEach { (dayLbl, hrs, isTif) ->
                val frac = (hrs / maxHours).toFloat().coerceIn(0f, 1f)
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Bottom
                ) {
                    Text(
                        text = FinanceCalculator.formatNumber(hrs, isBengali, 1),
                        style = telemetryMonoStyle(isBengali, 9.5f),
                        color = if (isTif) MaterialTheme.colorScheme.primary else ext.mutedText,
                        maxLines = 1
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.72f)
                            .height((92f * frac).coerceAtLeast(if (hrs > 0) 5f else 2f).dp)
                            .clip(RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp, bottomStart = 3.dp, bottomEnd = 3.dp))
                            .background(if (isTif) OtTiffinBrush else OtNoTiffinBrush)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = dayLbl,
                        style = MaterialTheme.typography.labelSmall,
                        color = ext.mutedText,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DatePickerFieldRow(
    icon: ImageVector,
    label: String,
    dateValue: String,
    displayText: String,
    onDateSelected: (String) -> Unit,
    clearable: Boolean = false,
    onClear: (() -> Unit)? = null
) {
    val ext = LocalFinanceColors.current
    var showDialog by remember { mutableStateOf(false) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .softRoundedShadow(
                    cornerRadius = 12.dp,
                    color = ext.glassShadowSpot,
                    elevation = 3.dp,
                    maxAlpha = if (ext.isDark) 0.20f else 0.06f,
                    offsetY = 1.5.dp
                )
                .clip(RoundedCornerShape(12.dp))
                .background(softInnerGlassBrush(ext.isDark))
                .border(0.8.dp, softGlassRimBrush(ext.isDark), RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp)
            )
        }
        Spacer(modifier = Modifier.width(10.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f)
        )
        Box(
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .softRoundedShadow(
                    cornerRadius = 14.dp,
                    color = ext.glassShadowSpot,
                    elevation = 4.dp,
                    maxAlpha = if (ext.isDark) 0.20f else 0.06f,
                    offsetY = 2.dp
                )
                .clip(RoundedCornerShape(14.dp))
                .background(ext.glassInputBg)
                .border(1.dp, softGlassRimBrush(ext.isDark), RoundedCornerShape(14.dp))
                .clickable { showDialog = true }
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = displayText,
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (dateValue.isEmpty()) ext.mutedText else MaterialTheme.colorScheme.onSurface
                )
                if (clearable && dateValue.isNotEmpty() && onClear != null) {
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Clear",
                        modifier = Modifier
                            .size(16.dp)
                            .clickable { onClear() },
                        tint = ext.mutedText
                    )
                }
            }
        }
    }

    if (showDialog) {
        val initialMillis = remember(dateValue) { parseIsoDateMillis(dateValue) }
        val state = rememberDatePickerState(initialSelectedDateMillis = initialMillis)
        DatePickerDialog(
            onDismissRequest = { showDialog = false },
            confirmButton = {
                TextButton(onClick = {
                    state.selectedDateMillis?.let { millis ->
                        onDateSelected(formatMillisToIsoDate(millis))
                    }
                    showDialog = false
                }) {
                    Text("OK")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDialog = false }) {
                    Text("Cancel")
                }
            }
        ) {
            DatePicker(state = state)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TimePickerFieldRow(
    icon: ImageVector,
    label: String,
    subtitle: String? = null,
    timeValue: String,
    onTimeSelected: (String) -> Unit
) {
    val ext = LocalFinanceColors.current
    var showDialog by remember { mutableStateOf(false) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .softRoundedShadow(
                    cornerRadius = 12.dp,
                    color = ext.glassShadowSpot,
                    elevation = 3.dp,
                    maxAlpha = if (ext.isDark) 0.20f else 0.06f,
                    offsetY = 1.5.dp
                )
                .clip(RoundedCornerShape(12.dp))
                .background(softInnerGlassBrush(ext.isDark))
                .border(0.8.dp, softGlassRimBrush(ext.isDark), RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp)
            )
        }
        Spacer(modifier = Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = ext.mutedText
                )
            }
        }
        Box(
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .softRoundedShadow(
                    cornerRadius = 14.dp,
                    color = ext.glassShadowSpot,
                    elevation = 4.dp,
                    maxAlpha = if (ext.isDark) 0.20f else 0.06f,
                    offsetY = 2.dp
                )
                .clip(RoundedCornerShape(14.dp))
                .background(ext.glassInputBg)
                .border(1.dp, softGlassRimBrush(ext.isDark), RoundedCornerShape(14.dp))
                .clickable { showDialog = true }
        ) {
            Text(
                text = timeValue.ifEmpty { "—" },
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
            )
        }
    }

    if (showDialog) {
        val mins = FinanceCalculator.parseMinutes(timeValue) ?: (8 * 60)
        val state = rememberTimePickerState(
            initialHour = mins / 60,
            initialMinute = mins % 60,
            is24Hour = true
        )
        AlertDialog(
            onDismissRequest = { showDialog = false },
            confirmButton = {
                TextButton(onClick = {
                    val formatted = "%02d:%02d".format(Locale.US, state.hour, state.minute)
                    onTimeSelected(formatted)
                    showDialog = false
                }) {
                    Text("OK")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDialog = false }) {
                    Text("Cancel")
                }
            },
            text = { TimePicker(state = state) }
        )
    }
}

@Composable
fun ConfirmActionDialog(
    message: String,
    confirmLabel: String,
    cancelLabel: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    val ext = LocalFinanceColors.current
    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(26.dp),
        containerColor = ext.glassDialogBg,
        tonalElevation = 0.dp,
        text = {
            Text(
                text = message,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium
            )
        },
        confirmButton = {
            Button(
                onClick = {
                    onConfirm()
                    onDismiss()
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ),
                shape = RoundedCornerShape(999.dp)
            ) {
                Text(confirmLabel)
            }
        },
        dismissButton = {
            OutlinedButton(
                onClick = onDismiss,
                shape = RoundedCornerShape(999.dp)
            ) {
                Text(cancelLabel)
            }
        }
    )
}

private fun parseIsoDateMillis(iso: String): Long? {
    if (iso.isBlank()) return System.currentTimeMillis()
    return try {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
            isLenient = false
            timeZone = TimeZone.getTimeZone("UTC")
        }
        sdf.parse(iso)?.time
    } catch (_: Exception) {
        System.currentTimeMillis()
    }
}

private fun formatMillisToIsoDate(millis: Long): String {
    val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
        timeZone = TimeZone.getTimeZone("UTC")
    }
    return sdf.format(Date(millis))
}

/**
 * Responsive 2-column container on Medium/Expanded screens (>= 600.dp) and vertical stack on phones.
 * Uses LocalScreenLayout instead of SubcomposeLayout (BoxWithConstraints) + IntrinsicSize.Max so LazyColumn scrolling stays 60/120fps.
 */
@Composable
fun AdaptiveTwoColumn(
    modifier: Modifier = Modifier,
    spacing: Dp = 10.dp,
    first: @Composable () -> Unit,
    second: @Composable () -> Unit
) {
    val isWide = LocalScreenLayout.current.isWide
    if (isWide) {
        Row(
            modifier = modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(spacing),
            verticalAlignment = Alignment.Top
        ) {
            Box(modifier = Modifier.weight(1f)) { first() }
            Box(modifier = Modifier.weight(1f)) { second() }
        }
    } else {
        Column(
            modifier = modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(spacing)
        ) {
            first()
            second()
        }
    }
}

@Composable
fun QuickActionTile(
    icon: ImageVector,
    label: String,
    iconTint: Color,
    badgeColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = LocalFinanceColors.current
    Surface(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(ActionTileShape)
            .clickable(onClick = onClick),
        shape = ActionTileShape,
        color = ext.softSurface,
        border = BorderStroke(0.8.dp, ext.border.copy(alpha = 0.85f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(badgeColor),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = iconTint,
                    modifier = Modifier.size(20.dp)
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun AppFooter(
    copyrightText: String,
    modifier: Modifier = Modifier
) {
    val ext = LocalFinanceColors.current
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 2.dp, bottom = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        HorizontalDivider(
            color = ext.border.copy(alpha = 0.45f),
            modifier = Modifier
                .widthIn(max = 220.dp)
                .padding(bottom = 6.dp)
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.VerifiedUser,
                contentDescription = null,
                tint = ext.mutedText.copy(alpha = 0.78f),
                modifier = Modifier.size(13.dp)
            )
            Spacer(modifier = Modifier.width(5.dp))
            Text(
                text = copyrightText,
                style = MaterialTheme.typography.labelSmall,
                fontSize = 11.sp,
                color = ext.mutedText.copy(alpha = 0.85f),
                textAlign = TextAlign.Center,
                modifier = Modifier.testTag("app_footer_copyright")
            )
        }
    }
}
