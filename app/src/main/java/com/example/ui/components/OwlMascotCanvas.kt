package com.example.ui.components

import android.graphics.Bitmap
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Canvas as ComposeCanvas
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.min
import kotlin.math.sin

/**
 * Pre-allocated colors, brushes, paths, and strokes for the 500x500 green owl rig.
 * Created ONCE via [remember] so drawing at 60fps produces ZERO per-frame allocations
 * and ZERO Compose recompositions.
 */
private class OwlRigResources {
    val greenDark = Color(0xFF216B14)
    val lidLineColor = Color(0xFF1A560F)
    val irisDark = Color(0xFF0D0805)
    val cheekPink = Color(0xFFFF8080)
    val angerRed = Color(0xFFFF2B38)
    val mouthDark = Color(0xFF6E0E15)
    val tonguePink = Color(0xFFFF6E7E)
    val wingHighlight = Color(0x40CCFF99)
    val beakHighlight = Color(0xB3FFFFE6)
    val glintWhite = Color(0xF2FFFFFF)
    val glintSoft = Color(0xCCFFFFFF)
    val tearBlue = Color(0xFF4CC9FF)
    val tearLight = Color(0xFFD6F4FF)
    val steamWhite = Color(0xE8FFFFFF)
    val bulbGold = Color(0xFFFFD84D)
    val bulbRim = Color(0xFFE69500)
    val bulbBase = Color(0xFF94A3B8)
    val bulbGlowBrush = Brush.radialGradient(
        0f to Color(0x99FFF3A1),
        0.55f to Color(0x40FFD54F),
        1f to Color(0x00FFD54F),
        center = Offset.Zero,
        radius = 48f
    )
    val bulbRayStroke = Stroke(width = 4.5f, cap = StrokeCap.Round)
    val bulbOutlineStroke = Stroke(width = 2.6f, join = StrokeJoin.Round)

    val confettiColors = arrayOf(
        Color(0xFFFFBF1A),
        Color(0xFF59CC1A),
        Color(0xFF3399FF),
        Color(0xFFFF5973)
    )

    val shadowBrush = Brush.radialGradient(
        0f to Color(0x8C0D1F05),
        1f to Color(0x000D1F05),
        center = Offset.Zero,
        radius = 110f
    )

    val tearPuddleBrush = Brush.radialGradient(
        0f to Color(0x9938B6FF),
        0.7f to Color(0x4D38B6FF),
        1f to Color(0x0038B6FF),
        center = Offset.Zero,
        radius = 120f
    )

    val sparkleBrush = Brush.radialGradient(
        0f to Color(0xD9FFFF80),
        0.5f to Color(0x40FFD940),
        1f to Color(0x0DFFFF99),
        center = Offset.Zero,
        radius = 16f
    )

    val tailBrush = Brush.linearGradient(
        0f to Color(0xFF33851A),
        1f to Color(0xFF1A540D),
        start = Offset(0f, -10f),
        end = Offset(0f, 50f)
    )

    val footBrush = Brush.linearGradient(
        0f to Color(0xFFFFBF4D),
        1f to Color(0xFFEB730D),
        start = Offset(0f, -14f),
        end = Offset(0f, 8f)
    )

    val bodyBrush = Brush.linearGradient(
        0f to Color(0xFF94E045),
        0.55f to Color(0xFF54AD24),
        1f to Color(0xFF297314),
        start = Offset(-90f, -100f),
        end = Offset(80f, 110f)
    )

    val bellyBrush = Brush.radialGradient(
        0f to Color(0xFFF0FFCC),
        1f to Color(0xFFB8E680),
        center = Offset(-15f, 10f),
        radius = 95f
    )

    val earBrush = Brush.linearGradient(
        0f to Color(0xFF297314),
        1f to Color(0xFF61B829),
        start = Offset(0f, -44f),
        end = Offset(0f, 16f)
    )

    val headBrush = Brush.linearGradient(
        0f to Color(0xFF9EE64D),
        0.6f to Color(0xFF5CB326),
        1f to Color(0xFF338017),
        start = Offset(-80f, -104f),
        end = Offset(70f, 104f)
    )

    val headShineBrush = Brush.radialGradient(
        0f to Color(0x59FFFFE6),
        1f to Color(0x00FFFFE6),
        center = Offset(-60f, -62f),
        radius = 60f
    )

    val facialDiscBrushes = Array(2) { i ->
        val cx = (i * 2 - 1) * OWL_EYE_X
        Brush.radialGradient(
            0f to Color(0xFFF2FCDB),
            0.75f to Color(0xFFD9F2A8),
            1f to Color(0xFF8CCC4D),
            center = Offset(cx, OWL_EYE_Y),
            radius = 60f
        )
    }

    val scleraBrushes = Array(2) { i ->
        val cx = (i * 2 - 1) * OWL_EYE_X
        Brush.radialGradient(
            0f to Color.White,
            0.8f to Color(0xFFF7F7F2),
            1f to Color(0xFFCCD6D1),
            center = Offset(cx - 10f, OWL_EYE_Y - 10f),
            radius = 52f
        )
    }

    val irisBrush = Brush.radialGradient(
        0f to Color(0xFFFFD94D),
        0.7f to Color(0xFFFF9914),
        1f to Color(0xFFA64D05),
        center = Offset.Zero,
        radius = 27f
    )

    val upperLidBrush = Brush.linearGradient(
        0f to Color(0xFF83D640),
        0.7f to Color(0xFF5FB828),
        1f to Color(0xFF4BA11E),
        start = Offset(0f, OWL_EYE_Y - OWL_EYE_RADIUS),
        end = Offset(0f, OWL_EYE_Y + OWL_EYE_RADIUS)
    )

    val lowerLidBrush = Brush.linearGradient(
        0f to Color(0xFFE5F7BE),
        0.55f to Color(0xFFC6EB8C),
        1f to Color(0xFF9BD456),
        start = Offset(0f, OWL_EYE_Y),
        end = Offset(0f, OWL_EYE_Y + OWL_EYE_RADIUS + 4f)
    )

