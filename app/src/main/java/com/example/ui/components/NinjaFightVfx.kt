package com.example.ui.components

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.dp
import com.example.ui.theme.ChampagneGoldAccent
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

internal data class FightSlashArc(
    val id: Long,
    val center: Offset,
    val radiusDp: Float,
    val rotationDeg: Float,
    val startAngle: Float,
    val sweepAngle: Float,
    val primaryColor: Color,
    val coreColor: Color,
    val glowColor: Color,
    val thicknessDp: Float,
    var age: Float = 0f,
    val duration: Float = 0.36f
)

internal data class FightClashBurst(
    val id: Long,
    val center: Offset,
    val maxRadiusDp: Float,
    val colorA: Color,
    val colorB: Color,
    var age: Float = 0f,
    val duration: Float = 0.42f
)

internal data class FightParticle(
    val id: Long,
    var x: Float,
    var y: Float,
    var vx: Float,
    var vy: Float,
    val sizeDp: Float,
    val color: Color,
    val isStreak: Boolean,
    var age: Float = 0f,
    val life: Float = 0.55f
)

internal data class FightSmokeCloud(
    val id: Long,
    val x: Float,
    val y: Float,
    val maxRadiusDp: Float,
    val tint: Color,
    var age: Float = 0f,
    val duration: Float = 0.65f
)

internal data class FightLightningBolt(
    val id: Long,
    val start: Offset,
    val end: Offset,
    val color: Color,
    val seed: Int,
    var age: Float = 0f,
    val duration: Float = 0.22f
)

internal data class FightAfterimage(
    val isRed: Boolean,
    val x: Float,
    val y: Float,
    val facingRight: Boolean,
    var alpha: Float,
    val scale: Float,
    val rotationDeg: Float
)

internal object NinjaPalette {
    val GoldCore = Color(0xFFFFF8DC)
    val GoldPrimary = ChampagneGoldAccent
    val GoldGlow = Color(0xFFFF9800)

    val CyanCore = Color(0xFFE6FFFF)
    val CyanPrimary = Color(0xFF00E5FF)
    val CyanGlow = Color(0xFF0288D1)

    val CrimsonCore = Color(0xFFFFEBEE)
    val CrimsonPrimary = Color(0xFFFF1744)
    val CrimsonGlow = Color(0xFFD50000)
    val EmberOrange = Color(0xFFFF5722)

    val DarkSmoke = Color(0xFF2B2228)
    val RedSmoke = Color(0xFF4F1821)
}

internal fun DrawScope.drawAnimeSpeedLines(intensity: Float, focalPoint: Offset, seed: Int) {
    if (intensity <= 0.02f) return
    val rng = Random(seed)
    val cx = focalPoint.x * size.width
    val cy = focalPoint.y * size.height
    val maxDist = hypotPx(size.width, size.height) * 0.85f
    val count = 26
    for (i in 0 until count) {
        val angle = (2.0 * PI * i / count) + (rng.nextFloat() - 0.5f) * 0.14
        val innerR = maxDist * (0.28f + rng.nextFloat() * 0.26f)
        val outerR = maxDist * (0.85f + rng.nextFloat() * 0.25f)
        val color = when {
            i % 4 == 0 -> NinjaPalette.CyanPrimary.copy(alpha = intensity * 0.36f)
            i % 3 == 0 -> NinjaPalette.CrimsonPrimary.copy(alpha = intensity * 0.34f)
            else -> Color.White.copy(alpha = intensity * 0.28f)
        }
        drawLine(
            color = color,
            start = Offset(cx + (cos(angle) * innerR).toFloat(), cy + (sin(angle) * innerR).toFloat()),
            end = Offset(cx + (cos(angle) * outerR).toFloat(), cy + (sin(angle) * outerR).toFloat()),
            strokeWidth = (1.5f + rng.nextFloat() * 2.5f).dp.toPx(),
            cap = StrokeCap.Round
        )
    }
}

internal fun DrawScope.drawFightSmoke(clouds: List<FightSmokeCloud>) {
    clouds.forEach { cloud ->
        val t = (cloud.age / cloud.duration).coerceIn(0f, 1f)
        val cx = cloud.x * size.width
        val cy = cloud.y * size.height
        val r = cloud.maxRadiusDp.dp.toPx() * (0.30f + t * 1.05f)
        val a = ((1f - t) * (1f - t) * 0.78f).coerceIn(0f, 1f)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    cloud.tint.copy(alpha = a),
                    cloud.tint.copy(alpha = a * 0.45f),
                    Color.Transparent
                ),
                center = Offset(cx, cy),
                radius = r
            ),
            radius = r,
            center = Offset(cx, cy)
        )
    }
}

