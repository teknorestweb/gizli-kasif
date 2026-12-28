package com.example.ui.screens

import android.content.Context
import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.FeedbackModal
import com.example.ui.components.VersionFooter
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private data class DailyMissionQuestion(
    val subjectBadge: String,
    val emoji: String,
    val question: String,
    val answer: String,
    val options: List<String>,
    val tip: String
)

private data class AcademyTrophy(
    val minStars: Int,
    val emoji: String,
    val title: String,
    val desc: String
)

private val ACADEMY_TROPHIES = listOf(
    AcademyTrophy(0, "🐣", "Minik Kâşif Kupası", "2. Sınıf Akademisi yolculuğuna ilk adımını attın!"),
    AcademyTrophy(10, "🚦", "Trafik Dedektifi Kupası", "10 yıldıza ulaştın ve trafik levhalarını tanımaya başladın!"),
    AcademyTrophy(25, "🏭", "Onluk Bozma Ustası", "25 yıldızla çıkarma işlemlerinde onluk bozma ustası oldun!"),
    AcademyTrophy(40, "🦉", "5N1K Başdedektifi", "40 yıldızla hikâyelerdeki tüm gizemleri çözmeye başladın!"),
    AcademyTrophy(60, "🕒", "Zaman Ustası Kupası", "60 yıldızla analog saatleri tam, yarım ve çeyrek olarak okuyorsun!"),
    AcademyTrophy(85, "🥗", "Sağlıklı Yaşam Yıldızı", "85 yıldızla dengeli beslenme ve hijyen kurallarının ustası oldun!"),
    AcademyTrophy(110, "🚂", "Zaman Treni Kaptanı", "110 yıldızla olayları oluş sırasına göre hatasız diziyorsun!"),
    AcademyTrophy(140, "🔐", "Gizli Kasa Şifrecisi", "140 yıldızla verilmeyen eksilen ve çıkanı kolayca buluyorsun!"),
    AcademyTrophy(175, "🌍", "Doğa & Tasarruf Kahramanı", "175 yıldızla suyu, elektriği ve doğayı koruyan örnek öğrencisin!"),
    AcademyTrophy(215, "🌉", "Bağlaç Köprüsü Mimarı", "215 yıldızla cümleleri doğru bağlaçlarla birleştiriyorsun!"),
    AcademyTrophy(260, "🏄", "Zihinden İşlem Sörfçüsü", "260 yıldızla 10'un katlarıyla zihinden çıkarma şampiyonusun!"),
    AcademyTrophy(300, "👑", "2. Sınıf Altın Akademi Efsanesi", "300 yıldıza ulaşarak tüm derslerin en büyük kupasını kazandın!")
)

