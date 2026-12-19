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
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.material3.Surface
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
import com.example.ui.screens.LocalAppDesignPalette
import androidx.compose.ui.unit.sp
import com.example.ui.components.FeedbackModal
import com.example.ui.screens.AppAppearanceState
import com.example.ui.screens.VoiceAudioManager
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

@Composable
private fun rememberTurkishTts(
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
// 17. Basamak Değeri & Sayı Karşılaştırma (<, >, =)
// ---------------------------------------------------------------------------

private data class PlaceValueQuestion(
    val badge: String,
    val prompt: String,
    val displayValue: String,
    val spoken: String,
    val answer: String,
    val options: List<String>,
    val tip: String,
    val tensHint: Int? = null,
    val onesHint: Int? = null,
    val isComparison: Boolean = false
)

private fun generatePlaceValueQuestions(count: Int = 10): List<PlaceValueQuestion> {
    val list = mutableListOf<PlaceValueQuestion>()
    for (i in 0 until count) {
        if (i % 2 == 0) {
            // Place value questions (5 total)
            when (i % 4) {
                0 -> {
                    val tens = Random.nextInt(1, 10)
                    val ones = Random.nextInt(0, 10)
                    val num = tens * 10 + ones
                    val askTens = Random.nextBoolean()
                    val ans = if (askTens) tens else ones
                    val distractors = (0..9).filter { it != ans }.shuffled().take(2)
                    val placeName = if (askTens) "onlar" else "birler"
                    list.add(
                        PlaceValueQuestion(
                            badge = "BASAMAK DEĞERİ",
                            prompt = "$num sayısının $placeName basamağındaki rakam kaçtır?",
                            displayValue = "$num",
                            spoken = "$num sayısının $placeName basamağındaki rakam kaçtır?",
                            answer = ans.toString(),
                            options = (distractors + ans).shuffled().map { it.toString() },
                            tip = "$num sayısında $tens onluk ve $ones birlik vardır. ${placeName.replaceFirstChar { it.uppercase() }} basamağı $ans rakamıdır."
                        )
                    )
                }
                else -> {
                    val tens = Random.nextInt(2, 10)
                    val ones = Random.nextInt(1, 10)
                    val ans = tens * 10 + ones
                    val swapped = ones * 10 + tens
                    val distractors = listOf(swapped, ans + 10, ans - 10, ans + 1, tens + ones)
                        .filter { it in 10..99 && it != ans }
                        .distinct()
                        .shuffled()
                        .take(2)
                    list.add(
                        PlaceValueQuestion(
                            badge = "ONLUK & BİRLİK",
                            prompt = "$tens onluk + $ones birlikten oluşan sayı kaçtır?",
                            displayValue = "$tens Onluk + $ones Birlik",
                            spoken = "$tens onluk ve $ones birlikten oluşan sayı kaçtır?",
                            answer = ans.toString(),
                            options = (distractors + ans).shuffled().map { it.toString() },
                            tip = "$tens onluk (${tens * 10}) + $ones birlik ($ones) = $ans eder.",
                            tensHint = tens,
                            onesHint = ones
                        )
                    )
                }
            }
        } else {
            // Comparison questions (<, >, =) (5 total)
            val forceEqual = (i == 5)
            val a: Int
            val b: Int
            if (forceEqual) {
                a = Random.nextInt(15, 95)
                b = a
            } else {
                a = Random.nextInt(11, 99)
                val swapped = (a % 10) * 10 + (a / 10)
                b = if (Random.nextBoolean() && swapped in 10..99 && swapped != a) {
                    swapped
                } else {
                    var candidate = Random.nextInt(11, 99)
                    while (candidate == a) candidate = Random.nextInt(11, 99)
                    candidate
                }
            }
            val ans = when {
                a < b -> "<"
                a > b -> ">"
                else -> "="
            }
            val relationText = when (ans) {
                "<" -> "küçüktür"
                ">" -> "büyüktür"
                else -> "eşittir"
            }
            list.add(
                PlaceValueQuestion(
                    badge = "SAYI KARŞILAŞTIRMA",
                    prompt = "Araya hangi sembol gelmelidir?",
                    displayValue = "$a  [ ? ]  $b",
                    spoken = "$a ile $b sayılarını karşılaştır. Araya küçüktür, büyüktür veya eşittir sembollerinden hangisi gelir?",
                    answer = ans,
                    options = listOf("<", ">", "="),
                    tip = "$a sayısı $b sayısından $relationText: $a $ans $b",
                    isComparison = true
                )
            )
        }
    }
    return list
}

private fun symbolLabel(symbol: String): String = when (symbol) {
    "<" -> "<  (Küçüktür)"
    ">" -> ">  (Büyüktür)"
    "=" -> "=  (Eşittir)"
    else -> symbol
}

@Composable
fun PlaceValueCompareGameScreen(
    onAddStars: (Int) -> Unit,
    onPlaySound: (String) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val speak = rememberTurkishTts("pv") { onPlaySound("pop") }
    val btnStyle = AppAppearanceState.getActiveButtonOption()
    val buttonShape = RoundedCornerShape(btnStyle.cornerRadius)
    val buttonBorder = if (btnStyle.borderColor != null && btnStyle.borderWidth > 0.dp) {
        BorderStroke(btnStyle.borderWidth, btnStyle.borderColor)
    } else null

    var isStarted by remember { mutableStateOf(false) }
    var questions by remember { mutableStateOf<List<PlaceValueQuestion>>(emptyList()) }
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
        if (isStarted && !isFinished) isStarted = false else onBack()
    }

    fun startGame() {
        onPlaySound("pop")
        val q = generatePlaceValueQuestions(10)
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
                            .testTag("pv_back_button")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Geri", tint = Color(0xFF0F172A))
                    }
                    Spacer(Modifier.width(12.dp))
                    val isDarkTheme = LocalAppDesignPalette.current.isDarkTheme
                    Column {
                        Text("Basamak Değeri & Karşılaştırma", fontSize = 21.sp, fontWeight = FontWeight.Black, color = if (isDarkTheme) Color.White else Color(0xFF1E293B))
                        Text("2. Sınıf Onluk, Birlik ve < > = Sembolleri", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = if (isDarkTheme) Color(0xFFCBD5E1) else Color(0xFF64748B))
                    }
                }

                Card(
                    shape = RoundedCornerShape(26.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFE0F2FE)),
                    border = BorderStroke(2.dp, Color(0xFF38BDF8))
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("🔢 ⚖️ ⭐", fontSize = 44.sp)
                        Text("Sayıların Gücünü Keşfet!", fontSize = 20.sp, fontWeight = FontWeight.Black, color = Color(0xFF0C4A6E))
                        Text(
                            "Onluk ve birlikleri bul, sayıları küçüktür (<), büyüktür (>) veya eşittir (=) işaretleriyle karşılaştır!",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF075985),
                            textAlign = TextAlign.Center
                        )
                    }
                }

                Button(
                    onClick = { startGame() },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0284C7)),
                    shape = buttonShape,
                    border = buttonBorder,
                    modifier = Modifier.fillMaxWidth().height(68.dp).testTag("pv_start_button")
                ) {
                    Text("🔢 Oyuna Başla (10 Soru)", fontSize = 20.sp, fontWeight = FontWeight.Black, color = Color.White)
                }
            }
            return@Box
        }

        if (isFinished) {
            MathFinishCard(
                emoji = "🔢🏆",
                title = "Basamak Ustası!",
                subtitle = "${questions.size} sorudan $correctCount tanesini doğru çözdün!",
                sessionStars = sessionStars,
                accentColor = Color(0xFF0284C7),
                borderColor = Color(0xFF38BDF8),
                buttonShape = buttonShape,
                buttonBorder = buttonBorder,
                replayTag = "pv_replay_button",
                backTag = "pv_finish_back_button",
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
                tint = Color(0xFF0284C7),
                speakTag = "pv_speak_button",
                onBack = { isStarted = false },
                onSpeak = { speak(currentQ.spoken) }
            )

            Card(
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(3.dp, Color(0xFF38BDF8), RoundedCornerShape(28.dp))
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(currentQ.badge, fontSize = 12.sp, fontWeight = FontWeight.Black, color = Color(0xFF0284C7))
                    Text(
                        text = currentQ.prompt,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF334155),
                        textAlign = TextAlign.Center
                    )
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = Color(0xFFF0F9FF),
                        border = BorderStroke(1.5.dp, Color(0xFFBAE6FD))
                    ) {
                        Text(
                            text = currentQ.displayValue,
                            fontSize = if (currentQ.isComparison) 34.sp else 30.sp,
                            fontWeight = FontWeight.Black,
                            color = Color(0xFF0C4A6E),
                            modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp),
                            textAlign = TextAlign.Center
                        )
                    }
                    if (currentQ.tensHint != null && currentQ.onesHint != null) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(shape = RoundedCornerShape(10.dp), color = Color(0xFFDBEAFE)) {
                                Text(
                                    text = "${currentQ.tensHint} × 10 = ${currentQ.tensHint * 10}",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color(0xFF1E40AF),
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                            Surface(shape = RoundedCornerShape(10.dp), color = Color(0xFFFEF3C7)) {
                                Text(
                                    text = "${currentQ.onesHint} × 1 = ${currentQ.onesHint}",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color(0xFF92400E),
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                        }
                    }
                }
            }

            currentQ.options.forEachIndexed { idx, opt ->
                val isPicked = pickedOption == opt
                val isRight = opt == currentQ.answer
                val bg by animateColorAsState(
                    targetValue = when {
                        isPicked && isRight -> Color(0xFF10B981)
                        isPicked && !isRight -> Color(0xFFF43F5E)
                        pickedOption != null && isRight -> Color(0xFF10B981)
                        else -> Color(0xFF0284C7)
                    },
                    label = "pv_opt_$idx"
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
                            VoiceAudioManager.playCelebrationVoice(context, true, "Harika! Doğru cevap ${if (currentQ.isComparison) symbolLabel(currentQ.answer) else currentQ.answer}")
                        } else {
                            streak = 0
                            lastOk = false
                            lastStars = 0
                            onPlaySound("wrong")
                            VoiceAudioManager.playCelebrationVoice(context, false, "Doğrusu ${if (currentQ.isComparison) symbolLabel(currentQ.answer) else currentQ.answer}")
                        }
                        scope.launch { delay(550); showFeedback = true }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = bg),
                    shape = buttonShape,
                    border = buttonBorder,
                    modifier = Modifier.fillMaxWidth().height(68.dp).testTag("pv_option_$idx")
                ) {
                    Text(
                        text = if (currentQ.isComparison) symbolLabel(opt) else opt,
                        fontSize = if (currentQ.isComparison) 21.sp else 26.sp,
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
            wrongWord = pickedOption?.let { if (currentQ.isComparison) symbolLabel(it) else it } ?: "",
            correctWord = if (currentQ.isComparison) symbolLabel(currentQ.answer) else currentQ.answer,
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
                    speak(questions[currentIndex].spoken)
                }
            }
        )
    }
}

