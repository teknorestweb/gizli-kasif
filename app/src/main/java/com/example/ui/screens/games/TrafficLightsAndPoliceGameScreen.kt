package com.example.ui.screens.games

import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.Canvas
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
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

private data class TrafficSignalQuestion(
    val visualType: String, // "CAR_RED", "CAR_YELLOW", "CAR_GREEN", "PED_RED", "PED_GREEN", "POLICE_STOP", "POLICE_ARMS", "POLICE_PASS"
    val badge: String,
    val question: String,
    val correctAnswer: String,
    val wrongAnswers: List<String>,
    val tip: String
)

private val TRAFFIC_SIGNAL_QUESTIONS = listOf(
    TrafficSignalQuestion(
        "CAR_RED",
        "ARAÇ TRAFİK LAMBASI",
        "Araç trafik lambasında KIRMIZI ışık yandığında sürücüler ne yapmalıdır?",
        "Çizgiyi geçmeden tamamen durmalıdır",
        listOf("Hızlanıp kavşaktan geçmelidir", "Sadece korna çalıp devam etmelidir"),
        "Kırmızı ışık araçlar için kesin DUR anlamına gelir."
    ),
    TrafficSignalQuestion(
        "CAR_YELLOW",
        "ARAÇ TRAFİK LAMBASI",
        "Kırmızı ışıktan sonra yanan SARI ışık sürücülere ne bildirir?",
        "Hazırlan, birazdan yeşil ışık yanacak",
        listOf("Hemen geri geri git", "Arabadan inip bekle"),
        "Sarı ışık geçişe hazırlanma veya durmaya hazırlanma uyarısıdır."
    ),
    TrafficSignalQuestion(
        "CAR_GREEN",
        "ARAÇ TRAFİK LAMBASI",
        "Araç trafik lambasında YEŞİL ışık yandığında sürücüler ne yapmalıdır?",
        "Yolu kontrol ederek dikkatlice ilerlemelidir",
        listOf("Gözlerini kapatıp son hız gitmelidir", "Olduğu yerde durup beklemelidir"),
        "Yeşil ışık yolun açık olduğunu gösterir; yine de yaya geçitlerine dikkat edilmelidir."
    ),
    TrafficSignalQuestion(
        "PED_RED",
        "YAYA TRAFİK LAMBASI",
        "Yaya trafik lambasında KIRMIZI yaya figürü yanıyorsa ne yapmalıyız?",
        "Kaldırımda güvenli bir şekilde durup beklemeliyiz",
        listOf("Koşarak karşıya geçmeliyiz", "Yolun ortasına kadar yürüyüp beklemeliyiz"),
        "Kırmızı yaya ışığı araçların geçtiğini bildirir; kesinlikle karşıya geçilmez."
    ),
    TrafficSignalQuestion(
        "PED_GREEN",
        "YAYA TRAFİK LAMBASI",
        "Yaya trafik lambasında YEŞİL yürüyen yaya ışığı yandığında ne yapmalıyız?",
        "Sağa sola bakıp araçların durduğundan emin olarak geçmeliyiz",
        listOf("Kaldırımda oturup kırmızı ışığı beklemeliyiz", "Yaya geçidinin ortasında oyun oynamalıyız"),
        "Yeşil yaya ışığı yayalara geçiş hakkı verir; önce yolu kontrol edip dikkatlice geçeriz."
    ),
    TrafficSignalQuestion(
        "POLICE_STOP",
        "TRAFİK POLİSİ İŞARETLERİ",
        "Trafik polisi sağ elini yukarı doğru kaldırdığında bu işaret tüm sürücülere ne anlatır?",
        "Bütün yönler için DUR ve hazırlan!",
        listOf("Tüm araçlar son hızla geçebilir", "Sadece bisikletler yarışabilir"),
        "Trafik polisinin tek elini yukarı kaldırması sarı ışık anlamındadır; tüm yönler durur."
    ),
    TrafficSignalQuestion(
        "POLICE_ARMS",
        "TRAFİK POLİSİ İŞARETLERİ",
        "Trafik polisi iki kolunu yanlara doğru açtığında hangi yöndeki araçlar durmalıdır?",
        "Polisin ön ve arka tarafındaki araçlar durmalıdır",
        listOf("Polisin kolları yönündeki araçlar durmalıdır", "Hiçbir araç durmamalıdır"),
        "Polisin kollarının gösterdiği yönler geçer, göğüs ve sırt yönündeki araçlar durur."
    ),
    TrafficSignalQuestion(
        "POLICE_PASS",
        "TRAFİK POLİSİ İŞARETLERİ",
        "Kavşakta hem trafik lambası yanıyor hem de trafik polisi el işareti yapıyorsa hangisine uymalıyız?",
        "Trafik polisinin işaretlerine uymalıyız",
        listOf("Sadece kendi istediğimize göre geçmeliyiz", "Trafik polisini görmezden gelmeliyiz"),
        "Trafik düzeninde her zaman en öncelikli işaret trafik polisinin işaretleridir."
    ),
    TrafficSignalQuestion(
        "CAR_RED",
        "KIRMIZI IŞIK KURALI",
        "Araçlara kırmızı ışık yandığında yayalar için hangi renk ışık yanar?",
        "Yayalar için YEŞİL ışık yanar",
        listOf("Yayalar için de KIRMIZI ışık yanar", "Yayalar için MOR ışık yanar"),
        "Araçlar kırmızı ışıkta durduğunda yayalara yeşil ışık yanar ve güvenli geçiş başlar."
    ),
    TrafficSignalQuestion(
        "PED_GREEN",
        "GÜVENLİ GEÇİŞ SÜRESİ",
        "Yaya geçidinden geçerken yeşil yaya ışığı yanıp sönmeye başlarsa ne yapmalıyız?",
        "Hızlı ve dikkatli adımlarla karşı kaldırıma ulaşmalıyız",
        listOf("Yolun ortasında durup beklemeliyiz", "Geri dönüp tekrar koşmalıyız"),
        "Yanıp sönen yeşil ışık sürenin bitmek üzere olduğunu bildirir; adımlarımızı hızlandırıp geçeriz."
    )
)

