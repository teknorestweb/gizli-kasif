package com.example.ui.screens

import android.content.Context
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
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
import androidx.compose.ui.text.style.TextOverflow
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

private fun petEmoji(id: String): String = when (id) {
    "kitten" -> "🐱"
    "bunny" -> "🐰"
    "puppy" -> "🐶"
    "panda" -> "🐼"
    "fox" -> "🦊"
    "bear" -> "🐻"
    "lion" -> "🦁"
    else -> "🦉"
}

private fun petDescription(id: String): String = when (id) {
    "kitten" -> "Tatlı miyavlamasıyla sana moral verir."
    "bunny" -> "Zıplaya zıplaya doğru cevapları kutlar."
    "puppy" -> "Oyunlarda sana neşeyle eşlik eder."
    "panda" -> "Sakin ve dikkatli odaklanmanı sağlar."
    "fox" -> "Zeki ipuçlarıyla bulmacaları çözdürür."
    "bear" -> "Sıcacık gülümsemesiyle hep yanındadır."
    "lion" -> "2. sınıf cesur şampiyonlarının dostu!"
    else -> "İlk günden beri bilge rehberin."
}

private fun themeDescription(id: String): String = when (id) {
    "forest" -> "Ferah yeşil tonlarla orman huzuru."
    "candy" -> "Renkli pastel şekerleme atmosferi."
    "beach" -> "Sıcak güneş ve kumsal enerjisi."
    "space" -> "Yıldızlı galaksi ve mavi gece ışığı."
    "aurora" -> "Büyülü kuzey ışıkları parıltısı."
    else -> "Göz yormayan aydınlık gökyüzü."
}

private fun fontDescription(id: String): String = when (id) {
    "serif" -> "Hikâye kitaplarındaki zarif harfler."
    "cursive" -> "Eğlenceli ve akıcı el yazısı havası."
    "mono" -> "Net ve düzenli daktilo görünümü."
    else -> "Okumayı kolaylaştıran yuvarlak harfler."
}

private fun buttonStyleDescription(id: String): String = when (id) {
    "pill" -> "Yumuşak yuvarlatılmış kapsül düğmeler."
    "gold_frame" -> "Parlak altın çerçeveli lüks görünüm."
    "crystal" -> "Keskin ve ışıltılı kristal kenarlar."
    else -> "Klasik ve basması keyifli 3D doku."
}

private fun backCardDescription(id: String): String = when (id) {
    "back_gold" -> "Altın çerçeveli parlak kraliyet kartı."
    "back_space" -> "Lacivert-mor uzay temalı dönüş kartı."
    "back_candy" -> "Canlı pembe-fuşya 3D şeker kartı."
    else -> "Varsayılan ferah zümrüt yeşili kart."
}

private data class ChestReward(
    val emoji: String,
    val title: String,
    val subtitle: String
)

