package com.example.ui.components

import android.content.Context
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.ui.screens.AppAppearanceState
import com.example.ui.screens.LocalAppAppearance
import com.example.ui.screens.LocalAppDesignPalette
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.AmberOnContainer
import com.example.ui.theme.AmberTertiary
import com.example.ui.theme.YazimKasifiTheme
import com.example.ui.theme.CorrectGreen
import com.example.ui.theme.CorrectGreenDark
import com.example.ui.theme.IndigoPrimary
import com.example.ui.theme.PinkAccent
import com.example.ui.theme.SkySecondary
import com.example.ui.theme.WrongCoral
import com.example.ui.theme.WrongCoralDark
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

private data class ConfettiParticle(
    val xRatio: Float,
    val angleRad: Float,
    val speed: Float,
    val sizeDp: Float,
    val color: Color,
    val initialRotation: Float
)

@Composable
fun FeedbackModal(
    isOpen: Boolean,
    isCorrect: Boolean,
    wrongWord: String,
    correctWord: String,
    tip: String,
    earnedStars: Int = 3,
    equippedCostumeId: String? = null,
    wrongLabel: String = "YANLIŞ YAZIM",
    correctLabel: String = "DOĞRU YAZIM",
    onContinue: () -> Unit
) {
    if (!isOpen) return

    val appearance = LocalAppAppearance.current
    val designPalette = LocalAppDesignPalette.current
    val resolvedCostumeId = equippedCostumeId ?: appearance.selectedPet

    key(correctWord, wrongWord, isCorrect) {
        val totalDurationMs = if (isCorrect) 2000L else 2600L
        var contentVisible by remember { mutableStateOf(false) }
        var hasContinued by remember { mutableStateOf(false) }
        var isPaused by remember { mutableStateOf(false) }
        var elapsedMs by remember { mutableLongStateOf(0L) }

        fun triggerContinue() {
            if (!hasContinued) {
                hasContinued = true
                onContinue()
            }
        }

        LaunchedEffect(Unit) {
            contentVisible = true
            var lastFrameTime = withFrameNanos { it }
            while (elapsedMs < totalDurationMs && !hasContinued) {
                val frameTime = withFrameNanos { it }
                val deltaMs = ((frameTime - lastFrameTime) / 1_000_000L).coerceIn(0L, 100L)
                lastFrameTime = frameTime
                if (!isPaused) {
                    elapsedMs = (elapsedMs + deltaMs).coerceAtMost(totalDurationMs)
                }
            }
            if (!hasContinued && !isPaused) {
                triggerContinue()
            }
        }

        val countdownProgress = (1f - (elapsedMs.toFloat() / totalDurationMs.toFloat())).coerceIn(0f, 1f)
        val containerBg = if (isCorrect) Color(0xFFECFDF5) else Color(0xFFFFF1F2)
        val containerBorder = if (isCorrect) Color(0xFF34D399) else Color(0xFFFB7185)
        val modalBorder = if (designPalette.buttonBorderColor != null && designPalette.buttonBorderWidth > 0.dp) {
            BorderStroke(designPalette.buttonBorderWidth.coerceAtLeast(2.5.dp), designPalette.buttonBorderColor)
        } else {
            BorderStroke(3.dp, containerBorder)
        }
        val modalShape = RoundedCornerShape(designPalette.cornerRadius.coerceIn(22.dp, 32.dp))
        val buttonShape = RoundedCornerShape(designPalette.cornerRadius)
        val buttonBorder = if (designPalette.buttonBorderColor != null && designPalette.buttonBorderWidth > 0.dp) {
            BorderStroke(designPalette.buttonBorderWidth, designPalette.buttonBorderColor)
        } else null

        Dialog(
            onDismissRequest = { triggerContinue() },
            properties = DialogProperties(
                usePlatformDefaultWidth = false,
                dismissOnBackPress = true,
                dismissOnClickOutside = false
            )
        ) {
            YazimKasifiTheme(
                typography = AppAppearanceState.buildAppTypography(appearance.selectedFontStyle)
            ) {
                ProvideTextStyle(value = TextStyle(fontFamily = designPalette.fontFamily)) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 18.dp, vertical = 24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        if (isCorrect) {
                            ConfettiBurstOverlay(
                                modifier = Modifier.fillMaxSize()
                            )
                        }

                        AnimatedVisibility(
                            visible = contentVisible,
                            enter = fadeIn(tween(180)) + scaleIn(
                                initialScale = 0.88f,
                                animationSpec = spring(dampingRatio = 0.7f, stiffness = 400f)
                            )
                        ) {
                            Surface(
                                shape = modalShape,
                                color = containerBg,
                                border = modalBorder,
                                shadowElevation = 14.dp,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .widthIn(max = 440.dp)
                                    .clickable(
                                        interactionSource = remember { MutableInteractionSource() },
                                        indication = null
                                    ) {
                                        isPaused = true
                                    }
                                    .testTag("feedback_modal")
                            ) {
                        Column(
                            modifier = Modifier.padding(22.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            if (isCorrect) {
                                CorrectHeader(earnedStars = earnedStars)
                            } else {
                                WrongHeader()
                            }

                        // Word Comparison Cards
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            if (!isCorrect) {
                                Surface(
                                    shape = RoundedCornerShape(18.dp),
                                    color = Color.White,
                                    border = BorderStroke(2.dp, Color(0xFFFECDD3)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Surface(
                                            shape = RoundedCornerShape(10.dp),
                                            color = Color(0xFFFFE4E6)
                                        ) {
                                            Text(
                                                text = wrongLabel,
                                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                                                color = WrongCoralDark,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                            )
                                        }
                                        Text(
                                            text = wrongWord,
                                            style = MaterialTheme.typography.headlineSmall.copy(
                                                textDecoration = TextDecoration.LineThrough,
                                                fontWeight = FontWeight.ExtraBold
                                            ),
                                            color = WrongCoral
                                        )
                                    }
                                }
                            }

                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = CorrectGreen,
                                border = BorderStroke(2.dp, Color(0xFF059669)),
                                shadowElevation = 4.dp,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = Color(0xFF047857).copy(alpha = 0.6f)
                                    ) {
                                        Text(
                                            text = correctLabel,
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                                            color = Color.White,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                        )
                                    }
                                    Text(
                                        text = correctWord,
                                        style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                                        color = Color.White
                                    )
                                }
                            }
                        }

                        // Tip Card
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = AmberContainer,
                            border = BorderStroke(2.dp, Color(0xFFFCD34D)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                MascotAvatar(
                                    costumeId = resolvedCostumeId,
                                    size = 50.dp
                                )
                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        text = "BİLGE BAYKUŞ'UN İPUCU",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                                        color = AmberOnContainer
                                    )
                                    Text(
                                        text = tip,
                                        style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold),
                                        color = Color(0xFF451A03)
                                    )
                                }
                            }
                        }

                        // Continue Button (>= 60dp height)
                        Button(
                            onClick = { triggerContinue() },
                            shape = buttonShape,
                            border = buttonBorder,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isCorrect) CorrectGreen else IndigoPrimary,
                                contentColor = Color.White
                            ),
                            elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(60.dp)
                                .testTag("feedback_continue_button")
                        ) {
                            Text(
                                text = "Devam Et",
                                style = MaterialTheme.typography.titleLarge.copy(fontFamily = designPalette.fontFamily)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = null,
                                modifier = Modifier.size(24.dp)
                            )
                        }

                        // Visual Countdown Bar & Pause Status
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            LinearProgressIndicator(
                                progress = { countdownProgress },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(7.dp)
                                    .clip(CircleShape)
                                    .testTag("feedback_countdown_bar"),
                                color = if (isPaused) AmberTertiary else if (isCorrect) CorrectGreen else containerBorder,
                                trackColor = Color.White.copy(alpha = 0.75f)
                            )
                            Text(
                                text = when {
                                    isPaused -> "⏸ Duraklatıldı • Hazır olunca 'Devam Et'e dokun"
                                    isCorrect -> "Otomatik geçiliyor... (Duraklatmak için karta dokun)"
                                    else -> "İpucunu oku, otomatik geçiliyor... (Duraklatmak için karta dokun)"
                                },
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = designPalette.fontFamily,
                                color = Color(0xFF475569),
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }
        }
    }
}
}
}
}


