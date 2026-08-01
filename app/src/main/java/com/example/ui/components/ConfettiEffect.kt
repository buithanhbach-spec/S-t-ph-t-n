package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import kotlin.random.Random

data class ConfettiParticle(
    val x: Float,
    val y: Float,
    val size: Float,
    val color: Color,
    val vx: Float,
    val vy: Float,
    val rotation: Float
)

@Composable
fun ConfettiEffect(
    isVisible: Boolean,
    modifier: Modifier = Modifier
) {
    if (!isVisible) return

    val progress = remember { Animatable(0f) }

    val particles = remember {
        val colors = listOf(
            Color(0xFFFF1744), Color(0xFFD500F9), Color(0xFF651FFF),
            Color(0xFF3D5AFE), Color(0xFF00E5FF), Color(0xFF1DE9B6),
            Color(0xFF00E676), Color(0xFFFFEA00), Color(0xFFFF9100)
        )
        List(70) {
            ConfettiParticle(
                x = 0.5f,
                y = 0.4f,
                size = Random.nextFloat() * 18f + 12f,
                color = colors[Random.nextInt(colors.size)],
                vx = (Random.nextFloat() - 0.5f) * 1.8f,
                vy = -Random.nextFloat() * 1.5f - 0.5f,
                rotation = Random.nextFloat() * 360f
            )
        }
    }

    LaunchedEffect(isVisible) {
        progress.snapTo(0f)
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 1800, easing = LinearEasing)
        )
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        val p = progress.value
        val canvasWidth = size.width
        val canvasHeight = size.height

        particles.forEach { particle ->
            val px = (particle.x + particle.vx * p) * canvasWidth
            val py = (particle.y + particle.vy * p + 1.2f * p * p) * canvasHeight
            val alpha = (1f - p).coerceIn(0f, 1f)

            drawRect(
                color = particle.color.copy(alpha = alpha),
                topLeft = Offset(px, py),
                size = Size(particle.size, particle.size)
            )
        }
    }
}
