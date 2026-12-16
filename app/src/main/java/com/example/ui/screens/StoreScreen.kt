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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.MascotAvatar
import com.example.ui.components.VersionFooter

data class OwlCostumeItem(
    val id: String,
    val name: String,
    val price: Int,
    val accentColor: Color
)

val OWL_COSTUMES = listOf(
    OwlCostumeItem("default", "Bilge Baykuş Yavrusu", 0, Color(0xFF6366F1)),
    OwlCostumeItem("kitten", "Pofuduk Kedi Yavrusu", 15, Color(0xFFEC4899)),
    OwlCostumeItem("bunny", "Tatlı Tavşan Yavrusu", 25, Color(0xFF8B5CF6)),
    OwlCostumeItem("puppy", "Neşeli Köpek Yavrusu", 40, Color(0xFFF59E0B)),
    OwlCostumeItem("panda", "Minik Panda Yavrusu", 55, Color(0xFF10B981)),
    OwlCostumeItem("fox", "Sevimli Tilki Yavrusu", 70, Color(0xFFF97316)),
    OwlCostumeItem("bear", "Tatlı Ayıcık Yavrusu", 85, Color(0xFFB45309)),
    OwlCostumeItem("lion", "Kral Aslan Yavrusu", 100, Color(0xFFD97706))
)

