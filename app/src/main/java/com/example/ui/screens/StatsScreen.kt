package com.example.ui.screens

import android.content.Context
import android.content.Intent
import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.WordItem
import com.example.model.WordStat
import com.example.ui.components.FeedbackModal
import com.example.ui.components.MascotAvatar
import com.example.ui.components.VersionFooter
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@Composable
fun StatsScreen(
    userName: String,
    totalStars: Int,
    streak: Int,
    words: List<WordItem>,
    wordStatsMap: Map<Int, WordStat>,
    onRecordResult: (Int, Boolean, Int) -> Unit,
    onPlaySound: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val dailyPrefs = remember {
        context.getSharedPreferences("yazim_kasifi_daily_stats", Context.MODE_PRIVATE)
    }

    var isMistakeCampActive by remember { mutableStateOf(false) }
    var campWords by remember { mutableStateOf<List<WordItem>>(emptyList()) }
    var campIndex by remember { mutableIntStateOf(0) }
    var campOptions by remember { mutableStateOf<List<Pair<String, Boolean>>>(emptyList()) }
    var pickedOption by remember { mutableStateOf<String?>(null) }
    var campHealedCount by remember { mutableIntStateOf(0) }
    var campFinished by remember { mutableStateOf(false) }
    var showFeedback by remember { mutableStateOf(false) }
    var lastCorrect by remember { mutableStateOf(false) }

    BackHandler(enabled = isMistakeCampActive) {
        onPlaySound("pop")
        isMistakeCampActive = false
    }

    val totalCorrect = wordStatsMap.values.sumOf { it.correctCount }
    val totalWrong = wordStatsMap.values.sumOf { it.wrongCount }
    val totalSolved = totalCorrect + totalWrong
    val accuracyPercent = if (totalSolved > 0) ((totalCorrect * 100f) / totalSolved).toInt() else 0

    // Bugünün ilerlemesini günlük grafik için kaydet
    val todayDateKey = remember {
        SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Calendar.getInstance().time)
    }
    LaunchedEffect(totalSolved) {
        val baseKey = "base_$todayDateKey"
        if (!dailyPrefs.contains(baseKey)) {
            dailyPrefs.edit().putInt(baseKey, totalSolved).apply()
        }
        val baseVal = dailyPrefs.getInt(baseKey, totalSolved)
        val todayCount = (totalSolved - baseVal).coerceAtLeast(if (totalSolved > 0) 1 else 0)
        dailyPrefs.edit().putInt("count_$todayDateKey", todayCount).apply()
    }

    // Son 7 günün verileri
    val last7Days = remember(totalSolved) {
        val dayFormat = SimpleDateFormat("EEE", Locale("tr", "TR"))
        val keyFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        (6 downTo 0).map { offset ->
            val cal = Calendar.getInstance()
            cal.add(Calendar.DAY_OF_YEAR, -offset)
            val key = keyFormat.format(cal.time)
            val label = dayFormat.format(cal.time).replaceFirstChar { it.uppercase() }
            val count = dailyPrefs.getInt("count_$key", 0)
            label to count
        }
    }

    val masteredWords = words.filter { w ->
        val st = wordStatsMap[w.id]
        st != null && st.correctCount >= 2 && st.correctCount > st.wrongCount
    }
    val troubledWords = words.filter { w ->
        val st = wordStatsMap[w.id]
        st != null && st.wrongCount > 0 && st.wrongCount >= st.correctCount
    }.sortedByDescending { wordStatsMap[it.id]?.wrongCount ?: 0 }

    fun prepareCampTurn(word: WordItem) {
        campOptions = listOf(word.correct to true, word.wrong to false).shuffled()
        pickedOption = null
    }

    fun startMistakeCamp() {
        onPlaySound("pop")
        val targetPool = if (troubledWords.isNotEmpty()) {
            troubledWords.take(10)
        } else {
            words.filter { (wordStatsMap[it.id]?.correctCount ?: 0) < 2 }.shuffled().take(8)
                .ifEmpty { words.shuffled().take(8) }
        }
        campWords = targetPool
        campIndex = 0
        campHealedCount = 0
        campFinished = false
        showFeedback = false
        isMistakeCampActive = true
        if (targetPool.isNotEmpty()) {
            prepareCampTurn(targetPool[0])
        }
    }

    fun shareReportWithParent() {
        onPlaySound("pop")
        val student = userName.ifBlank { "Minik Kâşif" }
        val weakList = if (troubledWords.isEmpty()) {
            "Yok (Harika gidiyor!)"
        } else {
            troubledWords.take(5).joinToString(", ") { "${it.correct} (yanlış: ${it.wrong})" }
        }

        val reportText = """
            🦉 Yazım Kâşifi - Öğrenci Gelişim Raporu
            👤 Öğrenci: $student
            ⭐ Toplam Yıldız: $totalStars
            📊 Başarı Oranı: %$accuracyPercent ($totalCorrect doğru / $totalSolved soru)
            🏅 Ustalaşılan Kelime: ${masteredWords.size} / ${words.size}
            🔥 Günlük Seri: $streak gün
            📌 Tekrar Edilmesi Gerekenler: $weakList
        """.trimIndent()

        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "Yazım Kâşifi Gelişim Raporu")
            putExtra(Intent.EXTRA_TEXT, reportText)
        }
        context.startActivity(Intent.createChooser(sendIntent, "Raporu Paylaş"))
    }

    // HATA KAMPI ÖZEL MİNİ OYUN EKRANI
    if (isMistakeCampActive) {
        if (campFinished) {
            Column(
                modifier = modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Card(
                    shape = RoundedCornerShape(32.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 540.dp)
                        .border(4.dp, Color(0xFFFB923C), RoundedCornerShape(32.dp))
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Text("🔥🏆", fontSize = 54.sp)
                        Text(
                            text = "Hata Kampı Tamamlandı!",
                            fontSize = 26.sp,
                            fontWeight = FontWeight.Black,
                            color = Color(0xFF1E293B),
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "${campWords.size} zorlu kelimeden $campHealedCount tanesini başarıyla iyileştirdin!",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF475569),
                            textAlign = TextAlign.Center
                        )
                        Stats3DButton(
                            onClick = { isMistakeCampActive = false },
                            containerColor = Color(0xFF10B981),
                            shadowColor = Color(0xFF047857),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(60.dp)
                                .testTag("camp_return_button")
                        ) {
                            Text(
                                text = "Karneme Dön",
                                fontSize = 19.sp,
                                fontWeight = FontWeight.Black,
                                color = Color.White
                            )
                        }
                    }
                }
            }
            return
        }

        val currentWord = campWords.getOrNull(campIndex)
        if (currentWord != null) {
            Column(
                modifier = modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(modifier = Modifier.fillMaxWidth().widthIn(max = 600.dp)) {
                    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color.White, RoundedCornerShape(20.dp))
                                .border(2.dp, Color(0xFFFED7AA), RoundedCornerShape(20.dp))
                                .padding(10.dp)
                        ) {
                            Stats3DButton(
                                onClick = { isMistakeCampActive = false },
                                containerColor = Color(0xFFF1F5F9),
                                shadowColor = Color(0xFFCBD5E1),
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("camp_back_button")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = "Geri",
                                    tint = Color(0xFF334155)
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "🔥 Hata Kampı (${campIndex + 1}/${campWords.size})",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Black,
                                    color = Color(0xFF9A3412)
                                )
                                Text(
                                    text = "Bu kelimenin DOĞRU yazılışını seç!",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFFC2410C)
                                )
                            }
                        }

                        Card(
                            shape = RoundedCornerShape(28.dp),
                            colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF7ED)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(3.dp, Color(0xFFFB923C), RoundedCornerShape(28.dp))
                        ) {
                            Column(
                                modifier = Modifier.padding(20.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                MascotAvatar(costumeId = AppAppearanceState.equippedCostume, size = 64.dp)
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    text = "Daha önce bu kelimede takılmıştık. Şimdi doğrusunu seçerek rozetini kurtar!",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF7C2D12),
                                    textAlign = TextAlign.Center
                                )
                            }
                        }

                        campOptions.forEach { (optText, isRight) ->
                            val isPicked = pickedOption == optText
                            Stats3DButton(
                                onClick = {
                                    if (pickedOption != null || showFeedback) return@Stats3DButton
                                    pickedOption = optText
                                    if (isRight) {
                                        campHealedCount += 1
                                        lastCorrect = true
                                        onPlaySound("correct")
                                        onRecordResult(currentWord.id, true, 2)
                                    } else {
                                        lastCorrect = false
                                        onPlaySound("wrong")
                                        onRecordResult(currentWord.id, false, 0)
                                    }
                                    scope.launch {
                                        delay(320)
                                        showFeedback = true
                                    }
                                },
                                containerColor = when {
                                    isPicked && isRight -> Color(0xFF10B981)
                                    isPicked && !isRight -> Color(0xFFF43F5E)
                                    else -> Color(0xFFF97316)
                                },
                                shadowColor = when {
                                    isPicked && isRight -> Color(0xFF047857)
                                    isPicked && !isRight -> Color(0xFFBE123C)
                                    else -> Color(0xFFC2410C)
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(76.dp)
                            ) {
                                Text(
                                    text = optText,
                                    fontSize = 26.sp,
                                    fontWeight = FontWeight.Black,
                                    color = Color.White
                                )
                            }
                        }

                        VersionFooter()
                    }
                }
            }

            FeedbackModal(
                isOpen = showFeedback,
                isCorrect = lastCorrect,
                wrongWord = currentWord.wrong,
                correctWord = currentWord.correct,
                tip = currentWord.tip,
                earnedStars = if (lastCorrect) 2 else 0,
                onContinue = {
                    showFeedback = false
                    if (campIndex + 1 >= campWords.size) {
                        campFinished = true
                        onPlaySound("win")
                    } else {
                        campIndex += 1
                        prepareCampTurn(campWords[campIndex])
                    }
                }
            )
        }
        return
    }

    // GELİŞMİŞ BAŞARI KARNESİ VE ANALİZ MERKEZİ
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
            // 1. Üst Karne & Veli Paylaşım Kartı
            Card(
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(3.dp, Color(0xFF93C5FD), RoundedCornerShape(28.dp))
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "📊 Başarı Karnesi",
                                fontSize = 23.sp,
                                fontWeight = FontWeight.Black,
                                color = Color(0xFF1E293B)
                            )
                            Text(
                                text = "Öğrenci: ${userName.ifBlank { "Minik Kâşif" }}",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF64748B)
                            )
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            IconButton(
                                onClick = { shareReportWithParent() },
                                modifier = Modifier
                                    .size(46.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFFE0F2FE))
                                    .testTag("share_report_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Share,
                                    contentDescription = "Raporu Paylaş",
                                    tint = Color(0xFF0284C7)
                                )
                            }
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(62.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFFDBEAFE))
                                    .border(3.dp, Color(0xFF2563EB), CircleShape)
                            ) {
                                Text(
                                    text = "%$accuracyPercent",
                                    fontSize = 17.sp,
                                    fontWeight = FontWeight.Black,
                                    color = Color(0xFF1D4ED8)
                                )
                            }
                        }
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        SummaryStatBox(
                            label = "Toplam Doğru",
                            value = "$totalCorrect",
                            bg = Color(0xFFD1FAE5),
                            fg = Color(0xFF065F46),
                            modifier = Modifier.weight(1f)
                        )
                        SummaryStatBox(
                            label = "Usta Kelime",
                            value = "${masteredWords.size}/${words.size}",
                            bg = Color(0xFFFEF3C7),
                            fg = Color(0xFF92400E),
                            modifier = Modifier.weight(1f)
                        )
                        SummaryStatBox(
                            label = "Günlük Seri",
                            value = "$streak 🔥",
                            bg = Color(0xFFFFEDD5),
                            fg = Color(0xFF9A3412),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // 2. Son 7 Günlük Çalışma Grafiği
            Card(
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(2.dp, Color(0xFFC7D2FE), RoundedCornerShape(28.dp))
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "📅 Haftalık Çalışma Grafiği",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Black,
                        color = Color(0xFF1E293B)
                    )
                    val maxCount = (last7Days.maxOfOrNull { it.second } ?: 1).coerceAtLeast(5)
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(120.dp)
                            .background(Color(0xFFF8FAFC), RoundedCornerShape(18.dp))
                            .padding(horizontal = 12.dp, vertical = 10.dp)
                    ) {
                        last7Days.forEachIndexed { idx, (dayLabel, count) ->
                            val isToday = idx == 6
                            val ratio = (count.toFloat() / maxCount.toFloat()).coerceIn(0.12f, 1f)
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Bottom,
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    text = if (count > 0) "$count" else "",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Black,
                                    color = if (isToday) Color(0xFF4F46E5) else Color(0xFF64748B)
                                )
                                Spacer(Modifier.height(4.dp))
                                Box(
                                    modifier = Modifier
                                        .width(22.dp)
                                        .height((68 * ratio).dp)
                                        .clip(RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp))
                                        .background(
                                            when {
                                                isToday -> Color(0xFF4F46E5)
                                                count > 0 -> Color(0xFF38BDF8)
                                                else -> Color(0xFFE2E8F0)
                                            }
                                        )
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = dayLabel,
                                    fontSize = 11.sp,
                                    fontWeight = if (isToday) FontWeight.Black else FontWeight.Bold,
                                    color = if (isToday) Color(0xFF312E81) else Color(0xFF64748B)
                                )
                            }
                        }
                    }
                }
            }

            // 3. Özel Hata Kampı Çağrı Kartı
            Card(
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF7ED)),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(3.dp, Color(0xFFFB923C), RoundedCornerShape(28.dp))
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.LocalFireDepartment,
                            contentDescription = null,
                            tint = Color(0xFFEA580C),
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = if (troubledWords.isNotEmpty()) {
                                "Hata Kampı (${troubledWords.size} Zorlu Kelime)"
                            } else {
                                "Özel Pekiştirme Kampı"
                            },
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Black,
                            color = Color(0xFF7C2D12)
                        )
                    }
                    Text(
                        text = if (troubledWords.isNotEmpty()) {
                            "Yanlış yaptığın kelimeleri tek tıkla tekrar çalışarak hemen ustalaş!"
                        } else {
                            "Harika gidiyorsun! Henüz hata yaptığın kelime yok, yine de hız antrenmanı yapabilirsin."
                        },
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF9A3412)
                    )
                    Stats3DButton(
                        onClick = { startMistakeCamp() },
                        containerColor = Color(0xFFEA580C),
                        shadowColor = Color(0xFF9A3412),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(58.dp)
                            .testTag("start_mistake_camp_button")
                    ) {
                        Text(
                            text = "🔥 Hata Kampını Başlat (+2 ⭐)",
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Black,
                            color = Color.White
                        )
                    }
                }
            }

            // 4. Seviye Bazlı Başarı Karnesi
            Card(
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(2.dp, Color(0xFFE2E8F0), RoundedCornerShape(28.dp))
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "📈 Seviye Bazlı İlerleme",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Black,
                        color = Color(0xFF1E293B)
                    )
                    listOf(
                        Triple(1, "🌱 1. Seviye (Günlük Kelimeler)", Color(0xFF10B981)),
                        Triple(2, "🚀 2. Seviye (Ses Olayları)", Color(0xFF0EA5E9)),
                        Triple(3, "👑 3. Seviye (Usta Kelimeler)", Color(0xFF8B5CF6))
                    ).forEach { (lvl, label, barColor) ->
                        val lvlWords = words.filter { it.level == lvl }
                        val lvlMastered = lvlWords.count { w ->
                            val st = wordStatsMap[w.id]
                            st != null && st.correctCount >= 1 && st.correctCount >= st.wrongCount
                        }
                        BadgeProgressRow(label, lvlMastered, lvlWords.size, barColor)
                    }
                }
            }

            // 5. Başarı Kupaları ve Rozet Vitrini (6 Rozet)
            Card(
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(2.dp, Color(0xFFFDE047), RoundedCornerShape(28.dp))
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "🏆 Başarı Kupaları Vitrini",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Black,
                        color = Color(0xFF78350F)
                    )
                    val trophies = listOf(
                        Triple("İlk Adım", "🌱", totalSolved >= 1),
                        Triple("Keskin Göz", "🦅", totalCorrect >= 10),
                        Triple("Seri Ustası", "🔥", streak >= 3 || totalCorrect >= 25),
                        Triple("Yıldız Toplayıcı", "⭐", totalStars >= 30),
                        Triple("Kelime Bilgini", "🦉", masteredWords.size >= 15),
                        Triple("Türkçe Şampiyonu", "👑", masteredWords.size >= 40)
                    )
                    trophies.chunked(3).forEach { rowList ->
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            rowList.forEach { (title, icon, unlocked) ->
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier
                                        .weight(1f)
                                        .background(
                                            if (unlocked) Color(0xFFFEF3C7) else Color(0xFFF1F5F9),
                                            RoundedCornerShape(18.dp)
                                        )
                                        .border(
                                            2.dp,
                                            if (unlocked) Color(0xFFF59E0B) else Color(0xFFCBD5E1),
                                            RoundedCornerShape(18.dp)
                                        )
                                        .padding(vertical = 12.dp, horizontal = 6.dp)
                                ) {
                                    Text(text = if (unlocked) icon else "🔒", fontSize = 28.sp)
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = title,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Black,
                                        color = if (unlocked) Color(0xFF78350F) else Color(0xFF94A3B8),
                                        textAlign = TextAlign.Center,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 6. En Çok Çalışılması Gereken Kelimeler Listesi
            if (troubledWords.isNotEmpty()) {
                Card(
                    shape = RoundedCornerShape(28.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(2.dp, Color(0xFFFECDD3), RoundedCornerShape(28.dp))
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "📌 Dikkat Edilmesi Gereken Kelimeler",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Black,
                            color = Color(0xFF881337)
                        )
                        troubledWords.take(10).forEach { w ->
                            val st = wordStatsMap[w.id]
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(Color(0xFFFFF1F2), RoundedCornerShape(16.dp))
                                    .padding(horizontal = 14.dp, vertical = 10.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = w.wrong,
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFFE11D48),
                                        textDecoration = TextDecoration.LineThrough
                                    )
                                    Text(
                                        text = "  ➔  ",
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Black,
                                        color = Color(0xFF64748B)
                                    )
                                    Text(
                                        text = w.correct,
                                        fontSize = 17.sp,
                                        fontWeight = FontWeight.Black,
                                        color = Color(0xFF059669)
                                    )
                                }
                                Text(
                                    text = "${st?.wrongCount ?: 0} hata",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color(0xFFBE123C)
                                )
                            }
                        }
                    }
                }
            }

            VersionFooter()
        }
    }
}

