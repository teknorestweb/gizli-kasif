package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import com.example.ui.screens.AppAppearanceState
import com.example.ui.screens.PREMIUM_THEMES
import kotlin.math.sin

@Composable
fun JoyfulBackground(
    themeId: String = AppAppearanceState.equippedTheme,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val activeOption = PREMIUM_THEMES.find { it.id == themeId } ?: AppAppearanceState.getActiveThemeOption()
    val gradientColors = activeOption.gradientColors
    val bubbleColor = activeOption.bubbleColor.copy(alpha = 0.16f)

    val infiniteTransition = rememberInfiniteTransition(label = "bgAnim")
    val phase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 6.283f,
        animationSpec = infiniteRepeatable(
            animation = tween(9000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "bgPhase"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(gradientColors))
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val points = listOf(
                Triple(0.15f, 0.14f, 46f),
                Triple(0.84f, 0.22f, 58f),
                Triple(0.22f, 0.52f, 38f),
                Triple(0.80f, 0.65f, 52f),
                Triple(0.48f, 0.85f, 64f)
            )
            points.forEachIndexed { idx, (rx, ry, rad) ->
                val dy = sin(phase + idx * 1.2f) * 18f
                val dx = sin(phase * 0.7f + idx) * 12f
                drawCircle(
                    color = bubbleColor,
                    radius = rad * density,
                    center = Offset(w * rx + dx * density, h * ry + dy * density)
                )
            }
        }
        content()
    }
}
