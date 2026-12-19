package com.example.ui.screens.games

import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
import androidx.compose.material3.HorizontalDivider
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

private data class OwlCaseQuestion(
    val caseTitle: String,
    val story: String,
    val questionType: String,
    val question: String,
    val answer: String,
    val options: List<String>,
    val tip: String
)

private val OWL_5N1K_CASES = listOf(
    OwlCaseQuestion(
        "Vaka 1: Kayıp Kırmızı Top",
        "Minik Ece sabah güneş doğarken bahçede kırmızı topuyla oynuyordu. Top çalıların arasına yuvarlanınca Ece onu aramaya başladı.",
        "NEREDE?",
        "Ece kırmızı topuyla NEREDE oynuyordu?",
        "Bahçede",
        listOf("Bahçede", "Okul bahçesinde", "Mutfakta"),
        "Hikâyede 'bahçede kırmızı topuyla oynuyordu' denildiği için yer BAHÇEDE'dir."
    ),
    OwlCaseQuestion(
        "Vaka 2: Şemsiye Gizemi",
        "Kerem akşamüzeri dışarı çıkarken gökyüzünde kara bulutlar gördü. Islanmamak için çantasına mavi şemsiyesini koydu.",
        "NİÇİN?",
        "Kerem çantasına NİÇİN şemsiye koydu?",
        "Islanmamak için",
        listOf("Islanmamak için", "Oyun oynamak için", "Hava çok sıcak olduğu için"),
        "NİÇİN sorusu olayın nedenini sorar: Kerem ıslanmamak için şemsiye aldı."
    ),
    OwlCaseQuestion(
        "Vaka 3: Kütüphane Ziyareti",
        "Zeynep cumartesi öğleden sonra dedesiyle birlikte şehir kütüphanesine gitti. Orada hayvanlarla ilgili resimli bir kitap okudu.",
        "NE ZAMAN?",
        "Zeynep kütüphaneye NE ZAMAN gitti?",
        "Cumartesi öğleden sonra",
        listOf("Cumartesi öğleden sonra", "Pazartesi sabahı", "Gece yarısı"),
        "NE ZAMAN sorusu olayın zamanını bildirir: Cumartesi öğleden sonra."
    ),
    OwlCaseQuestion(
        "Vaka 4: Küçük Fırıncı",
        "Mert pazar sabahı annesine yardım etmek istedi. Un ve sütü dikkatlice karıştırarak mis gibi kurabiyeler yaptı.",
        "KİM?",
        "Annesine yardım ederek kurabiyeleri KİM yaptı?",
        "Mert",
        listOf("Mert", "Dedesi", "Öğretmeni"),
        "KİM sorusu işi yapan kişiyi sorar: Kurabiyeleri yapan kişi Mert'tir."
    ),
    OwlCaseQuestion(
        "Vaka 5: Yaralı Kuş",
        "Elif parkta yürürken kanadı incinmiş minik bir serçe buldu. Serçeyi yumuşak bir kutuya koyarak hemen veterinere götürdü.",
        "NASIL?",
        "Elif serçeyi veterinere NASIL götürdü?",
        "Yumuşak bir kutuya koyarak",
        listOf("Yumuşak bir kutuya koyarak", "Cebine saklayarak", "Bisiklet sepetinde açıkta"),
        "NASIL sorusu işin yapılış şeklini sorar: Yumuşak bir kutuya koyarak."
    ),
    OwlCaseQuestion(
        "Vaka 6: Yıldızlı Gece",
        "Ali gece yatmadan önce pencereden gökyüzüne baktı. Parlak bir yıldızın kaydığını görünce çok sevindi.",
        "NE?",
        "Ali gökyüzünde NE gördü?",
        "Parlak bir yıldızın kaydığını",
        listOf("Parlak bir yıldızın kaydığını", "Kocaman bir uçurtma", "Yağmur bulutları"),
        "NE sorusu görülen veya yapılan şeyi sorar: Parlak bir yıldızın kayması."
    ),
    OwlCaseQuestion(
        "Vaka 7: Orman Yürüyüşü",
        "Öğretmenimiz ilkbahar mevsiminde bizi orman gezisine götürdü. Hep birlikte renkli kelebekleri inceledik.",
        "NE ZAMAN?",
        "Öğretmen öğrencileri orman gezisine NE ZAMAN götürdü?",
        "İlkbahar mevsiminde",
        listOf("İlkbahar mevsiminde", "Kış tatilinde", "Gece vaktinde"),
        "Olayın zamanı hikâyenin başında 'ilkbahar mevsiminde' olarak belirtilmiştir."
    ),
    OwlCaseQuestion(
        "Vaka 8: Diş Sağlığı",
        "Can her akşam uyumadan önce dişlerini iki dakika boyunca fırçalar. Bu sayede dişleri inci gibi bembeyaz kalır.",
        "NİÇİN?",
        "Can'ın dişleri NİÇİN inci gibi bembeyaz kalır?",
        "Her akşam dişlerini fırçaladığı için",
        listOf("Her akşam dişlerini fırçaladığı için", "Çok şeker yediği için", "Hiç su içmediği için"),
        "Dişlerin beyaz kalmasının nedeni her akşam düzenli fırçalanmasıdır."
    )
)

