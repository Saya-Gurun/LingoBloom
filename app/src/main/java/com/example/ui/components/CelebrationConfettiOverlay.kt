package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.dp
import com.example.ui.theme.LocalBloomExtendedColors
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

private enum class ConfettiParticleShape {
    RIBBON,
    SPARKLE_STAR,
    DOT,
    STREAMER,
}

private data class ConfettiParticleSpec(
    val startXFraction: Float,
    val startYFraction: Float,
    val velocityXFraction: Float,
    val velocityYFraction: Float,
    val gravityFraction: Float,
    val swayAmplitudeDp: Float,
    val swayFrequency: Float,
    val swayPhase: Float,
    val initialRotationDeg: Float,
    val spinSpeedDeg: Float,
    val tiltSpeedRad: Float,
    val sizeDp: Float,
    val aspectRatio: Float,
    val delayFraction: Float,
    val colorSlot: Int,
    val shape: ConfettiParticleShape,
)

/**
 * Full-bleed non-blocking celebratory confetti & particle burst drawn on Canvas.
 * Combines an upward trophy/center fountain burst with a top confetti shower,
 * natural gravity + sinusoidal air flutter, 3D-like ribbon tumbling, and sparkle stars.
 */
@Composable
fun CelebrationConfettiOverlay(
    triggerKey: Int,
    modifier: Modifier = Modifier,
) {
    val extended = LocalBloomExtendedColors.current
    val palette = listOf(
        MaterialTheme.colorScheme.primary,
        extended.goldAccent,
        extended.success,
        MaterialTheme.colorScheme.tertiary,
        MaterialTheme.colorScheme.secondary,
        Color(0xFFF43F5E),
        Color(0xFF0EA5E9),
    )

    val particles = remember(triggerKey) {
        val rng = Random(seed = 7421 + triggerKey * 97)
        List(84) { index ->
            val isFountain = index < 48
            val shapeRoll = rng.nextInt(100)
            val shape = when {
                shapeRoll < 46 -> ConfettiParticleShape.RIBBON
                shapeRoll < 70 -> ConfettiParticleShape.SPARKLE_STAR
                shapeRoll < 86 -> ConfettiParticleShape.DOT
                else -> ConfettiParticleShape.STREAMER
            }
            if (isFountain) {
                val angleDeg = -90f + (rng.nextFloat() * 116f - 58f) // Fan upward [-148..-32]
                val angleRad = angleDeg * (PI.toFloat() / 180f)
                val speed = 0.65f + rng.nextFloat() * 0.65f
                ConfettiParticleSpec(
                    startXFraction = 0.5f + (rng.nextFloat() - 0.5f) * 0.16f,
                    startYFraction = 0.24f + (rng.nextFloat() - 0.5f) * 0.05f,
                    velocityXFraction = cos(angleRad) * speed * 0.85f,
                    velocityYFraction = sin(angleRad) * speed * 0.95f,
                    gravityFraction = 1.25f + rng.nextFloat() * 0.55f,
                    swayAmplitudeDp = 6f + rng.nextFloat() * 14f,
                    swayFrequency = 5f + rng.nextFloat() * 6f,
                    swayPhase = rng.nextFloat() * 2f * PI.toFloat(),
                    initialRotationDeg = rng.nextFloat() * 360f,
                    spinSpeedDeg = (rng.nextFloat() - 0.5f) * 760f,
                    tiltSpeedRad = 6f + rng.nextFloat() * 10f,
                    sizeDp = 7f + rng.nextFloat() * 6.5f,
                    aspectRatio = 0.45f + rng.nextFloat() * 0.35f,
                    delayFraction = rng.nextFloat() * 0.08f,
                    colorSlot = index % 7,
                    shape = shape,
                )
            } else {
                ConfettiParticleSpec(
                    startXFraction = 0.04f + rng.nextFloat() * 0.92f,
                    startYFraction = -0.06f - rng.nextFloat() * 0.14f,
                    velocityXFraction = (rng.nextFloat() - 0.5f) * 0.18f,
                    velocityYFraction = 0.22f + rng.nextFloat() * 0.28f,
                    gravityFraction = 0.75f + rng.nextFloat() * 0.45f,
                    swayAmplitudeDp = 10f + rng.nextFloat() * 18f,
                    swayFrequency = 4f + rng.nextFloat() * 5f,
                    swayPhase = rng.nextFloat() * 2f * PI.toFloat(),
                    initialRotationDeg = rng.nextFloat() * 360f,
                    spinSpeedDeg = (rng.nextFloat() - 0.5f) * 620f,
                    tiltSpeedRad = 5f + rng.nextFloat() * 8f,
                    sizeDp = 6.5f + rng.nextFloat() * 6f,
                    aspectRatio = 0.48f + rng.nextFloat() * 0.32f,
                    delayFraction = 0.04f + rng.nextFloat() * 0.22f,
                    colorSlot = index % 7,
                    shape = shape,
                )
            }
        }
    }

    val progress = remember(triggerKey) { Animatable(0f) }
    LaunchedEffect(triggerKey) {
        progress.snapTo(0f)
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 3600, easing = LinearEasing),
        )
    }

    Canvas(modifier = modifier) {
        val rawProgress = progress.value
        if (rawProgress <= 0f || rawProgress >= 1f) return@Canvas

        val width = size.width
        val height = size.height

        particles.forEach { p ->
            val localProgress = ((rawProgress - p.delayFraction) / (1f - p.delayFraction)).coerceIn(0f, 1f)
            if (localProgress <= 0f || localProgress >= 1f) return@forEach

            // Fade smoothly in at start and gently fade out near end
            val fadeIn = (localProgress / 0.08f).coerceIn(0f, 1f)
            val fadeOut = ((1f - localProgress) / 0.26f).coerceIn(0f, 1f)
            val alpha = fadeIn * fadeOut * 0.94f
            if (alpha <= 0.02f) return@forEach

            // Kinematic position with air drag dampening horizontal burst + sinusoidal flutter
            val dragFactor = 1f - 0.32f * localProgress
            val swayX = sin(localProgress * p.swayFrequency * PI.toFloat() + p.swayPhase) *
                p.swayAmplitudeDp.dp.toPx() * localProgress
            val x = width * (p.startXFraction + p.velocityXFraction * localProgress * dragFactor) + swayX
            val y = height * (
                p.startYFraction +
                    p.velocityYFraction * localProgress +
                    0.5f * p.gravityFraction * localProgress * localProgress
                )

            if (y < -40.dp.toPx() || y > height + 40.dp.toPx()) return@forEach

            val baseColor = palette[p.colorSlot % palette.size].copy(alpha = alpha)
            val sizePx = p.sizeDp.dp.toPx()
            val rotation = p.initialRotationDeg + p.spinSpeedDeg * localProgress
            val tiltScale = abs(cos(localProgress * p.tiltSpeedRad + p.swayPhase)).coerceAtLeast(0.22f)

            when (p.shape) {
                ConfettiParticleShape.RIBBON -> {
                    val ribbonW = sizePx * 1.15f
                    val ribbonH = sizePx * p.aspectRatio * tiltScale
                    rotate(degrees = rotation, pivot = Offset(x, y)) {
                        drawRect(
                            color = baseColor,
                            topLeft = Offset(x - ribbonW / 2f, y - ribbonH / 2f),
                            size = Size(ribbonW, ribbonH),
                        )
                    }
                }
                ConfettiParticleShape.SPARKLE_STAR -> {
                    rotate(degrees = rotation * 0.5f, pivot = Offset(x, y)) {
                        drawConfettiStar(
                            center = Offset(x, y),
                            radius = sizePx * 0.58f * (0.7f + 0.3f * tiltScale),
                            color = baseColor,
                        )
                    }
                }
                ConfettiParticleShape.DOT -> {
                    drawCircle(
                        color = baseColor,
                        radius = sizePx * 0.34f,
                        center = Offset(x, y),
                    )
                }
                ConfettiParticleShape.STREAMER -> {
                    val streamerLen = sizePx * 1.55f
                    rotate(degrees = rotation, pivot = Offset(x, y)) {
                        val path = Path().apply {
                            moveTo(x - streamerLen * 0.5f, y)
                            quadraticTo(
                                x - streamerLen * 0.15f,
                                y - sizePx * 0.45f * tiltScale,
                                x,
                                y,
                            )
                            quadraticTo(
                                x + streamerLen * 0.15f,
                                y + sizePx * 0.45f * tiltScale,
                                x + streamerLen * 0.5f,
                                y,
                            )
                        }
                        drawPath(
                            path = path,
                            color = baseColor,
                            style = Stroke(width = 2.4.dp.toPx(), cap = StrokeCap.Round),
                        )
                    }
                }
            }
        }
    }
}

private fun DrawScope.drawConfettiStar(
    center: Offset,
    radius: Float,
    color: Color,
) {
    val inner = radius * 0.34f
    val path = Path().apply {
        moveTo(center.x, center.y - radius)
        lineTo(center.x + inner, center.y - inner)
        lineTo(center.x + radius, center.y)
        lineTo(center.x + inner, center.y + inner)
        lineTo(center.x, center.y + radius)
        lineTo(center.x - inner, center.y + inner)
        lineTo(center.x - radius, center.y)
        lineTo(center.x - inner, center.y - inner)
        close()
    }
    drawPath(path = path, color = color)
}
