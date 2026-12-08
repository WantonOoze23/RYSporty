package com.tyshko.rysporty.feature.landing

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import com.tyshko.rysporty.ui.theme.AccentBlue
import com.tyshko.rysporty.ui.theme.AccentCyan
import com.tyshko.rysporty.ui.theme.AccentGreen
import com.tyshko.rysporty.ui.theme.AccentOrange
import com.tyshko.rysporty.ui.theme.AccentViolet
import com.tyshko.rysporty.ui.theme.AccentYellow
import kotlin.math.sin
import kotlin.random.Random

private class Bubble(
    val x: Float,
    val radiusDp: Float,
    val speed: Float,
    val startOffset: Float,
    val wobbleDp: Float,
    val wobbleSpeed: Float,
    val phase: Float,
    val color: Color,
    val alpha: Float
)

private val bubbleColors = listOf(AccentOrange, AccentYellow, AccentBlue, AccentCyan, AccentGreen, AccentViolet)

private fun randomBubble(random: Random) = Bubble(
    x = random.nextFloat(),
    radiusDp = 6f + random.nextFloat() * 34f,
    speed = 0.04f + random.nextFloat() * 0.08f,
    startOffset = random.nextFloat(),
    wobbleDp = 6f + random.nextFloat() * 18f,
    wobbleSpeed = 0.6f + random.nextFloat() * 1.2f,
    phase = random.nextFloat() * 6.28f,
    color = bubbleColors[random.nextInt(bubbleColors.size)],
    alpha = 0.10f + random.nextFloat() * 0.22f
)

/** Plain translucent accent circles that endlessly float up with a slight sideways wobble. */
@Composable
fun BubblesBackground(modifier: Modifier = Modifier, count: Int = 28) {
    val bubbles = remember { List(count) { randomBubble(Random(it * 31 + 7)) } }
    var time by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(Unit) {
        val start = withFrameNanos { it }
        while (true) {
            withFrameNanos { now -> time = (now - start) / 1_000_000_000f }
        }
    }

    Canvas(modifier) {
        bubbles.forEach { bubble ->
            val radius = bubble.radiusDp * density
            // progress 0 → bubble below the bottom edge, 1 → above the top edge
            val progress = (bubble.startOffset + time * bubble.speed) % 1f
            val travel = size.height + radius * 4
            val y = size.height + radius * 2 - progress * travel
            val x = size.width * bubble.x + sin(time * bubble.wobbleSpeed + bubble.phase) * bubble.wobbleDp * density
            val center = Offset(x, y)
            drawCircle(color = bubble.color.copy(alpha = bubble.alpha), radius = radius, center = center)
        }
    }
}
