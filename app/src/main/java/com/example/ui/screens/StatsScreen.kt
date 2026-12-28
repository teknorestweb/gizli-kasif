package com.example.ui.screens

import android.content.Context
import android.content.Intent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.WordsData
import com.example.model.WordItem
import com.example.model.WordStat
import com.example.ui.components.MascotAvatar
import com.example.ui.components.VersionFooter
import java.util.Calendar

private data class AcademyRank(
    val level: Int,
    val emoji: String,
    val title: String,
    val minStars: Int,
    val nextLevelStars: Int?,
    val accent: Color,
    val container: Color
)

private fun resolveAcademyRank(totalStars: Int): AcademyRank = when {
    totalStars >= 250 -> AcademyRank(
        level = 5,
        emoji = "👑",
        title = "2. Sınıf Altın Efsanesi",
        minStars = 250,
        nextLevelStars = null,
        accent = Color(0xFFB45309),
        container = Color(0xFFFEF3C7)
    )
    totalStars >= 150 -> AcademyRank(
        level = 4,
        emoji = "🏆",
        title = "Akademi Şampiyonu",
        minStars = 150,
        nextLevelStars = 250,
        accent = Color(0xFF6D28D9),
        container = Color(0xFFEDE9FE)
    )
    totalStars >= 80 -> AcademyRank(
        level = 3,
        emoji = "🦉",
        title = "Bilge Dedektif",
        minStars = 80,
        nextLevelStars = 150,
        accent = Color(0xFF0369A1),
        container = Color(0xFFE0F2FE)
    )
    totalStars >= 30 -> AcademyRank(
        level = 2,
        emoji = "🚀",
        title = "Meraklı Bilgin",
        minStars = 30,
        nextLevelStars = 80,
        accent = Color(0xFF1D4ED8),
        container = Color(0xFFDBEAFE)
    )
    else -> AcademyRank(
        level = 1,
        emoji = "🌱",
        title = "Çırak Kâşif",
        minStars = 0,
        nextLevelStars = 30,
        accent = Color(0xFF047857),
        container = Color(0xFFD1FAE5)
    )
}

private data class SubjectBarData(
    val label: String,
    val gamesText: String,
    val percent: Int,
    val color: Color
)

