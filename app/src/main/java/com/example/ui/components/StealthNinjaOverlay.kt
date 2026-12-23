package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.strings.AppStrings
import com.example.ui.theme.BurgundyDeep
import com.example.ui.theme.ChampagneGoldAccent
import com.example.ui.theme.LocalFinanceColors
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.random.Random

enum class NinjaSide {
    LEFT,
    RIGHT,
    TOP_LEFT,
    TOP_RIGHT,
    BOTTOM_LEFT,
    BOTTOM_RIGHT
}

private enum class NinjaPose { IDLE, SLASH, DASH }

private enum class DuelStage { FIGHTING, TRUCE_WAIT, VANISHING, DONE }

private class FighterState(
    var x: Float,
    var y: Float,
    var scale: Float = 1f,
    var rot: Float = 0f,
    var alpha: Float = 0f,
    var facingRight: Boolean = true,
    var pose: NinjaPose = NinjaPose.DASH
)

/**
 * Epic 10-second anime-style duel between the Black Ninja (Gold/Cyan Lightning)
 * and the Red Ninja (Crimson/Ember Flame), with clashes, shockwaves, elemental beam
 * struggle, aerial X-slash finisher, screen shake, and smoke-bomb vanish.
 * After the duel ends, both ninjas pause together and ask the user in BOTH Bangla
 * and English if today's expenses were updated.
 */