    val angryLidBrush = Brush.linearGradient(
        0f to Color(0xFFD9533D),
        1f to Color(0xFF8C1E14),
        start = Offset(0f, OWL_EYE_Y - OWL_EYE_RADIUS),
        end = Offset(0f, OWL_EYE_Y + 12f)
    )

    val happyCheekBrush = Brush.linearGradient(
        0f to Color(0xFFF2FCDB),
        0.45f to Color(0xFFD9F2A8),
        1f to Color(0xFF9CD452),
        start = Offset(0f, OWL_EYE_Y),
        end = Offset(0f, OWL_EYE_Y + OWL_EYE_RADIUS + 4f)
    )

    val upperBeakBrush = Brush.linearGradient(
        0f to Color(0xFFFFD15C),
        1f to Color(0xFFF08A14),
        start = Offset(-12f, 20f),
        end = Offset(12f, 44f)
    )

    val lowerBeakBrush = Brush.linearGradient(
        0f to Color(0xFFF5A31A),
        1f to Color(0xFFC95C08),
        start = Offset(-10f, 34f),
        end = Offset(10f, 54f)
    )

    val wingFeatherBrush = Brush.linearGradient(
        0f to Color(0xFF33851A),
        1f to Color(0xFF174D0D),
        start = Offset(0f, 10f),
        end = Offset(0f, 80f)
    )

    val wingMainBrushes = Array(2) { i ->
        val s = (i * 2 - 1).toFloat()
        Brush.linearGradient(
            0f to Color(0xFF7ACC33),
            1f to Color(0xFF338017),
            start = Offset(s * -24f, 0f),
            end = Offset(s * 24f, 80f)
        )
    }

    val wingScallopBrush = Brush.linearGradient(
        0f to Color(0xFF4D9921),
        1f to Color(0xFF2B7014),
        start = Offset(0f, 56f),
        end = Offset(0f, 90f)
    )

    val sparklePath = Path().apply {
        moveTo(0f, -16f)
        lineTo(4f, -4f)
        lineTo(16f, 0f)
        lineTo(4f, 4f)
        lineTo(0f, 16f)
        lineTo(-4f, 4f)
        lineTo(-16f, 0f)
        lineTo(-4f, -4f)
        close()
    }

    val earPaths = Array(2) { i ->
        val s = (i * 2 - 1).toFloat()
        Path().apply {
            moveTo(s * -26f, 14f)
            quadraticTo(s * -4f, -26f, s * 14f, -44f)
            quadraticTo(s * 22f, -14f, s * 20f, 16f)
            close()
        }
    }

    val foreheadTuftPath = Path().apply {
        moveTo(-14f, -84f)
        lineTo(0f, -70f)
        lineTo(14f, -84f)
        close()
    }

    val fullBeakPath = Path().apply {
        moveTo(-15f, 22f)
        quadraticTo(0f, 19f, 15f, 22f)
        lineTo(0f, 52f)
        close()
    }

    val upperMandiblePath = Path().apply {
        moveTo(-16f, 22f)
        quadraticTo(0f, 18f, 16f, 22f)
        quadraticTo(8f, 36f, 0f, 40f)
        quadraticTo(-8f, 36f, -16f, 22f)
        close()
    }

    val lowerMandiblePath = Path().apply {
        moveTo(-12f, 36f)
        quadraticTo(0f, 40f, 12f, 36f)
        lineTo(0f, 54f)
        close()
    }

    val eyeClipPaths = Array(2) { i ->
        val cx = (i * 2 - 1) * OWL_EYE_X
        Path().apply {
            addOval(
                Rect(
                    left = cx - OWL_EYE_RADIUS,
                    top = OWL_EYE_Y - OWL_EYE_RADIUS,
                    right = cx + OWL_EYE_RADIUS,
                    bottom = OWL_EYE_Y + OWL_EYE_RADIUS
                )
            )
        }
    }

    val scratchLidPath = Path()
    val scratchArcPath = Path()
    val scratchTearPath = Path()

    val lashStroke = Stroke(width = 5.5f, cap = StrokeCap.Round, join = StrokeJoin.Round)
    val happyArcStroke = Stroke(width = 6.5f, cap = StrokeCap.Round, join = StrokeJoin.Round)
    val sleepLashStroke = Stroke(width = 3.8f, cap = StrokeCap.Round)
    val eyeRimStroke = Stroke(width = 2.4f)
    val angryBrowStroke = Stroke(width = 4.5f, cap = StrokeCap.Round)

    val sparklePositions = Array(10) { i ->
        val ang = -PI * (0.02 + 0.96 * i / 9.0)
        Offset(
            (250.0 + cos(ang) * 205.0).toFloat(),
            (235.0 + sin(ang) * 195.0).toFloat()
        )
    }
    val sparkleDir = FloatArray(10) { i -> (i % 2 * 2 - 1).toFloat() }
    val sparkleStartFrame = FloatArray(10) { i -> 4f + (i % 3) * 3f }

    val confettiPeakOffset = Array(16) { i ->
        val ang = -PI * (0.08 + 0.84 * i / 15.0)
        Offset(
            (250.0 + cos(ang) * (170f + deterministicRange(0f, 60f, i))).toFloat(),
            (240.0 + sin(ang) * (170f + deterministicRange(0f, 50f, i + 40))).toFloat()
        )
    }
    val confettiEndOffset = Array(16) { i ->
        val ang = -PI * (0.08 + 0.84 * i / 15.0)
        Offset(
            (250.0 + cos(ang) * (200f + deterministicRange(0f, 40f, i))).toFloat(),
            (300.0 + sin(ang) * 80f).toFloat()
        )
    }
    val confettiWidth = FloatArray(16) { i -> 8f + (i % 3) * 3f }
    val confettiDir = FloatArray(16) { i -> (i % 2 * 2 - 1).toFloat() }
}

/**
 * Ultra-smooth 60fps Jetpack Compose Canvas renderer for the green owl mascot.
 * Supports:
 * - All 20 original rig moods + `POKE_SHIELD` (wide eyes + shielding wings), `ANGRY` (red blush + furrowed brows + steam), `CRYING` (streaming tears + puddle)
 * - Realistic articulated upper/lower beak lip-sync driven by [isSpeaking]
 * - Zero JSON/Lottie lag, zero per-frame allocations, zero recompositions per frame
 */