private val DAILY_MISSION_POOLS = listOf(
    listOf(
        DailyMissionQuestion(
            subjectBadge = "📚 1. GÖREV: TÜRKÇE",
            emoji = "🚂",
            question = "'Toprağa tohum ekti → Suladı → Çiçek açtı' olaylarında EN SON ne olmuştur?",
            answer = "Çiçek açtı",
            options = listOf("Çiçek açtı", "Toprağa tohum ekti", "Suladı"),
            tip = "Oluş sırasına göre en son gerçekleşen olay çiçeğin açmasıdır."
        ),
        DailyMissionQuestion(
            subjectBadge = "🔢 2. GÖREV: MATEMATİK",
            emoji = "🏭",
            question = "42 - 17 çıkarma işleminin sonucu kaçtır? (İpucu: 1 onluk boz!)",
            answer = "25",
            options = listOf("25", "35", "29"),
            tip = "12 birlikten 7 çıkınca 5 kalır; kalan 3 onluktan 1 onluk çıkınca 25 olur."
        ),
        DailyMissionQuestion(
            subjectBadge = "🌍 3. GÖREV: HAYAT BİLGİSİ",
            emoji = "🚦",
            question = "Kırmızı kenarlı beyaz üçgen trafik levhaları sürücülere ne bildirir?",
            answer = "Tehlike uyarısı (Yavaşla ve dikkat et)",
            options = listOf("Tehlike uyarısı (Yavaşla ve dikkat et)", "Park yeri", "Mecburi bisiklet yolu"),
            tip = "Üçgen trafik levhaları ilerideki tehlikeleri haber verir."
        )
    ),
    listOf(
        DailyMissionQuestion(
            subjectBadge = "📚 1. GÖREV: TÜRKÇE",
            emoji = "🌉",
            question = "'Dişlerimi düzenli fırçaladım .......... hiç çürümesinler.' boşluğuna hangi kelime gelmelidir?",
            answer = "ki",
            options = listOf("ki", "ama", "çünkü"),
            tip = "Amaç bildiren cümleleri birbirine bağlarken 'ki' kullanırız."
        ),
        DailyMissionQuestion(
            subjectBadge = "🔢 2. GÖREV: MATEMATİK",
            emoji = "🔐",
            question = "64 - 🔒 = 40 işleminde kilitli sayı kaçtır?",
            answer = "24",
            options = listOf("24", "104", "34"),
            tip = "Verilmeyen çıkanı bulmak için eksilenden farkı çıkarırız: 64 - 40 = 24."
        ),
        DailyMissionQuestion(
            subjectBadge = "🌍 3. GÖREV: HAYAT BİLGİSİ",
            emoji = "🍊",
            question = "Portakal ve mandalina hangi mevsimde yetişen C vitamini deposu meyvelerdir?",
            answer = "Kış Mevsimi",
            options = listOf("Kış Mevsimi", "Yaz Mevsimi", "Sadece Temmuz ayında"),
            tip = "Portakal ve mandalina kış mevsiminde yetişerek bizi hastalıklardan korur."
        )
    ),
    listOf(
        DailyMissionQuestion(
            subjectBadge = "📚 1. GÖREV: TÜRKÇE",
            emoji = "🦉",
            question = "5N1K sorularından 'NEREDE?' sorusu hikâyedeki neyi bulmamızı sağlar?",
            answer = "Olayın geçtiği yeri",
            options = listOf("Olayın geçtiği yeri", "İşi yapan kişiyi", "Olayın zamanını"),
            tip = "NEREDE sorusu olayın gerçekleştiği yeri bildirir."
        ),
        DailyMissionQuestion(
            subjectBadge = "🔢 2. GÖREV: MATEMATİK",
            emoji = "🏄",
            question = "80 - 30 işleminin zihinden sonucu kaçtır?",
            answer = "50",
            options = listOf("50", "40", "60"),
            tip = "8 onluktan 3 onluk çıkınca 5 onluk (50) kalır."
        ),
        DailyMissionQuestion(
            subjectBadge = "🌍 3. GÖREV: HAYAT BİLGİSİ",
            emoji = "🚰",
            question = "Dişlerimizi fırçalarken musluğu kapatmak hangi tasarrufa örnektir?",
            answer = "Su tasarrufu",
            options = listOf("Su tasarrufu", "Elektrik tasarrufu", "Kâğıt tasarrufu"),
            tip = "Musluğu kapatmak her seferinde kovalarca temiz su kurtarır."
        )
    )
)

