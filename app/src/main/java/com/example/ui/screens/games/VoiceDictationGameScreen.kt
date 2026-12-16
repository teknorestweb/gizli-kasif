package com.example.ui.screens.games

import android.speech.tts.TextToSpeech
import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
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
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.WordsData
import com.example.model.SoundType
import com.example.model.WordItem
import com.example.ui.components.FeedbackModal
import com.example.ui.components.VersionFooter
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.Locale

private fun buildAudioDistractor(correct: String): String {
    return when {
        correct.contains("ğ") -> correct.replaceFirst("ğ", "g")
        correct.contains("ş") -> correct.replaceFirst("ş", "s")
        correct.contains("ç") -> correct.replaceFirst("ç", "c")
        correct.contains("ı") -> correct.replaceFirst("ı", "i")
        correct.contains("o") -> correct.replaceFirst("o", "u")
        correct.contains(" ") -> correct.replace(" ", "")
        else -> correct + "k"
    }
}

@Composable
fun VoiceDictationGameScreen(
    onBack: () -> Unit,
    getSmartWords: (count: Int, levelFilter: Int?) -> List<WordItem>,
    onRecordResult: (wordId: Int, isCorrect: Boolean, starsEarned: Int) -> Unit,
    onPlaySound: (SoundType) -> Unit,
    modifier: Modifier = Modifier,
    allWords: List<WordItem> = WordsData.words
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var ttsReady by remember { mutableStateOf(false) }
    var isSpeaking by remember { mutableStateOf(false) }
    var ttsInstance by remember { mutableStateOf<TextToSpeech?>(null) }

    DisposableEffect(context) {
        var engine: TextToSpeech? = null
        engine = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                val res = engine?.setLanguage(Locale.forLanguageTag("tr-TR"))
                engine?.setSpeechRate(0.85f)
                ttsReady = res != TextToSpeech.LANG_MISSING_DATA && res != TextToSpeech.LANG_NOT_SUPPORTED
            } else {
                ttsReady = false
            }
        }
        ttsInstance = engine
        onDispose {
            engine?.stop()
            engine?.shutdown()
        }
    }

    fun speakWord(text: String) {
        isSpeaking = true
        if (ttsReady && ttsInstance != null) {
            ttsInstance?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "word_utterance")
        } else {
            onPlaySound(SoundType.POP)
        }
        scope.launch {
            delay(850)
            isSpeaking = false
        }
    }

    var selectedLevel by remember { mutableStateOf<Int?>(null) }
    var questions by remember { mutableStateOf<List<WordItem>>(emptyList()) }
    var currentIndex by remember { mutableIntStateOf(0) }
    var options by remember { mutableStateOf<List<Pair<String, Boolean>>>(emptyList()) }
    var pickedOption by remember { mutableStateOf<String?>(null) }
    var streak by remember { mutableIntStateOf(0) }
    var sessionStars by remember { mutableIntStateOf(0) }
    var correctCount by remember { mutableIntStateOf(0) }
    var isFinished by remember { mutableStateOf(false) }
    var showFeedback by remember { mutableStateOf(false) }
    var lastAnswerCorrect by remember { mutableStateOf(false) }
    var lastEarnedStars by remember { mutableIntStateOf(0) }

    fun prepareTurn(word: WordItem, lvl: Int) {
        val list = mutableListOf(
            word.correct to true,
            word.wrong to false
        )
        if (lvl != 1) {
            val extra = buildAudioDistractor(word.correct)
            if (extra != word.correct && extra != word.wrong) {
                list.add(extra to false)
            }
        }
        options = list.shuffled()
        pickedOption = null
        speakWord(word.correct)
    }

    fun startLevel(level: Int?) {
        onPlaySound(SoundType.POP)
        val picked = getSmartWords(10, level).ifEmpty {
            allWords.shuffled().take(10)
        }
        selectedLevel = level ?: 0
        questions = picked
        currentIndex = 0
        streak = 0
        sessionStars = 0
        correctCount = 0
        isFinished = false
        showFeedback = false
        if (picked.isNotEmpty()) {
            prepareTurn(picked[0], level ?: 0)
        }
    }

    BackHandler {
        if (selectedLevel != null) {
            onPlaySound(SoundType.POP)
            selectedLevel = null
            isFinished = false
            showFeedback = false
        } else {
            onPlaySound(SoundType.POP)
            onBack()
        }
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        if (selectedLevel == null) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 600.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Dictation3DButton(
                        onClick = {
                            onPlaySound(SoundType.POP)
                            onBack()
                        },
                        containerColor = Color.White,
                        shadowColor = Color(0xFFCBD5E1),
                        modifier = Modifier
                            .size(56.dp)
                            .testTag("dictation_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Geri",
                            tint = Color(0xFF334155)
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "Sesli Dikte",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Black,
                            color = Color(0xFF1E293B)
                        )
                        Text(
                            text = "Kulak kesil, doğru yazılışı bul!",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF64748B)
                        )
                    }
                }

                Card(
                    shape = RoundedCornerShape(28.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFE0F2FE)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(2.dp, Color(0xFF7DD3FC), RoundedCornerShape(28.dp))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("🎧🔊🦉", fontSize = 44.sp)
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "Kulakla Yazım Yarışması!",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Black,
                            color = Color(0xFF0C4A6E),
                            textAlign = TextAlign.Center
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "Hoparlöre basıp kelimeyi dikkatle dinle, alttaki kartlardan DOĞRU yazılanı seç!",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF0369A1),
                            textAlign = TextAlign.Center
                        )
                    }
                }

                val levels = listOf(
                    Triple(1, "🔈 1. Seviye (Net Sesler)", Color(0xFF0284C7) to Color(0xFF0369A1)),
                    Triple(2, "🔉 2. Seviye (Dikkatli Kulaklar)", Color(0xFF0EA5E9) to Color(0xFF0284C7)),
                    Triple(3, "🔊 3. Seviye (Dikte Ustası)", Color(0xFF2563EB) to Color(0xFF1D4ED8)),
                    Triple(null, "🎲 Karışık Sesli Maraton", Color(0xFFF59E0B) to Color(0xFFD97706))
                )

                levels.forEachIndexed { idx, (lvl, title, colors) ->
                    Dictation3DButton(
                        onClick = { startLevel(lvl) },
                        containerColor = colors.first,
                        shadowColor = colors.second,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(68.dp)
                            .testTag("dictation_level_${lvl ?: "mix"}_$idx")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = title,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Black,
                                color = if (lvl == null) Color(0xFF451A03) else Color.White
                            )
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                                contentDescription = null,
                                tint = if (lvl == null) Color(0xFF451A03) else Color.White
                            )
                        }
                    }
                }

                VersionFooter()
            }
            return@Box
        }

        if (isFinished) {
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
                        .border(4.dp, Color(0xFF38BDF8), RoundedCornerShape(32.dp))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Text("🎧🏆", fontSize = 54.sp)
                        Text(
                            text = "Süper Dinleyici!",
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Black,
                            color = Color(0xFF1E293B),
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "${questions.size} sesli kelimeden $correctCount tanesini doğru yazdın!",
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
                                imageVector = Icons.Rounded.Star,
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

                        Dictation3DButton(
                            onClick = { startLevel(if (selectedLevel == 0) null else selectedLevel) },
                            containerColor = Color(0xFF0284C7),
                            shadowColor = Color(0xFF0369A1),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(60.dp)
                                .testTag("dictation_replay_button")
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.Refresh,
                                    contentDescription = null,
                                    tint = Color.White
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = "Tekrar Dinle ve Yarış",
                                    fontSize = 19.sp,
                                    fontWeight = FontWeight.Black,
                                    color = Color.White
                                )
                            }
                        }

                        Dictation3DButton(
                            onClick = {
                                onPlaySound(SoundType.POP)
                                onBack()
                            },
                            containerColor = Color(0xFFF1F5F9),
                            shadowColor = Color(0xFFCBD5E1),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(56.dp)
                                .testTag("dictation_back_hub_button")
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

                Spacer(Modifier.height(12.dp))
                VersionFooter()
            }
            return@Box
        }

        val currentWord = questions.getOrNull(currentIndex)
        if (currentWord != null) {
            val speakerScale by animateFloatAsState(
                targetValue = if (isSpeaking) 1.12f else 1f,
                label = "speakerScale"
            )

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
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color.White, RoundedCornerShape(20.dp))
                        .border(2.dp, Color(0xFFBAE6FD), RoundedCornerShape(20.dp))
                        .padding(10.dp)
                ) {
                    Dictation3DButton(
                        onClick = {
                            onPlaySound(SoundType.POP)
                            selectedLevel = null
                        },
                        containerColor = Color(0xFFF1F5F9),
                        shadowColor = Color(0xFFCBD5E1),
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("dictation_gameplay_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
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
                                text = "Ses ${currentIndex + 1} / ${questions.size}",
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
                            color = Color(0xFF0284C7),
                            trackColor = Color(0xFFE2E8F0)
                        )
                    }

                    if (streak >= 2) {
                        Box(
                            modifier = Modifier
                                .background(Color(0xFFFFEDD5), RoundedCornerShape(14.dp))
                                .border(1.dp, Color(0xFFFB923C), RoundedCornerShape(14.dp))
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = "🔥 ${streak}x",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Black,
                                color = Color(0xFFEA580C)
                            )
                        }
                    }
                }

                Card(
                    shape = RoundedCornerShape(28.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(3.dp, Color(0xFF7DD3FC), RoundedCornerShape(28.dp))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(22.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "DİNLE VE DOĞRU YAZILIŞI SEÇ",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Black,
                            color = Color(0xFF0369A1)
                        )
                        Spacer(Modifier.height(16.dp))
                        Dictation3DButton(
                            onClick = { speakWord(currentWord.correct) },
                            containerColor = Color(0xFF0EA5E9),
                            shadowColor = Color(0xFF0369A1),
                            modifier = Modifier
                                .size(116.dp)
                                .scale(speakerScale)
                                .testTag("dictation_speak_button")
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                                    contentDescription = "Kelimeyi Dinle",
                                    tint = Color.White,
                                    modifier = Modifier.size(48.dp)
                                )
                                Text(
                                    text = "DİNLE",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Black,
                                    color = Color.White
                                )
                            }
                        }
                        Spacer(Modifier.height(12.dp))
                        Text(
                            text = if (ttsReady) {
                                "Tekrar duymak için hoparlöre dokun!"
                            } else {
                                "İpucu: ${currentWord.tip}"
                            },
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF475569),
                            textAlign = TextAlign.Center
                        )
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    options.forEachIndexed { idx, (optionText, isRight) ->
                        val isPicked = pickedOption == optionText
                        val bgColor by animateColorAsState(
                            targetValue = when {
                                isPicked && isRight -> Color(0xFF10B981)
                                isPicked && !isRight -> Color(0xFFF43F5E)
                                else -> Color(0xFF2563EB)
                            },
                            label = "dictationBtnBg_$idx"
                        )
                        val shColor = when {
                            isPicked && isRight -> Color(0xFF047857)
                            isPicked && !isRight -> Color(0xFFBE123C)
                            else -> Color(0xFF1D4ED8)
                        }
                        Dictation3DButton(
                            onClick = {
                                if (pickedOption != null || showFeedback) return@Dictation3DButton
                                pickedOption = optionText
                                if (isRight) {
                                    val nextStreak = streak + 1
                                    val stars = if (nextStreak >= 3) 2 else 1
                                    streak = nextStreak
                                    sessionStars += stars
                                    correctCount += 1
                                    lastAnswerCorrect = true
                                    lastEarnedStars = stars
                                    onPlaySound(SoundType.DING_DONG)
                                    onRecordResult(currentWord.id, true, stars)
                                } else {
                                    streak = 0
                                    lastAnswerCorrect = false
                                    lastEarnedStars = 0
                                    onPlaySound(SoundType.BOING)
                                    onRecordResult(currentWord.id, false, 0)
                                }
                                scope.launch {
                                    delay(400)
                                    showFeedback = true
                                }
                            },
                            containerColor = bgColor,
                            shadowColor = shColor,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(72.dp)
                                .testTag("dictation_option_$idx")
                        ) {
                            Text(
                                text = optionText,
                                fontSize = 25.sp,
                                fontWeight = FontWeight.Black,
                                color = Color.White
                            )
                        }
                    }
                }

                VersionFooter()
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
                        onPlaySound(SoundType.LEVEL_COMPLETE)
                    } else {
                        currentIndex += 1
                        prepareTurn(questions[currentIndex], selectedLevel ?: 0)
                    }
                }
            )
        }
    }
}

@Composable
private fun Dictation3DButton(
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
        label = "dictation_btn_scale"
    )
    Box(
        modifier = modifier
            .scale(scale)
            .clip(RoundedCornerShape(22.dp))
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
                .clip(RoundedCornerShape(22.dp))
                .background(containerColor),
            contentAlignment = Alignment.Center,
            content = content
        )
    }
}