@Composable
fun StoreScreen(
    availableStars: Int,
    onSpendStars: (Int) -> Boolean,
    onAddStars: (Int) -> Unit = {},
    onPlaySound: (String) -> Unit,
    selectedPet: String = LocalAppAppearance.current.selectedPet,
    selectedAccessory: String = LocalAppAppearance.current.selectedAccessory,
    selectedLivingTheme: String = LocalAppAppearance.current.selectedLivingTheme,
    selectedFontStyle: String = LocalAppAppearance.current.selectedFontStyle,
    selectedButtonStyle: String = LocalAppAppearance.current.selectedButtonStyle,
    selectedBackCardStyle: String = LocalAppAppearance.current.selectedBackCardStyle,
    selectedHeaderStyle: String = LocalAppAppearance.current.selectedHeaderStyle,
    selectedFooterStyle: String = LocalAppAppearance.current.selectedFooterStyle,
    onPetChanged: (String) -> Unit = {},
    onAccessoryChanged: (String) -> Unit = {},
    onThemeChanged: (String) -> Unit = {},
    onFontChanged: (String) -> Unit = {},
    onButtonStyleChanged: (String) -> Unit = {},
    onBackCardChanged: (String) -> Unit = {},
    onHeaderStyleChanged: (String) -> Unit = {},
    onFooterStyleChanged: (String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("yazim_kasifi_store", Context.MODE_PRIVATE) }
    val accPrefs = remember { context.getSharedPreferences("shop_accessory_prefs", Context.MODE_PRIVATE) }

    var selectedTab by remember { mutableIntStateOf(0) } // 0: Dostlar, 1: Aksesuar, 2: Temalar, 3: Stil, 4: Kart, 5: Üst Bar, 6: Alt Menü
    var statusBanner by remember { mutableStateOf<String?>(null) }
    var statusIsWarning by remember { mutableStateOf(false) }
    var chestReward by remember { mutableStateOf<ChestReward?>(null) }

    var ownedCostumes by remember {
        val saved = prefs.getStringSet("owned_costumes", setOf("default")) ?: setOf("default")
        mutableStateOf(saved + "default")
    }
    var ownedAccessories by remember {
        val saved = accPrefs.getStringSet("owned_accessories", setOf("acc_none")) ?: setOf("acc_none")
        mutableStateOf(saved + "acc_none")
    }
    var ownedThemes by remember {
        val saved = prefs.getStringSet("owned_themes", setOf("theme_forest")) ?: setOf("theme_forest")
        mutableStateOf(saved + "theme_forest")
    }
    var ownedFonts by remember {
        val saved = prefs.getStringSet("owned_fonts", setOf("rounded")) ?: setOf("rounded")
        mutableStateOf(saved + "rounded")
    }
    var ownedButtons by remember {
        val saved = prefs.getStringSet("owned_buttons", setOf("classic")) ?: setOf("classic")
        mutableStateOf(saved + "classic")
    }
    var ownedBackCards by remember {
        val saved = prefs.getStringSet("owned_back_cards", setOf("back_default")) ?: setOf("back_default")
        mutableStateOf(saved + "back_default")
    }
    var ownedHeaders by remember {
        val saved = prefs.getStringSet("owned_headers", setOf("hdr_default")) ?: setOf("hdr_default")
        mutableStateOf(saved + "hdr_default")
    }
    var ownedFooters by remember {
        val saved = prefs.getStringSet("owned_footers", setOf("ftr_default")) ?: setOf("ftr_default")
        mutableStateOf(saved + "ftr_default")
    }
    var bonusAccSetClaimed by remember {
        mutableStateOf(accPrefs.getBoolean("bonus_acc_set_claimed", false))
    }
    var bonusBackSetClaimed by remember {
        mutableStateOf(accPrefs.getBoolean("bonus_back_set_8_claimed", false))
    }

    fun speakPetLine(text: String) {
        VoiceAudioManager.speakTurkishSmart(context, text)
    }

    val cardPalette = remember(selectedLivingTheme, selectedFontStyle, selectedButtonStyle) {
        resolveDynamicCardPalette(selectedLivingTheme, selectedFontStyle, selectedButtonStyle)
    }
    val isDarkTheme = remember(selectedLivingTheme) { isDarkLivingTheme(selectedLivingTheme) }

    val activePet = OWL_COSTUMES.find { it.id == selectedPet } ?: OWL_COSTUMES.first()
    val activeAccessoryEmoji = getPetAccessoryEmoji(selectedAccessory)
    val activeThemeSpec = LIVING_THEMES_CATALOG.find { it.id == normalizeLivingThemeId(selectedLivingTheme) }
        ?: LIVING_THEMES_CATALOG.first()
    val activeFont = AppAppearanceState.getActiveFontOption(selectedFontStyle)
    val activeBtnStyle = AppAppearanceState.getActiveButtonOption(selectedButtonStyle)
    val activeBackCard = AppAppearanceState.getActiveBackCardOption(selectedBackCardStyle)
    val activeHeaderSpec = resolveHeaderDesignSpec(selectedHeaderStyle)
    val activeFooterSpec = resolveFooterDesignSpec(selectedFooterStyle)
    val storeCardShape = RoundedCornerShape(activeBtnStyle.cornerRadius.coerceIn(18.dp, 26.dp))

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
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // 1. ÜST CANLI ÖNİZLEME VİTRİNİ (Hero Preview Card)
            Card(
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(28.dp))
                    .background(
                        Brush.horizontalGradient(
                            listOf(Color(0xFF312E81), Color(0xFF4F46E5), Color(0xFF7C3AED))
                        )
                    )
                    .border(2.5.dp, Color(0xFFFDE047), RoundedCornerShape(28.dp))
                    .testTag("store_hero_preview")
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(20.dp))
                                .clickable {
                                    onPlaySound("pop")
                                    val line = getPetVoiceLine("${petEmoji(activePet.id)} ${activePet.name}")
                                    VoiceAudioManager.playPetVoice(context, "${petEmoji(activePet.id)} ${activePet.name}")
                                    statusIsWarning = false
                                    statusBanner = "🔊 $line"
                                }
                                .padding(end = 4.dp)
                                .testTag("store_hero_pet_talk")
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.size(78.dp)
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .size(72.dp)
                                        .clip(CircleShape)
                                        .background(Color.White.copy(alpha = 0.18f))
                                        .border(2.dp, Color(0xFFFDE047), CircleShape)
                                ) {
                                    MascotAvatar(
                                        costumeId = activePet.id,
                                        size = 62.dp
                                    )
                                }
                                if (activeAccessoryEmoji.isNotEmpty()) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .offset(x = 2.dp, y = (-2).dp)
                                            .size(30.dp)
                                            .clip(CircleShape)
                                            .background(Color.White)
                                            .border(1.8.dp, Color(0xFFF59E0B), CircleShape)
                                    ) {
                                        Text(
                                            text = activeAccessoryEmoji,
                                            fontSize = 16.sp
                                        )
                                    }
                                }
                            }
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = "⭐ Yıldız Mağazası",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Black,
                                    color = Color(0xFFFDE047)
                                )
                                Text(
                                    text = "${petEmoji(activePet.id)} ${activePet.name}",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Black,
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "🔊 Konuşturmak için dostuna dokun!",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFFE0E7FF),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        Spacer(Modifier.width(8.dp))

                        // Altın Yıldız Cüzdanı
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = Color(0xFFFEF3C7),
                            border = BorderStroke(2.dp, Color(0xFFF59E0B))
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Star,
                                    contentDescription = "Toplam yıldız",
                                    tint = Color(0xFFF59E0B),
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = "$availableStars",
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Black,
                                    color = Color(0xFF78350F)
                                )
                            }
                        }
                    }

                    // Alt özet rozet şeridi: Tüm 7 mağaza kategorisinin canlı durumu
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            HeroBadgePill(
                                text = "${activeThemeSpec.emoji} ${activeThemeSpec.name.substringBefore(" &")}",
                                modifier = Modifier.weight(1f)
                            )
                            HeroBadgePill(
                                text = "✍️ ${activeFont.name}",
                                modifier = Modifier.weight(1f)
                            )
                            HeroBadgePill(
                                text = "${activeBtnStyle.icon} ${activeBtnStyle.name}",
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            HeroBadgePill(
                                text = "${activeBackCard.icon} ${activeBackCard.name.removeSuffix(" Kartı").removeSuffix(" Kart")}",
                                modifier = Modifier.weight(1f)
                            )
                            HeroBadgePill(
                                text = "${activeHeaderSpec.emoji} ${activeHeaderSpec.name.substringBefore(" Şeridi").substringBefore(" Tacı")}",
                                modifier = Modifier.weight(1f)
                            )
                            HeroBadgePill(
                                text = "${activeFooterSpec.emoji} ${activeFooterSpec.name.substringBefore(" Rıhtımı").substringBefore(" Köprüsü")}",
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            // 1.1 SÜRPRİZ HAZİNE SANDIĞI KARTI
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(
                        Brush.horizontalGradient(
                            listOf(Color(0xFFFACC15), Color(0xFFF59E0B), Color(0xFFEA580C))
                        )
                    )
                    .border(2.5.dp, Color(0xFFFEF08A), RoundedCornerShape(24.dp))
                    .testTag("store_treasure_chest_card")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(54.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(Color.White.copy(alpha = 0.25f))
                                .border(1.5.dp, Color.White.copy(alpha = 0.55f), RoundedCornerShape(16.dp))
                        ) {
                            Text("🎁", fontSize = 30.sp)
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = "Sürpriz Hazine Sandığı",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Black,
                                color = Color(0xFF451A03),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "İçinden kilitli aksesuar/tema/geri kartı/üst bar/alt menü veya +50 ⭐ yıldız ikramiyesi çıkar!",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF78350F),
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Spacer(Modifier.width(10.dp))

                    val canOpenChest = availableStars >= 25
                    StorePremiumButton(
                        onClick = {
                            if (!canOpenChest) {
                                onPlaySound("wrong")
                                statusIsWarning = true
                                statusBanner = "${(25 - availableStars).coerceAtLeast(1)} ⭐ daha gerekli!"
                                return@StorePremiumButton
                            }
                            if (!onSpendStars(25)) {
                                onPlaySound("wrong")
                                statusIsWarning = true
                                statusBanner = "Sandık açmak için 25 ⭐ gerekli!"
                                return@StorePremiumButton
                            }

                            val lockedAccessories = PET_ACCESSORIES_LIST.filter {
                                it.id != "acc_none" && !ownedAccessories.contains(it.id)
                            }
                            val lockedThemes = LIVING_THEMES_CATALOG.filter {
                                it.price > 0 && !ownedThemes.contains(it.id)
                            }
                            val lockedBackCards = BACK_CARD_THEMES_CATALOG.filter {
                                it.id != "back_default" && !ownedBackCards.contains(it.id)
                            }
                            val lockedHeaders = PREMIUM_HEADER_CATALOG.filter {
                                it.price > 0 && !ownedHeaders.contains(it.id)
                            }
                            val lockedFooters = PREMIUM_FOOTER_CATALOG.filter {
                                it.price > 0 && !ownedFooters.contains(it.id)
                            }
                            val availablePools = buildList {
                                if (lockedAccessories.isNotEmpty()) add("acc")
                                if (lockedThemes.isNotEmpty()) add("theme")
                                if (lockedBackCards.isNotEmpty()) add("back")
                                if (lockedHeaders.isNotEmpty()) add("hdr")
                                if (lockedFooters.isNotEmpty()) add("ftr")
                            }

                            if (availablePools.isNotEmpty()) {
                                when (availablePools.random()) {
                                    "theme" -> {
                                        val wonTheme = lockedThemes.random()
                                        val updatedThemes = ownedThemes + wonTheme.id
                                        ownedThemes = updatedThemes
                                        AppAppearanceState.equippedTheme = wonTheme.id
                                        prefs.edit()
                                            .putStringSet("owned_themes", updatedThemes)
                                            .putString("equipped_theme", wonTheme.id)
                                            .apply()
                                        onThemeChanged(wonTheme.id)
                                        onPlaySound("win")
                                        VoiceAudioManager.playHumanVoice(
                                            context,
                                            "voice_chest_win",
                                            "Tebrikler! Hazine sandığından ${wonTheme.name} dünyası çıktı!"
                                        )
                                        chestReward = ChestReward(
                                            emoji = wonTheme.emoji,
                                            title = wonTheme.name,
                                            subtitle = "Canlı oyun dünyasının kilidi açıldı ve hemen uygulandı!"
                                        )
                                        statusIsWarning = false
                                        statusBanner = "🎁 Sandıktan ${wonTheme.emoji} ${wonTheme.name} çıktı!"
                                    }
                                    "back" -> {
                                        val wonCard = lockedBackCards.random()
                                        val updatedCards = ownedBackCards + wonCard.id
                                        ownedBackCards = updatedCards
                                        AppAppearanceState.selectedBackCardStyle = wonCard.id
                                        prefs.edit()
                                            .putStringSet("owned_back_cards", updatedCards)
                                            .putString("selected_back_card_style", wonCard.id)
                                            .apply()
                                        onBackCardChanged(wonCard.id)
                                        onPlaySound("win")
                                        VoiceAudioManager.playHumanVoice(
                                            context,
                                            "voice_chest_win",
                                            "Tebrikler! Hazine sandığından ${wonCard.name} geri kartı çıktı!"
                                        )
                                        chestReward = ChestReward(
                                            emoji = wonCard.emoji,
                                            title = wonCard.name,
                                            subtitle = "Efsanevi geri dön kartının kilidi açıldı ve hemen uygulandı!"
                                        )
                                        statusIsWarning = false
                                        statusBanner = "🎁 Sandıktan ${wonCard.emoji} ${wonCard.name} çıktı!"
                                    }
                                    "hdr" -> {
                                        val wonHdr = lockedHeaders.random()
                                        val updatedHeaders = ownedHeaders + wonHdr.id
                                        ownedHeaders = updatedHeaders
                                        AppAppearanceState.equippedHeaderStyle = wonHdr.id
                                        prefs.edit()
                                            .putStringSet("owned_headers", updatedHeaders)
                                            .putString("equipped_header_style", wonHdr.id)
                                            .apply()
                                        onHeaderStyleChanged(wonHdr.id)
                                        onPlaySound("win")
                                        VoiceAudioManager.playHumanVoice(
                                            context,
                                            "voice_chest_win",
                                            "Tebrikler! Hazine sandığından ${wonHdr.name} üst barı çıktı!"
                                        )
                                        chestReward = ChestReward(
                                            emoji = wonHdr.emoji,
                                            title = wonHdr.name,
                                            subtitle = "Özel üst bar tasarımının kilidi açıldı ve hemen uygulandı!"
                                        )
                                        statusIsWarning = false
                                        statusBanner = "🎁 Sandıktan ${wonHdr.emoji} ${wonHdr.name} çıktı!"
                                    }
                                    "ftr" -> {
                                        val wonFtr = lockedFooters.random()
                                        val updatedFooters = ownedFooters + wonFtr.id
                                        ownedFooters = updatedFooters
                                        AppAppearanceState.equippedFooterStyle = wonFtr.id
                                        prefs.edit()
                                            .putStringSet("owned_footers", updatedFooters)
                                            .putString("equipped_footer_style", wonFtr.id)
                                            .apply()
                                        onFooterStyleChanged(wonFtr.id)
                                        onPlaySound("win")
                                        VoiceAudioManager.playHumanVoice(
                                            context,
                                            "voice_chest_win",
                                            "Tebrikler! Hazine sandığından ${wonFtr.name} alt menüsü çıktı!"
                                        )
                                        chestReward = ChestReward(
                                            emoji = wonFtr.emoji,
                                            title = wonFtr.name,
                                            subtitle = "Özel alt menü tasarımının kilidi açıldı ve hemen uygulandı!"
                                        )
                                        statusIsWarning = false
                                        statusBanner = "🎁 Sandıktan ${wonFtr.emoji} ${wonFtr.name} çıktı!"
                                    }
                                    else -> {
                                        val wonAcc = lockedAccessories.random()
                                        val updated = ownedAccessories + wonAcc.id
                                        ownedAccessories = updated
                                        AppAppearanceState.selectedAccessory = wonAcc.id
                                        accPrefs.edit()
                                            .putStringSet("owned_accessories", updated)
                                            .putString("selected_accessory", wonAcc.id)
                                            .apply()
                                        onAccessoryChanged(wonAcc.id)
                                        onPlaySound("win")
                                        VoiceAudioManager.playHumanVoice(
                                            context,
                                            "voice_chest_win",
                                            "Tebrikler! Hazine sandığından ${wonAcc.name} çıktı!"
                                        )
                                        chestReward = ChestReward(
                                            emoji = wonAcc.emoji,
                                            title = wonAcc.name,
                                            subtitle = "Yeni aksesuarın kilidi açıldı ve dostuna hemen giydirildi!"
                                        )
                                        statusIsWarning = false
                                        statusBanner = "🎁 Sandıktan ${wonAcc.emoji} ${wonAcc.name} çıktı!"
                                    }
                                }
                            } else {
                                val jackpot = 50
                                onAddStars(jackpot)
                                onPlaySound("win")
                                VoiceAudioManager.playHumanVoice(
                                    context,
                                    "voice_chest_win",
                                    "Tebrikler! Tüm öğeler açık olduğu için 50 Yıldız İkramiyesi kazandın!"
                                )
                                chestReward = ChestReward(
                                    emoji = "💰⭐",
                                    title = "+$jackpot ⭐ Garantili Yıldız İkramiyesi!",
                                    subtitle = "Tüm sandık ödüllerini açtığın için +50 ⭐ cüzdanına eklendi!"
                                )
                                statusIsWarning = false
                                statusBanner = "🎉 Sandıktan garantili +$jackpot ⭐ ikramiye çıktı!"
                            }
                        },
                        containerColor = if (canOpenChest) Color(0xFF7C2D12) else Color(0xFFCBD5E1),
                        shadowColor = if (canOpenChest) Color(0xFF451A03) else Color(0xFF94A3B8),
                        styleOption = activeBtnStyle,
                        modifier = Modifier
                            .width(106.dp)
                            .height(48.dp)
                            .testTag("open_treasure_chest_button")
                    ) {
                        Text(
                            text = "Aç (25 ⭐)",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Black,
                            color = if (canOpenChest) Color(0xFFFEF08A) else Color(0xFF475569),
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            }

            // 1.2 KOLEKSİYON TAMAMLAMA BONUS ŞERİDİ (SET ÖDÜLLERİ)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                val accComplete = ownedAccessories.size >= 7
                CollectionBonusCard(
                    title = "👑 Aksesuar Seti",
                    progressText = "${ownedAccessories.size.coerceAtMost(7)}/7",
                    bonusStars = 100,
                    isComplete = accComplete,
                    isClaimed = bonusAccSetClaimed,
                    testTag = "claim_bonus_acc_set",
                    modifier = Modifier.weight(1f),
                    onClaim = {
                        if (accComplete && !bonusAccSetClaimed) {
                            bonusAccSetClaimed = true
                            accPrefs.edit().putBoolean("bonus_acc_set_claimed", true).apply()
                            onAddStars(100)
                            onPlaySound("win")
                            VoiceAudioManager.playHumanVoice(
                                context,
                                "voice_set_acc_done",
                                "Harika! Tüm aksesuar setini tamamladın ve 100 bonus yıldız kazandın!"
                            )
                            statusIsWarning = false
                            statusBanner = "👑 Aksesuar Seti bonusu alındı: +100 ⭐!"
                        }
                    }
                )

                val totalBackCards = BACK_CARD_THEMES_CATALOG.size
                val backComplete = ownedBackCards.size >= totalBackCards
                CollectionBonusCard(
                    title = "🔙 Kart Ustası",
                    progressText = "${ownedBackCards.size.coerceAtMost(totalBackCards)}/$totalBackCards",
                    bonusStars = 75,
                    isComplete = backComplete,
                    isClaimed = bonusBackSetClaimed,
                    testTag = "claim_bonus_back_set",
                    modifier = Modifier.weight(1f),
                    onClaim = {
                        if (backComplete && !bonusBackSetClaimed) {
                            bonusBackSetClaimed = true
                            accPrefs.edit().putBoolean("bonus_back_set_8_claimed", true).apply()
                            onAddStars(75)
                            onPlaySound("win")
                            VoiceAudioManager.playHumanVoice(
                                context,
                                "voice_set_back_done",
                                "Tebrikler! Tüm 8 geri kartı setini tamamladın ve 75 bonus yıldız kazandın!"
                            )
                            statusIsWarning = false
                            statusBanner = "🔙 Kart Ustası bonusu alındı: +75 ⭐!"
                        }
                    }
                )
            }

            // Canlı bildirim şeridi (Satın alma / Uygulama / Yetersiz yıldız)
            AnimatedVisibility(
                visible = statusBanner != null,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                val bg = if (statusIsWarning) Color(0xFFFFF1F2) else Color(0xFFECFDF5)
                val border = if (statusIsWarning) Color(0xFFFB7185) else Color(0xFF34D399)
                val fg = if (statusIsWarning) Color(0xFFBE123C) else Color(0xFF047857)
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = bg,
                    border = BorderStroke(1.8.dp, border),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = statusBanner.orEmpty(),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Black,
                        color = fg,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                    )
                }
            }

            // 2. 2 SATIRLI KOMPAKT 4+3 MAĞAZA KATEGORİ ÇUBUĞU (7 SEKME)
            val allStoreTabs = listOf(
                0 to "🐾 Dostlar",
                1 to "👑 Aksesuar",
                2 to "🎨 Temalar",
                3 to "✍️ Yazı/Stil",
                4 to "🔙 Kart",
                5 to "🎩 Üst Bar",
                6 to "🛸 Alt Menü"
            )
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf(allStoreTabs.take(4), allStoreTabs.drop(4)).forEach { rowTabs ->
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        rowTabs.forEach { (idx, label) ->
                            val selected = selectedTab == idx
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(
                                        when {
                                            selected -> Color(0xFF4F46E5)
                                            isDarkTheme -> cardPalette.surfaceColor
                                            else -> Color.White.copy(alpha = 0.96f)
                                        }
                                    )
                                    .border(
                                        width = if (selected) 2.dp else 1.5.dp,
                                        color = when {
                                            selected -> Color(0xFF312E81)
                                            isDarkTheme -> cardPalette.borderColor
                                            else -> Color(0xFFCBD5E1)
                                        },
                                        shape = RoundedCornerShape(14.dp)
                                    )
                                    .clickable {
                                        onPlaySound("pop")
                                        selectedTab = idx
                                        statusBanner = null
                                    }
                                    .padding(horizontal = 2.dp, vertical = 8.dp)
                                    .testTag("store_tab_$idx")
                            ) {
                                Text(
                                    text = label,
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.Black,
                                    fontFamily = cardPalette.fontFamily,
                                    color = when {
                                        selected -> Color.White
                                        isDarkTheme -> Color.White
                                        else -> Color(0xFF475569)
                                    },
                                    maxLines = 1,
                                    softWrap = false,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }

            // 3. SEÇİLİ KATEGORİ ÜRÜN KARTLARI
            when (selectedTab) {
                // SEKME 0: 8 YAVRU HAYVAN DOSTU (2 Sütunlu Grid)
                0 -> {
                    OWL_COSTUMES.chunked(2).forEach { rowItems ->
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(IntrinsicSize.Max)
                        ) {
                            rowItems.forEach { item ->
                                val isOwned = ownedCostumes.contains(item.id)
                                val isEquipped = selectedPet == item.id
                                Card(
                                    shape = storeCardShape,
                                    colors = CardDefaults.cardColors(containerColor = cardPalette.surfaceColor),
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight()
                                        .border(
                                            if (isEquipped) 3.dp else 1.8.dp,
                                            if (isEquipped) Color(0xFF10B981) else cardPalette.borderColor.copy(alpha = 0.7f),
                                            storeCardShape
                                        )
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(14.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column(
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Box(
                                                contentAlignment = Alignment.Center,
                                                modifier = Modifier
                                                    .size(72.dp)
                                                    .clip(CircleShape)
                                                    .background(item.accentColor.copy(alpha = if (isDarkTheme) 0.25f else 0.12f))
                                            ) {
                                                MascotAvatar(costumeId = item.id, size = 64.dp)
                                            }
                                            Text(
                                                text = "${petEmoji(item.id)} ${item.name}",
                                                fontSize = 14.sp,
                                                fontWeight = FontWeight.Black,
                                                fontFamily = cardPalette.fontFamily,
                                                color = cardPalette.titleColor,
                                                textAlign = TextAlign.Center,
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = petDescription(item.id),
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                fontFamily = cardPalette.fontFamily,
                                                color = cardPalette.subtitleColor,
                                                textAlign = TextAlign.Center,
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }

                                        Spacer(Modifier.height(10.dp))

                                        StoreActionButton(
                                            isEquipped = isEquipped,
                                            isOwned = isOwned,
                                            price = item.price,
                                            availableStars = availableStars,
                                            styleOption = activeBtnStyle,
                                            testTag = "buy_costume_${item.id}",
                                            modifier = Modifier.fillMaxWidth(),
                                            onClick = {
                                                if (isOwned) {
                                                    onPlaySound("pop")
                                                    AppAppearanceState.equippedCostume = item.id
                                                    prefs.edit().putString("equipped_costume", item.id).apply()
                                                    onPetChanged(item.id)
                                                    VoiceAudioManager.playPetVoice(context, "${petEmoji(item.id)} ${item.name}")
                                                    statusIsWarning = false
                                                    statusBanner = "${petEmoji(item.id)} ${item.name} artık seninle!"
                                                } else if (availableStars >= item.price && onSpendStars(item.price)) {
                                                    onPlaySound("win")
                                                    val updated = ownedCostumes + item.id
                                                    ownedCostumes = updated
                                                    AppAppearanceState.equippedCostume = item.id
                                                    prefs.edit()
                                                        .putStringSet("owned_costumes", updated)
                                                        .putString("equipped_costume", item.id)
                                                        .apply()
                                                    onPetChanged(item.id)
                                                    VoiceAudioManager.playPetVoice(context, "${petEmoji(item.id)} ${item.name}")
                                                    statusIsWarning = false
                                                    statusBanner = "🎉 ${item.name} açıldı ve seçildi!"
                                                } else {
                                                    onPlaySound("wrong")
                                                    statusIsWarning = true
                                                    statusBanner = "${(item.price - availableStars).coerceAtLeast(1)} ⭐ daha gerekli!"
                                                }
                                            }
                                        )
                                    }
                                }
                            }
                            if (rowItems.size == 1) Spacer(Modifier.weight(1f))
                        }
                    }
                }

                // SEKME 1: 7 DOST AKSESUARI
                1 -> {
                    PET_ACCESSORIES_LIST.forEach { acc ->
                        val isOwned = ownedAccessories.contains(acc.id)
                        val isEquipped = selectedAccessory == acc.id
                        Card(
                            shape = storeCardShape,
                            colors = CardDefaults.cardColors(containerColor = cardPalette.surfaceColor),
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(
                                    if (isEquipped) 3.dp else 1.8.dp,
                                    if (isEquipped) Color(0xFF10B981) else cardPalette.borderColor.copy(alpha = 0.7f),
                                    storeCardShape
                                )
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier
                                            .size(54.dp)
                                            .clip(CircleShape)
                                            .background(Color(0xFFFEF3C7))
                                            .border(2.dp, Color(0xFFF59E0B), CircleShape)
                                    ) {
                                        Text(acc.emoji, fontSize = 28.sp)
                                    }
                                    Spacer(Modifier.width(12.dp))
                                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Text(
                                            text = acc.name,
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.Black,
                                            fontFamily = cardPalette.fontFamily,
                                            color = cardPalette.titleColor
                                        )
                                        Text(
                                            text = acc.description,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            fontFamily = cardPalette.fontFamily,
                                            color = cardPalette.subtitleColor
                                        )
                                    }
                                }
                                Spacer(Modifier.width(8.dp))
                                StoreActionButton(
                                    isEquipped = isEquipped,
                                    isOwned = isOwned,
                                    price = acc.price,
                                    availableStars = availableStars,
                                    styleOption = activeBtnStyle,
                                    testTag = "buy_accessory_${acc.id}",
                                    modifier = Modifier.width(124.dp),
                                    onClick = {
                                        if (isOwned) {
                                            onPlaySound("pop")
                                            AppAppearanceState.selectedAccessory = acc.id
                                            accPrefs.edit().putString("selected_accessory", acc.id).apply()
                                            onAccessoryChanged(acc.id)
                                            speakPetLine("${acc.name} çok yakıştı! ${getPetVoiceLine("${petEmoji(activePet.id)} ${activePet.name}")}")
                                            statusIsWarning = false
                                            statusBanner = "${acc.emoji} ${acc.name} dostuna giydirildi!"
                                        } else if (availableStars >= acc.price && onSpendStars(acc.price)) {
                                            onPlaySound("win")
                                            val updated = ownedAccessories + acc.id
                                            ownedAccessories = updated
                                            AppAppearanceState.selectedAccessory = acc.id
                                            accPrefs.edit()
                                                .putStringSet("owned_accessories", updated)
                                                .putString("selected_accessory", acc.id)
                                                .apply()
                                            onAccessoryChanged(acc.id)
                                            speakPetLine("Harika! ${acc.name} artık senin!")
                                            statusIsWarning = false
                                            statusBanner = "🎉 ${acc.name} açıldı ve giydirildi!"
                                        } else {
                                            onPlaySound("wrong")
                                            statusIsWarning = true
                                            statusBanner = "${(acc.price - availableStars).coerceAtLeast(1)} ⭐ daha gerekli!"
                                        }
                                    }
                                )
                            }
                        }
                    }
                }

                // SEKME 2: 8 CANLI DÜNYA TEMASI
                2 -> {
                    val activeThemeId = normalizeLivingThemeId(selectedLivingTheme)
                    LIVING_THEMES_CATALOG.forEach { theme ->
                        val isOwned = theme.price == 0 || ownedThemes.contains(theme.id)
                        val isEquipped = activeThemeId == theme.id
                        val isDarkPreview = isDarkLivingTheme(theme.id)
                        Card(
                            shape = storeCardShape,
                            colors = CardDefaults.cardColors(containerColor = cardPalette.surfaceColor),
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(
                                    if (isEquipped) 3.dp else 1.8.dp,
                                    if (isEquipped) Color(0xFF10B981) else cardPalette.borderColor.copy(alpha = 0.7f),
                                    storeCardShape
                                )
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                // Canlı Degrade Dünya Teması Şeridi
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(58.dp)
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(
                                            Brush.horizontalGradient(
                                                listOf(Color(theme.topColor), Color(theme.bottomColor))
                                            )
                                        )
                                        .border(
                                            2.dp,
                                            Color(theme.accentColor).copy(alpha = 0.72f),
                                            RoundedCornerShape(16.dp)
                                        )
                                        .padding(horizontal = 14.dp),
                                    contentAlignment = Alignment.CenterStart
                                ) {
                                    Text(
                                        text = "${theme.emoji}  ${theme.name}",
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Black,
                                        fontFamily = cardPalette.fontFamily,
                                        color = if (isDarkPreview) Color.White else Color(0xFF1E293B),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = theme.description,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        fontFamily = cardPalette.fontFamily,
                                        color = cardPalette.subtitleColor,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    StoreActionButton(
                                        isEquipped = isEquipped,
                                        isOwned = isOwned,
                                        price = theme.price,
                                        availableStars = availableStars,
                                        styleOption = activeBtnStyle,
                                        testTag = "buy_theme_${theme.id}",
                                        modifier = Modifier.width(124.dp),
                                        onClick = {
                                            if (isOwned) {
                                                onPlaySound("pop")
                                                AppAppearanceState.equippedTheme = theme.id
                                                prefs.edit().putString("equipped_theme", theme.id).apply()
                                                onThemeChanged(theme.id)
                                                VoiceAudioManager.speakTurkishSmart(
                                                    context,
                                                    "Harika seçim! Yeni oyun dünyan aktif edildi!"
                                                )
                                                statusIsWarning = false
                                                statusBanner = "${theme.emoji} ${theme.name} dünyası aktif edildi!"
                                            } else if (availableStars >= theme.price && onSpendStars(theme.price)) {
                                                onPlaySound("win")
                                                val updated = ownedThemes + theme.id
                                                ownedThemes = updated
                                                AppAppearanceState.equippedTheme = theme.id
                                                prefs.edit()
                                                    .putStringSet("owned_themes", updated)
                                                    .putString("equipped_theme", theme.id)
                                                    .apply()
                                                onThemeChanged(theme.id)
                                                VoiceAudioManager.speakTurkishSmart(
                                                    context,
                                                    "Harika seçim! Yeni oyun dünyan aktif edildi!"
                                                )
                                                statusIsWarning = false
                                                statusBanner = "🎉 ${theme.name} dünyası açıldı ve aktif edildi!"
                                            } else {
                                                onPlaySound("wrong")
                                                statusIsWarning = true
                                                statusBanner = "${(theme.price - availableStars).coerceAtLeast(1)} ⭐ daha gerekli!"
                                            }
                                        }
                                    )
                                }
                            }
                        }
                    }
                }

                // SEKME 3: YAZI TİPLERİ VE 3D DÜĞME STİLLERİ
                3 -> {
                    val sectionHeaderColor = if (isDarkTheme) Color.White else Color(0xFF1E293B)
                    Text(
                        text = "✍️ Yazı Tipleri",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Black,
                        fontFamily = cardPalette.fontFamily,
                        color = sectionHeaderColor,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                    PREMIUM_FONTS.forEach { fontOpt ->
                        val isOwned = ownedFonts.contains(fontOpt.id)
                        val isEquipped = selectedFontStyle == fontOpt.id
                        Card(
                            shape = storeCardShape,
                            colors = CardDefaults.cardColors(containerColor = cardPalette.surfaceColor),
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(
                                    if (isEquipped) 3.dp else 1.8.dp,
                                    if (isEquipped) Color(0xFF10B981) else cardPalette.borderColor.copy(alpha = 0.7f),
                                    storeCardShape
                                )
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp)
                            ) {
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Text(
                                        text = fontOpt.name,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Black,
                                        fontFamily = fontOpt.fontFamily,
                                        color = cardPalette.titleColor
                                    )
                                    Text(
                                        text = fontOpt.sampleText,
                                        fontSize = 15.sp,
                                        fontFamily = fontOpt.fontFamily,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isDarkTheme) Color(0xFFA5B4FC) else Color(0xFF4F46E5)
                                    )
                                    Text(
                                        text = fontDescription(fontOpt.id),
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        fontFamily = cardPalette.fontFamily,
                                        color = cardPalette.subtitleColor
                                    )
                                }
                                Spacer(Modifier.width(8.dp))
                                StoreActionButton(
                                    isEquipped = isEquipped,
                                    isOwned = isOwned,
                                    price = fontOpt.price,
                                    availableStars = availableStars,
                                    styleOption = activeBtnStyle,
                                    testTag = "buy_font_${fontOpt.id}",
                                    modifier = Modifier.width(124.dp),
                                    onClick = {
                                        if (isOwned) {
                                            onPlaySound("pop")
                                            AppAppearanceState.equippedFont = fontOpt.id
                                            prefs.edit().putString("equipped_font", fontOpt.id).apply()
                                            onFontChanged(fontOpt.id)
                                            speakPetLine("Harika! ${fontOpt.name} yazı tipi uygulandı!")
                                            statusIsWarning = false
                                            statusBanner = "✍️ ${fontOpt.name} yazı tipi uygulandı!"
                                        } else if (availableStars >= fontOpt.price && onSpendStars(fontOpt.price)) {
                                            onPlaySound("win")
                                            val updated = ownedFonts + fontOpt.id
                                            ownedFonts = updated
                                            AppAppearanceState.equippedFont = fontOpt.id
                                            prefs.edit()
                                                .putStringSet("owned_fonts", updated)
                                                .putString("equipped_font", fontOpt.id)
                                                .apply()
                                            onFontChanged(fontOpt.id)
                                            speakPetLine("Tebrikler! ${fontOpt.name} yazı tipi açıldı ve uygulandı!")
                                            statusIsWarning = false
                                            statusBanner = "🎉 ${fontOpt.name} yazı tipi açıldı!"
                                        } else {
                                            onPlaySound("wrong")
                                            statusIsWarning = true
                                            statusBanner = "${(fontOpt.price - availableStars).coerceAtLeast(1)} ⭐ daha gerekli!"
                                        }
                                    }
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(4.dp))

                    Text(
                        text = "🟦 3D Düğme Stilleri",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Black,
                        fontFamily = cardPalette.fontFamily,
                        color = sectionHeaderColor
                    )
                    PREMIUM_BUTTON_STYLES.forEach { btnOpt ->
                        val isOwned = ownedButtons.contains(btnOpt.id)
                        val isEquipped = selectedButtonStyle == btnOpt.id
                        Card(
                            shape = storeCardShape,
                            colors = CardDefaults.cardColors(containerColor = cardPalette.surfaceColor),
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(
                                    if (isEquipped) 3.dp else 1.8.dp,
                                    if (isEquipped) Color(0xFF10B981) else cardPalette.borderColor.copy(alpha = 0.7f),
                                    storeCardShape
                                )
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(btnOpt.icon, fontSize = 28.sp)
                                    Spacer(Modifier.width(10.dp))
                                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Text(
                                            text = btnOpt.name,
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.Black,
                                            fontFamily = cardPalette.fontFamily,
                                            color = cardPalette.titleColor
                                        )
                                        Text(
                                            text = buttonStyleDescription(btnOpt.id),
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            fontFamily = cardPalette.fontFamily,
                                            color = cardPalette.subtitleColor
                                        )
                                    }
                                }
                                Spacer(Modifier.width(8.dp))
                                StoreActionButton(
                                    isEquipped = isEquipped,
                                    isOwned = isOwned,
                                    price = btnOpt.price,
                                    availableStars = availableStars,
                                    styleOption = btnOpt,
                                    testTag = "buy_btn_${btnOpt.id}",
                                    modifier = Modifier.width(124.dp),
                                    onClick = {
                                        if (isOwned) {
                                            onPlaySound("pop")
                                            AppAppearanceState.equippedButtonStyle = btnOpt.id
                                            prefs.edit().putString("equipped_button_style", btnOpt.id).apply()
                                            onButtonStyleChanged(btnOpt.id)
                                            speakPetLine("Süper! ${btnOpt.name} düğme stili uygulandı!")
                                            statusIsWarning = false
                                            statusBanner = "🟦 ${btnOpt.name} düğme stili uygulandı!"
                                        } else if (availableStars >= btnOpt.price && onSpendStars(btnOpt.price)) {
                                            onPlaySound("win")
                                            val updated = ownedButtons + btnOpt.id
                                            ownedButtons = updated
                                            AppAppearanceState.equippedButtonStyle = btnOpt.id
                                            prefs.edit()
                                                .putStringSet("owned_buttons", updated)
                                                .putString("equipped_button_style", btnOpt.id)
                                                .apply()
                                            onButtonStyleChanged(btnOpt.id)
                                            speakPetLine("Tebrikler! ${btnOpt.name} düğme stili açıldı ve uygulandı!")
                                            statusIsWarning = false
                                            statusBanner = "🎉 ${btnOpt.name} düğme stili açıldı!"
                                        } else {
                                            onPlaySound("wrong")
                                            statusIsWarning = true
                                            statusBanner = "${(btnOpt.price - availableStars).coerceAtLeast(1)} ⭐ daha gerekli!"
                                        }
                                    }
                                )
                            }
                        }
                    }
                }

                // SEKME 4: 8 EFSANEVİ 3D GERİ DÖN DÜĞME KARTI TASARIMI
                4 -> {
                    BACK_CARD_THEMES_CATALOG.forEach { cardStyle ->
                        val isOwned = cardStyle.price == 0 || ownedBackCards.contains(cardStyle.id)
                        val isSelected = selectedBackCardStyle == cardStyle.id

                        Card(
                            shape = storeCardShape,
                            colors = CardDefaults.cardColors(containerColor = cardPalette.surfaceColor),
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(
                                    if (isSelected) 3.dp else 1.8.dp,
                                    if (isSelected) Color(0xFF10B981) else cardPalette.borderColor.copy(alpha = 0.7f),
                                    storeCardShape
                                )
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                // Canlı 3D Dönüş Kartı Önizlemesi (Ortak StyledBackButtonCard)
                                StyledBackButtonCard(
                                    styleId = cardStyle.id,
                                    label = "Kategorilere Dön • Örnek",
                                    fontFamily = cardPalette.fontFamily,
                                    onClick = { onPlaySound("pop") }
                                )

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(2.dp)
                                    ) {
                                        Text(
                                            text = "${cardStyle.emoji} ${cardStyle.name}",
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.Black,
                                            fontFamily = cardPalette.fontFamily,
                                            color = cardPalette.titleColor
                                        )
                                        Text(
                                            text = cardStyle.description,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            fontFamily = cardPalette.fontFamily,
                                            color = cardPalette.subtitleColor
                                        )
                                    }
                                    Spacer(Modifier.width(8.dp))
                                    StoreActionButton(
                                        isEquipped = isSelected,
                                        isOwned = isOwned,
                                        price = cardStyle.price,
                                        availableStars = availableStars,
                                        styleOption = activeBtnStyle,
                                        testTag = "buy_back_card_${cardStyle.id}",
                                        modifier = Modifier.width(124.dp),
                                        onClick = {
                                            if (isOwned) {
                                                onPlaySound("pop")
                                                AppAppearanceState.selectedBackCardStyle = cardStyle.id
                                                prefs.edit().putString("selected_back_card_style", cardStyle.id).apply()
                                                onBackCardChanged(cardStyle.id)
                                                speakPetLine("Harika! ${cardStyle.name} geri kartı uygulandı!")
                                                statusIsWarning = false
                                                statusBanner = "${cardStyle.emoji} ${cardStyle.name} uygulandı!"
                                            } else if (availableStars >= cardStyle.price && onSpendStars(cardStyle.price)) {
                                                onPlaySound("win")
                                                val updated = ownedBackCards + cardStyle.id
                                                ownedBackCards = updated
                                                AppAppearanceState.selectedBackCardStyle = cardStyle.id
                                                prefs.edit()
                                                    .putStringSet("owned_back_cards", updated)
                                                    .putString("selected_back_card_style", cardStyle.id)
                                                    .apply()
                                                onBackCardChanged(cardStyle.id)
                                                speakPetLine("Tebrikler! ${cardStyle.name} geri kartı açıldı ve uygulandı!")
                                                statusIsWarning = false
                                                statusBanner = "🎉 ${cardStyle.name} açıldı ve uygulandı!"
                                            } else {
                                                onPlaySound("wrong")
                                                statusIsWarning = true
                                                statusBanner = "${(cardStyle.price - availableStars).coerceAtLeast(1)} ⭐ daha gerekli!"
                                            }
                                        }
                                    )
                                }
                            }
                        }
                    }
                }

                // SEKME 5: 6 PREMIUM ÜST HEADER TASARIMI
                5 -> {
                    PREMIUM_HEADER_CATALOG.forEach { hdr ->
                        val isOwned = hdr.price == 0 || ownedHeaders.contains(hdr.id)
                        val isEquipped = selectedHeaderStyle == hdr.id

                        Card(
                            shape = storeCardShape,
                            colors = CardDefaults.cardColors(containerColor = cardPalette.surfaceColor),
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(
                                    if (isEquipped) 3.dp else 1.8.dp,
                                    if (isEquipped) Color(0xFF10B981) else cardPalette.borderColor.copy(alpha = 0.7f),
                                    storeCardShape
                                )
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                // Canlı Üst Bar Mini Önizlemesi
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(
                                            Brush.horizontalGradient(
                                                listOf(Color(hdr.startColor), Color(hdr.endColor))
                                            )
                                        )
                                        .border(2.dp, Color(hdr.borderColor), RoundedCornerShape(16.dp))
                                        .padding(horizontal = 12.dp, vertical = 10.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Surface(
                                            shape = RoundedCornerShape(16.dp),
                                            color = Color(hdr.activePillColor),
                                            border = BorderStroke(1.2.dp, Color(hdr.borderColor).copy(alpha = 0.75f))
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                            ) {
                                                Text(hdr.emoji, fontSize = 15.sp)
                                                Text(
                                                    text = activePet.name.substringBefore(" "),
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.Black,
                                                    fontFamily = cardPalette.fontFamily,
                                                    color = Color(hdr.contentColor)
                                                )
                                            }
                                        }
                                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            Surface(
                                                shape = RoundedCornerShape(12.dp),
                                                color = Color(0xFFFEF3C7)
                                            ) {
                                                Text(
                                                    text = "⭐ $availableStars",
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.Black,
                                                    color = Color(0xFF78350F),
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                                )
                                            }
                                            Surface(
                                                shape = CircleShape,
                                                color = Color(hdr.activePillColor)
                                            ) {
                                                Text(
                                                    text = "🔊",
                                                    fontSize = 12.sp,
                                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp)
                                                )
                                            }
                                        }
                                    }
                                }

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(2.dp)
                                    ) {
                                        Text(
                                            text = "${hdr.emoji} ${hdr.name}",
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.Black,
                                            fontFamily = cardPalette.fontFamily,
                                            color = cardPalette.titleColor
                                        )
                                        Text(
                                            text = hdr.description,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            fontFamily = cardPalette.fontFamily,
                                            color = cardPalette.subtitleColor
                                        )
                                    }
                                    Spacer(Modifier.width(8.dp))
                                    StoreActionButton(
                                        isEquipped = isEquipped,
                                        isOwned = isOwned,
                                        price = hdr.price,
                                        availableStars = availableStars,
                                        styleOption = activeBtnStyle,
                                        testTag = "buy_header_${hdr.id}",
                                        modifier = Modifier.width(124.dp),
                                        onClick = {
                                            if (isOwned) {
                                                onPlaySound("pop")
                                                AppAppearanceState.equippedHeaderStyle = hdr.id
                                                prefs.edit().putString("equipped_header_style", hdr.id).apply()
                                                onHeaderStyleChanged(hdr.id)
                                                VoiceAudioManager.speakTurkishSmart(
                                                    context,
                                                    "Harika! ${hdr.name} üst barı uygulandı!"
                                                )
                                                statusIsWarning = false
                                                statusBanner = "${hdr.emoji} ${hdr.name} üst barı aktif edildi!"
                                            } else if (availableStars >= hdr.price && onSpendStars(hdr.price)) {
                                                onPlaySound("win")
                                                val updated = ownedHeaders + hdr.id
                                                ownedHeaders = updated
                                                AppAppearanceState.equippedHeaderStyle = hdr.id
                                                prefs.edit()
                                                    .putStringSet("owned_headers", updated)
                                                    .putString("equipped_header_style", hdr.id)
                                                    .apply()
                                                onHeaderStyleChanged(hdr.id)
                                                VoiceAudioManager.speakTurkishSmart(
                                                    context,
                                                    "Tebrikler! ${hdr.name} üst barı açıldı ve uygulandı!"
                                                )
                                                statusIsWarning = false
                                                statusBanner = "🎉 ${hdr.name} üst barı açıldı!"
                                            } else {
                                                onPlaySound("wrong")
                                                statusIsWarning = true
                                                statusBanner = "${(hdr.price - availableStars).coerceAtLeast(1)} ⭐ daha gerekli!"
                                            }
                                        }
                                    )
                                }
                            }
                        }
                    }
                }

                // SEKME 6: 6 PREMIUM ALT FOOTER TASARIMI
                6 -> {
                    PREMIUM_FOOTER_CATALOG.forEach { ftr ->
                        val isOwned = ftr.price == 0 || ownedFooters.contains(ftr.id)
                        val isEquipped = selectedFooterStyle == ftr.id

                        Card(
                            shape = storeCardShape,
                            colors = CardDefaults.cardColors(containerColor = cardPalette.surfaceColor),
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(
                                    if (isEquipped) 3.dp else 1.8.dp,
                                    if (isEquipped) Color(0xFF10B981) else cardPalette.borderColor.copy(alpha = 0.7f),
                                    storeCardShape
                                )
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                // Canlı Alt Menü Mini Önizlemesi
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(
                                            Brush.horizontalGradient(
                                                listOf(Color(ftr.startColor), Color(ftr.endColor))
                                            )
                                        )
                                        .border(2.dp, Color(ftr.borderColor), RoundedCornerShape(16.dp))
                                        .padding(horizontal = 10.dp, vertical = 8.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceEvenly,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        listOf("🎮 Oyunlar", "📅 Günlük", "📊 Analiz", "🛍️ Mağaza").forEachIndexed { tabIdx, lbl ->
                                            val active = tabIdx == 3
                                            Surface(
                                                shape = RoundedCornerShape(12.dp),
                                                color = if (active) Color(ftr.activePillColor) else Color.Transparent,
                                                border = if (active) BorderStroke(1.dp, Color(ftr.borderColor)) else null
                                            ) {
                                                Text(
                                                    text = lbl,
                                                    fontSize = 9.5.sp,
                                                    fontWeight = if (active) FontWeight.Black else FontWeight.Bold,
                                                    fontFamily = cardPalette.fontFamily,
                                                    color = if (active) Color(ftr.contentColor) else Color(ftr.contentColor).copy(alpha = 0.7f),
                                                    maxLines = 1,
                                                    softWrap = false,
                                                    overflow = TextOverflow.Ellipsis,
                                                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 4.dp)
                                                )
                                            }
                                        }
                                    }
                                }

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(2.dp)
                                    ) {
                                        Text(
                                            text = "${ftr.emoji} ${ftr.name}",
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.Black,
                                            fontFamily = cardPalette.fontFamily,
                                            color = cardPalette.titleColor
                                        )
                                        Text(
                                            text = ftr.description,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            fontFamily = cardPalette.fontFamily,
                                            color = cardPalette.subtitleColor
                                        )
                                    }
                                    Spacer(Modifier.width(8.dp))
                                    StoreActionButton(
                                        isEquipped = isEquipped,
                                        isOwned = isOwned,
                                        price = ftr.price,
                                        availableStars = availableStars,
                                        styleOption = activeBtnStyle,
                                        testTag = "buy_footer_${ftr.id}",
                                        modifier = Modifier.width(124.dp),
                                        onClick = {
                                            if (isOwned) {
                                                onPlaySound("pop")
                                                AppAppearanceState.equippedFooterStyle = ftr.id
                                                prefs.edit().putString("equipped_footer_style", ftr.id).apply()
                                                onFooterStyleChanged(ftr.id)
                                                VoiceAudioManager.speakTurkishSmart(
                                                    context,
                                                    "Süper! ${ftr.name} alt menüsü uygulandı!"
                                                )
                                                statusIsWarning = false
                                                statusBanner = "${ftr.emoji} ${ftr.name} alt menüsü aktif edildi!"
                                            } else if (availableStars >= ftr.price && onSpendStars(ftr.price)) {
                                                onPlaySound("win")
                                                val updated = ownedFooters + ftr.id
                                                ownedFooters = updated
                                                AppAppearanceState.equippedFooterStyle = ftr.id
                                                prefs.edit()
                                                    .putStringSet("owned_footers", updated)
                                                    .putString("equipped_footer_style", ftr.id)
                                                    .apply()
                                                onFooterStyleChanged(ftr.id)
                                                VoiceAudioManager.speakTurkishSmart(
                                                    context,
                                                    "Tebrikler! ${ftr.name} alt menüsü açıldı ve uygulandı!"
                                                )
                                                statusIsWarning = false
                                                statusBanner = "🎉 ${ftr.name} alt menüsü açıldı!"
                                            } else {
                                                onPlaySound("wrong")
                                                statusIsWarning = true
                                                statusBanner = "${(ftr.price - availableStars).coerceAtLeast(1)} ⭐ daha gerekli!"
                                            }
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 4. ALT BİLGİ BANDI (Yıldız Kazanma İpucu)
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = Color(0xFFFEF3C7),
                border = BorderStroke(1.8.dp, Color(0xFFF59E0B)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("store_tip_banner")
            ) {
                Text(
                    text = "💡 İpucu: Oyunlarda her doğru cevap +3 ⭐ (komboyla +6 ⭐), '📅 Günlük' 3'lü görevi ise +15 ⭐ Bonus kazandırır!",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Black,
                    color = Color(0xFF78350F),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)
                )
            }

            VersionFooter()
        }
    }

    // Hazine Sandığı Ödül Penceresi (AlertDialog)
    chestReward?.let { reward ->
        AlertDialog(
            onDismissRequest = { chestReward = null },
            containerColor = Color(0xFFFFFBEB),
            shape = RoundedCornerShape(activeBtnStyle.cornerRadius.coerceIn(20.dp, 30.dp)),
            title = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(text = reward.emoji, fontSize = 54.sp)
                    Text(
                        text = "🎉 Hazine Sandığı Açıldı!",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Black,
                        fontFamily = cardPalette.fontFamily,
                        color = Color(0xFF78350F),
                        textAlign = TextAlign.Center
                    )
                }
            },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = reward.title,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Black,
                        fontFamily = cardPalette.fontFamily,
                        color = Color(0xFF1E293B),
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = reward.subtitle,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = cardPalette.fontFamily,
                        color = Color(0xFF475569),
                        textAlign = TextAlign.Center
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onPlaySound("pop")
                        chestReward = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF16A34A)),
                    shape = RoundedCornerShape(activeBtnStyle.cornerRadius),
                    border = if (activeBtnStyle.borderColor != null && activeBtnStyle.borderWidth > 0.dp) {
                        BorderStroke(activeBtnStyle.borderWidth, activeBtnStyle.borderColor)
                    } else null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("treasure_reward_ok_button")
                ) {
                    Text(
                        text = "Harika!",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Black,
                        fontFamily = cardPalette.fontFamily,
                        color = Color.White
                    )
                }
            }
        )
    }
}

