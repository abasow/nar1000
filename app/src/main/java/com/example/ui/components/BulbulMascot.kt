package com.example.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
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
    EXPLORER
}

/** Studio 3D BÜLBÜL renders are now used across all emotions for cohesive, polished art. */
fun MascotEmotion.usesRealisticStudioRender(): Boolean = true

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
    MascotEmotion.SURPRISED -> R.drawable.img_bulbul_3d_happy

    MascotEmotion.THINKING,
    MascotEmotion.LOADING_READ,
    MascotEmotion.MEMORY,
    MascotEmotion.EXPLORER -> R.drawable.img_bulbul_3d_think
}

private val HeartCoral = Color(0xFFFF6B8A)
private val NoteGold = Color(0xFFF5B638)

/**
 * Polished 3D Studio BÜLBÜL (Nightingale) Mascot with seamless dark-slate blending
 * and joyful spring physics:
 * - Ambient gentle breathing bob & subtle wing-tilt motion
 * - **Tap**: playful spring jump + happy pose swap + sparkling golden particles
 * - **Pet / drag / long-press**: warm rosy glow, gentle sway & rising floating hearts
 */
@Composable
fun BulbulMascot(
    emotion: MascotEmotion,
    modifier: Modifier = Modifier,
    size: Dp = 112.dp,
    showAura: Boolean = true,
    interactive: Boolean = true
) {
    val scope = rememberCoroutineScope()
    val haptic = LocalHapticFeedback.current

    val infinite = rememberInfiniteTransition(label = "bulbul_3d_alive")
    val phase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = when (emotion) {
                    MascotEmotion.HAPPY_FLAP, MascotEmotion.CELEBRATE, MascotEmotion.LEVEL_UP, MascotEmotion.RUNNING -> 1400
                    MascotEmotion.SLEEPING -> 3400
                    else -> 2600
                },
                easing = LinearEasing
            ),
            repeatMode = RepeatMode.Restart
        ),
        label = "phase"
    )

    val jumpOffset = remember { Animatable(0f) }
    val squashStretch = remember { Animatable(0f) }
    val burstProgress = remember { Animatable(0f) }
    var tapHappyFlash by remember { mutableStateOf(false) }

    var isPetting by remember { mutableStateOf(false) }
    var lastPetTimeMs by remember { mutableLongStateOf(0L) }
    val heartFloat = remember { Animatable(0f) }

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

    fun triggerJump() {
        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        tapHappyFlash = true
        scope.launch {
            launch {
                squashStretch.animateTo(-0.10f, tween(65))
                launch { squashStretch.animateTo(0.11f, tween(115)) }
                jumpOffset.animateTo(-0.16f, spring(dampingRatio = 0.56f, stiffness = 420f))
                launch { squashStretch.animateTo(-0.06f, tween(85)) }
                jumpOffset.animateTo(0f, spring(dampingRatio = 0.5f, stiffness = 360f))
                squashStretch.animateTo(0f, spring(dampingRatio = 0.65f, stiffness = 320f))
                tapHappyFlash = false
            }
            launch {
                burstProgress.snapTo(0f)
                burstProgress.animateTo(1f, tween(850, easing = FastOutSlowInEasing))
            }
        }
    }

    fun triggerPet() {
        lastPetTimeMs = System.currentTimeMillis()
        if (!isPetting) haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        isPetting = true
    }

    val activeDrawable = if (tapHappyFlash || isPetting) {
        R.drawable.img_bulbul_3d_happy
    } else {
        emotion.toDrawableRes()
    }

    val auraColor = when {
        isPetting -> HeartCoral
        emotion == MascotEmotion.CELEBRATE || emotion == MascotEmotion.LEVEL_UP || emotion == MascotEmotion.STREAK -> AmberGold
        emotion == MascotEmotion.HAPPY_FLAP || emotion == MascotEmotion.SUPERHERO -> EmeraldPrimary
        emotion == MascotEmotion.SAD_ENCOURAGE -> FlameOrange
        else -> SkyAzure
    }

    val breathScale = 1f + sin(phase) * 0.022f
    val floatY = sin(phase) * 2.5f
    val swayDeg = when {
        isPetting -> sin(phase * 2.2f) * 5.5f
        emotion == MascotEmotion.HAPPY_FLAP || emotion == MascotEmotion.CELEBRATE -> sin(phase * 2f) * 4f
        emotion == MascotEmotion.THINKING -> -3f + sin(phase) * 1.5f
        else -> sin(phase) * 1.6f
    }

    val interactionModifier = if (interactive) {
        Modifier
            .pointerInput(Unit) {
                detectTapGestures(
                    onTap = { triggerJump() },
                    onDoubleTap = { triggerJump() },
                    onLongPress = { triggerPet() }
                )
            }
            .pointerInput(Unit) {
                detectDragGestures(
                    onDragStart = { triggerPet() },
                    onDrag = { _, _ -> lastPetTimeMs = System.currentTimeMillis() }
                )
            }
    } else Modifier

    val haloColor = MaterialTheme.colorScheme.background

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
                                auraColor.copy(alpha = if (isPetting) 0.28f else 0.16f),
                                Color.Transparent
                            )
                        ),
                        shape = CircleShape
                    )
            )
        }

        // Animated 3D Studio Character
        Box(
            modifier = Modifier
                .fillMaxSize(0.92f)
                .graphicsLayer {
                    val sX = breathScale * (1f - squashStretch.value * 0.7f)
                    val sY = breathScale * (1f + squashStretch.value)
                    scaleX = sX
                    scaleY = sY
                    rotationZ = swayDeg
                    translationY = floatY + jumpOffset.value * size.toPx()
                }
                .clip(CircleShape)
                .border(
                    width = if (isPetting || showAura) 1.5.dp else 0.dp,
                    color = if (isPetting) HeartCoral.copy(alpha = 0.65f) else auraColor.copy(alpha = 0.22f),
                    shape = CircleShape
                )
        ) {
            Image(
                painter = painterResource(id = activeDrawable),
                contentDescription = "Bülbül 3D maskot",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            // Soft feather edge vignette so the dark backdrop melts seamlessly into the theme
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.radialGradient(
                            0.72f to Color.Transparent,
                            1.0f to haloColor.copy(alpha = 0.55f)
                        )
                    )
            )
        }

        // Sparkles on tap & rising hearts on petting
        val bp = burstProgress.value
        val hf = heartFloat.value
        if (bp in 0.01f..0.99f || isPetting) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = this.size.width
                val h = this.size.height
                if (bp in 0.01f..0.99f) {
                    val alpha = (1f - bp).coerceIn(0f, 1f)
                    drawSparkle(Offset(w * 0.16f, h * (0.34f - bp * 0.22f)), w * 0.055f, NoteGold.copy(alpha = alpha))
                    drawSparkle(Offset(w * 0.84f, h * (0.28f - bp * 0.24f)), w * 0.050f, EmeraldPrimary.copy(alpha = alpha))
                    drawSparkle(Offset(w * 0.50f, h * (0.14f - bp * 0.12f)), w * 0.042f, Color.White.copy(alpha = alpha))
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
