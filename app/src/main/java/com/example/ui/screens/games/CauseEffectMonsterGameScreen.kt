package com.example.ui.screens.games

import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.heightIn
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
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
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

private data class CauseEffectQuestion(
    val cause: String,
    val correctEffect: String,
    val wrongEffects: List<String>,
    val tip: String
)

private val CAUSE_EFFECT_POOL = listOf(
    CauseEffectQuestion(
        "Çok yağmur yağdığı için...",
        "...şemsiyemi açtım.",
        listOf("...güneş gözlüğü taktım.", "...kardan adam yaptım."),
        "Yağmur yağması NEDEN, şemsiye açmak SONUÇTUR."
    ),
    CauseEffectQuestion(
        "Dişlerimi düzenli fırçaladığım için...",
        "...dişlerim hiç çürümedi.",
        listOf("...dişlerim ağrıdı.", "...uykum kaçtı."),
        "Diş fırçalamak NEDEN, sağlıklı dişlere sahip olmak SONUÇTUR."
    ),
    CauseEffectQuestion(
        "Akşam erken uyuduğum için...",
        "...sabah dinç ve mutlu uyandım.",
        listOf("...okula geç kaldım.", "...çok uykum geldi."),
        "Erken uyumak NEDEN, sabah dinç uyanmak SONUÇTUR."
    ),
    CauseEffectQuestion(
        "Çiçekleri düzenli suladığımız için...",
        "...rengârenk açtılar.",
        listOf("...yaprakları kurudu.", "...kar yağmaya başladı."),
        "Sulamak NEDEN, çiçeklerin açması SONUÇTUR."
    ),
    CauseEffectQuestion(
        "Montumu giymeden dışarı çıktığım için...",
        "...üşütüp hapşırdım.",
        listOf("...çok terledim.", "...denize girdim."),
        "Kalın giyinmemek NEDEN, üşütmek SONUÇTUR."
    ),
    CauseEffectQuestion(
        "Derslerime dikkatli çalıştığım için...",
        "...sınavdan çok iyi not aldım.",
        listOf("...kalemimi evde unuttum.", "...oyuncağım kırıldı."),
        "Çalışmak NEDEN, başarılı olmak SONUÇTUR."
    ),
    CauseEffectQuestion(
        "Kırmızı ışık yandığı için...",
        "...bütün arabalar durdu.",
        listOf("...arabalar hızla geçti.", "...yayalar koşmaya başladı."),
        "Kırmızı ışık yanması NEDEN, araçların durması SONUÇTUR."
    ),
    CauseEffectQuestion(
        "Süt ve yumurta yediğim için...",
        "...kemiklerim güçlendi.",
        listOf("...karnım çok acıktı.", "...oyun oynamayı bıraktım."),
        "Sağlıklı beslenmek NEDEN, güçlenmek SONUÇTUR."
    ),
    CauseEffectQuestion(
        "Yere muz kabuğu atıldığı için...",
        "...yürüyen çocuğun ayağı kaydı.",
        listOf("...sokak tertemiz oldu.", "...kuşlar şarkı söyledi."),
        "Çöp atmak NEDEN, kayıp düşme tehlikesi SONUÇTUR."
    ),
    CauseEffectQuestion(
        "Kitap okumayı çok sevdiğim için...",
        "...hayal dünyam gelişti.",
        listOf("...kelimeleri unuttum.", "...hiç masal öğrenemedim."),
        "Kitap okumak NEDEN, hayal gücünün gelişmesi SONUÇTUR."
    )
)