// ---------------------------------------------------------------------------
// 18. Geometrik Şekiller & Paralarımız (TL / Kuruş)
// ---------------------------------------------------------------------------

private data class ShapeMoneyQuestion(
    val badge: String,
    val prompt: String,
    val spoken: String,
    val answer: String,
    val options: List<String>,
    val tip: String,
    val shapeId: String? = null, // triangle, square, rectangle, circle, pentagon, cube
    val moneyChips: List<Pair<Int, String>> = emptyList() // count to label e.g. 2 to "10 TL"
)

private val SHAPE_MONEY_POOL: List<ShapeMoneyQuestion> = listOf(
    ShapeMoneyQuestion(
        badge = "GEOMETRİK ŞEKİLLER",
        prompt = "Bu şeklin adı nedir?",
        spoken = "Ekrandaki üç kenarlı ve üç köşeli şeklin adı nedir?",
        answer = "Üçgen",
        options = listOf("Üçgen", "Kare", "Beşgen"),
        tip = "Üçgenin 3 kenarı ve 3 köşesi vardır.",
        shapeId = "triangle"
    ),
    ShapeMoneyQuestion(
        badge = "GEOMETRİK ŞEKİLLER",
        prompt = "Bu şeklin kaç kenarı ve köşesi vardır?",
        spoken = "Ekrandaki kare şeklinin kaç köşesi vardır?",
        answer = "4 kenar, 4 köşe",
        options = listOf("4 kenar, 4 köşe", "3 kenar, 3 köşe", "5 kenar, 5 köşe"),
        tip = "Karenin tüm kenarları eşittir ve 4 kenarı ile 4 köşesi vardır.",
        shapeId = "square"
    ),
    ShapeMoneyQuestion(
        badge = "GEOMETRİK ŞEKİLLER",
        prompt = "Bu şeklin adı nedir?",
        spoken = "Karşılıklı kenarları eşit olan bu şeklin adı nedir?",
        answer = "Dikdörtgen",
        options = listOf("Dikdörtgen", "Kare", "Çember"),
        tip = "Dikdörtgenin 2 uzun, 2 kısa olmak üzere 4 kenarı vardır.",
        shapeId = "rectangle"
    ),
    ShapeMoneyQuestion(
        badge = "GEOMETRİK ŞEKİLLER",
        prompt = "Bu şeklin kaç köşesi vardır?",
        spoken = "Çember şeklinin kaç köşesi vardır?",
        answer = "0 (Köşesi yoktur)",
        options = listOf("0 (Köşesi yoktur)", "2 köşe", "4 köşe"),
        tip = "Çember yuvarlaktır; kenarı ve köşesi yoktur.",
        shapeId = "circle"
    ),
    ShapeMoneyQuestion(
        badge = "GEOMETRİK ŞEKİLLER",
        prompt = "Bu şeklin kaç kenarı vardır?",
        spoken = "Ekrandaki çokgenin kaç kenarı vardır?",
        answer = "5 kenar (Beşgen)",
        options = listOf("5 kenar (Beşgen)", "4 kenar (Kare)", "6 kenar (Altıgen)"),
        tip = "Beşgenin 5 kenarı ve 5 köşesi vardır.",
        shapeId = "pentagon"
    ),
    ShapeMoneyQuestion(
        badge = "GEOMETRİK CİSİMLER",
        prompt = "Bu cismin adı nedir?",
        spoken = "Tüm yüzleri kare olan bu geometrik cismin adı nedir?",
        answer = "Küp",
        options = listOf("Küp", "Üçgen", "Çember"),
        tip = "Küpün 6 tane eş kare yüzü ve 8 köşesi vardır (zar veya hediye kutusu gibi!).",
        shapeId = "cube"
    ),
    ShapeMoneyQuestion(
        badge = "PARALARIMIZ (TL)",
        prompt = "2 tane 10 TL + 1 tane 5 TL toplam kaç TL eder?",
        spoken = "İki tane on lira artı bir tane beş lira toplam kaç lira eder?",
        answer = "25 TL",
        options = listOf("25 TL", "20 TL", "30 TL"),
        tip = "10 + 10 = 20 TL. Üzerine 5 TL eklersek 25 TL eder.",
        moneyChips = listOf(2 to "10 TL", 1 to "5 TL")
    ),
    ShapeMoneyQuestion(
        badge = "PARALARIMIZ (KURUŞ)",
        prompt = "50 Kuruş + 50 Kuruş kaç TL eder?",
        spoken = "Elli kuruş artı elli kuruş kaç lira eder?",
        answer = "1 TL (100 Kuruş)",
        options = listOf("1 TL (100 Kuruş)", "2 TL", "75 Kuruş"),
        tip = "100 Kuruş her zaman 1 Türk Lirası (1 TL) eder!",
        moneyChips = listOf(1 to "50 kr", 1 to "50 kr")
    ),
    ShapeMoneyQuestion(
        badge = "PARALARIMIZ (TL)",
        prompt = "1 tane 20 TL + 2 tane 5 TL toplam kaç TL eder?",
        spoken = "Bir tane yirmi lira artı iki tane beş lira toplam kaç lira eder?",
        answer = "30 TL",
        options = listOf("30 TL", "25 TL", "35 TL"),
        tip = "2 tane 5 TL = 10 TL. 20 + 10 = 30 TL eder.",
        moneyChips = listOf(1 to "20 TL", 2 to "5 TL")
    ),
    ShapeMoneyQuestion(
        badge = "PARALARIMIZ (TL)",
        prompt = "1 tane 50 TL'den 15 TL'lik kalem alırsak kaç TL para üstü kalır?",
        spoken = "Elli liradan on beş liralık kalem alırsak kaç lira para üstü kalır?",
        answer = "35 TL",
        options = listOf("35 TL", "40 TL", "25 TL"),
        tip = "50 - 15 = 35 TL para üstü alırız.",
        moneyChips = listOf(1 to "50 TL")
    ),
    ShapeMoneyQuestion(
        badge = "PARALARIMIZ (KURUŞ)",
        prompt = "4 tane 25 Kuruş toplam kaç TL eder?",
        spoken = "Dört tane yirmi beş kuruş toplam kaç lira eder?",
        answer = "1 TL (100 Kuruş)",
        options = listOf("1 TL (100 Kuruş)", "50 Kuruş", "2 TL"),
        tip = "25 + 25 + 25 + 25 = 100 Kuruş = 1 TL eder.",
        moneyChips = listOf(4 to "25 kr")
    ),
    ShapeMoneyQuestion(
        badge = "PARALARIMIZ (TL)",
        prompt = "1 tane 20 TL + 1 tane 10 TL + 3 tane 1 TL toplam kaç TL eder?",
        spoken = "Yirmi lira, on lira ve üç tane bir lira toplam kaç lira eder?",
        answer = "33 TL",
        options = listOf("33 TL", "31 TL", "35 TL"),
        tip = "20 + 10 = 30 TL. 3 TL daha eklersek 33 TL eder.",
        moneyChips = listOf(1 to "20 TL", 1 to "10 TL", 3 to "1 TL")
    )
)

