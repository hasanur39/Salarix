package com.example.ui.components

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

internal enum class CamperPose {
    WALK_CARRY,
    WALK_EMPTY,
    SET_CAMP,
    SIT_FIRE,
    LOOK_UP_TALK,
    WAVE_GOODBYE
}

internal data class CampOverlayPalette(
    val glassTint: Color,
    val frostEdge: Color,
    val crackColor: Color,
    val sparkleColor: Color,
    val flameOuter: Color,
    val flameMid: Color,
    val flameCore: Color,
    val haloColor: Color,
    val bubbleBg: Color,
    val bubbleBorder: Color,
    val bubbleTextPrimary: Color,
    val bubbleTextSecondary: Color
)

/**
 * Returns a theme- and animation-phase-reactive palette for the cracked frosted glass overlay.
 * Light theme transitions from pearl-rose frost to warm champagne-gold.
 * Dark theme transitions from icy sapphire glass (like the reference video) to rich bordeaux-amber.
 */
internal fun resolveCampPalette(
    isDark: Boolean,
    progress: Float,
    appPalette: com.example.ui.theme.AppThemePalette = com.example.ui.theme.AppThemePalette.BURGUNDY
): CampOverlayPalette {
    val warmth = when {
        progress < 0.36f -> 0f
        progress < 0.56f -> ((progress - 0.36f) / 0.20f).coerceIn(0f, 1f)
        progress < 0.84f -> 1f
        else -> (1f - ((progress - 0.84f) / 0.16f)).coerceIn(0f, 1f)
    }
    if (appPalette == com.example.ui.theme.AppThemePalette.SLATE_BLUE) {
        return if (isDark) {
            val coolTint = Color(0xFF14202C).copy(alpha = 0.56f)
            val warmTint = Color(0xFF283A4C).copy(alpha = 0.50f)
            val coolEdge = Color(0xFF8EC5E8)
            val warmEdge = Color(0xFFDCE8F2)
            CampOverlayPalette(
                glassTint = lerp(coolTint, warmTint, warmth * 0.65f),
                frostEdge = lerp(coolEdge, warmEdge, warmth * 0.55f),
                crackColor = Color(0xFFE4F0FA),
                sparkleColor = Color(0xFFC8E2F8),
                flameOuter = lerp(Color(0xFF3E95E0), Color(0xFF6C7A89), warmth * 0.35f),
                flameMid = Color(0xFF9CD4FA),
                flameCore = Color(0xFFFFFFFF),
                haloColor = Color(0xFF79B8EC),
                bubbleBg = Color(0xEB151E28),
                bubbleBorder = lerp(coolEdge, warmEdge, warmth * 0.5f).copy(alpha = 0.85f),
                bubbleTextPrimary = Color(0xFFF4F8FC),
                bubbleTextSecondary = Color(0xFFB3C3D2)
            )
        } else {
            val coolTint = Color(0xFF536373).copy(alpha = 0.38f)
            val warmTint = Color(0xFF6C7A89).copy(alpha = 0.32f)
            val coolEdge = Color(0xFFDCE7F2)
            val warmEdge = Color(0xFFFFFFFF)
            CampOverlayPalette(
                glassTint = lerp(coolTint, warmTint, warmth * 0.55f),
                frostEdge = lerp(coolEdge, warmEdge, warmth * 0.55f),
                crackColor = Color(0xFFF5F9FD),
                sparkleColor = Color(0xFFFFFFFF),
                flameOuter = Color(0xFF3B8BD6),
                flameMid = Color(0xFF9BD4FF),
                flameCore = Color(0xFFFFFFFF),
                haloColor = Color(0xFF69B5F5),
                bubbleBg = Color(0xF7F8FAFC),
                bubbleBorder = Color(0xFF6C7A89).copy(alpha = 0.60f),
                bubbleTextPrimary = Color(0xFF1D2733),
                bubbleTextSecondary = Color(0xFF526375)
            )
        }
    }
    return if (isDark) {
        val icyTint = Color(0xFF1E3A4C).copy(alpha = 0.54f)
        val warmTint = Color(0xFF4B1E28).copy(alpha = 0.50f)
        val icyEdge = Color(0xFF6BC2F5)
        val warmEdge = Color(0xFFFFB878)
        CampOverlayPalette(
            glassTint = lerp(icyTint, warmTint, warmth * 0.72f),
            frostEdge = lerp(icyEdge, warmEdge, warmth * 0.68f),
            crackColor = lerp(Color(0xFFD8F2FF), Color(0xFFFFE1C2), warmth * 0.55f),
            sparkleColor = lerp(Color(0xFFA8E5FF), Color(0xFFFFD9A0), warmth * 0.65f),
            flameOuter = lerp(Color(0xFF2896FF), Color(0xFFFF7A30), warmth * 0.40f),
            flameMid = lerp(Color(0xFF7AD8FF), Color(0xFFFFC95C), warmth * 0.48f),
            flameCore = Color(0xFFFFFBF0),
            haloColor = lerp(Color(0xFF4FC3FF), Color(0xFFFFA955), warmth * 0.50f),
            bubbleBg = Color(0xEB240B10),
            bubbleBorder = lerp(icyEdge, warmEdge, warmth * 0.65f).copy(alpha = 0.85f),
            bubbleTextPrimary = Color(0xFFFFF6EE),
            bubbleTextSecondary = Color(0xFFE3C2B2)
        )
    } else {
        val coolTint = Color(0xFF8C4C5C).copy(alpha = 0.36f)
        val warmTint = Color(0xFFD99A6C).copy(alpha = 0.30f)
        val coolEdge = Color(0xFFFFC9B5)
        val warmEdge = Color(0xFFFFE4A3)
        CampOverlayPalette(
            glassTint = lerp(coolTint, warmTint, warmth * 0.70f),
            frostEdge = lerp(coolEdge, warmEdge, warmth * 0.65f),
            crackColor = lerp(Color(0xFFFFF5EE), Color(0xFFFFE8C4), warmth * 0.50f),
            sparkleColor = lerp(Color(0xFFFFFFFF), Color(0xFFFFE59E), warmth * 0.55f),
            flameOuter = lerp(Color(0xFF39A9FF), Color(0xFFFF8638), warmth * 0.55f),
            flameMid = lerp(Color(0xFF8CE2FF), Color(0xFFFFD469), warmth * 0.58f),
            flameCore = Color(0xFFFFFFF7),
            haloColor = lerp(Color(0xFF5DCBFF), Color(0xFFFFB85C), warmth * 0.60f),
            bubbleBg = Color(0xF5FFF9F4),
            bubbleBorder = lerp(Color(0xFF9F4745), Color(0xFFC97848), warmth * 0.55f).copy(alpha = 0.65f),
            bubbleTextPrimary = Color(0xFF280B0E),
            bubbleTextSecondary = Color(0xFF7D4B46)
        )
    }
}