@Composable
fun DailyAcademyScreen(
    totalStars: Int,
    selectedBackCardStyle: String = LocalAppAppearance.current.selectedBackCardStyle,
    equippedThemeId: String = LocalAppAppearance.current.selectedLivingTheme,
    equippedFontId: String = LocalAppAppearance.current.selectedFontStyle,
    equippedButtonStyleId: String = LocalAppAppearance.current.selectedButtonStyle,
    onAddStars: (Int) -> Unit,
    onPlaySound: (String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val prefs = remember { context.getSharedPreferences("daily_academy_prefs", Context.MODE_PRIVATE) }
    val todayKey = remember { SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date()) }

    val cardPalette = remember(equippedThemeId, equippedFontId, equippedButtonStyleId) {
        resolveDynamicCardPalette(equippedThemeId, equippedFontId, equippedButtonStyleId)
    }
    val isDarkTheme = remember(equippedThemeId) { isDarkLivingTheme(equippedThemeId) }
    val btnStyle = remember(equippedButtonStyleId) {
        AppAppearanceState.getActiveButtonOption(equippedButtonStyleId)
    }
    val cardRadius = btnStyle.cornerRadius.coerceIn(18.dp, 26.dp)
    val cardShape = RoundedCornerShape(cardRadius)

    var activeSubPanel by remember { mutableStateOf<String?>(null) } // null = Özet, "MISSION", "TROPHIES", "REPORT"
    var completedToday by remember { mutableStateOf(prefs.getBoolean("done_$todayKey", false)) }
    var streakDays by remember { mutableIntStateOf(prefs.getInt("streak_days", 1)) }
    val unlockedCount = remember(totalStars) { ACADEMY_TROPHIES.count { totalStars >= it.minStars } }

    BackHandler(enabled = activeSubPanel != null) {
        activeSubPanel = null
    }

    fun speak(text: String) {
        VoiceAudioManager.speakTurkishSmart(context, text)
    }

    // Mağaza uyumlu ortak 3D Geri Dön Düğme Kartı
    @Composable
    fun StyledBackCard(title: String, onClickBack: () -> Unit) {
        StyledBackButtonCard(
            styleId = selectedBackCardStyle,
            label = "Günlük Merkeze Dön • $title",
            fontFamily = cardPalette.fontFamily,
            onClick = {
                onPlaySound("pop")
                onClickBack()
            },
            modifier = Modifier.testTag("daily_back_button")
        )
    }

    // TAM EKRAN ALT PANEL: GÜNÜN 3'LÜ KARMA GÖREVİ
    if (activeSubPanel == "MISSION") {
        val dayPoolIndex = remember {
            val hash = todayKey.hashCode()
            (if (hash == Int.MIN_VALUE) 0 else kotlin.math.abs(hash)) % DAILY_MISSION_POOLS.size
        }
        val missions = remember { DAILY_MISSION_POOLS[dayPoolIndex] }
        var stepIdx by remember { mutableIntStateOf(0) }
        var options by remember { mutableStateOf(missions[0].options.shuffled()) }
        var picked by remember { mutableStateOf<String?>(null) }
        var showModal by remember { mutableStateOf(false) }
        var lastOk by remember { mutableStateOf(false) }
        var missionDoneNow by remember { mutableStateOf(completedToday) }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            StyledBackCard(title = "Günün 3'lü Görevi") { activeSubPanel = null }

            if (missionDoneNow) {
                Card(
                    shape = cardShape,
                    colors = CardDefaults.cardColors(containerColor = cardPalette.surfaceColor),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(2.5.dp, cardPalette.borderColor, cardShape)
                ) {
                    Column(
                        Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text("🔥🏆⭐", fontSize = 52.sp)
                        Text(
                            text = "Bugünün Görevleri Tamamlandı!",
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Black,
                            fontFamily = cardPalette.fontFamily,
                            textAlign = TextAlign.Center,
                            color = cardPalette.titleColor
                        )
                        Text(
                            text = "Günlük Seri Ateşin: 🔥 $streakDays Gün! Yarın yeni 3 karma görev seni bekliyor.",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = cardPalette.fontFamily,
                            color = cardPalette.subtitleColor,
                            textAlign = TextAlign.Center
                        )
                        Button(
                            onClick = { activeSubPanel = null },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF16A34A)),
                            shape = RoundedCornerShape(btnStyle.cornerRadius.coerceIn(14.dp, 26.dp)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(54.dp)
                                .testTag("daily_mission_done_back_button")
                        ) {
                            Text(
                                "Günlük Merkeze Dön",
                                fontWeight = FontWeight.Black,
                                fontFamily = cardPalette.fontFamily,
                                color = Color.White
                            )
                        }
                    }
                }
            } else {
                val m = missions[stepIdx]
                Card(
                    shape = cardShape,
                    colors = CardDefaults.cardColors(containerColor = cardPalette.surfaceColor),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(2.5.dp, cardPalette.borderColor, cardShape)
                ) {
                    Column(
                        Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "${m.subjectBadge}  (${stepIdx + 1}/3)",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Black,
                            fontFamily = cardPalette.fontFamily,
                            color = if (isDarkTheme) Color(0xFFFCD34D) else Color(0xFFD97706)
                        )
                        Text(m.emoji, fontSize = 46.sp)
                        Text(
                            text = m.question,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Black,
                            fontFamily = cardPalette.fontFamily,
                            color = cardPalette.titleColor,
                            textAlign = TextAlign.Center
                        )
                    }
                }

                options.forEachIndexed { idx, opt ->
                    val isPicked = picked == opt
                    val isRight = opt == m.answer
                    val bg by animateColorAsState(
                        targetValue = when {
                            isPicked && isRight -> Color(0xFF10B981)
                            isPicked && !isRight -> Color(0xFFF43F5E)
                            else -> Color(0xFFEA580C)
                        },
                        label = "dlyOpt_$idx"
                    )
                    Button(
                        onClick = {
                            if (picked != null || showModal) return@Button
                            picked = opt
                            if (isRight) {
                                lastOk = true
                                onPlaySound("correct")
                                VoiceAudioManager.playCelebrationVoice(context, true, "Harika! ${m.tip}")
                            } else {
                                lastOk = false
                                onPlaySound("wrong")
                                VoiceAudioManager.playCelebrationVoice(context, false, "Doğrusu: ${m.answer}")
                            }
                            scope.launch {
                                delay(550)
                                showModal = true
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = bg),
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 62.dp)
                            .testTag("daily_option_$idx")
                    ) {
                        Text(
                            text = opt,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Black,
                            color = Color.White,
                            textAlign = TextAlign.Center
                        )
                    }
                }

                if (showModal) {
                    FeedbackModal(
                        isOpen = true,
                        isCorrect = lastOk,
                        wrongWord = picked ?: "",
                        correctWord = m.answer,
                        tip = m.tip,
                        earnedStars = if (lastOk && stepIdx == 2) 15 else 0,
                        wrongLabel = "SEÇİMİN",
                        correctLabel = "DOĞRU CEVAP",
                        onContinue = {
                            showModal = false
                            if (!lastOk) {
                                picked = null
                            } else if (stepIdx + 1 < missions.size) {
                                stepIdx += 1
                                picked = null
                                options = missions[stepIdx].options.shuffled()
                                speak(missions[stepIdx].question)
                            } else {
                                completedToday = true
                                missionDoneNow = true
                                val newStreak = if (prefs.getBoolean("done_$todayKey", false)) streakDays else streakDays + 1
                                streakDays = newStreak
                                prefs.edit()
                                    .putBoolean("done_$todayKey", true)
                                    .putInt("streak_days", newStreak)
                                    .apply()
                                onAddStars(15)
                                onPlaySound("win")
                                VoiceAudioManager.playHumanVoice(
                                    context,
                                    "voice_daily_done",
                                    "Harikasın! Bugünün üçlü karma görevini tamamladın ve on beş bonus yıldız kazandın!"
                                )
                            }
                        }
                    )
                }
            }

            VersionFooter()
        }
        return
    }

    // TAM EKRAN ALT PANEL 2: KUPA & ROZET MÜZESİ
    if (activeSubPanel == "TROPHIES") {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            StyledBackCard(title = "Kupa & Rozet Müzesi") { activeSubPanel = null }

            Card(
                shape = cardShape,
                colors = CardDefaults.cardColors(
                    containerColor = if (isDarkTheme) cardPalette.surfaceColor else Color(0xFFFEF3C7)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        2.dp,
                        if (isDarkTheme) cardPalette.borderColor else Color(0xFFF59E0B),
                        cardShape
                    )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "🏆 Başarı Vitrinin",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Black,
                            fontFamily = cardPalette.fontFamily,
                            color = if (isDarkTheme) cardPalette.titleColor else Color(0xFF78350F)
                        )
                        Text(
                            text = "Detayını dinlemek için herhangi bir kupaya dokun!",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = cardPalette.fontFamily,
                            color = if (isDarkTheme) cardPalette.subtitleColor else Color(0xFF92400E)
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = Color(0xFFF59E0B)
                    ) {
                        Text(
                            text = "$unlockedCount / 12",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Black,
                            fontFamily = cardPalette.fontFamily,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            ACADEMY_TROPHIES.chunked(2).forEachIndexed { rowIdx, pair ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(IntrinsicSize.Max),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    pair.forEachIndexed { idx, trophy ->
                        val globalIdx = rowIdx * 2 + idx
                        val isUnlocked = totalStars >= trophy.minStars
                        val trophyBg = when {
                            isDarkTheme && isUnlocked -> cardPalette.surfaceColor
                            isDarkTheme -> cardPalette.shadowColor
                            isUnlocked -> Color(0xFFFFFBEB)
                            else -> cardPalette.surfaceColor.copy(alpha = 0.92f)
                        }
                        val trophyBorder = when {
                            isUnlocked -> Color(0xFFF59E0B)
                            isDarkTheme -> cardPalette.borderColor.copy(alpha = 0.45f)
                            else -> cardPalette.borderColor.copy(alpha = 0.55f)
                        }
                        Card(
                            shape = cardShape,
                            colors = CardDefaults.cardColors(containerColor = trophyBg),
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .border(
                                    width = if (isUnlocked) 2.5.dp else 1.5.dp,
                                    color = trophyBorder,
                                    shape = cardShape
                                )
                                .clip(cardShape)
                                .clickable {
                                    onPlaySound("pop")
                                    VoiceAudioManager.playHumanVoice(
                                        context,
                                        "trophy_$globalIdx",
                                        "${trophy.title}. ${trophy.desc}"
                                    )
                                }
                                .testTag("trophy_card_${trophy.minStars}_$idx")
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(14.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = if (isUnlocked) trophy.emoji else "🔒",
                                    fontSize = 38.sp
                                )
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = trophy.title,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Black,
                                    fontFamily = cardPalette.fontFamily,
                                    color = when {
                                        isDarkTheme && isUnlocked -> Color.White
                                        isDarkTheme -> cardPalette.subtitleColor
                                        isUnlocked -> Color(0xFF78350F)
                                        else -> cardPalette.titleColor.copy(alpha = 0.72f)
                                    },
                                    textAlign = TextAlign.Center,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = trophy.desc,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    fontFamily = cardPalette.fontFamily,
                                    color = if (isDarkTheme) cardPalette.subtitleColor else cardPalette.subtitleColor.copy(alpha = 0.9f),
                                    textAlign = TextAlign.Center,
                                    maxLines = 3,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(Modifier.height(8.dp))
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = when {
                                        isUnlocked -> Color(0xFFDCFCE7)
                                        isDarkTheme -> cardPalette.badgeBgColor
                                        else -> Color(0xFFE2E8F0)
                                    }
                                ) {
                                    Text(
                                        text = if (isUnlocked) "✅ Kazanıldı" else "🔒 ${trophy.minStars} ⭐ Gerekli",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Black,
                                        fontFamily = cardPalette.fontFamily,
                                        color = when {
                                            isUnlocked -> Color(0xFF15803D)
                                            isDarkTheme -> Color.White
                                            else -> Color(0xFF475569)
                                        },
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                    }
                    if (pair.size == 1) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }

            VersionFooter()
        }
        return
    }

    // TAM EKRAN ALT PANEL 3: VELİ & ÖĞRETMEN HIZLI DERS KARNESİ
    if (activeSubPanel == "REPORT") {
        val turkishPct = ((totalStars * 100) / 250).coerceIn(15, 100)
        val mathPct = ((totalStars * 100) / 220).coerceIn(15, 100)
        val lifePct = ((totalStars * 100) / 200).coerceIn(15, 100)
        val englishPct = ((totalStars * 100) / 180).coerceIn(15, 100)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            StyledBackCard(title = "Veli & Öğretmen Karnesi") { activeSubPanel = null }

            // Üst Özet KPI Kartları
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ReportStatPill(
                    title = "Toplam Yıldız",
                    value = "$totalStars ⭐",
                    bg = Color(0xFFFEF3C7),
                    border = Color(0xFFF59E0B),
                    textColor = Color(0xFF78350F),
                    modifier = Modifier.weight(1f)
                )
                ReportStatPill(
                    title = "Günlük Seri",
                    value = "🔥 $streakDays Gün",
                    bg = Color(0xFFFFEDD5),
                    border = Color(0xFFEA580C),
                    textColor = Color(0xFF7C2D12),
                    modifier = Modifier.weight(1f)
                )
                ReportStatPill(
                    title = "Kupa",
                    value = "$unlockedCount / 12",
                    bg = Color(0xFFDCFCE7),
                    border = Color(0xFF16A34A),
                    textColor = Color(0xFF14532D),
                    modifier = Modifier.weight(1f)
                )
            }

            // 3 Ders İlerleme Çubukları
            Card(
                shape = cardShape,
                colors = CardDefaults.cardColors(containerColor = cardPalette.surfaceColor),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(2.5.dp, cardPalette.borderColor, cardShape)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        text = "📊 Ders Bazlı Gelişim Özeti",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Black,
                        fontFamily = cardPalette.fontFamily,
                        color = cardPalette.titleColor
                    )
                    SubjectProgressRow(
                        label = "📚 Türkçe (16 Oyun)",
                        percent = turkishPct,
                        color = if (isDarkTheme) Color(0xFF38BDF8) else Color(0xFF0284C7),
                        trackColor = if (isDarkTheme) cardPalette.badgeBgColor else Color(0xFFE0F2FE),
                        labelColor = cardPalette.titleColor,
                        fontFamily = cardPalette.fontFamily
                    )
                    SubjectProgressRow(
                        label = "🔢 Matematik (9 Oyun)",
                        percent = mathPct,
                        color = if (isDarkTheme) Color(0xFF2DD4BF) else Color(0xFF0D9488),
                        trackColor = if (isDarkTheme) cardPalette.badgeBgColor else Color(0xFFCCFBF1),
                        labelColor = cardPalette.titleColor,
                        fontFamily = cardPalette.fontFamily
                    )
                    SubjectProgressRow(
                        label = "🌍 Hayat Bilgisi (10 Oyun)",
                        percent = lifePct,
                        color = if (isDarkTheme) Color(0xFF4ADE80) else Color(0xFF16A34A),
                        trackColor = if (isDarkTheme) cardPalette.badgeBgColor else Color(0xFFDCFCE7),
                        labelColor = cardPalette.titleColor,
                        fontFamily = cardPalette.fontFamily
                    )
                    SubjectProgressRow(
                        label = "🇬🇧 İngilizce (14 Oyun)",
                        percent = englishPct,
                        color = if (isDarkTheme) Color(0xFFC084FC) else Color(0xFF7C3AED),
                        trackColor = if (isDarkTheme) cardPalette.badgeBgColor else Color(0xFFF3E8FF),
                        labelColor = cardPalette.titleColor,
                        fontFamily = cardPalette.fontFamily
                    )
                }
            }

            // Paylaşım Butonu
            Button(
                onClick = {
                    onPlaySound("pop")
                    val shareText = """
                        🎓 2. Sınıf Eğitsel Oyun Akademisi - Gelişim Karnesi
                        ⭐ Toplam Yıldız: $totalStars
                        🔥 Günlük Çalışma Serisi: $streakDays Gün
                        🏆 Açılan Başarı Kupası: $unlockedCount / 12
                        📚 Türkçe (16 Oyun) • 🔢 Matematik (9 Oyun) • 🌍 Hayat Bilgisi (10 Oyun) • 🇬🇧 İngilizce (14 Oyun)
                        Tüm 2. sınıf müfredat etkinlikleri düzenli olarak çalışılmaktadır!
                    """.trimIndent()
                    val sendIntent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_SUBJECT, "2. Sınıf Akademi Gelişim Karnesi")
                        putExtra(Intent.EXTRA_TEXT, shareText)
                    }
                    try {
                        context.startActivity(Intent.createChooser(sendIntent, "Karneyi Paylaş"))
                    } catch (_: Exception) {
                        onPlaySound("wrong")
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4F46E5)),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 58.dp)
                    .testTag("daily_share_report_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Share,
                    contentDescription = "Paylaş",
                    tint = Color.White,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(Modifier.width(10.dp))
                Text(
                    text = "📤 Karnemi Veli / Öğretmen ile Paylaş",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Black,
                    color = Color.White
                )
            }

            VersionFooter()
        }
        return
    }

    // ANA "📅 GÜNLÜK" ÖZET EKRANI (3 CANLI ÖZET KARTI)
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "📅 Günlük Akademi",
                fontSize = 22.sp,
                fontWeight = FontWeight.Black,
                fontFamily = cardPalette.fontFamily,
                color = if (isDarkTheme) Color.White else Color(0xFF0F172A)
            )
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = Color(0xFFFEF3C7),
                border = BorderStroke(1.5.dp, Color(0xFFF59E0B))
            ) {
                Text(
                    text = "🔥 $streakDays Gün Seri  •  ⭐ $totalStars",
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Black,
                    fontFamily = cardPalette.fontFamily,
                    color = Color(0xFFB45309)
                )
            }
        }

        // 1. ÖZET KART: GÜNÜN 3'LÜ KARMA GÖREVİ
        Tactile3DCard(
            emoji = "🔥",
            title = "Günün 3'lü Karma Görevi",
            subtitle = if (completedToday) {
                "Bugünkü Türkçe, Matematik ve Hayat Bilgisi görevlerini başarıyla tamamladın!"
            } else {
                "1 Türkçe + 1 Matematik + 1 Hayat Bilgisi sorusunu çöz, günlük serini koru ve +15 Bonus Yıldız kazan!"
            },
            badgeText = if (completedToday) "✅ Tamamlandı" else "+15 ⭐ Bonus",
            surfaceColor = cardPalette.surfaceColor,
            shadowColor = cardPalette.shadowColor,
            borderColor = cardPalette.borderColor,
            accentBadgeBg = if (completedToday && !isDarkTheme) Color(0xFFDCFCE7) else cardPalette.badgeBgColor,
            titleColor = cardPalette.titleColor,
            subtitleColor = cardPalette.subtitleColor,
            badgeTextColor = if (completedToday && !isDarkTheme) Color(0xFF15803D) else cardPalette.titleColor,
            fontFamily = cardPalette.fontFamily,
            cornerRadius = cardRadius,
            enableShimmer = true,
            isGridCard = false,
            onClick = {
                onPlaySound("pop")
                activeSubPanel = "MISSION"
            },
            modifier = Modifier.testTag("daily_mission_card")
        )

        // 2. ÖZET KART: KUPA & ROZET MÜZESİ
        Tactile3DCard(
            emoji = "🏆",
            title = "Kupa & Rozet Müzesi",
            subtitle = "$unlockedCount / 12 Kupa kazanıldı! Topladığın yıldızlarla ($totalStars ⭐) açılan başarı kupalarını incele.",
            badgeText = "Vitrini Aç →",
            surfaceColor = cardPalette.surfaceColor,
            shadowColor = cardPalette.shadowColor,
            borderColor = cardPalette.borderColor,
            accentBadgeBg = cardPalette.badgeBgColor,
            titleColor = cardPalette.titleColor,
            subtitleColor = cardPalette.subtitleColor,
            badgeTextColor = cardPalette.titleColor,
            fontFamily = cardPalette.fontFamily,
            cornerRadius = cardRadius,
            enableShimmer = true,
            isGridCard = false,
            onClick = {
                onPlaySound("pop")
                activeSubPanel = "TROPHIES"
            },
            modifier = Modifier.testTag("daily_trophies_summary_card")
        )

        // 3. ÖZET KART: VELİ & ÖĞRETMEN HIZLI DERS KARNESİ
        Tactile3DCard(
            emoji = "📊",
            title = "Veli & Öğretmen Karnesi",
            subtitle = "📚 Türkçe (16) • 🔢 Matematik (9) • 🌍 Hayat (10) • 🇬🇧 İngilizce (14) gelişim özeti ve tek tıkla paylaşım.",
            badgeText = "Karneyi Aç →",
            surfaceColor = cardPalette.surfaceColor,
            shadowColor = cardPalette.shadowColor,
            borderColor = cardPalette.borderColor,
            accentBadgeBg = cardPalette.badgeBgColor,
            titleColor = cardPalette.titleColor,
            subtitleColor = cardPalette.subtitleColor,
            badgeTextColor = cardPalette.titleColor,
            fontFamily = cardPalette.fontFamily,
            cornerRadius = cardRadius,
            enableShimmer = true,
            isGridCard = false,
            onClick = {
                onPlaySound("pop")
                activeSubPanel = "REPORT"
            },
            modifier = Modifier.testTag("daily_report_summary_card")
        )

        VersionFooter()
    }
}

