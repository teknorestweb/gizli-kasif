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
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.graphics.Path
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
import com.example.ui.screens.VoiceAudioManager
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import com.example.ui.screens.LocalAppDesignPalette

private data class LifeQuizQuestion(
    val emoji: String,
    val category: String,
    val question: String,
    val answer: String,
    val options: List<String>,
    val tip: String,
    val showCompass: Boolean = false
)

@Composable
private fun rememberLifeTts(
    tagPrefix: String,
    onFallbackSound: () -> Unit
): (String) -> Unit {
    val context = LocalContext.current
    DisposableEffect(Unit) {
        onDispose { VoiceAudioManager.stopAll() }
    }
    return remember(context) {
        { text: String ->
            VoiceAudioManager.speakTurkishSmart(context, text)
        }
    }
}

// ---------------------------------------------------------------------------
// 19. Sağlıklı Beslenme, Diş & Kişisel Hijyen
// ---------------------------------------------------------------------------

private val HEALTHY_LIVING_POOL = listOf(
    LifeQuizQuestion(
        "🍳",
        "KAHVALTI",
        "Sabah okula gitmeden önce günün en önemli öğünü hangisidir?",
        "Sağlıklı bir kahvaltı yapmak",
        listOf("Sağlıklı bir kahvaltı yapmak", "Sadece cips yemek", "Hiçbir şey yemeden çıkmak"),
        "Süt, yumurta, peynir ve tam tahıllı ekmek içeren kahvaltı beynimize enerji verir."
    ),
    LifeQuizQuestion(
        "🦷",
        "DİŞ SAĞLIĞI",
        "Dişlerimizin çürümemesi için günde en az kaç kez fırçalamalıyız?",
        "Günde en az 2 kez (Sabah-Akşam)",
        listOf("Günde en az 2 kez (Sabah-Akşam)", "Haftada 1 kez", "Sadece şeker yiyince"),
        "Sabah kahvaltıdan sonra ve gece yatmadan önce dişlerimizi 2 dakika fırçalamalıyız."
    ),
    LifeQuizQuestion(
        "🧼",
        "EL HİJYENİ",
        "Yemekten önce, yemekten sonra ve tuvaletten çıkınca ne yapmalıyız?",
        "Ellerimizi sabunla en az 20 saniye yıkamak",
        listOf("Ellerimizi sabunla en az 20 saniye yıkamak", "Sadece suyla ıslatıp bırakmak", "Kıyafetimize silmek"),
        "Sabunla iyice yıkanan eller mikroplardan tamamen temizlenir."
    ),
    LifeQuizQuestion(
        "🥦",
        "SEBZE & MEYVE",
        "Hastalıklardan korunmak ve güçlü olmak için en çok hangi besinleri tüketmeliyiz?",
        "Taze sebze, meyve ve süt ürünleri",
        listOf("Taze sebze, meyve ve süt ürünleri", "Gazlı içecekler ve şeker", "Sadece kızartma ve çikolata"),
        "Vitamin ve kalsiyum içeren doğal besinler büyümemizi destekler."
    ),
    LifeQuizQuestion(
        "🥛",
        "SÜT ÜRÜNLERİ",
        "Kemiklerimizin ve dişlerimizin güçlenmesi için hangi besin grubu çok faydalıdır?",
        "Süt, yoğurt ve peynir",
        listOf("Süt, yoğurt ve peynir", "Şekerli sakız", "Tuzlu kraker"),
        "Süt ürünleri bol kalsiyum içerir, kemiklerimizi sağlamlaştırır."
    ),
    LifeQuizQuestion(
        "😴",
        "DÜZENLİ UYKU",
        "2. sınıf öğrencisi bir çocuğun sağlıklı büyümesi için her gece ne kadar uyumalıdır?",
        "Yaklaşık 9–10 saat erken uyku",
        listOf("Yaklaşık 9–10 saat erken uyku", "Gece yarısına kadar tablet izlemek", "Sadece 4 saat uyumak"),
        "Erken ve yeterli uyku hafızamızı güçlendirir ve okula dinç gitmemizi sağlar."
    ),
    LifeQuizQuestion(
        "🧥",
        "MEVSİMLİK GİYİM",
        "Kışın karlı ve soğuk havalarda hastalanmamak için nasıl giyinmeliyiz?",
        "Kalın mont, bere, atkı ve eldiven",
        listOf("Kalın mont, bere, atkı ve eldiven", "İnce tişört ve terlik", "Şort ve güneş gözlüğü"),
        "Mevsime uygun giyinmek vücut ısımızı korur ve üşütmemizi önler."
    ),
    LifeQuizQuestion(
        "💧",
        "SU TÜKETİMİ",
        "Oyun oynadıktan sonra susayınca vücudumuz için en sağlıklı içecek hangisidir?",
        "Temiz içme suyu",
        listOf("Temiz içme suyu", "Asitli kola", "Aşırı şekerli şerbet"),
        "Su vücudumuzu canlı tutar; her gün bol bol su içmeliyiz."
    ),
    LifeQuizQuestion(
        "🤧",
        "HASTALIKTAN KORUNMA",
        "Hapşırırken veya öksürürken mikropların yayılmaması için ne yapmalıyız?",
        "Mendil veya dirsek içimizi kullanmak",
        listOf("Mendil veya dirsek içimizi kullanmak", "Arkadaşımıza doğru hapşırmak", "Avucumuza hapşırıp tokalaşmak"),
        "Dirsek içine hapşırmak arkadaşlarımızı mikroplardan korur."
    ),
    LifeQuizQuestion(
        "🤸",
        "HAREKETLİ YAŞAM",
        "Hem bedenimizin hem zihnimizin dinç kalması için ne yapmalıyız?",
        "Düzenli spor ve açık havada oyun",
        listOf("Düzenli spor ve açık havada oyun", "Bütün gün ekrana bakmak", "Hiç hareket etmeden oturmak"),
        "Ekran süresini sınırlayıp koşmak, yüzmek ve yürümek çok sağlıklıdır."
    )
)

