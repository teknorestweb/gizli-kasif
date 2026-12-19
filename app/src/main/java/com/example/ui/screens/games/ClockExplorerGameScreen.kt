package com.example.ui.screens.games

import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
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
import java.util.Locale
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

private data class ClockQuestion(
    val hour: Int,   // 1..12
    val minute: Int, // 0, 15, 30, 45
    val digitalLabel: String,
    val spokenLabel: String,
    val tip: String,
    val options: List<String>
)

private fun formatClockLabel(h: Int, m: Int): String =
    String.format(Locale.US, "%02d:%02d", h, m)

private fun spokenClockText(h: Int, m: Int): String = when (m) {
    0 -> "Saat tam $h"
    15 -> "Saat $h'i çeyrek geçiyor"
    30 -> "Saat $h buçuk"
    45 -> "Saat ${if (h == 12) 1 else h + 1}'e çeyrek var"
    else -> "Saat $h $m"
}

private fun generateClockQuestions(count: Int = 10): List<ClockQuestion> {
    val minutesPool = listOf(0, 30, 15, 45)
    val list = mutableListOf<ClockQuestion>()
    while (list.size < count) {
        val h = Random.nextInt(1, 13)
        val m = minutesPool.random()
        val label = formatClockLabel(h, m)
        val spoken = spokenClockText(h, m)
        val tip = when (m) {
            0 -> "Yelkovan 12'nin üzerinde, akrep $h'in üzerinde olduğu için $spoken."
            30 -> "Yelkovan 6'nın üzerinde olduğu için yarım saattir ($spoken)."
            15 -> "Yelkovan 3'ün üzerinde olduğu için çeyrek geçiyordur ($spoken)."
            else -> "Yelkovan 9'un üzerinde olduğu için bir sonraki saate çeyrek vardır ($spoken)."
        }
        val distractors = mutableSetOf<String>()
        while (distractors.size < 2) {
            val dh = Random.nextInt(1, 13)
            val dm = minutesPool.random()
            val dl = formatClockLabel(dh, dm)
            if (dl != label) distractors.add(dl)
        }
        list.add(
            ClockQuestion(
                hour = h,
                minute = m,
                digitalLabel = label,
                spokenLabel = spoken,
                tip = tip,
                options = (distractors.toList() + label).shuffled()
            )
        )
    }
    return list
}

@Composable
fun ClockExplorerGameScreen(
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
    var questions by remember { mutableStateOf<List<ClockQuestion>>(emptyList()) }
    var currentIndex by remember { mutableIntStateOf(0) }
    var pickedOption by remember { mutableStateOf<String?>(null) }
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
        questions = generateClockQuestions(10)
        currentIndex = 0
        pickedOption = null
        streak = 0
        sessionStars = 0
        correctCount = 0
        isFinished = false
        showFeedback = false
        isStarted = true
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
                            .testTag("clock_back_button")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Geri", tint = Color(0xFF0F172A))
                    }
                    Spacer(Modifier.width(12.dp))
                    val isDarkTheme = LocalAppDesignPalette.current.isDarkTheme
                    Column {
                        Text(
                            text = "Akıllı Saat Kâşifi",
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Black,
                            color = if (isDarkTheme) Color.White else Color(0xFF1E293B)
                        )
                        Text(
                            text = "2. Sınıf Tam, Yarım ve Çeyrek Saatler",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isDarkTheme) Color(0xFFCBD5E1) else Color(0xFF64748B)
                        )
                    }
                }

                Card(
                    shape = RoundedCornerShape(26.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFCCFBF1)),
                    border = BorderStroke(2.dp, Color(0xFF2DD4BF))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        AnalogClockCanvas(
                            hour = 3,
                            minute = 0,
                            modifier = Modifier.size(110.dp)
                        )
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = "Saati Doğru Oku!",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Black,
                            color = Color(0xFF115E59)
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "Kırmızı akrep ve mavi yelkovana bakarak saatin kaç olduğunu bul, zamanın ustası ol!",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF134E4A),
                            textAlign = TextAlign.Center
                        )
                    }
                }

                Button(
                    onClick = { startGame() },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0D9488)),
                    shape = buttonShape,
                    border = buttonBorder,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(68.dp)
                        .testTag("clock_start_button")
                ) {
                    Text(
                        text = "🕒 Oyuna Başla (10 Saat)",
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
                    border = BorderStroke(3.dp, Color(0xFF2DD4BF))
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text("🕒🏆", fontSize = 52.sp)
                        Text(
                            text = "Zaman Ustası Oldun!",
                            fontSize = 26.sp,
                            fontWeight = FontWeight.Black,
                            color = Color(0xFF1E293B)
                        )
                        Text(
                            text = "${questions.size} saatten $correctCount tanesini doğru okudun!",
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
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0D9488)),
                            shape = buttonShape,
                            border = buttonBorder,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(56.dp)
                                .testTag("clock_replay_button")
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
                                .testTag("clock_finish_back_button")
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
                        text = "Saat ${currentIndex + 1} / ${questions.size}  •  ⭐ $sessionStars",
                        fontWeight = FontWeight.Black,
                        fontSize = 15.sp,
                        color = Color(0xFF1E293B)
                    )
                }
                IconButton(
                    onClick = { speak("Saat kaç? Kırmızı akrep ve mavi yelkovana dikkat et!") },
                    modifier = Modifier.testTag("clock_speak_prompt_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                        contentDescription = "Soruyu Dinle",
                        tint = Color(0xFF0D9488)
                    )
                }
            }

            Card(
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(3.dp, Color(0xFF2DD4BF), RoundedCornerShape(28.dp))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "SAAT KAÇ? (Kırmızı: Akrep • Mavi: Yelkovan)",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Black,
                        color = Color(0xFF0F766E),
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(12.dp))
                    AnalogClockCanvas(
                        hour = currentQ.hour,
                        minute = currentQ.minute,
                        modifier = Modifier.size(196.dp)
                    )
                }
            }

            currentQ.options.forEach { opt ->
                val isPicked = pickedOption == opt
                val isRight = opt == currentQ.digitalLabel
                val bg by animateColorAsState(
                    targetValue = when {
                        isPicked && isRight -> Color(0xFF10B981)
                        isPicked && !isRight -> Color(0xFFF43F5E)
                        pickedOption != null && isRight -> Color(0xFF10B981)
                        else -> Color(0xFF0D9488)
                    },
                    label = "clock_opt_$opt"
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
                            VoiceAudioManager.playCelebrationVoice(context, true, "Doğru! ${currentQ.spokenLabel}")
                        } else {
                            streak = 0
                            lastOk = false
                            lastStars = 0
                            onPlaySound("wrong")
                            VoiceAudioManager.playCelebrationVoice(context, false, "Doğrusu ${currentQ.spokenLabel}")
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
                        .height(66.dp)
                        .testTag("clock_option_$opt")
                ) {
                    Text(
                        text = "🕒 $opt",
                        fontSize = 24.sp,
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
            wrongWord = pickedOption ?: "",
            correctWord = "${currentQ.digitalLabel} (${currentQ.spokenLabel})",
            tip = currentQ.tip,
            earnedStars = lastStars,
            wrongLabel = "SEÇİMİN",
            correctLabel = "DOĞRU SAAT",
            onContinue = {
                showFeedback = false
                if (currentIndex + 1 >= questions.size) {
                    isFinished = true
                    onPlaySound("win")
                } else {
                    currentIndex += 1
                    pickedOption = null
                }
            }
        )
    }
}

