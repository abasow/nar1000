package com.example.ui.components

import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin

/**
 * The 23 procedural rig moves: original 20 moods (60 frames @ 30fps = 2s each)
 * plus 3 interactive/status moves: POKE_SHIELD, ANGRY, and CRYING.
 */
enum class OwlMove(
    val index: Int,
    val isJoy: Boolean = false,
    val hasConfetti: Boolean = false,
    val lidStyle: OwlLidStyle = OwlLidStyle.BLINK
) {
    IDLE(0, lidStyle = OwlLidStyle.BLINK),
    HELLO(1, lidStyle = OwlLidStyle.BLINK),
    TALK(2, lidStyle = OwlLidStyle.BLINK),
    THINK(3, lidStyle = OwlLidStyle.NEUTRAL),
    NOD_YES(4, lidStyle = OwlLidStyle.BLINK),
    HAPPY_JUMP(5, isJoy = true, lidStyle = OwlLidStyle.HAPPY_SQUINT),
    SHAKE_NO(6, lidStyle = OwlLidStyle.NEUTRAL),
    SAD(7, lidStyle = OwlLidStyle.SAD),
    SURPRISED(8, lidStyle = OwlLidStyle.NEUTRAL),
    PLEASED(9, isJoy = true, lidStyle = OwlLidStyle.HAPPY_CLOSED),
    SHRUG(10, lidStyle = OwlLidStyle.NEUTRAL),
    DANCE(11, lidStyle = OwlLidStyle.BLINK),
    SLEEP(12, lidStyle = OwlLidStyle.SLEEP),
    CHEER(13, isJoy = true, lidStyle = OwlLidStyle.HAPPY_SQUINT),
    FIST_PUMP(14, isJoy = true, lidStyle = OwlLidStyle.HAPPY_SQUINT),
    CLAP(15, isJoy = true, lidStyle = OwlLidStyle.HAPPY_SQUINT),
    LAUGH(16, isJoy = true, lidStyle = OwlLidStyle.HAPPY_CLOSED),
    WIGGLE(17, isJoy = true, lidStyle = OwlLidStyle.HAPPY_SQUINT),
    SALTO(18, isJoy = true, lidStyle = OwlLidStyle.HAPPY_SQUINT),
    CELEBRATE(19, isJoy = true, hasConfetti = true, lidStyle = OwlLidStyle.HAPPY_SQUINT),

    // Interactive & streak-warning moods
    POKE_SHIELD(20, lidStyle = OwlLidStyle.WIDENED),
    ANGRY(21, lidStyle = OwlLidStyle.ANGRY),
    CRYING(22, lidStyle = OwlLidStyle.CRYING),
    AHA(23, lidStyle = OwlLidStyle.WIDENED);

    companion object {
        val TAP_JOY_CYCLE = listOf(
            HAPPY_JUMP, CHEER, WIGGLE, CLAP, FIST_PUMP, LAUGH, SALTO, CELEBRATE
        )
    }
}

enum class OwlLidStyle {
    BLINK,
    NEUTRAL,
    SAD,
    SLEEP,
    HAPPY_SQUINT,
    HAPPY_CLOSED,
    WIDENED,
    ANGRY,
    CRYING
}

/**
 * Reusable mutable pose container populated in-place inside the Canvas draw phase
 * so every frame renders with ZERO heap allocations.
 */
internal class OwlPose {
    var rootX = 0f
    var rootY = 0f
    var bodyRot = 0f
    var bodyScaleX = 1f
    var bodyScaleY = 1f
    var headY = 0f
    var headRot = 0f
    var earRot = 0f
    var eyeScale = 1f
    var pupilScale = 1f
    var pupilX = 0f
    var pupilY = 0f
    var lid = 0f          // 0..100
    var browY = 0f
    var browRotL = 0f
    var browRotR = 0f
    var mouth = 0f        // 0..125 (beak opening + cavity)
    var isScowling = false
    var isWailing = false
    var wingRotL = 5f
    var wingRotR = 5f
    var wingOffsetX = 0f  // inward shield offset (positive brings wings toward chest/face)
    var wingOffsetY = 0f  // upward shield offset
    var tailRot = 0f
    var shadowScaleX = 1f
    var shadowScaleY = 0.22f
    var blushAlpha = 0.45f
    var angerRedAlpha = 0f
    var showSteam = false
    var showTears = false
    var showIdeaBulb = false
    var localFrame = 0f
    var globalTimeSec = 0f
    var lidStyle = OwlLidStyle.BLINK
    var isJoy = false
    var hasConfetti = false
}