@Composable
fun StoreScreen(
    availableStars: Int,
    onSpendStars: (Int) -> Boolean,
    onPlaySound: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("yazim_kasifi_store", Context.MODE_PRIVATE) }

    var activeTab by remember { mutableIntStateOf(0) } // 0: Kostüm, 1: Tema, 2: Yazı, 3: Düğme
    var statusBanner by remember { mutableStateOf<String?>(null) }

    var ownedCostumes by remember {
        mutableStateOf(prefs.getStringSet("owned_costumes", setOf("default")) ?: setOf("default"))
    }
    var ownedThemes by remember {
        mutableStateOf(prefs.getStringSet("owned_themes", setOf("sky")) ?: setOf("sky"))
    }
    var ownedFonts by remember {
        mutableStateOf(prefs.getStringSet("owned_fonts", setOf("rounded")) ?: setOf("rounded"))
    }
    var ownedButtons by remember {
        mutableStateOf(prefs.getStringSet("owned_buttons", setOf("classic")) ?: setOf("classic"))
    }

    val activeBtnStyle = AppAppearanceState.getActiveButtonOption()

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Üst Mağaza Başlığı
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White, RoundedCornerShape(24.dp))
                .border(2.dp, Color(0xFFFDE047), RoundedCornerShape(24.dp))
                .padding(14.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Icon(
                    imageVector = Icons.Default.ShoppingBag,
                    contentDescription = null,
                    tint = Color(0xFFD97706),
                    modifier = Modifier.size(28.dp)
                )
                Spacer(Modifier.width(10.dp))
                Column {
                    Text(
                        text = "Premium Mağaza",
                        fontSize = 21.sp,
                        fontWeight = FontWeight.Black,
                        color = Color(0xFF1E293B)
                    )
                    Text(
                        text = "Karakter, tema, yazı ve düğme seç!",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF64748B)
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .background(Color(0xFFFEF3C7), CircleShape)
                    .border(2.dp, Color(0xFFF59E0B), CircleShape)
                    .padding(horizontal = 12.dp, vertical = 7.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Star,
                    contentDescription = null,
                    tint = Color(0xFFF59E0B),
                    modifier = Modifier.size(20.dp)
                )
                Spacer(Modifier.width(4.dp))
                Text(
                    text = "$availableStars",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Black,
                    color = Color(0xFF78350F)
                )
            }
        }

        // Canlı Önizleme Vitrini
        val activePet = OWL_COSTUMES.find { it.id == AppAppearanceState.equippedCostume } ?: OWL_COSTUMES.first()
        Card(
            shape = RoundedCornerShape(26.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            modifier = Modifier
                .fillMaxWidth()
                .border(3.dp, Color(0xFF818CF8), RoundedCornerShape(26.dp))
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp)
            ) {
                MascotAvatar(costumeId = AppAppearanceState.equippedCostume, size = 76.dp)
                Spacer(Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "🐾 Dostun: ${activePet.name}",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Black,
                        color = Color(0xFF1E293B)
                    )
                    Text(
                        text = "Tema: ${AppAppearanceState.getActiveThemeOption().name} • Yazı: ${AppAppearanceState.getActiveFontOption().name}",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF64748B)
                    )
                    if (statusBanner != null) {
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = statusBanner!!,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Black,
                            color = Color(0xFF059669)
                        )
                    }
                }
            }
        }

        // 4 Kategori Sekmesi
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
            val tabs = listOf("🐾 Yavru Dostlar", "🎨 Tema", "🔤 Yazı", "🟦 Düğme")
            tabs.forEachIndexed { idx, label ->
                val selected = activeTab == idx
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(if (selected) Color(0xFF4F46E5) else Color.White)
                        .border(
                            2.dp,
                            if (selected) Color(0xFF312E81) else Color(0xFFCBD5E1),
                            RoundedCornerShape(14.dp)
                        )
                        .clickable {
                            onPlaySound("pop")
                            activeTab = idx
                        }
                        .testTag("store_tab_$idx")
                ) {
                    Text(
                        text = label,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Black,
                        color = if (selected) Color.White else Color(0xFF475569)
                    )
                }
            }
        }

        // SEKME 0: SEVİMLİ YAVRU HAYVAN DOSTLARI
        if (activeTab == 0) {
            OWL_COSTUMES.chunked(2).forEach { rowItems ->
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                    rowItems.forEach { item ->
                        val isOwned = ownedCostumes.contains(item.id)
                        val isEquipped = AppAppearanceState.equippedCostume == item.id
                        Card(
                            shape = RoundedCornerShape(24.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            modifier = Modifier
                                .weight(1f)
                                .border(
                                    if (isEquipped) 3.dp else 2.dp,
                                    if (isEquipped) Color(0xFF10B981) else Color(0xFFE2E8F0),
                                    RoundedCornerShape(24.dp)
                                )
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                MascotAvatar(costumeId = item.id, size = 72.dp)
                                Text(
                                    text = item.name,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Black,
                                    color = Color(0xFF1E293B),
                                    textAlign = TextAlign.Center
                                )
                                StorePremiumButton(
                                    onClick = {
                                        if (isOwned) {
                                            onPlaySound("pop")
                                            AppAppearanceState.equippedCostume = item.id
                                            prefs.edit().putString("equipped_costume", item.id).apply()
                                            statusBanner = "✨ ${item.name} seçildi!"
                                        } else if (availableStars >= item.price && onSpendStars(item.price)) {
                                            onPlaySound("win")
                                            val updated = ownedCostumes + item.id
                                            ownedCostumes = updated
                                            AppAppearanceState.equippedCostume = item.id
                                            prefs.edit().putStringSet("owned_costumes", updated)
                                                .putString("equipped_costume", item.id).apply()
                                            statusBanner = "🎉 ${item.name} kilidi açıldı!"
                                        } else {
                                            onPlaySound("wrong")
                                            statusBanner = "⭐ ${item.price} yıldız gerekli!"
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
                                    styleOption = activeBtnStyle,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .testTag("buy_costume_${item.id}")
                                 ) {
                                    Text(
                                        text = when {
                                            isEquipped -> "✓ Seçildi"
                                            isOwned -> "Seç"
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
                    if (rowItems.size == 1) Spacer(Modifier.weight(1f))
                }
            }
        }

        // SEKME 1: ARKA PLAN TEMALARI (6 TEMA)
        if (activeTab == 1) {
            PREMIUM_THEMES.forEach { theme ->
                val isOwned = ownedThemes.contains(theme.id)
                val isEquipped = AppAppearanceState.equippedTheme == theme.id
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Brush.horizontalGradient(theme.gradientColors), RoundedCornerShape(22.dp))
                        .border(
                            if (isEquipped) 3.dp else 2.dp,
                            if (isEquipped) Color(0xFF10B981) else Color(0xFFCBD5E1),
                            RoundedCornerShape(22.dp)
                        )
                        .padding(14.dp)
                ) {
                    Text(theme.icon, fontSize = 32.sp)
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(theme.name, fontSize = 16.sp, fontWeight = FontWeight.Black, color = Color(0xFF1E293B))
                        Text(
                            text = if (isEquipped) "Aktif Tema" else if (isOwned) "Sahipsin" else "${theme.price} Yıldız",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF475569)
                        )
                    }
                    StorePremiumButton(
                        onClick = {
                            if (isOwned) {
                                onPlaySound("pop")
                                AppAppearanceState.equippedTheme = theme.id
                                prefs.edit().putString("equipped_theme", theme.id).apply()
                                statusBanner = "🎨 ${theme.name} aktif edildi!"
                            } else if (availableStars >= theme.price && onSpendStars(theme.price)) {
                                onPlaySound("win")
                                val updated = ownedThemes + theme.id
                                ownedThemes = updated
                                AppAppearanceState.equippedTheme = theme.id
                                prefs.edit().putStringSet("owned_themes", updated)
                                    .putString("equipped_theme", theme.id).apply()
                                statusBanner = "🎉 ${theme.name} teması açıldı!"
                            } else {
                                onPlaySound("wrong")
                                statusBanner = "⭐ ${theme.price} yıldız gerekli!"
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
                        styleOption = activeBtnStyle,
                        modifier = Modifier
                            .width(110.dp)
                            .height(48.dp)
                            .testTag("buy_theme_${theme.id}")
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
        }

        // SEKME 2: YAZI STİLLERİ (4 FONT)
        if (activeTab == 2) {
            PREMIUM_FONTS.forEach { fontOpt ->
                val isOwned = ownedFonts.contains(fontOpt.id)
                val isEquipped = AppAppearanceState.equippedFont == fontOpt.id
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color.White, RoundedCornerShape(22.dp))
                        .border(
                            if (isEquipped) 3.dp else 2.dp,
                            if (isEquipped) Color(0xFF10B981) else Color(0xFFE2E8F0),
                            RoundedCornerShape(22.dp)
                        )
                        .padding(14.dp)
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(fontOpt.name, fontSize = 16.sp, fontWeight = FontWeight.Black, color = Color(0xFF1E293B))
                        Text(
                            text = "Örnek: ${fontOpt.sampleText} - Yazım Kâşifi",
                            fontSize = 15.sp,
                            fontFamily = fontOpt.fontFamily,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF4F46E5)
                        )
                    }
                    StorePremiumButton(
                        onClick = {
                            if (isOwned) {
                                onPlaySound("pop")
                                AppAppearanceState.equippedFont = fontOpt.id
                                prefs.edit().putString("equipped_font", fontOpt.id).apply()
                                statusBanner = "🔤 ${fontOpt.name} seçildi!"
                            } else if (availableStars >= fontOpt.price && onSpendStars(fontOpt.price)) {
                                onPlaySound("win")
                                val updated = ownedFonts + fontOpt.id
                                ownedFonts = updated
                                AppAppearanceState.equippedFont = fontOpt.id
                                prefs.edit().putStringSet("owned_fonts", updated)
                                    .putString("equipped_font", fontOpt.id).apply()
                                statusBanner = "🎉 ${fontOpt.name} yazı stili açıldı!"
                            } else {
                                onPlaySound("wrong")
                                statusBanner = "⭐ ${fontOpt.price} yıldız gerekli!"
                            }
                        },
                        containerColor = when {
                            isEquipped -> Color(0xFF10B981)
                            isOwned -> Color(0xFF7C3AED)
                            availableStars >= fontOpt.price -> Color(0xFFF59E0B)
                            else -> Color(0xFFCBD5E1)
                        },
                        shadowColor = when {
                            isEquipped -> Color(0xFF047857)
                            isOwned -> Color(0xFF5B21B6)
                            availableStars >= fontOpt.price -> Color(0xFFD97706)
                            else -> Color(0xFF94A3B8)
                        },
                        styleOption = activeBtnStyle,
                        modifier = Modifier
                            .width(110.dp)
                            .height(48.dp)
                            .testTag("buy_font_${fontOpt.id}")
                    ) {
                        Text(
                            text = when {
                                isEquipped -> "✓ Aktif"
                                isOwned -> "Kullan"
                                else -> "⭐ ${fontOpt.price}"
                            },
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Black,
                            color = if (!isOwned && availableStars < fontOpt.price) Color(0xFF475569) else Color.White
                        )
                    }
                }
            }
        }

        // SEKME 3: 3D DÜĞME STİLLERİ (4 BUTON TARZI)
        if (activeTab == 3) {
            PREMIUM_BUTTON_STYLES.forEach { btnOpt ->
                val isOwned = ownedButtons.contains(btnOpt.id)
                val isEquipped = AppAppearanceState.equippedButtonStyle == btnOpt.id
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color.White, RoundedCornerShape(22.dp))
                        .border(
                            if (isEquipped) 3.dp else 2.dp,
                            if (isEquipped) Color(0xFF10B981) else Color(0xFFE2E8F0),
                            RoundedCornerShape(22.dp)
                        )
                        .padding(14.dp)
                ) {
                    Text(btnOpt.icon, fontSize = 30.sp)
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(btnOpt.name, fontSize = 16.sp, fontWeight = FontWeight.Black, color = Color(0xFF1E293B))
                        Text(
                            text = if (isEquipped) "Aktif Düğme Stili" else if (isOwned) "Sahipsin" else "${btnOpt.price} Yıldız",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF64748B)
                        )
                    }
                    StorePremiumButton(
                        onClick = {
                            if (isOwned) {
                                onPlaySound("pop")
                                AppAppearanceState.equippedButtonStyle = btnOpt.id
                                prefs.edit().putString("equipped_button_style", btnOpt.id).apply()
                                statusBanner = "🟦 ${btnOpt.name} düğme stili seçildi!"
                            } else if (availableStars >= btnOpt.price && onSpendStars(btnOpt.price)) {
                                onPlaySound("win")
                                val updated = ownedButtons + btnOpt.id
                                ownedButtons = updated
                                AppAppearanceState.equippedButtonStyle = btnOpt.id
                                prefs.edit().putStringSet("owned_buttons", updated)
                                    .putString("equipped_button_style", btnOpt.id).apply()
                                statusBanner = "🎉 ${btnOpt.name} düğme stili açıldı!"
                            } else {
                                onPlaySound("wrong")
                                statusBanner = "⭐ ${btnOpt.price} yıldız gerekli!"
                            }
                        },
                        containerColor = when {
                            isEquipped -> Color(0xFF10B981)
                            isOwned -> Color(0xFF2563EB)
                            availableStars >= btnOpt.price -> Color(0xFFF59E0B)
                            else -> Color(0xFFCBD5E1)
                        },
                        shadowColor = when {
                            isEquipped -> Color(0xFF047857)
                            isOwned -> Color(0xFF1D4ED8)
                            availableStars >= btnOpt.price -> Color(0xFFD97706)
                            else -> Color(0xFF94A3B8)
                        },
                        styleOption = btnOpt,
                        modifier = Modifier
                            .width(115.dp)
                            .height(50.dp)
                            .testTag("buy_btn_${btnOpt.id}")
                    ) {
                        Text(
                            text = when {
                                isEquipped -> "✓ Aktif"
                                isOwned -> "Kullan"
                                else -> "⭐ ${btnOpt.price}"
                            },
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Black,
                            color = if (!isOwned && availableStars < btnOpt.price) Color(0xFF475569) else Color.White
                        )
                    }
                }
            }
        }

        VersionFooter()
    }
}

@Composable
private fun StorePremiumButton(
    onClick: () -> Unit,
    containerColor: Color,
    shadowColor: Color,
    styleOption: StoreButtonStyleOption,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(if (isPressed) 0.96f else 1f, label = "scale")
    val shape = RoundedCornerShape(styleOption.cornerRadius)
    Box(
        modifier = modifier
            .scale(scale)
            .clip(shape)
            .background(shadowColor)
            .clickable(interactionSource = interactionSource, indication = null, onClick = onClick)
            .padding(bottom = if (isPressed) 0.dp else 4.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(shape)
                .background(containerColor)
                .then(
                    if (styleOption.borderColor != null && styleOption.borderWidth > 0.dp) {
                        Modifier.border(styleOption.borderWidth, styleOption.borderColor, shape)
                    } else Modifier
                ),
            contentAlignment = Alignment.Center,
            content = content
        )
    }
}
