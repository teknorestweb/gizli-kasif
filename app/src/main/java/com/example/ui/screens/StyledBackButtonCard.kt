package com.example.ui.screens

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class BackCardThemeSpec(
    val id: String,
    val emoji: String,
    val name: String,
    val price: Int,
    val description: String,
    val startColor: Long,
    val endColor: Long,
    val borderColor: Long,
    val shadowColor: Long,
    val textColor: Long
)

val BACK_CARD_THEMES_CATALOG = listOf(
    BackCardThemeSpec(
        "back_default",
        "🌿",
        "Zümrüt Yaprak Kartı",
        0,
        "Ferah ve doğal zümrüt yeşili klasik dönüş kartı.",
        0xFFECFDF5,
        0xFFD1FAE5,
        0xFF10B981,
        0xFF059669,
        0xFF065F46
    ),
    BackCardThemeSpec(
        "back_gold",
        "👑",
        "Kraliyet Altın Mührü",
        20,
        "Altın varak çerçeveli parlak şampiyon dönüş kartı.",
        0xFFFEF9C3,
        0xFFFDE68A,
        0xFFF59E0B,
        0xFFB45309,
        0xFF78350F
    ),
    BackCardThemeSpec(
        "back_space",
        "🚀",
        "Uzay Mekiği Kokpiti",
        25,
        "Gece mavisi yıldızlı uzay kontrol paneli kartı.",
        0xFF1E1B4B,
        0xFF312E81,
        0xFF818CF8,
        0xFF0F172A,
        0xFFFFFFFF
    ),
    BackCardThemeSpec(
        "back_candy",
        "🍬",
        "Şeker Kamışı Çerçevesi",
        30,
        "Neşeli pembe-fuşya 3D dokulu şekerleme kartı.",
        0xFFFDF2F8,
        0xFFFCE7F3,
        0xFFEC4899,
        0xFFBE185D,
        0xFF831843
    ),
    BackCardThemeSpec(
        "back_pirate",
        "🏴‍☠️",
        "Korsan Hazine Haritası",
        35,
        "Antik parşömen dokulu ve pusulalı macera kartı.",
        0xFFFFFBEB,
        0xFFFED7AA,
        0xFFD97706,
        0xFF92400E,
        0xFF7C2D12
    ),
    BackCardThemeSpec(
        "back_hero",
        "⚡",
        "Süper Kahraman Kalkanı",
        40,
        "Güçlü kırmızı-lacivert metalik zırh dönüş kartı.",
        0xFF1E3A8A,
        0xFF991B1B,
        0xFFEF4444,
        0xFF172554,
        0xFFFFFFFF
    ),
    BackCardThemeSpec(
        "back_rainbow",
        "🌈",
        "Gökkuşağı Kristali",
        45,
        "Çok renkli prizma geçişli sihirli kristal kart.",
        0xFFE0F2FE,
        0xFFFCE7F3,
        0xFF8B5CF6,
        0xFF6D28D9,
        0xFF3B0764
    ),
    BackCardThemeSpec(
        "back_dragon",
        "🐉",
        "Ejderha Pulu Zırhı",
        50,
        "Mor ve altın işlemeli efsanevi ejderha dönüş kartı.",
        0xFF3B0764,
        0xFF581C87,
        0xFFFACC15,
        0xFF2E1065,
        0xFFFEF08A
    )
)

@Composable
fun StyledBackButtonCard(
    styleId: String = LocalAppAppearance.current.selectedBackCardStyle,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    fontFamily: FontFamily = LocalAppDesignPalette.current.fontFamily
) {
    val designPalette = LocalAppDesignPalette.current
    val spec = remember(styleId) {
        BACK_CARD_THEMES_CATALOG.find { it.id == styleId } ?: BACK_CARD_THEMES_CATALOG.first()
    }
    var pressed by remember { mutableStateOf(false) }
    val offsetY by animateFloatAsState(
        targetValue = if (pressed) 3.5f else 0f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "backPress"
    )
    val shape = RoundedCornerShape(designPalette.cornerRadius.coerceIn(14.dp, 26.dp))
    val txtColor = Color(spec.textColor)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(bottom = 5.dp)
            .pointerInput(styleId, onClick) {
                detectTapGestures(
                    onPress = {
                        pressed = true
                        val ok = tryAwaitRelease()
                        pressed = false
                        if (ok) onClick()
                    }
                )
            }
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .matchParentSize()
                .offset(y = 4.5.dp)
                .background(Color(spec.shadowColor), shape)
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 52.dp)
                .offset(y = offsetY.dp)
                .clip(shape)
                .background(
                    Brush.horizontalGradient(
                        listOf(Color(spec.startColor), Color(spec.endColor))
                    )
                )
                .border(2.5.dp, Color(spec.borderColor), shape)
                .padding(horizontal = 16.dp, vertical = 13.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Geri",
                tint = txtColor
            )
            Spacer(Modifier.width(10.dp))
            Text(
                text = label,
                fontSize = 15.sp,
                fontWeight = FontWeight.Black,
                fontFamily = fontFamily,
                color = txtColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Spacer(Modifier.width(8.dp))
            Text(text = spec.emoji, fontSize = 22.sp)
        }
    }
}
