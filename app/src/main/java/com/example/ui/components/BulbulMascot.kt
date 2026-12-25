package com.example.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.AmberGold
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.FlameOrange
import com.example.ui.theme.SkyAzure
import com.example.ui.theme.SkyAzureDark
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.sin

enum class MascotEmotion {
    IDLE,
    LOGO,
    HAPPY_FLAP,
    SAD_ENCOURAGE,
    CELEBRATE,
    LEVEL_UP,
    THINKING,
    LOADING_READ,
    SLEEPING,
    SURPRISED,
    SPEAKING,
    LISTENING,
    TEACHING,
    STREAK,
    MEMORY,
    SUPERHERO,
    TYPING,
    RUNNING,
    EXPLORER,
    AHA
}

/** Procedural 60fps green owl rig replaces heavy bitmap/Lottie playback across all emotions. */
fun MascotEmotion.usesRealisticStudioRender(): Boolean = false

fun MascotEmotion.toOwlMove(): OwlMove = when (this) {
    MascotEmotion.IDLE -> OwlMove.IDLE
    MascotEmotion.LOGO -> OwlMove.HELLO
    MascotEmotion.HAPPY_FLAP -> OwlMove.HAPPY_JUMP
    MascotEmotion.SAD_ENCOURAGE -> OwlMove.SAD
    MascotEmotion.CELEBRATE -> OwlMove.CELEBRATE
    MascotEmotion.LEVEL_UP -> OwlMove.SALTO
    MascotEmotion.THINKING -> OwlMove.THINK
    MascotEmotion.LOADING_READ -> OwlMove.TALK
    MascotEmotion.SLEEPING -> OwlMove.SLEEP
    MascotEmotion.SURPRISED -> OwlMove.SURPRISED
    MascotEmotion.SPEAKING -> OwlMove.TALK
    MascotEmotion.LISTENING -> OwlMove.THINK
    MascotEmotion.TEACHING -> OwlMove.HELLO
    MascotEmotion.STREAK -> OwlMove.CHEER
    MascotEmotion.MEMORY -> OwlMove.PLEASED
    MascotEmotion.SUPERHERO -> OwlMove.FIST_PUMP
    MascotEmotion.TYPING -> OwlMove.CLAP
    MascotEmotion.RUNNING -> OwlMove.DANCE
    MascotEmotion.EXPLORER -> OwlMove.SHRUG
    MascotEmotion.AHA -> OwlMove.AHA
}

@DrawableRes
fun MascotEmotion.toDrawableRes(): Int = when (this) {
    MascotEmotion.IDLE,
    MascotEmotion.TEACHING,
    MascotEmotion.LISTENING,
    MascotEmotion.TYPING,
    MascotEmotion.SLEEPING,
    MascotEmotion.SAD_ENCOURAGE -> R.drawable.img_bulbul_3d_idle

    MascotEmotion.LOGO,
    MascotEmotion.HAPPY_FLAP,
    MascotEmotion.CELEBRATE,
    MascotEmotion.LEVEL_UP,
    MascotEmotion.SPEAKING,
    MascotEmotion.STREAK,
    MascotEmotion.SUPERHERO,
    MascotEmotion.RUNNING,
    MascotEmotion.SURPRISED,
    MascotEmotion.AHA -> R.drawable.img_bulbul_3d_happy

    MascotEmotion.THINKING,
    MascotEmotion.LOADING_READ,
    MascotEmotion.MEMORY,
    MascotEmotion.EXPLORER -> R.drawable.img_bulbul_3d_think
}

private val HeartCoral = Color(0xFFFF6B8A)
private val AngerCrimson = Color(0xFFFF3B47)
private val CrySkyBlue = Color(0xFF38B6FF)
private val NoteGold = Color(0xFFF5B638)

/**
 * Ultra-smooth 60fps Green Owl BÜLBÜL Mascot rendered directly on Compose [Canvas]:
 * - All 20 procedural rig moods + `POKE_SHIELD`, `ANGRY`, and `CRYING`
 * - **Press / Poke**: instant physical squish, wide startled eyes, wings shielding its front!
 * - **Rapid teasing (≥4 pokes) or long static hold (≥1.2s)**: turns red, furrows brows, trembles & puffs steam!
 * - **Gentle drag**: cozy pleased sway, rosy blush & rising pink hearts
 * - **Audio playback (`isSpeaking`)**: realistic articulated upper/lower beak lip-sync
 * - **Listening (`LISTENING`)**: uses the thoughtful tilted owl (`THINK`)
 */