@Composable
fun TrafficLightsAndPoliceGameScreen(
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
    var questions by remember { mutableStateOf<List<TrafficSignalQuestion>>(emptyList()) }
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
        val q = TRAFFIC_SIGNAL_QUESTIONS.shuffled()
        questions = q
        currentIndex = 0
        currentOptions = if (q.isNotEmpty()) {
            (q[0].wrongAnswers + q[0].correctAnswer).shuffled()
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
            VoiceAudioManager.speakTurkishSmart(context, q[0].question)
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
                        .testTag("traffic_police_back_button")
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
                        text = "Trafik Işıkları & Polis Ustası",
                        fontSize = 21.sp,
                        fontWeight = FontWeight.Black,
                        color = if (isDarkTheme) Color.White else Color(0xFF1E293B)
                    )
                    Text(
                        text = "2. Sınıf Hayat Bilgisi: Trafik Lambaları & Polis İşaretleri",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isDarkTheme) Color(0xFFCBD5E1) else Color(0xFF64748B)
                    )
                }
            }

            Card(
                shape = RoundedCornerShape(26.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFEF3C7)),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(2.5.dp, Color(0xFFF59E0B), RoundedCornerShape(26.dp))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("🚦👮‍♂️🟢🔴", fontSize = 42.sp)
                    Text(
                        text = "Işıkları ve Polisi Doğru Oku!",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Black,
                        color = Color(0xFF78350F),
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "Araç trafik lambaları, yaya ışıkları ve trafik polisinin el işaretlerinin anlamlarını öğrenerek trafik ustası ol!",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF92400E),
                        textAlign = TextAlign.Center
                    )
                }
            }

            Button(
                onClick = { startGame() },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEA580C)),
                shape = buttonShape,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 68.dp)
                    .testTag("traffic_police_start_button")
            ) {
                Text(
                    text = "🚦 Oyuna Başla (10 Görev)",
                    fontSize = 19.sp,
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
                    .border(2.5.dp, Color(0xFFF97316), RoundedCornerShape(28.dp))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("👮‍♂️🏆", fontSize = 52.sp)
                    Text(
                        text = "Trafik Işıkları Şampiyonu!",
                        fontSize = 23.sp,
                        fontWeight = FontWeight.Black,
                        color = Color(0xFF0F172A),
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "${questions.size} görevden $correctCount tanesini doğru bildin!",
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
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEA580C)),
                        shape = buttonShape,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 56.dp)
                            .testTag("traffic_police_replay_button")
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
                            .testTag("traffic_police_finish_back_button")
                    ) {
                        Text("Derslere Dön", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
        return
    }

    val item = questions[currentIndex]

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
                modifier = Modifier.testTag("traffic_police_play_back_button")
            ) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Geri", tint = Color(0xFF0F172A))
            }
            Text(
                text = "Görev ${currentIndex + 1} / ${questions.size}  •  ⭐ $sessionStars",
                fontWeight = FontWeight.Black,
                fontSize = 14.sp,
                color = Color(0xFF0F172A),
                modifier = Modifier.weight(1f)
            )
            IconButton(
                onClick = {
                    onPlaySound("pop")
                    VoiceAudioManager.speakTurkishSmart(context, item.question)
                },
                modifier = Modifier.testTag("traffic_police_speak_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                    contentDescription = "Soruyu Sesli Oku",
                    tint = Color(0xFFEA580C)
                )
            }
        }

        LinearProgressIndicator(
            progress = { (currentIndex + 1).toFloat() / questions.size.toFloat() },
            color = Color(0xFFEA580C),
            trackColor = Color.White.copy(alpha = 0.7f),
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(8.dp))
        )

        Card(
            shape = RoundedCornerShape(26.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            modifier = Modifier
                .fillMaxWidth()
                .border(3.dp, Color(0xFFF97316), RoundedCornerShape(26.dp))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = item.badge,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Black,
                    color = Color(0xFFEA580C)
                )
                TrafficSignalCanvas(
                    visualType = item.visualType,
                    modifier = Modifier.size(136.dp)
                )
                Text(
                    text = item.question,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Black,
                    color = Color(0xFF0F172A),
                    textAlign = TextAlign.Center,
                    lineHeight = 23.sp
                )
            }
        }

        currentOptions.forEachIndexed { optIdx, opt ->
            val isPicked = pickedOption == opt
            val isRight = opt == item.correctAnswer
            val bg by animateColorAsState(
                targetValue = when {
                    isPicked && isRight -> Color(0xFF10B981)
                    isPicked && !isRight -> Color(0xFFF43F5E)
                    else -> Color(0xFFEA580C)
                },
                label = "sigOpt_$optIdx"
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
                    .heightIn(min = 62.dp)
                    .testTag("traffic_police_option_$optIdx")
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
            correctWord = item.correctAnswer,
            tip = item.tip,
            earnedStars = lastStars,
            wrongLabel = "SEÇİMİN",
            correctLabel = "DOĞRU CEVAP",
            onContinue = {
                showFeedback = false
                if (currentIndex + 1 >= questions.size) {
                    isFinished = true
                    onPlaySound("win")
                    VoiceAudioManager.playHumanVoice(
                        context,
                        "voice_win_game",
                        "Harikasın! Trafik ışıkları ve polis işaretleri şampiyonu oldun!"
                    )
                } else {
                    currentIndex += 1
                    pickedOption = null
                    currentOptions = (questions[currentIndex].wrongAnswers + questions[currentIndex].correctAnswer).shuffled()
                    VoiceAudioManager.speakTurkishSmart(context, questions[currentIndex].question)
                }
            }
        )
    }
}

