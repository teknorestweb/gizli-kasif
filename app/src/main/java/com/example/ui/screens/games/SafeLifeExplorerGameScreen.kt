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

private data class SafeLifeQuestion(
    val emoji: String,
    val category: String,
    val question: String,
    val answer: String,
    val options: List<String>,
    val tip: String
)

private val SAFE_LIFE_POOL = listOf(
    SafeLifeQuestion(
        "🚑",
        "ACİL DURUMLAR",
        "Acil bir kaza, yangın veya sağlık sorunu olduğunda hangi numarayı ararız?",
        "112 Acil Çağrı Merkezi",
        listOf("112 Acil Çağrı Merkezi", "100 Bilinmeyen Numaralar", "999 Oyun Hattı"),
        "Ülkemizde tüm acil durumlar için tek numara 112'dir."
    ),
    SafeLifeQuestion(
        "♻️",
        "GERİ DÖNÜŞÜM",
        "Boş su şişesi ve plastik oyuncakları hangi geri dönüşüm kutusuna atmalıyız?",
        "Mavi (Plastik) Kutu",
        listOf("Mavi (Plastik) Kutu", "Yeşil (Cam) Kutu", "Kahverengi (Organik) Kutu"),
        "Plastik atıklar mavi geri dönüşüm kutusunda toplanır."
    ),
    SafeLifeQuestion(
        "🧭",
        "YÖNLERİMİZ",
        "Sabah güneşin doğduğu yöne sağ kolumuzu uzatırsak önümüz hangi yönü gösterir?",
        "Kuzey",
        listOf("Kuzey", "Güney", "Batı"),
        "Sağ kolumuz Doğuyu gösterdiğinde önümüz Kuzey, arkamız Güney olur."
    ),
    SafeLifeQuestion(
        "🚗",
        "GÜVENLİ YOLCULUK",
        "Otomobile bindiğimizde çocukların güvenliği için ilk yapmamız gereken nedir?",
        "Emniyet kemerini takmak",
        listOf("Emniyet kemerini takmak", "Camdan el sallamak", "Ön koltuğa oturmak"),
        "Arka koltukta çocuk koltuğuna oturup emniyet kemerimizi mutlaka takmalıyız."
    ),
    SafeLifeQuestion(
        "❄️",
        "MEVSİMLER VE AYLAR",
        "Aralık, Ocak ve Şubat ayları hangi mevsimin aylarıdır?",
        "Kış Mevsimi",
        listOf("Kış Mevsimi", "İlkbahar Mevsimi", "Sonbahar Mevsimi"),
        "Aralık, Ocak ve Şubat en soğuk mevsim olan Kış mevsiminin aylarıdır."
    ),
    SafeLifeQuestion(
        "🚦",
        "TRAFİK KURALLARI",
        "Yayalar için trafik lambasında hangi ışık yandığında karşıya geçebiliriz?",
        "Yeşil Işık",
        listOf("Yeşil Işık", "Kırmızı Işık", "Sarı Işık"),
        "Yayalar yalnızca yaya figürlü Yeşil ışık yandığında yolu kontrol ederek geçer."
    ),
    SafeLifeQuestion(
        "🥫",
        "DOĞAYI KORUMA",
        "Bitmiş atık pilleri doğaya zarar vermemesi için nereye atmalıyız?",
        "Atık Pil Toplama Kutusuna",
        listOf("Atık Pil Toplama Kutusuna", "Normal çöp kovasına", "Toprağın altına"),
        "Atık piller toprağı ve suyu kirletir; mutlaka atık pil kutusuna atılmalıdır."
    ),
    SafeLifeQuestion(
        "🚲",
        "GÜVENLİ OYUN",
        "Bisiklet veya kaykay sürerken başımızı korumak için ne takmalıyız?",
        "Kask ve dizlik",
        listOf("Kask ve dizlik", "Sadece güneş gözlüğü", "Kulaklık"),
        "Düşmelere karşı kask, dizlik ve dirseklik takmak hayat kurtarır."
    ),
    SafeLifeQuestion(
        "🇹🇷",
        "MİLLİ DEĞERLERİMİZ",
        "23 Nisan tarihinde kutladığımız milli bayramımızın adı nedir?",
        "Ulusal Egemenlik ve Çocuk Bayramı",
        listOf("Ulusal Egemenlik ve Çocuk Bayramı", "Cumhuriyet Bayramı", "Zafer Bayramı"),
        "Atatürk 23 Nisan'ı tüm dünya çocuklarına armağan etmiştir."
    ),
    SafeLifeQuestion(
        "🌸",
        "MEVSİMLER VE AYLAR",
        "Ağaçların çiçek açtığı, havaların ısınmaya başladığı mevsim hangisidir?",
        "İlkbahar",
        listOf("İlkbahar", "Sonbahar", "Kış"),
        "Mart, Nisan ve Mayıs ayları doğanın uyandığı İlkbahar mevsimidir."
    )
)