@Composable
fun OwlMascotCanvas(
    move: OwlMove,
    isPetting: Boolean,
    showEffects: Boolean,
    modifier: Modifier = Modifier,
    isSpeaking: Boolean = false
) {
    val resources = remember { OwlRigResources() }
    val pose = remember { OwlPose() }

    val clockSec = remember { mutableFloatStateOf(0f) }

    LaunchedEffect(Unit) {
        val startNanos = withFrameNanos { it }
        while (true) {
            withFrameNanos { nowNanos ->
                clockSec.floatValue = (nowNanos - startNanos) / 1_000_000_000f
            }
        }
    }

    Canvas(modifier = modifier) {
        val tSec = clockSec.floatValue
        val effectiveMove = when {
            move == OwlMove.POKE_SHIELD || move == OwlMove.ANGRY || move == OwlMove.CRYING -> move
            isPetting -> OwlMove.PLEASED
            isSpeaking -> OwlMove.TALK
            else -> move
        }

        val speedFps = when (effectiveMove) {
            OwlMove.SLEEP -> 24f
            OwlMove.IDLE -> 26f
            else -> 30f
        }
        val localFrame = (tSec * speedFps) % OWL_FRAMES_PER_MOVE

        evaluateOwlPose(
            move = effectiveMove,
            localFrame = localFrame,
            globalTimeSec = tSec,
            isPetting = isPetting && effectiveMove == OwlMove.PLEASED,
            isSpeaking = isSpeaking && effectiveMove != OwlMove.POKE_SHIELD && effectiveMove != OwlMove.ANGRY && effectiveMove != OwlMove.CRYING,
            out = pose
        )

        drawOwlRigFrame(resources, pose, showEffects)
    }
}

/**
 * Renders a crisp static bitmap of any green owl rig mood for notifications & home screen widgets.
 */
fun renderOwlBitmap(
    move: OwlMove,
    sizePx: Int = 320,
    localFrame: Float = 18f,
    globalTimeSec: Float = 0.6f,
    drawBackdropCircle: Boolean = false,
    backdropTopColor: Color = Color(0xFF1F3557),
    backdropBottomColor: Color = Color(0xFF0E1A2E),
    showEffects: Boolean = true
): Bitmap {
    val bitmap = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
    val canvas = ComposeCanvas(bitmap.asImageBitmap())
    val drawScope = CanvasDrawScope()
    val resources = OwlRigResources()
    val pose = OwlPose()

    evaluateOwlPose(
        move = move,
        localFrame = localFrame,
        globalTimeSec = globalTimeSec,
        isPetting = false,
        isSpeaking = false,
        out = pose
    )

    drawScope.draw(
        density = Density(1f),
        layoutDirection = LayoutDirection.Ltr,
        canvas = canvas,
        size = Size(sizePx.toFloat(), sizePx.toFloat())
    ) {
        if (drawBackdropCircle) {
            drawCircle(
                brush = Brush.radialGradient(
                    0f to backdropTopColor,
                    1f to backdropBottomColor,
                    center = Offset(size.width * 0.5f, size.height * 0.5f),
                    radius = size.width * 0.5f
                ),
                radius = size.width * 0.49f,
                center = Offset(size.width * 0.5f, size.height * 0.5f)
            )
        }
        drawOwlRigFrame(resources, pose, showEffects = showEffects)
    }
    return bitmap
}

/**
 * Renders a crisp bitmap of the crying green owl mascot for rich Android streak notifications.
 */
fun renderCryingOwlNotificationBitmap(sizePx: Int = 384): Bitmap = renderOwlBitmap(
    move = OwlMove.CRYING,
    sizePx = sizePx,
    localFrame = 18f,
    globalTimeSec = 0.6f,
    drawBackdropCircle = true,
    backdropTopColor = Color(0xFF1F3557),
    backdropBottomColor = Color(0xFF0E1A2E),
    showEffects = true
)

private fun DrawScope.drawOwlRigFrame(
    resources: OwlRigResources,
    pose: OwlPose,
    showEffects: Boolean
) {
    val rigScale = min(size.width, size.height) / 500f
    val offsetX = (size.width - 500f * rigScale) * 0.5f
    val offsetY = (size.height - 500f * rigScale) * 0.5f

    withTransform({
        translate(offsetX, offsetY)
        scale(rigScale, rigScale, Offset.Zero)
    }) {
        // 1. Gold sparkles behind owl on joy moves
        if (showEffects && pose.isJoy) {
            drawOwlSparkles(resources, pose.localFrame, pose.globalTimeSec)
        }

        // 2. Ground shadow (+ tear puddle when crying!)
        withTransform({
            translate(250f, 444f)
            scale(pose.shadowScaleX, pose.shadowScaleY, Offset.Zero)
        }) {
            drawOval(
                brush = resources.shadowBrush,
                topLeft = Offset(-110f, -110f),
                size = Size(220f, 220f)
            )
        }
        if (pose.showTears) {
            val puddlePulse = 1f + 0.06f * sin(pose.globalTimeSec * 4.5f)
            withTransform({
                translate(250f, 448f)
                scale(puddlePulse, 0.20f, Offset.Zero)
            }) {
                drawOval(
                    brush = resources.tearPuddleBrush,
                    topLeft = Offset(-120f, -120f),
                    size = Size(240f, 240f)
                )
            }
        }

        // 3. Rig root -> feet, body, tail, head, wings
        withTransform({
            translate(250f + pose.rootX, 440f + pose.rootY)
        }) {
            drawOwlFeet(resources)

            withTransform({
                translate(0f, -115f)
                rotate(pose.bodyRot, pivot = Offset.Zero)
                scale(pose.bodyScaleX, pose.bodyScaleY, pivot = Offset.Zero)
            }) {
                drawOwlTail(resources, pose.tailRot)
                drawOwlBody(resources, pose.angerRedAlpha)

                withTransform({
                    translate(0f, -100f + pose.headY)
                    rotate(pose.headRot, pivot = Offset.Zero)
                }) {
                    drawOwlEars(resources, pose.earRot)
                    drawOwlHead(resources, pose.blushAlpha, pose.angerRedAlpha)
                    drawOwlEyes(resources, pose)
                    if (pose.showTears) {
                        drawOwlTears(resources, pose.globalTimeSec)
                    }
                    drawOwlBrows(resources, pose)
                    drawOwlArticulatedBeakAndMouth(resources, pose)
                    if (pose.showSteam && showEffects) {
                        drawOwlAngerSteam(resources, pose.globalTimeSec)
                    }
                }

                drawOwlWing(
                    resources,
                    sideIndex = 0,
                    rotationDeg = pose.wingRotL,
                    offsetX = pose.wingOffsetX,
                    offsetY = pose.wingOffsetY
                )
                drawOwlWing(
                    resources,
                    sideIndex = 1,
                    rotationDeg = pose.wingRotR,
                    offsetX = pose.wingOffsetX,
                    offsetY = pose.wingOffsetY
                )
            }
        }

        // 4. Golden eureka lightbulb pop on AHA ("Aha! Tapdım!")
        if (showEffects && pose.showIdeaBulb) {
            drawOwlIdeaBulb(resources, pose.globalTimeSec)
        }

        // 5. Confetti burst in front on CELEBRATE
        if (showEffects && pose.hasConfetti) {
            drawOwlConfetti(resources, pose.localFrame)
        }
    }
}