internal fun DrawScope.drawFrostedCrackedGlass(
    palette: CampOverlayPalette,
    alpha: Float,
    timeSec: Float,
    cornerRadiusPx: Float
) {
    if (alpha <= 0.005f) return

    val w = size.width
    val h = size.height

    // 1. Soft translucent tinted glass wash (changes with theme & animation warmth)
    drawRoundRect(
        brush = Brush.linearGradient(
            colors = listOf(
                palette.glassTint.copy(alpha = palette.glassTint.alpha * alpha * 0.85f),
                palette.glassTint.copy(alpha = palette.glassTint.alpha * alpha * 1.15f),
                palette.glassTint.copy(alpha = palette.glassTint.alpha * alpha * 0.90f)
            ),
            start = Offset(0f, 0f),
            end = Offset(w, h)
        ),
        cornerRadius = CornerRadius(cornerRadiusPx, cornerRadiusPx)
    )

    // 2. Luminous edge frost & subtle inner glow rim
    drawRoundRect(
        brush = Brush.radialGradient(
            colors = listOf(Color.Transparent, palette.frostEdge.copy(alpha = 0.24f * alpha)),
            center = Offset(w * 0.5f, h * 0.5f),
            radius = maxOf(w, h) * 0.62f
        ),
        cornerRadius = CornerRadius(cornerRadiusPx, cornerRadiusPx)
    )

    // Moving glossy reflection band across the glass
    val sweepX = ((timeSec * 0.22f) % 1.6f - 0.3f) * w
    drawRoundRect(
        brush = Brush.linearGradient(
            colors = listOf(
                Color.Transparent,
                Color.White.copy(alpha = 0.14f * alpha),
                Color.Transparent
            ),
            start = Offset(sweepX - w * 0.18f, 0f),
            end = Offset(sweepX + w * 0.18f, h)
        ),
        cornerRadius = CornerRadius(cornerRadiusPx, cornerRadiusPx)
    )

    // 3. Delicate cracked glass hairlines (inspired by the reference video)
    val crackAlpha = alpha * 0.58f
    val mainCrack = Path().apply {
        moveTo(w * 0.04f, h * 0.18f)
        lineTo(w * 0.16f, h * 0.38f)
        lineTo(w * 0.27f, h * 0.66f)
        lineTo(w * 0.34f, h * 0.98f)
    }
    drawPath(mainCrack, palette.crackColor.copy(alpha = crackAlpha), style = Stroke(width = 1.6f, cap = StrokeCap.Round))

    val crackBranch1 = Path().apply {
        moveTo(w * 0.16f, h * 0.38f)
        lineTo(w * 0.08f, h * 0.56f)
        lineTo(w * 0.02f, h * 0.62f)
    }
    drawPath(crackBranch1, palette.crackColor.copy(alpha = crackAlpha * 0.65f), style = Stroke(width = 1.1f))

    val crackBranch2 = Path().apply {
        moveTo(w * 0.27f, h * 0.66f)
        lineTo(w * 0.39f, h * 0.54f)
        lineTo(w * 0.45f, h * 0.36f)
    }
    drawPath(crackBranch2, palette.crackColor.copy(alpha = crackAlpha * 0.55f), style = Stroke(width = 1.0f))

    val rightCrack = Path().apply {
        moveTo(w * 0.95f, h * 0.22f)
        lineTo(w * 0.86f, h * 0.44f)
        lineTo(w * 0.92f, h * 0.64f)
        lineTo(w * 0.98f, h * 0.78f)
    }
    drawPath(rightCrack, palette.crackColor.copy(alpha = crackAlpha * 0.7f), style = Stroke(width = 1.3f))

    val rightBranch = Path().apply {
        moveTo(w * 0.86f, h * 0.44f)
        lineTo(w * 0.77f, h * 0.34f)
    }
    drawPath(rightBranch, palette.crackColor.copy(alpha = crackAlpha * 0.45f), style = Stroke(width = 0.9f))

    // 4. Drifting micro-frost / stardust sparkles
    val sparkleCount = 22
    for (i in 0 until sparkleCount) {
        val seed = i * 37.7f
        val px = ((sin(seed) * 0.5f + 0.5f) * 0.92f + 0.04f) * w + sin(timeSec * 0.6f + seed) * 4f
        val py = (((cos(seed * 1.3f) * 0.5f + 0.5f) + timeSec * 0.015f) % 1f) * h
        val twinkle = (sin(timeSec * (2.2f + (i % 4) * 0.6f) + seed) * 0.5f + 0.5f)
        val r = 1.1f + (i % 3) * 0.8f
        drawCircle(
            color = palette.sparkleColor.copy(alpha = alpha * (0.18f + twinkle * 0.55f)),
            radius = r,
            center = Offset(px, py)
        )
    }

    // 5. Crisp glowing frosted rim border matching card corner radius
    drawRoundRect(
        color = palette.frostEdge.copy(alpha = 0.78f * alpha),
        cornerRadius = CornerRadius(cornerRadiusPx, cornerRadiusPx),
        style = Stroke(width = 2.6f)
    )
    drawRoundRect(
        color = Color.White.copy(alpha = 0.35f * alpha),
        topLeft = Offset(1.5f, 1.5f),
        size = Size(w - 3f, h - 3f),
        cornerRadius = CornerRadius((cornerRadiusPx - 1.5f).coerceAtLeast(1f), (cornerRadiusPx - 1.5f).coerceAtLeast(1f)),
        style = Stroke(width = 1.0f)
    )
}