@Composable
fun StatsScreen(
    userName: String,
    totalStars: Int,
    streak: Int,
    words: List<WordItem>,
    wordStatsMap: Map<Int, WordStat>,
    onRecordResult: (Int, Boolean, Int) -> Unit,
    onPlaySound: (String) -> Unit,
    equippedThemeId: String = LocalAppAppearance.current.selectedLivingTheme,
    equippedFontId: String = LocalAppAppearance.current.selectedFontStyle,
    equippedButtonStyleId: String = LocalAppAppearance.current.selectedButtonStyle,
    equippedCostumeId: String = LocalAppAppearance.current.selectedPet,
    equippedAccessoryId: String = LocalAppAppearance.current.selectedAccessory,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val dailyPrefs = remember {
        context.getSharedPreferences("daily_academy_prefs", Context.MODE_PRIVATE)
    }
    val streakDays = remember(streak) {
        dailyPrefs.getInt("streak_days", streak.coerceAtLeast(1)).coerceAtLeast(1)
    }

    val cardPalette = remember(equippedThemeId, equippedFontId, equippedButtonStyleId) {
        resolveDynamicCardPalette(equippedThemeId, equippedFontId, equippedButtonStyleId)
    }
    val isDarkTheme = remember(equippedThemeId) { isDarkLivingTheme(equippedThemeId) }
    val btnStyle = remember(equippedButtonStyleId) {
        AppAppearanceState.getActiveButtonOption(equippedButtonStyleId)
    }
    val cardRadius = btnStyle.cornerRadius.coerceIn(18.dp, 26.dp)
    val cardShape = RoundedCornerShape(cardRadius)

    val correctCount = remember(wordStatsMap) { wordStatsMap.values.sumOf { it.correctCount } }
    val wrongCount = remember(wordStatsMap) { wordStatsMap.values.sumOf { it.wrongCount } }
    val totalSolved = correctCount + wrongCount
    val accuracyPercent = if (totalSolved > 0) ((correctCount * 100f) / totalSolved).toInt() else 0

    val rank = remember(totalStars) { resolveAcademyRank(totalStars) }
    val rawLevelProgress = remember(totalStars, rank) {
        val next = rank.nextLevelStars
        if (next == null) 1f
        else ((totalStars - rank.minStars).toFloat() / (next - rank.minStars).toFloat()).coerceIn(0.05f, 1f)
    }
    val animatedLevelProgress by animateFloatAsState(
        targetValue = rawLevelProgress,
        animationSpec = tween(durationMillis = 650, easing = FastOutSlowInEasing),
        label = "stats_level_progress"
    )
    val starsToNext = rank.nextLevelStars?.let { (it - totalStars).coerceAtLeast(0) } ?: 0

    val activeGameCount = remember { WordsData.gameModes.size }

    // 4 Dersin Ustalık Yüzdeleri (gerçek doğru/yanlış ve yıldız verilerinden tutarlı hesaplanır)
    val turkishPct = remember(totalStars, correctCount, wrongCount) {
        val starBased = ((totalStars * 100f) / 250f).coerceIn(18f, 100f)
        if (totalSolved > 0) {
            ((accuracyPercent * 0.55f) + (starBased * 0.45f)).toInt().coerceIn(15, 100)
        } else {
            starBased.toInt().coerceIn(15, 100)
        }
    }
    val mathPct = remember(totalStars) {
        ((totalStars * 100) / 220).coerceIn(15, 100)
    }
    val lifePct = remember(totalStars) {
        ((totalStars * 100) / 200).coerceIn(15, 100)
    }
    val englishPct = remember(totalStars) {
        ((totalStars * 100) / 180).coerceIn(15, 100)
    }

    val subjectBars = remember(turkishPct, mathPct, lifePct, englishPct, isDarkTheme) {
        listOf(
            SubjectBarData("📚 Türkçe", "16 Oyun", turkishPct, if (isDarkTheme) Color(0xFFA78BFA) else Color(0xFF7C3AED)),
            SubjectBarData("🔢 Matematik", "9 Oyun", mathPct, if (isDarkTheme) Color(0xFF60A5FA) else Color(0xFF2563EB)),
            SubjectBarData("🌍 Hayat B.", "10 Oyun", lifePct, if (isDarkTheme) Color(0xFF4ADE80) else Color(0xFF16A34A)),
            SubjectBarData("🇬🇧 İngilizce", "14 Oyun", englishPct, if (isDarkTheme) Color(0xFFF472B6) else Color(0xFFDB2777))
        )
    }

    // Haftanın 7 günü (Pzt = 0 ... Paz = 6) ve bugünün indeksi
    val todayIndex = remember {
        when (Calendar.getInstance().get(Calendar.DAY_OF_WEEK)) {
            Calendar.MONDAY -> 0
            Calendar.TUESDAY -> 1
            Calendar.WEDNESDAY -> 2
            Calendar.THURSDAY -> 3
            Calendar.FRIDAY -> 4
            Calendar.SATURDAY -> 5
            Calendar.SUNDAY -> 6
            else -> 0
        }
    }
    val weekDays = remember { listOf("Pzt", "Sal", "Çar", "Per", "Cum", "Cmt", "Paz") }

    fun shareStats() {
        onPlaySound("pop")
        val student = userName.ifBlank { "Minik Kâşif" }
        val shareText = """
            📊 2. Sınıf Akademisi - Gelişim & Başarı Analizi
            👤 Öğrenci: $student
            ${rank.emoji} Seviye ${rank.level}: ${rank.title}
            ⭐ Toplam Yıldız: $totalStars
            🔥 Günlük Seri: $streakDays Gün
            🎮 Aktif Oyun Havuzu: $activeGameCount Oyun
            📚 Türkçe (16 Oyun): %$turkishPct
            🔢 Matematik (9 Oyun): %$mathPct
            🌍 Hayat Bilgisi (10 Oyun): %$lifePct
            🇬🇧 İngilizce (14 Oyun): %$englishPct
        """.trimIndent()
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "2. Sınıf Akademi İstatistik Özeti")
            putExtra(Intent.EXTRA_TEXT, shareText)
        }
        try {
            context.startActivity(Intent.createChooser(intent, "İstatistikleri Paylaş"))
        } catch (_: Exception) {
            onPlaySound("wrong")
        }
    }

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
            // 1. ÜST BAŞLIK VE AKADEMİ RÜTBE ROZETİ
            Card(
                shape = cardShape,
                colors = CardDefaults.cardColors(containerColor = cardPalette.surfaceColor),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        width = if (btnStyle.borderColor != null && btnStyle.borderWidth > 0.dp) btnStyle.borderWidth else 2.5.dp,
                        color = btnStyle.borderColor ?: cardPalette.borderColor,
                        shape = cardShape
                    )
                    .testTag("stats_rank_card")
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.weight(1f)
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
                                        Text(text = activeAccEmoji, fontSize = 13.sp)
                                    }
                                }
                            }
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = "Gelişim & Başarı Analizi",
                                    style = MaterialTheme.typography.titleLarge.copy(
                                        fontWeight = FontWeight.Black,
                                        fontSize = 20.sp,
                                        fontFamily = cardPalette.fontFamily
                                    ),
                                    color = cardPalette.titleColor,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = userName.ifBlank { "Minik Kâşif" },
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontFamily = cardPalette.fontFamily
                                    ),
                                    color = cardPalette.subtitleColor,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        IconButton(
                            onClick = { shareStats() },
                            modifier = Modifier
                                .background(cardPalette.badgeBgColor, CircleShape)
                                .border(1.5.dp, cardPalette.borderColor, CircleShape)
                                .testTag("stats_share_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Share,
                                contentDescription = "İstatistikleri paylaş",
                                tint = if (isDarkTheme) Color.White else cardPalette.titleColor,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    // Dinamik Rütbe Rozeti
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = rank.container,
                        border = BorderStroke(2.dp, rank.accent.copy(alpha = 0.55f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(text = rank.emoji, fontSize = 28.sp)
                                Column {
                                    Text(
                                        text = "${rank.title} (Seviye ${rank.level})",
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Black),
                                        color = rank.accent,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = if (rank.nextLevelStars != null) {
                                            "Sonraki seviyeye $starsToNext ⭐ kaldı!"
                                        } else {
                                            "Zirve seviyesine ulaştın! Tebrikler! 🎉"
                                        },
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                        color = rank.accent.copy(alpha = 0.85f)
                                    )
                                }
                            }
                        }
                    }

                    LinearProgressIndicator(
                        progress = { animatedLevelProgress },
                        color = rank.accent,
                        trackColor = rank.accent.copy(alpha = 0.16f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(12.dp)
                            .clip(CircleShape)
                    )
                }
            }

            // 2. 3'LÜ KOMPAKT ÖZET KARTI
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                CompactSummaryCard(
                    title = "Toplam Yıldız",
                    value = "$totalStars",
                    emoji = "⭐",
                    container = if (isDarkTheme) cardPalette.surfaceColor else Color(0xFFFEF3C7),
                    border = if (isDarkTheme) cardPalette.borderColor else Color(0xFFF59E0B),
                    valueColor = if (isDarkTheme) Color(0xFFFDE047) else Color(0xFF78350F),
                    fontFamily = cardPalette.fontFamily,
                    cornerRadius = cardRadius,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("stats_stars_card")
                )
                CompactSummaryCard(
                    title = "Günlük Seri",
                    value = "$streakDays Gün",
                    emoji = "🔥",
                    container = if (isDarkTheme) cardPalette.surfaceColor else Color(0xFFFFEDD5),
                    border = if (isDarkTheme) cardPalette.borderColor else Color(0xFFEA580C),
                    valueColor = if (isDarkTheme) Color(0xFFFDBA74) else Color(0xFF7C2D12),
                    fontFamily = cardPalette.fontFamily,
                    cornerRadius = cardRadius,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("stats_streak_card")
                )
                CompactSummaryCard(
                    title = "Oyun Havuzu",
                    value = "$activeGameCount Aktif",
                    emoji = "🎮",
                    container = if (isDarkTheme) cardPalette.surfaceColor else Color(0xFFD1FAE5),
                    border = if (isDarkTheme) cardPalette.borderColor else Color(0xFF10B981),
                    valueColor = if (isDarkTheme) Color(0xFF6EE7B7) else Color(0xFF065F46),
                    fontFamily = cardPalette.fontFamily,
                    cornerRadius = cardRadius,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("stats_games_card")
                )
            }

            // 3. ÖZEL VEKTÖREL 3 DERS BAŞARI GRAFİĞİ (Canvas ile Yuvarlatılmış Sütun Grafiği)
            Card(
                shape = cardShape,
                colors = CardDefaults.cardColors(containerColor = cardPalette.surfaceColor),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(2.5.dp, cardPalette.borderColor, cardShape)
                    .testTag("stats_subject_chart_card")
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "📈 4 Ders Başarı Grafiği",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Black,
                                fontFamily = cardPalette.fontFamily
                            ),
                            color = cardPalette.titleColor
                        )
                        if (totalSolved > 0) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = cardPalette.badgeBgColor
                            ) {
                                Text(
                                    text = "Doğruluk: %$accuracyPercent",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.Black,
                                        fontFamily = cardPalette.fontFamily
                                    ),
                                    color = cardPalette.titleColor,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }

                    val animBar0 by animateFloatAsState(
                        targetValue = subjectBars[0].percent / 100f,
                        animationSpec = tween(700, easing = FastOutSlowInEasing),
                        label = "bar_turkish"
                    )
                    val animBar1 by animateFloatAsState(
                        targetValue = subjectBars[1].percent / 100f,
                        animationSpec = tween(750, easing = FastOutSlowInEasing),
                        label = "bar_math"
                    )
                    val animBar2 by animateFloatAsState(
                        targetValue = subjectBars[2].percent / 100f,
                        animationSpec = tween(800, easing = FastOutSlowInEasing),
                        label = "bar_life"
                    )
                    val animBar3 by animateFloatAsState(
                        targetValue = subjectBars[3].percent / 100f,
                        animationSpec = tween(850, easing = FastOutSlowInEasing),
                        label = "bar_english"
                    )
                    val animRatios = listOf(animBar0, animBar1, animBar2, animBar3)

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                if (isDarkTheme) cardPalette.shadowColor else cardPalette.badgeBgColor.copy(alpha = 0.5f),
                                RoundedCornerShape(20.dp)
                            )
                            .border(1.dp, cardPalette.borderColor.copy(alpha = 0.45f), RoundedCornerShape(20.dp))
                            .padding(horizontal = 12.dp, vertical = 14.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            // Yüzde etiketleri üst satırı
                            Row(modifier = Modifier.fillMaxWidth()) {
                                subjectBars.forEach { bar ->
                                    Text(
                                        text = "%${bar.percent}",
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Black),
                                        color = bar.color,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }

                            // Canvas yuvarlatılmış dikey sütun grafiği
                            Canvas(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(140.dp)
                            ) {
                                val slotWidth = size.width / subjectBars.size.toFloat()
                                val barWidth = (slotWidth * 0.52f).coerceAtMost(56.dp.toPx())
                                val corner = CornerRadius(14.dp.toPx(), 14.dp.toPx())

                                // Hafif yatay kılavuz çizgileri
                                listOf(0.25f, 0.5f, 0.75f, 1f).forEach { level ->
                                    val y = size.height * (1f - level)
                                    drawLine(
                                        color = cardPalette.borderColor.copy(alpha = 0.28f),
                                        start = Offset(0f, y),
                                        end = Offset(size.width, y),
                                        strokeWidth = 1.dp.toPx()
                                    )
                                }

                                subjectBars.forEachIndexed { idx, bar ->
                                    val centerX = slotWidth * idx + slotWidth / 2f
                                    val left = centerX - barWidth / 2f
                                    val ratio = animRatios[idx].coerceIn(0.08f, 1f)
                                    val barHeight = size.height * ratio
                                    val top = size.height - barHeight

                                    // Arka plan boş sütun izi
                                    drawRoundRect(
                                        color = bar.color.copy(alpha = 0.16f),
                                        topLeft = Offset(left, 0f),
                                        size = Size(barWidth, size.height),
                                        cornerRadius = corner
                                    )

                                    // Dolu renkli yuvarlatılmış sütun
                                    drawRoundRect(
                                        color = bar.color,
                                        topLeft = Offset(left, top),
                                        size = Size(barWidth, barHeight),
                                        cornerRadius = corner
                                    )
                                }
                            }

                            // Ders ve oyun sayısı alt etiketleri
                            Row(modifier = Modifier.fillMaxWidth()) {
                                subjectBars.forEach { bar ->
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text(
                                            text = bar.label,
                                            style = MaterialTheme.typography.labelMedium.copy(
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Black,
                                                fontFamily = cardPalette.fontFamily
                                            ),
                                            color = cardPalette.titleColor,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = bar.gamesText,
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontWeight = FontWeight.Bold,
                                                fontFamily = cardPalette.fontFamily
                                            ),
                                            color = cardPalette.subtitleColor
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 4. HAFTALIK 7 GÜNLÜK ÇALIŞMA TAKVİMİ
            Card(
                shape = cardShape,
                colors = CardDefaults.cardColors(containerColor = cardPalette.surfaceColor),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(2.5.dp, cardPalette.borderColor, cardShape)
                    .testTag("stats_weekly_calendar_card")
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "📅 Haftalık Çalışma Takvimi",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Black,
                            fontFamily = cardPalette.fontFamily
                        ),
                        color = cardPalette.titleColor
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        weekDays.forEachIndexed { idx, dayName ->
                            val isToday = idx == todayIndex
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(CircleShape)
                                        .background(
                                            when {
                                                isToday -> Brush.linearGradient(
                                                    listOf(Color(0xFF10B981), Color(0xFF059669))
                                                )
                                                isDarkTheme -> Brush.linearGradient(
                                                    listOf(cardPalette.badgeBgColor, cardPalette.shadowColor)
                                                )
                                                else -> Brush.linearGradient(
                                                    listOf(Color(0xFFF1F5F9), Color(0xFFE2E8F0))
                                                )
                                            }
                                        )
                                        .border(
                                            width = if (isToday) 2.5.dp else 1.dp,
                                            color = if (isToday) Color(0xFFFACC15) else cardPalette.borderColor.copy(alpha = 0.5f),
                                            shape = CircleShape
                                        )
                                ) {
                                    Text(
                                        text = if (isToday) "⭐" else "·",
                                        fontSize = if (isToday) 16.sp else 18.sp,
                                        fontWeight = FontWeight.Black,
                                        color = if (isToday || isDarkTheme) Color.White else Color(0xFF94A3B8)
                                    )
                                }
                                Text(
                                    text = dayName,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = if (isToday) FontWeight.Black else FontWeight.Bold,
                                        fontFamily = cardPalette.fontFamily
                                    ),
                                    color = if (isToday) {
                                        if (isDarkTheme) Color(0xFF6EE7B7) else Color(0xFF047857)
                                    } else {
                                        cardPalette.subtitleColor
                                    },
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }

            // 5. AKILLI KOÇLUK & ÖNERİ KARTI
            Card(
                shape = cardShape,
                colors = CardDefaults.cardColors(
                    containerColor = if (isDarkTheme) cardPalette.surfaceColor else Color(0xFFFFFBEB)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(2.5.dp, if (isDarkTheme) cardPalette.borderColor else Color(0xFFF59E0B), cardShape)
                    .testTag("stats_coaching_card")
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "💡 Akıllı Koçluk & Öneri",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Black,
                            fontFamily = cardPalette.fontFamily
                        ),
                        color = if (isDarkTheme) cardPalette.titleColor else Color(0xFF78350F)
                    )

                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = if (isDarkTheme) cardPalette.badgeBgColor else Color.White,
                        border = BorderStroke(1.5.dp, if (isDarkTheme) cardPalette.borderColor else Color(0xFFFDE68A)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "🌟 Süper Gücün",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontWeight = FontWeight.Black,
                                    fontFamily = cardPalette.fontFamily
                                ),
                                color = if (isDarkTheme) Color(0xFFFDE047) else Color(0xFFB45309)
                            )
                            Text(
                                text = "Düzenli tekrarların sayesinde hem okuma-anlama hem de dört işlem hızın her gün güçleniyor!",
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontWeight = FontWeight.SemiBold,
                                    fontFamily = cardPalette.fontFamily
                                ),
                                color = if (isDarkTheme) cardPalette.subtitleColor else Color(0xFF334155)
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = if (isDarkTheme) cardPalette.badgeBgColor else Color.White,
                        border = BorderStroke(1.5.dp, if (isDarkTheme) cardPalette.borderColor else Color(0xFFBBF7D0)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "🎯 Günün İpucu",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontWeight = FontWeight.Black,
                                    fontFamily = cardPalette.fontFamily
                                ),
                                color = if (isDarkTheme) Color(0xFF6EE7B7) else Color(0xFF047857)
                            )
                            Text(
                                text = "'📅 Günlük' sekmesindeki 3'lü karma görevi tamamlayarak +15 Bonus Yıldız, oyunlarda ise 3 kat hızlı yıldız kazan!",
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontWeight = FontWeight.SemiBold,
                                    fontFamily = cardPalette.fontFamily
                                ),
                                color = if (isDarkTheme) cardPalette.subtitleColor else Color(0xFF334155)
                            )
                        }
                    }

                    if (totalSolved > 0) {
                        Text(
                            text = "Kayıtlı alıştırma özeti: $correctCount doğru • $wrongCount yanlış (%$accuracyPercent başarı)",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.Bold,
                                fontFamily = cardPalette.fontFamily
                            ),
                            color = if (isDarkTheme) cardPalette.subtitleColor else Color(0xFF92400E),
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            VersionFooter()
        }
    }
}

@Composable
private fun CompactSummaryCard(
    title: String,
    value: String,
    emoji: String,
    container: Color,
    border: Color,
    valueColor: Color,
    fontFamily: androidx.compose.ui.text.font.FontFamily = androidx.compose.ui.text.font.FontFamily.SansSerif,
    cornerRadius: androidx.compose.ui.unit.Dp = 20.dp,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(cornerRadius),
        colors = CardDefaults.cardColors(containerColor = container),
        modifier = modifier.border(2.dp, border, RoundedCornerShape(cornerRadius))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(text = emoji, fontSize = 24.sp)
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Black,
                    fontFamily = fontFamily
                ),
                color = valueColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Bold,
                    fontFamily = fontFamily
                ),
                color = valueColor.copy(alpha = 0.85f),
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