private fun DrawScope.drawOwlIdeaBulb(r: OwlRigResources, globalTimeSec: Float) {
    val pulse = 1f + 0.08f * sin(globalTimeSec * 8.5f)
    val bob = sin(globalTimeSec * 5.2f) * 5f
    val rayGrow = 0.85f + 0.25f * abs(sin(globalTimeSec * 7.5f))

    withTransform({
        translate(396f, 102f + bob)
        rotate(sin(globalTimeSec * 4.5f) * 7f, pivot = Offset.Zero)
        scale(pulse, pulse, pivot = Offset.Zero)
    }) {
        // Soft warm glow halo
        drawCircle(
            brush = r.bulbGlowBrush,
            radius = 48f,
            center = Offset.Zero
        )
        // Animated eureka rays radiating around bulb
        val angles = floatArrayOf(-150f, -110f, -70f, -30f, 10f, 170f)
        for (deg in angles) {
            val rad = (deg * PI / 180.0).toFloat()
            val r0 = 26f
            val r1 = 26f + 13f * rayGrow
            drawLine(
                color = r.bulbRim,
                start = Offset(cos(rad) * r0, sin(rad) * r0),
                end = Offset(cos(rad) * r1, sin(rad) * r1),
                strokeWidth = 4.5f,
                cap = StrokeCap.Round
            )
        }
        // Bulb glass dome
        drawCircle(
            color = r.bulbGold,
            radius = 19f,
            center = Offset(0f, -3f)
        )
        drawCircle(
            color = r.bulbRim,
            radius = 19f,
            center = Offset(0f, -3f),
            style = r.bulbOutlineStroke
        )
        // Bright specular glint
        drawOval(
            color = r.glintWhite,
            topLeft = Offset(-11f, -15f),
            size = Size(8f, 11f)
        )
        // Screw base
        drawRoundRect(
            color = r.bulbBase,
            topLeft = Offset(-9f, 14f),
            size = Size(18f, 12f),
            cornerRadius = CornerRadius(4f, 4f)
        )
        drawRoundRect(
            color = r.irisDark.copy(alpha = 0.45f),
            topLeft = Offset(-9f, 14f),
            size = Size(18f, 12f),
            cornerRadius = CornerRadius(4f, 4f),
            style = r.eyeRimStroke
        )
    }
}

private fun DrawScope.drawOwlSparkles(
    r: OwlRigResources,
    localFrame: Float,
    globalTimeSec: Float
) {
    for (i in 0 until 10) {
        val s = r.sparkleStartFrame[i]
        val dt = localFrame - s
        val scale = when {
            dt < 0f || dt > 38f -> 0f
            dt <= 12f -> easeOutBack((dt / 12f).coerceIn(0f, 1f))
            dt <= 28f -> {
                val u = (dt - 12f) / 16f
                1f + (0.6f - 1f) * ((1f - cos(PI * u)) * 0.5f).toFloat()
            }
            else -> {
                val u = (dt - 28f) / 10f
                0.6f * (1f - easeInCubic(u.coerceIn(0f, 1f)))
            }
        }
        if (scale <= 0.02f) continue

        val pos = r.sparklePositions[i]
        val rot = r.sparkleDir[i] * ((globalTimeSec * 36f) % 360f)
        withTransform({
            translate(pos.x, pos.y)
            rotate(rot, pivot = Offset.Zero)
            scale(scale, scale, pivot = Offset.Zero)
        }) {
            drawPath(r.sparklePath, brush = r.sparkleBrush)
        }
    }
}

private fun DrawScope.drawOwlConfetti(r: OwlRigResources, localFrame: Float) {
    val f = localFrame.coerceIn(0f, OWL_FRAMES_PER_MOVE)
    val fade = if (f > 48f) (1f - (f - 48f) / 12f).coerceIn(0f, 1f) else 1f
    if (fade <= 0.02f) return

    for (i in 0 until 16) {
        val peak = r.confettiPeakOffset[i]
        val end = r.confettiEndOffset[i]
        val x: Float
        val y: Float
        if (f <= 18f) {
            val t = easeOutCubic((f / 18f).coerceIn(0f, 1f))
            x = 250f + (peak.x - 250f) * t
            y = 240f + (peak.y - 240f) * t
        } else {
            val t = easeInQuad(((f - 18f) / 42f).coerceIn(0f, 1f))
            x = peak.x + (end.x - peak.x) * t
            y = peak.y + (end.y - peak.y) * t
        }
        val rot = r.confettiDir[i] * (f / 60f) * 270f
        val w = r.confettiWidth[i]
        val col = r.confettiColors[i % 4]

        withTransform({
            translate(x, y)
            rotate(rot, pivot = Offset.Zero)
        }) {
            drawRoundRect(
                color = col.copy(alpha = fade),
                topLeft = Offset(-w * 0.5f, -7f),
                size = Size(w, 14f),
                cornerRadius = CornerRadius(2f, 2f)
            )
        }
    }
}