internal fun DrawScope.drawPixelRect(
    originX: Float,
    originY: Float,
    px: Float,
    col: Int,
    row: Int,
    wCols: Int = 1,
    hRows: Int = 1,
    color: Color
) {
    drawRect(
        color = color,
        topLeft = Offset(originX + col * px, originY + row * px),
        size = Size(px * wCols + 0.4f, px * hRows + 0.4f)
    )
}

/**
 * Cozy wooden supply crate sitting next to the tent (from the video's left corner).
 */
internal fun DrawScope.drawSupplyCrate(
    centerX: Float,
    groundY: Float,
    px: Float,
    scale: Float,
    alpha: Float
) {
    if (scale <= 0.02f || alpha <= 0.02f) return
    val p = px * scale
    val ox = centerX - 3.5f * p
    val oy = groundY - 4f * p
    // Shadow
    drawOval(
        color = Color.Black.copy(alpha = 0.28f * alpha),
        topLeft = Offset(ox - p * 0.5f, groundY - p * 0.6f),
        size = Size(p * 8f, p * 1.4f)
    )
    val darkWood = Color(0xFF8C6239).copy(alpha = alpha)
    val midWood = Color(0xFFC49A6C).copy(alpha = alpha)
    val lightWood = Color(0xFFEBD0AC).copy(alpha = alpha)
    drawPixelRect(ox, oy, p, 0, 0, 7, 4, darkWood)
    drawPixelRect(ox, oy, p, 0, 0, 7, 1, lightWood)
    drawPixelRect(ox, oy, p, 1, 1, 5, 2, midWood)
    drawPixelRect(ox, oy, p, 2, 1, 1, 2, lightWood)
    drawPixelRect(ox, oy, p, 4, 2, 2, 1, darkWood)
}

