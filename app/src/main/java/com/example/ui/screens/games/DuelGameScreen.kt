package com.example.ui.screens.games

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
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
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.WordItem
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import com.example.ui.screens.LocalAppDesignPalette

@Composable
fun DuelGameScreen(
    words: List<WordItem>,
    onRecordResult: (Int, Boolean, Int) -> Unit,
    onPlaySound: (String) -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    val scope = rememberCoroutineScope()
    var isStarted by remember { mutableStateOf(false) }
    var questions by remember { mutableStateOf<List<WordItem>>(emptyList()) }
    var currentIndex by remember { mutableIntStateOf(0) }
    var options by remember { mutableStateOf<List<Pair<String, Boolean>>>(emptyList()) }

    var p1Score by remember { mutableIntStateOf(0) } // Alt Oyuncu (Mavi)
    var p2Score by remember { mutableIntStateOf(0) } // Üst Oyuncu (Turuncu - 180 derece ters)

    var roundLocked by remember { mutableStateOf(false) }
    var p1Status by remember { mutableStateOf("") }
    var p2Status by remember { mutableStateOf("") }
    var isFinished by remember { mutableStateOf(false) }

    fun prepareTurn(word: WordItem) {
        options = listOf(word.correct to true, word.wrong to false).shuffled()
        roundLocked = false
        p1Status = ""
        p2Status = ""
    }

    fun startDuel() {
        onPlaySound("pop")
        val picked = words.shuffled().take(10)
        questions = picked
        currentIndex = 0
        p1Score = 0
        p2Score = 0
        isFinished = false
        isStarted = true
        if (picked.isNotEmpty()) {
            prepareTurn(picked[0])
        }
    }

    fun handlePlayerTap(player: Int, isCorrect: Boolean) {
        if (roundLocked || isFinished || questions.isEmpty()) return
        roundLocked = true
        val currentWord = questions[currentIndex]

        if (isCorrect) {
            onPlaySound("correct")
            onRecordResult(currentWord.id, true, 3)
            if (player == 1) {
                p1Score += 1
                p1Status = "✅ DOĞRU! (+1 Puan)"
                p2Status = "⏳ Rakip daha hızlıydı!"
            } else {
                p2Score += 1
                p2Status = "✅ DOĞRU! (+1 Puan)"
                p1Status = "⏳ Rakip daha hızlıydı!"
            }
        } else {
            onPlaySound("wrong")
            onRecordResult(currentWord.id, false, 0)
            if (player == 1) {
                p2Score += 1
                p1Status = "❌ Yanlış! Doğrusu: ${currentWord.correct}"
                p2Status = "🎉 Rakip hata yaptı! (+1 Puan)"
            } else {
                p1Score += 1
                p2Status = "❌ Yanlış! Doğrusu: ${currentWord.correct}"
                p1Status = "🎉 Rakip hata yaptı! (+1 Puan)"
            }
        }

        scope.launch {
            delay(1350)
            if (currentIndex + 1 >= questions.size) {
                isFinished = true
                onPlaySound("win")
            } else {
                currentIndex += 1
                prepareTurn(questions[currentIndex])
            }
        }
    }

    if (!isStarted) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Duel3DButton(
                    onClick = onBack,
                    containerColor = Color.White,
                    shadowColor = Color(0xFFCBD5E1),
                    modifier = Modifier
                        .size(56.dp)
                        .testTag("duel_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Geri",
                        tint = Color(0xFF334155)
                    )
                }
                Spacer(Modifier.width(12.dp))
                val isDarkTheme = LocalAppDesignPalette.current.isDarkTheme
                Column {
                    Text(
                        text = "Arkadaş Düellosu",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Black,
                        color = if (isDarkTheme) Color.White else Color(0xFF1E293B)
                    )
                    Text(
                        text = "Aynı telefonda 2 kişilik yarış!",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isDarkTheme) Color(0xFFCBD5E1) else Color(0xFF64748B)
                    )
                }
            }

            Card(
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(3.dp, Color(0xFF818CF8), RoundedCornerShape(28.dp))
            ) {
                Column(
                    modifier = Modifier.padding(22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("⚔️🏆👥", fontSize = 48.sp)
                    Text(
                        text = "Karşılıklı Kelime Yarışı!",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Black,
                        color = Color(0xFF1E293B),
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "Telefonu masaya koyun! Üst taraf 180° dönük olarak 2. Oyuncu için, alt taraf 1. Oyuncu için hazırlanır. DOĞRU yazılan kelimeye ilk basan puanı kapar!",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF475569),
                        textAlign = TextAlign.Center
                    )
                }
            }

            Spacer(Modifier.weight(1f))

            Duel3DButton(
                onClick = { startDuel() },
                containerColor = Color(0xFF4F46E5),
                shadowColor = Color(0xFF312E81),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(72.dp)
                    .testTag("duel_start_button")
            ) {
                Text(
                    text = "⚔️ DÜELLOYU BAŞLAT!",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Black,
                    color = Color.White
                )
            }
        }
        return
    }

    if (isFinished) {
        val winnerText = when {
            p1Score > p2Score -> "🔵 1. Oyuncu (Mavi) Kazandı!"
            p2Score > p1Score -> "🟠 2. Oyuncu (Turuncu) Kazandı!"
            else -> "🤝 Muhteşem Beraberlik!"
        }

        Column(
            modifier = Modifier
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
                    .border(4.dp, Color(0xFFFBBF24), RoundedCornerShape(32.dp))
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.EmojiEvents,
                        contentDescription = null,
                        tint = Color(0xFFF59E0B),
                        modifier = Modifier.size(64.dp)
                    )
                    Text(
                        text = winnerText,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Black,
                        color = Color(0xFF1E293B),
                        textAlign = TextAlign.Center
                    )

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .weight(1f)
                                .background(Color(0xFFDBEAFE), RoundedCornerShape(20.dp))
                                .border(2.dp, Color(0xFF3B82F6), RoundedCornerShape(20.dp))
                                .padding(14.dp)
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "1. Oyuncu",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF1E40AF)
                                )
                                Text(
                                    text = "$p1Score",
                                    fontSize = 30.sp,
                                    fontWeight = FontWeight.Black,
                                    color = Color(0xFF1D4ED8)
                                )
                            }
                        }
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .weight(1f)
                                .background(Color(0xFFFFEDD5), RoundedCornerShape(20.dp))
                                .border(2.dp, Color(0xFFF97316), RoundedCornerShape(20.dp))
                                .padding(14.dp)
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "2. Oyuncu",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF9A3412)
                                )
                                Text(
                                    text = "$p2Score",
                                    fontSize = 30.sp,
                                    fontWeight = FontWeight.Black,
                                    color = Color(0xFFEA580C)
                                )
                            }
                        }
                    }

                    Duel3DButton(
                        onClick = { startDuel() },
                        containerColor = Color(0xFF10B981),
                        shadowColor = Color(0xFF047857),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(60.dp)
                            .testTag("duel_rematch_button")
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = null,
                                tint = Color.White
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "Rövanş Maçı!",
                                fontSize = 19.sp,
                                fontWeight = FontWeight.Black,
                                color = Color.White
                            )
                        }
                    }

                    Duel3DButton(
                        onClick = onBack,
                        containerColor = Color(0xFFF1F5F9),
                        shadowColor = Color(0xFFCBD5E1),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .testTag("duel_return_hub_button")
                    ) {
                        Text(
                            text = "Oyunlara Dön",
                            fontSize = 17.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFF334155)
                        )
                    }
                }
            }
        }
        return
    }

    // BÖLÜNMÜŞ EKRAN DÜELLO ALANI
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(12.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // ÜST OYUNCU (2. OYUNCU - TURUNCU - 180 DERECE TERS)
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .rotate(180f)
                .background(Color(0xFFFFF7ED), RoundedCornerShape(28.dp))
                .border(3.dp, Color(0xFFFB923C), RoundedCornerShape(28.dp))
                .padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "🟠 2. Oyuncu",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Black,
                    color = Color(0xFF9A3412)
                )
                Box(
                    modifier = Modifier
                        .background(Color(0xFFF97316), CircleShape)
                        .padding(horizontal = 14.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "Skor: $p2Score",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Black,
                        color = Color.White
                    )
                }
            }

            Text(
                text = p2Status.ifEmpty { "DOĞRU YAZILANI SEÇ!" },
                fontSize = 15.sp,
                fontWeight = FontWeight.Black,
                color = Color(0xFFEA580C),
                textAlign = TextAlign.Center
            )

            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                options.forEach { (wordText, isRight) ->
                    Duel3DButton(
                        onClick = { handlePlayerTap(2, isRight) },
                        containerColor = Color(0xFFF97316),
                        shadowColor = Color(0xFFC2410C),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(64.dp)
                    ) {
                        Text(
                            text = wordText,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Black,
                            color = Color.White
                        )
                    }
                }
            }
        }

        // ORTA SKOR VE ÇIKIŞ ŞERİDİ
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp)
                .background(Color.White, CircleShape)
                .border(2.dp, Color(0xFFCBD5E1), CircleShape)
                .padding(horizontal = 14.dp, vertical = 4.dp)
        ) {
            Text(
                text = "Soru ${currentIndex + 1} / ${questions.size}",
                fontSize = 14.sp,
                fontWeight = FontWeight.Black,
                color = Color(0xFF334155)
            )
            Text(
                text = "⚔️ DÜELLO",
                fontSize = 13.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color(0xFF6366F1)
            )
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clip(CircleShape)
                    .clickable(onClick = onBack)
                    .padding(horizontal = 8.dp, vertical = 6.dp)
                    .testTag("duel_exit_button")
            ) {
                Text(
                    text = "Çıkış",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFE11D48)
                )
            }
        }

        // ALT OYUNCU (1. OYUNCU - MAVİ - DÜZ)
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .background(Color(0xFFEFF6FF), RoundedCornerShape(28.dp))
                .border(3.dp, Color(0xFF60A5FA), RoundedCornerShape(28.dp))
                .padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "🔵 1. Oyuncu",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Black,
                    color = Color(0xFF1E40AF)
                )
                Box(
                    modifier = Modifier
                        .background(Color(0xFF2563EB), CircleShape)
                        .padding(horizontal = 14.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "Skor: $p1Score",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Black,
                        color = Color.White
                    )
                }
            }

            Text(
                text = p1Status.ifEmpty { "DOĞRU YAZILANI SEÇ!" },
                fontSize = 15.sp,
                fontWeight = FontWeight.Black,
                color = Color(0xFF1D4ED8),
                textAlign = TextAlign.Center
            )

            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                options.forEach { (wordText, isRight) ->
                    Duel3DButton(
                        onClick = { handlePlayerTap(1, isRight) },
                        containerColor = Color(0xFF2563EB),
                        shadowColor = Color(0xFF1D4ED8),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(64.dp)
                    ) {
                        Text(
                            text = wordText,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Black,
                            color = Color.White
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun Duel3DButton(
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
            .padding(bottom = if (isPressed) 0.dp else 4.dp)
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