@Composable
private fun CorrectHeader(earnedStars: Int) {
    val infiniteTransition = rememberInfiniteTransition(label = "correct_bounce")
    val bounce by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(550, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "correct_bounce_scale"
    )

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Surface(
            shape = CircleShape,
            color = CorrectGreen,
            shadowElevation = 6.dp,
            modifier = Modifier.size((64 * bounce).dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = "Doğru",
                    tint = Color.White,
                    modifier = Modifier.size(40.dp)
                )
            }
        }

        Text(
            text = "Harika! Doğru Bildin!",
            style = MaterialTheme.typography.headlineMedium,
            color = CorrectGreenDark,
            textAlign = TextAlign.Center
        )

        Surface(
            shape = RoundedCornerShape(20.dp),
            color = Color(0xFFFCD34D),
            border = BorderStroke(2.dp, AmberTertiary)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Star,
                    contentDescription = null,
                    tint = Color(0xFFB45309),
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = "+$earnedStars Yıldız Kazandın!",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                    color = Color(0xFF451A03)
                )
            }
        }
    }
}

@Composable
private fun WrongHeader() {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Surface(
            shape = CircleShape,
            color = WrongCoral,
            shadowElevation = 6.dp,
            modifier = Modifier.size(64.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = "Yanlış",
                    tint = Color.White,
                    modifier = Modifier.size(38.dp)
                )
            }
        }

        Text(
            text = "Dikkat! Doğrusunu Öğrenelim",
            style = MaterialTheme.typography.headlineSmall,
            color = WrongCoralDark,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun ConfettiBurstOverlay(modifier: Modifier = Modifier) {
    val particles = remember {
        val colors = listOf(
            AmberTertiary,
            CorrectGreen,
            IndigoPrimary,
            PinkAccent,
            SkySecondary
        )
        List(36) { index ->
            ConfettiParticle(
                xRatio = Random.nextFloat(),
                angleRad = ((-140f + Random.nextFloat() * 100f) * (PI / 180f)).toFloat(),
                speed = 260f + Random.nextFloat() * 340f,
                sizeDp = 6f + Random.nextFloat() * 6f,
                color = colors[index % colors.size],
                initialRotation = Random.nextFloat() * 360f
            )
        }
    }

    var startBurst by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { startBurst = true }

    val progress by animateFloatAsState(
        targetValue = if (startBurst) 1f else 0f,
        animationSpec = tween(durationMillis = 1200, easing = LinearEasing),
        label = "confetti_progress"
    )

    Canvas(modifier = modifier) {
        if (progress >= 1f) return@Canvas
        val originY = size.height * 0.65f
        val originX = size.width * 0.5f
        val alpha = (1f - progress).coerceIn(0f, 1f)

        particles.forEach { p ->
            val distance = p.speed * progress * density
            val gravity = 280f * progress * progress * density
            val x = originX + cos(p.angleRad) * distance + (p.xRatio - 0.5f) * 80f * density * progress
            val y = originY + sin(p.angleRad) * distance + gravity
            val pxSize = p.sizeDp * density

            rotate(
                degrees = p.initialRotation + progress * 360f,
                pivot = Offset(x, y)
            ) {
                drawRect(
                    color = p.color.copy(alpha = alpha),
                    topLeft = Offset(x - pxSize / 2f, y - pxSize / 2f),
                    size = Size(pxSize, pxSize * 0.65f)
                )
            }
        }
    }
}
