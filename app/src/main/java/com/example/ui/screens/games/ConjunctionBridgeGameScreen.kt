package com.example.ui.screens.games

import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.offset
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
import androidx.compose.ui.draw.clipToBounds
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
import java.util.Locale

private data class BridgeQuestion(
    val leftPart: String,
    val rightPart: String,
    val correctBridge: String,
    val wrongBridges: List<String>,
    val fullSentence: String,
    val tip: String
)

private val BRIDGE_QUESTIONS = listOf(
    BridgeQuestion(
        "Okula geç kaldım",
        "sabah alarmı duymadım.",
        "çünkü",
        listOf("ve", "ama"),
        "Okula geç kaldım çünkü sabah alarmı duymadım.",
        "'Çünkü' kelimesi olayın nedenini açıklamak için iki cümleyi birbirine bağlar."
    ),
    BridgeQuestion(
        "Çok yağmur yağdı",
        "sokaklar göle döndü.",
        "bu yüzden",
        listOf("çünkü", "veya"),
        "Çok yağmur yağdı bu yüzden sokaklar göle döndü.",
        "Önce neden, sonra sonuç söylendiğinde 'bu yüzden' bağlacı kullanılır."
    ),
    BridgeQuestion(
        "Dişlerimi düzenli fırçaladım",
        "hiç çürümesinler.",
        "ki",
        listOf("ama", "çünkü"),
        "Dişlerimi düzenli fırçaladım ki hiç çürümesinler.",
        "Amaç bildiren cümleleri birbirine bağlarken 'ki' kullanabiliriz."
    ),
    BridgeQuestion(
        "Sağlıklı büyümek",
        "her sabah süt içerim.",
        "için",
        listOf("ama", "fakat"),
        "Sağlıklı büyümek için her sabah süt içerim.",
        "Bir hedef veya amaç belirtirken 'için' kelimesi köprü kurar."
    ),
    BridgeQuestion(
        "Dışarı çıkmak istedim",
        "kar yağmaya başladı.",
        "ama",
        listOf("çünkü", "bu yüzden"),
        "Dışarı çıkmak istedim ama kar yağmaya başladı.",
        "Düşüncenin yönü değiştiğinde 'ama' bağlacı kullanılır."
    ),
    BridgeQuestion(
        "Kırtasiyeden kırmızı kalem",
        "mavi silgi aldım.",
        "ve",
        listOf("çünkü", "bu yüzden"),
        "Kırtasiyeden kırmızı kalem ve mavi silgi aldım.",
        "Aynı görevdeki iki kelimeyi birbirine 've' bağlacı bağlar."
    ),
    BridgeQuestion(
        "Montumu yanıma almadım",
        "akşam çok üşüdüm.",
        "bu yüzden",
        listOf("çünkü", "ve"),
        "Montumu yanıma almadım bu yüzden akşam çok üşüdüm.",
        "Neden-sonuç ilişkisinde sonucu başlatırken 'bu yüzden' kullanılır."
    ),
    BridgeQuestion(
        "Kitabı bir solukta bitirdim",
        "macera çok heyecanlıydı.",
        "çünkü",
        listOf("bu yüzden", "ama"),
        "Kitabı bir solukta bitirdim çünkü macera çok heyecanlıydı.",
        "Sebebini açıklarken 'çünkü' bağlacı köprüyü tamamlar."
    ),
    BridgeQuestion(
        "Çiçekler susuz kalmıştı",
        "yaprakları solmuştu.",
        "bu yüzden",
        listOf("çünkü", "ama"),
        "Çiçekler susuz kalmıştı bu yüzden yaprakları solmuştu.",
        "Susuz kalması neden, solması sonuç olduğu için 'bu yüzden' kullanılır."
    ),
    BridgeQuestion(
        "Spor yapmayı çok seviyorum",
        "vücudum enerjik oluyor.",
        "çünkü",
        listOf("ama", "veya"),
        "Spor yapmayı çok seviyorum çünkü vücudum enerjik oluyor.",
        "Sevme nedenini açıklamak için 'çünkü' bağlacı kullanılır."
    )
)

