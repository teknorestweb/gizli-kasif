package com.example.ui.screens

import android.content.Context
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.SoundType
import com.example.ui.components.VersionFooter

data class OwlCostumeItem(
    val id: String,
    val name: String,
    val badgeIcon: String,
    val price: Int,
    val accentColor: Color
)

data class AppThemeItem(
    val id: String,
    val name: String,
    val icon: String,
    val price: Int,
    val previewColors: List<Color>
)

val OWL_COSTUMES = listOf(
    OwlCostumeItem("default", "Klasik Bilge Baykuş", "🦉", 0, Color(0xFF6366F1)),
    OwlCostumeItem("glasses", "Süper Gözlük", "🕶️", 15, Color(0xFF0EA5E9)),
    OwlCostumeItem("astronaut", "Uzay Kaskı", "🧑‍🚀", 30, Color(0xFF3B82F6)),
    OwlCostumeItem("wizard", "Sihirbaz Şapkası", "🧙‍♂️", 50, Color(0xFF8B5CF6)),
    OwlCostumeItem("hero", "Kahraman Maskesi", "🦸‍♂️", 75, Color(0xFFEC4899)),
    OwlCostumeItem("crown", "Altın Kral Tacı", "👑", 100, Color(0xFFF59E0B))
)

val APP_THEMES = listOf(
    AppThemeItem("sky", "Pastel Gökyüzü", "☁️", 0, listOf(Color(0xFFE0F2FE), Color(0xFFEEF2FF), Color(0xFFFEF3C7))),
    AppThemeItem("forest", "Sihirli Orman", "🌲", 25, listOf(Color(0xFFD1FAE5), Color(0xFFECFDF5), Color(0xFFFEF9C3))),
    AppThemeItem("candy", "Şeker Diyarı", "🍭", 45, listOf(Color(0xFFFCE7F3), Color(0xFFF3E8FF), Color(0xFFFFEDD5))),
    AppThemeItem("space", "Yıldızlı Galaksi", "🌌", 70, listOf(Color(0xFFE0E7FF), Color(0xFFEDE9FE), Color(0xFFBAE6FD)))
)

