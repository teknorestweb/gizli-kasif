package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.WordsData
import com.example.model.GameModeInfo
import com.example.model.GameType
import com.example.model.SubjectCategory
import com.example.ui.components.MascotAvatar
import com.example.ui.components.VersionFooter

@Composable
fun GamesHubScreen(
    playerName: String,
    totalStars: Int = 0,
    equippedCostumeId: String = LocalAppAppearance.current.selectedPet,
    equippedAccessoryId: String = LocalAppAppearance.current.selectedAccessory,
    equippedThemeId: String = LocalAppAppearance.current.selectedLivingTheme,
    equippedFontId: String = LocalAppAppearance.current.selectedFontStyle,
    equippedButtonStyleId: String = LocalAppAppearance.current.selectedButtonStyle,
    selectedBackCardStyle: String = LocalAppAppearance.current.selectedBackCardStyle,
    onMascotTap: () -> Unit,
    onPlayNowClick: () -> Unit,
    onAdventureClick: () -> Unit,
    onGameCardClick: (GameModeInfo) -> Unit,
    modifier: Modifier = Modifier
) {
    val cardPalette = remember(equippedThemeId, equippedFontId, equippedButtonStyleId) {
        resolveDynamicCardPalette(equippedThemeId, equippedFontId, equippedButtonStyleId)
    }
    val isDarkTheme = remember(equippedThemeId) { isDarkLivingTheme(equippedThemeId) }
    val btnStyle = remember(equippedButtonStyleId) {
        AppAppearanceState.getActiveButtonOption(equippedButtonStyleId)
    }
    var selectedSubject by remember { mutableStateOf(SubjectCategory.TURKISH) }
    var activeCategoryKey by remember { mutableStateOf<String?>(null) }

    val subjectGames = remember(selectedSubject) {
        WordsData.gameModes.filter { it.subject == selectedSubject }
    }
    val sections = remember(selectedSubject, subjectGames) {
        buildSubCategorySections(selectedSubject, subjectGames)
    }
    val activeCategory = remember(sections, activeCategoryKey) {
        sections.find { it.key == activeCategoryKey }
    }

    BackHandler(enabled = activeCategory != null) {
        activeCategoryKey = null
    }

    BoxWithConstraints(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        val columns = if (maxWidth >= 600.dp) 3 else 2

        AnimatedContent(
            targetState = activeCategory,
            transitionSpec = {
                if (targetState != null) {
                    (slideInHorizontally(tween(240)) { it / 5 } + fadeIn(tween(200)))
                        .togetherWith(slideOutHorizontally(tween(200)) { -it / 5 } + fadeOut(tween(150)))
                } else {
                    (slideInHorizontally(tween(240)) { -it / 5 } + fadeIn(tween(200)))
                        .togetherWith(slideOutHorizontally(tween(200)) { it / 5 } + fadeOut(tween(150)))
                }
            },
            label = "category_fullscreen_transition"
        ) { currentCategory ->
            if (currentCategory == null) {
                // Sadeleştirilmiş Ana Ekran: Yavru Dost + Yıldız + 3 Ders Çubuğu + 2 Büyük Kategori Kartı
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 760.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    item {
                        CompactPetStarsHeader(
                            playerName = playerName,
                            totalStars = totalStars,
                            equippedCostumeId = equippedCostumeId,
                            equippedAccessoryId = equippedAccessoryId,
                            isDarkTheme = isDarkTheme,
                            fontFamily = cardPalette.fontFamily,
                            onMascotTap = onMascotTap,
                            onAdventureClick = onAdventureClick
                        )
                    }

                    item {
                        val chipShape = RoundedCornerShape(btnStyle.cornerRadius)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            val tabs = listOf(
                                SubjectTab(SubjectCategory.TURKISH, "📚 Türkçe", Color(0xFF0284C7)),
                                SubjectTab(SubjectCategory.MATH, "🔢 Mat.", Color(0xFF0D9488)),
                                SubjectTab(SubjectCategory.LIFE_SCIENCE, "🌍 Hayat", Color(0xFF16A34A)),
                                SubjectTab(SubjectCategory.ENGLISH, "🇬🇧 İng.", Color(0xFF7C3AED))
                            )
                            tabs.forEach { tab ->
                                val isSelected = selectedSubject == tab.category
                                Surface(
                                    shape = chipShape,
                                    color = when {
                                        isSelected -> tab.accent
                                        isDarkTheme -> cardPalette.surfaceColor
                                        else -> Color.White.copy(alpha = 0.96f)
                                    },
                                    border = when {
                                        isSelected && btnStyle.borderColor != null && btnStyle.borderWidth > 0.dp ->
                                            BorderStroke(btnStyle.borderWidth, btnStyle.borderColor)
                                        isSelected -> BorderStroke(2.dp, tab.accent)
                                        isDarkTheme -> BorderStroke(1.8.dp, cardPalette.borderColor.copy(alpha = 0.7f))
                                        else -> BorderStroke(1.8.dp, tab.accent.copy(alpha = 0.35f))
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 52.dp)
                                        .clip(chipShape)
                                        .clickable {
                                            selectedSubject = tab.category
                                            activeCategoryKey = null
                                        }
                                        .testTag("subject_chip_${tab.category.name.lowercase()}")
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier.padding(horizontal = 2.dp, vertical = 8.dp)
                                    ) {
                                        Text(
                                            text = tab.label,
                                            style = MaterialTheme.typography.labelMedium.copy(
                                                fontSize = 10.5.sp,
                                                fontWeight = FontWeight.Black,
                                                fontFamily = cardPalette.fontFamily
                                            ),
                                            color = when {
                                                isSelected -> Color.White
                                                isDarkTheme -> Color.White
                                                else -> tab.accent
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

                    // Yalnızca seçili dersin 2 büyük Kategori Kartı
                    sections.forEach { section ->
                        item(key = "big_cat_${section.key}") {
                            BigCategoryCard(
                                section = section,
                                cardPalette = cardPalette,
                                equippedThemeId = equippedThemeId,
                                equippedButtonStyleId = equippedButtonStyleId,
                                cornerRadius = btnStyle.cornerRadius.coerceIn(16.dp, 26.dp),
                                onClick = { activeCategoryKey = section.key }
                            )
                        }
                    }

                    item {
                        Spacer(modifier = Modifier.height(4.dp))
                        VersionFooter()
                    }
                }
            } else {
                // Tam Ekran Kategori Sayfası: Mağaza Uyumlu Geri Dön Kartı + Yalnızca Bu Kategorinin Oyunları
                val categoryRows = remember(currentCategory, columns) {
                    currentCategory.games.chunked(columns)
                }
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 760.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    item(key = "back_card_${currentCategory.key}") {
                        StyledBackCategoryCard(
                            styleId = selectedBackCardStyle,
                            fontFamily = cardPalette.fontFamily,
                            categoryTitle = currentCategory.title,
                            gameCount = currentCategory.games.size,
                            onBackClick = { activeCategoryKey = null }
                        )
                    }

                    items(categoryRows.size, key = { idx -> "row_${currentCategory.key}_$idx" }) { rowIdx ->
                        val rowItems = categoryRows[rowIdx]
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(IntrinsicSize.Max),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            rowItems.forEach { game ->
                                GameModePreviewCard(
                                    game = game,
                                    cardPalette = cardPalette,
                                    equippedThemeId = equippedThemeId,
                                    equippedButtonStyleId = equippedButtonStyleId,
                                    cornerRadius = btnStyle.cornerRadius.coerceIn(16.dp, 26.dp),
                                    onClick = { onGameCardClick(game) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight()
                                )
                            }
                            repeat(columns - rowItems.size) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }

                    item {
                        VersionFooter()
                    }
                }
            }
        }
    }
}

private data class SubjectTab(
    val category: SubjectCategory,
    val label: String,
    val accent: Color
)

private data class SubCategorySection(
    val key: String,
    val title: String,
    val summary: String,
    val accent: Color,
    val container: Color,
    val border: Color,
    val games: List<GameModeInfo>
)

private fun buildSubCategorySections(
    selectedSubject: SubjectCategory,
    games: List<GameModeInfo>
): List<SubCategorySection> {
    val allDefs = listOf(
        Triple("kelime_yazim", SubjectCategory.TURKISH, SubCategorySection(
            key = "kelime_yazim",
            title = "🔤 Kelime & Yazım Atölyesi",
            summary = "Balonlar, raylar, düello ve sihirli kazanla yazım kurallarını pekiştir",
            accent = Color(0xFF0284C7),
            container = Color(0xFFE0F2FE),
            border = Color(0xFF38BDF8),
            games = emptyList()
        )),
        Triple("okuma_hikaye", SubjectCategory.TURKISH, SubCategorySection(
            key = "okuma_hikaye",
            title = "📖 Okuma, Dinleme & Hikâye Atölyesi",
            summary = "Hafıza kartları, cümle dedektifi, sesli dikte ve masal tamamlama",
            accent = Color(0xFF7C3AED),
            container = Color(0xFFEDE9FE),
            border = Color(0xFFA78BFA),
            games = emptyList()
        )),
        Triple("sayilar_islem", SubjectCategory.MATH, SubCategorySection(
            key = "sayilar_islem",
            title = "➕ Sayılar & Dört İşlem",
            summary = "Toplama-çıkarma, 2 adımlı problemler, çarpım ve basamak değeri",
            accent = Color(0xFF4F46E5),
            container = Color(0xFFE0E7FF),
            border = Color(0xFF818CF8),
            games = emptyList()
        )),
        Triple("olcme_geometri", SubjectCategory.MATH, SubCategorySection(
            key = "olcme_geometri",
            title = "📐 Ölçme, Saat & Geometri",
            summary = "Analog saat okuma, geometrik şekiller ve paralarımız (TL / Kuruş)",
            accent = Color(0xFF0D9488),
            container = Color(0xFFCCFBF1),
            border = Color(0xFF2DD4BF),
            games = emptyList()
        )),
        Triple("trafik_guvenli", SubjectCategory.LIFE_SCIENCE, SubCategorySection(
            key = "trafik_guvenli",
            title = "🚦 Trafik & Güvenli Hayat",
            summary = "Trafik lambaları, polis işaretleri, resmi KGM levhaları ve güvenli geçiş",
            accent = Color(0xFFEA580C),
            container = Color(0xFFFFEDD5),
            border = Color(0xFFFB923C),
            games = emptyList()
        )),
        Triple("saglik_dunyamiz", SubjectCategory.LIFE_SCIENCE, SubCategorySection(
            key = "saglik_dunyamiz",
            title = "🍎 Sağlıklı Yaşam & Dünyamız",
            summary = "Sağlıklı beslenme, hijyen, yönler, mevsimler ve milli bayramlarımız",
            accent = Color(0xFF059669),
            container = Color(0xFFD1FAE5),
            border = Color(0xFF34D399),
            games = emptyList()
        )),
        Triple("eng_colors_numbers", SubjectCategory.ENGLISH, SubCategorySection(
            key = "eng_colors_numbers",
            title = "🎨 Words, Colors & Numbers",
            summary = "Renkler, sayılar, sınıf eşyaları, meyveler ve harf ustası",
            accent = Color(0xFF7C3AED),
            container = Color(0xFFF3E8FF),
            border = Color(0xFFA78BFA),
            games = emptyList()
        )),
        Triple("eng_animals_greetings", SubjectCategory.ENGLISH, SubCategorySection(
            key = "eng_animals_greetings",
            title = "🐶 Animals & Greetings",
            summary = "Hayvanlar, selamlaşma, vücudumuz, ailemiz ve duygular",
            accent = Color(0xFFDB2777),
            container = Color(0xFFFCE7F3),
            border = Color(0xFFF472B6),
            games = emptyList()
        )),
        Triple("eng_theme3_body_eyes_hair", SubjectCategory.ENGLISH, SubCategorySection(
            key = "eng_theme3_body_eyes_hair",
            title = "🧒 Theme 3: Body, Eyes & Hair",
            summary = "Vücut bölümleri, göz & saç renkleri, robot doktor, harf defteri ve Simon Says final arenası (7 oyun)",
            accent = Color(0xFF0284C7),
            container = Color(0xFFE0F2FE),
            border = Color(0xFF38BDF8),
            games = emptyList()
        ))
    )

    return allDefs
        .filter { selectedSubject == SubjectCategory.ALL || it.second == selectedSubject }
        .mapNotNull { (key, _, template) ->
            val matched = games.filter { it.subCategory == key }
            if (matched.isEmpty()) null else template.copy(games = matched)
        }
}

@Composable
private fun CompactPetStarsHeader(
    playerName: String,
    totalStars: Int,
    equippedCostumeId: String,
    equippedAccessoryId: String,
    isDarkTheme: Boolean,
    fontFamily: FontFamily,
    onMascotTap: () -> Unit,
    onAdventureClick: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier
                .weight(1f)
                .clip(RoundedCornerShape(22.dp))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = ripple(),
                    onClick = onMascotTap
                )
                .padding(vertical = 2.dp, horizontal = 2.dp)
                .testTag("home_pet_header")
        ) {
            val activeAccEmoji = getPetAccessoryEmoji(equippedAccessoryId)
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(62.dp)
            ) {
                MascotAvatar(
                    costumeId = equippedCostumeId,
                    size = 56.dp
                )
                if (activeAccEmoji.isNotEmpty()) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .size(24.dp)
                            .clip(CircleShape)
                            .background(Color.White)
                            .border(1.5.dp, Color(0xFFF59E0B), CircleShape)
                    ) {
                        Text(
                            text = activeAccEmoji,
                            fontSize = 13.sp
                        )
                    }
                }
            }
            Text(
                text = playerName,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Black,
                    fontFamily = fontFamily
                ),
                color = if (isDarkTheme) Color.White else Color(0xFF0F172A),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            IconButton(
                onClick = onAdventureClick,
                modifier = Modifier
                    .background(Color(0xFFFFF7ED), CircleShape)
                    .border(1.8.dp, Color(0xFFF59E0B), CircleShape)
                    .testTag("adventure_quests_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.EmojiEvents,
                    contentDescription = "Macera Haritası ve Görevler",
                    tint = Color(0xFFD97706),
                    modifier = Modifier.size(22.dp)
                )
            }

            Surface(
                shape = CircleShape,
                color = Color(0xFFFEF3C7),
                border = BorderStroke(2.dp, Color(0xFFF59E0B))
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Star,
                        contentDescription = "Toplam yıldız",
                        tint = Color(0xFFF59E0B),
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = "$totalStars",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Black,
                            fontFamily = fontFamily
                        ),
                        color = Color(0xFF78350F)
                    )
                }
            }
        }
    }
}

