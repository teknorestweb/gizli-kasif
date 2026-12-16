package com.example.ui.screens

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.SoundType
import com.example.model.WordItem
import com.example.model.WordStat
import com.example.ui.components.FeedbackModal
import com.example.ui.components.VersionFooter
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun StatsScreen(
    userName: String,
    totalStars: Int,
    streak: Int,
    words: List<WordItem>,
    wordStatsMap: Map<Int, WordStat>,
    onRecordResult: (wordId: Int, isCorrect: Boolean, starsEarned: Int) -> Unit,
    onPlaySound: (SoundType) -> Unit,
    modifier: Modifier = Modifier
) {
    val scope = rememberCoroutineScope()
    var isMistakeCampActive by remember { mutableStateOf(false) }
    var campWords by remember { mutableStateOf<List<WordItem>>(emptyList()) }
    var campIndex by remember { mutableIntStateOf(0) }
    var campOptions by remember { mutableStateOf<List<Pair<String, Boolean>>>(emptyList()) }
    var pickedOption by remember { mutableStateOf<String?>(null) }
    var campHealedCount by remember { mutableIntStateOf(0) }
    var campFinished by remember { mutableStateOf(false) }
    var showFeedback by remember { mutableStateOf(false) }
    var lastCorrect by remember { mutableStateOf(false) }

    val totalCorrect = wordStatsMap.values.sumOf { it.correctCount }
    val totalWrong = wordStatsMap.values.sumOf { it.wrongCount }
    val totalSolved = totalCorrect + totalWrong
    val accuracyPercent = if (totalSolved > 0) ((totalCorrect * 100f) / totalSolved).toInt() else 0

    // Ustalık rozeti hesaplama: >=2 doğru ve doğru > yanlış ise Altın
    val masteredWords = words.filter { w ->
        val st = wordStatsMap[w.id]
        st != null && st.correctCount >= 2 && st.correctCount > st.wrongCount
    }
    val silverWords = words.filter { w ->
        val st = wordStatsMap[w.id]
        st != null && st.correctCount == 1 && st.wrongCount == 0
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
        onPlaySound(SoundType.POP)
        val targetPool = if (troubledWords.isNotEmpty()) {
            troubledWords.take(10)
        } else {
            words.filter { (wordStatsMap[it.id]?.correctCount ?: 0) < 2 }
                .shuffled()
                .take(8)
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

    if (isMistakeCampActive) {
        BackHandler {
            onPlaySound(SoundType.POP)
            showFeedback = false
            isMistakeCampActive = false
        }
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        // HATA KAMPI ÖZEL MİNİ OYUN EKRANI
        if (isMistakeCampActive) {
            if (campFinished) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 560.dp)
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Card(
                        shape = RoundedCornerShape(32.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(4.dp, Color(0xFFFB923C), RoundedCornerShape(32.dp))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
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
                                onClick = {
                                    onPlaySound(SoundType.POP)
                                    isMistakeCampActive = false
                                },
                                containerColor = Color(0xFF10B981),
                                shadowColor = Color(0xFF047857),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(60.dp)
                                    .testTag("stats_camp_finish_back_button")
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

                    Spacer(Modifier.height(12.dp))
                    VersionFooter()
                }
                return@Box
            }

            val currentWord = campWords.getOrNull(campIndex)
            if (currentWord != null) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 600.dp)
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color.White, RoundedCornerShape(20.dp))
                            .border(2.dp, Color(0xFFFED7AA), RoundedCornerShape(20.dp))
                            .padding(10.dp)
                    ) {
                        Stats3DButton(
                            onClick = {
                                onPlaySound(SoundType.POP)
                                isMistakeCampActive = false
                            },
                            containerColor = Color(0xFFF1F5F9),
                            shadowColor = Color(0xFFCBD5E1),
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("stats_camp_back_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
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
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("🦉💪", fontSize = 42.sp)
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = "Daha önce bu kelimede takılmıştık. Şimdi doğrusunu seçerek rozetini kurtar!",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF7C2D12),
                                textAlign = TextAlign.Center
                            )
                        }
                    }

                    campOptions.forEachIndexed { idx, (optText, isRight) ->
                        val isPicked = pickedOption == optText
                        Stats3DButton(
                            onClick = {
                                if (pickedOption != null || showFeedback) return@Stats3DButton
                                pickedOption = optText
                                if (isRight) {
                                    campHealedCount += 1
                                    lastCorrect = true
                                    onPlaySound(SoundType.DING_DONG)
                                    onRecordResult(currentWord.id, true, 2)
                                } else {
                                    lastCorrect = false
                                    onPlaySound(SoundType.BOING)
                                    onRecordResult(currentWord.id, false, 0)
                                }
                                scope.launch {
                                    delay(350)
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
                                .testTag("stats_camp_option_$idx")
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
                            onPlaySound(SoundType.LEVEL_COMPLETE)
                        } else {
                            campIndex += 1
                            prepareCampTurn(campWords[campIndex])
                        }
                    }
                )
            }
            return@Box
        }

        // GELİŞMİŞ BAŞARI KARNESİ ANA EKRANI
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Üst Karne Başlığı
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
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Black,
                                color = Color(0xFF1E293B)
                            )
                            Text(
                                text = "Öğrenci: ${userName.ifBlank { "Minik Kâşif" }}",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF64748B)
                            )
                            Spacer(Modifier.height(6.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .background(Color(0xFFFEF3C7), CircleShape)
                                    .border(1.5.dp, Color(0xFFF59E0B), CircleShape)
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Star,
                                    contentDescription = null,
                                    tint = Color(0xFFF59E0B),
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = "$totalStars Yıldız",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color(0xFF92400E)
                                )
                            }
                        }

                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(68.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFDBEAFE))
                                .border(3.dp, Color(0xFF2563EB), CircleShape)
                        ) {
                            Text(
                                text = "%$accuracyPercent",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Black,
                                color = Color(0xFF1D4ED8)
                            )
                        }
                    }

                    // 3'lü Özet Kutuları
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

            // Özel Hata Kampı Çağrı Kartı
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
                            imageVector = Icons.Rounded.LocalFireDepartment,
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
                            .testTag("stats_start_mistake_camp_button")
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

            // Ustalık Rozetleri Dağılımı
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
                        text = "🏅 Kelime Ustalık Rozetleri",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Black,
                        color = Color(0xFF1E293B)
                    )
                    BadgeProgressRow("🥇 Altın Usta (2+ Doğru)", masteredWords.size, words.size, Color(0xFFF59E0B))
                    BadgeProgressRow("🥈 Gümüş Yolcu (1 Doğru)", silverWords.size, words.size, Color(0xFF64748B))
                    BadgeProgressRow("🎯 Tekrar Gerekenler", troubledWords.size, words.size, Color(0xFFF43F5E))
                }
            }

            // En Çok Çalışılması Gereken Kelimeler Listesi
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
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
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
        Text(
            text = value,
            fontSize = 19.sp,
            fontWeight = FontWeight.Black,
            color = fg
        )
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
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.97f else 1f,
        label = "stats_btn_scale"
    )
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
