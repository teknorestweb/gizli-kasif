package com.example.ui.screens.games

import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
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
import com.example.ui.screens.LocalAppDesignPalette
import com.example.ui.screens.VoiceAudioManager
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private data class CrossingScenario(
    val emoji: String,
    val zoneTitle: String,
    val scenario: String,
    val correctAction: String,
    val wrongActions: List<String>,
    val tip: String
)

private val SAFE_CROSSING_SCENARIOS = listOf(
    CrossingScenario(
        "👀🛣️",
        "KARŞIDAN KARŞIYA GEÇİŞ",
        "Trafik ışığı bulunmayan bir yaya geçidinden karşıya geçmeden önce hangi sırayla yola bakmalıyız?",
        "Önce sola, sonra sağa, tekrar sola bakarız",
        listOf("Sadece önümüze bakıp hızlıca koşarız", "Önce yukarı, sonra yere bakarız"),
        "Ülkemizde trafik sağdan aktığı için önce sola, sonra sağa ve emin olmak için tekrar sola bakarız."
    ),
    CrossingScenario(
        "🌉🚶",
        "ÜST VE ALT GEÇİTLER",
        "Okulumuzun önünde çok hızlı arabaların geçtiği geniş bir cadde ve bir yaya üst geçidi var. Nereden geçmeliyiz?",
        "Yaya üst geçidini kullanarak karşıya geçmeliyiz",
        listOf("Arabaların arasından koşarak geçmeliyiz", "Park etmiş kamyonların arkasından geçmeliyiz"),
        "Alt ve üst geçitler yayaların araçlarla karşılaşmadan güvenle geçmesi için yapılmıştır."
    ),
    CrossingScenario(
        "🚦🟢",
        "YAYA TRAFİK LAMBASI",
        "Yaya geçidinde beklerken yayalar için YEŞİL ışık yandı. Ne yapmalıyız?",
        "Yolu kontrol edip hızlı ve dikkatli adımlarla geçeriz",
        listOf("Işık yeşil olduğu için hiç sağa sola bakmadan koşarız", "Kırmızı ışık yanana kadar kaldırımda bekleriz"),
        "Yeşil ışık yansa bile araçların durduğundan emin olup dikkatlice karşıya geçmeliyiz."
    ),
    CrossingScenario(
        "🚌🎒",
        "OKUL SERVİSİ GÜVENLİĞİ",
        "Okul servisinden indikten sonra yolun karşı tarafına geçmemiz gerekiyor. Ne zaman geçmeliyiz?",
        "Servis uzaklaştıktan sonra yolu kontrol edip geçeriz",
        listOf("Hemen servisin önünden koşarak geçmeliyiz", "Servisin arkasından gizlice geçmeliyiz"),
        "Servisin önü ve arkası diğer sürücülerin bizi görmesini engeller; servis gittikten sonra geçmeliyiz."
    ),
    CrossingScenario(
        "🚶‍♂️🛤️",
        "KALDIRIM KURALI",
        "Yaya kaldırımında yürürken hangi taraftan yürümek en güvenlidir?",
        "Yola uzak olan iç taraftan düzenli yürürüz",
        listOf("Yolun kenarındaki bordür taşının üzerinde yürürüz", "Arkadaşlarımızla itişerek yola doğru yürürüz"),
        "Kaldırımın yoldan uzak iç kısmından yürümek olası tehlikelerden korur."
    ),
    CrossingScenario(
        "🌙🧥",
        "GECE VE YAĞMURLU HAVA",
        "Akşam karanlığında veya yağmurlu havada dışarıda yürürken sürücülerin bizi fark etmesi için ne yapmalıyız?",
        "Açık renkli veya ışığı yansıtan kıyafetler giymeliyiz",
        listOf("Tamamen koyu siyah kıyafetler giymeliyiz", "Şemsiyeyi yüzümüzün önüne kapatıp yolu görmeden yürümeliyiz"),
        "Açık renkli ve reflektörlü kıyafetler karanlıkta sürücülerin bizi uzaktan görmesini sağlar."
    ),
    CrossingScenario(
        "⚽🚫",
        "GÜVENLİ OYUN ALANI",
        "Mahallede top oynarken topumuz aniden yola kaçtı. Ne yapmalıyız?",
        "Yola fırlamayız, bir büyükten yardım isteriz",
        listOf("Top ezilmesin diye hemen yola koşarız", "Gelen arabalara el sallayıp durdurmaya çalışırız"),
        "Hiçbir oyuncak canımızdan önemli değildir; yola kaçan topun peşinden asla koşmayız."
    ),
    CrossingScenario(
        "🚗👶",
        "ARAÇ İÇİ GÜVENLİK",
        "Ailemizle otomobile bindiğimizde güvenli yolculuk için nereye oturmalıyız?",
        "Arka koltukta çocuk koltuğuna oturup kemerimizi takarız",
        listOf("Ön koltukta camdan dışarı sarkarak otururuz", "Kemer takmadan koltukların arasında ayakta dururuz"),
        "10 yaşından küçük çocuklar arka koltukta ve çocuk güvenlik koltuğunda kemer takarak yolculuk yapmalıdır."
    )
)