@Composable
private fun CollectionBonusCard(
    title: String,
    progressText: String,
    bonusStars: Int,
    isComplete: Boolean,
    isClaimed: Boolean,
    testTag: String,
    modifier: Modifier = Modifier,
    onClaim: () -> Unit
) {
    val bgColor = when {
        isClaimed -> Color(0xFFECFDF5)
        isComplete -> Color(0xFFDCFCE7)
        else -> Color.White.copy(alpha = 0.96f)
    }
    val borderColor = when {
        isClaimed -> Color(0xFF10B981)
        isComplete -> Color(0xFF16A34A)
        else -> Color(0xFFCBD5E1)
    }

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = bgColor),
        modifier = modifier.border(2.dp, borderColor, RoundedCornerShape(20.dp))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "$title: $progressText",
                fontSize = 12.sp,
                fontWeight = FontWeight.Black,
                color = Color(0xFF1E293B),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(
                        when {
                            isClaimed -> Color(0xFFD1FAE5)
                            isComplete -> Color(0xFF16A34A)
                            else -> Color(0xFFF1F5F9)
                        }
                    )
                    .border(
                        width = 1.5.dp,
                        color = when {
                            isClaimed -> Color(0xFF10B981)
                            isComplete -> Color(0xFF15803D)
                            else -> Color(0xFFCBD5E1)
                        },
                        shape = RoundedCornerShape(14.dp)
                    )
                    .clickable(enabled = isComplete && !isClaimed, onClick = onClaim)
                    .padding(horizontal = 8.dp, vertical = 6.dp)
                    .testTag(testTag)
            ) {
                Text(
                    text = when {
                        isClaimed -> "✅ +$bonusStars ⭐ Alındı"
                        isComplete -> "🎁 +$bonusStars ⭐ Al"
                        else -> "Ödül: +$bonusStars ⭐"
                    },
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Black,
                    color = when {
                        isClaimed -> Color(0xFF047857)
                        isComplete -> Color.White
                        else -> Color(0xFF64748B)
                    },
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun HeroBadgePill(
    text: String,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = Color.White.copy(alpha = 0.16f),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.28f)),
        modifier = modifier
    ) {
        Text(
            text = text,
            fontSize = 10.sp,
            fontWeight = FontWeight.ExtraBold,
            color = Color.White,
            textAlign = TextAlign.Center,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 6.dp)
        )
    }
}

@Composable
private fun StoreActionButton(
    isEquipped: Boolean,
    isOwned: Boolean,
    price: Int,
    availableStars: Int,
    styleOption: StoreButtonStyleOption,
    testTag: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val canAfford = availableStars >= price
    StorePremiumButton(
        onClick = onClick,
        containerColor = when {
            isEquipped -> Color(0xFF10B981)
            isOwned -> Color(0xFF2563EB)
            canAfford -> Color(0xFFF59E0B)
            else -> Color(0xFFCBD5E1)
        },
        shadowColor = when {
            isEquipped -> Color(0xFF047857)
            isOwned -> Color(0xFF1D4ED8)
            canAfford -> Color(0xFFD97706)
            else -> Color(0xFF94A3B8)
        },
        styleOption = styleOption,
        modifier = modifier
            .height(48.dp)
            .testTag(testTag)
    ) {
        Text(
            text = when {
                isEquipped -> "Kullanılıyor ✅"
                isOwned -> "Uygula"
                else -> "Satın Al ($price ⭐)"
            },
            fontSize = 11.sp,
            fontWeight = FontWeight.Black,
            color = if (!isOwned && !canAfford) Color(0xFF475569) else Color.White,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 6.dp)
        )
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
