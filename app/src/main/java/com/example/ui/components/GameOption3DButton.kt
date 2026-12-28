package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.indication
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun GameOption3DButton(
    text: String,
    baseColor: Color,
    isPicked: Boolean = false,
    isCorrect: Boolean = false,
    enabled: Boolean = true,
    fontFamily: FontFamily = FontFamily.SansSerif,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val offsetY by animateFloatAsState(
        targetValue = if (pressed && enabled) 4f else 0f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "opt3dY"
    )

    val activeBg by animateColorAsState(
        when {
            !enabled && !isPicked -> Color(0xFFE2E8F0)
            isPicked && isCorrect -> Color(0xFF10B981)
            isPicked && !isCorrect -> Color(0xFFF43F5E)
            else -> baseColor
        },
        label = "opt3dBg"
    )
    val lipColor = if (!enabled && !isPicked) {
        Color(0xFFCBD5E1)
    } else {
        activeBg.copy(
            red = (activeBg.red * 0.72f).coerceIn(0f, 1f),
            green = (activeBg.green * 0.72f).coerceIn(0f, 1f),
            blue = (activeBg.blue * 0.72f).coerceIn(0f, 1f)
        )
    }
    val shape = RoundedCornerShape(18.dp)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = enabled,
                role = Role.Button,
                onClick = onClick
            )
    ) {
        // Alt 3D Kalın Taban
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .matchParentSize()
                .padding(top = 5.dp)
                .background(lipColor, shape)
        )
        // Üst Yüzey
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 5.dp)
                .offset(y = offsetY.dp)
                .heightIn(min = 58.dp)
                .clip(shape)
                .background(activeBg)
                .indication(
                    interactionSource = interactionSource,
                    indication = ripple(color = Color.White.copy(alpha = 0.35f))
                )
                .border(
                    2.dp,
                    if (!enabled && !isPicked) Color(0xFF94A3B8).copy(alpha = 0.4f) else Color.White.copy(alpha = 0.35f),
                    shape
                )
                .padding(horizontal = 16.dp, vertical = 14.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = text,
                fontSize = 17.sp,
                fontWeight = FontWeight.Black,
                fontFamily = fontFamily,
                color = if (!enabled && !isPicked) Color(0xFF94A3B8) else Color.White,
                textAlign = TextAlign.Center
            )
        }
    }
}