/**
 * Cozy white pixel-art camper tent with warm golden interior glow (inspired by the video).
 */
internal fun DrawScope.drawPixelTent(
    centerX: Float,
    groundY: Float,
    px: Float,
    scale: Float,
    alpha: Float,
    timeSec: Float
) {
    if (scale <= 0.02f || alpha <= 0.02f) return
    val p = px * scale
    val wCols = 18
    val hRows = 15
    val ox = centerX - (wCols * p) / 2f
    val oy = groundY - hRows * p

    val flicker = (sin(timeSec * 6.5f) * 0.06f + cos(timeSec * 11.2f) * 0.04f)
    // Warm tent glow onto card surface
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                Color(0xFFFFD97D).copy(alpha = (0.46f + flicker) * alpha),
                Color(0xFFFFA94D).copy(alpha = 0.18f * alpha),
                Color.Transparent
            ),
            center = Offset(centerX + p * 2.5f, groundY - p * 4.5f),
            radius = p * 15f
        ),
        center = Offset(centerX + p * 2.5f, groundY - p * 4.5f),
        radius = p * 15f
    )

    // Soft ground shadow
    drawOval(
        color = Color.Black.copy(alpha = 0.34f * alpha),
        topLeft = Offset(ox - p * 1.4f, groundY - p * 1.1f),
        size = Size(p * (wCols + 2.8f), p * 2.5f)
    )

    val roofLight = Color(0xFFFFFAF2).copy(alpha = alpha)
    val roofMid = Color(0xFFECE2D6).copy(alpha = alpha)
    val roofShade = Color(0xFFCBBBA8).copy(alpha = alpha)
    val trim = Color(0xFF6B4E3D).copy(alpha = alpha)
    val ropeColor = Color(0xFFD9C5AC).copy(alpha = alpha * 0.85f)
    val doorDark = Color(0xFF5A3724).copy(alpha = alpha)
    val lampGlow = Color(0xFFFFD469).copy(alpha = alpha)
    val lampCore = Color(0xFFFFF8DC).copy(alpha = alpha)

    // Subtle guy-line ropes + tiny ground pegs on both sides
    drawLine(
        color = ropeColor,
        start = Offset(ox + p * 2.5f, oy + p * 6.5f),
        end = Offset(ox - p * 1.2f, groundY - p * 0.3f),
        strokeWidth = (p * 0.35f).coerceAtLeast(1f)
    )
    drawLine(
        color = ropeColor,
        start = Offset(ox + p * 15.5f, oy + p * 6.5f),
        end = Offset(ox + p * 19.2f, groundY - p * 0.3f),
        strokeWidth = (p * 0.35f).coerceAtLeast(1f)
    )
    drawPixelRect(ox, oy, p, -1, 14, 1, 1, trim)
    drawPixelRect(ox, oy, p, 18, 14, 1, 1, trim)

    // Peaked A-frame ridge & sloped canvas body (15 rows tall — taller than the camper!)
    drawPixelRect(ox, oy, p, 7, 1, 4, 1, roofLight)
    drawPixelRect(ox, oy, p, 5, 2, 8, 2, roofLight)
    drawPixelRect(ox, oy, p, 4, 4, 10, 2, roofLight)
    drawPixelRect(ox, oy, p, 3, 6, 12, 2, roofMid)
    drawPixelRect(ox, oy, p, 2, 8, 14, 2, roofMid)
    drawPixelRect(ox, oy, p, 1, 10, 16, 2, roofShade)
    drawPixelRect(ox, oy, p, 0, 12, 18, 3, roofShade)

    // Bright canvas ridge highlights & folded seams
    drawPixelRect(ox, oy, p, 6, 2, 5, 1, Color.White.copy(alpha = alpha))
    drawPixelRect(ox, oy, p, 5, 3, 2, 1, Color.White.copy(alpha = alpha))
    drawPixelRect(ox, oy, p, 1, 10, 2, 5, roofShade)
    drawPixelRect(ox, oy, p, 5, 4, 1, 11, roofMid)
    drawPixelRect(ox, oy, p, 9, 2, 1, 13, roofLight)

    // Wooden center ridge cap & bottom base trim
    drawPixelRect(ox, oy, p, 8, 0, 2, 1, trim)
    drawPixelRect(ox, oy, p, 0, 14, 18, 1, trim)

    // Tall warm glowing open doorway facing the campfire
    drawPixelRect(ox, oy, p, 10, 6, 5, 9, doorDark)
    drawPixelRect(ox, oy, p, 11, 7, 3, 8, lampGlow)
    drawPixelRect(ox, oy, p, 12, 8, 1, 3, lampCore)
    drawPixelRect(ox, oy, p, 10, 5, 5, 1, trim)

    // Rolled cozy bedroll peeking inside left side of tent
    drawPixelRect(ox, oy, p, 3, 11, 4, 3, Color(0xFFD98A6C).copy(alpha = alpha))
    drawPixelRect(ox, oy, p, 3, 11, 3, 1, Color(0xFFFFD7BA).copy(alpha = alpha))
    drawPixelRect(ox, oy, p, 4, 12, 2, 1, Color(0xFF9E4E3D).copy(alpha = alpha))
}