@Composable
fun SafeLifeExplorerGameScreen(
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
    var questions by remember { mutableStateOf<List<SafeLifeQuestion>>(emptyList()) }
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

    fun startGame() {
        onPlaySound("pop")
        val q = SAFE_LIFE_POOL.shuffled()
        questions = q
        currentIndex = 0
        currentOptions = q[0].options.shuffled()
        pickedOption = null
        streak = 0
        sessionStars = 0
        correctCount = 0
        isFinished = false
        showFeedback = false
        isStarted = true
        speak(q[0].question)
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
                            .testTag("safelife_back_button")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Geri", tint = Color(0xFF0F172A))
                    }
                    Spacer(Modifier.width(12.dp))
                    val isDarkTheme = LocalAppDesignPalette.current.isDarkTheme
                    Column {
                        Text(
                            text = "Güvenli Hayat & Doğa Kâşifi",
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Black,
                            color = if (isDarkTheme) Color.White else Color(0xFF1E293B)
                        )
                        Text(
                            text = "2. Sınıf Sosyal & Hayat Bilgisi",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isDarkTheme) Color(0xFFCBD5E1) else Color(0xFF64748B)
                        )
                    }
                }

                Card(
                    shape = RoundedCornerShape(26.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFDCFCE7)),
                    border = BorderStroke(2.dp, Color(0xFF4ADE80))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("🌍♻️🚑", fontSize = 44.sp)
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "Bilinçli ve Güvenli Yaşam!",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Black,
                            color = Color(0xFF14532D)
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "Acil durum numaraları, geri dönüşüm, yönlerimiz, mevsimler ve güvenli hayat kurallarını keşfet!",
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
                    border = buttonBorder,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(68.dp)
                        .testTag("safelife_start_button")
                ) {
                    Text(
                        text = "🌍 Maceraya Başla (10 Soru)",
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
                    border = BorderStroke(3.dp, Color(0xFF4ADE80))
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text("🌍🏆", fontSize = 52.sp)
                        Text(
                            text = "Doğa ve Hayat Kahramanı!",
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Black,
                            color = Color(0xFF1E293B),
                            textAlign = TextAlign.Center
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
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF16A34A)),
                            shape = buttonShape,
                            border = buttonBorder,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(56.dp)
                                .testTag("safelife_replay_button")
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
                                .testTag("safelife_finish_back_button")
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
                    onClick = { speak(currentQ.question) },
                    modifier = Modifier.testTag("safelife_speak_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                        contentDescription = "Soruyu Dinle",
                        tint = Color(0xFF16A34A)
                    )
                }
            }

            Card(
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(3.dp, Color(0xFF4ADE80), RoundedCornerShape(28.dp))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "${currentQ.emoji}  ${currentQ.category}",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Black,
                        color = Color(0xFF15803D)
                    )
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = currentQ.question,
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Black,
                        color = Color(0xFF0F172A),
                        textAlign = TextAlign.Center
                    )
                }
            }

            currentOptions.forEachIndexed { idx, opt ->
                val isPicked = pickedOption == opt
                val isRight = opt == currentQ.answer
                val bg by animateColorAsState(
                    targetValue = when {
                        isPicked && isRight -> Color(0xFF10B981)
                        isPicked && !isRight -> Color(0xFFF43F5E)
                        pickedOption != null && isRight -> Color(0xFF10B981)
                        else -> Color(0xFF16A34A)
                    },
                    label = "sl_opt_$idx"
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
                            VoiceAudioManager.playCelebrationVoice(context, true, "Harika! ${currentQ.tip}")
                        } else {
                            streak = 0
                            lastOk = false
                            lastStars = 0
                            onPlaySound("wrong")
                            VoiceAudioManager.playCelebrationVoice(context, false, "Doğrusu ${currentQ.answer}")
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
                        .testTag("safelife_option_$idx")
                ) {
                    Text(
                        text = opt,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Black,
                        color = Color.White,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(vertical = 6.dp)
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
            correctWord = currentQ.answer,
            tip = currentQ.tip,
            earnedStars = lastStars,
            wrongLabel = "SEÇİMİN",
            correctLabel = "DOĞRU CEVAP",
            onContinue = {
                showFeedback = false
                if (currentIndex + 1 >= questions.size) {
                    isFinished = true
                    onPlaySound("win")
                } else {
                    currentIndex += 1
                    pickedOption = null
                    currentOptions = questions[currentIndex].options.shuffled()
                    speak(questions[currentIndex].question)
                }
            }
        )
    }
}
