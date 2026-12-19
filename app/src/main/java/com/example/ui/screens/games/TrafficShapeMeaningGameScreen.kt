package com.example.ui.screens.games

import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.FeedbackModal
import com.example.ui.screens.AppAppearanceState
import com.example.ui.screens.LocalAppAppearance
import com.example.ui.screens.VoiceAudioManager
import com.example.ui.screens.isDarkLivingTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun TrafficShapeMeaningGameScreen(
    onAddStars: (Int) -> Unit,
    onPlaySound: (String) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val isDarkTheme = isDarkLivingTheme(LocalAppAppearance.current.selectedLivingTheme)
    val btnStyle = AppAppearanceState.getActiveButtonOption()
    val buttonShape = RoundedCornerShape(btnStyle.cornerRadius)
    fun speak(text: String) {
        VoiceAudioManager.speakTurkishSmart(context, text)
    }

    DisposableEffect(Unit) {
        onDispose { VoiceAudioManager.stopAll() }
    }

    var isStarted by remember { mutableStateOf(false) }
    var signs by remember { mutableStateOf<List<KgmVerifiedSign>>(emptyList()) }
    var currentIndex by remember { mutableIntStateOf(0) }
    var stepMode by remember { mutableIntStateOf(0) } // 0: Şekil/Grup sorusu, 1: Levha Adı sorusu
    var groupVerified by remember { mutableStateOf(false) }
    var titleOptions by remember { mutableStateOf<List<KgmVerifiedSign>>(emptyList()) }
    var pickedKey by remember { mutableStateOf<String?>(null) }
    var streak by remember { mutableIntStateOf(0) }
    var sessionStars by remember { mutableIntStateOf(0) }
    var correctCount by remember { mutableIntStateOf(0) }
    var isFinished by remember { mutableStateOf(false) }
    var showFeedback by remember { mutableStateOf(false) }
    var lastOk by remember { mutableStateOf(false) }
    var lastStars by remember { mutableIntStateOf(0) }

    BackHandler {
        VoiceAudioManager.stopAll()
        if (showFeedback) {
            showFeedback = false
        } else if (isStarted && !isFinished) {
            isStarted = false
        } else {
            onBack()
        }
    }

    fun prepareSign(sign: KgmVerifiedSign) {
        stepMode = 0
        groupVerified = false
        pickedKey = null
        val distractors = KGM_VERIFIED_SIGNS.filter { it.id != sign.id }.shuffled().take(2)
        titleOptions = (distractors + sign).shuffled()
        speak("Bu trafik levhası hangi şekil ve renk grubuna girer?")
    }

    fun startGame() {
        onPlaySound("pop")
        val picked = KGM_VERIFIED_SIGNS.shuffled().take(10)
        signs = picked
        currentIndex = 0
        streak = 0
        sessionStars = 0
        correctCount = 0
        isFinished = false
        showFeedback = false
        isStarted = true
        if (picked.isNotEmpty()) prepareSign(picked[0])
    }

    if (!isStarted) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = {
                        VoiceAudioManager.stopAll()
                        onBack()
                    },
                    modifier = Modifier
                        .size(52.dp)
                        .background(Color.White, RoundedCornerShape(16.dp))
                        .testTag("kgm_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Geri",
                        tint = Color(0xFF0F172A)
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column {
                    Text(
                        text = "Levha Şekli & KGM Doğrulama",
                        fontSize = 21.sp,
                        fontWeight = FontWeight.Black,
                        color = if (isDarkTheme) Color.White else Color(0xFF1E293B)
                    )
                    Text(
                        text = "2. Sınıf Hayat Bilgisi: Üçgen, Yuvarlak & Kare Levhalar",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isDarkTheme) Color(0xFFCBD5E1) else Color(0xFF64748B)
                    )
                }
            }

            Card(
                shape = RoundedCornerShape(26.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFEF2F2)),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(2.dp, Color(0xFFFCA5A5), RoundedCornerShape(26.dp))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("⚠️ 🚫 ℹ️", fontSize = 40.sp)
                    Text(
                        text = "Levhaların Gizli Şifresini Çöz!",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Black,
                        color = Color(0xFF7F1D1D),
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "🔺 Üçgen = Tehlike Uyarı  •  ⭕ Kırmızı Yuvarlak = Yasaklama  •  🟦 Mavi Kare = Bilgi",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Black,
                        color = Color(0xFF991B1B),
                        textAlign = TextAlign.Center
                    )
                }
            }

            Button(
                onClick = { startGame() },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFDC2626)),
                shape = buttonShape,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 64.dp)
                    .testTag("kgm_start_button")
            ) {
                Text(
                    text = "🚦 KGM Atölyesini Başlat (10 Levha)",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Black,
                    color = Color.White,
                    textAlign = TextAlign.Center
                )
            }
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
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(2.dp, Color(0xFFFCA5A5), RoundedCornerShape(28.dp))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("🚦🏆", fontSize = 52.sp)
                    Text(
                        text = "KGM Trafik Uzmanı Oldun!",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Black,
                        color = Color(0xFF0F172A),
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "${signs.size} levhanın şeklini ve anlamını başarıyla doğruladın! ($correctCount tam isabet)",
                        fontSize = 14.sp,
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
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFDC2626)),
                        shape = buttonShape,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 56.dp)
                            .testTag("kgm_replay_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = null,
                            tint = Color.White
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "Tekrar Oyna",
                            fontWeight = FontWeight.Black,
                            color = Color.White
                        )
                    }
                    OutlinedButton(
                        onClick = {
                            VoiceAudioManager.stopAll()
                            onBack()
                        },
                        shape = buttonShape,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 50.dp)
                            .testTag("kgm_exit_button")
                    ) {
                        Text("Derslere Dön", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
        return
    }

    val sign = signs[currentIndex]
    val progress = (currentIndex + 1).toFloat() / signs.size.coerceAtLeast(1).toFloat()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White, RoundedCornerShape(18.dp))
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                IconButton(
                    onClick = {
                        VoiceAudioManager.stopAll()
                        isStarted = false
                    },
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("kgm_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Geri",
                        tint = Color(0xFF0F172A)
                    )
                }
                Text(
                    text = "Levha ${currentIndex + 1} / ${signs.size}  •  ⭐ $sessionStars",
                    fontWeight = FontWeight.Black,
                    fontSize = 14.sp,
                    color = Color(0xFF0F172A),
                    modifier = Modifier.weight(1f)
                )
                IconButton(
                    onClick = {
                        speak(
                            if (stepMode == 0) {
                                "Bu trafik levhası hangi şekil ve renk grubuna girer?"
                            } else {
                                "Bu levhanın adı nedir?"
                            }
                        )
                    },
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("kgm_speak_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                        contentDescription = "Soruyu sesli oku",
                        tint = Color(0xFFDC2626)
                    )
                }
            }
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp)),
                color = Color(0xFFDC2626),
                trackColor = Color(0xFFFEE2E2)
            )
        }

        // Levha Kartı
        Card(
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            modifier = Modifier
                .fillMaxWidth()
                .border(3.dp, Color(0xFFEF4444), RoundedCornerShape(28.dp))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = if (stepMode == 0) {
                        "ADIM 1: BU LEVHANIN ŞEKLİ NE ANLAMA GELİR?"
                    } else {
                        "ADIM 2: BU LEVHANIN ADI NEDİR?"
                    },
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Black,
                    color = if (stepMode == 0) Color(0xFFDC2626) else Color(0xFF1D4ED8),
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(12.dp))
                KgmVerifiedSignCanvas(
                    signId = sign.id,
                    modifier = Modifier.size(148.dp)
                )
                if (groupVerified) {
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "✅ ${sign.group.label}",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Black,
                        color = Color(0xFF059669),
                        textAlign = TextAlign.Center
                    )
                }
            }
        }

        if (stepMode == 0) {
            KgmGroup.entries.forEachIndexed { grpIdx, grp ->
                val isPicked = pickedKey == grp.name
                val isRight = grp == sign.group
                val bg by animateColorAsState(
                    targetValue = when {
                        isPicked && isRight -> Color(0xFF10B981)
                        isPicked && !isRight -> Color(0xFFF43F5E)
                        else -> Color(0xFF334155)
                    },
                    label = "grpOpt_$grpIdx"
                )
                Button(
                    onClick = {
                        if (pickedKey != null) return@Button
                        pickedKey = grp.name
                        if (isRight) {
                            onPlaySound("correct")
                            groupVerified = true
                            speak("Doğru! Şimdi levhanın adını seç.")
                            scope.launch {
                                delay(550)
                                pickedKey = null
                                stepMode = 1
                            }
                        } else {
                            onPlaySound("wrong")
                            speak("Şekline dikkat et: ${sign.group.label}")
                            scope.launch {
                                delay(650)
                                pickedKey = null
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = bg),
                    shape = buttonShape,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 60.dp)
                        .testTag("kgm_group_$grpIdx")
                ) {
                    Text(
                        text = grp.label,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Black,
                        color = Color.White,
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            titleOptions.forEachIndexed { optIdx, opt ->
                val isPicked = pickedKey == opt.id
                val isRight = opt.id == sign.id
                val bg by animateColorAsState(
                    targetValue = when {
                        isPicked && isRight -> Color(0xFF10B981)
                        isPicked && !isRight -> Color(0xFFF43F5E)
                        else -> Color(0xFF1D4ED8)
                    },
                    label = "titleOpt_$optIdx"
                )
                Button(
                    onClick = {
                        if (pickedKey != null || showFeedback) return@Button
                        pickedKey = opt.id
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
                            VoiceAudioManager.playHumanVoice(
                                context,
                                "kgm_${sign.id}",
                                "${sign.title}. ${sign.childRule}"
                            )
                        } else {
                            streak = 0
                            lastOk = false
                            lastStars = 0
                            onPlaySound("wrong")
                            VoiceAudioManager.playCelebrationVoice(context, false, "Doğrusu: ${sign.title}")
                        }
                        scope.launch {
                            delay(550)
                            showFeedback = true
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = bg),
                    shape = buttonShape,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 62.dp)
                        .testTag("kgm_title_$optIdx")
                ) {
                    Text(
                        text = opt.title,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Black,
                        color = Color.White,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }

    if (showFeedback) {
        FeedbackModal(
            isOpen = true,
            isCorrect = lastOk,
            wrongWord = "Yanlış Levha",
            correctWord = "${sign.title} (${sign.group.label})",
            tip = sign.childRule,
            earnedStars = lastStars,
            wrongLabel = "SEÇİMİN",
            correctLabel = "DOĞRU LEVHA",
            onContinue = {
                showFeedback = false
                if (currentIndex + 1 >= signs.size) {
                    isFinished = true
                    onPlaySound("win")
                } else {
                    currentIndex += 1
                    prepareSign(signs[currentIndex])
                }
            }
        )
    }
}