@Composable
fun CauseEffectMonsterGameScreen(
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
    var questions by remember { mutableStateOf<List<CauseEffectQuestion>>(emptyList()) }
    var currentIndex by remember { mutableIntStateOf(0) }
    var currentOptions by remember { mutableStateOf<List<String>>(emptyList()) }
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

    // Karakter Evrim Aşaması (0: Benekli Yumurta, 1: Yavru Dost, 2: Kanatlı Ejderha, 3: Altın Taçlı Efsane)
    val evolutionStage = when {
        correctCount >= 8 -> 3
        correctCount >= 5 -> 2
        correctCount >= 2 -> 1
        else -> 0
    }
    val stageTitle = when (evolutionStage) {
        0 -> "Aşama 1: Benekli Yumurta 🥚"
        1 -> "Aşama 2: Sevimli Yavru Dost 🐣"
        2 -> "Aşama 3: Kanatlı Bulut Ejderhası 🐉"
        else -> "Aşama 4: Taçlı Efsane Dost 👑"
    }

    val infiniteTransition = rememberInfiniteTransition(label = "petBounce")
    val bounceScale by infiniteTransition.animateFloat(
        initialValue = 0.96f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(
            tween(900, easing = FastOutSlowInEasing),
            RepeatMode.Reverse
        ),
        label = "scale"
    )

    fun startGame() {
        onPlaySound("pop")
        val q = CAUSE_EFFECT_POOL.shuffled()
        questions = q
        currentIndex = 0
        currentOptions = (q[0].wrongEffects + q[0].correctEffect).shuffled()
        pickedOption = null
        streak = 0
        sessionStars = 0
        correctCount = 0
        isFinished = false
        showFeedback = false
        isStarted = true
        speak(q[0].cause)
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
                            .testTag("ce_back_button")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Geri", tint = Color(0xFF0F172A))
                    }
                    Spacer(Modifier.width(12.dp))
                    val isDarkTheme = LocalAppDesignPalette.current.isDarkTheme
                    Column {
                        Text(
                            text = "Sebep-Sonuç Canavarları",
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Black,
                            color = if (isDarkTheme) Color.White else Color(0xFF1E293B)
                        )
                        Text(
                            text = "2. Sınıf Türkçe: Neden-Sonuç Evrimi",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isDarkTheme) Color(0xFFCBD5E1) else Color(0xFF64748B)
                        )
                    }
                }

                Card(
                    shape = RoundedCornerShape(26.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFF3E8FF)),
                    border = BorderStroke(2.dp, Color(0xFFD8B4FE))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("🥚➡️🐣➡️🐉➡️👑", fontSize = 36.sp)
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            MonsterEvolutionCanvas(stage = 0, modifier = Modifier.size(48.dp))
                            MonsterEvolutionCanvas(stage = 1, modifier = Modifier.size(52.dp))
                            MonsterEvolutionCanvas(stage = 2, modifier = Modifier.size(56.dp))
                            MonsterEvolutionCanvas(stage = 3, modifier = Modifier.size(60.dp))
                        }
                        Text(
                            text = "Dostunu Besle ve Evrimleştir!",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Black,
                            color = Color(0xFF581C87),
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "Üstteki NEDEN cümlesine uygun SONUÇ balonunu patlat! Her doğru cevapta minik yumurtan kanatlı bir dosta dönüşsün.",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF6B21A8),
                            textAlign = TextAlign.Center
                        )
                    }
                }

                Button(
                    onClick = { startGame() },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF9333EA)),
                    shape = buttonShape,
                    border = buttonBorder,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(68.dp)
                        .testTag("ce_start_button")
                ) {
                    Text(
                        text = "🥚 Yumurtayı Çatlat (10 Soru)",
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
                    border = BorderStroke(3.dp, Color(0xFFD8B4FE))
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        MonsterEvolutionCanvas(
                            stage = evolutionStage,
                            modifier = Modifier
                                .size(110.dp)
                                .scale(bounceScale)
                        )
                        Text(
                            text = "Harika Evrim Tamamlandı!",
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Black,
                            color = Color(0xFF1E293B),
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "Dostun '$stageTitle' seviyesine ulaştı! (${questions.size} soruda $correctCount doğru)",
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
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF9333EA)),
                            shape = buttonShape,
                            border = buttonBorder,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(56.dp)
                                .testTag("ce_replay_button")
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
                                .testTag("ce_finish_back_button")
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
            verticalArrangement = Arrangement.spacedBy(12.dp)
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
                    onClick = { speak(currentQ.cause) },
                    modifier = Modifier.testTag("ce_speak_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                        contentDescription = "Cümleyi Dinle",
                        tint = Color(0xFF9333EA)
                    )
                }
            }

            // Evrimleşen Tamagotchi Karakter Sahnesi
            Card(
                shape = RoundedCornerShape(26.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFAF5FF)),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(2.dp, Color(0xFFD8B4FE), RoundedCornerShape(26.dp))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = stageTitle,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Black,
                        color = Color(0xFF7E22CE)
                    )
                    Spacer(Modifier.height(6.dp))
                    MonsterEvolutionCanvas(
                        stage = evolutionStage,
                        modifier = Modifier
                            .size(112.dp)
                            .scale(bounceScale)
                    )
                    Spacer(Modifier.height(6.dp))
                    LinearProgressIndicator(
                        progress = { (correctCount / 8f).coerceIn(0.08f, 1f) },
                        modifier = Modifier
                            .fillMaxWidth(0.75f)
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        color = Color(0xFF9333EA),
                        trackColor = Color(0xFFE9D5FF)
                    )
                }
            }

            // Neden (Sebep) Kartı
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(3.dp, Color(0xFF9333EA), RoundedCornerShape(24.dp))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "NEDEN (SEBEP) CÜMLESİ:",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Black,
                        color = Color(0xFF9333EA)
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = currentQ.cause,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Black,
                        color = Color(0xFF0F172A),
                        textAlign = TextAlign.Center
                    )
                }
            }

            // Sonuç Balonları
            val balloonColors = listOf(Color(0xFFEC4899), Color(0xFF8B5CF6), Color(0xFF06B6D4))
            currentOptions.forEachIndexed { idx, opt ->
                val isPicked = pickedOption == opt
                val isRight = opt == currentQ.correctEffect
                val bg by animateColorAsState(
                    targetValue = when {
                        isPicked && isRight -> Color(0xFF10B981)
                        isPicked && !isRight -> Color(0xFFF43F5E)
                        pickedOption != null && isRight -> Color(0xFF10B981)
                        else -> balloonColors[idx % balloonColors.size]
                    },
                    label = "ce_bal_$idx"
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
                            speak("${currentQ.cause} ${currentQ.correctEffect}")
                        } else {
                            streak = 0
                            lastOk = false
                            lastStars = 0
                            onPlaySound("wrong")
                            VoiceAudioManager.playCelebrationVoice(context, false, "Doğrusu: ${currentQ.correctEffect}")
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
                        .heightIn(min = 64.dp)
                        .testTag("ce_option_$idx")
                ) {
                    Text(
                        text = "🎈 $opt",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Black,
                        color = Color.White,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(vertical = 4.dp)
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
            correctWord = "${currentQ.cause} ${currentQ.correctEffect}",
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
                    currentOptions = (questions[currentIndex].wrongEffects + questions[currentIndex].correctEffect).shuffled()
                    speak(questions[currentIndex].cause)
                }
            }
        )
    }
}