@Composable
fun HealthyLivingGameScreen(
    onAddStars: (Int) -> Unit,
    onPlaySound: (String) -> Unit,
    onBack: () -> Unit
) {
    LifeExpandedQuizTemplate(
        title = "Sağlıklı Beslenme & Hijyen",
        subtitle = "2. Sınıf Sağlık, Diş ve Düzenli Yaşam",
        introEmoji = "🍎🦷🧼",
        introTitle = "Sağlıklı Yaşam Kahramanı Ol!",
        introBody = "Kahvaltı, diş fırçalama, el yıkama, düzenli uyku ve mevsime uygun giyim sorularını çöz!",
        startLabel = "🍎 Oyuna Başla (10 Soru)",
        finishEmoji = "🍎🏆",
        finishTitle = "Sağlık Şampiyonu!",
        pool = HEALTHY_LIVING_POOL,
        primaryColor = Color(0xFF059669),
        softBg = Color(0xFFD1FAE5),
        borderColor = Color(0xFF34D399),
        darkText = Color(0xFF064E3B),
        bodyText = Color(0xFF065F46),
        tagPrefix = "hl",
        onAddStars = onAddStars,
        onPlaySound = onPlaySound,
        onBack = onBack
    )
}

// ---------------------------------------------------------------------------
// 20. Mevsimler, Yönler & Milli/Dini Bayramlarımız
// ---------------------------------------------------------------------------

