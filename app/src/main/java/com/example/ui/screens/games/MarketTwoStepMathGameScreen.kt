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

private data class MarketProblemItem(
    val emoji: String,
    val shopTag: String,
    val problemText: String,
    val stepHint: String,
    val answer: Int,
    val options: List<Int>,
    val tip: String
)

private val MARKET_TWO_STEP_PROBLEMS = listOf(
    MarketProblemItem(
        "🍎🧺",
        "MANAV TEZGÂHI",
        "Sepette 24 kırmızı elma vardı. Manav 12 elma daha ekledi. Sonra 9 elma satıldı. Sepette kaç elma kaldı?",
        "1. Adım: 24 + 12 = 36  ➡️  2. Adım: 36 - 9 = ?",
        27,
        listOf(27, 36, 19),
        "Önce elmaları topladık (24 + 12 = 36), sonra satılanları çıkardık (36 - 9 = 27)."
    ),
    MarketProblemItem(
        "✏️📓",
        "KIRTASİYE DÜKKÂNI",
        "Zeynep'in 45 TL parası vardı. 15 TL'ye boya kalemi, 10 TL'ye defter aldı. Zeynep'in kaç TL parası kaldı?",
        "1. Adım: 15 + 10 = 25 TL harcadı  ➡️  2. Adım: 45 - 25 = ?",
        20,
        listOf(20, 30, 15),
        "Toplam harcanan para 15 + 10 = 25 TL. Kalan para: 45 - 25 = 20 TL."
    ),
    MarketProblemItem(
        "🥐🥖",
        "SICAK FIRIN",
        "Fırıncı sabah 32 simit pişirdi. Öğleden sonra 18 simit daha pişirdi. Gün sonunda 40 simit satıldığına göre kaç simit kaldı?",
        "1. Adım: 32 + 18 = 50 simit  ➡️  2. Adım: 50 - 40 = ?",
        10,
        listOf(10, 20, 15),
        "Toplam 32 + 18 = 50 simit yapıldı; 40 tanesi satılınca 10 simit kaldı."
    ),
    MarketProblemItem(
        "🚌👧",
        "OKUL SERVİSİ",
        "Okul servisinde 18 öğrenci vardı. İlk durakta 7 öğrenci bindi, ikinci durakta 5 öğrenci indi. Serviste kaç öğrenci oldu?",
        "1. Adım: 18 + 7 = 25  ➡️  2. Adım: 25 - 5 = ?",
        20,
        listOf(20, 25, 16),
        "Binenleri ekledik (18 + 7 = 25), inenleri çıkardık (25 - 5 = 20)."
    ),
    MarketProblemItem(
        "🎈🎉",
        "OYUNCAKÇI",
        "Kerem'in 28 misketi vardı. Abisi ona 14 misket verdi. Kerem 12 misketini kardeşine verince kaç misketi kaldı?",
        "1. Adım: 28 + 14 = 42  ➡️  2. Adım: 42 - 12 = ?",
        30,
        listOf(30, 32, 26),
        "Önce 28 + 14 = 42 misket oldu; 12 tanesini verince 42 - 12 = 30 misket kaldı."
    ),
    MarketProblemItem(
        "🍓🍒",
        "ÇİLEK BAHÇESİ",
        "Ayşe bahçeden 19 çilek, kardeşi Ali ise 16 çilek topladı. İkisi birlikte topladıkları çileklerin 15 tanesini yediler. Kaç çilek kaldı?",
        "1. Adım: 19 + 16 = 35  ➡️  2. Adım: 35 - 15 = ?",
        20,
        listOf(20, 25, 15),
        "İkisi toplam 19 + 16 = 35 çilek topladı; 15 tanesi yenince 20 çilek kaldı."
    ),
    MarketProblemItem(
        "📚📖",
        "SINIF KİTAPLIĞI",
        "Kitaplığımızda 50 hikâye kitabı vardı. Öğrenciler önce 14 kitap, sonra 11 kitap ödünç aldı. Kitaplıkta kaç kitap kaldı?",
        "1. Adım: 14 + 11 = 25 kitap alındı  ➡️  2. Adım: 50 - 25 = ?",
        25,
        listOf(25, 35, 36),
        "Ödünç alınan toplam kitap: 14 + 11 = 25. Kalan kitap: 50 - 25 = 25."
    ),
    MarketProblemItem(
        "🌻🌳",
        "DOĞA PARKI",
        "Parka sabah 23 fidan, öğleden sonra 17 fidan dikildi. Ertesi gün 15 fidan daha dikildi. Toplam kaç fidan dikildi?",
        "1. Adım: 23 + 17 = 40  ➡️  2. Adım: 40 + 15 = ?",
        55,
        listOf(55, 45, 50),
        "Üç grubu sırayla topladık: 23 + 17 = 40, 40 + 15 = 55 fidan."
    ),
    MarketProblemItem(
        "🍊🍋",
        "VİTAMİN PAZARI",
        "Kasada 60 portakal vardı. Sabah 22 portakal, öğlen 18 portakal satıldı. Kasada kaç portakal kaldı?",
        "1. Adım: 22 + 18 = 40 satıldı  ➡️  2. Adım: 60 - 40 = ?",
        20,
        listOf(20, 30, 18),
        "Toplam 22 + 18 = 40 portakal satıldı; 60 - 40 = 20 portakal kaldı."
    ),
    MarketProblemItem(
        "🧸🚗",
        "KUMBARA",
        "Mert kumbarasına pazartesi 25 TL, salı 15 TL attı. Çarşamba günü 12 TL harcadı. Kumbarada kaç TL kaldı?",
        "1. Adım: 25 + 15 = 40 TL  ➡️  2. Adım: 40 - 12 = ?",
        28,
        listOf(28, 32, 22),
        "Kumbarada 25 + 15 = 40 TL birikti; 12 TL harcanınca 40 - 12 = 28 TL kaldı."
    )
)

