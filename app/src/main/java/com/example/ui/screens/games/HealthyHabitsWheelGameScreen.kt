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
import com.example.ui.screens.LocalAppDesignPalette
import com.example.ui.screens.VoiceAudioManager
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private data class HealthyHabitCase(
    val emoji: String,
    val themeTag: String,
    val causeSituation: String,
    val correctResult: String,
    val wrongResults: List<String>,
    val tip: String
)

private val HEALTHY_HABIT_CASES = listOf(
    HealthyHabitCase(
        "🥵🥤",
        "SPOR VE SAĞLIK",
        "Koşup çok terledikten hemen sonra buz gibi soğuk su içersek...",
        "...boğazımız ağrıyabilir ve hastalanabiliriz.",
        listOf("...çok hızlı koşmaya devam ederiz.", "...dişlerimiz bembeyaz parlar."),
        "Terliyken soğuk su içmek NEDEN, boğazımızın ağrıması ise SONUÇTUR."
    ),
    HealthyHabitCase(
        "🥗🍳",
        "DENGELİ BESLENME",
        "Her sabah kahvaltıda yumurta, peynir ve domates yediğimiz için...",
        "...okulda derslerimizi daha dinç dinleriz.",
        listOf("...sabah çok uykumuz gelir.", "...hiç enerjimiz kalmaz."),
        "Sağlıklı kahvaltı yapmak NEDEN, gün boyu enerjik olmak SONUÇTUR."
    ),
    HealthyHabitCase(
        "🧼🖐️",
        "KİŞİSEL HİJYEN",
        "Dışarıdan eve gelince ellerimizi sabunla 20 saniye yıkadığımız için...",
        "...mikroplardan korunup sağlıklı kalırız.",
        listOf("...ellerimiz daha çok kirlenir.", "...karnımız hemen acıkır."),
        "El yıkamak NEDEN, mikroplardan korunmak SONUÇTUR."
    ),
    HealthyHabitCase(
        "🍎💧",
        "TEMİZ GIDA",
        "Pazardan alınan meyveleri yıkamadan yersek...",
        "...üzerindeki mikroplar yüzünden karnımız ağrıyabilir.",
        listOf("...daha sağlıklı büyürüz.", "...boyumuz hemen uzar."),
        "Meyveleri yıkamamak NEDEN, karın ağrısı SONUÇTUR."
    ),
    HealthyHabitCase(
        "😴🌙",
        "DÜZENLİ UYKU",
        "Her akşam saat dokuzda uyuyup uykumuzu aldığımız için...",
        "...vücudumuz dinlenir ve zihnimiz güçlenir.",
        listOf("...sabah gözlerimizi açamayız.", "...derslerde çok yoruluruz."),
        "Erken ve düzenli uyumak NEDEN, dinç uyanmak SONUÇTUR."
    ),
    HealthyHabitCase(
        "⚽🤸",
        "SPOR ALIŞKANLIĞI",
        "Haftada üç gün açık havada spor yaptığımız için...",
        "...kaslarımız ve kemiklerimiz güçlenir.",
        listOf("...çabucak yorulup hastalanırız.", "...hiç oyun oynayamayız."),
        "Spor yapmak NEDEN, kasların ve kemiklerin güçlenmesi SONUÇTUR."
    ),
    HealthyHabitCase(
        "🍬🦷",
        "DİŞ SAĞLIĞI",
        "Çok fazla şekerli yiyecek yiyip dişlerimizi fırçalamazsak...",
        "...dişlerimiz çürümeye başlar.",
        listOf("...dişlerimiz daha sağlam olur.", "...hiç diş doktoruna gitmeyiz."),
        "Dişleri fırçalamamak NEDEN, diş çürümesi SONUÇTUR."
    ),
    HealthyHabitCase(
        "📱👀",
        "TEKNOLOJİ DENGESİ",
        "Tablet ve televizyon ekranına çok uzun süre yakından bakarsak...",
        "...gözlerimiz yorulur ve başımız ağrıyabilir.",
        listOf("...gözlerimiz daha keskin görür.", "...uykumuz hemen düzelir."),
        "Uzun süre ekrana bakmak NEDEN, göz yorgunluğu SONUÇTUR."
    ),
    HealthyHabitCase(
        "🧥🧣",
        "MEVSİM GİYİMİ",
        "Kışın soğuk havada atkı, bere ve mont giydiğimiz için...",
        "...soğuk algınlığından korunuruz.",
        listOf("...çok terleyip üşütürüz.", "...güneş çarpması yaşarız."),
        "Hava durumuna uygun giyinmek NEDEN, hastalıklardan korunmak SONUÇTUR."
    ),
    HealthyHabitCase(
        "🚰💧",
        "SU TÜKETİMİ",
        "Gün içinde yeterince temiz su içtiğimiz için...",
        "...vücudumuz susuz kalmaz ve canlı hissederiz.",
        listOf("...dudağımız kurur ve halsizleşiriz.", "...koşarken hemen yoruluruz."),
        "Yeterli su içmek NEDEN, vücudun canlı kalması SONUÇTUR."
    )
)