/**
 * Glowing pixel spirit-campfire ring (cyan-blue to warm amber as scene progresses).
 */
internal fun DrawScope.drawSpiritCampfire(
    centerX: Float,
    groundY: Float,
    px: Float,
    scale: Float,
    palette: CampOverlayPalette,
    timeSec: Float,
    alpha: Float
) {
    if (scale <= 0.02f || alpha <= 0.02f) return
    val p = px * scale
    val pulse = (sin(timeSec * 8.5f) * 0.12f + cos(timeSec * 13.7f) * 0.06f)
    val haloRadius = p * (11f + pulse * 8f)

    // Radiant halo & ring aura (inspired by the glowing blue ring in the video!)
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                palette.flameCore.copy(alpha = 0.55f * alpha),
                palette.haloColor.copy(alpha = (0.45f + pulse * 0.4f) * alpha),
                palette.flameOuter.copy(alpha = 0.18f * alpha),
                Color.Transparent
            ),
            center = Offset(centerX, groundY - p * 1.5f),
            radius = haloRadius
        ),
        center = Offset(centerX, groundY - p * 1.5f),
        radius = haloRadius
    )

    // Crisp luminous ring on the ground
    drawOval(
        color = palette.flameMid.copy(alpha = (0.72f + pulse * 0.5f) * alpha),
        topLeft = Offset(centerX - p * 4.8f, groundY - p * 1.6f),
        size = Size(p * 9.6f, p * 3.0f),
        style = Stroke(width = p * 0.7f)
    )

    // Stone ring & crossed firewood logs
    val ox = centerX - 3f * p
    val oy = groundY - 5f * p
    val logDark = Color(0xFF4A2E1B).copy(alpha = alpha)
    val stone = Color(0xFF7D8591).copy(alpha = alpha)
    drawPixelRect(ox, oy, p, 0, 4, 2, 1, stone)
    drawPixelRect(ox, oy, p, 4, 4, 2, 1, stone)
    drawPixelRect(ox, oy, p, 1, 3, 4, 2, logDark)

    // Animated dancing pixel flame
    val sway = (sin(timeSec * 10f) * 0.6f).toInt()
    val tall = if (sin(timeSec * 12f) > 0f) 1 else 0
    drawPixelRect(ox, oy, p, 1, 2, 4, 2, palette.flameOuter.copy(alpha = alpha))
    drawPixelRect(ox, oy, p, 2 + sway, 1 - tall, 2, 2 + tall, palette.flameOuter.copy(alpha = alpha))
    drawPixelRect(ox, oy, p, 2, 2, 2, 2, palette.flameMid.copy(alpha = alpha))
    drawPixelRect(ox, oy, p, 2 + sway, 1, 1, 2, palette.flameMid.copy(alpha = alpha))
    drawPixelRect(ox, oy, p, 2, 2, 1, 1, palette.flameCore.copy(alpha = alpha))

    // Rising glowing ember sparks
    for (i in 0 until 5) {
        val phase = ((timeSec * (0.9f + i * 0.2f) + i * 0.37f) % 1f)
        val sx = centerX + sin(timeSec * 4f + i * 2.1f) * p * 3.2f
        val sy = groundY - p * 2.5f - phase * p * 10f
        val sAlpha = (1f - phase) * alpha * 0.9f
        drawRect(
            color = lerp(palette.flameCore, palette.flameMid, phase).copy(alpha = sAlpha),
            topLeft = Offset(sx, sy),
            size = Size(p * 0.75f, p * 0.75f)
        )
    }
}

