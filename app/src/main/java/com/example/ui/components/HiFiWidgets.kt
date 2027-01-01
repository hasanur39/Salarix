package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.FinanceCalculator
import com.example.ui.theme.LocalFinanceColors
import com.example.ui.theme.telemetryMonoStyle
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.roundToLong
import kotlin.math.sin

/**
 * Stacked segmented bar showing compensation structure (Basic / Allowances / OT & Bonus).
 */
@Composable
fun SalaryCompositionRibbon(
    basic: Double,
    allowances: Double,
    otAndBonus: Double,
    basicLabel: String,
    allowanceLabel: String,
    otLabel: String,
    isBengali: Boolean,
    modifier: Modifier = Modifier
) {
    val ext = LocalFinanceColors.current
    val total = max(1.0, basic + allowances + otAndBonus)
    val bFrac = (basic / total).toFloat().coerceIn(0f, 1f)
    val aFrac = (allowances / total).toFloat().coerceIn(0f, 1f)
    val oFrac = (otAndBonus / total).toFloat().coerceIn(0f, 1f)

    val basicColor = if (ext.isDark) ext.terracotta else ext.burgundy
    val allowColor = if (ext.isDark) ext.heroAccent else ext.burgundyRich
    val otColor = if (ext.isDark) ext.positive else ext.champagne

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(9.dp)
                .clip(RoundedCornerShape(999.dp))
                .background(ext.border.copy(alpha = 0.35f)),
            horizontalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            if (bFrac > 0.01f) {
                Box(
                    modifier = Modifier
                        .weight(bFrac.coerceAtLeast(0.02f))
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(999.dp))
                        .background(basicColor)
                )
            }
            if (aFrac > 0.01f) {
                Box(
                    modifier = Modifier
                        .weight(aFrac.coerceAtLeast(0.02f))
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(999.dp))
                        .background(allowColor)
                )
            }
            if (oFrac > 0.01f) {
                Box(
                    modifier = Modifier
                        .weight(oFrac.coerceAtLeast(0.02f))
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(999.dp))
                        .background(otColor)
                )
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            RibbonLegendDot(basicColor, basicLabel, ((bFrac * 100).roundToLong()), isBengali, Modifier.weight(1f))
            RibbonLegendDot(allowColor, allowanceLabel, ((aFrac * 100).roundToLong()), isBengali, Modifier.weight(1f))
            RibbonLegendDot(otColor, otLabel, ((oFrac * 100).roundToLong()), isBengali, Modifier.weight(1f))
        }
    }
}