@Composable
fun MarketTwoStepMathGameScreen(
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
    var questions by remember { mutableStateOf<List<MarketProblemItem>>(emptyList()) }
    var currentIndex by remember { mutableIntStateOf(0) }
    var showHint by remember { mutableStateOf(false) }
    var pickedOption by remember { mutableStateOf<Int?>(null) }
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
        val q = MARKET_TWO_STEP_PROBLEMS.shuffled()
        questions = q
        currentIndex = 0
        showHint = false
        pickedOption = null
        streak = 0
        sessionStars = 0
        correctCount = 0
        isFinished = false
        showFeedback = false
        isStarted = true
        if (q.isNotEmpty()) {
            VoiceAudioManager.speakTurkishSmart(context, q[0].problemText)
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
                        .testTag("market_back_button")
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
                        text = "Pazar Sepeti: 2 Adımlı Problemler",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Black,
                        color = if (isDarkTheme) Color.White else Color(0xFF1E293B)
                    )
                    Text(
                        text = "2. Sınıf Matematik 13-14. Hafta: Problem Çözme",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isDarkTheme) Color(0xFFCBD5E1) else Color(0xFF64748B)
                    )
                }
            }

            Card(
                shape = RoundedCornerShape(26.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFDBEAFE)),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(2.5.dp, Color(0xFF60A5FA), RoundedCornerShape(26.dp))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("🧺🍎✏️🚌", fontSize = 42.sp)
                    Text(
                        text = "Adım Adım Düşün, Problemi Çöz!",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Black,
                        color = Color(0xFF1E3A8A),
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "Manav, fırın ve okul servisi hikâyelerini dikkatlice oku; önce 1. işlemi, sonra 2. işlemi yaparak doğru sonuca ulaş!",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1D4ED8),
                        textAlign = TextAlign.Center
                    )
                }
            }

            Button(
                onClick = { startGame() },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2563EB)),
                shape = buttonShape,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 68.dp)
                    .testTag("market_start_button")
            ) {
                Text(
                    text = "🧺 Alışverişe Başla (10 Problem)",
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
                    .border(2.5.dp, Color(0xFF3B82F6), RoundedCornerShape(28.dp))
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
                        text = "Problem Çözme Şampiyonu!",
                        fontSize = 23.sp,
                        fontWeight = FontWeight.Black,
                        color = Color(0xFF0F172A),
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "${questions.size} problemden $correctCount tanesini doğru çözdün!",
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
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2563EB)),
                        shape = buttonShape,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 56.dp)
                            .testTag("market_replay_button")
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
                            .testTag("market_finish_back_button")
                    ) {
                        Text("Derslere Dön", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
        return
    }

    val q = questions[currentIndex]
    val shuffledOptions = remember(currentIndex, questions) { q.options.shuffled() }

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
                modifier = Modifier.testTag("market_play_back_button")
            ) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Geri", tint = Color(0xFF0F172A))
            }
            Text(
                text = "Problem ${currentIndex + 1} / ${questions.size}  •  ⭐ $sessionStars",
                fontWeight = FontWeight.Black,
                fontSize = 14.sp,
                color = Color(0xFF0F172A),
                modifier = Modifier.weight(1f)
            )
            IconButton(
                onClick = {
                    onPlaySound("pop")
                    VoiceAudioManager.speakTurkishSmart(context, q.problemText)
                },
                modifier = Modifier.testTag("market_speak_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                    contentDescription = "Problemi Sesli Oku",
                    tint = Color(0xFF2563EB)
                )
            }
        }

        LinearProgressIndicator(
            progress = { (currentIndex + 1).toFloat() / questions.size.toFloat() },
            color = Color(0xFF2563EB),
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
                .border(3.dp, Color(0xFF3B82F6), RoundedCornerShape(26.dp))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "${q.emoji}  ${q.shopTag}",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Black,
                    color = Color(0xFF1D4ED8)
                )
                Text(
                    text = q.problemText,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF0F172A),
                    textAlign = TextAlign.Center,
                    lineHeight = 24.sp
                )
                if (!showHint) {
                    OutlinedButton(
                        onClick = {
                            onPlaySound("pop")
                            showHint = true
                        },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("market_hint_button")
                    ) {
                        Text(
                            text = "💡 Adım Adım İpucu Göster",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Black
                        )
                    }
                } else {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFFEFF6FF)
                    ) {
                        Text(
                            text = q.stepHint,
                            modifier = Modifier.padding(10.dp),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Black,
                            color = Color(0xFF1E40AF),
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }

        shuffledOptions.forEachIndexed { optIdx, opt ->
            val isPicked = pickedOption == opt
            val isRight = opt == q.answer
            val bg by animateColorAsState(
                targetValue = when {
                    isPicked && isRight -> Color(0xFF10B981)
                    isPicked && !isRight -> Color(0xFFF43F5E)
                    else -> Color(0xFF2563EB)
                },
                label = "mktOpt_$optIdx"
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
                        VoiceAudioManager.playCelebrationVoice(context, true, "Harika! Cevap ${q.answer}")
                    } else {
                        streak = 0
                        lastOk = false
                        lastStars = 0
                        onPlaySound("wrong")
                        VoiceAudioManager.playCelebrationVoice(context, false, "Doğru cevap ${q.answer}")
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
                    .testTag("market_option_$optIdx")
            ) {
                Text(
                    text = "🧺 $opt",
                    fontSize = 25.sp,
                    fontWeight = FontWeight.Black,
                    color = Color.White
                )
            }
        }
    }

    if (showFeedback) {
        FeedbackModal(
            isOpen = true,
            isCorrect = lastOk,
            wrongWord = pickedOption?.toString() ?: "",
            correctWord = q.answer.toString(),
            tip = q.tip,
            earnedStars = lastStars,
            wrongLabel = "SEÇİMİN",
            correctLabel = "DOĞRU SONUÇ",
            onContinue = {
                showFeedback = false
                if (currentIndex + 1 >= questions.size) {
                    isFinished = true
                    onPlaySound("win")
                    VoiceAudioManager.playHumanVoice(
                        context,
                        "voice_win_game",
                        "Harikasın! Problem çözme şampiyonu oldun!"
                    )
                } else {
                    currentIndex += 1
                    showHint = false
                    pickedOption = null
                    VoiceAudioManager.speakTurkishSmart(context, questions[currentIndex].problemText)
                }
            }
        )
    }
}