/**
 * Adorable pixel-art explorer/camper character with walk cycle, carrying bundle,
 * seated campfire pose, blinking, and upward eye-gaze when speaking to the user!
 */
internal fun DrawScope.drawCamperCharacter(
    centerX: Float,
    groundY: Float,
    px: Float,
    pose: CamperPose,
    facingRight: Boolean,
    timeSec: Float,
    alpha: Float,
    lookUpProgress: Float,
    mouthOpen: Boolean
) {
    if (alpha <= 0.02f) return
    val p = px
    val dir = if (facingRight) 1f else -1f

    val walkCycle = sin(timeSec * 14f)
    val bob = when (pose) {
        CamperPose.WALK_CARRY, CamperPose.WALK_EMPTY -> kotlin.math.abs(walkCycle) * -0.9f * p
        CamperPose.SET_CAMP -> sin(timeSec * 10f) * 0.5f * p
        CamperPose.SIT_FIRE, CamperPose.LOOK_UP_TALK -> sin(timeSec * 3.2f) * 0.25f * p
        CamperPose.WAVE_GOODBYE -> sin(timeSec * 5.0f) * 0.35f * p
    }
    val sitDrop = if (pose == CamperPose.SIT_FIRE || pose == CamperPose.LOOK_UP_TALK) p * 1.4f else 0f

    // Ground shadow
    drawOval(
        color = Color.Black.copy(alpha = 0.34f * alpha),
        topLeft = Offset(centerX - p * 3.6f, groundY - p * 0.9f),
        size = Size(p * 7.2f, p * 1.8f)
    )

    // Helper that supports horizontal flipping cleanly around centerX
    fun cell(col: Int, row: Int, wCols: Int = 1, hRows: Int = 1, color: Color) {
        val x = if (facingRight) {
            centerX + (col - 3.5f) * p
        } else {
            centerX - (col - 3.5f + wCols) * p
        }
        val y = groundY - 12f * p + row * p + bob + sitDrop
        drawRect(
            color = color.copy(alpha = color.alpha * alpha),
            topLeft = Offset(x, y),
            size = Size(p * wCols + 0.4f, p * hRows + 0.4f)
        )
    }

    val hairDark = Color(0xFF5A3122)
    val hairHighlight = Color(0xFF9C5B34)
    val skin = Color(0xFFFFD5B0)
    val skinBlush = Color(0xFFFFA59A)
    val eyeDark = Color(0xFF22110E)
    val tunicMain = Color(0xFF3A7B7C)
    val tunicTrim = Color(0xFFF6C27D)
    val scarf = Color(0xFFC94F48)
    val pants = Color(0xFF423438)
    val boot = Color(0xFF2A1916)
    val bundleBag = Color(0xFFD9C7AE)
    val bundleStrap = Color(0xFF7D5333)

    // Carrying tent/supply pack behind back during walk-in
    if (pose == CamperPose.WALK_CARRY) {
        cell(-3, 4, 3, 5, bundleBag)
        cell(-3, 4, 3, 1, Color(0xFFFFF5E8))
        cell(-2, 5, 1, 3, bundleStrap)
        cell(-3, 6, 3, 1, bundleStrap)
        cell(-2, 3, 2, 1, Color(0xFF9C6644)) // rolled firewood
    }

    // Head hair & cute fluffy top tuft
    cell(1, 0, 5, 1, hairHighlight)
    cell(0, 1, 7, 2, hairDark)
    cell(1, 1, 2, 1, hairHighlight)
    cell(0, 2, 2, 3, hairDark)
    cell(6, 2, 1, 2, hairDark)

    // Face
    cell(2, 2, 4, 3, skin)
    cell(1, 3, 1, 2, skin)
    // Cute rosy cheeks
    cell(2, 4, 1, 1, skinBlush.copy(alpha = 0.72f))
    cell(5, 4, 1, 1, skinBlush.copy(alpha = 0.72f))

    // Eyes: blink periodically, shift upward when looking up at the user!
    val blink = (timeSec % 3.6f) > 3.46f
    val eyeRow = if (lookUpProgress > 0.35f) 2 else 3
    if (blink) {
        cell(3, 3, 1, 1, hairDark)
        cell(5, 3, 1, 1, hairDark)
    } else {
        cell(3, eyeRow, 1, 1, eyeDark)
        cell(5, eyeRow, 1, 1, eyeDark)
        // Bright catchlight when looking at user!
        if (lookUpProgress > 0.3f) {
            val sparkleX = if (facingRight) centerX + (3 - 3.5f) * p else centerX - (3 - 3.5f + 1) * p
            val sparkleY = groundY - 12f * p + eyeRow * p + bob + sitDrop
            drawRect(Color.White.copy(alpha = 0.9f * alpha), Offset(sparkleX, sparkleY), Size(p * 0.42f, p * 0.42f))
            val sparkleX2 = if (facingRight) centerX + (5 - 3.5f) * p else centerX - (5 - 3.5f + 1) * p
            drawRect(Color.White.copy(alpha = 0.9f * alpha), Offset(sparkleX2, sparkleY), Size(p * 0.42f, p * 0.42f))
        }
    }

    // Little animated talking mouth when speaking!
    if (mouthOpen) {
        cell(4, 4, 1, 1, Color(0xFFA63A3A))
    }

    // Cozy crimson scarf
    cell(1, 5, 5, 1, scarf)
    cell(0, 6, 2, 1, scarf)

    // Explorer tunic torso
    cell(1, 6, 5, 3, tunicMain)
    cell(2, 6, 3, 1, tunicTrim)
    cell(1, 8, 5, 1, bundleStrap)

    // Arms (wave up cheerfully during goodbye or reach out toward fire!)
    when (pose) {
        CamperPose.WAVE_GOODBYE -> {
            val waveLift = if (sin(timeSec * 12f) > 0f) 0 else 1
            cell(6, 4 - waveLift, 1, 3, skin)
            cell(6, 5, 1, 2, tunicMain)
            cell(0, 6, 1, 2, tunicMain)
            cell(0, 8, 1, 1, skin)
        }
        CamperPose.SET_CAMP -> {
            cell(6, 6, 2, 1, tunicMain)
            cell(8, 6, 1, 1, skin)
            cell(0, 6, 1, 2, tunicMain)
        }
        CamperPose.SIT_FIRE, CamperPose.LOOK_UP_TALK -> {
            // Warm hands held toward the campfire
            cell(6, 7, 1, 1, tunicMain)
            cell(7, 7, 1, 1, skin)
            cell(0, 7, 1, 1, tunicMain)
            cell(0, 8, 1, 1, skin)
        }
        CamperPose.WALK_CARRY -> {
            cell(0, 6, 1, 2, tunicMain)
            cell(6, 6, 1, 2, tunicMain)
            cell(6, 8, 1, 1, skin)
        }
        CamperPose.WALK_EMPTY -> {
            val swing = if (walkCycle > 0f) 1 else 0
            cell(0, 6 + swing, 1, 2, tunicMain)
            cell(6, 7 - swing, 1, 2, tunicMain)
            cell(6, 9 - swing, 1, 1, skin)
        }
    }

    // Legs & boots
    if (pose == CamperPose.SIT_FIRE || pose == CamperPose.LOOK_UP_TALK) {
        // Seated crossed legs
        cell(2, 9, 4, 1, pants)
        cell(5, 9, 2, 1, boot)
    } else if (pose == CamperPose.WALK_CARRY || pose == CamperPose.WALK_EMPTY) {
        val step = if (walkCycle > 0f) 1 else 0
        cell(2 - step, 9, 2, 2, pants)
        cell(4 + step, 9, 2, 2, pants)
        cell(2 - step, 11, 2, 1, boot)
        cell(4 + step, 11, 2, 1, boot)
    } else {
        cell(2, 9, 2, 2, pants)
        cell(4, 9, 2, 2, pants)
        cell(2, 11, 2, 1, boot)
        cell(4, 11, 2, 1, boot)
    }

    // Small dust puff behind walking boots
    if ((pose == CamperPose.WALK_CARRY || pose == CamperPose.WALK_EMPTY) && kotlin.math.abs(walkCycle) > 0.72f) {
        val dustX = centerX - dir * p * 4.2f
        drawCircle(
            color = Color.White.copy(alpha = 0.42f * alpha),
            radius = p * 0.9f,
            center = Offset(dustX, groundY - p * 0.6f)
        )
    }
}

/**
 * Tiny celebration / camp-unfold burst sparkles.
 */
internal fun DrawScope.drawCampBurst(
    centerX: Float,
    centerY: Float,
    radius: Float,
    progress: Float,
    color: Color
) {
    if (progress <= 0f || progress >= 1f) return
    val fade = (1f - progress)
    for (i in 0 until 8) {
        val angle = (i * (2.0 * PI / 8.0)) + progress * 0.5
        val r = radius * progress
        val x = centerX + (cos(angle) * r).toFloat()
        val y = centerY + (sin(angle) * r).toFloat()
        drawCircle(
            color = color.copy(alpha = fade * 0.9f),
            radius = (2.8f + (i % 2) * 1.4f) * (0.4f + fade * 0.6f),
            center = Offset(x, y)
        )
    }
}
