package com.example.ui.screens

import android.content.Context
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
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.SoundType
import com.example.ui.components.VersionFooter
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private data class AdventureMilestone(
    val step: Int,
    val title: String,
    val icon: String,
    val requiredCorrect: Int,
    val color: Color,
    val shadowColor: Color
)

private data class DailyQuestItem(
    val id: String,
    val title: String,
    val icon: String,
    val target: Int,
    val rewardStars: Int
)

@Composable
fun AdventureQuestsScreen(
    totalCorrectWords: Int,
    totalSolvedWords: Int,
    currentStreak: Int,
    onClaimReward: (Int) -> Unit,
    onPlaySound: (SoundType) -> Unit,
    onStartQuickPlay: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val prefs = remember {
        context.getSharedPreferences("yazim_kasifi_quests", Context.MODE_PRIVATE)
    }
    val todayKey = remember {
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
    }

    val baseSolved = remember(todayKey) {
        val savedDate = prefs.getString("date", "")
        if (savedDate != todayKey) {
            prefs.edit()
                .putString("date", todayKey)
                .putInt("base_correct", totalCorrectWords)
                .putInt("base_solved", totalSolvedWords)
                .remove("claimed_q1")
                .remove("claimed_q2")
                .remove("claimed_q3")
                .apply()
            totalCorrectWords to totalSolvedWords
        } else {
            prefs.getInt("base_correct", totalCorrectWords) to
                prefs.getInt("base_solved", totalSolvedWords)
        }
    }

    val todayCorrect = (totalCorrectWords - baseSolved.first).coerceAtLeast(0)
    val todaySolved = (totalSolvedWords - baseSolved.second).coerceAtLeast(0)

    var claimed1 by remember { mutableStateOf(prefs.getBoolean("claimed_q1", false)) }
    var claimed2 by remember { mutableStateOf(prefs.getBoolean("claimed_q2", false)) }
    var claimed3 by remember { mutableStateOf(prefs.getBoolean("claimed_q3", false)) }

    val quests = listOf(
        Triple(
            DailyQuestItem("q1", "Bugün 5 kelimeyi doğru bil!", "🎯", 5, 10),
            todayCorrect.coerceAtMost(5),
            claimed1
        ),
        Triple(
            DailyQuestItem("q2", "Bugün 12 soru çöz!", "⚡", 12, 15),
            todaySolved.coerceAtMost(12),
            claimed2
        ),
        Triple(
            DailyQuestItem("q3", "En az 3 günlük seri yakala veya 20 doğru yap!", "🔥", 20, 25),
            (if (currentStreak >= 3) 20 else todayCorrect).coerceAtMost(20),
            claimed3
        )
    )

    val milestones = listOf(
        AdventureMilestone(1, "Kelime Çırağı", "🌱", 0, Color(0xFF10B981), Color(0xFF047857)),
        AdventureMilestone(2, "Harf Avcısı", "🎈", 5, Color(0xFF0EA5E9), Color(0xFF0369A1)),
        AdventureMilestone(3, "Uzay Yolcusu", "🚀", 15, Color(0xFF6366F1), Color(0xFF4338CA)),
        AdventureMilestone(4, "Usta Tamirci", "🔧", 30, Color(0xFFF59E0B), Color(0xFFD97706)),
        AdventureMilestone(5, "Ekspres Makinist", "🚂", 50, Color(0xFF14B8A6), Color(0xFF0F766E)),
        AdventureMilestone(6, "Hafıza Ustası", "🧠", 75, Color(0xFFEC4899), Color(0xFFBE185D)),
        AdventureMilestone(7, "Cümle Dedektifi", "🔍", 100, Color(0xFF8B5CF6), Color(0xFF6D28D9)),
        AdventureMilestone(8, "Altın Kulak", "🎧", 130, Color(0xFF3B82F6), Color(0xFF1D4ED8)),
        AdventureMilestone(9, "Bilge Kâşif", "🦉", 170, Color(0xFFF97316), Color(0xFFC2410C)),
        AdventureMilestone(10, "Türkçe Şampiyonu", "👑", 220, Color(0xFFEAB308), Color(0xFFA16207))
    )

    BackHandler {
        onPlaySound(SoundType.POP)
        onBack()
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Quest3DButton(
                    onClick = {
                        onPlaySound(SoundType.POP)
                        onBack()
                    },
                    containerColor = Color.White,
                    shadowColor = Color(0xFFCBD5E1),
                    modifier = Modifier
                        .size(56.dp)
                        .testTag("adventure_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Geri",
                        tint = Color(0xFF334155)
                    )
                }
                Spacer(Modifier.width(12.dp))
                val isDarkTheme = isDarkLivingTheme(LocalAppAppearance.current.selectedLivingTheme)
                Column {
                    Text(
                        text = "Macera & Görevler",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Black,
                        color = if (isDarkTheme) Color.White else Color(0xFF1E293B)
                    )
                    Text(
                        text = "Görevleri tamamla, yıldızları kap!",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (isDarkTheme) Color(0xFFCBD5E1) else Color(0xFF64748B)
                    )
                }
            }

            // Günlük Görevler Bölümü
            Card(
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(3.dp, Color(0xFFFDE047), RoundedCornerShape(28.dp))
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
                        Text(
                            text = "🎁 Bugünün Görevleri",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Black,
                            color = Color(0xFF78350F)
                        )
                        Box(
                            modifier = Modifier
                                .background(Color(0xFFFEF3C7), CircleShape)
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "Her Gün Yenilenir",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color(0xFFB45309)
                            )
                        }
                    }

                    quests.forEach { (quest, progress, isClaimed) ->
                        val isDone = progress >= quest.target
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    color = if (isClaimed) Color(0xFFECFDF5) else Color(0xFFF8FAFC),
                                    shape = RoundedCornerShape(20.dp)
                                )
                                .border(
                                    width = 2.dp,
                                    color = if (isDone) Color(0xFF6EE7B7) else Color(0xFFE2E8F0),
                                    shape = RoundedCornerShape(20.dp)
                                )
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(quest.icon, fontSize = 24.sp)
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        text = quest.title,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color(0xFF1E293B)
                                    )
                                }
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = "$progress/${quest.target}",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Black,
                                    color = Color(0xFF475569)
                                )
                            }

                            LinearProgressIndicator(
                                progress = { progress.toFloat() / quest.target.toFloat() },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(10.dp)
                                    .clip(CircleShape),
                                color = if (isDone) Color(0xFF10B981) else Color(0xFFF59E0B),
                                trackColor = Color(0xFFE2E8F0)
                            )

                            if (isDone && !isClaimed) {
                                Quest3DButton(
                                    onClick = {
                                        onPlaySound(SoundType.LEVEL_COMPLETE)
                                        prefs.edit().putBoolean("claimed_${quest.id}", true).apply()
                                        if (quest.id == "q1") claimed1 = true
                                        if (quest.id == "q2") claimed2 = true
                                        if (quest.id == "q3") claimed3 = true
                                        onClaimReward(quest.rewardStars)
                                    },
                                    containerColor = Color(0xFF10B981),
                                    shadowColor = Color(0xFF047857),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(52.dp)
                                        .testTag("claim_quest_${quest.id}")
                                ) {
                                    Text(
                                        text = "🎉 Ödülü Al (+${quest.rewardStars} ⭐)",
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Black,
                                        color = Color.White
                                    )
                                }
                            } else if (isClaimed) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Rounded.CheckCircle,
                                        contentDescription = null,
                                        tint = Color(0xFF059669),
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        text = "Ödül Alındı (+${quest.rewardStars} ⭐)",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Black,
                                        color = Color(0xFF059669)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 10 Duraklı Macera Yolu
            Card(
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(3.dp, Color(0xFFBAE6FD), RoundedCornerShape(28.dp))
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.EmojiEvents,
                            contentDescription = null,
                            tint = Color(0xFFF59E0B),
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Column {
                            Text(
                                text = "🗺️ Yıldız Macera Haritası",
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Black,
                                color = Color(0xFF0C4A6E)
                            )
                            Text(
                                text = "Toplam Doğru Kelime: $totalCorrectWords",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF0369A1)
                            )
                        }
                    }

                    milestones.forEach { m ->
                        val unlocked = totalCorrectWords >= m.requiredCorrect
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    color = if (unlocked) m.color.copy(alpha = 0.14f) else Color(0xFFF1F5F9),
                                    shape = RoundedCornerShape(20.dp)
                                )
                                .border(
                                    width = 2.dp,
                                    color = if (unlocked) m.color else Color(0xFFCBD5E1),
                                    shape = RoundedCornerShape(20.dp)
                                )
                                .padding(14.dp)
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(52.dp)
                                    .clip(CircleShape)
                                    .background(if (unlocked) m.color else Color(0xFF94A3B8))
                            ) {
                                Text(if (unlocked) m.icon else "🔒", fontSize = 24.sp)
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${m.step}. Durak: ${m.title}",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Black,
                                    color = if (unlocked) Color(0xFF1E293B) else Color(0xFF64748B)
                                )
                                Text(
                                    text = if (unlocked) "✅ Kilidi Açıldı!" else "${m.requiredCorrect} doğru kelime gerekli",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (unlocked) Color(0xFF059669) else Color(0xFF64748B)
                                )
                            }
                        }
                    }

                    Quest3DButton(
                        onClick = {
                            onPlaySound(SoundType.POP)
                            onStartQuickPlay()
                        },
                        containerColor = Color(0xFF6366F1),
                        shadowColor = Color(0xFF4338CA),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(60.dp)
                            .testTag("adventure_quick_play_button")
                    ) {
                        Text(
                            text = "🚀 Yeni Durak İçin Oyna!",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Black,
                            color = Color.White
                        )
                    }
                }
            }

            VersionFooter()
        }
    }
}

@Composable
private fun Quest3DButton(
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
        label = "quest_btn_scale"
    )
    Box(
        modifier = modifier
            .scale(scale)
            .clip(RoundedCornerShape(20.dp))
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
                .clip(RoundedCornerShape(20.dp))
                .background(containerColor),
            contentAlignment = Alignment.Center,
            content = content
        )
    }
}