@Composable
private fun BigCategoryCard(
    section: SubCategorySection,
    cardPalette: ResolvedCardPalette,
    equippedThemeId: String,
    equippedButtonStyleId: String,
    cornerRadius: Dp,
    onClick: () -> Unit
) {
    val subject = section.games.firstOrNull()?.subject ?: SubjectCategory.TURKISH
    val subjectPalette = subjectCardPalette(subject)
    val isDefaultTheme = normalizeLivingThemeId(equippedThemeId) == "theme_forest"
    val isGoldOrCrystal = equippedButtonStyleId.contains("gold", true) || equippedButtonStyleId.contains("crystal", true)

    val emoji = when (section.key) {
        "kelime_yazim" -> "🔤"
        "okuma_hikaye" -> "📖"
        "sayilar_islem" -> "➕"
        "olcme_geometri" -> "📐"
        "trafik_guvenli" -> "🚦"
        "saglik_dunyamiz" -> "🍎"
        "eng_colors_numbers" -> "🎨"
        "eng_animals_greetings" -> "🐶"
        else -> "✨"
    }
    val cleanTitle = section.title
        .removePrefix("$emoji ")
        .trim()

    Tactile3DCard(
        emoji = emoji,
        title = cleanTitle,
        subtitle = section.summary,
        badgeText = "${section.games.size} Oyun →",
        surfaceColor = cardPalette.surfaceColor,
        shadowColor = if (isDefaultTheme && !isGoldOrCrystal) subjectPalette.shadowColor else cardPalette.shadowColor,
        borderColor = if (isDefaultTheme && !isGoldOrCrystal) subjectPalette.borderColor else cardPalette.borderColor,
        accentBadgeBg = if (isDefaultTheme) subjectPalette.accentBadgeBg else cardPalette.badgeBgColor,
        titleColor = if (isDefaultTheme) subjectPalette.titleColor else cardPalette.titleColor,
        subtitleColor = cardPalette.subtitleColor,
        badgeTextColor = if (isDefaultTheme) subjectPalette.titleColor else cardPalette.titleColor,
        fontFamily = cardPalette.fontFamily,
        cornerRadius = cornerRadius,
        enableShimmer = true,
        isGridCard = false,
        onClick = onClick,
        modifier = Modifier.testTag("subcategory_card_${section.key}")
    )
}