internal fun DrawScope.drawSlashArcs(arcs: List<FightSlashArc>) {
    arcs.forEach { arc ->
        val t = (arc.age / arc.duration).coerceIn(0f, 1f)
        val fade = ((1f - t) * (1f - t * 0.3f)).coerceIn(0f, 1f)
        val cx = arc.center.x * size.width
        val cy = arc.center.y * size.height
        val r = arc.radiusDp.dp.toPx() * (0.86f + t * 0.24f)
        val sweep = arc.sweepAngle * (0.65f + 0.35f * (1f - t))
        val start = arc.startAngle + (if (arc.sweepAngle >= 0f) 45f else -45f) * t

        rotate(degrees = arc.rotationDeg, pivot = Offset(cx, cy)) {
            // Wide elemental aura glow
            drawArc(
                color = arc.glowColor.copy(alpha = fade * 0.48f),
                startAngle = start,
                sweepAngle = sweep,
                useCenter = false,
                topLeft = Offset(cx - r, cy - r * 0.62f),
                size = Size(r * 2f, r * 1.24f),
                style = Stroke(width = (arc.thicknessDp * 2.1f * fade + 3f).dp.toPx(), cap = StrokeCap.Round)
            )
            // Saturated breathing ribbon
            drawArc(
                color = arc.primaryColor.copy(alpha = fade * 0.90f),
                startAngle = start + (if (sweep >= 0f) 8f else -8f),
                sweepAngle = sweep * 0.88f,
                useCenter = false,
                topLeft = Offset(cx - r * 0.98f, cy - r * 0.60f),
                size = Size(r * 1.96f, r * 1.20f),
                style = Stroke(width = (arc.thicknessDp * fade + 1.5f).dp.toPx(), cap = StrokeCap.Round)
            )
            // Razor white-hot blade core
            drawArc(
                color = arc.coreColor.copy(alpha = fade),
                startAngle = start + (if (sweep >= 0f) 20f else -20f),
                sweepAngle = sweep * 0.62f,
                useCenter = false,
                topLeft = Offset(cx - r * 0.96f, cy - r * 0.58f),
                size = Size(r * 1.92f, r * 1.16f),
                style = Stroke(width = (arc.thicknessDp * 0.36f * fade + 0.8f).dp.toPx(), cap = StrokeCap.Round)
            )
        }
    }
}

internal fun DrawScope.drawElementalClashBeam(
    leftOrigin: Offset,
    rightOrigin: Offset,
    center: Offset,
    intensity: Float,
    timeSec: Float
) {
    if (intensity <= 0.02f) return
    val lx = leftOrigin.x * size.width
    val ly = leftOrigin.y * size.height
    val rx = rightOrigin.x * size.width
    val ry = rightOrigin.y * size.height
    val cx = center.x * size.width
    val cy = center.y * size.height
    val wave = sin(timeSec * 36f) * 14.dp.toPx()

    // Left ninja: Electric Cyan / Gold swirling ribbon beam
    val leftPath = Path().apply {
        moveTo(lx, ly)
        quadraticTo((lx + cx) * 0.5f, (ly + cy) * 0.5f + wave, cx, cy)
    }
    drawPath(leftPath, NinjaPalette.CyanGlow.copy(alpha = 0.42f * intensity), style = Stroke(24.dp.toPx() * intensity, cap = StrokeCap.Round))
    drawPath(leftPath, NinjaPalette.CyanPrimary.copy(alpha = 0.88f * intensity), style = Stroke(10.dp.toPx() * intensity, cap = StrokeCap.Round))
    drawPath(leftPath, NinjaPalette.CyanCore.copy(alpha = intensity), style = Stroke(3.5f.dp.toPx() * intensity, cap = StrokeCap.Round))

    // Right ninja: Crimson / Ember swirling flame beam
    val rightPath = Path().apply {
        moveTo(rx, ry)
        quadraticTo((rx + cx) * 0.5f, (ry + cy) * 0.5f - wave, cx, cy)
    }
    drawPath(rightPath, NinjaPalette.CrimsonGlow.copy(alpha = 0.48f * intensity), style = Stroke(24.dp.toPx() * intensity, cap = StrokeCap.Round))
    drawPath(rightPath, NinjaPalette.EmberOrange.copy(alpha = 0.90f * intensity), style = Stroke(10.dp.toPx() * intensity, cap = StrokeCap.Round))
    drawPath(rightPath, NinjaPalette.CrimsonCore.copy(alpha = intensity), style = Stroke(3.5f.dp.toPx() * intensity, cap = StrokeCap.Round))

    // Core collision orb
    val orbR = (38f + sin(timeSec * 44f) * 9f).dp.toPx() * intensity
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                Color.White.copy(alpha = intensity),
                NinjaPalette.GoldPrimary.copy(alpha = 0.80f * intensity),
                NinjaPalette.CrimsonPrimary.copy(alpha = 0.35f * intensity),
                Color.Transparent
            ),
            center = Offset(cx, cy),
            radius = orbR * 1.45f
        ),
        radius = orbR * 1.45f,
        center = Offset(cx, cy)
    )
}

