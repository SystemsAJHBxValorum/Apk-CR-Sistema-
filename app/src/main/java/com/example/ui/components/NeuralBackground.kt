package com.example.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import kotlinx.coroutines.isActive
import kotlin.random.Random

data class Particle(
    var x: Float,
    var y: Float,
    var vx: Float,
    var vy: Float,
    val radius: Float
)

@Composable
fun NeuralBackground(
    modifier: Modifier = Modifier,
    particleColor: Color = Color(0x22006C4C), // Light soft green with low alpha
    lineColor: Color = Color(0x0E006C4C)      // Ultra soft green connector line
) {
    val particles = remember {
        mutableStateListOf<Particle>().apply {
            repeat(25) {
                add(
                    Particle(
                        x = Random.nextFloat(),
                        y = Random.nextFloat(),
                        vx = (Random.nextFloat() - 0.5f) * 0.003f,
                        vy = (Random.nextFloat() - 0.5f) * 0.003f,
                        radius = Random.nextFloat() * 6f + 4f
                    )
                )
            }
        }
    }

    // High performance frame tick loop and update state
    val infiniteTransition = rememberInfiniteTransition(label = "neural_background")
    val tick by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ), label = "tick"
    )

    // Side effect to update positions of coordinates within [0.0 - 1.0] bounds
    LaunchedEffect(tick) {
        val size = particles.size
        for (i in 0 until size) {
            val p = particles[i]
            var nx = p.x + p.vx
            var ny = p.y + p.vy

            // Bounce on wall bounds
            if (nx < 0f || nx > 1f) p.vx = -p.vx
            if (ny < 0f || ny > 1f) p.vy = -p.vy

            p.x = nx.coerceIn(0f, 1f)
            p.y = ny.coerceIn(0f, 1f)
        }
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        val width = size.width
        val height = size.height

        // Draw particle node lines
        for (i in 0 until particles.size) {
            val p1 = particles[i]
            val x1 = p1.x * width
            val y1 = p1.y * height

            for (j in i + 1 until particles.size) {
                val p2 = particles[j]
                val x2 = p2.x * width
                val y2 = p2.y * height

                // Compute squared distance
                val dx = x1 - x2
                val dy = y1 - y2
                val dist = kotlin.math.sqrt(dx * dx + dy * dy)

                // Draw connecting edge if neighbors
                if (dist < 180f) {
                    val alphaRatio = (1f - (dist / 180f)).coerceIn(0f, 1f)
                    drawLine(
                        color = lineColor.copy(alpha = lineColor.alpha * alphaRatio),
                        start = Offset(x1, y1),
                        end = Offset(x2, y2),
                        strokeWidth = 2f
                    )
                }
            }
        }

        // Draw node circles
        particles.forEach { p ->
            drawCircle(
                color = particleColor,
                radius = p.radius,
                center = Offset(p.x * width, p.y * height)
            )
        }
    }
}
