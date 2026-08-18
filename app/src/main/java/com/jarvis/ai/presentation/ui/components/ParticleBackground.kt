package com.jarvis.ai.presentation.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.jarvis.ai.presentation.ui.theme.JarvisBlue
import com.jarvis.ai.presentation.ui.theme.JarvisCyan
import kotlin.math.*
import kotlin.random.Random

data class Particle(
    val x: Float,
    val y: Float,
    val vx: Float,
    val vy: Float,
    val size: Float,
    val alpha: Float,
    val color: Color
)

@Composable
fun ParticleBackground(modifier: Modifier = Modifier) {
    val particles = remember {
        List(60) {
            Particle(
                x = Random.nextFloat(),
                y = Random.nextFloat(),
                vx = (Random.nextFloat() - 0.5f) * 0.0003f,
                vy = (Random.nextFloat() - 0.5f) * 0.0003f,
                size = Random.nextFloat() * 2.5f + 0.5f,
                alpha = Random.nextFloat() * 0.5f + 0.1f,
                color = if (Random.nextBoolean()) JarvisBlue else JarvisCyan
            )
        }.toMutableList()
    }

    val infiniteTransition = rememberInfiniteTransition(label = "particles")
    val tick by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(50, easing = LinearEasing)
        ), label = "tick"
    )

    val animatedParticles = remember { mutableStateListOf<Particle>().also { it.addAll(particles) } }

    LaunchedEffect(tick) {
        for (i in animatedParticles.indices) {
            val p = animatedParticles[i]
            var nx = p.x + p.vx
            var ny = p.y + p.vy
            if (nx < 0f) nx = 1f
            if (nx > 1f) nx = 0f
            if (ny < 0f) ny = 1f
            if (ny > 1f) ny = 0f
            animatedParticles[i] = p.copy(x = nx, y = ny)
        }
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height

        // Draw connections between nearby particles
        for (i in animatedParticles.indices) {
            for (j in i + 1 until animatedParticles.size) {
                val p1 = animatedParticles[i]
                val p2 = animatedParticles[j]
                val dx = (p1.x - p2.x) * w
                val dy = (p1.y - p2.y) * h
                val dist = sqrt(dx * dx + dy * dy)
                if (dist < 120.dp.toPx()) {
                    val alpha = (1f - dist / 120.dp.toPx()) * 0.15f
                    drawLine(
                        color = JarvisBlue.copy(alpha = alpha),
                        start = Offset(p1.x * w, p1.y * h),
                        end = Offset(p2.x * w, p2.y * h),
                        strokeWidth = 1f
                    )
                }
            }
        }

        // Draw particles
        for (p in animatedParticles) {
            drawCircle(
                color = p.color.copy(alpha = p.alpha),
                radius = p.size.dp.toPx(),
                center = Offset(p.x * w, p.y * h)
            )
        }
    }
}
