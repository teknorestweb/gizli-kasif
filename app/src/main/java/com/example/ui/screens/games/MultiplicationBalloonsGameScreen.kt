package com.example.ui.screens.games

import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.FeedbackModal
import com.example.ui.screens.AppAppearanceState
import com.example.ui.screens.LocalAppDesignPalette
import com.example.ui.screens.VoiceAudioManager
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.random.Random

private data class MultQuestion(
    val badge: String,
    val prompt: String,
    val spoken: String,
    val answer: Int,
    val tip: String,
    val options: List<Int>
)

private fun generateMultiplicationAndRhythmQuestions(count: Int = 10): List<MultQuestion> {
    val list = mutableListOf<MultQuestion>()
    while (list.size < count) {
        if (list.size % 2 == 0) {
            val a = Random.nextInt(1, 6) // 2. sınıf 1-5 arası çarpım tablosu
            val b = Random.nextInt(1, 11)
            val ans = a * b
            val distractors = setOf(
                ans + a,
                (ans - a).coerceAtLeast(1),
                ans + 2,
                (ans - 1).coerceAtLeast(1),
                a + b,
                ans + 3
            ).filter { it > 0 && it != ans }.shuffled().take(2)
            list.add(
                MultQuestion(
                    badge = "ÇARPIM TABLOSU",
                    prompt = "$a × $b = ?",
                    spoken = "$a kere $b kaç eder?",
                    answer = ans,
                    tip = "$a tane $b'nin toplamı $ans eder ($a × $b = $ans).",
                    options = (distractors + ans).shuffled()
                )
            )
        } else {
            val step = listOf(2, 3, 4, 5).random()
            val startIdx = Random.nextInt(1, 6)
            val n1 = step * startIdx
            val n2 = step * (startIdx + 1)
            val ans = step * (startIdx + 2)
            val n4 = step * (startIdx + 3)
            val distractors = setOf(ans + step, ans - 1, ans + 1, ans + 2)
                .filter { it > 0 && it != ans }.shuffled().take(2)
            list.add(
                MultQuestion(
                    badge = "$step'ER RİTMİK SAYMA",
                    prompt = "$n1 - $n2 - [ ? ] - $n4",
                    spoken = "$step'er ritmik sayarken $n1, $n2 sayılarından sonra hangi sayı gelir?",
                    answer = ans,
                    tip = "$step'er ileriye sayarken $n2 sayısına $step ekleriz ve $ans buluruz.",
                    options = (distractors + ans).shuffled()
                )
            )
        }
    }
    return list
}