@Composable
fun BulbulMascot(
    emotion: MascotEmotion,
    modifier: Modifier = Modifier,
    size: Dp = 112.dp,
    showAura: Boolean = true,
    interactive: Boolean = true,
    isSpeaking: Boolean = false,
    overrideMove: OwlMove? = null
) {
    val scope = rememberCoroutineScope()
    val haptic = LocalHapticFeedback.current

    val jumpOffset = remember { Animatable(0f) }
    val squashStretch = remember { Animatable(0f) }
    val burstProgress = remember { Animatable(0f) }

    var interactiveOverride by remember { mutableStateOf<OwlMove?>(null) }
    var interactionToken by remember { mutableIntStateOf(0) }
    var recentPokeCount by remember { mutableIntStateOf(0) }
    var lastPokeMs by remember { mutableLongStateOf(0L) }

    var isPetting by remember { mutableStateOf(false) }
    var lastPetTimeMs by remember { mutableLongStateOf(0L) }
    val heartFloat = remember { Animatable(0f) }

    var prevEmotion by remember { mutableStateOf(emotion) }
    LaunchedEffect(emotion) {
        if (emotion == MascotEmotion.AHA && prevEmotion != MascotEmotion.AHA) {
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            launch {
                squashStretch.animateTo(-0.08f, tween(60))
                jumpOffset.animateTo(-0.12f, spring(dampingRatio = 0.48f, stiffness = 460f))
                jumpOffset.animateTo(0f, spring(dampingRatio = 0.55f, stiffness = 360f))
                squashStretch.animateTo(0f, spring(dampingRatio = 0.62f, stiffness = 320f))
            }
            launch {
                burstProgress.snapTo(0f)
                burstProgress.animateTo(1f, tween(620, easing = FastOutSlowInEasing))
            }
        }
        prevEmotion = emotion
    }

    LaunchedEffect(isPetting) {
        if (isPetting) {
            while (isPetting) {
                heartFloat.snapTo(0f)
                heartFloat.animateTo(1f, tween(1200, easing = FastOutSlowInEasing))
                if (System.currentTimeMillis() - lastPetTimeMs > 1250L) {
                    isPetting = false
                }
            }
        } else {
            heartFloat.snapTo(0f)
        }
    }

    fun triggerAngry(durationMs: Long = 2600L) {
        val tok = ++interactionToken
        isPetting = false
        interactiveOverride = OwlMove.ANGRY
        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        scope.launch {
            launch {
                squashStretch.animateTo(0.10f, tween(70))
                squashStretch.animateTo(0f, spring(dampingRatio = 0.45f, stiffness = 420f))
            }
            kotlinx.coroutines.delay(durationMs)
            if (interactionToken == tok) {
                interactiveOverride = null
                recentPokeCount = 0
            }
        }
    }

    fun triggerPokeShieldRelease() {
        val now = System.currentTimeMillis()
        if (now - lastPokeMs > 4500L) recentPokeCount = 0
        lastPokeMs = now
        recentPokeCount++

        if (recentPokeCount >= 4) {
            triggerAngry(durationMs = 2800L)
            return
        }

        val tok = ++interactionToken
        interactiveOverride = OwlMove.POKE_SHIELD
        scope.launch {
            launch {
                squashStretch.animateTo(0.08f, tween(75))
                jumpOffset.animateTo(-0.08f, spring(dampingRatio = 0.55f, stiffness = 440f))
                jumpOffset.animateTo(0f, spring(dampingRatio = 0.55f, stiffness = 380f))
                squashStretch.animateTo(0f, spring(dampingRatio = 0.65f, stiffness = 340f))
            }
            launch {
                burstProgress.snapTo(0f)
                burstProgress.animateTo(1f, tween(650, easing = FastOutSlowInEasing))
            }
            kotlinx.coroutines.delay(950L)
            if (interactionToken == tok) {
                interactiveOverride = null
            }
        }
    }

    val activeMove = overrideMove ?: interactiveOverride ?: emotion.toOwlMove()

    val auraColor = when {
        activeMove == OwlMove.ANGRY -> AngerCrimson
        activeMove == OwlMove.CRYING -> CrySkyBlue
        isPetting -> HeartCoral
        activeMove == OwlMove.AHA || activeMove.isJoy || emotion == MascotEmotion.CELEBRATE || emotion == MascotEmotion.LEVEL_UP || emotion == MascotEmotion.STREAK -> AmberGold
        emotion == MascotEmotion.HAPPY_FLAP || emotion == MascotEmotion.SUPERHERO -> EmeraldPrimary
        emotion == MascotEmotion.SAD_ENCOURAGE -> FlameOrange
        else -> SkyAzure
    }

    val interactionModifier = if (interactive) {
        Modifier.pointerInput(Unit) {
            val dragThresholdPx = (viewConfiguration.touchSlop * 2.2f).coerceAtLeast(36f)
            awaitEachGesture {
                val down = awaitFirstDown(requireUnconsumed = false)
                down.consume()

                val startPos = down.position
                val pressTok = ++interactionToken
                var becameAngry = false
                var becameDragging = false

                // Instant tactile poke response: squish + widened eyes & pupils + wings hugging chest!
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                interactiveOverride = OwlMove.POKE_SHIELD
                scope.launch {
                    squashStretch.animateTo(-0.12f, tween(55))
                }

                val holdAngerJob = scope.launch {
                    kotlinx.coroutines.delay(850L)
                    if (interactionToken == pressTok && !becameDragging) {
                        becameAngry = true
                        isPetting = false
                        interactiveOverride = OwlMove.ANGRY
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        squashStretch.animateTo(0.08f, tween(70))
                        squashStretch.animateTo(0f, spring(dampingRatio = 0.45f, stiffness = 420f))
                    }
                }

                try {
                    while (true) {
                        val event = awaitPointerEvent()
                        val change = event.changes.firstOrNull { it.id == down.id } ?: break
                        if (!change.pressed) {
                            change.consume()
                            break
                        }
                        // Measure NET displacement from initial touch so natural finger jitter NEVER cancels anger!
                        val netDist = (change.position - startPos).getDistance()
                        if (netDist > dragThresholdPx && !becameAngry) {
                            if (!becameDragging) {
                                becameDragging = true
                                holdAngerJob.cancel()
                                interactiveOverride = null
                                lastPetTimeMs = System.currentTimeMillis()
                                isPetting = true
                                scope.launch { squashStretch.animateTo(0f, spring()) }
                            } else {
                                lastPetTimeMs = System.currentTimeMillis()
                            }
                        }
                    }
                } finally {
                    holdAngerJob.cancel()
                    when {
                        becameAngry -> triggerAngry(durationMs = 2400L)
                        becameDragging -> scope.launch { squashStretch.animateTo(0f, spring()) }
                        else -> triggerPokeShieldRelease()
                    }
                }
            }
        }
    } else Modifier

    val showEffects = size >= 52.dp

    Box(
        modifier = modifier
            .size(size)
            .semantics { contentDescription = "Bülbül maskotu" }
            .then(interactionModifier),
        contentAlignment = Alignment.Center
    ) {
        if (showAura) {
            Box(
                modifier = Modifier
                    .fillMaxSize(0.96f)
                    .background(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                auraColor.copy(alpha = if (isPetting || activeMove == OwlMove.ANGRY) 0.28f else 0.14f),
                                Color.Transparent
                            )
                        ),
                        shape = CircleShape
                    )
            )
        }

        // 60fps procedural Green Owl Rig (reads clock ONLY in Canvas draw phase)
        OwlMascotCanvas(
            move = activeMove,
            isPetting = isPetting && interactiveOverride == null && overrideMove == null,
            showEffects = showEffects,
            isSpeaking = isSpeaking,
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    scaleX = 1f - squashStretch.value * 0.72f
                    scaleY = 1f + squashStretch.value
                    translationY = jumpOffset.value * size.toPx()
                }
        )

        // Tap sparkle burst & petting floating hearts
        val bp = burstProgress.value
        val hf = heartFloat.value
        if (bp in 0.01f..0.99f || isPetting) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = this.size.width
                val h = this.size.height
                if (bp in 0.01f..0.99f && activeMove != OwlMove.ANGRY) {
                    val alpha = (1f - bp).coerceIn(0f, 1f)
                    drawSparkle(Offset(w * 0.16f, h * (0.34f - bp * 0.22f)), w * 0.055f, NoteGold.copy(alpha = alpha))
                    drawSparkle(Offset(w * 0.84f, h * (0.28f - bp * 0.24f)), w * 0.050f, EmeraldPrimary.copy(alpha = alpha))
                }
                if (isPetting && hf in 0.01f..0.99f) {
                    val alpha = sin(hf * PI).toFloat().coerceIn(0f, 1f)
                    drawMiniHeart(Offset(w * 0.28f, h * (0.36f - hf * 0.28f)), w * 0.075f, HeartCoral.copy(alpha = alpha))
                    drawMiniHeart(Offset(w * 0.72f, h * (0.32f - hf * 0.30f)), w * 0.068f, HeartCoral.copy(alpha = alpha * 0.9f))
                }
            }
        }
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawSparkle(
    center: Offset,
    radius: Float,
    color: Color
) {
    val path = Path().apply {
        moveTo(center.x, center.y - radius * 1.4f)
        quadraticTo(center.x, center.y, center.x + radius * 1.4f, center.y)
        quadraticTo(center.x, center.y, center.x, center.y + radius * 1.4f)
        quadraticTo(center.x, center.y, center.x - radius * 1.4f, center.y)
        quadraticTo(center.x, center.y, center.x, center.y - radius * 1.4f)
        close()
    }
    drawPath(path, color)
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawMiniHeart(
    center: Offset,
    size: Float,
    color: Color
) {
    val p = Path().apply {
        moveTo(center.x, center.y + size * 0.55f)
        cubicTo(
            center.x - size * 1.1f, center.y - size * 0.1f,
            center.x - size * 0.65f, center.y - size * 0.95f,
            center.x, center.y - size * 0.28f
        )
        cubicTo(
            center.x + size * 0.65f, center.y - size * 0.95f,
            center.x + size * 1.1f, center.y - size * 0.1f,
            center.x, center.y + size * 0.55f
        )
        close()
    }
    drawPath(p, color)
}

@Composable
fun MascotDialogueBanner(
    emotion: MascotEmotion,
    message: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(18.dp))
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        BulbulMascot(emotion = emotion, size = 68.dp, showAura = false)
        Spacer(modifier = Modifier.width(12.dp))
        Surface(
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.72f),
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, AmberGold.copy(alpha = 0.45f)),
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
            )
        }
    }
}