@Composable
fun DetectiveOwl5N1KGameScreen(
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
    var cases by remember { mutableStateOf<List<OwlCaseQuestion>>(emptyList()) }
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
        if (showFeedback) {
            showFeedback = false
        } else if (isStarted && !isFinished) {
            isStarted = false
        } else {
            onBack()
        }
    }

    val badgeRank = when {
        correctCount >= 7 -> "💎 Elmas Başdedektif Rozeti"
        correctCount >= 5 -> "🥇 Altın Dedektif Rozeti"
        correctCount >= 2 -> "🥈 Gümüş Dedektif Rozeti"
        else -> "🥉 Çırak Dedektif Rozeti"
    }

    val inf = rememberInfiniteTransition(label = "owlPulse")
    val glassScale by inf.animateFloat(
        initialValue = 0.95f,
        targetValue = 1.07f,
        animationSpec = infiniteRepeatable(
            animation = tween(850, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glass"
    )

    fun startGame() {
        onPlaySound("pop")
        val picked = OWL_5N1K_CASES.shuffled()
        cases = picked
        currentIndex = 0
        currentOptions = picked[0].options.shuffled()
        pickedOption = null
        streak = 0
        sessionStars = 0
        correctCount = 0
        isFinished = false
        showFeedback = false
        isStarted = true
        speak("${picked[0].story} ${picked[0].question}")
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
                        .testTag("owl_back_button")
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
                        text = "Dedektif Baykuş: 5N1K",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Black,
                        color = if (isDarkTheme) Color.White else Color(0xFF1E293B)
                    )
                    Text(
                        text = "2. Sınıf Türkçe: Kim, Ne, Nerede, Ne Zaman, Nasıl, Niçin",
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
                    .border(2.dp, Color(0xFFF59E0B), RoundedCornerShape(26.dp))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("🦉🔍💎", fontSize = 44.sp)
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "Büyütecini Al, Gizemi Çöz!",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Black,
                        color = Color(0xFF78350F),
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "Kısa hikâyeleri dikkatlice oku ve dinle; Dedektif Baykuş'un 5N1K sorularını bilerek rozetini Elmas seviyesine yükselt!",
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
                    .testTag("owl_start_button")
            ) {
                Text(
                    text = "🔍 Soruşturmayı Başlat (8 Vaka)",
                    fontSize = 19.sp,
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
                    .border(2.dp, Color(0xFFF59E0B), RoundedCornerShape(28.dp))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("🦉🏆", fontSize = 52.sp)
                    Text(
                        text = "Tüm Gizemler Çözüldü!",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Black,
                        color = Color(0xFF0F172A),
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "Kazandığın Unvan: $badgeRank",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Black,
                        color = Color(0xFFB45309),
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "${cases.size} vakadan $correctCount tanesini doğru çözdün!",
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
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD97706)),
                        shape = buttonShape,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 56.dp)
                            .testTag("owl_replay_button")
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
                            .testTag("owl_exit_button")
                    ) {
                        Text("Derslere Dön", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
        return
    }

    val item = cases[currentIndex]
    val progress = (currentIndex + 1).toFloat() / cases.size.coerceAtLeast(1).toFloat()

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
                        .testTag("owl_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Geri",
                        tint = Color(0xFF0F172A)
                    )
                }
                Text(
                    text = "Vaka ${currentIndex + 1} / ${cases.size}  •  ⭐ $sessionStars",
                    fontWeight = FontWeight.Black,
                    fontSize = 14.sp,
                    color = Color(0xFF0F172A),
                    modifier = Modifier.weight(1f)
                )
                IconButton(
                    onClick = { speak("${item.story} ${item.question}") },
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("owl_speak_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                        contentDescription = "Vakayı ve soruyu sesli oku",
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

        // Rozet ve Büyüteç Başlığı
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFFFFBEB)),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.5.dp, Color(0xFFFCD34D), RoundedCornerShape(20.dp))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = badgeRank,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Black,
                    color = Color(0xFF92400E)
                )
                Text(
                    text = "🦉🔍",
                    fontSize = 26.sp,
                    modifier = Modifier.scale(glassScale)
                )
            }
        }

        // Hikâye ve Soru Kartı
        Card(
            shape = RoundedCornerShape(26.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            modifier = Modifier
                .fillMaxWidth()
                .border(3.dp, Color(0xFFF59E0B), RoundedCornerShape(26.dp))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "📁 ${item.caseTitle}  •  [${item.questionType}]",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Black,
                    color = Color(0xFFD97706)
                )
                Text(
                    text = item.story,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color(0xFF334155),
                    lineHeight = 23.sp
                )
                HorizontalDivider(color = Color(0xFFFEF3C7))
                Text(
                    text = "🔍 ${item.question}",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Black,
                    color = Color(0xFF0F172A)
                )
            }
        }

        currentOptions.forEachIndexed { optIdx, opt ->
            val isPicked = pickedOption == opt
            val isRight = opt == item.answer
            val bg by animateColorAsState(
                targetValue = when {
                    isPicked && isRight -> Color(0xFF10B981)
                    isPicked && !isRight -> Color(0xFFF43F5E)
                    else -> Color(0xFFD97706)
                },
                label = "owlOpt_$optIdx"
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
                        VoiceAudioManager.playCelebrationVoice(context, true, "Gizem çözüldü! Cevap ${item.answer}")
                    } else {
                        streak = 0
                        lastOk = false
                        lastStars = 0
                        onPlaySound("wrong")
                        VoiceAudioManager.playCelebrationVoice(context, false, "Doğru ipucu: ${item.answer}")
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
                    .testTag("owl_option_$optIdx")
            ) {
                Text(
                    text = opt,
                    fontSize = 17.sp,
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
            correctWord = item.answer,
            tip = item.tip,
            earnedStars = lastStars,
            wrongLabel = "SEÇİMİN",
            correctLabel = "DOĞRU CEVAP",
            onContinue = {
                showFeedback = false
                if (currentIndex + 1 >= cases.size) {
                    isFinished = true
                    onPlaySound("win")
                } else {
                    currentIndex += 1
                    pickedOption = null
                    currentOptions = cases[currentIndex].options.shuffled()
                    speak("${cases[currentIndex].story} ${cases[currentIndex].question}")
                }
            }
        )
    }
}