@Composable
private fun AnalogClockCanvas(
    hour: Int,
    minute: Int,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val radius = size.minDimension / 2f - 8f

        drawCircle(Color(0xFFF0FDFA), radius = radius, center = Offset(cx, cy))
        drawCircle(Color(0xFF0F766E), radius = radius, center = Offset(cx, cy), style = Stroke(width = 10f))

        // Subtle minute & hour tick marks
        for (tick in 0 until 60) {
            val angle = Math.toRadians((tick * 6.0) - 90.0)
            val isHourTick = tick % 5 == 0
            val outerR = radius * 0.96f
            val innerR = if (isHourTick) radius * 0.87f else radius * 0.92f
            drawLine(
                color = if (isHourTick) Color(0xFF0F766E) else Color(0xFF99F6E4),
                start = Offset(cx + (innerR * cos(angle)).toFloat(), cy + (innerR * sin(angle)).toFloat()),
                end = Offset(cx + (outerR * cos(angle)).toFloat(), cy + (outerR * sin(angle)).toFloat()),
                strokeWidth = if (isHourTick) 4.5f else 2f,
                cap = StrokeCap.Round
            )
        }

        val textPaint = android.graphics.Paint().apply {
            color = android.graphics.Color.parseColor("#0F172A")
            textSize = radius * 0.21f
            textAlign = android.graphics.Paint.Align.CENTER
            isFakeBoldText = true
            isAntiAlias = true
        }
        for (n in 1..12) {
            val angle = Math.toRadians((n * 30.0) - 90.0)
            val tx = cx + (radius * 0.72f * cos(angle)).toFloat()
            val ty = cy + (radius * 0.72f * sin(angle)).toFloat() + (textPaint.textSize * 0.35f)
            drawContext.canvas.nativeCanvas.drawText(n.toString(), tx, ty, textPaint)
        }

        // Mavi Yelkovan (Dakika)
        val minAngle = Math.toRadians((minute * 6.0) - 90.0)
        drawLine(
            color = Color(0xFF2563EB),
            start = Offset(cx, cy),
            end = Offset(cx + (radius * 0.63f * cos(minAngle)).toFloat(), cy + (radius * 0.63f * sin(minAngle)).toFloat()),
            strokeWidth = 8.5f,
            cap = StrokeCap.Round
        )

        // Kırmızı Akrep (Saat)
        val hourAngle = Math.toRadians(((hour % 12 + minute / 60.0) * 30.0) - 90.0)
        drawLine(
            color = Color(0xFFDC2626),
            start = Offset(cx, cy),
            end = Offset(cx + (radius * 0.43f * cos(hourAngle)).toFloat(), cy + (radius * 0.43f * sin(hourAngle)).toFloat()),
            strokeWidth = 11.5f,
            cap = StrokeCap.Round
        )

        drawCircle(Color(0xFF0F172A), radius = 10f, center = Offset(cx, cy))
        drawCircle(Color.White, radius = 4f, center = Offset(cx, cy))
    }
}