@Composable
private fun SummaryStatBox(
    label: String,
    value: String,
    bg: Color,
    fg: Color,
    modifier: Modifier = Modifier
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .background(bg, RoundedCornerShape(18.dp))
            .padding(vertical = 12.dp, horizontal = 8.dp)
    ) {
        Text(text = value, fontSize = 19.sp, fontWeight = FontWeight.Black, color = fg)
        Spacer(Modifier.height(2.dp))
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = fg.copy(alpha = 0.85f),
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun BadgeProgressRow(
    label: String,
    count: Int,
    total: Int,
    barColor: Color
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = label,
                fontSize = 14.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color(0xFF334155)
            )
            Text(
                text = "$count / $total",
                fontSize = 13.sp,
                fontWeight = FontWeight.Black,
                color = barColor
            )
        }
        LinearProgressIndicator(
            progress = { if (total > 0) count.toFloat() / total.toFloat() else 0f },
            modifier = Modifier
                .fillMaxWidth()
                .height(10.dp)
                .clip(CircleShape),
            color = barColor,
            trackColor = Color(0xFFE2E8F0)
        )
    }
}

@Composable
private fun Stats3DButton(
    onClick: () -> Unit,
    containerColor: Color,
    shadowColor: Color,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(if (isPressed) 0.97f else 1f, label = "scale")
    Box(
        modifier = modifier
            .scale(scale)
            .clip(RoundedCornerShape(18.dp))
            .background(shadowColor)
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(),
                onClick = onClick
            )
            .padding(bottom = if (isPressed) 0.dp else 5.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(18.dp))
                .background(containerColor),
            contentAlignment = Alignment.Center,
            content = content
        )
    }
}