@Composable
fun ShapesAndMoneyGameScreen(
    onAddStars: (Int) -> Unit,
    onPlaySound: (String) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val speak = rememberTurkishTts("sm") { onPlaySound("pop") }
    val btnStyle = AppAppearanceState.getActiveButtonOption()
    val buttonShape = RoundedCornerShape(btnStyle.cornerRadius)
    val buttonBorder = if (btnStyle.borderColor != null && btnStyle.borderWidth > 0.dp) {
        BorderStroke(btnStyle.borderWidth, btnStyle.borderColor)
    } else null

    var isStarted by remember { mutableStateOf(false) }
    var questions by remember { mutableStateOf<List<ShapeMoneyQuestion>>(emptyList()) }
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
        val shapes = SHAPE_MONEY_POOL.filter { it.shapeId != null }.shuffled().take(5)
        val money = SHAPE_MONEY_POOL.filter { it.shapeId == null }.shuffled().take(5)
        val mixed = (shapes zip money).flatMap { listOf(it.first, it.second) }
        questions = mixed
        currentIndex = 0
        currentOptions = mixed[0].options.shuffled()
        pickedOption = null
        streak = 0
        sessionStars = 0
        correctCount = 0
        isFinished = false
        showFeedback = false
        isStarted = true
        speak(mixed[0].spoken)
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
                            .testTag("sm_back_button")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Geri", tint = Color(0xFF0F172A))
                    }
                    Spacer(Modifier.width(12.dp))
                    val isDarkTheme = LocalAppDesignPalette.current.isDarkTheme
                    Column {
                        Text("Şekiller & Paralarımız", fontSize = 22.sp, fontWeight = FontWeight.Black, color = if (isDarkTheme) Color.White else Color(0xFF1E293B))
                        Text("2. Sınıf Geometri ve TL / Kuruş Hesabı", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = if (isDarkTheme) Color(0xFFCBD5E1) else Color(0xFF64748B))
                    }
                }

                Card(
                    shape = RoundedCornerShape(26.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFEF3C7)),
                    border = BorderStroke(2.dp, Color(0xFFF59E0B))
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                            GeometricShapeCanvas("triangle", Modifier.size(52.dp))
                            GeometricShapeCanvas("pentagon", Modifier.size(52.dp))
                            GeometricShapeCanvas("cube", Modifier.size(52.dp))
                        }
                        Text("Şekilleri Tanı, Paraları Hesapla!", fontSize = 20.sp, fontWeight = FontWeight.Black, color = Color(0xFF78350F), textAlign = TextAlign.Center)
                        Text(
                            "Üçgen, kare, beşgen ve küpü keşfet; Türk Lirası ve kuruş hesaplarını eğlenerek çöz!",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF92400E),
                            textAlign = TextAlign.Center
                        )
                    }
                }

                Button(
                    onClick = { startGame() },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD97706)),
                    shape = buttonShape,
                    border = buttonBorder,
                    modifier = Modifier.fillMaxWidth().height(68.dp).testTag("sm_start_button")
                ) {
                    Text("📐 Oyuna Başla (10 Soru)", fontSize = 20.sp, fontWeight = FontWeight.Black, color = Color.White)
                }
            }
            return@Box
        }

        if (isFinished) {
            MathFinishCard(
                emoji = "📐🪙🏆",
                title = "Geometri ve Para Ustası!",
                subtitle = "${questions.size} sorudan $correctCount tanesini doğru bildin!",
                sessionStars = sessionStars,
                accentColor = Color(0xFFD97706),
                borderColor = Color(0xFFFBBF24),
                buttonShape = buttonShape,
                buttonBorder = buttonBorder,
                replayTag = "sm_replay_button",
                backTag = "sm_finish_back_button",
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
                tint = Color(0xFFD97706),
                speakTag = "sm_speak_button",
                onBack = { isStarted = false },
                onSpeak = { speak(currentQ.spoken) }
            )

            Card(
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(3.dp, Color(0xFFFBBF24), RoundedCornerShape(28.dp))
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(currentQ.badge, fontSize = 12.sp, fontWeight = FontWeight.Black, color = Color(0xFFB45309))
                    if (currentQ.shapeId != null) {
                        GeometricShapeCanvas(
                            shapeId = currentQ.shapeId,
                            modifier = Modifier.size(132.dp)
                        )
                    } else if (currentQ.moneyChips.isNotEmpty()) {
                        MoneyChipsRow(chips = currentQ.moneyChips)
                    }
                    Text(
                        text = currentQ.prompt,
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
                        else -> Color(0xFFD97706)
                    },
                    label = "sm_opt_$idx"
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
                            VoiceAudioManager.playCelebrationVoice(context, true, "Süper! Doğrusu ${currentQ.answer}")
                        } else {
                            streak = 0
                            lastOk = false
                            lastStars = 0
                            onPlaySound("wrong")
                            VoiceAudioManager.playCelebrationVoice(context, false, "Doğru cevap ${currentQ.answer}")
                        }
                        scope.launch { delay(550); showFeedback = true }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = bg),
                    shape = buttonShape,
                    border = buttonBorder,
                    modifier = Modifier.fillMaxWidth().heightIn(min = 66.dp).testTag("sm_option_$idx")
                ) {
                    Text(
                        text = opt,
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Black,
                        color = Color.White,
                        textAlign = TextAlign.Center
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
                    speak(questions[currentIndex].spoken)
                }
            }
        )
    }
}