@Composable
fun StoreScreen(
    availableStars: Int,
    onSpendStars: (Int) -> Boolean,
    onPlaySound: (SoundType) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val prefs = remember {
        context.getSharedPreferences("yazim_kasifi_store", Context.MODE_PRIVATE)
    }

    var ownedCostumes by remember {
        mutableStateOf(
            (prefs.getStringSet("owned_costumes", setOf("default")) ?: setOf("default")).toSet()
        )
    }
    var equippedCostume by remember {
        mutableStateOf(prefs.getString("equipped_costume", "default") ?: "default")
    }

    var ownedThemes by remember {
        mutableStateOf(
            (prefs.getStringSet("owned_themes", setOf("sky")) ?: setOf("sky")).toSet()
        )
    }
    var equippedTheme by remember {
        mutableStateOf(prefs.getString("equipped_theme", "sky") ?: "sky")
    }

    var statusBanner by remember { mutableStateOf<String?>(null) }

    val activeCostumeObj = OWL_COSTUMES.find { it.id == equippedCostume } ?: OWL_COSTUMES.first()

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Üst Mağaza Başlığı & Yıldız Bakiyesi
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White, RoundedCornerShape(24.dp))
                    .border(2.dp, Color(0xFFFDE047), RoundedCornerShape(24.dp))
                    .padding(16.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ShoppingBag,
                        contentDescription = null,
                        tint = Color(0xFFD97706),
                        modifier = Modifier.size(30.dp)
                    )
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "Ödül Mağazası",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Black,
                            color = Color(0xFF1E293B)
                        )
                        Text(
                            text = "Yıldızlarınla kostüm ve tema al!",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF64748B)
                        )
                    }
                }

                Spacer(Modifier.width(8.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .background(Color(0xFFFEF3C7), CircleShape)
                        .border(2.dp, Color(0xFFF59E0B), CircleShape)
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Star,
                        contentDescription = "Yıldızların",
                        tint = Color(0xFFF59E0B),
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = "$availableStars",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Black,
                        color = Color(0xFF78350F)
                    )
                }
            }

            // Canlı Maskot Önizleme Vitrini
            Card(
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(3.dp, activeCostumeObj.accentColor, RoundedCornerShape(28.dp))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(96.dp)
                            .clip(CircleShape)
                            .background(activeCostumeObj.accentColor.copy(alpha = 0.16f))
                            .border(3.dp, activeCostumeObj.accentColor, CircleShape)
                    ) {
                        Text("🦉", fontSize = 52.sp)
                        if (activeCostumeObj.id != "default") {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .background(Color.White, CircleShape)
                                    .border(2.dp, activeCostumeObj.accentColor, CircleShape)
                                    .padding(4.dp)
                            ) {
                                Text(activeCostumeObj.badgeIcon, fontSize = 22.sp)
                            }
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "Seçili Görünüm: ${activeCostumeObj.name}",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Black,
                        color = Color(0xFF1E293B),
                        textAlign = TextAlign.Center
                    )
                    val banner = statusBanner
                    if (banner != null) {
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = banner,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFF059669),
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            // 1. Bölüm: Bilge Baykuş Kostümleri
            Text(
                text = "🦉 Bilge Baykuş Kostümleri",
                fontSize = 20.sp,
                fontWeight = FontWeight.Black,
                color = Color(0xFF1E293B)
            )

            OWL_COSTUMES.chunked(2).forEach { rowItems ->
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    rowItems.forEach { item ->
                        val isOwned = ownedCostumes.contains(item.id)
                        val isEquipped = equippedCostume == item.id

                        Card(
                            shape = RoundedCornerShape(24.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            modifier = Modifier
                                .weight(1f)
                                .border(
                                    width = if (isEquipped) 3.dp else 2.dp,
                                    color = if (isEquipped) Color(0xFF10B981) else Color(0xFFE2E8F0),
                                    shape = RoundedCornerShape(24.dp)
                                )
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(item.badgeIcon, fontSize = 38.sp)
                                Text(
                                    text = item.name,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Black,
                                    color = Color(0xFF1E293B),
                                    textAlign = TextAlign.Center,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )

                                Store3DButton(
                                    onClick = {
                                        if (isOwned) {
                                            onPlaySound(SoundType.POP)
                                            equippedCostume = item.id
                                            prefs.edit().putString("equipped_costume", item.id).apply()
                                            statusBanner = "✨ ${item.name} giydirildi!"
                                        } else if (availableStars >= item.price && onSpendStars(item.price)) {
                                            onPlaySound(SoundType.LEVEL_COMPLETE)
                                            val updated = ownedCostumes + item.id
                                            ownedCostumes = updated
                                            equippedCostume = item.id
                                            prefs.edit()
                                                .putStringSet("owned_costumes", updated)
                                                .putString("equipped_costume", item.id)
                                                .apply()
                                            statusBanner = "🎉 ${item.name} satın alındı ve giydirildi!"
                                        } else {
                                            onPlaySound(SoundType.BOING)
                                            statusBanner = "⭐ Yeterli yıldızın yok! Biraz daha oyun oyna."
                                        }
                                    },
                                    containerColor = when {
                                        isEquipped -> Color(0xFF10B981)
                                        isOwned -> Color(0xFF6366F1)
                                        availableStars >= item.price -> Color(0xFFF59E0B)
                                        else -> Color(0xFFCBD5E1)
                                    },
                                    shadowColor = when {
                                        isEquipped -> Color(0xFF047857)
                                        isOwned -> Color(0xFF4338CA)
                                        availableStars >= item.price -> Color(0xFFD97706)
                                        else -> Color(0xFF94A3B8)
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .testTag("store_costume_${item.id}")
                                ) {
                                    Text(
                                        text = when {
                                            isEquipped -> "✓ Giyildi"
                                            isOwned -> "Giydir"
                                            else -> "⭐ ${item.price}"
                                        },
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Black,
                                        color = if (!isOwned && availableStars < item.price) Color(0xFF475569) else Color.White
                                    )
                                }
                            }
                        }
                    }
                    if (rowItems.size == 1) {
                        Spacer(Modifier.weight(1f))
                    }
                }
            }

            // 2. Bölüm: Arka Plan Temaları
            Text(
                text = "🎨 Arka Plan Temaları",
                fontSize = 20.sp,
                fontWeight = FontWeight.Black,
                color = Color(0xFF1E293B)
            )

            APP_THEMES.forEach { theme ->
                val isOwned = ownedThemes.contains(theme.id)
                val isEquipped = equippedTheme == theme.id

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Brush.horizontalGradient(theme.previewColors), RoundedCornerShape(22.dp))
                        .border(
                            width = if (isEquipped) 3.dp else 2.dp,
                            color = if (isEquipped) Color(0xFF10B981) else Color(0xFFCBD5E1),
                            shape = RoundedCornerShape(22.dp)
                        )
                        .padding(14.dp)
                ) {
                    Text(theme.icon, fontSize = 32.sp)
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = theme.name,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Black,
                            color = Color(0xFF1E293B)
                        )
                        Text(
                            text = when {
                                isEquipped -> "Aktif Tema"
                                isOwned -> "Sahipsin"
                                else -> "Fiyat: ${theme.price} Yıldız"
                            },
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF475569)
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    Store3DButton(
                        onClick = {
                            if (isOwned) {
                                onPlaySound(SoundType.POP)
                                equippedTheme = theme.id
                                prefs.edit().putString("equipped_theme", theme.id).apply()
                                statusBanner = "🎨 ${theme.name} teması seçildi!"
                            } else if (availableStars >= theme.price && onSpendStars(theme.price)) {
                                onPlaySound(SoundType.LEVEL_COMPLETE)
                                val updated = ownedThemes + theme.id
                                ownedThemes = updated
                                equippedTheme = theme.id
                                prefs.edit()
                                    .putStringSet("owned_themes", updated)
                                    .putString("equipped_theme", theme.id)
                                    .apply()
                                statusBanner = "🎉 ${theme.name} teması açıldı!"
                            } else {
                                onPlaySound(SoundType.BOING)
                                statusBanner = "⭐ Bu tema için ${theme.price} yıldız gerekli!"
                            }
                        },
                        containerColor = when {
                            isEquipped -> Color(0xFF10B981)
                            isOwned -> Color(0xFF0284C7)
                            availableStars >= theme.price -> Color(0xFFF59E0B)
                            else -> Color(0xFFCBD5E1)
                        },
                        shadowColor = when {
                            isEquipped -> Color(0xFF047857)
                            isOwned -> Color(0xFF0369A1)
                            availableStars >= theme.price -> Color(0xFFD97706)
                            else -> Color(0xFF94A3B8)
                        },
                        modifier = Modifier
                            .width(110.dp)
                            .height(48.dp)
                            .testTag("store_theme_${theme.id}")
                    ) {
                        Text(
                            text = when {
                                isEquipped -> "✓ Aktif"
                                isOwned -> "Kullan"
                                else -> "⭐ ${theme.price}"
                            },
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Black,
                            color = if (!isOwned && availableStars < theme.price) Color(0xFF475569) else Color.White
                        )
                    }
                }
            }

            VersionFooter()
        }
    }
}

@Composable
private fun Store3DButton(
    onClick: () -> Unit,
    containerColor: Color,
    shadowColor: Color,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.97f else 1f,
        label = "store_btn_scale"
    )
    Box(
        modifier = modifier
            .scale(scale)
            .clip(RoundedCornerShape(16.dp))
            .background(shadowColor)
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(),
                onClick = onClick
            )
            .padding(bottom = if (isPressed) 0.dp else 4.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(16.dp))
                .background(containerColor),
            contentAlignment = Alignment.Center,
            content = content
        )
    }
}