internal const val OWL_FRAMES_PER_MOVE = 60f
internal const val OWL_EYE_X = 54f
internal const val OWL_EYE_Y = 6f
internal const val OWL_EYE_RADIUS = 42f

private const val TWO_PI = (2.0 * PI).toFloat()

private class KeyTrack(
    val frames: FloatArray,
    val values: FloatArray,
    val holdLastAt59: Boolean = false
)

private fun track(base: Float, vararg pts: Pair<Int, Float>, holdAt59: Boolean = false): KeyTrack {
    if (pts.isEmpty()) {
        return KeyTrack(floatArrayOf(0f, 60f), floatArrayOf(base, base), holdLastAt59 = false)
    }
    val n = pts.size + 2
    val fs = FloatArray(n)
    val vs = FloatArray(n)
    fs[0] = 0f
    vs[0] = base
    var i = 1
    var has59Hold = false
    for ((f, v) in pts) {
        fs[i] = f.toFloat()
        vs[i] = v
        if (holdAt59 && f == 59) has59Hold = true
        i++
    }
    fs[n - 1] = 60f
    vs[n - 1] = base
    return KeyTrack(fs, vs, holdLastAt59 = has59Hold)
}

private fun easeInOutSine(t: Float): Float =
    (-(cos(PI * t) - 1.0) / 2.0).toFloat()

private fun sampleTrack(kt: KeyTrack, frame: Float): Float {
    val fs = kt.frames
    val vs = kt.values
    val last = fs.size - 1
    if (frame <= fs[0]) return vs[0]
    if (frame >= fs[last]) return vs[last]
    for (i in 0 until last) {
        val f0 = fs[i]
        val f1 = fs[i + 1]
        if (frame <= f1) {
            if (kt.holdLastAt59 && f0 == 59f) return vs[i]
            val span = f1 - f0
            val t = if (span > 0f) ((frame - f0) / span).coerceIn(0f, 1f) else 0f
            val e = easeInOutSine(t)
            return vs[i] + (vs[i + 1] - vs[i]) * e
        }
    }
    return vs[last]
}

internal fun easeOutBack(t: Float): Float {
    val c1 = 1.70158f
    val c3 = c1 + 1f
    val x = t - 1f
    return 1f + c3 * x * x * x + c1 * x * x
}

internal fun easeInCubic(t: Float): Float = t * t * t
internal fun easeOutCubic(t: Float): Float = 1f - (1f - t).pow(3)
internal fun easeInQuad(t: Float): Float = t * t

private object OwlRigTracks {
    val ROOT_Y: Array<KeyTrack> = arrayOf(
        track(0f), // 0 idle
        track(0f), // 1 hello
        track(0f), // 2 talk
        track(0f), // 3 think
        track(0f), // 4 yes
        track(0f, 18 to -55f, 30 to 0f), // 5 happy jump
        track(0f), // 6 no
        track(0f), // 7 sad
        track(0f, 8 to -18f, 16 to 0f), // 8 surprised
        track(0f), // 9 pleased
        track(0f, 14 to -6f, 40 to -6f), // 10 shrug
        track(0f, 10 to -10f, 20 to 0f, 30 to -10f, 40 to 0f), // 11 dance
        track(0f), // 12 sleep
        track(0f, 10 to -30f, 20 to 0f, 30 to -30f, 40 to 0f), // 13 cheer
        track(0f, 12 to -12f, 22 to 0f, 34 to -12f, 44 to 0f), // 14 fist pump
        track(0f, 15 to -8f, 30 to 0f, 45 to -8f, 58 to 0f), // 15 clap
        track(0f), // 16 laugh
        track(0f, 8 to -14f, 13 to 0f, 18 to -14f, 23 to 0f, 28 to -14f, 33 to 0f, 38 to -14f, 43 to 0f), // 17 wiggle
        track(0f, 8 to 8f, 22 to -60f, 38 to 0f, 44 to 6f, 50 to 0f), // 18 salto
        track(0f, 12 to -60f, 24 to 0f, 36 to -60f, 48 to 0f) // 19 celebrate
    )

    val BODY_ROT: Array<KeyTrack> = arrayOf(
        track(0f), track(0f), track(0f), track(0f), track(0f),
        track(0f), track(0f), track(0f), track(0f),
        track(0f, 15 to -4f, 30 to 4f, 45 to -4f), // 9 pleased
        track(0f),
        track(0f, 10 to -8f, 20 to 8f, 30 to -8f, 40 to 8f, 50 to 0f), // 11 dance
        track(0f), track(0f), track(0f), track(0f),
        track(0f, 5 to -3f, 10 to 3f, 15 to -3f, 20 to 3f, 25 to -3f, 30 to 3f, 40 to 0f), // 16 laugh
        track(0f, 8 to -10f, 18 to 10f, 28 to -10f, 38 to 10f, 48 to -10f, 56 to 0f), // 17 wiggle
        track(0f, 10 to 0f, 34 to 360f, 59 to 360f, holdAt59 = true), // 18 salto
        track(0f)
    )

