package com.example.ui.screens.games

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.SoundType
import com.example.model.WordItem
import com.example.ui.components.FeedbackModal
import com.example.ui.components.MascotAvatar
import com.example.ui.screens.AppAppearanceState
import kotlin.math.roundToInt
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import com.example.ui.screens.LocalAppDesignPalette

private fun makeSpaceDistractor(correct: String): String {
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
fun SpaceBridgeGameScreen(
    onBack: () -> Unit,
    getSmartWords: (Int, Int?) -> List<WordItem>,
    onRecordResult: (Int, Boolean, Int) -> Unit,
    onPlaySound: (SoundType) -> Unit,
    allWords: List<WordItem>
) {
    val scope = rememberCoroutineScope()
    val haptic = LocalHapticFeedback.current
    var selectedLevel by remember { mutableStateOf<Int?>(null) }
    var questions by remember { mutableStateOf<List<WordItem>>(emptyList()) }
    var currentIndex by remember { mutableIntStateOf(0) }
    var options by remember { mutableStateOf<List<Pair<String, Boolean>>>(emptyList()) }
    var pickedOption by remember { mutableStateOf<String?>(null) }
    var spaceStatus by remember { mutableStateOf("IDLE") } // IDLE, SUCCESS, CRASH
    var streak by remember { mutableIntStateOf(0) }
    var sessionStars by remember { mutableIntStateOf(0) }
    var correctCount by remember { mutableIntStateOf(0) }
    var isFinished by remember { mutableStateOf(false) }
    var showFeedback by remember { mutableStateOf(false) }
    var lastOk by remember { mutableStateOf(false) }
    var lastStars by remember { mutableIntStateOf(0) }

    val shake = remember { Animatable(0f) }
    LaunchedEffect(spaceStatus) {
        if (spaceStatus == "CRASH") {
            repeat(5) {
                shake.animateTo(16f, tween(50))
                shake.animateTo(-16f, tween(50))
            }
            shake.animateTo(0f, tween(50))
        }
    }

    val flyProgress by animateFloatAsState(
        targetValue = if (spaceStatus == "SUCCESS") 1f else 0f,
        animationSpec = tween(550, easing = FastOutSlowInEasing),
        label = "fly"
    )

    fun prepareTurn(word: WordItem, lvl: Int) {
        val list = mutableListOf(word.correct to true, word.wrong to false)
        if (lvl != 1) {
            val extra = makeSpaceDistractor(word.correct)
            if (extra != word.correct && extra != word.wrong) list.add(extra to false)
        }
        options = list.shuffled()
        pickedOption = null
        spaceStatus = "IDLE"
    }

    fun start(lvl: Int?) {
        onPlaySound(SoundType.POP)
        val picked = getSmartWords(10, lvl).ifEmpty { allWords.shuffled().take(10) }
        selectedLevel = lvl ?: 0; questions = picked; currentIndex = 0
        streak = 0; sessionStars = 0; correctCount = 0; isFinished = false; showFeedback = false
        if (picked.isNotEmpty()) prepareTurn(picked[0], lvl ?: 0)
    }

    if (selectedLevel == null) {
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack, modifier = Modifier.size(52.dp).background(Color.White, RoundedCornerShape(16.dp))) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, "Geri", tint = Color(0xFF0F172A))
                }
                Spacer(Modifier.width(12.dp))
                val isDarkTheme = LocalAppDesignPalette.current.isDarkTheme
                Column {
                    Text("Uzay Köprüsü", fontSize = 24.sp, fontWeight = FontWeight.Black, color = if (isDarkTheme) Color.White else Color(0xFF1E293B))
                    Text("Doğru meteoru seç, köprüyü kur!", fontSize = 14.sp, color = if (isDarkTheme) Color(0xFFCBD5E1) else Color(0xFF64748B))
                }
            }
            Card(shape = RoundedCornerShape(24.dp), colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1B4B))) {
                Column(Modifier.padding(18.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("🚀🌌🪐", fontSize = 40.sp)
                    Text("Doğruda lazer köprü açılır, yanlışta meteor çatlar!", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.White, textAlign = TextAlign.Center)
                }
            }
            listOf(1 to "🌙 1. Seviye", 2 to "🪐 2. Seviye", 3 to "🌌 3. Seviye", null to "✨ Karışık").forEach { (lvl, label) ->
                Button(
                    onClick = { start(lvl) },
                    colors = ButtonDefaults.buttonColors(containerColor = if (lvl == null) Color(0xFFF59E0B) else Color(0xFF4F46E5)),
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.fillMaxWidth().height(64.dp)
                ) {
                    Text(label, fontSize = 19.sp, fontWeight = FontWeight.Black, color = Color.White)
                }
            }
        }
        return
    }

    if (isFinished) {
        Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
            Card(shape = RoundedCornerShape(28.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                Column(Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("🚀🏆", fontSize = 50.sp)
                    Text("Görev Tamamlandı!", fontSize = 26.sp, fontWeight = FontWeight.Black)
                    Text("$correctCount/${questions.size} Köprü Kuruldu!", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    Text("+$sessionStars ⭐", fontSize = 26.sp, fontWeight = FontWeight.Black, color = Color(0xFFD97706))
                    Button(onClick = { start(if (selectedLevel == 0) null else selectedLevel) }, modifier = Modifier.fillMaxWidth().height(56.dp)) {
                        Icon(Icons.Default.Refresh, null); Spacer(Modifier.width(8.dp)); Text("Yeni Görev", fontWeight = FontWeight.Black)
                    }
                    OutlinedButton(onClick = onBack, modifier = Modifier.fillMaxWidth().height(50.dp)) { Text("Oyunlara Dön") }
                }
            }
        }
        return
    }

    val currentWord = questions[currentIndex]

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth().background(Color.White, RoundedCornerShape(18.dp)).padding(10.dp)) {
            IconButton(onClick = { selectedLevel = null }) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Geri", tint = Color(0xFF0F172A)) }
            Text("Adım ${currentIndex + 1}/${questions.size} • ⭐ $sessionStars", fontWeight = FontWeight.Black, fontSize = 14.sp, color = Color(0xFF1E293B))
        }

        Card(
            shape = RoundedCornerShape(26.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A)),
            modifier = Modifier.fillMaxWidth().offset { IntOffset(shake.value.roundToInt(), 0) }
                .border(4.dp, when (spaceStatus) { "SUCCESS" -> Color(0xFF34D399); "CRASH" -> Color(0xFFF43F5E); else -> Color(0xFF6366F1) }, RoundedCornerShape(26.dp))
        ) {
            Column(Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.RocketLaunch, null, tint = if (spaceStatus == "CRASH") Color(0xFFFB7185) else Color(0xFF38BDF8), modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        when (spaceStatus) {
                            "SUCCESS" -> "✨ IŞIN KÖPRÜSÜ KURULDU!"
                            "CRASH" -> "💥 METEOR ÇATLADI! DİKKAT!"
                            else -> "UZAY KÖPRÜSÜ"
                        },
                        fontSize = 12.sp, fontWeight = FontWeight.Black,
                        color = when (spaceStatus) { "SUCCESS" -> Color(0xFF6EE7B7); "CRASH" -> Color(0xFFFDA4AF); else -> Color(0xFF7DD3FC) }
                    )
                }

                Spacer(Modifier.height(12.dp))

                BoxWithConstraints(contentAlignment = Alignment.CenterStart, modifier = Modifier.fillMaxWidth().height(70.dp)) {
                    val travel = maxWidth - 60.dp
                    Box(
                        Modifier.fillMaxWidth().padding(horizontal = 28.dp).height(14.dp).clip(CircleShape)
                            .background(
                                when (spaceStatus) {
                                    "SUCCESS" -> Brush.horizontalGradient(listOf(Color(0xFF38BDF8), Color(0xFF34D399), Color(0xFFFDE047)))
                                    "CRASH" -> Brush.horizontalGradient(listOf(Color(0xFFF43F5E), Color(0xFF9F1239)))
                                    else -> Brush.horizontalGradient(listOf(Color.White.copy(alpha = 0.15f), Color.White.copy(alpha = 0.15f)))
                                }
                            )
                    )
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(58.dp).clip(CircleShape).background(Color(0xFF2563EB)), contentAlignment = Alignment.Center) { Text("🌍", fontSize = 28.sp) }
                        Box(Modifier.size(58.dp).clip(CircleShape).background(Color(0xFFD97706)), contentAlignment = Alignment.Center) { Text("🪐", fontSize = 28.sp) }
                    }
                    Box(Modifier.offset(x = travel * flyProgress)) {
                        MascotAvatar(costumeId = AppAppearanceState.equippedCostume, size = 54.dp)
                    }
                }
                Spacer(Modifier.height(14.dp))
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    options.forEach { (optText, isRight) ->
                        val isPicked = pickedOption == optText
                        val bg by animateColorAsState(
                            when {
                                isPicked && isRight -> Color(0xFF10B981)
                                isPicked && !isRight -> Color(0xFFF43F5E)
                                else -> Color(0xFF312E81)
                            }, label = "bg"
                        )
                        Button(
                            onClick = {
                                if (pickedOption != null || showFeedback) return@Button
                                pickedOption = optText
                                if (isRight) {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    spaceStatus = "SUCCESS"
                                    val nextS = streak + 1; val earned = if (nextS >= 3) 6 else 3
                                    streak = nextS; sessionStars += earned; correctCount += 1; lastOk = true; lastStars = earned
                                    onPlaySound(SoundType.DING_DONG); onRecordResult(currentWord.id, true, earned)
                                } else {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    spaceStatus = "CRASH"; streak = 0; lastOk = false; lastStars = 0
                                    onPlaySound(SoundType.BOING); onRecordResult(currentWord.id, false, 0)
                                }
                                scope.launch { delay(550); showFeedback = true }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = bg),
                            shape = RoundedCornerShape(18.dp),
                            modifier = Modifier.fillMaxWidth().height(68.dp)
                        ) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text(if (isPicked && !isRight) "💥" else "☄️", fontSize = 20.sp)
                                Text(optText, fontSize = 24.sp, fontWeight = FontWeight.Black, color = Color.White)
                                Text(if (isPicked && isRight) "🚀" else "✨", fontSize = 20.sp)
                            }
                        }
                    }
                }
            }
        }
    }
    if (showFeedback) {
        FeedbackModal(
            isOpen = showFeedback,
            isCorrect = lastOk, wrongWord = currentWord.wrong, correctWord = currentWord.correct, tip = currentWord.tip, earnedStars = lastStars,
            onContinue = {
                showFeedback = false
                if (currentIndex + 1 >= questions.size) { isFinished = true; onPlaySound(SoundType.LEVEL_COMPLETE) }
                else { currentIndex += 1; prepareTurn(questions[currentIndex], selectedLevel ?: 0) }
            }
        )
    }
}
