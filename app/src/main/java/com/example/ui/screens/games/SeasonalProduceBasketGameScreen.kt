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
import com.example.ui.screens.LocalAppDesignPalette
import com.example.ui.screens.VoiceAudioManager
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private data class SeasonalProduceItem(
    val emoji: String,
    val name: String,
    val season: String, // "WINTER" veya "SUMMER"
    val seasonLabel: String,
    val tip: String
)

private val SEASONAL_PRODUCE_POOL = listOf(
    SeasonalProduceItem(
        "🍊",
        "Portakal",
        "WINTER",
        "❄️ Kış Mevsimi",
        "Portakal ve mandalina kış mevsiminde yetişir, C vitamini ile bizi gribe karşı korur."
    ),
    SeasonalProduceItem(
        "🍉",
        "Karpuz",
        "SUMMER",
        "☀️ Yaz Mevsimi",
        "Karpuz bol sulu bir yaz meyvesidir; sıcak yaz günlerinde vücudumuzu serinletir."
    ),
    SeasonalProduceItem(
        "🥬",
        "Ispanak",
        "WINTER",
        "❄️ Kış Mevsimi",
        "Ispanak ve karnabahar kış sebzeleridir; vücudumuza güç ve demir kazandırır."
    ),
    SeasonalProduceItem(
        "🍓",
        "Çilek",
        "SUMMER",
        "☀️ Yaz Mevsimi",
        "Çilek ilkbahar sonu ve yaz aylarında güneşle tatlanan lezzetli bir meyvedir."
    ),
    SeasonalProduceItem(
        "🍅",
        "Tarla Domatesi",
        "SUMMER",
        "☀️ Yaz Mevsimi",
        "Domates, salatalık ve biber yaz güneşinde doğal olarak yetişen sebzelerdir."
    ),
    SeasonalProduceItem(
        "🍋",
        "Limon & Mandalina",
        "WINTER",
        "❄️ Kış Mevsimi",
        "Turunçgiller soğuk kış günlerinde bağışıklığımızı güçlendiren şifa kaynağıdır."
    ),
    SeasonalProduceItem(
        "🍒",
        "Kiraz",
        "SUMMER",
        "☀️ Yaz Mevsimi",
        "Kiraz ve vişne yaz mevsiminin en sevilen vitamin deposu meyveleridir."
    ),
    SeasonalProduceItem(
        "🥦",
        "Karnabahar & Brokoli",
        "WINTER",
        "❄️ Kış Mevsimi",
        "Karnabahar ve brokoli soğuk havalarda bizi hastalıklardan koruyan kış sebzeleridir."
    ),
    SeasonalProduceItem(
        "🍑",
        "Şeftali",
        "SUMMER",
        "☀️ Yaz Mevsimi",
        "Şeftali ve kayısı sıcak yaz mevsiminde olgunlaşan sulu meyvelerdir."
    ),
    SeasonalProduceItem(
        "🥕",
        "Kış Havucu & Turp",
        "WINTER",
        "❄️ Kış Mevsimi",
        "Havuç ve turp kış sofralarımızın vazgeçilmez vitamin kaynağı sebzeleridir."
    )
)