    val HEAD_Y: Array<KeyTrack> = arrayOf(
        track(0f), track(0f),
        track(0f, 8 to 3f, 16 to -2f, 24 to 3f, 32 to -2f, 40 to 3f, 48 to 0f), // 2 talk
        track(0f),
        track(0f, 8 to 9f, 16 to -2f, 24 to 9f, 32 to -2f, 40 to 0f), // 4 yes
        track(0f), track(0f),
        track(0f, 12 to 16f, 48 to 16f), // 7 sad
        track(0f, 6 to -8f, 44 to -8f), // 8 surprised
        track(0f), track(0f), track(0f),
        track(0f, 14 to 14f, 50 to 14f), // 12 sleep
        track(0f),
        track(0f, 12 to 6f, 22 to 0f, 34 to 6f, 44 to 0f), // 14 fist pump
        track(0f),
        track(0f, 5 to -6f, 10 to 4f, 15 to -6f, 20 to 4f, 25 to -6f, 30 to 4f, 35 to -6f, 40 to 4f, 48 to 0f), // 16 laugh
        track(0f), track(0f), track(0f)
    )

    val HEAD_ROT: Array<KeyTrack> = arrayOf(
        track(0f),
        track(0f, 12 to -5f, 24 to 5f, 36 to -5f, 48 to 0f), // 1 hello
        track(0f, 16 to -4f, 32 to 4f), // 2 talk
        track(0f, 10 to -12f, 48 to -12f), // 3 think
        track(0f),
        track(0f, 18 to 6f, 30 to 0f), // 5
        track(0f, 8 to -12f, 16 to 12f, 24 to -12f, 32 to 12f, 40 to 0f), // 6 no
        track(0f, 12 to 9f, 48 to 9f), // 7 sad
        track(0f),
        track(0f, 15 to 8f, 30 to -8f, 45 to 8f), // 9
        track(0f, 12 to 14f, 44 to 14f), // 10
        track(0f, 10 to 8f, 20 to -8f, 30 to 8f, 40 to -8f), // 11
        track(0f, 14 to 10f, 50 to 10f), // 12
        track(0f, 10 to -6f, 30 to 6f, 50 to 0f), // 13
        track(0f, 10 to 8f, 48 to 8f), // 14
        track(0f, 15 to 5f, 30 to -5f, 45 to 5f), // 15
        track(0f, 8 to -10f, 44 to -10f), // 16
        track(0f, 8 to 10f, 18 to -10f, 28 to 10f, 38 to -10f, 48 to 10f, 56 to 0f), // 17
        track(0f),
        track(0f, 12 to -8f, 24 to 8f, 36 to -8f, 48 to 0f) // 19
    )

    val EAR: Array<KeyTrack> = arrayOf(
        track(0f), track(0f), track(0f), track(0f), track(0f),
        track(0f, 18 to -10f, 30 to 0f), // 5
        track(0f),
        track(0f, 12 to 38f, 48 to 38f), // 7 sad
        track(0f, 6 to -14f, 44 to -14f), // 8
        track(0f), track(0f), track(0f),
        track(0f, 14 to 24f, 50 to 24f), // 12
        track(0f, 10 to -12f, 48 to -12f), // 13
        track(0f, 12 to -8f, 48 to -8f), // 14
        track(0f),
        track(0f, 8 to -10f, 48 to -10f), // 16
        track(0f, 8 to -8f, 52 to -8f), // 17
        track(0f, 20 to -15f, 44 to 0f), // 18
        track(0f, 12 to -10f, 48 to -10f) // 19
    )

    val PUPIL_X: Array<KeyTrack> = arrayOf(
        track(0f),
        track(0f, 10 to 6f, 48 to 6f), // 1
        track(0f),
        track(0f, 10 to 9f, 48 to 9f), // 3 think
        track(0f), track(0f),
        track(0f, 8 to -8f, 16 to 8f, 24 to -8f, 32 to 8f, 40 to 0f), // 6 no
        track(0f, 12 to -3f, 48 to -3f), // 7 sad
        track(0f), track(0f),
        track(0f, 12 to -8f, 44 to -8f), // 10
        track(0f), track(0f), track(0f), track(0f),
        track(0f), track(0f), track(0f), track(0f), track(0f)
    )