@Composable
fun MultiplicationBalloonsGameScreen(
    onAddStars: (Int) -> Unit,
    onPlaySound: (String) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val btnStyle = AppAppearanceState.getActiveButtonOption()
    val buttonShape = RoundedCornerShape(btnStyle.cornerRadius)
    val buttonBorder = if (btnStyle.borderColor != null && btnStyle.borderWidth > 0.dp) {
        BorderStroke(btnStyle.borderWidth, btnStyle.borderColor)
    } else null

    DisposableEffect(Unit) {
        onDispose { VoiceAudioManager.stopAll() }
    }

    fun speak(text: String) {
        VoiceAudioManager.speakTurkishSmart(context, text)
    }

    var isStarted by remember { mutableStateOf(false) }
    var questions by remember { mutableStateOf<List<MultQuestion>>(emptyList()) }
    var currentIndex by remember { mutableIntStateOf(0) }
    var pickedOption by remember { mutableStateOf<Int?>(null) }
    var streak by remember { mutableIntStateOf(0) }
    var sessionStars by remember { mutableIntStateOf(0) }
    var correctCount by remember { mutableIntStateOf(0) }
    var isFinished by remember { mutableStateOf(false) }
    var showFeedback by remember { mutableStateOf(false) }
    var lastOk by remember { mutableStateOf(false) }
    var lastStars by remember { mutableIntStateOf(0) }

    BackHandler {
        if (isStarted && !isFinished) {
            isStarted = false
        } else {
            onBack()
        }
    }

    fun startGame() {
        onPlaySound("pop")
        val q = generateMultiplicationAndRhythmQuestions(10)
        questions = q
        currentIndex = 0
        pickedOption = null
        streak = 0
        sessionStars = 0
        correctCount = 0
        isFinished = false
        showFeedback = false
        isStarted = true
        if (q.isNotEmpty()) speak(q[0].spoken)
    }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        if (!isStarted) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 600.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .size(52.dp)
                            .background(Color.White, RoundedCornerShape(16.dp))
                            .testTag("mult_back_button")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Geri", tint = Color(0xFF0F172A))
                    }
                    Spacer(Modifier.width(12.dp))
                    val isDarkTheme = LocalAppDesignPalette.current.isDarkTheme
                    Column {
                        Text(
                            text = "Çarpım & Ritmik Balonlar",
                            fontSize = 23.sp,
                            fontWeight = FontWeight.Black,
                            color = if (isDarkTheme) Color.White else Color(0xFF1E293B)
                        )
                        Text(
                            text = "2. Sınıf Çarpım Tablosu (1-5) & Ritmik Sayma",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isDarkTheme) Color(0xFFCBD5E1) else Color(0xFF64748B)
                        )
                    }
                }

                Card(
                    shape = RoundedCornerShape(26.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFCE7F3)),
                    border = BorderStroke(2.dp, Color(0xFFF472B6))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("🎈✖️⭐", fontSize = 44.sp)
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "Doğru Sayı Balonunu Patlat!",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Black,
                            color = Color(0xFF831843)
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "2'şer, 3'er, 4'er, 5'er ritmik sayma örüntülerini ve çarpma işlemlerini çözerek balonları patlat!",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF9D174D),
                            textAlign = TextAlign.Center
                        )
                    }
                }

                Button(
                    onClick = { startGame() },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFDB2777)),
                    shape = buttonShape,
                    border = buttonBorder,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(68.dp)
                        .testTag("mult_start_button")
                ) {
                    Text(
                        text = "🎈 Oyuna Başla (10 Soru)",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Black,
                        color = Color.White
                    )
                }
            }
            return@Box
        }

        if (isFinished) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 520.dp)
                    .padding(16.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Card(
                    shape = RoundedCornerShape(28.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(3.dp, Color(0xFFF472B6))
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text("🎈🏆", fontSize = 52.sp)
                        Text(
                            text = "Çarpım Şampiyonu!",
                            fontSize = 26.sp,
                            fontWeight = FontWeight.Black,
                            color = Color(0xFF1E293B)
                        )
                        Text(
                            text = "${questions.size} sorudan $correctCount tanesini doğru bildin!",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF475569),
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "+$sessionStars ⭐",
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Black,
                            color = Color(0xFFD97706)
                        )
                        Button(
                            onClick = { startGame() },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFDB2777)),
                            shape = buttonShape,
                            border = buttonBorder,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(56.dp)
                                .testTag("mult_replay_button")
                        ) {
                            Icon(Icons.Default.Refresh, contentDescription = null, tint = Color.White)
                            Spacer(Modifier.width(8.dp))
                            Text("Tekrar Oyna", fontWeight = FontWeight.Black, color = Color.White)
                        }
                        OutlinedButton(
                            onClick = onBack,
                            shape = buttonShape,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("mult_finish_back_button")
                        ) {
                            Text("Derslere Dön", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
            return@Box
        }

        val currentQ = questions[currentIndex]

        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White, RoundedCornerShape(18.dp))
                    .padding(horizontal = 8.dp, vertical = 6.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { isStarted = false }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Geri", tint = Color(0xFF0F172A))
                    }
                    Text(
                        text = "Soru ${currentIndex + 1} / ${questions.size}  •  ⭐ $sessionStars",
                        fontWeight = FontWeight.Black,
                        fontSize = 15.sp,
                        color = Color(0xFF1E293B)
                    )
                }
                IconButton(
                    onClick = { speak(currentQ.spoken) },
                    modifier = Modifier.testTag("mult_speak_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                        contentDescription = "Soruyu Dinle",
                        tint = Color(0xFFDB2777)
                    )
                }
            }

            Card(
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(3.dp, Color(0xFFF472B6), RoundedCornerShape(28.dp))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = currentQ.badge,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Black,
                        color = Color(0xFFDB2777)
                    )
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = currentQ.prompt,
                        fontSize = 34.sp,
                        fontWeight = FontWeight.Black,
                        color = Color(0xFF0F172A),
                        textAlign = TextAlign.Center
                    )
                }
            }

            currentQ.options.forEach { opt ->
                val isPicked = pickedOption == opt
                val isRight = opt == currentQ.answer
                val bg by animateColorAsState(
                    targetValue = when {
                        isPicked && isRight -> Color(0xFF10B981)
                        isPicked && !isRight -> Color(0xFFF43F5E)
                        pickedOption != null && isRight -> Color(0xFF10B981)
                        else -> Color(0xFFDB2777)
                    },
                    label = "mul_opt_$opt"
                )
                Button(
                    onClick = {
                        if (pickedOption != null || showFeedback) return@Button
                        pickedOption = opt
                        if (isRight) {
                            val nextS = streak + 1
                            val earned = if (nextS >= 3) 6 else 3
                            streak = nextS
                            sessionStars += earned
                            correctCount += 1
                            lastOk = true
                            lastStars = earned
                            onPlaySound("correct")
                            onAddStars(earned)
                            VoiceAudioManager.playCelebrationVoice(context, true, "Süper! Cevap ${currentQ.answer}")
                        } else {
                            streak = 0
                            lastOk = false
                            lastStars = 0
                            onPlaySound("wrong")
                            VoiceAudioManager.playCelebrationVoice(context, false, "Doğru cevap ${currentQ.answer}")
                        }
                        scope.launch {
                            delay(550)
                            showFeedback = true
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = bg),
                    shape = buttonShape,
                    border = buttonBorder,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(68.dp)
                        .testTag("mult_option_$opt")
                ) {
                    Text(
                        text = "🎈 $opt",
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Black,
                        color = Color.White
                    )
                }
            }
        }
    }

    if (showFeedback) {
        val currentQ = questions[currentIndex]
        FeedbackModal(
            isOpen = true,
            isCorrect = lastOk,
            wrongWord = pickedOption?.toString() ?: "",
            correctWord = currentQ.answer.toString(),
            tip = currentQ.tip,
            earnedStars = lastStars,
            wrongLabel = "SEÇİMİN",
            correctLabel = "DOĞRU SONUÇ",
            onContinue = {
                showFeedback = false
                if (currentIndex + 1 >= questions.size) {
                    isFinished = true
                    onPlaySound("win")
                } else {
                    currentIndex += 1
                    pickedOption = null
                    speak(questions[currentIndex].spoken)
                }
            }
        )
    }
}