private fun DrawScope.drawOwlFeet(r: OwlRigResources) {
    for (i in 0 until 6) {
        val side = floor(i / 3f) * 2f - 1f
        val toe = (i % 3) - 1
        val cx = side * 40f + toe * 13f
        val cy = -4f + abs(toe) * -2f
        drawOval(
            brush = r.footBrush,
            topLeft = Offset(cx - 8.5f, cy - 11f),
            size = Size(17f, 22f)
        )
    }
}

private fun DrawScope.drawOwlTail(r: OwlRigResources, tailRot: Float) {
    withTransform({
        translate(0f, 92f)
        rotate(tailRot, pivot = Offset.Zero)
    }) {
        for (i in 0 until 3) {
            withTransform({
                rotate((i - 1) * 24f, pivot = Offset.Zero)
            }) {
                drawOval(
                    brush = r.tailBrush,
                    topLeft = Offset(-17f, 18f - 31f),
                    size = Size(34f, 62f)
                )
            }
        }
    }
}

private fun DrawScope.drawOwlBody(r: OwlRigResources, angerRedAlpha: Float) {
    drawOval(
        brush = r.bodyBrush,
        topLeft = Offset(-98f, -107f),
        size = Size(196f, 214f)
    )
    if (angerRedAlpha > 0.01f) {
        drawOval(
            color = r.angerRed.copy(alpha = angerRedAlpha * 0.55f),
            topLeft = Offset(-98f, -107f),
            size = Size(196f, 214f)
        )
    }
    drawOval(
        brush = r.bellyBrush,
        topLeft = Offset(-64f, 30f - 70f),
        size = Size(128f, 140f)
    )
}

private fun DrawScope.drawOwlEars(r: OwlRigResources, earRot: Float) {
    for (i in 0 until 2) {
        val s = (i * 2 - 1).toFloat()
        withTransform({
            translate(s * 90f, -82f)
            rotate(s * earRot, pivot = Offset.Zero)
        }) {
            drawPath(r.earPaths[i], brush = r.earBrush)
        }
    }
}

private fun DrawScope.drawOwlHead(
    r: OwlRigResources,
    blushAlpha: Float,
    angerRedAlpha: Float
) {
    drawOval(
        brush = r.headBrush,
        topLeft = Offset(-129f, -104f),
        size = Size(258f, 208f)
    )
    if (angerRedAlpha > 0.01f) {
        // Flushed angry red tint across head!
        drawOval(
            color = r.angerRed.copy(alpha = angerRedAlpha),
            topLeft = Offset(-129f, -104f),
            size = Size(258f, 208f)
        )
    }
    drawOval(
        brush = r.headShineBrush,
        topLeft = Offset(-105f, -85f),
        size = Size(90f, 46f)
    )
    for (i in 0 until 2) {
        val cx = (i * 2 - 1) * OWL_EYE_X
        drawOval(
            brush = r.facialDiscBrushes[i],
            topLeft = Offset(cx - 60f, OWL_EYE_Y - 58f),
            size = Size(120f, 116f)
        )
        if (angerRedAlpha > 0.01f) {
            drawOval(
                color = r.angerRed.copy(alpha = angerRedAlpha * 0.42f),
                topLeft = Offset(cx - 60f, OWL_EYE_Y - 58f),
                size = Size(120f, 116f)
            )
        }
    }
    drawPath(r.foreheadTuftPath, color = r.greenDark)

    // Rosy / angry flushed cheeks
    val cheekCol = if (angerRedAlpha > 0.05f) r.angerRed else r.cheekPink
    val blushColor = cheekCol.copy(alpha = blushAlpha.coerceIn(0f, 0.9f))
    for (i in 0 until 2) {
        val cx = (i * 2 - 1) * 84f
        drawOval(
            color = blushColor,
            topLeft = Offset(cx - 17f, 46f - 9f),
            size = Size(34f, 18f)
        )
    }
}