@Composable
private fun RibbonLegendDot(
    color: Color,
    label: String,
    pct: Long,
    isBengali: Boolean,
    modifier: Modifier = Modifier
) {
    val ext = LocalFinanceColors.current
    val pctText = if (isBengali) FinanceCalculator.toBanglaDigits("$pct%") else "$pct%"
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Box(
            modifier = Modifier
                .size(7.dp)
                .clip(CircleShape)
                .background(color)
        )
        Text(
            text = "$label $pctText",
            style = telemetryMonoStyle(isBengali, 10f),
            color = ext.mutedText,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/**
 * Precision timepiece dial displaying logged OT hours & tiffin progress.
 */
@Composable
fun OtChronometerDial(
    hours: Double,
    targetHours: Double,
    centerLabel: String,
    isBengali: Boolean,
    modifier: Modifier = Modifier
) {
    val ext = LocalFinanceColors.current
    val safeTarget = max(8.0, targetHours)
    val progress by animateFloatAsState(
        targetValue = (hours / safeTarget).toFloat().coerceIn(0f, 1f),
        animationSpec = spring(stiffness = 220f),
        label = "ot_dial_sweep"
    )
    val trackColor = ext.border.copy(alpha = 0.45f)
    val activeStart = if (ext.isDark) ext.heroAccent else ext.burgundy
    val activeEnd = ext.terracotta

    Box(
        modifier = modifier.size(72.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokeW = 7.dp.toPx()
            val inset = strokeW / 2f + 2.dp.toPx()
            val arcSize = Size(size.width - inset * 2f, size.height - inset * 2f)
            val topLeft = Offset(inset, inset)
            val cx = size.width / 2f
            val cy = size.height / 2f
            val tickOuter = size.minDimension / 2f - 1.dp.toPx()
            val tickInner = tickOuter - 3.dp.toPx()

            for (i in 0 until 12) {
                val angle = Math.toRadians((i * 30.0) - 90.0)
                drawLine(
                    color = ext.mutedText.copy(alpha = 0.35f),
                    start = Offset(cx + (tickInner * cos(angle)).toFloat(), cy + (tickInner * sin(angle)).toFloat()),
                    end = Offset(cx + (tickOuter * cos(angle)).toFloat(), cy + (tickOuter * sin(angle)).toFloat()),
                    strokeWidth = 1.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }

            drawArc(
                color = trackColor,
                startAngle = 135f,
                sweepAngle = 270f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokeW, cap = StrokeCap.Round)
            )

            if (progress > 0.005f) {
                drawArc(
                    brush = Brush.sweepGradient(listOf(activeStart, activeEnd, activeStart)),
                    startAngle = 135f,
                    sweepAngle = 270f * progress,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokeW, cap = StrokeCap.Round)
                )
            }
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = FinanceCalculator.formatNumber(hours, isBengali, 1) + if (isBengali) "ঘ" else "h",
                style = telemetryMonoStyle(isBengali, 13f),
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = centerLabel,
                style = MaterialTheme.typography.labelSmall,
                fontSize = 9.sp,
                color = ext.mutedText,
                maxLines = 1
            )
        }
    }
}

/**
 * Dual-sided credit vs debt balance meter anchored at a central zero-axis.
 */
@Composable
fun LoanEquilibriumBar(
    youOwe: Double,
    youWillGet: Double,
    modifier: Modifier = Modifier
) {
    val ext = LocalFinanceColors.current
    val total = max(1.0, youOwe + youWillGet)
    val oweRatio by animateFloatAsState(
        targetValue = (youOwe / total).toFloat().coerceIn(0f, 1f),
        animationSpec = spring(stiffness = 250f),
        label = "owe_bar"
    )
    val getRatio by animateFloatAsState(
        targetValue = (youWillGet / total).toFloat().coerceIn(0f, 1f),
        animationSpec = spring(stiffness = 250f),
        label = "get_bar"
    )
    val negColor = ext.negative
    val posColor = ext.positive
    val trackColor = ext.border.copy(alpha = 0.35f)

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(10.dp)
    ) {
        val midX = size.width / 2f
        val barH = 6.dp.toPx()
        val y = (size.height - barH) / 2f
        val halfW = (size.width - 6.dp.toPx()) / 2f

        drawRoundRect(
            color = trackColor,
            topLeft = Offset(0f, y),
            size = Size(size.width, barH),
            cornerRadius = CornerRadius(barH / 2f, barH / 2f)
        )

        if (oweRatio > 0.01f) {
            val w = halfW * oweRatio
            drawRoundRect(
                color = negColor,
                topLeft = Offset(midX - 2.dp.toPx() - w, y),
                size = Size(w, barH),
                cornerRadius = CornerRadius(barH / 2f, barH / 2f)
            )
        }
        if (getRatio > 0.01f) {
            val w = halfW * getRatio
            drawRoundRect(
                color = posColor,
                topLeft = Offset(midX + 2.dp.toPx(), y),
                size = Size(w, barH),
                cornerRadius = CornerRadius(barH / 2f, barH / 2f)
            )
        }
        drawCircle(
            color = if (ext.isDark) ext.heroText else ext.burgundy,
            radius = 4.dp.toPx(),
            center = Offset(midX, size.height / 2f)
        )
    }
}