@Composable
fun ConjunctionBridgeGameScreen(
    onAddStars: (Int) -> Unit,
    onPlaySound: (String) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val btnStyle = AppAppearanceState.getActiveButtonOption()
    val buttonShape = RoundedCornerShape(btnStyle.cornerRadius)
    val trLocale = remember { Locale.forLanguageTag("tr-TR") }

    DisposableEffect(Unit) {
        onDispose { VoiceAudioManager.stopAll() }
    }

    fun speak(text: String) {
        VoiceAudioManager.speakTurkishSmart(context, text)
    }

    var isStarted by remember { mutableStateOf(false) }
    var questions by remember { mutableStateOf<List<BridgeQuestion>>(emptyList()) }
    var currentIndex by remember { mutableIntStateOf(0) }
    var currentOptions by remember { mutableStateOf<List<String>>(emptyList()) }
    var pickedOption by remember { mutableStateOf<String?>(null) }
    var bridgeBuilt by remember { mutableStateOf(false) }
    var streak by remember { mutableIntStateOf(0) }
    var sessionStars by remember { mutableIntStateOf(0) }
    var correctCount by remember { mutableIntStateOf(0) }
    var isFinished by remember { mutableStateOf(false) }
    var showFeedback by remember { mutableStateOf(false) }
    var lastOk by remember { mutableStateOf(false) }
    var lastStars by remember { mutableIntStateOf(0) }

    BackHandler {
        if (showFeedback) {
            showFeedback = false
        } else if (isStarted && !isFinished) {
            isStarted = false
        } else {
            onBack()
        }
    }

    val worldTheme = when {
        correctCount >= 8 -> "🚀 Uzay Yörünge Parkuru"
        correctCount >= 5 -> "☁️ Gökkuşağı Bulut Parkuru"
        correctCount >= 2 -> "🏞️ Mavi Şelale Parkuru"
        else -> "🌲 Zümrüt Orman Parkuru"
    }

    val runnerX by animateFloatAsState(
        targetValue = if (bridgeBuilt) 180f else 0f,
        animationSpec = tween(durationMillis = 700, easing = FastOutSlowInEasing),
        label = "runner"
    )

    fun startGame() {
        onPlaySound("pop")
        val q = BRIDGE_QUESTIONS.shuffled()
        questions = q
        currentIndex = 0
        currentOptions = (q[0].wrongBridges + q[0].correctBridge).shuffled()
        pickedOption = null
        bridgeBuilt = false
        streak = 0
        sessionStars = 0
        correctCount = 0
        isFinished = false
        showFeedback = false
        isStarted = true
        speak("${q[0].leftPart} ... ${q[0].rightPart}")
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
                    onClick = onBack,
                    modifier = Modifier
                        .size(52.dp)
                        .background(Color.White, RoundedCornerShape(16.dp))
                        .testTag("bridge_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Geri",
                        tint = Color(0xFF0F172A)
                    )
                }
                Spacer(Modifier.width(12.dp))
                val isDarkTheme = LocalAppDesignPalette.current.isDarkTheme
                Column {
                    Text(
                        text = "Bağlaç Köprüsü",
                        fontSize = 23.sp,
                        fontWeight = FontWeight.Black,
                        color = if (isDarkTheme) Color.White else Color(0xFF1E293B)
                    )
                    Text(
                        text = "2. Sınıf Türkçe: Cümle Kurma & Bağlaçlar",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isDarkTheme) Color(0xFFCBD5E1) else Color(0xFF64748B)
                    )
                }
            }

            Card(
                shape = RoundedCornerShape(26.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFECFEFF)),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(2.dp, Color(0xFF22D3EE), RoundedCornerShape(26.dp))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("🏃🌉✨", fontSize = 44.sp)
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "Köprüyü Kur, Karşıya Geç!",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Black,
                        color = Color(0xFF155E75),
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "İki yarım cümle arasındaki boşluğa doğru bağlaç taşını yerleştir (çünkü, bu yüzden, için, ama, ve) ve kahramanını karşıya geçir!",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF164E63),
                        textAlign = TextAlign.Center
                    )
                }
            }

            Button(
                onClick = { startGame() },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0891B2)),
                shape = buttonShape,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 64.dp)
                    .testTag("bridge_start_button")
            ) {
                Text(
                    text = "🌉 Köprü Macerasına Başla (10 Soru)",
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
                    .border(2.dp, Color(0xFF22D3EE), RoundedCornerShape(28.dp))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("🌉🏆", fontSize = 52.sp)
                    Text(
                        text = "Köprü Ustası Oldun!",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Black,
                        color = Color(0xFF0F172A),
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "Ulaştığın Evren: $worldTheme",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Black,
                        color = Color(0xFF0E7490),
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "${questions.size} köprüden $correctCount tanesini sağlam kurdun!",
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
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0891B2)),
                        shape = buttonShape,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 56.dp)
                            .testTag("bridge_replay_button")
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
                        onClick = onBack,
                        shape = buttonShape,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 50.dp)
                            .testTag("bridge_exit_button")
                    ) {
                        Text("Derslere Dön", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
        return
    }

    val currentQ = questions[currentIndex]
    val progress = (currentIndex + 1).toFloat() / questions.size.coerceAtLeast(1).toFloat()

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
                    onClick = { isStarted = false },
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("bridge_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Geri",
                        tint = Color(0xFF0F172A)
                    )
                }
                Text(
                    text = "Köprü ${currentIndex + 1} / ${questions.size}  •  ⭐ $sessionStars",
                    fontWeight = FontWeight.Black,
                    fontSize = 14.sp,
                    color = Color(0xFF0F172A),
                    modifier = Modifier.weight(1f)
                )
                IconButton(
                    onClick = { speak("${currentQ.leftPart} ... ${currentQ.rightPart}") },
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("bridge_speak_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                        contentDescription = "Cümleyi sesli oku",
                        tint = Color(0xFF0891B2)
                    )
                }
            }
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp)),
                color = Color(0xFF0891B2),
                trackColor = Color(0xFFCFFAFE)
            )
        }

        // Parkur ve Hareketli Karakter Alanı
        Card(
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF164E63)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp)
            ) {
                Text(
                    text = worldTheme,
                    color = Color(0xFF67E8F9),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Black
                )
                Spacer(Modifier.height(6.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clipToBounds(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Box(modifier = Modifier.offset(x = runnerX.dp)) {
                        Text("🏃", fontSize = 26.sp)
                    }
                    Text(
                        text = if (bridgeBuilt) "🟩🟩🟩🟩🟩" else "🟫  [ ? ]  🟫",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Black,
                        color = Color.White
                    )
                    Text("🏁", fontSize = 24.sp)
                }
            }
        }

        // İki Yarım Cümle Kartı
        Card(
            shape = RoundedCornerShape(26.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            modifier = Modifier
                .fillMaxWidth()
                .border(3.dp, Color(0xFF06B6D4), RoundedCornerShape(26.dp))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = currentQ.leftPart,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Black,
                    color = Color(0xFF0F172A),
                    textAlign = TextAlign.Center
                )
                Box(
                    modifier = Modifier
                        .background(
                            color = if (bridgeBuilt) Color(0xFFD1FAE5) else Color(0xFFCFFAFE),
                            shape = RoundedCornerShape(12.dp)
                        )
                        .border(2.dp, Color(0xFF0891B2), RoundedCornerShape(12.dp))
                        .padding(horizontal = 20.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = if (bridgeBuilt) {
                            currentQ.correctBridge.uppercase(trLocale)
                        } else {
                            "[  ?  ]"
                        },
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Black,
                        color = Color(0xFF0E7490)
                    )
                }
                Text(
                    text = currentQ.rightPart,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Black,
                    color = Color(0xFF0F172A),
                    textAlign = TextAlign.Center
                )
            }
        }

        // Bağlaç Taşları
        currentOptions.forEachIndexed { optIdx, opt ->
            val isPicked = pickedOption == opt
            val isRight = opt == currentQ.correctBridge
            val bg by animateColorAsState(
                targetValue = when {
                    isPicked && isRight -> Color(0xFF10B981)
                    isPicked && !isRight -> Color(0xFFF43F5E)
                    else -> Color(0xFF0891B2)
                },
                label = "brgOpt_$optIdx"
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
                        bridgeBuilt = true
                        onPlaySound("correct")
                        onAddStars(earned)
                        speak(currentQ.fullSentence)
                    } else {
                        streak = 0
                        lastOk = false
                        lastStars = 0
                        onPlaySound("wrong")
                        VoiceAudioManager.playCelebrationVoice(context, false, "Doğru bağlaç: ${currentQ.correctBridge}")
                    }
                    scope.launch {
                        delay(750)
                        showFeedback = true
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = bg),
                shape = buttonShape,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 62.dp)
                    .testTag("bridge_option_$optIdx")
            ) {
                Text(
                    text = "🪨 $opt",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Black,
                    color = Color.White,
                    textAlign = TextAlign.Center
                )
            }
        }
    }

    if (showFeedback) {
        FeedbackModal(
            isOpen = true,
            isCorrect = lastOk,
            wrongWord = pickedOption ?: "",
            correctWord = currentQ.fullSentence,
            tip = currentQ.tip,
            earnedStars = lastStars,
            wrongLabel = "SEÇİMİN",
            correctLabel = "DOĞRU CÜMLE",
            onContinue = {
                showFeedback = false
                if (currentIndex + 1 >= questions.size) {
                    isFinished = true
                    onPlaySound("win")
                } else {
                    currentIndex += 1
                    pickedOption = null
                    bridgeBuilt = false
                    currentOptions = (
                        questions[currentIndex].wrongBridges +
                            questions[currentIndex].correctBridge
                        ).shuffled()
                    speak("${questions[currentIndex].leftPart} ... ${questions[currentIndex].rightPart}")
                }
            }
        )
    }
}