private fun DrawScope.drawOwlEyes(r: OwlRigResources, pose: OwlPose) {
    val lidT = (pose.lid / 100f).coerceIn(0f, 1f)
    val eyeScale = pose.eyeScale
    val pupilScale = pose.pupilScale

    for (i in 0 until 2) {
        val s = (i * 2 - 1).toFloat()
        val cx = s * OWL_EYE_X
        val cy = OWL_EYE_Y
        val rad = OWL_EYE_RADIUS

        withTransform({
            scale(eyeScale, eyeScale, pivot = Offset(cx, cy))
        }) {
            // Eye sclera drawn inside transformed socket so widening scales cleanly!
            drawOval(
                brush = r.scleraBrushes[i],
                topLeft = Offset(cx - rad, cy - rad),
                size = Size(rad * 2f, rad * 2f)
            )

            clipPath(r.eyeClipPaths[i]) {
                val px = cx + pose.pupilX
                val py = cy + pose.pupilY
                withTransform({
                    translate(px, py)
                    scale(pupilScale, pupilScale, pivot = Offset.Zero)
                }) {
                    drawCircle(brush = r.irisBrush, radius = 27f, center = Offset.Zero)
                    drawCircle(color = r.irisDark, radius = 15f, center = Offset.Zero)
                    drawCircle(color = r.glintWhite, radius = 6.5f, center = Offset(-9f, -10f))
                    drawCircle(color = r.glintSoft, radius = 3f, center = Offset(8f, 8f))
                }

                when (pose.lidStyle) {
                    OwlLidStyle.WIDENED -> {
                        // Extra bright sparkly catchlight on widened shocked eyes & big pupils
                        drawCircle(
                            color = r.glintWhite,
                            radius = 5.5f,
                            center = Offset(cx - 12f, cy - 15f)
                        )
                        drawCircle(
                            color = r.glintSoft,
                            radius = 3.2f,
                            center = Offset(cx + 12f, cy + 12f)
                        )
                    }

                    OwlLidStyle.ANGRY -> {
                        // Fierce angled upper eyelids slanting sharply inward into a V
                        val innerY = cy - 4f
                        val outerY = cy - 30f
                        val leftY = if (s < 0f) outerY else innerY
                        val rightY = if (s < 0f) innerY else outerY
                        val p = r.scratchLidPath
                        p.reset()
                        p.moveTo(cx - rad - 4f, cy - rad - 4f)
                        p.lineTo(cx + rad + 4f, cy - rad - 4f)
                        p.lineTo(cx + rad + 4f, rightY)
                        p.lineTo(cx - rad - 4f, leftY)
                        p.close()
                        drawPath(p, brush = r.angryLidBrush)
                        drawLine(
                            color = r.lidLineColor,
                            start = Offset(cx - rad, leftY),
                            end = Offset(cx + rad, rightY),
                            strokeWidth = 6f,
                            cap = StrokeCap.Round
                        )
                    }

                    OwlLidStyle.CRYING -> {
                        // Watery brimming lower tear pools + gentle sad quivering lids
                        drawOval(
                            color = r.tearBlue.copy(alpha = 0.72f),
                            topLeft = Offset(cx - 34f, cy + 16f),
                            size = Size(68f, 28f)
                        )
                        drawOval(
                            color = r.tearLight.copy(alpha = 0.85f),
                            topLeft = Offset(cx - 22f, cy + 20f),
                            size = Size(20f, 7f)
                        )
                        // Empathetic sad upper lids
                        val innerY = (cy - rad) + lidT * 18f
                        val outerY = (cy - rad) + lidT * 42f
                        val leftY = if (s < 0f) outerY else innerY
                        val rightY = if (s < 0f) innerY else outerY
                        val p = r.scratchLidPath
                        p.reset()
                        p.moveTo(cx - rad - 4f, cy - rad - 4f)
                        p.lineTo(cx + rad + 4f, cy - rad - 4f)
                        p.lineTo(cx + rad + 4f, rightY)
                        p.quadraticTo(cx, (leftY + rightY) * 0.5f + 4f, cx - rad - 4f, leftY)
                        p.close()
                        drawPath(p, brush = r.upperLidBrush)
                        val arc = r.scratchArcPath
                        arc.reset()
                        arc.moveTo(cx - rad, leftY)
                        arc.quadraticTo(cx, (leftY + rightY) * 0.5f + 4f, cx + rad, rightY)
                        drawPath(arc, color = r.lidLineColor, style = r.lashStroke)
                    }

                    OwlLidStyle.SLEEP -> {
                        if (lidT > 0.02f) {
                            drawSmoothCurvedBlinkLid(
                                r = r,
                                cx = cx,
                                cy = cy,
                                rad = rad,
                                sideSign = s,
                                lidT = lidT,
                                drawSleepLash = true
                            )
                        }
                    }

                    OwlLidStyle.HAPPY_CLOSED -> {
                        val coverT = if (pose.lid > 0f) lidT else 0.92f
                        val fullAlpha = (coverT / 0.5f).coerceIn(0f, 1f)
                        drawRect(
                            color = Color(0xFFF2FCDB).copy(alpha = fullAlpha),
                            topLeft = Offset(cx - rad - 2f, cy - rad - 2f),
                            size = Size(rad * 2f + 4f, rad * 2f + 4f)
                        )
                        val arc = r.scratchArcPath
                        arc.reset()
                        arc.moveTo(cx - 24f, cy + 8f)
                        arc.quadraticTo(cx, cy - 19f, cx + 24f, cy + 8f)
                        drawPath(arc, color = r.lidLineColor.copy(alpha = fullAlpha), style = r.happyArcStroke)
                    }

                    OwlLidStyle.HAPPY_SQUINT -> {
                        if (lidT > 0.02f) {
                            val rise = lidT * 36f
                            val rimY = cy + rad - rise
                            val p = r.scratchLidPath
                            p.reset()
                            p.moveTo(cx - rad - 4f, cy + rad + 4f)
                            p.lineTo(cx - rad - 4f, rimY + 12f)
                            p.quadraticTo(cx, rimY - 12f, cx + rad + 4f, rimY + 12f)
                            p.lineTo(cx + rad + 4f, cy + rad + 4f)
                            p.close()
                            drawPath(p, brush = r.happyCheekBrush)

                            val arc = r.scratchArcPath
                            arc.reset()
                            arc.moveTo(cx - rad + 2f, rimY + 10f)
                            arc.quadraticTo(cx, rimY - 12f, cx + rad - 2f, rimY + 10f)
                            drawPath(
                                arc,
                                color = r.greenDark.copy(alpha = (lidT * 1.4f).coerceIn(0f, 0.85f)),
                                style = r.sleepLashStroke
                            )
                        }
                    }

                    OwlLidStyle.SAD -> {
                        if (lidT > 0.02f) {
                            val innerY = (cy - rad) + lidT * 24f
                            val outerY = (cy - rad) + lidT * 44f
                            val leftY = if (s < 0f) outerY else innerY
                            val rightY = if (s < 0f) innerY else outerY
                            val midY = (leftY + rightY) * 0.5f + 6f
                            val p = r.scratchLidPath
                            p.reset()
                            p.moveTo(cx - rad - 4f, cy - rad - 4f)
                            p.lineTo(cx + rad + 4f, cy - rad - 4f)
                            p.lineTo(cx + rad + 4f, rightY)
                            p.quadraticTo(cx, midY, cx - rad - 4f, leftY)
                            p.close()
                            drawPath(p, brush = r.upperLidBrush)

                            val arc = r.scratchArcPath
                            arc.reset()
                            arc.moveTo(cx - rad, leftY)
                            arc.quadraticTo(cx, midY, cx + rad, rightY)
                            drawPath(arc, color = r.lidLineColor.copy(alpha = 0.88f), style = r.lashStroke)
                        }
                    }

                    OwlLidStyle.BLINK, OwlLidStyle.NEUTRAL -> {
                        if (lidT > 0.02f) {
                            drawSmoothCurvedBlinkLid(
                                r = r,
                                cx = cx,
                                cy = cy,
                                rad = rad,
                                sideSign = s,
                                lidT = lidT,
                                drawSleepLash = false
                            )
                        }
                    }
                }
            }

            drawCircle(
                color = r.greenDark.copy(alpha = if (pose.lidStyle == OwlLidStyle.ANGRY) 0.45f else 0.22f),
                radius = rad,
                center = Offset(cx, cy),
                style = r.eyeRimStroke
            )
        }
    }
}