@Composable
private fun ReportStatPill(
    title: String,
    value: String,
    bg: Color,
    border: Color,
    textColor: Color,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = bg),
        modifier = modifier.border(2.dp, border, RoundedCornerShape(18.dp))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = value,
                fontSize = 15.sp,
                fontWeight = FontWeight.Black,
                color = textColor,
                maxLines = 1
            )
            Text(
                text = title,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = textColor.copy(alpha = 0.8f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun SubjectProgressRow(
    label: String,
    percent: Int,
    color: Color,
    trackColor: Color,
    labelColor: Color = Color(0xFF1E293B),
    fontFamily: androidx.compose.ui.text.font.FontFamily = androidx.compose.ui.text.font.FontFamily.SansSerif
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                fontSize = 14.sp,
                fontWeight = FontWeight.Black,
                fontFamily = fontFamily,
                color = labelColor
            )
            Text(
                text = "%$percent",
                fontSize = 14.sp,
                fontWeight = FontWeight.Black,
                fontFamily = fontFamily,
                color = color
            )
        }
        LinearProgressIndicator(
            progress = { percent / 100f },
            color = color,
            trackColor = trackColor,
            modifier = Modifier
                .fillMaxWidth()
                .height(12.dp)
                .clip(RoundedCornerShape(8.dp))
        )
    }
}