private val SEASONS_DIRECTIONS_POOL = listOf(
    LifeQuizQuestion(
        "🧭",
        "ANA YÖNLER",
        "Güneşin her sabah doğduğu ana yön hangisidir?",
        "Doğu",
        listOf("Doğu", "Batı", "Güney"),
        "Güneş Doğudan doğar, akşam Batıdan batar.",
        showCompass = true
    ),
    LifeQuizQuestion(
        "🧭",
        "ANA YÖNLER",
        "Pusulanın renkli ibresi her zaman hangi yönü gösterir?",
        "Kuzey",
        listOf("Kuzey", "Güney", "Doğu"),
        "Pusula iğnesi daima Kuzey yönünü gösterir.",
        showCompass = true
    ),
    LifeQuizQuestion(
        "🍂",
        "MEVSİMLER & AYLAR",
        "Eylül, Ekim ve Kasım ayları hangi mevsimin aylarıdır?",
        "Sonbahar",
        listOf("Sonbahar", "İlkbahar", "Yaz"),
        "Yaprakların sararıp döküldüğü Sonbahar ayları Eylül, Ekim ve Kasım'dır."
    ),
    LifeQuizQuestion(
        "☀️",
        "MEVSİMLER & AYLAR",
        "Bir yılda toplam kaç mevsim ve kaç ay vardır?",
        "4 mevsim ve 12 ay",
        listOf("4 mevsim ve 12 ay", "3 mevsim ve 10 ay", "2 mevsim ve 12 ay"),
        "Her mevsimde 3 ay bulunur: 4 × 3 = 12 ay eder."
    ),
    LifeQuizQuestion(
        "🇹🇷",
        "MİLLİ BAYRAMLAR",
        "29 Ekim'de kutladığımız en büyük milli bayramımız hangisidir?",
        "Cumhuriyet Bayramı",
        listOf("Cumhuriyet Bayramı", "Zafer Bayramı", "Çocuk Bayramı"),
        "29 Ekim 1923'te Türkiye Cumhuriyeti ilan edilmiştir."
    ),
    LifeQuizQuestion(
        "🎈",
        "MİLLİ BAYRAMLAR",
        "Atatürk'ün tüm dünya çocuklarına armağan ettiği 23 Nisan bayramı hangisidir?",
        "Ulusal Egemenlik ve Çocuk Bayramı",
        listOf("Ulusal Egemenlik ve Çocuk Bayramı", "Gençlik ve Spor Bayramı", "Zafer Bayramı"),
        "23 Nisan 1920'de TBMM açılmış ve bu gün çocuklara armağan edilmiştir."
    ),
    LifeQuizQuestion(
        "🏃",
        "MİLLİ BAYRAMLAR",
        "19 Mayıs tarihinde hangi milli bayramımızı kutlarız?",
        "Atatürk'ü Anma, Gençlik ve Spor Bayramı",
        listOf("Atatürk'ü Anma, Gençlik ve Spor Bayramı", "Cumhuriyet Bayramı", "Zafer Bayramı"),
        "Atatürk 19 Mayıs 1919'da Samsun'a çıkarak Kurtuluş Mücadelesi'ni başlattı."
    ),
    LifeQuizQuestion(
        "🏆",
        "MİLLİ BAYRAMLAR",
        "30 Ağustos tarihinde kutladığımız milli bayramımız hangisidir?",
        "Zafer Bayramı",
        listOf("Zafer Bayramı", "Cumhuriyet Bayramı", "Çocuk Bayramı"),
        "30 Ağustos 1922 Büyük Taarruz zaferimizi kutladığımız Zafer Bayramı'dır."
    ),
    LifeQuizQuestion(
        "🕊️",
        "MİLLİ GÜNLERİMİZ",
        "15 Temmuz'da hangi önemli milli günümüzü anarız?",
        "Demokrasi ve Milli Birlik Günü",
        listOf("Demokrasi ve Milli Birlik Günü", "Zafer Bayramı", "Gençlik Bayramı"),
        "15 Temmuz, milletimizin birlik ve demokrasiye sahip çıktığı gündür."
    ),
    LifeQuizQuestion(
        "🤝",
        "DİNİ BAYRAMLAR & DAYANIŞMA",
        "Ramazan ve Kurban Bayramlarında yardımlaşmak ve sevinçleri paylaşmak için ne yaparız?",
        "Büyükleri ziyaret eder, ihtiyacı olanlara yardım ederiz",
        listOf("Büyükleri ziyaret eder, ihtiyacı olanlara yardım ederiz", "Kimseyle konuşmadan odada bekleriz", "Oyuncaklarımızı kırıp atarız"),
        "Bayramlar sevgi, saygı, yardımlaşma ve dayanışma günleridir."
    )
)