@Composable
private fun StyledBackCategoryCard(
    styleId: String,
    fontFamily: FontFamily,
    categoryTitle: String,
    gameCount: Int,
    onBackClick: () -> Unit
) {
    StyledBackButtonCard(
        styleId = styleId,
        label = "Kategorilere Dön • $categoryTitle ($gameCount Oyun)",
        fontFamily = fontFamily,
        onClick = onBackClick,
        modifier = Modifier.testTag("back_to_categories_button")
    )
}

@Composable
private fun GameModePreviewCard(
    game: GameModeInfo,
    cardPalette: ResolvedCardPalette,
    equippedThemeId: String,
    equippedButtonStyleId: String,
    cornerRadius: Dp,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val subjectPalette = subjectCardPalette(game.subject)
    val isDefaultTheme = normalizeLivingThemeId(equippedThemeId) == "theme_forest"
    val isGoldOrCrystal = equippedButtonStyleId.contains("gold", true) || equippedButtonStyleId.contains("crystal", true)
    val isDuel = game.id == GameType.FRIEND_DUEL.id
    val isPotion = game.id == GameType.POTION_CAULDRON.id

    val surfaceColor = when {
        isDuel -> Color(0xFF1E3A8A)
        isPotion -> Color(0xFF6B21A8)
        else -> cardPalette.surfaceColor
    }
    val shadowColor = when {
        isDuel -> Color(0xFFB45309)
        isPotion -> Color(0xFF4C1D95)
        isDefaultTheme && !isGoldOrCrystal -> subjectPalette.shadowColor
        else -> cardPalette.shadowColor
    }
    val borderColor = when {
        isDuel -> Color(0xFFFBBF24)
        isPotion -> Color(0xFFE879F9)
        isDefaultTheme && !isGoldOrCrystal -> subjectPalette.borderColor
        else -> cardPalette.borderColor
    }
    val accentBadgeBg = when {
        isDuel -> Color(0xFFFEF3C7)
        isPotion -> Color(0xFFF3E8FF)
        isDefaultTheme -> subjectPalette.accentBadgeBg
        else -> cardPalette.badgeBgColor
    }
    val titleColor = when {
        isDuel || isPotion -> Color.White
        isDefaultTheme -> subjectPalette.titleColor
        else -> cardPalette.titleColor
    }
    val subtitleColor = when {
        isDuel -> Color(0xFFDBEAFE)
        isPotion -> Color(0xFFF3E8FF)
        else -> cardPalette.subtitleColor
    }
    val badgeTextColor = when {
        isDuel -> Color(0xFF78350F)
        isPotion -> Color(0xFF581C87)
        isDefaultTheme -> subjectPalette.titleColor
        else -> cardPalette.titleColor
    }

    Tactile3DCard(
        emoji = gameEmojiById(game.id),
        title = game.title,
        subtitle = game.subtitle,
        badgeText = game.badgeText,
        surfaceColor = surfaceColor,
        shadowColor = shadowColor,
        borderColor = borderColor,
        accentBadgeBg = accentBadgeBg,
        titleColor = titleColor,
        subtitleColor = subtitleColor,
        badgeTextColor = badgeTextColor,
        fontFamily = cardPalette.fontFamily,
        cornerRadius = cornerRadius,
        enableShimmer = true,
        isGridCard = true,
        onClick = onClick,
        modifier = modifier
            .heightIn(min = 164.dp)
            .testTag("game_card_${game.id}")
    )
}