internal fun DrawScope.drawLightningBolts(bolts: List<FightLightningBolt>) {
    bolts.forEach { bolt ->
        val t = (bolt.age / bolt.duration).coerceIn(0f, 1f)
        val fade = (1f - t).coerceIn(0f, 1f)
        val sx = bolt.start.x * size.width
        val sy = bolt.start.y * size.height
        val ex = bolt.end.x * size.width
        val ey = bolt.end.y * size.height
        val rng = Random(bolt.seed + (t * 6f).toInt())
        val path = Path().apply {
            moveTo(sx, sy)
            val segments = 5
            for (i in 1 until segments) {
                val f = i.toFloat() / segments
                val jx = (rng.nextFloat() - 0.5f) * 28.dp.toPx()
                val jy = (rng.nextFloat() - 0.5f) * 28.dp.toPx()
                lineTo(sx + (ex - sx) * f + jx, sy + (ey - sy) * f + jy)
            }
            lineTo(ex, ey)
        }
        drawPath(path, bolt.color.copy(alpha = fade * 0.55f), style = Stroke(7.dp.toPx() * fade + 1.dp.toPx(), cap = StrokeCap.Round))
        drawPath(path, Color.White.copy(alpha = fade * 0.95f), style = Stroke(2.2f.dp.toPx() * fade + 0.6f.dp.toPx(), cap = StrokeCap.Round))
    }
}

internal fun DrawScope.drawClashBursts(bursts: List<FightClashBurst>) {
    bursts.forEach { burst ->
        val t = (burst.age / burst.duration).coerceIn(0f, 1f)
        val fade = (1f - t).coerceIn(0f, 1f)
        val cx = burst.center.x * size.width
        val cy = burst.center.y * size.height
        val shockR = burst.maxRadiusDp.dp.toPx() * (0.20f + t * 1.15f)

        // Outer glowing shockwave ring
        drawCircle(
            color = burst.colorA.copy(alpha = fade * 0.65f),
            radius = shockR,
            center = Offset(cx, cy),
            style = Stroke(width = (10f * fade + 1f).dp.toPx())
        )
        // Secondary tight crisp white-hot ring
        drawCircle(
            color = Color.White.copy(alpha = fade * 0.85f),
            radius = shockR * 0.78f,
            center = Offset(cx, cy),
            style = Stroke(width = (3f * fade + 0.6f).dp.toPx())
        )
        // Core flare glow
        val flareR = burst.maxRadiusDp.dp.toPx() * 0.75f * (1f - t * 0.4f)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color.White.copy(alpha = fade),
                    burst.colorB.copy(alpha = fade * 0.75f),
                    burst.colorA.copy(alpha = fade * 0.25f),
                    Color.Transparent
                ),
                center = Offset(cx, cy),
                radius = flareR
            ),
            radius = flareR,
            center = Offset(cx, cy)
        )

        // Sharp 4-point anime star-cross flare!
        val rayLen = burst.maxRadiusDp.dp.toPx() * (0.95f + t * 0.45f) * fade
        val crossW = (4.2f * fade + 0.6f).dp.toPx()
        rotate(degrees = 20f + t * 18f, pivot = Offset(cx, cy)) {
            drawLine(Color.White.copy(alpha = fade), Offset(cx - rayLen, cy), Offset(cx + rayLen, cy), strokeWidth = crossW, cap = StrokeCap.Round)
            drawLine(Color.White.copy(alpha = fade), Offset(cx, cy - rayLen * 0.7f), Offset(cx, cy + rayLen * 0.7f), strokeWidth = crossW, cap = StrokeCap.Round)
        }
    }
}

internal fun DrawScope.drawFightParticles(particles: List<FightParticle>) {
    particles.forEach { p ->
        val t = (p.age / p.life).coerceIn(0f, 1f)
        val fade = ((1f - t) * (1f - t * 0.4f)).coerceIn(0f, 1f)
        val px = p.x * size.width
        val py = p.y * size.height
        if (p.isStreak) {
            val tailX = (p.x - p.vx * 0.045f) * size.width
            val tailY = (p.y - p.vy * 0.045f) * size.height
            drawLine(
                color = p.color.copy(alpha = fade),
                start = Offset(tailX, tailY),
                end = Offset(px, py),
                strokeWidth = (p.sizeDp * fade + 0.8f).dp.toPx(),
                cap = StrokeCap.Round
            )
            drawCircle(Color.White.copy(alpha = fade * 0.9f), radius = (p.sizeDp * 0.45f).dp.toPx(), center = Offset(px, py))
        } else {
            drawCircle(
                color = p.color.copy(alpha = fade),
                radius = (p.sizeDp * fade + 0.6f).dp.toPx(),
                center = Offset(px, py)
            )
        }
    }
}

private fun hypotPx(w: Float, h: Float): Float = kotlin.math.sqrt(w * w + h * h)