    val PUPIL_Y: Array<KeyTrack> = arrayOf(
        track(0f), track(0f), track(0f),
        track(0f, 10 to -12f, 48 to -12f), // 3 think
        track(0f), track(0f), track(0f),
        track(0f, 12 to 14f, 48 to 14f), // 7 sad
        track(0f), track(0f),
        track(0f, 12 to -6f, 44 to -6f), // 10
        track(0f), track(0f), track(0f), track(0f),
        track(0f), track(0f), track(0f), track(0f), track(0f)
    )

    val LID: Array<KeyTrack> = arrayOf(
        track(0f, 25 to 0f, 29 to 100f, 31 to 100f, 36 to 0f), // 0 idle natural blink
        track(0f, 43 to 0f, 47 to 100f, 49 to 100f, 54 to 0f), // 1 hello natural blink
        track(0f, 38 to 0f, 42 to 100f, 44 to 100f, 49 to 0f), // 2 talk subtle natural blink
        track(0f), // 3 think
        track(0f, 17 to 0f, 21 to 100f, 23 to 100f, 28 to 0f), // 4 yes natural blink
        track(0f, 18 to 55f, 44 to 55f), // 5
        track(0f), // 6 no
        track(0f, 12 to 42f, 48 to 42f), // 7 sad
        track(0f), // 8 surprised
        track(0f, 10 to 80f, 50 to 80f), // 9 pleased
        track(0f), // 10 shrug
        track(0f, 27 to 0f, 31 to 100f, 33 to 100f, 38 to 0f), // 11 dance natural blink
        track(0f, 10 to 100f, 52 to 100f), // 12 sleep
        track(0f, 8 to 55f, 50 to 55f), // 13
        track(0f, 10 to 45f, 48 to 45f), // 14
        track(0f, 6 to 50f, 50 to 50f), // 15
        track(0f, 6 to 75f, 50 to 75f), // 16 laugh
        track(0f, 8 to 50f, 52 to 50f), // 17
        track(0f, 10 to 50f, 50 to 50f), // 18
        track(0f, 14 to 50f, 46 to 50f) // 19
    )

    val BROW_Y: Array<KeyTrack> = arrayOf(
        track(0f), track(0f), track(0f), track(0f), track(0f),
        track(0f, 8 to -10f, 46 to -10f), // 5
        track(0f), track(0f),
        track(0f, 6 to -16f, 44 to -16f), // 8
        track(0f, 10 to -6f, 50 to -6f), // 9
        track(0f, 12 to -8f, 44 to -8f), // 10
        track(0f),
        track(0f, 14 to 6f, 50 to 6f), // 12
        track(0f, 8 to -10f, 48 to -10f), // 13
        track(0f, 10 to -8f, 48 to -8f), // 14
        track(0f, 6 to -8f, 48 to -8f), // 15
        track(0f, 6 to -12f, 48 to -12f), // 16
        track(0f, 8 to -8f, 52 to -8f), // 17
        track(0f, 10 to -10f, 50 to -10f), // 18
        track(0f, 10 to -10f, 48 to -10f) // 19
    )

    val BROW_R: Array<KeyTrack> = arrayOf(
        track(0f), track(0f), track(0f),
        track(0f, 10 to -14f, 48 to -14f), // 3 think
        track(0f), track(0f),
        track(0f, 8 to -10f, 40 to -10f), // 6 no
        track(0f, 12 to 18f, 48 to 18f), // 7 sad
        track(0f), track(0f),
        track(0f, 12 to -14f, 44 to -14f), // 10
        track(0f), track(0f), track(0f), track(0f),
        track(0f), track(0f), track(0f), track(0f), track(0f)
    )

    val BROW_L: Array<KeyTrack> = arrayOf(
        track(0f), track(0f), track(0f),
        track(0f, 10 to 6f, 48 to 6f), // 3 think
        track(0f), track(0f),
        track(0f, 8 to 10f, 40 to 10f), // 6 no
        track(0f, 12 to -18f, 48 to -18f), // 7 sad
        track(0f), track(0f),
        track(0f, 12 to 10f, 44 to 10f), // 10
        track(0f), track(0f), track(0f), track(0f),
        track(0f), track(0f), track(0f), track(0f), track(0f)
    )

