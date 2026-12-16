package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AppConstants
import com.example.ui.screens.AppAppearanceState
import com.example.ui.theme.AmberTertiary
import com.example.ui.theme.IndigoPrimary
import kotlinx.coroutines.delay

enum class MascotSize(val dp: Dp) {
    SM(64.dp),
    MD(96.dp),
    LG(112.dp)
}

private val MOTIVATION_QUOTES = listOf(
    "Harikasın {name}! Bugün kelimeleri birlikte fethediyoruz!",
    "Yanlış yapmaktan hiç korkma {name}, her hata yeni bir bilgidir!",
    "Gözlerin kartal gibi keskin {name}, doğru kelimeleri hemen yakalıyorsun!",
    "Bana dokunduğun için teşekkürler {name}! Hazırsan yıldızları toplayalım!",
    "Türkçe kelimelerin ustası olmaya çok yakınsın {name}!",
    "Her gün biraz pratik yapmak seni süper bir kelime kâşifi yapar {name}!",
    "İpuçlarını okumayı unutma {name}, sırrı orada gizli!",
    "Süpersin {name}! Bakalım bugün kaç yıldız kazanacaksın?"
)

@Composable
fun Mascot(
    userName: String,
    onPlaySound: (() -> Unit)? = null,
    customMessage: String? = null,
    equippedCostumeId: String = AppAppearanceState.equippedCostume,
    size: MascotSize = MascotSize.MD,
    modifier: Modifier = Modifier
) {
    var isJumping by remember { mutableStateOf(false) }
    var quoteIndex by remember { mutableIntStateOf(0) }

    LaunchedEffect(isJumping) {
        if (isJumping) {
            delay(600L)
            isJumping = false
        }
    }

    val jumpOffsetY by animateDpAsState(
        targetValue = if (isJumping) (-12).dp else 0.dp,
        animationSpec = spring(dampingRatio = 0.45f, stiffness = 500f),
        label = "mascot_jump_y"
    )
    val jumpScale by animateFloatAsState(
        targetValue = if (isJumping) 1.1f else 1f,
        animationSpec = spring(dampingRatio = 0.45f, stiffness = 500f),
        label = "mascot_jump_scale"
    )
    val jumpRotation by animateFloatAsState(
        targetValue = if (isJumping) 6f else 0f,
        animationSpec = spring(dampingRatio = 0.5f, stiffness = 500f),
        label = "mascot_jump_rotate"
    )
    val wingFlapProgress by animateFloatAsState(
        targetValue = if (isJumping) 1f else 0f,
        animationSpec = tween(durationMillis = 250, easing = FastOutSlowInEasing),
        label = "mascot_wing_flap"
    )

    val sparkleTransition = rememberInfiniteTransition(label = "sparkle_pulse")
    val sparkleAlpha by sparkleTransition.animateFloat(
        initialValue = 0.45f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "sparkle_alpha"
    )

    val displayName = userName.trim().ifBlank { AppConstants.DEFAULT_PLAYER_NAME }
    val activeText = (customMessage ?: MOTIVATION_QUOTES[quoteIndex])
        .replace("{name}", displayName)

    Surface(
        shape = RoundedCornerShape(26.dp),
        color = Color.White.copy(alpha = 0.97f),
        border = BorderStroke(2.dp, Color(0xFFC7D2FE)),
        shadowElevation = 4.dp,
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Interactive Owl Avatar Button
            Box(
                modifier = Modifier
                    .size(size.dp)
                    .offset(y = jumpOffsetY)
                    .graphicsLayer(
                        scaleX = jumpScale,
                        scaleY = jumpScale,
                        rotationZ = jumpRotation
                    )
                    .semantics { contentDescription = "Bilge Baykuş ile konuş" }
                    .testTag("mascot_tap_button")
            ) {
                MascotAvatar(
                    costumeId = equippedCostumeId,
                    size = size.dp,
                    onTap = {
                        onPlaySound?.invoke()
                        isJumping = true
                        quoteIndex = (quoteIndex + 1) % MOTIVATION_QUOTES.size
                    }
                )

                // "DOKUN!" badge
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xFFFBBF24),
                    border = BorderStroke(1.dp, Color(0xFFD97706)),
                    shadowElevation = 2.dp,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .offset(x = 2.dp, y = 2.dp)
                ) {
                    Text(
                        text = "DOKUN!",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFF451A03),
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }

            // Speech content
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFFEEF2FF)
                    ) {
                        Text(
                            text = "BİLGE BAYKUŞ",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                            color = IndigoPrimary,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                        )
                    }
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = AmberTertiary,
                        modifier = Modifier
                            .size(16.dp)
                            .alpha(sparkleAlpha)
                    )
                }

                Text(
                    text = activeText,
                    style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold),
                    color = Color(0xFF1E293B)
                )
            }
        }
    }
}

@Composable
fun MascotWelcomeCard(
    playerName: String,
    equippedCostumeId: String = AppAppearanceState.equippedCostume,
    onMascotTap: () -> Unit,
    onPlayNowClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val pressOffset by animateDpAsState(
        targetValue = if (isPressed) 4.dp else 0.dp,
        animationSpec = tween(durationMillis = 70),
        label = "play_3d_press"
    )

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        color = Color.Transparent,
        shadowElevation = 4.dp
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Color(0xFF4F46E5),
                            Color(0xFF6366F1),
                            Color(0xFF0EA5E9)
                        )
                    )
                )
                .padding(16.dp)
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Mascot(
                    userName = playerName,
                    onPlaySound = onMascotTap,
                    equippedCostumeId = equippedCostumeId,
                    size = MascotSize.MD
                )

                // 3D Tactile Game Button ("border-b-4 active:translate-y-1")
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(64.dp)
                ) {
                    // Thick bottom 3D lip
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = Color(0xFFB45309),
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(top = 5.dp)
                    ) {}

                    // Top interactive button face
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = AmberTertiary,
                        border = BorderStroke(2.dp, Color(0xFFD97706)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(59.dp)
                            .offset(y = pressOffset)
                            .clip(RoundedCornerShape(22.dp))
                            .clickable(
                                interactionSource = interactionSource,
                                indication = androidx.compose.material3.ripple(),
                                onClick = onPlayNowClick
                            )
                            .testTag("play_now_button")
                    ) {
                        Row(
                            modifier = Modifier.fillMaxSize(),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PlayArrow,
                                contentDescription = null,
                                tint = Color(0xFF451A03),
                                modifier = Modifier.size(30.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Hemen Oyna",
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                color = Color(0xFF451A03)
                            )
                        }
                    }
                }
            }
        }
    }
}