/**
 * Compact donut ring preview used inside the Overview Expenses Radar card.
 */
@Composable
fun MicroCategoryDonut(
    amounts: List<Double>,
    centerPctText: String,
    isBengali: Boolean,
    modifier: Modifier = Modifier
) {
    val ext = LocalFinanceColors.current
    val total = max(1.0, amounts.sum())
    val sweepReveal by animateFloatAsState(
        targetValue = 1f,
        animationSpec = spring(stiffness = 180f),
        label = "micro_donut"
    )
    Box(
        modifier = modifier.size(68.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val stroke = 9.dp.toPx()
            val inset = stroke / 2f + 2.dp.toPx()
            val sz = Size(size.width - inset * 2f, size.height - inset * 2f)
            val tl = Offset(inset, inset)
            if (amounts.isEmpty() || amounts.sum() <= 0.0) {
                drawArc(
                    color = ext.border.copy(alpha = 0.5f),
                    startAngle = 0f,
                    sweepAngle = 360f,
                    useCenter = false,
                    topLeft = tl,
                    size = sz,
                    style = Stroke(width = stroke)
                )
            } else {
                var start = -90f
                val gap = if (amounts.size > 1) 5f else 0f
                amounts.forEachIndexed { i, amt ->
                    val raw = ((amt / total) * 360.0).toFloat() * sweepReveal
                    val sweep = (raw - gap).coerceAtLeast(2f)
                    drawArc(
                        color = ext.chartPalette[i % ext.chartPalette.size],
                        startAngle = start + gap / 2f,
                        sweepAngle = sweep,
                        useCenter = false,
                        topLeft = tl,
                        size = sz,
                        style = Stroke(width = stroke, cap = StrokeCap.Round)
                    )
                    start += raw
                }
            }
        }
        Text(
            text = centerPctText,
            style = telemetryMonoStyle(isBengali, 10.5f),
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1
        )
    }
}

/**
 * Clean interactive Cashflow chart: dual bars + smooth net trend line + calm tap-to-inspect readout.
 */