@Composable
private fun GeometricShapeCanvas(shapeId: String, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cx = w / 2f
        val cy = h / 2f
        val strokeW = (size.minDimension * 0.055f).coerceAtLeast(4f)
        val stroke = Stroke(width = strokeW, join = StrokeJoin.Round, cap = StrokeCap.Round)

        when (shapeId) {
            "triangle" -> {
                val path = Path().apply {
                    moveTo(cx, h * 0.14f)
                    lineTo(w * 0.88f, h * 0.84f)
                    lineTo(w * 0.12f, h * 0.84f)
                    close()
                }
                drawPath(path, Color(0xFFFEF08A))
                drawPath(path, Color(0xFFD97706), style = stroke)
            }
            "square" -> {
                val side = size.minDimension * 0.68f
                drawRect(Color(0xFFBFDBFE), Offset(cx - side / 2f, cy - side / 2f), Size(side, side))
                drawRect(Color(0xFF1D4ED8), Offset(cx - side / 2f, cy - side / 2f), Size(side, side), style = stroke)
            }
            "rectangle" -> {
                val rw = w * 0.84f
                val rh = h * 0.48f
                drawRect(Color(0xFFBBF7D0), Offset(cx - rw / 2f, cy - rh / 2f), Size(rw, rh))
                drawRect(Color(0xFF15803D), Offset(cx - rw / 2f, cy - rh / 2f), Size(rw, rh), style = stroke)
            }
            "circle" -> {
                val r = size.minDimension * 0.36f
                drawCircle(Color(0xFFFBCFE8), radius = r, center = Offset(cx, cy))
                drawCircle(Color(0xFFBE185D), radius = r, center = Offset(cx, cy), style = stroke)
            }
            "pentagon" -> {
                val r = size.minDimension * 0.38f
                val path = Path().apply {
                    for (i in 0 until 5) {
                        val angle = Math.toRadians((i * 72.0) - 90.0)
                        val px = cx + (r * cos(angle)).toFloat()
                        val py = cy + (r * sin(angle)).toFloat()
                        if (i == 0) moveTo(px, py) else lineTo(px, py)
                    }
                    close()
                }
                drawPath(path, Color(0xFFDDD6FE))
                drawPath(path, Color(0xFF6D28D9), style = stroke)
            }
            "cube" -> {
                val s = size.minDimension * 0.46f
                val dx = s * 0.34f
                val dy = s * 0.30f
                val fx = cx - s * 0.62f
                val fy = cy - s * 0.25f

                val topFace = Path().apply {
                    moveTo(fx, fy)
                    lineTo(fx + dx, fy - dy)
                    lineTo(fx + s + dx, fy - dy)
                    lineTo(fx + s, fy)
                    close()
                }
                val sideFace = Path().apply {
                    moveTo(fx + s, fy)
                    lineTo(fx + s + dx, fy - dy)
                    lineTo(fx + s + dx, fy + s - dy)
                    lineTo(fx + s, fy + s)
                    close()
                }
                drawRect(Color(0xFF93C5FD), Offset(fx, fy), Size(s, s))
                drawPath(topFace, Color(0xFFDBEAFE))
                drawPath(sideFace, Color(0xFF60A5FA))
                drawRect(Color(0xFF1E3A8A), Offset(fx, fy), Size(s, s), style = stroke)
                drawPath(topFace, Color(0xFF1E3A8A), style = stroke)
                drawPath(sideFace, Color(0xFF1E3A8A), style = stroke)
            }
        }
    }
}