private data class SubjectCardPalette(
    val surfaceColor: Color,
    val shadowColor: Color,
    val borderColor: Color,
    val accentBadgeBg: Color,
    val titleColor: Color
)

private fun subjectCardPalette(subject: SubjectCategory): SubjectCardPalette = when (subject) {
    SubjectCategory.TURKISH -> SubjectCardPalette(
        surfaceColor = Color.White,
        shadowColor = Color(0xFFC4B5FD),
        borderColor = Color(0xFF8B5CF6),
        accentBadgeBg = Color(0xFFEDE9FE),
        titleColor = Color(0xFF4C1D95)
    )
    SubjectCategory.MATH -> SubjectCardPalette(
        surfaceColor = Color.White,
        shadowColor = Color(0xFF93C5FD),
        borderColor = Color(0xFF3B82F6),
        accentBadgeBg = Color(0xFFDBEAFE),
        titleColor = Color(0xFF1E3A8A)
    )
    SubjectCategory.LIFE_SCIENCE -> SubjectCardPalette(
        surfaceColor = Color.White,
        shadowColor = Color(0xFF86EFAC),
        borderColor = Color(0xFF22C55E),
        accentBadgeBg = Color(0xFFDCFCE7),
        titleColor = Color(0xFF14532D)
    )
    SubjectCategory.ENGLISH -> SubjectCardPalette(
        surfaceColor = Color.White,
        shadowColor = Color(0xFFF0ABFC),
        borderColor = Color(0xFF9333EA),
        accentBadgeBg = Color(0xFFF3E8FF),
        titleColor = Color(0xFF581C87)
    )
    SubjectCategory.ALL -> SubjectCardPalette(
        surfaceColor = Color.White,
        shadowColor = Color(0xFFCBD5E1),
        borderColor = Color(0xFF94A3B8),
        accentBadgeBg = Color(0xFFF1F5F9),
        titleColor = Color(0xFF0F172A)
    )
}