@Composable
fun SeasonsDirectionsGameScreen(
    onAddStars: (Int) -> Unit,
    onPlaySound: (String) -> Unit,
    onBack: () -> Unit
) {
    LifeExpandedQuizTemplate(
        title = "Mevsimler, Yönler & Bayramlar",
        subtitle = "2. Sınıf Doğa, Yön ve Milli/Dini Değerler",
        introEmoji = "🧭🍂🇹🇷",
        introTitle = "Türkiye ve Doğa Kâşifi!",
        introBody = "Kuzey-Güney-Doğu-Batı yönlerini, 4 mevsimi, 12 ayı ve milli-dini bayramlarımızı keşfet!",
        startLabel = "🧭 Oyuna Başla (10 Soru)",
        finishEmoji = "🇹🇷🏆",
        finishTitle = "Kültür & Doğa Kâşifi!",
        pool = SEASONS_DIRECTIONS_POOL,
        primaryColor = Color(0xFF7C3AED),
        softBg = Color(0xFFEDE9FE),
        borderColor = Color(0xFFA78BFA),
        darkText = Color(0xFF4C1D95),
        bodyText = Color(0xFF5B21B6),
        tagPrefix = "sd",
        onAddStars = onAddStars,
        onPlaySound = onPlaySound,
        onBack = onBack
    )
}