@Composable
private fun TrafficSignalCanvas(visualType: String, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cx = w / 2f
        val cy = h / 2f
        val armStroke = w * 0.085f
        val handRadius = w * 0.055f

        when {
            visualType.startsWith("CAR_") -> {
                // 3 Işıklı Araç Trafik Lambası
                drawRoundRect(
                    color = Color(0xFF1E293B),
                    topLeft = Offset(cx - w * 0.20f, h * 0.06f),
                    size = Size(w * 0.40f, h * 0.88f),
                    cornerRadius = CornerRadius(w * 0.14f, w * 0.14f)
                )
                val r = w * 0.10f
                val redOn = visualType == "CAR_RED"
                val yelOn = visualType == "CAR_YELLOW"
                val grnOn = visualType == "CAR_GREEN"
                drawCircle(if (redOn) Color(0xFFEF4444) else Color(0xFF450A0A), radius = r, center = Offset(cx, h * 0.24f))
                drawCircle(if (yelOn) Color(0xFFFACC15) else Color(0xFF422006), radius = r, center = Offset(cx, h * 0.50f))
                drawCircle(if (grnOn) Color(0xFF22C55E) else Color(0xFF052E16), radius = r, center = Offset(cx, h * 0.76f))
            }
            visualType.startsWith("PED_") -> {
                // 2 Işıklı Yaya Trafik Lambası
                drawRoundRect(
                    color = Color(0xFF1E293B),
                    topLeft = Offset(cx - w * 0.22f, h * 0.10f),
                    size = Size(w * 0.44f, h * 0.80f),
                    cornerRadius = CornerRadius(w * 0.14f, w * 0.14f)
                )
                val r = w * 0.12f
                val redOn = visualType == "PED_RED"
                val grnOn = visualType == "PED_GREEN"
                drawCircle(if (redOn) Color(0xFFEF4444) else Color(0xFF450A0A), radius = r, center = Offset(cx, h * 0.32f))
                drawCircle(if (grnOn) Color(0xFF22C55E) else Color(0xFF052E16), radius = r, center = Offset(cx, h * 0.68f))
            }
            else -> {
                // Trafik Polisi Figürü
                drawCircle(Color(0xFFDBEAFE), radius = w * 0.44f, center = Offset(cx, cy))
                // Polis Şapkası ve Başı
                drawCircle(Color(0xFFFDE68A), radius = w * 0.11f, center = Offset(cx, cy - h * 0.18f))
                drawRoundRect(
                    color = Color(0xFF1E3A8A),
                    topLeft = Offset(cx - w * 0.13f, cy - h * 0.32f),
                    size = Size(w * 0.26f, h * 0.08f),
                    cornerRadius = CornerRadius(w * 0.04f, w * 0.04f)
                )
                // Lacivert Üniforma Gövde
                drawRoundRect(
                    color = Color(0xFF1D4ED8),
                    topLeft = Offset(cx - w * 0.14f, cy - h * 0.05f),
                    size = Size(w * 0.28f, h * 0.34f),
                    cornerRadius = CornerRadius(w * 0.08f, w * 0.08f)
                )
                // Kol Hareketleri
                if (visualType == "POLICE_STOP") {
                    // Sağ el yukarıda (DUR / Hazırlan)
                    drawLine(
                        color = Color(0xFF1D4ED8),
                        start = Offset(cx + w * 0.14f, cy),
                        end = Offset(cx + w * 0.26f, cy - h * 0.26f),
                        strokeWidth = armStroke,
                        cap = StrokeCap.Round
                    )
                    drawCircle(Color(0xFFFDE68A), radius = handRadius, center = Offset(cx + w * 0.26f, cy - h * 0.28f))
                } else if (visualType == "POLICE_ARMS") {
                    // İki kol iki yana açık
                    drawLine(
                        color = Color(0xFF1D4ED8),
                        start = Offset(cx - w * 0.36f, cy),
                        end = Offset(cx + w * 0.36f, cy),
                        strokeWidth = armStroke,
                        cap = StrokeCap.Round
                    )
                    drawCircle(Color(0xFFFDE68A), radius = handRadius, center = Offset(cx - w * 0.38f, cy))
                    drawCircle(Color(0xFFFDE68A), radius = handRadius, center = Offset(cx + w * 0.38f, cy))
                } else {
                    // Geç / Yönlendirme işareti
                    drawLine(
                        color = Color(0xFF1D4ED8),
                        start = Offset(cx - w * 0.14f, cy),
                        end = Offset(cx - w * 0.34f, cy - h * 0.12f),
                        strokeWidth = armStroke,
                        cap = StrokeCap.Round
                    )
                    drawLine(
                        color = Color(0xFF1D4ED8),
                        start = Offset(cx + w * 0.14f, cy),
                        end = Offset(cx + w * 0.30f, cy + h * 0.10f),
                        strokeWidth = armStroke,
                        cap = StrokeCap.Round
                    )
                }
            }
        }
    }
}