@Composable
private fun MonsterEvolutionCanvas(stage: Int, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val r = size.minDimension * 0.34f

        if (stage == 0) {
            // Benekli Yumurta
            drawOval(
                color = Color(0xFFFEF3C7),
                topLeft = Offset(cx - r * 0.78f, cy - r * 1.02f),
                size = Size(r * 1.56f, r * 2.04f)
            )
            drawOval(
                color = Color(0xFFF59E0B),
                topLeft = Offset(cx - r * 0.78f, cy - r * 1.02f),
                size = Size(r * 1.56f, r * 2.04f),
                style = Stroke(width = (r * 0.12f).coerceAtLeast(3f))
            )
            drawCircle(Color(0xFFA855F7), radius = r * 0.17f, center = Offset(cx - r * 0.25f, cy - r * 0.22f))
            drawCircle(Color(0xFFEC4899), radius = r * 0.15f, center = Offset(cx + r * 0.28f, cy + r * 0.16f))
            drawCircle(Color(0xFF3B82F6), radius = r * 0.13f, center = Offset(cx - r * 0.10f, cy + r * 0.48f))
        } else {
            // Kanatlar (Aşama 2 ve 3)
            if (stage >= 2) {
                val leftWing = Path().apply {
                    moveTo(cx - r * 0.55f, cy)
                    lineTo(cx - r * 1.38f, cy - r * 0.65f)
                    lineTo(cx - r * 0.92f, cy + r * 0.38f)
                    close()
                }
                val rightWing = Path().apply {
                    moveTo(cx + r * 0.55f, cy)
                    lineTo(cx + r * 1.38f, cy - r * 0.65f)
                    lineTo(cx + r * 0.92f, cy + r * 0.38f)
                    close()
                }
                drawPath(leftWing, Color(0xFFF472B6))
                drawPath(rightWing, Color(0xFFF472B6))
                drawPath(leftWing, Color(0xFFBE185D), style = Stroke(width = 3f, join = StrokeJoin.Round))
                drawPath(rightWing, Color(0xFFBE185D), style = Stroke(width = 3f, join = StrokeJoin.Round))
            }

            // Gövde
            val bodyColor = when (stage) {
                1 -> Color(0xFF34D399)
                2 -> Color(0xFF818CF8)
                else -> Color(0xFFF59E0B)
            }
            drawCircle(bodyColor, radius = r, center = Offset(cx, cy + r * 0.12f))
            // Soft belly highlight
            drawOval(
                color = Color.White.copy(alpha = 0.25f),
                topLeft = Offset(cx - r * 0.55f, cy + r * 0.28f),
                size = Size(r * 1.1f, r * 0.72f)
            )
            // Gözler
            drawCircle(Color.White, radius = r * 0.24f, center = Offset(cx - r * 0.32f, cy - r * 0.06f))
            drawCircle(Color.White, radius = r * 0.24f, center = Offset(cx + r * 0.32f, cy - r * 0.06f))
            drawCircle(Color(0xFF0F172A), radius = r * 0.11f, center = Offset(cx - r * 0.30f, cy - r * 0.06f))
            drawCircle(Color(0xFF0F172A), radius = r * 0.11f, center = Offset(cx + r * 0.34f, cy - r * 0.06f))
            drawCircle(Color.White, radius = r * 0.04f, center = Offset(cx - r * 0.26f, cy - r * 0.10f))
            drawCircle(Color.White, radius = r * 0.04f, center = Offset(cx + r * 0.38f, cy - r * 0.10f))
            // Rosy cheeks
            drawCircle(Color(0xFFF472B6).copy(alpha = 0.45f), radius = r * 0.13f, center = Offset(cx - r * 0.52f, cy + r * 0.22f))
            drawCircle(Color(0xFFF472B6).copy(alpha = 0.45f), radius = r * 0.13f, center = Offset(cx + r * 0.52f, cy + r * 0.22f))
            // Gülümseme (Stroke style for crisp smile arc)
            drawArc(
                color = Color(0xFF0F172A),
                startAngle = 15f,
                sweepAngle = 150f,
                useCenter = false,
                topLeft = Offset(cx - r * 0.28f, cy + r * 0.10f),
                size = Size(r * 0.56f, r * 0.34f),
                style = Stroke(width = (r * 0.11f).coerceAtLeast(3f), cap = StrokeCap.Round)
            )
            // Altın Taç (Aşama 3)
            if (stage >= 3) {
                val crown = Path().apply {
                    moveTo(cx - r * 0.48f, cy - r * 0.78f)
                    lineTo(cx - r * 0.34f, cy - r * 1.28f)
                    lineTo(cx, cy - r * 0.94f)
                    lineTo(cx + r * 0.34f, cy - r * 1.28f)
                    lineTo(cx + r * 0.48f, cy - r * 0.78f)
                    close()
                }
                drawPath(crown, Color(0xFFFACC15))
                drawPath(crown, Color(0xFFB45309), style = Stroke(width = 3f, join = StrokeJoin.Round))
            }
        }
    }
}