    val MOUTH: Array<KeyTrack> = arrayOf(
        track(0f),
        track(0f, 8 to 100f, 48 to 100f), // 1 hello
        track(0f, 6 to 90f, 12 to 30f, 18 to 100f, 24 to 20f, 30 to 80f, 36 to 30f, 42 to 100f, 48 to 0f), // 2 talk
        track(0f), track(0f),
        track(0f, 14 to 110f, 46 to 110f), // 5
        track(0f), track(0f),
        track(0f, 6 to 70f, 44 to 70f), // 8
        track(0f, 10 to 70f, 50 to 70f), // 9
        track(0f),
        track(0f, 10 to 90f, 50 to 90f), // 11
        track(0f),
        track(0f, 8 to 110f, 50 to 110f), // 13
        track(0f, 10 to 100f, 50 to 100f), // 14
        track(0f, 6 to 100f, 50 to 100f), // 15
        track(0f, 5 to 125f, 10 to 95f, 15 to 125f, 20 to 95f, 25 to 125f, 30 to 95f, 35 to 125f, 40 to 95f, 50 to 110f), // 16
        track(0f, 8 to 100f, 52 to 100f), // 17
        track(0f, 10 to 110f, 50 to 110f), // 18
        track(0f, 10 to 115f, 50 to 115f) // 19
    )

    val WING_R: Array<KeyTrack> = arrayOf(
        track(5f),
        track(5f, 10 to -140f, 18 to -110f, 26 to -140f, 34 to -110f, 42 to -140f, 52 to 5f), // 1 hello wave
        track(5f, 16 to -30f, 32 to 5f), // 2 talk
        track(5f, 10 to 112f, 48 to 112f), // 3 think
        track(5f),
        track(5f, 14 to -45f, 30 to 5f), // 5
        track(5f),
        track(5f, 12 to 14f, 48 to 14f), // 7 sad
        track(5f, 6 to -40f, 44 to -40f), // 8
        track(5f, 15 to 15f, 45 to 15f), // 9
        track(5f, 12 to -70f, 44 to -70f), // 10
        track(5f, 10 to -100f, 20 to 5f, 30 to -100f, 40 to 5f), // 11
        track(5f),
        track(5f, 8 to -160f, 50 to -160f), // 13
        track(5f, 8 to -150f, 16 to -100f, 24 to -160f, 32 to -100f, 40 to -160f, 50 to 5f), // 14
        track(5f, 6 to 55f, 12 to 15f, 18 to 55f, 24 to 15f, 30 to 55f, 36 to 15f, 42 to 55f, 50 to 5f), // 15
        track(5f, 8 to 40f, 48 to 40f), // 16
        track(5f, 8 to -60f, 18 to -20f, 28 to -60f, 38 to -20f, 48 to -60f, 56 to 5f), // 17
        track(5f, 8 to 20f, 20 to -150f, 36 to -150f, 44 to 5f), // 18
        track(5f, 10 to -150f, 18 to -125f, 26 to -150f, 34 to -125f, 42 to -150f, 50 to -140f) // 19
    )

    val WING_L: Array<KeyTrack> = arrayOf(
        track(5f), track(5f), track(5f), track(5f), track(5f),
        track(5f, 14 to -45f, 30 to 5f), // 5
        track(5f),
        track(5f, 12 to 14f, 48 to 14f), // 7 sad
        track(5f, 6 to -40f, 44 to -40f), // 8
        track(5f, 15 to 15f, 45 to 15f), // 9
        track(5f, 12 to -70f, 44 to -70f), // 10
        track(5f, 20 to -100f, 30 to 5f, 40 to -100f, 50 to 5f), // 11
        track(5f),
        track(5f, 8 to -160f, 50 to -160f), // 13
        track(5f, 10 to 20f, 48 to 20f), // 14
        track(5f, 6 to 55f, 12 to 15f, 18 to 55f, 24 to 15f, 30 to 55f, 36 to 15f, 42 to 55f, 50 to 5f), // 15
        track(5f, 8 to 40f, 48 to 40f), // 16
        track(5f, 8 to -20f, 18 to -60f, 28 to -20f, 38 to -60f, 48 to -20f, 56 to 5f), // 17
        track(5f, 8 to 20f, 20 to -150f, 36 to -150f, 44 to 5f), // 18
        track(5f, 10 to -150f, 18 to -125f, 26 to -150f, 34 to -125f, 42 to -150f, 50 to -140f) // 19
    )