@Composable
fun HealthyHabitsWheelGameScreen(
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
    var cases by remember { mutableStateOf<List<HealthyHabitCase>>(emptyList()) }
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

    val heroRank = when {
        correctCount >= 8 -> "🦸 Süper Sağlık Kahramanı"
        correctCount >= 5 -> "🌟 Sağlıklı Yaşam Yıldızı"
        correctCount >= 2 -> "🏃 Enerjik Sporcu"
        else -> "🌱 Sağlık Kâşifi"
    }
    val energyProgress by animateFloatAsState(
        targetValue = (correctCount / 10f).coerceIn(0.08f, 1f),
        label = "energy"
    )

    fun startGame() {
        onPlaySound("pop")
        val picked = HEALTHY_HABIT_CASES.shuffled()
        cases = picked
        currentIndex = 0
        currentOptions = (picked[0].wrongResults + picked[0].correctResult).shuffled()
        pickedOption = null
        streak = 0
        sessionStars = 0
        correctCount = 0
        isFinished = false
        showFeedback = false
        isStarted = true
        speak(picked[0].causeSituation)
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
                        .testTag("habits_back_button")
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
                        text = "Sağlıklı Alışkanlıklar Çarkı",
                        fontSize = 21.sp,
                        fontWeight = FontWeight.Black,
                        color = if (isDarkTheme) Color.White else Color(0xFF1E293B)
                    )
                    Text(
                        text = "2. Sınıf Türkçe: Sağlık & Spor Neden-Sonuç",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isDarkTheme) Color(0xFFCBD5E1) else Color(0xFF64748B)
                    )
                }
            }

            Card(
                shape = RoundedCornerShape(26.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFD1FAE5)),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(2.dp, Color(0xFF34D399), RoundedCornerShape(26.dp))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("🎡🥗🦸", fontSize = 44.sp)
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "Sağlık Enerjini %100 Doldur!",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Black,
                        color = Color(0xFF065F46),
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "Günlük hayattaki sağlık ve spor durumlarının SONUCUNU doğru tahmin et, kahramanına süper pelerin kazandır!",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF047857),
                        textAlign = TextAlign.Center
                    )
                }
            }

            Button(
                onClick = { startGame() },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF059669)),
                shape = buttonShape,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 64.dp)
                    .testTag("habits_start_button")
            ) {
                Text(
                    text = "🎡 Çarkı Çevir ve Başla (10 Soru)",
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
                    .border(2.dp, Color(0xFF34D399), RoundedCornerShape(28.dp))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("🦸🏆", fontSize = 52.sp)
                    Text(
                        text = "Süper Sağlık Kahramanı!",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Black,
                        color = Color(0xFF0F172A),
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "Unvanın: $heroRank",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Black,
                        color = Color(0xFF047857),
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "${cases.size} sorudan $correctCount tanesini doğru bildin!",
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
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF059669)),
                        shape = buttonShape,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 56.dp)
                            .testTag("habits_replay_button")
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
                            .testTag("habits_exit_button")
                    ) {
                        Text("Derslere Dön", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
        return
    }

    val item = cases[currentIndex]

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
                .padding(horizontal = 10.dp, vertical = 6.dp)
        ) {
            IconButton(
                onClick = { isStarted = false },
                modifier = Modifier
                    .size(48.dp)
                    .testTag("habits_back_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Geri",
                    tint = Color(0xFF0F172A)
                )
            }
            Text(
                text = "Soru ${currentIndex + 1} / ${cases.size}  •  ⭐ $sessionStars",
                fontWeight = FontWeight.Black,
                fontSize = 14.sp,
                color = Color(0xFF0F172A),
                modifier = Modifier.weight(1f)
            )
            IconButton(
                onClick = { speak(item.causeSituation) },
                modifier = Modifier
                    .size(48.dp)
                    .testTag("habits_speak_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                    contentDescription = "Soruyu sesli oku",
                    tint = Color(0xFF059669)
                )
            }
        }

        // Sağlık Enerjisi ve Kahraman Seviyesi
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF064E3B)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = heroRank,
                        color = Color(0xFF6EE7B7),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Black
                    )
                    Text(
                        text = "⚡ %${(energyProgress * 100).toInt()} Enerji",
                        color = Color(0xFFFDE047),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Black
                    )
                }
                Spacer(Modifier.height(8.dp))
                LinearProgressIndicator(
                    progress = { energyProgress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .clip(RoundedCornerShape(5.dp)),
                    color = Color(0xFF10B981),
                    trackColor = Color(0xFF065F46)
                )
            }
        }

        // Neden Durumu Kartı
        Card(
            shape = RoundedCornerShape(26.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            modifier = Modifier
                .fillMaxWidth()
                .border(3.dp, Color(0xFF10B981), RoundedCornerShape(26.dp))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "${item.emoji}  ${item.themeTag} (NEDEN)",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Black,
                    color = Color(0xFF059669)
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = item.causeSituation,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Black,
                    color = Color(0xFF0F172A),
                    textAlign = TextAlign.Center
                )
            }
        }

        // Sonuç Seçenekleri
        currentOptions.forEachIndexed { optIdx, opt ->
            val isPicked = pickedOption == opt
            val isRight = opt == item.correctResult
            val bg by animateColorAsState(
                targetValue = when {
                    isPicked && isRight -> Color(0xFF10B981)
                    isPicked && !isRight -> Color(0xFFF43F5E)
                    else -> Color(0xFF059669)
                },
                label = "hhwOpt_$optIdx"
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
                        speak("${item.causeSituation} ${item.correctResult}")
                    } else {
                        streak = 0
                        lastOk = false
                        lastStars = 0
                        onPlaySound("wrong")
                        VoiceAudioManager.playCelebrationVoice(context, false, "Doğru sonuç: ${item.correctResult}")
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
                    .testTag("habits_option_$optIdx")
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
            correctWord = "${item.causeSituation} ${item.correctResult}",
            tip = item.tip,
            earnedStars = lastStars,
            wrongLabel = "SEÇİMİN",
            correctLabel = "DOĞRU SONUÇ",
            onContinue = {
                showFeedback = false
                if (currentIndex + 1 >= cases.size) {
                    isFinished = true
                    onPlaySound("win")
                } else {
                    currentIndex += 1
                    pickedOption = null
                    currentOptions = (
                        cases[currentIndex].wrongResults +
                            cases[currentIndex].correctResult
                        ).shuffled()
                    speak(cases[currentIndex].causeSituation)
                }
            }
        )
    }
}