/**
 * Draws a cohesive, anatomically natural eyelid sweep across the eye socket.
 * The upper lid curves concave-over-the-iris when nearly open, glides gently through midline,
 * and settles into a peaceful downward crescent (⌣) hugging a soft facial-disc lower cheek cushion.
 */
private fun DrawScope.drawSmoothCurvedBlinkLid(
    r: OwlRigResources,
    cx: Float,
    cy: Float,
    rad: Float,
    sideSign: Float,
    lidT: Float,
    drawSleepLash: Boolean
) {
    val t = lidT.coerceIn(0f, 1f)
    val seamY = cy + 6f
    val topStart = cy - rad - 3f
    val botStart = cy + rad + 3f

    // Smooth upper lid edge sweeps from top dome (bow = -14) to relaxed closed curve (bow = +14)
    val topRimY = topStart + (seamY - topStart) * t
    val upperBow = -14f * (1f - t) + 14f * t

    // Gentle lower cushion rises smoothly on a soft quad curve and blends into facial disc color
    val lowerT = (t * t) * 0.88f + t * 0.12f
    val botRimY = botStart - (botStart - seamY) * lowerT
    val lowerBow = 12f * (1f - t) + 14f * t

    // Softly seal any sub-pixel gap between upper & lower curves right at full close
    if (t >= 0.88f) {
        val sealAlpha = ((t - 0.88f) / 0.12f).coerceIn(0f, 1f)
        drawOval(
            color = Color(0xFFD9F2A8).copy(alpha = sealAlpha),
            topLeft = Offset(cx - rad - 2f, cy - rad - 2f),
            size = Size(rad * 2f + 4f, rad * 2f + 4f)
        )
    }

    // Soft cream-green lower cheek cushion (matches facial disc so NO harsh dark band appears!)
    if (t > 0.08f) {
        val pLower = r.scratchLidPath
        pLower.reset()
        pLower.moveTo(cx - rad - 4f, botStart + 2f)
        pLower.lineTo(cx - rad - 4f, botRimY)
        pLower.quadraticTo(cx, botRimY + lowerBow, cx + rad + 4f, botRimY)
        pLower.lineTo(cx + rad + 4f, botStart + 2f)
        pLower.close()
        drawPath(pLower, brush = r.lowerLidBrush)
    }

    // Smooth upper eyelid matched to the owl's head feathers
    val pUpper = r.scratchLidPath
    pUpper.reset()
    pUpper.moveTo(cx - rad - 4f, topStart - 2f)
    pUpper.lineTo(cx + rad + 4f, topStart - 2f)
    pUpper.lineTo(cx + rad + 4f, topRimY)
    pUpper.quadraticTo(cx, topRimY + upperBow, cx - rad - 4f, topRimY)
    pUpper.close()
    drawPath(pUpper, brush = r.upperLidBrush)

    // Crisp tapered upper lash crease (subtle while mid-blink, rich resting arc when closed!)
    val lashAlpha = (0.35f + t * 0.65f).coerceIn(0f, 1f)
    val lash = r.scratchArcPath
    lash.reset()
    val inset = if (t > 0.72f) 10f * ((t - 0.72f) / 0.28f) else 0f
    val arcStartX = cx - rad + 2f + inset
    val arcEndX = cx + rad - 2f - inset
    val arcEdgeY = topRimY + if (t > 0.72f) 2f * ((t - 0.72f) / 0.28f) else 0f
    lash.moveTo(arcStartX, arcEdgeY)
    lash.quadraticTo(cx, topRimY + upperBow, arcEndX, arcEdgeY)
    drawPath(
        lash,
        color = r.lidLineColor.copy(alpha = lashAlpha),
        style = if (t > 0.65f) r.lashStroke else r.sleepLashStroke
    )

    // Delicate sleeping eyelash accent only when fully resting closed
    if (drawSleepLash && t > 0.72f) {
        val accentAlpha = ((t - 0.72f) / 0.28f).coerceIn(0f, 1f)
        drawLine(
            color = r.lidLineColor.copy(alpha = accentAlpha),
            start = Offset(cx + sideSign * 22f, seamY + 6f),
            end = Offset(cx + sideSign * 29f, seamY + 13f),
            strokeWidth = 3.2f,
            cap = StrokeCap.Round
        )
    }
}

private fun DrawScope.drawOwlTears(r: OwlRigResources, globalTimeSec: Float) {
    // Streaming vertical glistening tear bands + falling animated teardrop beads on both cheeks
    for (i in 0 until 2) {
        val s = (i * 2 - 1).toFloat()
        val baseX = s * (OWL_EYE_X + 8f)
        val topY = OWL_EYE_Y + 34f
        val streamLen = 64f

        // Soft translucent tear stream down cheek
        drawRoundRect(
            color = r.tearBlue.copy(alpha = 0.48f),
            topLeft = Offset(baseX - 8f, topY),
            size = Size(16f, streamLen),
            cornerRadius = CornerRadius(8f, 8f)
        )

        // Two staggered animated falling teardrops per side
        for (d in 0 until 2) {
            val phase = (globalTimeSec * 1.45f + i * 0.28f + d * 0.5f) % 1f
            val dy = topY + phase * 108f
            val dx = baseX + s * (phase * 14f)
            val alpha = (1f - phase * 0.75f).coerceIn(0f, 1f)
            val dropR = 7f + (1f - phase) * 5f

            val tp = r.scratchTearPath
            tp.reset()
            tp.moveTo(dx, dy - dropR * 1.4f)
            tp.cubicTo(
                dx + dropR * 1.2f, dy - dropR * 0.1f,
                dx + dropR, dy + dropR,
                dx, dy + dropR
            )
            tp.cubicTo(
                dx - dropR, dy + dropR,
                dx - dropR * 1.2f, dy - dropR * 0.1f,
                dx, dy - dropR * 1.4f
            )
            tp.close()
            drawPath(tp, color = r.tearBlue.copy(alpha = alpha))
            drawCircle(
                color = r.tearLight.copy(alpha = alpha * 0.9f),
                radius = dropR * 0.28f,
                center = Offset(dx - dropR * 0.25f, dy - dropR * 0.1f)
            )
        }
    }
}