@Composable
fun HiFiCashflowChart(
    labels: List<String>,
    incomes: List<Double>,
    expenses: List<Double>,
    isBengali: Boolean,
    incomeLabel: String,
    expenseLabel: String,
    netLabel: String,
    modifier: Modifier = Modifier
) {
    val ext = LocalFinanceColors.current
    var selectedIdx by remember(labels) { mutableIntStateOf(labels.lastIndex.coerceAtLeast(-1)) }
    val maxVal = remember(incomes, expenses) {
        maxOf(1.0, incomes.maxOrNull() ?: 1.0, expenses.maxOrNull() ?: 1.0)
    }
    val growthReveal by animateFloatAsState(
        targetValue = 1f,
        animationSpec = spring(stiffness = 190f),
        label = "cashflow_reveal"
    )
    val gridColor = ext.border.copy(alpha = 0.45f)
    val splineColor = if (ext.isDark) ext.heroAccent else ext.burgundyRich

    Column(modifier = modifier.fillMaxWidth()) {
        if (selectedIdx in labels.indices) {
            val inc = incomes.getOrElse(selectedIdx) { 0.0 }
            val exp = expenses.getOrElse(selectedIdx) { 0.0 }
            val net = inc - exp
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(ext.softSurface.copy(alpha = if (ext.isDark) 0.50f else 0.65f))
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = labels[selectedIdx],
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "$incomeLabel ${FinanceCalculator.formatCompactK(inc, isBengali)}",
                        style = telemetryMonoStyle(isBengali, 11f),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "$expenseLabel ${FinanceCalculator.formatCompactK(exp, isBengali)}",
                        style = telemetryMonoStyle(isBengali, 11f),
                        color = ext.negative
                    )
                    Text(
                        text = "$netLabel ${FinanceCalculator.formatCompactK(net, isBengali)}",
                        style = telemetryMonoStyle(isBengali, 11f),
                        fontWeight = FontWeight.Bold,
                        color = if (net >= 0) ext.positive else ext.negative
                    )
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(152.dp)
        ) {
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(116.dp)
                    .align(Alignment.TopCenter)
                    .padding(top = 6.dp)
            ) {
                val dash = PathEffect.dashPathEffect(floatArrayOf(8f, 8f), 0f)
                listOf(0.20f, 0.55f, 0.90f).forEach { frac ->
                    val y = size.height * frac
                    drawLine(
                        color = gridColor,
                        start = Offset(0f, y),
                        end = Offset(size.width, y),
                        strokeWidth = 0.75.dp.toPx(),
                        pathEffect = dash
                    )
                }

                if (labels.size >= 2) {
                    val stepW = size.width / labels.size.toFloat()
                    val pts = labels.indices.map { i ->
                        val inc = incomes.getOrElse(i) { 0.0 }
                        val exp = expenses.getOrElse(i) { 0.0 }
                        val netPos = max(0.0, inc - exp)
                        val frac = ((netPos / maxVal) * growthReveal).toFloat().coerceIn(0f, 1f)
                        Offset(
                            x = stepW * i + stepW / 2f,
                            y = size.height - frac * (size.height * 0.90f) - 2.dp.toPx()
                        )
                    }
                    val path = Path().apply {
                        moveTo(pts.first().x, pts.first().y)
                        for (i in 1 until pts.size) {
                            val prev = pts[i - 1]
                            val cur = pts[i]
                            val midX = (prev.x + cur.x) / 2f
                            cubicTo(midX, prev.y, midX, cur.y, cur.x, cur.y)
                        }
                    }
                    drawPath(
                        path = path,
                        color = splineColor.copy(alpha = 0.72f),
                        style = Stroke(width = 1.8.dp.toPx(), cap = StrokeCap.Round)
                    )
                    if (selectedIdx in pts.indices) {
                        drawCircle(
                            color = splineColor,
                            radius = 4.dp.toPx(),
                            center = pts[selectedIdx]
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxSize(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.Bottom
            ) {
                labels.forEachIndexed { idx, label ->
                    val inc = incomes.getOrElse(idx) { 0.0 }
                    val exp = expenses.getOrElse(idx) { 0.0 }
                    val incFrac = ((inc / maxVal) * growthReveal).toFloat().coerceIn(0f, 1f)
                    val expFrac = ((exp / maxVal) * growthReveal).toFloat().coerceIn(0f, 1f)
                    val isSel = idx == selectedIdx
                    val colBg = if (isSel) {
                        MaterialTheme.colorScheme.primary.copy(alpha = 0.08f)
                    } else {
                        Color.Transparent
                    }

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(10.dp))
                            .background(colBg)
                            .clickable { selectedIdx = idx }
                            .padding(horizontal = 4.dp, vertical = 4.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(3.dp, Alignment.CenterHorizontally),
                            verticalAlignment = Alignment.Bottom
                        ) {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height((108f * incFrac).coerceAtLeast(if (inc > 0) 4f else 0f).dp)
                                    .clip(RoundedCornerShape(topStart = 5.dp, topEnd = 5.dp, bottomStart = 2.dp, bottomEnd = 2.dp))
                                    .background(if (ext.isDark) ext.heroAccent else ext.burgundy)
                            )
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height((108f * expFrac).coerceAtLeast(if (exp > 0) 4f else 0f).dp)
                                    .clip(RoundedCornerShape(topStart = 5.dp, topEnd = 5.dp, bottomStart = 2.dp, bottomEnd = 2.dp))
                                    .background(
                                        if (ext.isDark) ext.terracotta.copy(alpha = 0.78f)
                                        else ext.champagne
                                    )
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium,
                            color = if (isSel) MaterialTheme.colorScheme.primary else ext.mutedText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}