@Composable
fun SafeCrossingSimulatorGameScreen(
    onAddStars: (Int) -> Unit,
    onPlaySound: (String) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val appearance = LocalAppAppearance.current
    val btnStyle = AppAppearanceState.getActiveButtonOption(appearance.selectedButtonStyle)
    val buttonShape = RoundedCornerShape(btnStyle.cornerRadius.coerceIn(14.dp, 26.dp))

    var isStarted by remember { mutableStateOf(false) }
    var scenarios by remember { mutableStateOf<List<CrossingScenario>>(emptyList()) }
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

    val crossingProgress by animateFloatAsState(
        targetValue = (correctCount / 8f).coerceIn(0.08f, 1f),
        label = "crossProg"
    )

    DisposableEffect(Unit) {
        onDispose {
            VoiceAudioManager.stopAll()
        }
    }

    BackHandler {
        if (showFeedback) {
            showFeedback = false
        } else if (isStarted && !isFinished) {
            VoiceAudioManager.stopAll()
            isStarted = false
        } else {
            VoiceAudioManager.stopAll()
            onBack()
        }
    }

    fun startGame() {
        onPlaySound("pop")
        val q = SAFE_CROSSING_SCENARIOS.shuffled()
        scenarios = q
        currentIndex = 0
        currentOptions = if (q.isNotEmpty()) {
            (q[0].wrongActions + q[0].correctAction).shuffled()
        } else {
            emptyList()
        }
        pickedOption = null
        streak = 0
        sessionStars = 0
        correctCount = 0
        isFinished = false
        showFeedback = false
        isStarted = true
        if (q.isNotEmpty()) {
            VoiceAudioManager.speakTurkishSmart(context, q[0].scenario)
        }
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
                        .testTag("crossing_back_button")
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
                        text = "Güvenli Yolculuk Simülatörü",
                        fontSize = 21.sp,
                        fontWeight = FontWeight.Black,
                        color = if (isDarkTheme) Color.White else Color(0xFF1E293B)
                    )
                    Text(
                        text = "2. Sınıf Trafik Akademisi: Karşıdan Karşıya Geçiş",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isDarkTheme) Color(0xFFCBD5E1) else Color(0xFF64748B)
                    )
                }
            }

            Card(
                shape = RoundedCornerShape(26.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFDCFCE7)),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(2.5.dp, Color(0xFF4ADE80), RoundedCornerShape(26.dp))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("🚸🚦🌉🚌", fontSize = 42.sp)
                    Text(
                        text = "Güvenle Karşıya Geç, Rozeti Kap!",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Black,
                        color = Color(0xFF14532D),
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "Yaya geçidi, alt-üst geçit, okul servisi ve kaldırım kurallarına doğru karar vererek güvenli yolculuğu tamamla!",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF166534),
                        textAlign = TextAlign.Center
                    )
                }
            }

            Button(
                onClick = { startGame() },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF16A34A)),
                shape = buttonShape,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 68.dp)
                    .testTag("crossing_start_button")
            ) {
                Text(
                    text = "🚸 Yolculuğu Başlat (8 Görev)",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Black,
                    color = Color.White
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
                    .border(2.5.dp, Color(0xFF22C55E), RoundedCornerShape(28.dp))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("🚸🏆", fontSize = 52.sp)
                    Text(
                        text = "Trafik Güvenliği Şampiyonu!",
                        fontSize = 23.sp,
                        fontWeight = FontWeight.Black,
                        color = Color(0xFF0F172A),
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "${scenarios.size} senaryodan $correctCount tanesinde güvenli yolu seçtin!",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF334155),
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
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF16A34A)),
                        shape = buttonShape,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 56.dp)
                            .testTag("crossing_replay_button")
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = null, tint = Color.White)
                        Spacer(Modifier.width(8.dp))
                        Text("Tekrar Oyna", fontWeight = FontWeight.Black, color = Color.White)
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
                            .testTag("crossing_finish_back_button")
                    ) {
                        Text("Derslere Dön", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
        return
    }

    val item = scenarios[currentIndex]

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White, RoundedCornerShape(18.dp))
                .padding(horizontal = 8.dp, vertical = 6.dp)
        ) {
            IconButton(
                onClick = {
                    VoiceAudioManager.stopAll()
                    isStarted = false
                },
                modifier = Modifier.testTag("crossing_play_back_button")
            ) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Geri", tint = Color(0xFF0F172A))
            }
            Text(
                text = "Adım ${currentIndex + 1} / ${scenarios.size}  •  ⭐ $sessionStars",
                fontWeight = FontWeight.Black,
                fontSize = 14.sp,
                color = Color(0xFF0F172A),
                modifier = Modifier.weight(1f)
            )
            IconButton(
                onClick = {
                    onPlaySound("pop")
                    VoiceAudioManager.speakTurkishSmart(context, item.scenario)
                },
                modifier = Modifier.testTag("crossing_speak_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                    contentDescription = "Senaryoyu Sesli Oku",
                    tint = Color(0xFF16A34A)
                )
            }
        }

        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF14532D)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "🚶 Kaldırım",
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "🚸 %${(crossingProgress * 100).toInt()} Güvenli Geçiş",
                        color = Color(0xFFFDE047),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Black
                    )
                    Text(
                        text = "🏫 Okul",
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(Modifier.height(6.dp))
                LinearProgressIndicator(
                    progress = { crossingProgress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .clip(RoundedCornerShape(5.dp)),
                    color = Color(0xFF22C55E),
                    trackColor = Color(0xFF166534)
                )
            }
        }

        Card(
            shape = RoundedCornerShape(26.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            modifier = Modifier
                .fillMaxWidth()
                .border(3.dp, Color(0xFF22C55E), RoundedCornerShape(26.dp))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "${item.emoji}  ${item.zoneTitle}",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Black,
                    color = Color(0xFF15803D)
                )
                Text(
                    text = item.scenario,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF0F172A),
                    textAlign = TextAlign.Center,
                    lineHeight = 24.sp
                )
            }
        }

        currentOptions.forEachIndexed { optIdx, opt ->
            val isPicked = pickedOption == opt
            val isRight = opt == item.correctAction
            val bg by animateColorAsState(
                targetValue = when {
                    isPicked && isRight -> Color(0xFF10B981)
                    isPicked && !isRight -> Color(0xFFF43F5E)
                    else -> Color(0xFF16A34A)
                },
                label = "crsOpt_$optIdx"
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
                        VoiceAudioManager.playCelebrationVoice(context, true, item.tip)
                    } else {
                        streak = 0
                        lastOk = false
                        lastStars = 0
                        onPlaySound("wrong")
                        VoiceAudioManager.playCelebrationVoice(context, false, item.tip)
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
                    .heightIn(min = 64.dp)
                    .testTag("crossing_option_$optIdx")
            ) {
                Text(
                    text = opt,
                    fontSize = 16.sp,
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
            correctWord = item.correctAction,
            tip = item.tip,
            earnedStars = lastStars,
            wrongLabel = "SEÇİMİN",
            correctLabel = "DOĞRU DAVRANIŞ",
            onContinue = {
                showFeedback = false
                if (currentIndex + 1 >= scenarios.size) {
                    isFinished = true
                    onPlaySound("win")
                    VoiceAudioManager.playHumanVoice(
                        context,
                        "voice_win_game",
                        "Harikasın! Trafik güvenliği şampiyonu oldun!"
                    )
                } else {
                    currentIndex += 1
                    pickedOption = null
                    currentOptions = (scenarios[currentIndex].wrongActions + scenarios[currentIndex].correctAction).shuffled()
                    VoiceAudioManager.speakTurkishSmart(context, scenarios[currentIndex].scenario)
                }
            }
        )
    }
}