    val TAIL: Array<KeyTrack> = arrayOf(
        track(0f), track(0f), track(0f), track(0f), track(0f),
        track(0f, 14 to -20f, 24 to 20f, 34 to 0f), // 5
        track(0f), track(0f), track(0f), track(0f), track(0f),
        track(0f, 10 to 15f, 20 to -15f, 30 to 15f, 40 to -15f), // 11
        track(0f),
        track(0f, 10 to 20f, 20 to -20f, 30 to 20f, 40 to -20f, 50 to 0f), // 13
        track(0f, 12 to 15f, 34 to -15f, 50 to 0f), // 14
        track(0f), track(0f),
        track(0f, 8 to -25f, 18 to 25f, 28 to -25f, 38 to 25f, 48 to -25f, 56 to 0f), // 17
        track(0f, 22 to 40f, 40 to 0f), // 18
        track(0f, 8 to -30f, 16 to 30f, 24 to -30f, 32 to 30f, 40 to -30f, 48 to 0f) // 19
    )
}

internal fun evaluateOwlPose(
    move: OwlMove,
    localFrame: Float,
    globalTimeSec: Float,
    isPetting: Boolean,
    isSpeaking: Boolean,
    out: OwlPose
) {
    val f = localFrame.coerceIn(0f, OWL_FRAMES_PER_MOVE)

    out.localFrame = f
    out.globalTimeSec = globalTimeSec
    out.rootX = 0f
    out.eyeScale = 1f
    out.pupilScale = 1f
    out.wingOffsetX = 0f
    out.wingOffsetY = 0f
    out.angerRedAlpha = 0f
    out.showSteam = false
    out.showTears = false
    out.showIdeaBulb = false
    out.isScowling = false
    out.isWailing = false
    out.isJoy = move.isJoy
    out.hasConfetti = move.hasConfetti

    val breathWave = sin((globalTimeSec / 1.5f) * TWO_PI)

    when (move) {
        OwlMove.POKE_SHIELD -> {
            // Startled bird poked: wide eyes AND big glossy pupils, wings hugged neatly across its chest!
            val tremble = sin(globalTimeSec * 28f) * 1.4f
            out.rootX = tremble
            out.rootY = -5f + abs(sin(globalTimeSec * 10f)) * 2.5f
            out.shadowScaleX = 0.96f
            out.shadowScaleY = 0.21f
            out.bodyRot = sin(globalTimeSec * 18f) * 2.2f
            out.bodyScaleX = 1.05f
            out.bodyScaleY = 0.94f
            out.headY = 6f
            out.headRot = sin(globalTimeSec * 16f) * 2.5f
            out.earRot = -14f
            out.eyeScale = 1.20f
            out.pupilScale = 1.24f
            out.pupilX = 0f
            out.pupilY = 0f
            out.lid = 0f
            out.lidStyle = OwlLidStyle.WIDENED
            out.browY = -14f
            out.browRotL = -8f
            out.browRotR = 8f
            out.mouth = 52f
            // Wings swing smoothly INWARD & DOWNWARD across the chest (positive angle = inward hug, cleanly below beak & eyes!)
            val hugFlutter = sin(globalTimeSec * 22f) * 4f
            out.wingRotL = 52f + hugFlutter
            out.wingRotR = 52f - hugFlutter
            out.wingOffsetX = 16f
            out.wingOffsetY = 12f
            out.tailRot = sin(globalTimeSec * 24f) * 10f
            out.blushAlpha = 0.56f
            return
        }

        OwlMove.ANGRY -> {
            // Teased too much / held too long: turns red, fiercely furrows brows, shakes & puffs steam!
            val shake = sin(globalTimeSec * 46f) * 4.5f
            val puff = 0.045f + 0.02f * sin(globalTimeSec * 10f)
            out.rootX = shake
            out.rootY = -4f * abs(sin(globalTimeSec * 12f))
            out.shadowScaleX = 1.05f
            out.shadowScaleY = 0.23f
            out.bodyRot = sin(globalTimeSec * 30f) * 3.5f
            out.bodyScaleX = 1f + puff * 1.1f
            out.bodyScaleY = 1f - puff * 0.45f
            out.headY = 4f
            out.headRot = sin(globalTimeSec * 34f) * 2.8f
            out.earRot = 24f
            out.eyeScale = 1.02f
            out.pupilScale = 0.85f
            out.pupilX = 0f
            out.pupilY = 2f
            out.lid = 46f
            out.lidStyle = OwlLidStyle.ANGRY
            out.browY = 6f
            out.browRotL = 27f
            out.browRotR = -27f
            out.mouth = 38f
            out.isScowling = true
            out.wingRotL = -26f + sin(globalTimeSec * 32f) * 12f
            out.wingRotR = -26f - sin(globalTimeSec * 32f) * 12f
            out.wingOffsetX = -6f
            out.wingOffsetY = 0f
            out.tailRot = sin(globalTimeSec * 28f) * 18f
            out.blushAlpha = 0.9f
            out.angerRedAlpha = 0.42f + 0.1f * sin(globalTimeSec * 9f)
            out.showSteam = true
            return
        }

        OwlMove.CRYING -> {
            // Streak about to expire: sobbing trembles, sad ears, streaming teardrops, quivering mouth!
            val sob = sin(globalTimeSec * 7.5f)
            val quiver = sin(globalTimeSec * 24f) * 1.4f
            out.rootX = quiver
            out.rootY = 4f + abs(sob) * 4f
            out.shadowScaleX = 1.02f
            out.shadowScaleY = 0.22f
            out.bodyRot = sin(globalTimeSec * 3.8f) * 3.5f
            out.bodyScaleX = 1f - 0.025f * sob
            out.bodyScaleY = 1f + 0.035f * sob
            out.headY = 14f + abs(sob) * 4f
            out.headRot = sin(globalTimeSec * 3.8f) * 5.5f
            out.earRot = 42f + abs(sob) * 5f
            out.eyeScale = 1.06f
            out.pupilScale = 1.05f
            out.pupilX = 0f
            out.pupilY = 6f
            out.lid = 56f + abs(sob) * 16f
            out.lidStyle = OwlLidStyle.CRYING
            out.browY = -4f + sob * 2f
            out.browRotL = -22f
            out.browRotR = 22f
            out.mouth = 78f + abs(sob) * 28f
            out.isWailing = true
            out.wingRotL = 18f + abs(sob) * 14f
            out.wingRotR = 18f + abs(sob) * 14f
            out.wingOffsetX = 10f
            out.wingOffsetY = -6f
            out.tailRot = sin(globalTimeSec * 4f) * 6f
            out.blushAlpha = 0.55f
            out.showTears = true
            return
        }

        OwlMove.THINK -> {
            // Sustained thoughtful thinking pose: NEVER resets to idle until user picks an answer!
            val sway = sin(globalTimeSec * 1.45f)
            val chinTap = sin(globalTimeSec * 3.1f)
            val gazeScan = sin(globalTimeSec * 0.9f)
            // Gentle rare natural blink (brief 0.16s every 4.2s)
            val blinkPhase = globalTimeSec % 4.2f
            val blinkLid = when {
                blinkPhase < 0.08f -> (blinkPhase / 0.08f) * 100f
                blinkPhase < 0.16f -> ((0.16f - blinkPhase) / 0.08f) * 100f
                else -> 0f
            }

            out.rootX = sway * 1.8f
            out.rootY = sin(globalTimeSec * 1.9f) * 1.8f
            out.shadowScaleX = 1.0f
            out.shadowScaleY = 0.22f
            out.bodyRot = -1.6f + sway * 1.1f
            out.bodyScaleX = 1f - 0.012f * breathWave
            out.bodyScaleY = 1f + 0.020f * breathWave
            out.headY = 1.5f + sway * 1.2f
            out.headRot = -11f + sway * 1.8f
            out.earRot = 2f + sway * 1.5f
            out.eyeScale = 1.0f
            out.pupilScale = 0.98f
            out.pupilX = 8.5f + gazeScan * 2.4f
            out.pupilY = -11f + sin(globalTimeSec * 1.2f) * 1.4f
            out.lid = blinkLid
            out.lidStyle = if (blinkLid > 2f) OwlLidStyle.BLINK else OwlLidStyle.NEUTRAL
            out.browY = -2f + sin(globalTimeSec * 1.7f) * 1.2f
            out.browRotL = 7f
            out.browRotR = -15f
            out.mouth = 0f
            out.wingRotL = 6f + sway * 2f
            out.wingRotR = 110f + chinTap * 3.8f
            out.wingOffsetX = 0f
            out.wingOffsetY = 0f
            out.tailRot = sway * 3.5f
            out.blushAlpha = 0.40f
            return
        }

        OwlMove.AHA -> {
            // Expressive "Aha! I got it!" eureka reaction when the user selects an answer!
            val bounce = abs(sin(globalTimeSec * 5.2f))
            val pulse = sin(globalTimeSec * 7.8f)
            out.rootX = 0f
            out.rootY = -6f - bounce * 10f
            out.shadowScaleX = 0.94f - bounce * 0.06f
            out.shadowScaleY = 0.20f - bounce * 0.02f
            out.bodyRot = sin(globalTimeSec * 3.4f) * 2.5f
            out.bodyScaleX = 1f - bounce * 0.03f
            out.bodyScaleY = 1f + bounce * 0.045f
            out.headY = -4f - bounce * 3f
            out.headRot = 4f + sin(globalTimeSec * 3.8f) * 3f
            out.earRot = -14f - bounce * 4f
            out.eyeScale = 1.13f
            out.pupilScale = 1.12f
            out.pupilX = 2f
            out.pupilY = -3f
            out.lid = 0f
            out.lidStyle = OwlLidStyle.WIDENED
            out.browY = -13f - bounce * 2f
            out.browRotL = -6f
            out.browRotR = 6f
            out.mouth = 74f + pulse * 14f
            out.wingRotL = -16f - bounce * 8f
            out.wingRotR = -146f - pulse * 10f
            out.wingOffsetX = 0f
            out.wingOffsetY = 0f
            out.tailRot = sin(globalTimeSec * 8f) * 14f
            out.blushAlpha = 0.68f
            out.showIdeaBulb = true
            return
        }

        else -> {
            // Standard 20-move keyframe sampling
            val idx = move.index
            out.lidStyle = if (isPetting) OwlLidStyle.HAPPY_CLOSED else move.lidStyle
            val rootY = sampleTrack(OwlRigTracks.ROOT_Y[idx], f)
            out.rootY = rootY
            out.shadowScaleX = (100f + rootY * 0.55f) / 100f
            out.shadowScaleY = ((22f + rootY * 0.13f) / 100f).coerceAtLeast(0.08f)

            out.bodyRot = sampleTrack(OwlRigTracks.BODY_ROT[idx], f)

            val sleepAmp = if (move == OwlMove.SLEEP) 2.6f else 1.0f
            out.bodyScaleX = 1f - 0.012f * sleepAmp * breathWave
            out.bodyScaleY = 1f + 0.022f * sleepAmp * breathWave

            out.headY = sampleTrack(OwlRigTracks.HEAD_Y[idx], f)
            out.headRot = sampleTrack(OwlRigTracks.HEAD_ROT[idx], f)
            out.earRot = sampleTrack(OwlRigTracks.EAR[idx], f)
            out.pupilX = sampleTrack(OwlRigTracks.PUPIL_X[idx], f)
            out.pupilY = sampleTrack(OwlRigTracks.PUPIL_Y[idx], f)
            out.lid = sampleTrack(OwlRigTracks.LID[idx], f).coerceIn(0f, 100f)
            out.browY = sampleTrack(OwlRigTracks.BROW_Y[idx], f)
            out.browRotL = sampleTrack(OwlRigTracks.BROW_L[idx], f)
            out.browRotR = sampleTrack(OwlRigTracks.BROW_R[idx], f)
            out.mouth = sampleTrack(OwlRigTracks.MOUTH[idx], f).coerceAtLeast(0f)
            out.wingRotL = sampleTrack(OwlRigTracks.WING_L[idx], f)
            out.wingRotR = sampleTrack(OwlRigTracks.WING_R[idx], f)
            out.tailRot = sampleTrack(OwlRigTracks.TAIL[idx], f)
            out.blushAlpha = when {
                isPetting -> 0.78f
                move.isJoy -> 0.58f
                move == OwlMove.SAD -> 0.2f
                else -> 0.44f
            }

            // Realistic live speech lip-sync modulation when Edge TTS / audio plays:
            // drives full open-close syllable cycles so the owl unmistakably speaks!
            if (isSpeaking && !isPetting) {
                val baseCycle = 0.5f + 0.5f * sin(globalTimeSec * 18.0f)
                val secondSyllable = 0.5f + 0.5f * sin(globalTimeSec * 29.0f + 1.1f)
                val pauseGate = (0.65f + 0.55f * sin(globalTimeSec * 5.6f + 0.4f)).coerceIn(0f, 1f)
                val openAmount = ((baseCycle * 0.68f + secondSyllable * 0.32f) * pauseGate)
                val syllableMouth = if (openAmount < 0.22f) 0f else ((openAmount - 0.14f) / 0.86f).coerceIn(0f, 1f) * 116f

                out.mouth = syllableMouth
                out.headY += sin(globalTimeSec * 10.5f) * 3.2f
                out.headRot += sin(globalTimeSec * 4.8f) * 3.6f
                out.wingRotR = minOf(out.wingRotR, -20f + sin(globalTimeSec * 8.4f) * 15f)
            }

            if (isPetting) {
                out.headRot += sin(globalTimeSec * 4.5f) * 5f
                out.bodyRot += sin(globalTimeSec * 4.5f) * 2.5f
            }
        }
    }
}

internal fun deterministicRange(min: Float, max: Float, seed: Int): Float {
    val raw = sin(seed * 12.9898f + 78.233f) * 43758.547f
    val frac = raw - kotlin.math.floor(raw)
    return min + frac * (max - min)
}