@Composable
fun StealthNinjaOverlay(
    sessionKey: Int,
    entrySide: NinjaSide,
    exitSide: NinjaSide,
    strings: AppStrings,
    onAddExpenseClick: () -> Unit,
    onFinished: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = LocalFinanceColors.current
    val density = LocalDensity.current

    val redEntrySide = remember(entrySide) { oppositeSide(entrySide) }
    val redExitSide = remember(exitSide) { oppositeSide(exitSide) }

    val blackStart = remember(entrySide) { entryOffset(entrySide) }
    val redStart = remember(redEntrySide) { entryOffset(redEntrySide) }

    var stage by remember(sessionKey) { mutableStateOf(DuelStage.FIGHTING) }
    var showBubble by remember(sessionKey) { mutableStateOf(false) }
    var dismissRequested by remember(sessionKey) { mutableStateOf(false) }
    var skipFightRequested by remember(sessionKey) { mutableStateOf(false) }

    // Frame-synced render states
    val black = remember(sessionKey) { FighterState(blackStart.x, blackStart.y) }
    val red = remember(sessionKey) { FighterState(redStart.x, redStart.y) }
    var frameTick by remember(sessionKey) { mutableIntStateOf(0) }
    var timeSec by remember(sessionKey) { mutableFloatStateOf(0f) }

    var shakeX by remember(sessionKey) { mutableFloatStateOf(0f) }
    var shakeY by remember(sessionKey) { mutableFloatStateOf(0f) }
    var shakeStrength by remember(sessionKey) { mutableFloatStateOf(0f) }
    var flashAlpha by remember(sessionKey) { mutableFloatStateOf(0f) }
    var flashTint by remember(sessionKey) { mutableStateOf(Color.White) }
    var speedLineIntensity by remember(sessionKey) { mutableFloatStateOf(0f) }
    var speedFocal by remember(sessionKey) { mutableStateOf(Offset(0.5f, 0.42f)) }
    var beamIntensity by remember(sessionKey) { mutableFloatStateOf(0f) }
    var battleDimAlpha by remember(sessionKey) { mutableFloatStateOf(0f) }

    val slashArcs = remember(sessionKey) { mutableStateListOf<FightSlashArc>() }
    val clashBursts = remember(sessionKey) { mutableStateListOf<FightClashBurst>() }
    val particles = remember(sessionKey) { mutableStateListOf<FightParticle>() }
    val smokeClouds = remember(sessionKey) { mutableStateListOf<FightSmokeCloud>() }
    val lightningBolts = remember(sessionKey) { mutableStateListOf<FightLightningBolt>() }
    val afterimages = remember(sessionKey) { mutableStateListOf<FightAfterimage>() }

    var vfxId = remember(sessionKey) { 1L }
    val rng = remember(sessionKey) { Random(sessionKey * 7919L + entrySide.ordinal * 31L) }

    val infiniteTransition = rememberInfiniteTransition(label = "truce_bob")
    val idleBobDp by infiniteTransition.animateFloat(
        initialValue = -3f,
        targetValue = 3f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bob"
    )
    val auraPulse by infiniteTransition.animateFloat(
        initialValue = 0.25f,
        targetValue = 0.58f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "aura"
    )

    fun spawnBurst(at: Offset, maxRadius: Float, shake: Float, flash: Float, colorA: Color, colorB: Color, sparkCount: Int = 16) {
        clashBursts.add(FightClashBurst(vfxId++, at, maxRadius, colorA, colorB))
        shakeStrength = maxOf(shakeStrength, shake)
        if (flash > 0f) {
            flashAlpha = maxOf(flashAlpha, flash)
            flashTint = if (rng.nextBoolean()) NinjaPalette.GoldCore else Color.White
        }
        repeat(sparkCount) { i ->
            val ang = (2.0 * PI * i / sparkCount) + (rng.nextFloat() - 0.5f) * 0.45f
            val spd = 0.35f + rng.nextFloat() * 0.95f
            val col = when (i % 3) {
                0 -> NinjaPalette.GoldPrimary
                1 -> NinjaPalette.CrimsonPrimary
                else -> NinjaPalette.CyanPrimary
            }
            particles.add(
                FightParticle(
                    id = vfxId++,
                    x = at.x,
                    y = at.y,
                    vx = (cos(ang) * spd).toFloat(),
                    vy = (sin(ang) * spd).toFloat(),
                    sizeDp = 2.5f + rng.nextFloat() * 3.5f,
                    color = col,
                    isStreak = i % 2 == 0,
                    life = 0.38f + rng.nextFloat() * 0.32f
                )
            )
        }
    }

    fun spawnSlash(at: Offset, isRed: Boolean, radiusDp: Float, rotDeg: Float, sweep: Float, thickness: Float = 10f) {
        val useCyan = !isRed && rng.nextBoolean()
        slashArcs.add(
            FightSlashArc(
                id = vfxId++,
                center = at,
                radiusDp = radiusDp,
                rotationDeg = rotDeg,
                startAngle = if (sweep >= 0f) -110f else -70f,
                sweepAngle = sweep,
                primaryColor = when {
                    isRed -> NinjaPalette.CrimsonPrimary
                    useCyan -> NinjaPalette.CyanPrimary
                    else -> NinjaPalette.GoldPrimary
                },
                coreColor = when {
                    isRed -> NinjaPalette.CrimsonCore
                    useCyan -> NinjaPalette.CyanCore
                    else -> NinjaPalette.GoldCore
                },
                glowColor = when {
                    isRed -> NinjaPalette.EmberOrange
                    useCyan -> NinjaPalette.CyanGlow
                    else -> NinjaPalette.GoldGlow
                },
                thicknessDp = thickness
            )
        )
    }

    fun spawnSmokeCluster(at: Offset, tint: Color, sizeDp: Float = 52f, count: Int = 5) {
        repeat(count) { i ->
            val ang = (2.0 * PI * i / count) + rng.nextFloat() * 0.4
            smokeClouds.add(
                FightSmokeCloud(
                    id = vfxId++,
                    x = at.x + (cos(ang) * (0.025 + rng.nextFloat() * 0.03)).toFloat(),
                    y = at.y + (sin(ang) * (0.02 + rng.nextFloat() * 0.02)).toFloat(),
                    maxRadiusDp = sizeDp * (0.7f + rng.nextFloat() * 0.5f),
                    tint = tint,
                    duration = 0.52f + rng.nextFloat() * 0.25f
                )
            )
        }
    }

    fun spawnBolt(from: Offset, to: Offset, color: Color) {
        lightningBolts.add(FightLightningBolt(vfxId++, from, to, color, rng.nextInt(10000)))
    }

    fun stepVfx(dt: Float) {
        val slashIter = slashArcs.iterator()
        while (slashIter.hasNext()) {
            val s = slashIter.next()
            s.age += dt
            if (s.age >= s.duration) slashIter.remove()
        }
        val burstIter = clashBursts.iterator()
        while (burstIter.hasNext()) {
            val b = burstIter.next()
            b.age += dt
            if (b.age >= b.duration) burstIter.remove()
        }
        val partIter = particles.iterator()
        while (partIter.hasNext()) {
            val p = partIter.next()
            p.age += dt
            p.x += p.vx * dt
            p.y += p.vy * dt
            p.vx *= 0.94f
            p.vy = p.vy * 0.94f + 0.18f * dt
            if (p.age >= p.life) partIter.remove()
        }
        val smokeIter = smokeClouds.iterator()
        while (smokeIter.hasNext()) {
            val c = smokeIter.next()
            c.age += dt
            if (c.age >= c.duration) smokeIter.remove()
        }
        val boltIter = lightningBolts.iterator()
        while (boltIter.hasNext()) {
            val b = boltIter.next()
            b.age += dt
            if (b.age >= b.duration) boltIter.remove()
        }
        val ghostIter = afterimages.iterator()
        while (ghostIter.hasNext()) {
            val g = ghostIter.next()
            g.alpha -= dt * 2.1f
            if (g.alpha <= 0.02f) ghostIter.remove()
        }

        if (shakeStrength > 0.2f) {
            shakeX = (rng.nextFloat() - 0.5f) * 2f * shakeStrength
            shakeY = (rng.nextFloat() - 0.5f) * 2f * shakeStrength
            shakeStrength *= (1f - dt * 11f).coerceAtLeast(0f)
        } else {
            shakeX = 0f
            shakeY = 0f
            shakeStrength = 0f
        }
        flashAlpha = (flashAlpha - dt * 3.8f).coerceAtLeast(0f)
    }

    LaunchedEffect(sessionKey) {
        delay(350L)
        var lastNanos = withFrameNanos { it }
        var elapsed = 0f
        var lastTriggeredEvent = 0
        var lastGhostTime = 0f
        var lastBeamBoltTime = 0f

        val blackPerch = Offset(0.24f, 0.56f)
        val redPerch = Offset(0.76f, 0.56f)

        // ==== MAIN 10.0-SECOND CHOREOGRAPHED DUEL ====
        while (elapsed < 10.0f && !skipFightRequested) {
            val now = withFrameNanos { it }
            val dt = ((now - lastNanos) / 1_000_000_000f).coerceIn(0.001f, 0.05f)
            lastNanos = now
            elapsed += dt
            timeSec = elapsed

            when {
                // 0.0s - 0.9s: Dual Stealth Entrance from opposite random sides!
                elapsed < 0.9f -> {
                    val t = FastOutSlowInEasing.transform((elapsed / 0.9f).coerceIn(0f, 1f))
                    battleDimAlpha = t * 0.24f
                    black.alpha = (elapsed / 0.22f).coerceIn(0f, 1f)
                    red.alpha = (elapsed / 0.22f).coerceIn(0f, 1f)
                    black.pose = NinjaPose.DASH
                    red.pose = NinjaPose.DASH
                    val bTarget = Offset(0.22f, 0.25f)
                    val rTarget = Offset(0.78f, 0.25f)
                    black.x = lerp(blackStart.x, bTarget.x, t)
                    black.y = lerp(blackStart.y, bTarget.y, t)
                    red.x = lerp(redStart.x, rTarget.x, t)
                    red.y = lerp(redStart.y, rTarget.y, t)
                    black.facingRight = true
                    red.facingRight = false
                    black.rot = (1f - t) * -14f
                    red.rot = (1f - t) * 14f
                    speedLineIntensity = t * 0.35f
                    if (elapsed - lastGhostTime > 0.09f) {
                        lastGhostTime = elapsed
                        afterimages.add(FightAfterimage(false, black.x, black.y, true, 0.28f, 0.96f, black.rot))
                        afterimages.add(FightAfterimage(true, red.x, red.y, false, 0.28f, 0.96f, red.rot))
                    }
                }

                // 0.9s - 2.1s: Clash #1 — Opening Blitz Cross-Blade Collision!
                elapsed < 2.1f -> {
                    val segT = ((elapsed - 0.9f) / 1.2f).coerceIn(0f, 1f)
                    val clashPos = Offset(0.50f, 0.30f)
                    speedFocal = clashPos
                    if (segT < 0.35f) {
                        val p = FastOutSlowInEasing.transform(segT / 0.35f)
                        black.x = lerp(0.22f, clashPos.x - 0.08f, p)
                        black.y = lerp(0.25f, clashPos.y, p)
                        red.x = lerp(0.78f, clashPos.x + 0.08f, p)
                        red.y = lerp(0.25f, clashPos.y, p)
                        black.pose = NinjaPose.SLASH
                        red.pose = NinjaPose.SLASH
                        black.facingRight = true
                        red.facingRight = false
                        black.rot = 10f
                        red.rot = -10f
                        speedLineIntensity = 0.65f
                    } else {
                        if (lastTriggeredEvent < 1) {
                            lastTriggeredEvent = 1
                            spawnBurst(clashPos, 118f, shake = 18f, flash = 0.55f, NinjaPalette.GoldPrimary, NinjaPalette.CrimsonPrimary, 20)
                            spawnSlash(clashPos, false, 95f, -18f, 165f, 11f)
                            spawnSlash(clashPos, true, 98f, 18f, -165f, 11f)
                            spawnBolt(Offset(0.28f, 0.24f), clashPos, NinjaPalette.CyanPrimary)
                            spawnBolt(Offset(0.72f, 0.24f), clashPos, NinjaPalette.CrimsonPrimary)
                        }
                        val rT = FastOutSlowInEasing.transform((segT - 0.35f) / 0.65f)
                        black.x = lerp(clashPos.x - 0.08f, 0.24f, rT)
                        black.y = lerp(clashPos.y, 0.44f, rT) - sin(rT * PI).toFloat() * 0.08f
                        red.x = lerp(clashPos.x + 0.08f, 0.76f, rT)
                        red.y = lerp(clashPos.y, 0.44f, rT) - sin(rT * PI).toFloat() * 0.08f
                        black.pose = NinjaPose.DASH
                        red.pose = NinjaPose.DASH
                        black.rot = -sin(rT * PI).toFloat() * 18f
                        red.rot = sin(rT * PI).toFloat() * 18f
                        speedLineIntensity = (1f - rT) * 0.45f
                    }
                }

                // 2.1s - 4.3s: Rapid 3-Hit Hashira Flurry Exchange across dashboard cards!
                elapsed < 4.3f -> {
                    val seg = ((elapsed - 2.1f) / 2.2f).coerceIn(0f, 1f)
                    val hitIdx = (seg * 3f).toInt().coerceIn(0, 2)
                    val localT = ((seg * 3f) - hitIdx).coerceIn(0f, 1f)
                    val clashPts = listOf(
                        Offset(0.60f, 0.38f),
                        Offset(0.36f, 0.50f),
                        Offset(0.54f, 0.32f)
                    )
                    val cp = clashPts[hitIdx]
                    speedFocal = cp
                    speedLineIntensity = 0.75f

                    val bSign = if (hitIdx % 2 == 0) -1f else 1f
                    val dashT = sin(localT * PI).toFloat()
                    black.x = cp.x + bSign * (0.07f + (1f - dashT) * 0.16f)
                    black.y = cp.y + (1f - dashT) * 0.04f - dashT * 0.04f
                    red.x = cp.x - bSign * (0.07f + (1f - dashT) * 0.16f)
                    red.y = cp.y - (1f - dashT) * 0.04f + dashT * 0.04f
                    black.facingRight = red.x >= black.x
                    red.facingRight = !black.facingRight
                    black.pose = if (localT in 0.25f..0.75f) NinjaPose.SLASH else NinjaPose.DASH
                    red.pose = if (localT in 0.25f..0.75f) NinjaPose.SLASH else NinjaPose.DASH
                    black.rot = if (black.facingRight) dashT * 14f else -dashT * 14f
                    red.rot = if (red.facingRight) dashT * 12f else -dashT * 12f

                    val eventKey = 10 + hitIdx
                    if (localT > 0.42f && lastTriggeredEvent < eventKey) {
                        lastTriggeredEvent = eventKey
                        spawnBurst(cp, 108f, shake = 16f, flash = 0.42f, NinjaPalette.CyanPrimary, NinjaPalette.EmberOrange, 16)
                        spawnSlash(cp, false, 88f, -25f + hitIdx * 28f, 170f, 10f)
                        spawnSlash(cp, true, 92f, 22f - hitIdx * 24f, -170f, 10f)
                        spawnSmokeCluster(cp, if (hitIdx % 2 == 0) NinjaPalette.RedSmoke else NinjaPalette.DarkSmoke, 44f, 3)
                    }
                    if (elapsed - lastGhostTime > 0.07f) {
                        lastGhostTime = elapsed
                        afterimages.add(FightAfterimage(false, black.x, black.y, black.facingRight, 0.32f, 0.94f, black.rot))
                        afterimages.add(FightAfterimage(true, red.x, red.y, red.facingRight, 0.32f, 0.94f, red.rot))
                    }
                }

                // 4.3s - 6.3s: Elemental Breathing Beam Struggle (Electric Cyan vs Crimson Flame!)
                elapsed < 6.3f -> {
                    val segT = ((elapsed - 4.3f) / 2.0f).coerceIn(0f, 1f)
                    val targetB = Offset(0.18f, 0.46f)
                    val targetR = Offset(0.82f, 0.46f)
                    black.x = lerp(black.x, targetB.x, 0.22f)
                    black.y = lerp(black.y, targetB.y, 0.22f)
                    red.x = lerp(red.x, targetR.x, 0.22f)
                    red.y = lerp(red.y, targetR.y, 0.22f)
                    black.pose = NinjaPose.SLASH
                    red.pose = NinjaPose.SLASH
                    black.facingRight = true
                    red.facingRight = false
                    black.rot = -4f + sin(elapsed * 28f) * 2f
                    red.rot = 4f - sin(elapsed * 28f) * 2f

                    val clashMid = Offset(0.50f + sin(elapsed * 11f) * 0.03f, 0.45f)
                    speedFocal = clashMid
                    beamIntensity = sin(segT * PI).toFloat().coerceIn(0f, 1f) * 1.1f
                    speedLineIntensity = 0.85f * beamIntensity
                    shakeStrength = maxOf(shakeStrength, 5.5f * beamIntensity)
                    battleDimAlpha = 0.34f * beamIntensity + 0.14f

                    if (elapsed - lastBeamBoltTime > 0.11f) {
                        lastBeamBoltTime = elapsed
                        spawnBolt(Offset(0.24f, 0.45f), clashMid, NinjaPalette.CyanPrimary)
                        spawnBolt(Offset(0.76f, 0.45f), clashMid, NinjaPalette.CrimsonPrimary)
                        particles.add(
                            FightParticle(
                                id = vfxId++,
                                x = clashMid.x,
                                y = clashMid.y,
                                vx = (rng.nextFloat() - 0.5f) * 1.5f,
                                vy = (rng.nextFloat() - 0.5f) * 1.5f,
                                sizeDp = 3f + rng.nextFloat() * 3f,
                                color = if (rng.nextBoolean()) NinjaPalette.GoldPrimary else NinjaPalette.CyanPrimary,
                                isStreak = true,
                                life = 0.32f
                            )
                        )
                    }
                }

                // 6.3s - 8.1s: Aerial Cross-Cut X-Slash Finisher!
                elapsed < 8.1f -> {
                    beamIntensity = 0f
                    val segT = ((elapsed - 6.3f) / 1.8f).coerceIn(0f, 1f)
                    val apex = Offset(0.50f, 0.34f)
                    speedFocal = apex
                    if (segT < 0.52f) {
                        val p = FastOutSlowInEasing.transform(segT / 0.52f)
                        black.x = lerp(0.18f, 0.80f, p)
                        black.y = lerp(0.46f, 0.40f, p) - sin(p * PI).toFloat() * 0.24f
                        red.x = lerp(0.82f, 0.20f, p)
                        red.y = lerp(0.46f, 0.40f, p) - sin(p * PI).toFloat() * 0.22f
                        black.pose = NinjaPose.SLASH
                        red.pose = NinjaPose.SLASH
                        black.facingRight = true
                        red.facingRight = false
                        black.rot = 22f * p
                        red.rot = -22f * p
                        speedLineIntensity = 0.95f
                        if (elapsed - lastGhostTime > 0.055f) {
                            lastGhostTime = elapsed
                            afterimages.add(FightAfterimage(false, black.x, black.y, true, 0.38f, 1.0f, black.rot))
                            afterimages.add(FightAfterimage(true, red.x, red.y, false, 0.38f, 1.0f, red.rot))
                        }
                        if (p > 0.46f && lastTriggeredEvent < 30) {
                            lastTriggeredEvent = 30
                            // Massive Anime X-Slash Finisher!!
                            spawnBurst(apex, 165f, shake = 26f, flash = 0.82f, NinjaPalette.CyanPrimary, NinjaPalette.CrimsonPrimary, 28)
                            spawnSlash(apex, false, 155f, -38f, 185f, 14f)
                            spawnSlash(apex, true, 160f, 38f, -185f, 14f)
                            spawnBolt(Offset(0.12f, 0.14f), Offset(0.88f, 0.62f), NinjaPalette.GoldPrimary)
                            spawnBolt(Offset(0.88f, 0.14f), Offset(0.12f, 0.62f), NinjaPalette.CrimsonPrimary)
                        }
                    } else {
                        // Dramatic fall & landing across from each other
                        val dT = FastOutSlowInEasing.transform((segT - 0.52f) / 0.48f)
                        black.x = lerp(0.80f, blackPerch.x, dT)
                        black.y = lerp(0.40f, blackPerch.y, dT) - sin(dT * PI).toFloat() * 0.06f
                        red.x = lerp(0.20f, redPerch.x, dT)
                        red.y = lerp(0.40f, redPerch.y, dT) - sin(dT * PI).toFloat() * 0.06f
                        black.pose = NinjaPose.DASH
                        red.pose = NinjaPose.DASH
                        black.facingRight = true
                        red.facingRight = false
                        black.rot = (1f - dT) * -16f
                        red.rot = (1f - dT) * 16f
                        speedLineIntensity = (1f - dT) * 0.5f
                    }
                }

                // 8.1s - 10.0s: Smoke clears, both land in crouched Idle truce poses & nod!
                else -> {
                    val segT = ((elapsed - 8.1f) / 1.9f).coerceIn(0f, 1f)
                    if (lastTriggeredEvent < 40) {
                        lastTriggeredEvent = 40
                        spawnSmokeCluster(blackPerch, NinjaPalette.DarkSmoke, 58f, 6)
                        spawnSmokeCluster(redPerch, NinjaPalette.RedSmoke, 58f, 6)
                        black.pose = NinjaPose.IDLE
                        red.pose = NinjaPose.IDLE
                    }
                    battleDimAlpha = (1f - segT) * 0.20f
                    speedLineIntensity = 0f
                    black.x = lerp(black.x, blackPerch.x, 0.28f)
                    black.y = lerp(black.y, blackPerch.y, 0.28f)
                    red.x = lerp(red.x, redPerch.x, 0.28f)
                    red.y = lerp(red.y, redPerch.y, 0.28f)
                    black.facingRight = true
                    red.facingRight = false
                    // Friendly truce nod around 9.2s
                    val nod = if (elapsed > 9.1f) sin(((elapsed - 9.1f) / 0.5f).coerceIn(0f, 1f) * PI).toFloat() * 6f else 0f
                    black.rot = nod
                    red.rot = -nod
                    black.scale = 1.0f + sin(segT * PI).toFloat() * 0.05f
                    red.scale = 1.0f + sin(segT * PI).toFloat() * 0.05f
                }
            }

            stepVfx(dt)
            frameTick++
        }

        // If user tapped Skip during fight, finish cleanly right away
        if (skipFightRequested) {
            stage = DuelStage.DONE
            onFinished()
            return@LaunchedEffect
        }

        // ==== TRUCE & BILINGUAL EXPENSE QUESTION ====
        stage = DuelStage.TRUCE_WAIT
        beamIntensity = 0f
        speedLineIntensity = 0f
        battleDimAlpha = 0f
        flashAlpha = 0f
        shakeX = 0f
        shakeY = 0f
        black.x = blackPerch.x
        black.y = blackPerch.y
        black.pose = NinjaPose.IDLE
        black.rot = 0f
        black.scale = 1f
        black.alpha = 1f
        red.x = redPerch.x
        red.y = redPerch.y
        red.pose = NinjaPose.IDLE
        red.rot = 0f
        red.scale = 1f
        red.alpha = 1f
        showBubble = true
        frameTick++

        var waitedMs = 0L
        while (waitedMs < 6200L && !dismissRequested) {
            val now = withFrameNanos { it }
            val dt = ((now - lastNanos) / 1_000_000_000f).coerceIn(0.001f, 0.05f)
            lastNanos = now
            stepVfx(dt)
            frameTick++
            waitedMs += (dt * 1000f).roundToInt()
        }

        // ==== DUAL SMOKE-BOMB VANISH OUT DIFFERENT SIDES ====
        showBubble = false
        stage = DuelStage.VANISHING
        val bExit = entryOffset(exitSide)
        val rExit = entryOffset(redExitSide)
        spawnSmokeCluster(Offset(black.x, black.y), NinjaPalette.DarkSmoke, 68f, 7)
        spawnSmokeCluster(Offset(red.x, red.y), NinjaPalette.RedSmoke, 68f, 7)
        black.pose = NinjaPose.DASH
        red.pose = NinjaPose.DASH
        black.facingRight = bExit.x >= black.x
        red.facingRight = rExit.x >= red.x

        var vElapsed = 0f
        while (vElapsed < 0.72f) {
            val now = withFrameNanos { it }
            val dt = ((now - lastNanos) / 1_000_000_000f).coerceIn(0.001f, 0.05f)
            lastNanos = now
            vElapsed += dt
            val t = (vElapsed / 0.65f).coerceIn(0f, 1f)
            val ease = t * t
            black.x = lerp(blackPerch.x, bExit.x, ease)
            black.y = lerp(blackPerch.y, bExit.y, ease)
            red.x = lerp(redPerch.x, rExit.x, ease)
            red.y = lerp(redPerch.y, rExit.y, ease)
            black.scale = (1f - t * 0.55f).coerceAtLeast(0.4f)
            red.scale = (1f - t * 0.55f).coerceAtLeast(0.4f)
            black.rot = if (black.facingRight) t * 28f else -t * 28f
            red.rot = if (red.facingRight) t * 28f else -t * 28f
            val fade = (1f - (t - 0.35f).coerceAtLeast(0f) / 0.65f).coerceIn(0f, 1f)
            black.alpha = fade
            red.alpha = fade
            stepVfx(dt)
            frameTick++
        }

        stage = DuelStage.DONE
        onFinished()
    }

    if (stage == DuelStage.DONE) return

    // Read tick to recompose smoothly each frame
    @Suppress("UNUSED_VARIABLE")
    val tickRead = frameTick

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .graphicsLayer {
                translationX = shakeX
                translationY = shakeY
            }
            .testTag("stealth_ninja_overlay")
    ) {
        val boxW = with(density) { maxWidth.toPx() }
        val boxH = with(density) { maxHeight.toPx() }
        val ninjaSizeDp = remember(maxWidth) {
            (maxWidth * 0.285f).coerceIn(94.dp, 132.dp)
        }
        val ninjaSizePx = with(density) { ninjaSizeDp.toPx() }

        // Atmospheric battle contrast tint + anime speed lines + VFX Canvas (underneath sprites)
        Canvas(modifier = Modifier.fillMaxSize()) {
            if (battleDimAlpha > 0.01f) {
                drawRect(color = Color(0xFF10070D).copy(alpha = battleDimAlpha))
            }
            drawAnimeSpeedLines(speedLineIntensity, speedFocal, seed = sessionKey * 13 + 7)
            drawFightSmoke(smokeClouds)

            // Truce ambient glows beneath both ninjas
            if (stage == DuelStage.TRUCE_WAIT) {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(ChampagneGoldAccent.copy(alpha = auraPulse * 0.48f), Color.Transparent),
                        center = Offset(black.x * size.width, black.y * size.height + ninjaSizePx * 0.30f),
                        radius = ninjaSizePx * 0.58f
                    ),
                    radius = ninjaSizePx * 0.58f,
                    center = Offset(black.x * size.width, black.y * size.height + ninjaSizePx * 0.30f)
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(NinjaPalette.CrimsonPrimary.copy(alpha = auraPulse * 0.42f), Color.Transparent),
                        center = Offset(red.x * size.width, red.y * size.height + ninjaSizePx * 0.30f),
                        radius = ninjaSizePx * 0.58f
                    ),
                    radius = ninjaSizePx * 0.58f,
                    center = Offset(red.x * size.width, red.y * size.height + ninjaSizePx * 0.30f)
                )
            }
        }

        // High-speed afterimages
        afterimages.forEach { ghost ->
            val res = if (ghost.isRed) R.drawable.img_red_ninja_dash else R.drawable.img_ninja_dash
            val gx = (ghost.x * boxW - ninjaSizePx / 2f).roundToInt()
            val gy = (ghost.y * boxH - ninjaSizePx / 2f).roundToInt()
            Image(
                painter = painterResource(id = res),
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .offset { IntOffset(gx, gy) }
                    .size(ninjaSizeDp)
                    .graphicsLayer {
                        alpha = ghost.alpha.coerceIn(0f, 1f)
                        scaleX = (if (ghost.facingRight) -1f else 1f) * ghost.scale
                        scaleY = ghost.scale
                        rotationZ = ghost.rotationDeg
                    }
            )
        }

        val bobPx = if (stage == DuelStage.TRUCE_WAIT) with(density) { idleBobDp.dp.toPx() } else 0f

        // Black Ninja Sprite
        val blackRes = when (black.pose) {
            NinjaPose.IDLE -> R.drawable.img_ninja_idle
            NinjaPose.SLASH -> R.drawable.img_ninja_slash
            NinjaPose.DASH -> R.drawable.img_ninja_dash
        }
        val blackFlipX = if (black.pose == NinjaPose.IDLE) 1f else if (black.facingRight) -1f else 1f
        Image(
            painter = painterResource(id = blackRes),
            contentDescription = strings.ninjaQuestionEn,
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .offset {
                    IntOffset(
                        (black.x * boxW - ninjaSizePx / 2f).roundToInt(),
                        (black.y * boxH - ninjaSizePx / 2f + bobPx).roundToInt()
                    )
                }
                .size(ninjaSizeDp)
                .graphicsLayer {
                    alpha = black.alpha
                    scaleX = black.scale * blackFlipX
                    scaleY = black.scale
                    rotationZ = black.rot
                }
                .then(
                    if (stage == DuelStage.TRUCE_WAIT) {
                        Modifier.clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = { dismissRequested = true }
                        )
                    } else Modifier
                )
        )

        // Red Ninja Sprite (img_red_ninja_slash naturally points right!)
        val redRes = when (red.pose) {
            NinjaPose.IDLE -> R.drawable.img_red_ninja_idle
            NinjaPose.SLASH -> R.drawable.img_red_ninja_slash
            NinjaPose.DASH -> R.drawable.img_red_ninja_dash
        }
        val redFlipX = when (red.pose) {
            NinjaPose.IDLE -> 1f
            NinjaPose.SLASH -> if (red.facingRight) 1f else -1f
            NinjaPose.DASH -> if (red.facingRight) 1f else -1f
        }
        Image(
            painter = painterResource(id = redRes),
            contentDescription = strings.ninjaQuestionBn,
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .offset {
                    IntOffset(
                        (red.x * boxW - ninjaSizePx / 2f).roundToInt(),
                        (red.y * boxH - ninjaSizePx / 2f - bobPx * 0.85f).roundToInt()
                    )
                }
                .size(ninjaSizeDp)
                .graphicsLayer {
                    alpha = red.alpha
                    scaleX = red.scale * redFlipX
                    scaleY = red.scale
                    rotationZ = red.rot
                }
                .then(
                    if (stage == DuelStage.TRUCE_WAIT) {
                        Modifier.clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = { dismissRequested = true }
                        )
                    } else Modifier
                )
        )

        // Foreground Anime VFX Canvas (slashes, clash bursts, elemental beams, lightning, sparks, impact flash!)
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawElementalClashBeam(
                leftOrigin = Offset(black.x + 0.08f, black.y),
                rightOrigin = Offset(red.x - 0.08f, red.y),
                center = Offset(0.50f + sin(timeSec * 11f) * 0.03f, 0.45f),
                intensity = beamIntensity,
                timeSec = timeSec
            )
            drawSlashArcs(slashArcs)
            drawLightningBolts(lightningBolts)
            drawClashBursts(clashBursts)
            drawFightParticles(particles)
            if (flashAlpha > 0.01f) {
                drawRect(color = flashTint.copy(alpha = flashAlpha.coerceIn(0f, 0.85f)))
            }
        }

        // Subtle Skip pill during the 10-second duel so busy users can dismiss anytime
        if (stage == DuelStage.FIGHTING) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 6.dp, end = 10.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = BurgundyDeep.copy(alpha = 0.78f),
                    border = BorderStroke(0.9.dp, ChampagneGoldAccent.copy(alpha = 0.55f)),
                    modifier = Modifier
                        .clickable { skipFightRequested = true }
                        .testTag("ninja_skip_fight_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = strings.ninjaSkipFight,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = ChampagneGoldAccent
                        )
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = strings.ninjaDismissDesc,
                            tint = ChampagneGoldAccent,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }

        // Centered Dual Speech Bubble right above the two ninjas during truce!
        val bubbleY = ((0.56f * boxH) - ninjaSizePx * 0.52f - with(density) { 154.dp.toPx() })
            .coerceAtLeast(with(density) { 16.dp.toPx() })
            .roundToInt()

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .offset { IntOffset(0, bubbleY) }
                .padding(horizontal = 18.dp),
            contentAlignment = Alignment.Center
        ) {
            AnimatedVisibility(
                visible = showBubble,
                enter = scaleIn(
                    initialScale = 0.72f,
                    animationSpec = spring(dampingRatio = 0.62f, stiffness = Spring.StiffnessMedium)
                ) + fadeIn(tween(200)),
                exit = scaleOut(targetScale = 0.78f, animationSpec = tween(160)) + fadeOut(tween(150))
            ) {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = ext.glassDialogBg,
                    shadowElevation = 12.dp,
                    border = BorderStroke(
                        width = 1.4.dp,
                        brush = Brush.horizontalGradient(
                            colors = listOf(ChampagneGoldAccent, BurgundyDeep, NinjaPalette.CrimsonPrimary)
                        )
                    ),
                    modifier = Modifier
                        .widthIn(max = 330.dp)
                        .testTag("ninja_speech_bubble")
                ) {
                    Column(
                        modifier = Modifier.padding(start = 16.dp, end = 6.dp, top = 8.dp, bottom = 12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.Top
                        ) {
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(top = 8.dp, end = 2.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Text(
                                    text = if (strings.isBengali) strings.ninjaQuestionBn else strings.ninjaQuestionEn,
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        lineHeight = 20.sp
                                    ),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    textAlign = TextAlign.Center
                                )
                                Text(
                                    text = if (strings.isBengali) strings.ninjaQuestionEn else strings.ninjaQuestionBn,
                                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                                    color = ext.mutedText,
                                    textAlign = TextAlign.Center
                                )
                            }
                            IconButton(
                                onClick = { dismissRequested = true },
                                modifier = Modifier.testTag("ninja_dismiss_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = strings.ninjaDismissDesc,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }

                        Button(
                            onClick = {
                                dismissRequested = true
                                onAddExpenseClick()
                            },
                            shape = RoundedCornerShape(999.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = BurgundyDeep,
                                contentColor = ChampagneGoldAccent
                            ),
                            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 10.dp),
                            modifier = Modifier
                                .padding(end = 10.dp)
                                .testTag("ninja_add_expense_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = strings.ninjaAddExpenseAction,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun lerp(a: Float, b: Float, t: Float): Float = a + (b - a) * t

private fun oppositeSide(side: NinjaSide): NinjaSide = when (side) {
    NinjaSide.LEFT -> NinjaSide.RIGHT
    NinjaSide.RIGHT -> NinjaSide.LEFT
    NinjaSide.TOP_LEFT -> NinjaSide.TOP_RIGHT
    NinjaSide.TOP_RIGHT -> NinjaSide.TOP_LEFT
    NinjaSide.BOTTOM_LEFT -> NinjaSide.BOTTOM_RIGHT
    NinjaSide.BOTTOM_RIGHT -> NinjaSide.BOTTOM_LEFT
}

private fun entryOffset(side: NinjaSide): Offset = when (side) {
    NinjaSide.LEFT -> Offset(-0.22f, 0.28f)
    NinjaSide.RIGHT -> Offset(1.22f, 0.28f)
    NinjaSide.TOP_LEFT -> Offset(0.14f, -0.18f)
    NinjaSide.TOP_RIGHT -> Offset(0.86f, -0.18f)
    NinjaSide.BOTTOM_LEFT -> Offset(-0.20f, 0.80f)
    NinjaSide.BOTTOM_RIGHT -> Offset(1.20f, 0.80f)
}