@Composable
private fun LifeExpandedQuizTemplate(
    title: String,
    subtitle: String,
    introEmoji: String,
    introTitle: String,
    introBody: String,
    startLabel: String,
    finishEmoji: String,
    finishTitle: String,
    pool: List<LifeQuizQuestion>,
    primaryColor: Color,
    softBg: Color,
    borderColor: Color,
    darkText: Color,
    bodyText: Color,
    tagPrefix: String,
    onAddStars: (Int) -> Unit,
    onPlaySound: (String) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val speak = rememberLifeTts(tagPrefix) { onPlaySound("pop") }
    val btnStyle = AppAppearanceState.getActiveButtonOption()
    val buttonShape = RoundedCornerShape(btnStyle.cornerRadius)
    val buttonBorder = if (btnStyle.borderColor != null && btnStyle.borderWidth > 0.dp) {
        BorderStroke(btnStyle.borderWidth, btnStyle.borderColor)
    } else null

    var isStarted by remember { mutableStateOf(false) }
    var questions by remember { mutableStateOf<List<LifeQuizQuestion>>(emptyList()) }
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
        if (isStarted && !isFinished) isStarted = false else onBack()
    }

    fun startGame() {
        onPlaySound("pop")
        val q = pool.shuffled()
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
                            .testTag("${tagPrefix}_back_button")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Geri", tint = Color(0xFF0F172A))
                    }
                    Spacer(Modifier.width(12.dp))
                    val isDarkTheme = LocalAppDesignPalette.current.isDarkTheme
                    Column {
                        Text(title, fontSize = 21.sp, fontWeight = FontWeight.Black, color = if (isDarkTheme) Color.White else Color(0xFF1E293B))
                        Text(subtitle, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = if (isDarkTheme) Color(0xFFCBD5E1) else Color(0xFF64748B))
                    }
                }

                Card(
                    shape = RoundedCornerShape(26.dp),
                    colors = CardDefaults.cardColors(containerColor = softBg),
                    border = BorderStroke(2.dp, borderColor)
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(introEmoji, fontSize = 44.sp)
                        Text(introTitle, fontSize = 20.sp, fontWeight = FontWeight.Black, color = darkText, textAlign = TextAlign.Center)
                        Text(introBody, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = bodyText, textAlign = TextAlign.Center)
                    }
                }

                Button(
                    onClick = { startGame() },
                    colors = ButtonDefaults.buttonColors(containerColor = primaryColor),
                    shape = buttonShape,
                    border = buttonBorder,
                    modifier = Modifier.fillMaxWidth().height(68.dp).testTag("${tagPrefix}_start_button")
                ) {
                    Text(startLabel, fontSize = 19.sp, fontWeight = FontWeight.Black, color = Color.White)
                }
            }
            return@Box
        }

        if (isFinished) {
            MathFinishCard(
                emoji = finishEmoji,
                title = finishTitle,
                subtitle = "${questions.size} sorudan $correctCount tanesini doğru bildin!",
                sessionStars = sessionStars,
                accentColor = primaryColor,
                borderColor = borderColor,
                buttonShape = buttonShape,
                buttonBorder = buttonBorder,
                replayTag = "${tagPrefix}_replay_button",
                backTag = "${tagPrefix}_finish_back_button",
                onReplay = { startGame() },
                onBack = onBack
            )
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
            GameProgressHeader(
                label = "Soru ${currentIndex + 1} / ${questions.size}  •  ⭐ $sessionStars",
                tint = primaryColor,
                speakTag = "${tagPrefix}_speak_button",
                onBack = { isStarted = false },
                onSpeak = { speak(currentQ.question) }
            )

            Card(
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(3.dp, borderColor, RoundedCornerShape(28.dp))
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("${currentQ.emoji}  ${currentQ.category}", fontSize = 13.sp, fontWeight = FontWeight.Black, color = primaryColor)
                    if (currentQ.showCompass) {
                        MiniCompassCanvas(modifier = Modifier.size(110.dp))
                    }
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
                        else -> primaryColor
                    },
                    label = "${tagPrefix}_opt_$idx"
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
                        scope.launch { delay(550); showFeedback = true }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = bg),
                    shape = buttonShape,
                    border = buttonBorder,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 64.dp)
                        .testTag("${tagPrefix}_option_$idx")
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

@Composable
private fun MiniCompassCanvas(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val r = size.minDimension / 2f - 6f

        drawCircle(Color(0xFFF5F3FF), radius = r, center = Offset(cx, cy))
        drawCircle(Color(0xFF7C3AED), radius = r, center = Offset(cx, cy), style = Stroke(width = 6f))

        // North red arrow
        val north = Path().apply {
            moveTo(cx, cy - r * 0.56f)
            lineTo(cx - r * 0.16f, cy)
            lineTo(cx + r * 0.16f, cy)
            close()
        }
        val south = Path().apply {
            moveTo(cx, cy + r * 0.56f)
            lineTo(cx - r * 0.16f, cy)
            lineTo(cx + r * 0.16f, cy)
            close()
        }
        drawPath(north, Color(0xFFEF4444))
        drawPath(south, Color(0xFF64748B))
        drawCircle(Color.White, radius = 6f, center = Offset(cx, cy))

        val paint = android.graphics.Paint().apply {
            color = android.graphics.Color.parseColor("#4C1D95")
            textSize = r * 0.28f
            textAlign = android.graphics.Paint.Align.CENTER
            isFakeBoldText = true
            isAntiAlias = true
        }
        drawContext.canvas.nativeCanvas.drawText("K", cx, cy - r * 0.68f, paint)
        drawContext.canvas.nativeCanvas.drawText("G", cx, cy + r * 0.86f, paint)
        drawContext.canvas.nativeCanvas.drawText("D", cx + r * 0.72f, cy + paint.textSize * 0.35f, paint)
        drawContext.canvas.nativeCanvas.drawText("B", cx - r * 0.72f, cy + paint.textSize * 0.35f, paint)
    }
}
