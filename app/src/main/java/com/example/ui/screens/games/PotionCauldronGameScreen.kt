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
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.WordItem
import com.example.ui.screens.LocalAppDesignPalette
import com.example.ui.components.FeedbackModal
import com.example.ui.components.VersionFooter
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PotionCauldronGameScreen(
    words: List<WordItem>,
    onGetSmartWords: (Int, Int?) -> List<WordItem>,
    onRecordResult: (Int, Boolean, Int) -> Unit,
    onPlaySound: (String) -> Unit,
    onBack: () -> Unit
) {
    val scope = rememberCoroutineScope()
    val haptic = LocalHapticFeedback.current
    val trLocale = remember { Locale("tr", "TR") }

    var selectedLevel by remember { mutableStateOf<Int?>(null) }
    var questions by remember { mutableStateOf<List<WordItem>>(emptyList()) }
    var currentIndex by remember { mutableIntStateOf(0) }

    var letterPool by remember { mutableStateOf<List<Pair<Int, Char>>>(emptyList()) }
    var selectedIndices by remember { mutableStateOf<List<Int>>(emptyList()) }
    var showHintBanner by remember { mutableStateOf(false) }

    var streak by remember { mutableIntStateOf(0) }
    var sessionStars by remember { mutableIntStateOf(0) }
    var correctCount by remember { mutableIntStateOf(0) }
    var isFinished by remember { mutableStateOf(false) }

    var showFeedback by remember { mutableStateOf(false) }
    var lastAnswerCorrect by remember { mutableStateOf(false) }
    var lastEarnedStars by remember { mutableIntStateOf(0) }

    BackHandler {
        if (selectedLevel != null && !isFinished) {
            selectedLevel = null
        } else {
            onBack()
        }
    }

    fun prepareWordLetters(word: WordItem) {
        val target = word.correct.lowercase(trLocale)
        val extraChars = listOf('a', 'e', 'ı', 'i', 'o', 'u', 'ğ', 'y', 's', 'z')
            .filter { !target.contains(it) }
            .shuffled()
            .take(2)
        val combined = (target.toList() + extraChars).shuffled()
        letterPool = combined.mapIndexed { idx, ch -> idx to ch }
        selectedIndices = emptyList()
        showHintBanner = false
    }

    fun startLevel(level: Int?) {
        onPlaySound("pop")
        val picked = onGetSmartWords(8, level).ifEmpty { words.shuffled().take(8) }
        selectedLevel = level ?: 0
        questions = picked
        currentIndex = 0
        streak = 0
        sessionStars = 0
        correctCount = 0
        isFinished = false
        showFeedback = false
        if (picked.isNotEmpty()) {
            prepareWordLetters(picked[0])
        }
    }

    if (selectedLevel == null) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Cauldron3DButton(
                    onClick = onBack,
                    containerColor = Color.White,
                    shadowColor = Color(0xFFCBD5E1),
                    modifier = Modifier
                        .size(56.dp)
                        .testTag("potion_back_button")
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
                        text = "Sihirli İksir Kazanı",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Black,
                        color = if (isDarkTheme) Color.White else Color(0xFF1E293B)
                    )
                    Text(
                        text = "Harfleri doğru sırayla kazana at!",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isDarkTheme) Color(0xFFCBD5E1) else Color(0xFF64748B)
                    )
                }
            }

            Card(
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFF3E8FF)),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(2.dp, Color(0xFFD8B4FE), RoundedCornerShape(28.dp))
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("🧙‍♂️🧪✨", fontSize = 44.sp)
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "Kelime İksiri Hazırla!",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Black,
                        color = Color(0xFF581C87)
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Harf baloncuklarına sırayla dokunarak kelimenin DOĞRU yazılışını kazanda birleştir!",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF6B21A8),
                        textAlign = TextAlign.Center
                    )
                }
            }

            val levels = listOf(
                Triple(1, "🧪 1. Seviye (Çırak Büyücü)", Color(0xFF9333EA) to Color(0xFF6B21A8)),
                Triple(2, "🔮 2. Seviye (Usta Simyacı)", Color(0xFF7C3AED) to Color(0xFF5B21B6)),
                Triple(3, "✨ 3. Seviye (Baş Büyücü)", Color(0xFFC026D3) to Color(0xFF86198F)),
                Triple(null, "🎲 Karışık İksir Turu", Color(0xFFF59E0B) to Color(0xFFD97706))
            )

            levels.forEach { (lvl, title, colors) ->
                Cauldron3DButton(
                    onClick = { startLevel(lvl) },
                    containerColor = colors.first,
                    shadowColor = colors.second,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(68.dp)
                        .testTag("potion_level_${lvl ?: 0}")
                ) {
                    Text(
                        text = title,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Black,
                        color = if (lvl == null) Color(0xFF451A03) else Color.White
                    )
                }
            }

            VersionFooter()
        }
        return
    }

    if (isFinished) {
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
                    .border(4.dp, Color(0xFFC084FC), RoundedCornerShape(32.dp))
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text("🧪🏆", fontSize = 54.sp)
                    Text(
                        text = "Harika Simyacı!",
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Black,
                        color = Color(0xFF1E293B)
                    )
                    Text(
                        text = "${questions.size} iksirden $correctCount tanesini hatasız hazırladın!",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF475569),
                        textAlign = TextAlign.Center
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .background(Color(0xFFFEF3C7), RoundedCornerShape(20.dp))
                            .border(2.dp, Color(0xFFFCD34D), RoundedCornerShape(20.dp))
                            .padding(horizontal = 20.dp, vertical = 12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = null,
                            tint = Color(0xFFF59E0B),
                            modifier = Modifier.size(32.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "+$sessionStars Yıldız",
                            fontSize = 26.sp,
                            fontWeight = FontWeight.Black,
                            color = Color(0xFF78350F)
                        )
                    }
                    Cauldron3DButton(
                        onClick = { startLevel(if (selectedLevel == 0) null else selectedLevel) },
                        containerColor = Color(0xFF9333EA),
                        shadowColor = Color(0xFF6B21A8),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(60.dp)
                            .testTag("potion_replay_button")
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = null,
                                tint = Color.White
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "Yeni İksir Hazırla",
                                fontSize = 19.sp,
                                fontWeight = FontWeight.Black,
                                color = Color.White
                            )
                        }
                    }
                    Cauldron3DButton(
                        onClick = onBack,
                        containerColor = Color(0xFFF1F5F9),
                        shadowColor = Color(0xFFCBD5E1),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .testTag("potion_return_hub_button")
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

    val currentWord = questions[currentIndex]
    val targetWord = currentWord.correct.lowercase(trLocale)
    val builtWord = selectedIndices
        .mapNotNull { idx -> letterPool.find { it.first == idx }?.second }
        .joinToString("")

    fun checkCompletedWord(newBuilt: String) {
        if (newBuilt.length == targetWord.length) {
            if (newBuilt == targetWord) {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                val nextStreak = streak + 1
                val stars = if (nextStreak >= 3) 6 else 3
                streak = nextStreak
                sessionStars += stars
                correctCount += 1
                lastAnswerCorrect = true
                lastEarnedStars = stars
                onPlaySound("correct")
                onRecordResult(currentWord.id, true, stars)
            } else {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                streak = 0
                lastAnswerCorrect = false
                lastEarnedStars = 0
                onPlaySound("wrong")
                onRecordResult(currentWord.id, false, 0)
            }
            scope.launch {
                delay(380)
                showFeedback = true
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White, RoundedCornerShape(20.dp))
                .border(2.dp, Color(0xFFE9D5FF), RoundedCornerShape(20.dp))
                .padding(10.dp)
        ) {
            Cauldron3DButton(
                onClick = { selectedLevel = null },
                containerColor = Color(0xFFF1F5F9),
                shadowColor = Color(0xFFCBD5E1),
                modifier = Modifier.size(48.dp)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Geri",
                    tint = Color(0xFF334155)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "İksir ${currentIndex + 1} / ${questions.size}",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFF64748B)
                    )
                    Text(
                        text = "⭐ $sessionStars",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Black,
                        color = Color(0xFFD97706)
                    )
                }
                Spacer(Modifier.height(4.dp))
                LinearProgressIndicator(
                    progress = { (currentIndex + 1).toFloat() / questions.size.toFloat() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .clip(CircleShape),
                    color = Color(0xFF9333EA),
                    trackColor = Color(0xFFE2E8F0)
                )
            }
            Cauldron3DButton(
                onClick = {
                    onPlaySound("pop")
                    showHintBanner = !showHintBanner
                },
                containerColor = Color(0xFFFEF3C7),
                shadowColor = Color(0xFFF59E0B),
                modifier = Modifier.size(48.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Lightbulb,
                    contentDescription = "İpucu",
                    tint = Color(0xFFD97706)
                )
            }
        }

        if (showHintBanner) {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFEF3C7)),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(2.dp, Color(0xFFFBBF24), RoundedCornerShape(18.dp))
            ) {
                Text(
                    text = "🦉 İpucu: ${currentWord.tip}",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFF78350F),
                    modifier = Modifier.padding(12.dp)
                )
            }
        }

        // Kazan Ekranı (Oluşturulan Kelime)
        Card(
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF3B0764)),
            modifier = Modifier
                .fillMaxWidth()
                .border(4.dp, Color(0xFFC084FC), RoundedCornerShape(28.dp))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "🧪 YANLIŞI DÜZELT VE YAZ (${targetWord.length} HARF)",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Black,
                    color = Color(0xFFE9D5FF)
                )
                Text(
                    text = "Bozuk Kelime: ${currentWord.wrong}",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFFFDA4AF)
                )

                // Harf Kutucukları
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    for (i in targetWord.indices) {
                        val ch = builtWord.getOrNull(i)
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(width = 34.dp, height = 46.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (ch != null) Color(0xFF10B981) else Color(0xFF581C87))
                                .border(
                                    2.dp,
                                    if (ch != null) Color(0xFFA7F3D0) else Color(0xFFA855F7),
                                    RoundedCornerShape(12.dp)
                                )
                        ) {
                            Text(
                                text = ch?.let { if (it == ' ') "␣" else it.toString() } ?: "",
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Black,
                                color = Color.White
                            )
                        }
                    }
                }

                if (selectedIndices.isNotEmpty() && !showFeedback) {
                    TextButton(
                        onClick = {
                            onPlaySound("pop")
                            selectedIndices = selectedIndices.dropLast(1)
                        },
                        modifier = Modifier.testTag("potion_backspace_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Backspace,
                            contentDescription = "Geri Sil",
                            tint = Color(0xFFFDE047)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "Son Harfi Geri Al",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Black,
                            color = Color(0xFFFDE047)
                        )
                    }
                }
            }
        }

        // Karışık Harf Baloncukları
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            letterPool.forEach { (idx, letter) ->
                val isUsed = selectedIndices.contains(idx)
                Cauldron3DButton(
                    onClick = {
                        if (isUsed || showFeedback || selectedIndices.size >= targetWord.length) {
                            return@Cauldron3DButton
                        }
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onPlaySound("pop")
                        val nextSelected = selectedIndices + idx
                        selectedIndices = nextSelected
                        val nextBuilt = nextSelected
                            .mapNotNull { id -> letterPool.find { it.first == id }?.second }
                            .joinToString("")
                        checkCompletedWord(nextBuilt)
                    },
                    containerColor = if (isUsed) Color(0xFFE2E8F0) else Color(0xFF8B5CF6),
                    shadowColor = if (isUsed) Color(0xFFCBD5E1) else Color(0xFF5B21B6),
                    modifier = Modifier.size(62.dp)
                ) {
                    Text(
                        text = if (letter == ' ') "␣" else letter.toString(),
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Black,
                        color = if (isUsed) Color(0xFF94A3B8) else Color.White
                    )
                }
            }
        }
    }

    FeedbackModal(
        isOpen = showFeedback,
        isCorrect = lastAnswerCorrect,
        wrongWord = currentWord.wrong,
        correctWord = currentWord.correct,
        tip = currentWord.tip,
        earnedStars = lastEarnedStars,
        onContinue = {
            showFeedback = false
            if (currentIndex + 1 >= questions.size) {
                isFinished = true
                onPlaySound("win")
            } else {
                currentIndex += 1
                prepareWordLetters(questions[currentIndex])
            }
        }
    )
}

@Composable
private fun Cauldron3DButton(
    onClick: () -> Unit,
    containerColor: Color,
    shadowColor: Color,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(if (isPressed) 0.96f else 1f, label = "scale")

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