@Composable
private fun MoneyChipsRow(chips: List<Pair<Int, String>>) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth()
    ) {
        chips.forEach { (count, label) ->
            val isCoin = label.contains("kr") || label == "1 TL"
            val bg = when {
                label == "50 TL" -> Color(0xFFFED7AA)
                label == "20 TL" -> Color(0xFFBBF7D0)
                label == "10 TL" -> Color(0xFFFECACA)
                label == "5 TL" -> Color(0xFFEDE9FE)
                else -> Color(0xFFFEF08A)
            }
            val borderCol = when {
                label == "50 TL" -> Color(0xFFEA580C)
                label == "20 TL" -> Color(0xFF16A34A)
                label == "10 TL" -> Color(0xFFDC2626)
                label == "5 TL" -> Color(0xFF7C3AED)
                else -> Color(0xFFCA8A04)
            }
            Surface(
                shape = if (isCoin) CircleShape else RoundedCornerShape(10.dp),
                color = bg,
                border = BorderStroke(2.dp, borderCol)
            ) {
                Text(
                    text = if (count > 1) "${count}× $label" else label,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Black,
                    color = Color(0xFF0F172A),
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                )
            }
        }
    }
}

@Composable
internal fun GameProgressHeader(
    label: String,
    tint: Color,
    speakTag: String,
    onBack: () -> Unit,
    onSpeak: () -> Unit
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
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Geri", tint = Color(0xFF0F172A))
            }
            Text(label, fontWeight = FontWeight.Black, fontSize = 15.sp, color = Color(0xFF1E293B))
        }
        IconButton(onClick = onSpeak, modifier = Modifier.testTag(speakTag)) {
            Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = "Soruyu Dinle", tint = tint)
        }
    }
}