private fun gameEmojiById(gameId: Int): String = when (gameId) {
    1 -> "🎈"
    2 -> "🚀"
    3 -> "🔧"
    4 -> "🚄"
    5 -> "🃏"
    6 -> "⏱️"
    7 -> "🕵️"
    8 -> "🎙️"
    9 -> "⚔️"
    10 -> "🧪"
    11 -> "📖"
    12 -> "🚦"
    13 -> "🛸"
    14 -> "🕒"
    15 -> "🎈"
    16 -> "🛡️"
    17 -> "⚖️"
    18 -> "🪙"
    19 -> "🪥"
    20 -> "🧭"
    21 -> "👾"
    22 -> "🚂"
    23 -> "🦉"
    24 -> "🌉"
    25 -> "🎡"
    26 -> "⚠️"
    27 -> "🏭"
    28 -> "🏄"
    29 -> "🔐"
    30 -> "🍽️"
    31 -> "🧺"
    32 -> "♻️"
    33 -> "🧺"
    34 -> "🚸"
    35 -> "👮"
    36 -> "🎨"
    37 -> "🐶"
    38 -> "🔤"
    39 -> "🎒"
    40 -> "🧑"
    41 -> "🍎"
    42 -> "👨‍👩‍👧‍👦"
    43 -> "💇‍♀️"
    44 -> "👁️"
    45 -> "🧒"
    46 -> "🎨"
    47 -> "🤖"
    48 -> "✏️"
    49 -> "⚡"
    else -> "🎮"
}



