package com.example.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay

@Composable
fun MascotAvatar(
    costumeId: String,
    size: Dp = 96.dp,
    onTap: (() -> Unit)? = null
) {
    val infiniteTransition = rememberInfiniteTransition(label = "petBounce")
    val floatOffset by infiniteTransition.animateFloat(
        initialValue = -2.5f,
        targetValue = 2.5f,
        animationSpec = infiniteRepeatable(
            animation = tween(1300, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "floatY"
    )

    var tapped by remember { mutableStateOf(false) }
    val tapScale by animateFloatAsState(if (tapped) 1.15f else 1f, label = "tapScale")

    LaunchedEffect(tapped) {
        if (tapped) {
            delay(250)
            tapped = false
        }
    }

    val (bgGradient, ringColors) = when (costumeId) {
        "kitten" -> listOf(Color(0xFFFFF1F2), Color(0xFFFCE7F3)) to listOf(Color(0xFFF472B6), Color(0xFFDB2777))
        "bunny" -> listOf(Color(0xFFF5F3FF), Color(0xFFEDE9FE)) to listOf(Color(0xFFA78BFA), Color(0xFF7C3AED))
        "puppy" -> listOf(Color(0xFFFEF3C7), Color(0xFFFFEDD5)) to listOf(Color(0xFFFBBF24), Color(0xFFD97706))
        "panda" -> listOf(Color(0xFFECFDF5), Color(0xFFD1FAE5)) to listOf(Color(0xFF34D399), Color(0xFF059669))
        "fox" -> listOf(Color(0xFFFFF7ED), Color(0xFFFFEDD5)) to listOf(Color(0xFFFB923C), Color(0xFFEA580C))
        "bear" -> listOf(Color(0xFFFEF9C3), Color(0xFFFEF3C7)) to listOf(Color(0xFFD97706), Color(0xFF92400E))
        "lion" -> listOf(Color(0xFFFEF3C7), Color(0xFFFDE68A)) to listOf(Color(0xFFF59E0B), Color(0xFFB45309))
        else -> listOf(Color(0xFFEEF2FF), Color(0xFFE0E7FF)) to listOf(Color(0xFF818CF8), Color(0xFF4F46E5))
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(size)
            .scale(tapScale)
            .clip(CircleShape)
            .background(Brush.verticalGradient(bgGradient))
            .border(3.dp, Brush.linearGradient(ringColors), CircleShape)
            .then(
                if (onTap != null) {
                    Modifier.clickable {
                        tapped = true
                        onTap()
                    }
                } else Modifier
            )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = this.size.width
            val h = this.size.height
            val cx = w / 2f
            val cy = h / 2f + floatOffset

            when (costumeId) {
                // 1) POFUDUK KEDİ YAVRUSU
                "kitten" -> {
                    val fur = Color(0xFFFDBA74)
                    val innerEar = Color(0xFFF472B6)
                    val leftEar = Path().apply {
                        moveTo(cx - w * 0.28f, cy - h * 0.06f)
                        lineTo(cx - w * 0.24f, cy - h * 0.34f)
                        lineTo(cx - w * 0.06f, cy - h * 0.18f)
                        close()
                    }
                    val rightEar = Path().apply {
                        moveTo(cx + w * 0.28f, cy - h * 0.06f)
                        lineTo(cx + w * 0.24f, cy - h * 0.34f)
                        lineTo(cx + w * 0.06f, cy - h * 0.18f)
                        close()
                    }
                    drawPath(leftEar, fur)
                    drawPath(rightEar, fur)
                    drawCircle(innerEar, radius = w * 0.045f, center = Offset(cx - w * 0.19f, cy - h * 0.20f))
                    drawCircle(innerEar, radius = w * 0.045f, center = Offset(cx + w * 0.19f, cy - h * 0.20f))

                    // Kafa
                    drawOval(fur, topLeft = Offset(cx - w * 0.30f, cy - h * 0.20f), size = Size(w * 0.60f, h * 0.52f))
                    // Alın Çizgileri
                    drawLine(Color(0xFFEA580C), Offset(cx, cy - h * 0.19f), Offset(cx, cy - h * 0.11f), strokeWidth = 3f, cap = StrokeCap.Round)
                    drawLine(Color(0xFFEA580C), Offset(cx - w * 0.06f, cy - h * 0.18f), Offset(cx - w * 0.05f, cy - h * 0.12f), strokeWidth = 2.5f, cap = StrokeCap.Round)
                    drawLine(Color(0xFFEA580C), Offset(cx + w * 0.06f, cy - h * 0.18f), Offset(cx + w * 0.05f, cy - h * 0.12f), strokeWidth = 2.5f, cap = StrokeCap.Round)

                    // Pembe Yanaklar
                    drawCircle(Color(0xFFF9A8D4).copy(alpha = 0.7f), radius = w * 0.055f, center = Offset(cx - w * 0.19f, cy + h * 0.08f))
                    drawCircle(Color(0xFFF9A8D4).copy(alpha = 0.7f), radius = w * 0.055f, center = Offset(cx + w * 0.19f, cy + h * 0.08f))

                    // Parlak Gözler
                    drawCircle(Color(0xFF1E1B4B), radius = w * 0.062f, center = Offset(cx - w * 0.12f, cy - h * 0.02f))
                    drawCircle(Color(0xFF1E1B4B), radius = w * 0.062f, center = Offset(cx + w * 0.12f, cy - h * 0.02f))
                    drawCircle(Color.White, radius = w * 0.024f, center = Offset(cx - w * 0.135f, cy - h * 0.04f))
                    drawCircle(Color.White, radius = w * 0.024f, center = Offset(cx + w * 0.105f, cy - h * 0.04f))

                    // Pembe Burun & Bıyıklar
                    drawOval(Color(0xFFEC4899), topLeft = Offset(cx - w * 0.035f, cy + h * 0.04f), size = Size(w * 0.07f, h * 0.045f))
                    drawLine(Color(0xFF7C2D12), Offset(cx - w * 0.34f, cy + h * 0.05f), Offset(cx - w * 0.20f, cy + h * 0.07f), strokeWidth = 2.5f, cap = StrokeCap.Round)
                    drawLine(Color(0xFF7C2D12), Offset(cx - w * 0.33f, cy + h * 0.11f), Offset(cx - w * 0.20f, cy + h * 0.10f), strokeWidth = 2.5f, cap = StrokeCap.Round)
                    drawLine(Color(0xFF7C2D12), Offset(cx + w * 0.20f, cy + h * 0.07f), Offset(cx + w * 0.34f, cy + h * 0.05f), strokeWidth = 2.5f, cap = StrokeCap.Round)
                    drawLine(Color(0xFF7C2D12), Offset(cx + w * 0.20f, cy + h * 0.10f), Offset(cx + w * 0.33f, cy + h * 0.11f), strokeWidth = 2.5f, cap = StrokeCap.Round)
                }

                // 2) UZUN KULAKLI TAVŞAN YAVRUSU
                "bunny" -> {
                    val whiteFur = Color(0xFFFFFFFF)
                    val borderFur = Color(0xFFD8B4FE)
                    val pinkInner = Color(0xFFF9A8D4)

                    // Uzun Kulaklar
                    drawOval(whiteFur, topLeft = Offset(cx - w * 0.21f, cy - h * 0.44f), size = Size(w * 0.14f, h * 0.34f))
                    drawOval(whiteFur, topLeft = Offset(cx + w * 0.07f, cy - h * 0.44f), size = Size(w * 0.14f, h * 0.34f))
                    drawOval(pinkInner, topLeft = Offset(cx - w * 0.18f, cy - h * 0.39f), size = Size(w * 0.08f, h * 0.24f))
                    drawOval(pinkInner, topLeft = Offset(cx + w * 0.10f, cy - h * 0.39f), size = Size(w * 0.08f, h * 0.24f))

                    // Kafa
                    drawOval(whiteFur, topLeft = Offset(cx - w * 0.28f, cy - h * 0.16f), size = Size(w * 0.56f, h * 0.50f))
                    drawOval(borderFur, topLeft = Offset(cx - w * 0.28f, cy - h * 0.16f), size = Size(w * 0.56f, h * 0.50f), style = Stroke(width = 3f))

                    // Gözler
                    drawCircle(Color(0xFF3B0764), radius = w * 0.058f, center = Offset(cx - w * 0.11f, cy + h * 0.01f))
                    drawCircle(Color(0xFF3B0764), radius = w * 0.058f, center = Offset(cx + w * 0.11f, cy + h * 0.01f))
                    drawCircle(Color.White, radius = w * 0.022f, center = Offset(cx - w * 0.125f, cy - h * 0.01f))
                    drawCircle(Color.White, radius = w * 0.022f, center = Offset(cx + w * 0.095f, cy - h * 0.01f))

                    // Yanaklar & Burun & Tavşan Dişi
                    drawCircle(pinkInner.copy(alpha = 0.75f), radius = w * 0.05f, center = Offset(cx - w * 0.18f, cy + h * 0.11f))
                    drawCircle(pinkInner.copy(alpha = 0.75f), radius = w * 0.05f, center = Offset(cx + w * 0.18f, cy + h * 0.11f))
                    drawCircle(Color(0xFFEC4899), radius = w * 0.032f, center = Offset(cx, cy + h * 0.09f))
                    drawRoundRect(
                        Color.White,
                        topLeft = Offset(cx - w * 0.035f, cy + h * 0.14f),
                        size = Size(w * 0.07f, h * 0.055f),
                        cornerRadius = CornerRadius(6f, 6f)
                    )
                    drawRoundRect(
                        Color(0xFFCBD5E1),
                        topLeft = Offset(cx - w * 0.035f, cy + h * 0.14f),
                        size = Size(w * 0.07f, h * 0.055f),
                        cornerRadius = CornerRadius(6f, 6f),
                        style = Stroke(width = 2f)
                    )
                }

                // 3) NEŞELİ KÖPEK YAVRUSU
                "puppy" -> {
                    val bodyBrown = Color(0xFFFDE68A)
                    val earBrown = Color(0xFF92400E)
                    // Düşük Yumuşak Kulaklar
                    drawOval(earBrown, topLeft = Offset(cx - w * 0.36f, cy - h * 0.12f), size = Size(w * 0.16f, h * 0.34f))
                    drawOval(earBrown, topLeft = Offset(cx + w * 0.20f, cy - h * 0.12f), size = Size(w * 0.16f, h * 0.34f))
                    // Kafa & Göz Beneği
                    drawOval(bodyBrown, topLeft = Offset(cx - w * 0.28f, cy - h * 0.20f), size = Size(w * 0.56f, h * 0.54f))
                    drawCircle(earBrown.copy(alpha = 0.85f), radius = w * 0.10f, center = Offset(cx + w * 0.12f, cy - h * 0.02f))
                    // Gözler
                    drawCircle(Color(0xFF1E1B4B), radius = w * 0.058f, center = Offset(cx - w * 0.11f, cy - h * 0.02f))
                    drawCircle(Color(0xFF1E1B4B), radius = w * 0.058f, center = Offset(cx + w * 0.11f, cy - h * 0.02f))
                    drawCircle(Color.White, radius = w * 0.022f, center = Offset(cx - w * 0.125f, cy - h * 0.04f))
                    drawCircle(Color.White, radius = w * 0.022f, center = Offset(cx + w * 0.095f, cy - h * 0.04f))
                    // Burun & Sevimli Pembe Dil
                    drawOval(Color(0xFF1E293B), topLeft = Offset(cx - w * 0.05f, cy + h * 0.06f), size = Size(w * 0.10f, h * 0.065f))
                    drawRoundRect(
                        Color(0xFFFB7185),
                        topLeft = Offset(cx - w * 0.04f, cy + h * 0.15f),
                        size = Size(w * 0.08f, h * 0.08f),
                        cornerRadius = CornerRadius(12f, 12f)
                    )
                }

                // 4) MİNİK PANDA YAVRUSU
                "panda" -> {
                    val black = Color(0xFF1E293B)
                    // Kulaklar
                    drawCircle(black, radius = w * 0.10f, center = Offset(cx - w * 0.22f, cy - h * 0.20f))
                    drawCircle(black, radius = w * 0.10f, center = Offset(cx + w * 0.22f, cy - h * 0.20f))
                    // Beyaz Kafa
                    drawOval(Color.White, topLeft = Offset(cx - w * 0.29f, cy - h * 0.20f), size = Size(w * 0.58f, h * 0.54f))
                    drawOval(Color(0xFFCBD5E1), topLeft = Offset(cx - w * 0.29f, cy - h * 0.20f), size = Size(w * 0.58f, h * 0.54f), style = Stroke(width = 3f))
                    // Siyah Göz Halkaları
                    drawOval(black, topLeft = Offset(cx - w * 0.21f, cy - h * 0.10f), size = Size(w * 0.16f, h * 0.18f))
                    drawOval(black, topLeft = Offset(cx + w * 0.05f, cy - h * 0.10f), size = Size(w * 0.16f, h * 0.18f))
                    // Parlak Gözler & Pembe Yanaklar
                    drawCircle(Color.White, radius = w * 0.042f, center = Offset(cx - w * 0.12f, cy - h * 0.02f))
                    drawCircle(Color.White, radius = w * 0.042f, center = Offset(cx + w * 0.12f, cy - h * 0.02f))
                    drawCircle(black, radius = w * 0.022f, center = Offset(cx - w * 0.12f, cy - h * 0.02f))
                    drawCircle(black, radius = w * 0.022f, center = Offset(cx + w * 0.12f, cy - h * 0.02f))
                    drawCircle(Color(0xFFF9A8D4).copy(alpha = 0.75f), radius = w * 0.048f, center = Offset(cx - w * 0.19f, cy + h * 0.12f))
                    drawCircle(Color(0xFFF9A8D4).copy(alpha = 0.75f), radius = w * 0.048f, center = Offset(cx + w * 0.19f, cy + h * 0.12f))
                    drawOval(black, topLeft = Offset(cx - w * 0.045f, cy + h * 0.08f), size = Size(w * 0.09f, h * 0.055f))
                }

                // 5) TATLI TİLKİ YAVRUSU
                "fox" -> {
                    val orange = Color(0xFFF97316)
                    val darkTip = Color(0xFF431407)
                    val leftEar = Path().apply {
                        moveTo(cx - w * 0.29f, cy - h * 0.04f)
                        lineTo(cx - w * 0.23f, cy - h * 0.35f)
                        lineTo(cx - w * 0.05f, cy - h * 0.18f)
                        close()
                    }
                    val rightEar = Path().apply {
                        moveTo(cx + w * 0.29f, cy - h * 0.04f)
                        lineTo(cx + w * 0.23f, cy - h * 0.35f)
                        lineTo(cx + w * 0.05f, cy - h * 0.18f)
                        close()
                    }
                    drawPath(leftEar, orange)
                    drawPath(rightEar, orange)
                    drawCircle(darkTip, radius = w * 0.035f, center = Offset(cx - w * 0.22f, cy - h * 0.27f))
                    drawCircle(darkTip, radius = w * 0.035f, center = Offset(cx + w * 0.22f, cy - h * 0.27f))
                    drawOval(orange, topLeft = Offset(cx - w * 0.30f, cy - h * 0.20f), size = Size(w * 0.60f, h * 0.52f))
                    // Beyaz Alt Yanaklar
                    drawOval(Color.White, topLeft = Offset(cx - w * 0.26f, cy + h * 0.02f), size = Size(w * 0.26f, h * 0.26f))
                    drawOval(Color.White, topLeft = Offset(cx, cy + h * 0.02f), size = Size(w * 0.26f, h * 0.26f))
                    drawCircle(Color(0xFF1E1B4B), radius = w * 0.055f, center = Offset(cx - w * 0.11f, cy - h * 0.02f))
                    drawCircle(Color(0xFF1E1B4B), radius = w * 0.055f, center = Offset(cx + w * 0.11f, cy - h * 0.02f))
                    drawCircle(Color.White, radius = w * 0.02f, center = Offset(cx - w * 0.12f, cy - h * 0.04f))
                    drawCircle(Color.White, radius = w * 0.02f, center = Offset(cx + w * 0.10f, cy - h * 0.04f))
                    drawCircle(darkTip, radius = w * 0.038f, center = Offset(cx, cy + h * 0.11f))
                }

                // 6) SEVİMLİ AYICIK YAVRUSU
                "bear" -> {
                    val fur = Color(0xFFB45309)
                    val snout = Color(0xFFFDE68A)
                    drawCircle(fur, radius = w * 0.10f, center = Offset(cx - w * 0.22f, cy - h * 0.20f))
                    drawCircle(fur, radius = w * 0.10f, center = Offset(cx + w * 0.22f, cy - h * 0.20f))
                    drawCircle(snout, radius = w * 0.05f, center = Offset(cx - w * 0.22f, cy - h * 0.20f))
                    drawCircle(snout, radius = w * 0.05f, center = Offset(cx + w * 0.22f, cy - h * 0.20f))
                    drawOval(fur, topLeft = Offset(cx - w * 0.29f, cy - h * 0.20f), size = Size(w * 0.58f, h * 0.54f))
                    drawOval(snout, topLeft = Offset(cx - w * 0.14f, cy + h * 0.03f), size = Size(w * 0.28f, h * 0.22f))
                    drawCircle(Color(0xFF1E1B4B), radius = w * 0.055f, center = Offset(cx - w * 0.11f, cy - h * 0.03f))
                    drawCircle(Color(0xFF1E1B4B), radius = w * 0.055f, center = Offset(cx + w * 0.11f, cy - h * 0.03f))
                    drawCircle(Color.White, radius = w * 0.02f, center = Offset(cx - w * 0.12f, cy - h * 0.05f))
                    drawCircle(Color.White, radius = w * 0.02f, center = Offset(cx + w * 0.10f, cy - h * 0.05f))
                    drawOval(Color(0xFF451A03), topLeft = Offset(cx - w * 0.045f, cy + h * 0.06f), size = Size(w * 0.09f, h * 0.06f))
                }

                // 7) KRAL ASLAN YAVRUSU
                "lion" -> {
                    val mane = Color(0xFFD97706)
                    val face = Color(0xFFFCD34D)
                    drawCircle(mane, radius = w * 0.36f, center = Offset(cx, cy + h * 0.04f))
                    drawOval(face, topLeft = Offset(cx - w * 0.25f, cy - h * 0.16f), size = Size(w * 0.50f, h * 0.46f))
                    drawOval(Color(0xFFFEF3C7), topLeft = Offset(cx - w * 0.13f, cy + h * 0.04f), size = Size(w * 0.26f, h * 0.19f))
                    drawCircle(Color(0xFF1E1B4B), radius = w * 0.052f, center = Offset(cx - w * 0.10f, cy - h * 0.02f))
                    drawCircle(Color(0xFF1E1B4B), radius = w * 0.052f, center = Offset(cx + w * 0.10f, cy - h * 0.02f))
                    drawCircle(Color.White, radius = w * 0.02f, center = Offset(cx - w * 0.11f, cy - h * 0.04f))
                    drawCircle(Color.White, radius = w * 0.02f, center = Offset(cx + w * 0.09f, cy - h * 0.04f))
                    drawOval(Color(0xFF78350F), topLeft = Offset(cx - w * 0.04f, cy + h * 0.06f), size = Size(w * 0.08f, h * 0.055f))
                }

                // 0) VARSAYILAN: BİLGE BAYKUŞ YAVRUSU
                else -> {
                    val leftEar = Path().apply {
                        moveTo(cx - w * 0.24f, cy - h * 0.14f)
                        lineTo(cx - w * 0.18f, cy - h * 0.34f)
                        lineTo(cx - w * 0.06f, cy - h * 0.18f)
                        close()
                    }
                    val rightEar = Path().apply {
                        moveTo(cx + w * 0.24f, cy - h * 0.14f)
                        lineTo(cx + w * 0.18f, cy - h * 0.34f)
                        lineTo(cx + w * 0.06f, cy - h * 0.18f)
                        close()
                    }
                    drawPath(leftEar, color = Color(0xFF4F46E5))
                    drawPath(rightEar, color = Color(0xFF4F46E5))
                    drawOval(Color(0xFF4338CA), topLeft = Offset(cx - w * 0.36f, cy - h * 0.04f), size = Size(w * 0.16f, h * 0.34f))
                    drawOval(Color(0xFF4338CA), topLeft = Offset(cx + w * 0.20f, cy - h * 0.04f), size = Size(w * 0.16f, h * 0.34f))
                    drawOval(Color(0xFF6366F1), topLeft = Offset(cx - w * 0.28f, cy - h * 0.22f), size = Size(w * 0.56f, h * 0.62f))
                    drawOval(Color(0xFFE0E7FF), topLeft = Offset(cx - w * 0.19f, cy + h * 0.02f), size = Size(w * 0.38f, h * 0.34f))
                    val eyeRadius = w * 0.105f
                    val leftEyeCenter = Offset(cx - w * 0.115f, cy - h * 0.06f)
                    val rightEyeCenter = Offset(cx + w * 0.115f, cy - h * 0.06f)
                    drawCircle(Color.White, radius = eyeRadius, center = leftEyeCenter)
                    drawCircle(Color.White, radius = eyeRadius, center = rightEyeCenter)
                    drawCircle(Color(0xFF312E81), radius = eyeRadius, center = leftEyeCenter, style = Stroke(width = 3f))
                    drawCircle(Color(0xFF312E81), radius = eyeRadius, center = rightEyeCenter, style = Stroke(width = 3f))
                    drawCircle(Color(0xFF1E1B4B), radius = eyeRadius * 0.48f, center = leftEyeCenter)
                    drawCircle(Color(0xFF1E1B4B), radius = eyeRadius * 0.48f, center = rightEyeCenter)
                    drawCircle(Color.White, radius = eyeRadius * 0.18f, center = Offset(leftEyeCenter.x + 3f, leftEyeCenter.y - 3f))
                    drawCircle(Color.White, radius = eyeRadius * 0.18f, center = Offset(rightEyeCenter.x + 3f, rightEyeCenter.y - 3f))
                    val beak = Path().apply {
                        moveTo(cx - w * 0.05f, cy + h * 0.02f)
                        lineTo(cx + w * 0.05f, cy + h * 0.02f)
                        lineTo(cx, cy + h * 0.11f)
                        close()
                    }
                    drawPath(beak, color = Color(0xFFF59E0B))
                }
            }
        }
    }
}