@Composable
fun BulbulTactileButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color = SkyAzure,
    lipColor: Color = SkyAzureDark,
    contentColor: Color = Color.White,
    enabled: Boolean = true,
    leadingIcon: (@Composable () -> Unit)? = null
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && enabled) 0.97f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "btn_scale"
    )
    val bg = if (enabled) containerColor else MaterialTheme.colorScheme.surfaceVariant
    val fg = if (enabled) contentColor else MaterialTheme.colorScheme.onSurfaceVariant

    Surface(
        modifier = modifier
            .scale(scale)
            .height(52.dp)
            .clip(RoundedCornerShape(26.dp))
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(),
                enabled = enabled,
                onClick = onClick
            ),
        shape = RoundedCornerShape(26.dp),
        color = bg,
        border = if (enabled) BorderStroke(1.dp, lipColor.copy(alpha = 0.4f)) else null
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (leadingIcon != null) {
                leadingIcon()
                Spacer(Modifier.width(8.dp))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge,
                color = fg,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun BulbulCard(
    modifier: Modifier = Modifier,
    borderColor: Color = MaterialTheme.colorScheme.outline,
    containerColor: Color = MaterialTheme.colorScheme.surface,
    contentColor: Color = MaterialTheme.colorScheme.onSurface,
    contentPadding: PaddingValues = PaddingValues(14.dp),
    onClick: (() -> Unit)? = null,
    content: @Composable () -> Unit
) {
    val mod = if (onClick != null) {
        modifier
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
    } else modifier

    Surface(
        modifier = mod,
        shape = RoundedCornerShape(18.dp),
        color = containerColor,
        contentColor = contentColor,
        border = BorderStroke(1.dp, borderColor),
        tonalElevation = 0.dp
    ) {
        Column(modifier = Modifier.padding(contentPadding)) {
            content()
        }
    }
}

@Composable
fun BulbulSlimProgressBar(
    progress: Float,
    modifier: Modifier = Modifier,
    color: Color = AmberGold,
    trackColor: Color = MaterialTheme.colorScheme.surfaceVariant,
    height: Dp = 6.dp
) {
    val clamped = progress.coerceIn(0f, 1f)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(RoundedCornerShape(height / 2))
            .background(trackColor)
    ) {
        if (clamped > 0f) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(clamped)
                    .height(height)
                    .clip(RoundedCornerShape(height / 2))
                    .background(color)
            )
        }
    }
}

@Composable
fun GoldSpeechBubble(
    message: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        contentColor = MaterialTheme.colorScheme.onSurface,
        border = BorderStroke(1.5.dp, AmberGold.copy(alpha = 0.78f))
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(horizontal = 18.dp, vertical = 14.dp)
        )
    }
}
