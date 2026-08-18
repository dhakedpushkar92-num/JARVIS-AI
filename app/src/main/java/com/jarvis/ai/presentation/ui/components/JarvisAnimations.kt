package com.jarvis.ai.presentation.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.*
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.jarvis.ai.presentation.ui.theme.*
import kotlin.math.*

// Main Jarvis Orb
@Composable
fun JarvisOrb(
    isListening: Boolean,
    isSpeaking: Boolean,
    isThinking: Boolean,
    amplitude: Float,
    modifier: Modifier = Modifier,
    size: Dp = 200.dp
) {
    val infiniteTransition = rememberInfiniteTransition(label = "orb")

    val rotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(8000, easing = LinearEasing)
        ), label = "rotation"
    )

    val pulse by infiniteTransition.animateFloat(
        initialValue = 0.95f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ), label = "pulse"
    )

    val ringRotation by infiniteTransition.animateFloat(
        initialValue = 360f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(5000, easing = LinearEasing)
        ), label = "ring"
    )

    val listeningScale by animateFloatAsState(
        targetValue = if (isListening) 1f + amplitude * 0.3f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "listen_scale"
    )

    val thinkingAlpha by infiniteTransition.animateFloat(
        initialValue = 0.4f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(600),
            repeatMode = RepeatMode.Reverse
        ), label = "thinking"
    )

    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Canvas(
            modifier = Modifier
                .size(size)
                .graphicsLayer {
                    scaleX = pulse * listeningScale
                    scaleY = pulse * listeningScale
                }
        ) {
            val center = Offset(this.size.width / 2f, this.size.height / 2f)
            val radius = this.size.minDimension / 2f

            // Outer glow rings
            for (i in 4 downTo 1) {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            JarvisBlue.copy(alpha = 0.05f * i),
                            Color.Transparent
                        ),
                        center = center,
                        radius = radius * (1f + i * 0.2f)
                    ),
                    radius = radius * (1f + i * 0.2f),
                    center = center
                )
            }

            // Rotating outer ring
            drawCircle(
                color = JarvisBlue.copy(alpha = 0.3f),
                radius = radius * 0.95f,
                center = center,
                style = Stroke(width = 2.dp.toPx())
            )

            // Rotating dashed ring
            rotate(rotation, center) {
                for (i in 0 until 12) {
                    val angle = (i * 30f) * (PI / 180f)
                    val dotX = center.x + (radius * 0.95f) * cos(angle).toFloat()
                    val dotY = center.y + (radius * 0.95f) * sin(angle).toFloat()
                    drawCircle(
                        color = JarvisBlue.copy(alpha = if (i % 3 == 0) 0.9f else 0.3f),
                        radius = if (i % 3 == 0) 4.dp.toPx() else 2.dp.toPx(),
                        center = Offset(dotX, dotY)
                    )
                }
            }

            // Counter-rotating inner ring
            rotate(ringRotation, center) {
                for (i in 0 until 8) {
                    val angle = (i * 45f) * (PI / 180f)
                    val dotX = center.x + (radius * 0.78f) * cos(angle).toFloat()
                    val dotY = center.y + (radius * 0.78f) * sin(angle).toFloat()
                    drawCircle(
                        color = JarvisCyan.copy(alpha = 0.6f),
                        radius = 3.dp.toPx(),
                        center = Offset(dotX, dotY)
                    )
                }
            }

            // Main orb body
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        JarvisBlue.copy(alpha = 0.9f),
                        OrbMid.copy(alpha = 0.7f),
                        OrbOuter.copy(alpha = 0.9f)
                    ),
                    center = center,
                    radius = radius * 0.7f
                ),
                radius = radius * 0.7f,
                center = center
            )

            // Inner bright core
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.8f),
                        JarvisBlue.copy(alpha = 0.6f),
                        Color.Transparent
                    ),
                    center = center,
                    radius = radius * 0.25f
                ),
                radius = radius * 0.25f,
                center = center
            )

            // Wave rings when listening
            if (isListening) {
                for (i in 1..3) {
                    drawCircle(
                        color = JarvisCyan.copy(alpha = (amplitude * 0.6f / i).coerceIn(0f, 0.6f)),
                        radius = radius * (0.7f + i * 0.15f * amplitude),
                        center = center,
                        style = Stroke(width = (3f / i).dp.toPx())
                    )
                }
            }

            // Thinking dots
            if (isThinking) {
                for (i in 0 until 3) {
                    val angle = (rotation + i * 120f) * (PI / 180f)
                    val dotX = center.x + (radius * 0.5f) * cos(angle).toFloat()
                    val dotY = center.y + (radius * 0.5f) * sin(angle).toFloat()
                    drawCircle(
                        color = JarvisGold.copy(alpha = thinkingAlpha),
                        radius = 5.dp.toPx(),
                        center = Offset(dotX, dotY)
                    )
                }
            }
        }
    }
}