@Composable
fun SeasonalProduceBasketGameScreen(
    onAddStars: (Int) -> Unit,
    onPlaySound: (String) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val btnStyle = AppAppearanceState.getActiveButtonOption()
    val buttonShape = RoundedCornerShape(btnStyle.cornerRadius)
    DisposableEffect(Unit) {
        onDispose { VoiceAudioManager.stopAll() }
    }

    fun speak(text: String) {
        VoiceAudioManager.speakTurkishSmart(context, text)
    }

    var isStarted by remember { mutableStateOf(false) }
    var items by remember { mutableStateOf<List<SeasonalProduceItem>>(emptyList()) }
    var currentIndex by remember { mutableIntStateOf(0) }
    var pickedSeason by remember { mutableStateOf<String?>(null) }
    var winterBasketCount by remember { mutableIntStateOf(0) }
    var summerBasketCount by remember { mutableIntStateOf(0) }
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

    fun startGame() {
        onPlaySound("pop")
        val q = SEASONAL_PRODUCE_POOL.shuffled()
        items = q
        currentIndex = 0
        pickedSeason = null
        winterBasketCount = 0
        summerBasketCount = 0
        streak = 0
        sessionStars = 0
        correctCount = 0
        isFinished = false
        showFeedback = false
        isStarted = true
        if (q.isNotEmpty()) speak("${q[0].name} hangi mevsimde yetişir?")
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
                        .testTag("season_basket_back_button")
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
                        text = "Mevsim Sepeti: Meyve & Sebze",
                        fontSize = 21.sp,
                        fontWeight = FontWeight.Black,
                        color = if (isDarkTheme) Color.White else Color(0xFF1E293B)
                    )
                    Text(
                        text = "2. Sınıf Hayat Bilgisi 13-14. Hafta: Mevsiminde Beslenme",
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
                    .border(2.dp, Color(0xFFFCD34D), RoundedCornerShape(26.dp))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("🧺🍊🍉❄️☀️", fontSize = 40.sp)
                    Text(
                        text = "Meyve ve Sebzeleri Mevsiminde Ye!",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Black,
                        color = Color(0xFF78350F),
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "Ekrana gelen meyve ve sebzeleri Kış Sepeti veya Yaz Sepetine doğru yerleştir, vitamin yıldızlarını topla!",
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
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 64.dp)
                    .testTag("season_basket_start_button")
            ) {
                Text(
                    text = "🧺 Sepetleri Doldurmaya Başla (10 Ürün)",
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
                    .border(2.dp, Color(0xFFFCD34D), RoundedCornerShape(28.dp))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("🧺🏆", fontSize = 52.sp)
                    Text(
                        text = "Mevsim Manavı Ustası!",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Black,
                        color = Color(0xFF0F172A),
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "${items.size} üründen $correctCount tanesini doğru mevsim sepetine koydun!",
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
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD97706)),
                        shape = buttonShape,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 56.dp)
                            .testTag("season_basket_replay_button")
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
                            .testTag("season_basket_exit_button")
                    ) {
                        Text("Derslere Dön", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
        return
    }

    val item = items[currentIndex]
    val progress = (currentIndex + 1).toFloat() / items.size.coerceAtLeast(1).toFloat()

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
                        .testTag("season_basket_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Geri",
                        tint = Color(0xFF0F172A)
                    )
                }
                Text(
                    text = "Ürün ${currentIndex + 1} / ${items.size}  •  ⭐ $sessionStars",
                    fontWeight = FontWeight.Black,
                    fontSize = 14.sp,
                    color = Color(0xFF0F172A),
                    modifier = Modifier.weight(1f)
                )
                IconButton(
                    onClick = { speak("${item.name} hangi mevsimde yetişir?") },
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("season_basket_speak_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                        contentDescription = "Ürünü sesli oku",
                        tint = Color(0xFFD97706)
                    )
                }
            }
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp)),
                color = Color(0xFFD97706),
                trackColor = Color(0xFFFEF3C7)
            )
        }

        // Sepet Sayaçları
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFFE0F2FE)),
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.weight(1f)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "❄️ KIŞ SEPETİ",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Black,
                        color = Color(0xFF0369A1)
                    )
                    Text(
                        text = "$winterBasketCount Ürün",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Black,
                        color = Color(0xFF0C4A6E)
                    )
                }
            }
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFEF3C7)),
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.weight(1f)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "☀️ YAZ SEPETİ",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Black,
                        color = Color(0xFFB45309)
                    )
                    Text(
                        text = "$summerBasketCount Ürün",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Black,
                        color = Color(0xFF78350F)
                    )
                }
            }
        }

        // Ürün Kartı
        Card(
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            modifier = Modifier
                .fillMaxWidth()
                .border(3.dp, Color(0xFFF59E0B), RoundedCornerShape(28.dp))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "BU MEYVE / SEBZE HANGİ MEVSİMDE YETİŞİR?",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Black,
                    color = Color(0xFFD97706),
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(10.dp))
                Text(item.emoji, fontSize = 60.sp)
                Spacer(Modifier.height(6.dp))
                Text(
                    text = item.name,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Black,
                    color = Color(0xFF0F172A),
                    textAlign = TextAlign.Center
                )
            }
        }

        val seasonChoices = listOf(
            Triple("WINTER", "❄️ Kış Mevsimi Sepetine Koy", Color(0xFF0284C7)),
            Triple("SUMMER", "☀️ Yaz Mevsimi Sepetine Koy", Color(0xFFEA580C))
        )
        seasonChoices.forEachIndexed { idx, (code, label, baseColor) ->
            val isPicked = pickedSeason == code
            val isRight = code == item.season
            val bg by animateColorAsState(
                targetValue = when {
                    isPicked && isRight -> Color(0xFF10B981)
                    isPicked && !isRight -> Color(0xFFF43F5E)
                    else -> baseColor
                },
                label = "snlOpt_$idx"
            )
            Button(
                onClick = {
                    if (pickedSeason != null || showFeedback) return@Button
                    pickedSeason = code
                    if (isRight) {
                        if (code == "WINTER") winterBasketCount += 1 else summerBasketCount += 1
                        val nextS = streak + 1
                        val earned = if (nextS >= 3) 6 else 3
                        streak = nextS
                        sessionStars += earned
                        correctCount += 1
                        lastOk = true
                        lastStars = earned
                        onPlaySound("correct")
                        onAddStars(earned)
                        VoiceAudioManager.playCelebrationVoice(context, true, "Doğru! ${item.tip}")
                    } else {
                        streak = 0
                        lastOk = false
                        lastStars = 0
                        onPlaySound("wrong")
                        VoiceAudioManager.playCelebrationVoice(context, false, "Doğrusu: ${item.seasonLabel}")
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
                    .heightIn(min = 68.dp)
                    .testTag("season_basket_option_$idx")
            ) {
                Text(
                    text = label,
                    fontSize = 18.sp,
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
            wrongWord = if (pickedSeason == "WINTER") "❄️ Kış Mevsimi" else "☀️ Yaz Mevsimi",
            correctWord = "${item.name} → ${item.seasonLabel}",
            tip = item.tip,
            earnedStars = lastStars,
            wrongLabel = "SEÇİMİN",
            correctLabel = "DOĞRU MEVSİM",
            onContinue = {
                showFeedback = false
                if (currentIndex + 1 >= items.size) {
                    isFinished = true
                    onPlaySound("win")
                } else {
                    currentIndex += 1
                    pickedSeason = null
                    speak("${items[currentIndex].name} hangi mevsimde yetişir?")
                }
            }
        )
    }
}
