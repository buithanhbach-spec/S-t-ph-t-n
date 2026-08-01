package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Composable
fun EqualizerVisualizer(
    isPlaying: Boolean,
    modifier: Modifier = Modifier,
    barCount: Int = 12
) {
    val transition = rememberInfiniteTransition(label = "equalizer")

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(56.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.Bottom
    ) {
        val barColors = listOf(
            Color(0xFFFF4081),
            Color(0xFF7C4DFF),
            Color(0xFF536DFE),
            Color(0xFF00E5FF),
            Color(0xFF1DE9B6),
            Color(0xFF00E676),
            Color(0xFFFFEA00),
            Color(0xFFFF9100)
        )

        for (i in 0 until barCount) {
            val duration = 300 + (i * 70) % 400
            val targetHeight by transition.animateFloat(
                initialValue = 0.15f,
                targetValue = if (isPlaying) 0.95f else 0.15f,
                animationSpec = infiniteRepeatable(
                    animation = tween(durationMillis = duration, easing = LinearEasing),
                    repeatMode = RepeatMode.Reverse
                ),
                label = "bar_$i"
            )

            val currentHeightFraction = if (isPlaying) targetHeight else 0.15f
            val barColor = barColors[i % barColors.size]

            Box(
                modifier = Modifier
                    .width(10.dp)
                    .fillMaxHeight(currentHeightFraction)
                    .clip(RoundedCornerShape(6.dp))
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                barColor,
                                barColor.copy(alpha = 0.6f)
                            )
                        )
                    )
            )
        }
    }
}