@Composable
internal fun MathFinishCard(
    emoji: String,
    title: String,
    subtitle: String,
    sessionStars: Int,
    accentColor: Color,
    borderColor: Color,
    buttonShape: RoundedCornerShape,
    buttonBorder: BorderStroke?,
    replayTag: String,
    backTag: String,
    onReplay: () -> Unit,
    onBack: () -> Unit
) {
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
            border = BorderStroke(3.dp, borderColor)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(emoji, fontSize = 50.sp)
                Text(title, fontSize = 24.sp, fontWeight = FontWeight.Black, color = Color(0xFF1E293B), textAlign = TextAlign.Center)
                Text(subtitle, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color(0xFF475569), textAlign = TextAlign.Center)
                Text("+$sessionStars ⭐", fontSize = 28.sp, fontWeight = FontWeight.Black, color = Color(0xFFD97706))
                Button(
                    onClick = onReplay,
                    colors = ButtonDefaults.buttonColors(containerColor = accentColor),
                    shape = buttonShape,
                    border = buttonBorder,
                    modifier = Modifier.fillMaxWidth().height(56.dp).testTag(replayTag)
                ) {
                    Icon(Icons.Default.Refresh, contentDescription = null, tint = Color.White)
                    Spacer(Modifier.width(8.dp))
                    Text("Tekrar Oyna", fontWeight = FontWeight.Black, color = Color.White)
                }
                OutlinedButton(
                    onClick = onBack,
                    shape = buttonShape,
                    modifier = Modifier.fillMaxWidth().height(50.dp).testTag(backTag)
                ) {
                    Text("Derslere Dön", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