// HUD Corner decorations
@Composable
fun HudCorners(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.fillMaxSize()) {
        val cornerSize = 40.dp.toPx()
        val strokeWidth = 2.dp.toPx()
        val color = JarvisBlue.copy(alpha = 0.6f)

        // Top Left
        drawLine(color, Offset(0f, cornerSize), Offset(0f, 0f), strokeWidth)
        drawLine(color, Offset(0f, 0f), Offset(cornerSize, 0f), strokeWidth)

        // Top Right
        drawLine(color, Offset(size.width - cornerSize, 0f), Offset(size.width, 0f), strokeWidth)
        drawLine(color, Offset(size.width, 0f), Offset(size.width, cornerSize), strokeWidth)

        // Bottom Left
        drawLine(color, Offset(0f, size.height - cornerSize), Offset(0f, size.height), strokeWidth)
        drawLine(color, Offset(0f, size.height), Offset(cornerSize, size.height), strokeWidth)

        // Bottom Right
        drawLine(color, Offset(size.width, size.height - cornerSize), Offset(size.width, size.height), strokeWidth)
        drawLine(color, Offset(size.width - cornerSize, size.height), Offset(size.width, size.height), strokeWidth)
    }
}

// Radar / Scan animation
@Composable
fun RadarAnimation(modifier: Modifier = Modifier, size: Dp = 300.dp) {
    val infiniteTransition = rememberInfiniteTransition(label = "radar")
    val sweepAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(3000, easing = LinearEasing)
        ), label = "sweep"
    )

    Canvas(modifier = modifier.size(size)) {
        val center = Offset(this.size.width / 2f, this.size.height / 2f)
        val radius = this.size.minDimension / 2f

        // Radar circles
        for (i in 1..4) {
            drawCircle(
                color = JarvisBlue.copy(alpha = 0.15f),
                radius = radius * (i / 4f),
                center = center,
                style = Stroke(width = 1.dp.toPx())
            )
        }

        // Cross lines
        drawLine(
            color = JarvisBlue.copy(alpha = 0.1f),
            start = Offset(center.x, 0f),
            end = Offset(center.x, this.size.height),
            strokeWidth = 1.dp.toPx()
        )
        drawLine(
            color = JarvisBlue.copy(alpha = 0.1f),
            start = Offset(0f, center.y),
            end = Offset(this.size.width, center.y),
            strokeWidth = 1.dp.toPx()
        )

        // Sweep gradient
        rotate(sweepAngle, center) {
            drawArc(
                brush = Brush.sweepGradient(
                    colors = listOf(
                        Color.Transparent,
                        JarvisBlue.copy(alpha = 0.0f),
                        JarvisBlue.copy(alpha = 0.3f)
                    ),
                    center = center
                ),
                startAngle = -90f,
                sweepAngle = 90f,
                useCenter = true,
                topLeft = Offset(center.x - radius, center.y - radius),
                size = androidx.compose.ui.geometry.Size(radius * 2, radius * 2)
            )
        }
    }
}

// Voice waveform bar
@Composable
fun VoiceWaveform(
    amplitude: Float,
    isActive: Boolean,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "wave")
    val animProgress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 2 * PI.toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = LinearEasing)
        ), label = "waveProgress"
    )

    Canvas(modifier = modifier.height(60.dp).fillMaxWidth()) {
        val barCount = 40
        val barWidth = this.size.width / (barCount * 2f)
        val maxHeight = this.size.height * 0.8f

        for (i in 0 until barCount) {
            val x = i * (barWidth * 2f) + barWidth
            val wave = sin(animProgress + i * 0.3f).toFloat()
            val barHeight = if (isActive) {
                maxHeight * (0.2f + amplitude * 0.8f) * (0.5f + 0.5f * abs(wave))
            } else {
                maxHeight * 0.05f
            }

            drawLine(
                brush = Brush.verticalGradient(
                    colors = listOf(JarvisCyan, JarvisBlue),
                    startY = this.size.height / 2f - barHeight / 2f,
                    endY = this.size.height / 2f + barHeight / 2f
                ),
                start = Offset(x, this.size.height / 2f - barHeight / 2f),
                end = Offset(x, this.size.height / 2f + barHeight / 2f),
                strokeWidth = barWidth * 0.8f,
                cap = StrokeCap.Round
            )
        }
    }
}