private fun DrawScope.drawOwlAngerSteam(r: OwlRigResources, globalTimeSec: Float) {
    // Rising cartoon steam puffs from both temples when angry!
    for (i in 0 until 2) {
        val s = (i * 2 - 1).toFloat()
        for (p in 0 until 2) {
            val phase = (globalTimeSec * 1.6f + p * 0.5f + i * 0.22f) % 1f
            val px = s * (104f + phase * 36f)
            val py = -72f - phase * 62f
            val radius = (10f + phase * 14f)
            val alpha = sin(phase * PI).toFloat().coerceIn(0f, 0.92f)
            drawCircle(
                color = r.steamWhite.copy(alpha = alpha),
                radius = radius,
                center = Offset(px, py)
            )
            drawCircle(
                color = r.steamWhite.copy(alpha = alpha * 0.8f),
                radius = radius * 0.68f,
                center = Offset(px + s * radius * 0.6f, py + radius * 0.25f)
            )
        }
    }
}

private fun DrawScope.drawOwlBrows(r: OwlRigResources, pose: OwlPose) {
    val browColor = if (pose.angerRedAlpha > 0.1f) Color(0xFF4F0E0B) else r.greenDark
    val browW = if (pose.angerRedAlpha > 0.1f) 54f else 46f
    val browH = if (pose.angerRedAlpha > 0.1f) 13f else 10f

    for (i in 0 until 2) {
        val s = (i * 2 - 1).toFloat()
        val rot = if (i == 1) pose.browRotR else pose.browRotL
        withTransform({
            translate(s * OWL_EYE_X, -56f + pose.browY)
            rotate(rot, pivot = Offset.Zero)
        }) {
            drawRoundRect(
                color = browColor,
                topLeft = Offset(-browW * 0.5f, -browH * 0.5f),
                size = Size(browW, browH),
                cornerRadius = CornerRadius(browH * 0.5f, browH * 0.5f)
            )
        }
    }
}

/**
 * Articulated beak & mouth: smoothly opens into upper + lower mandibles with visible
 * mouth cavity and animated tongue whenever talking, singing, laughing, shocked, or crying!
 */
private fun DrawScope.drawOwlArticulatedBeakAndMouth(r: OwlRigResources, pose: OwlPose) {
    val openT = (pose.mouth / 110f).coerceIn(0f, 1.25f)

    if (pose.isScowling) {
        // Closed sharp grumpy beak tilted with tight frown line underneath
        withTransform({ translate(0f, 2f) }) {
            drawPath(r.fullBeakPath, brush = r.upperBeakBrush)
            val f = r.scratchArcPath
            f.reset()
            f.moveTo(-16f, 44f)
            f.quadraticTo(0f, 34f, 16f, 44f)
            drawPath(f, color = r.mouthDark, style = r.sleepLashStroke)
        }
        return
    }

    if (openT <= 0.05f) {
        // Seamless resting closed golden beak
        drawPath(r.fullBeakPath, brush = r.upperBeakBrush)
        drawOval(
            color = r.beakHighlight,
            topLeft = Offset(-9f, 25f),
            size = Size(8f, 4f)
        )
        return
    }

    // Articulated speaking/wailing/smiling mouth cavity between upper & lower beak!
    val cavityW = if (pose.isWailing) 38f else 28f * (0.75f + openT * 0.25f)
    val cavityH = if (pose.isWailing) 32f * openT.coerceAtLeast(0.75f) else 26f * openT
    val dropY = openT * 10f

    // Dark inner mouth cavity
    drawOval(
        color = r.mouthDark,
        topLeft = Offset(-cavityW * 0.5f, 28f),
        size = Size(cavityW, cavityH.coerceAtLeast(8f))
    )
    // Expressive bobbing tongue inside
    val tongueW = (cavityW * 0.56f).coerceAtLeast(10f)
    val tongueH = (cavityH * 0.42f).coerceAtLeast(5f)
    drawOval(
        color = r.tonguePink,
        topLeft = Offset(-tongueW * 0.5f, 28f + cavityH - tongueH - 2f),
        size = Size(tongueW, tongueH)
    )

    // Lower beak mandible swings smoothly downward!
    withTransform({
        translate(0f, dropY)
    }) {
        drawPath(r.lowerMandiblePath, brush = r.lowerBeakBrush)
    }

    // Upper beak mandible lifts slightly upward with crisp highlight!
    withTransform({
        translate(0f, -openT * 4.5f)
    }) {
        drawPath(r.upperMandiblePath, brush = r.upperBeakBrush)
        drawOval(
            color = r.beakHighlight,
            topLeft = Offset(-9f, 23f),
            size = Size(8f, 4f)
        )
    }
}

private fun DrawScope.drawOwlWing(
    r: OwlRigResources,
    sideIndex: Int,
    rotationDeg: Float,
    offsetX: Float,
    offsetY: Float
) {
    val s = (sideIndex * 2 - 1).toFloat()
    // Positive offsetX pulls wings inward across body/face (shielding pose!)
    withTransform({
        translate(s * (90f - offsetX), -30f + offsetY)
        rotate(s * rotationDeg, pivot = Offset.Zero)
    }) {
        for (k in 0 until 5) {
            val h = 74f - abs(k - 3) * 7f
            withTransform({
                translate(s * (4f + (k - 2) * 6f), 44f)
                rotate(s * (k * 4f - 8f), pivot = Offset.Zero)
            }) {
                drawOval(
                    brush = r.wingFeatherBrush,
                    topLeft = Offset(-13f, 36f - h * 0.5f),
                    size = Size(26f, h)
                )
            }
        }
        drawOval(
            brush = r.wingMainBrushes[sideIndex],
            topLeft = Offset(s * 4f - 30f, 36f - 48f),
            size = Size(60f, 96f)
        )
        for (k in 0 until 3) {
            val cx = s * 4f + (k - 1) * 14f
            val cy = 72f - abs(k - 1) * 6f
            drawOval(
                brush = r.wingScallopBrush,
                topLeft = Offset(cx - 14f, cy - 17f),
                size = Size(28f, 34f)
            )
        }
        drawOval(
            color = r.wingHighlight,
            topLeft = Offset(s * -8f - 7f, 22f - 20f),
            size = Size(14f, 40f)
        )
    }
}
