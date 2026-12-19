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

private data class HygieneSavingScene(
    val emoji: String,
    val category: String,
    val sceneText: String,
    val isGoodHabit: Boolean,
    val tip: String
)

private val HYGIENE_SAVING_SCENES = listOf(
    HygieneSavingScene(
        "🚰🪥",
        "SU TASARRUFU",
        "Kerem dişlerini fırçalarken su boşa akmasın diye musluğu kapattı.",
        true,
        "Diş fırçalarken musluğu kapatmak her seferinde kovalarca temiz su tasarrufu sağlar."
    ),
    HygieneSavingScene(
        "💡☀️",
        "ELEKTRİK TASARRUFU",
        "Teneffüse çıkarken güneşli ve aydınlık olan sınıfın lambalarını açık bıraktılar.",
        false,
        "Sınıftan veya odadan çıkarken gereksiz yanan ışıkları mutlaka kapatmalıyız."
    ),
    HygieneSavingScene(
        "🧼👐",
        "KİŞİSEL BAKIM",
        "Elif oyun parkından eve gelince ellerini su ve sabunla en az 20 saniye yıkadı.",
        true,
        "Sabunla el yıkamak mikropları uzaklaştırır ve bizi hastalıklardan korur."
    ),
    HygieneSavingScene(
        "📓✈️",
        "KÂĞIT VE AĞAÇ TASARRUFU",
        "Mert defterinin temiz sayfalarını koparıp kâğıt uçak yaparak çöpe attı.",
        false,
        "Kâğıtlar ağaçlardan üretilir; defterlerimizi özenli ve tasarruflu kullanmalıyız."
    ),
    HygieneSavingScene(
        "🚿⏱️",
        "SU TASARRUFU",
        "Zeynep banyo yaparken suyu gereksiz yere uzun süre açık bırakmadan yıkandı.",
        true,
        "Suyu tasarruflu kullanmak doğadaki tüm canlıların yaşamını korur."
    ),
    HygieneSavingScene(
        "🍞🗑️",
        "EKMEK VE GIDA TASARRUFU",
        "Can tabağına yiyebileceğinden çok fazla yemek aldı ve yarısını çöpe döktü.",
        false,
        "Tabağımıza yiyebileceğimiz kadar yemek almalı, ekmeğimizi ve gıdalarımızı israf etmemeliyiz."
    ),
    HygieneSavingScene(
        "🔧💧",
        "DUYARLI VATANDAŞLIK",
        "Okul tuvaletinde damlatan bir musluk gören Ayşe hemen nöbetçi öğretmene haber verdi.",
        true,
        "Bozuk muslukları büyüklere bildirmek tonlarca suyun boşa akmasını önler."
    ),
    HygieneSavingScene(
        "❄️🪟",
        "ISI TASARRUFU",
        "Kışın kaloriferler yanarken sınıftaki pencereyi sonuna kadar açık unuttular.",
        false,
        "Kışın pencereleri uzun süre açık bırakmak ısının dışarı kaçmasına ve enerji israfına yol açar."
    ),
    HygieneSavingScene(
        "💇‍♂️💅",
        "KİŞİSEL HİJYEN",
        "Ali tırnaklarını düzenli keser ve her akşam saçlarını tarayarak temiz tutar.",
        true,
        "Tırnak ve saç temizliği kişisel bakımımızın en önemli parçasıdır."
    ),
    HygieneSavingScene(
        "🧴🫧",
        "TEMİZLİK MALZEMESİ TASARRUFU",
        "Ellerini yıkarken bir damla sıvı sabun yeterli olmasına rağmen şişeye beş kez bastı.",
        false,
        "Sabun ve temizlik malzemelerini gereğinden fazla kullanmak hem israftır hem de suları kirletir."
    )
)

@Composable
fun HygieneSavingHeroGameScreen(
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
    var scenes by remember { mutableStateOf<List<HygieneSavingScene>>(emptyList()) }
    var currentIndex by remember { mutableIntStateOf(0) }
    var pickedAnswer by remember { mutableStateOf<Boolean?>(null) }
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

    val ecoProgress by animateFloatAsState(
        targetValue = (correctCount / 10f).coerceIn(0.08f, 1f),
        label = "ecoProg"
    )

    fun startGame() {
        onPlaySound("pop")
        val q = HYGIENE_SAVING_SCENES.shuffled()
        scenes = q
        currentIndex = 0
        pickedAnswer = null
        streak = 0
        sessionStars = 0
        correctCount = 0
        isFinished = false
        showFeedback = false
        isStarted = true
        if (q.isNotEmpty()) speak(q[0].sceneText)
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
                        .testTag("hygiene_back_button")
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
                        text = "Temizlik & Tasarruf Kahramanı",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Black,
                        color = if (isDarkTheme) Color.White else Color(0xFF1E293B)
                    )
                    Text(
                        text = "2. Sınıf Hayat Bilgisi 13-14. Hafta: Kişisel Bakım & Tasarruf",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isDarkTheme) Color(0xFFCBD5E1) else Color(0xFF64748B)
                    )
                }
            }

            Card(
                shape = RoundedCornerShape(26.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFE0F2FE)),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(2.dp, Color(0xFF38BDF8), RoundedCornerShape(26.dp))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("💧💡🧼🌍", fontSize = 42.sp)
                    Text(
                        text = "Dünyamızı ve Sağlığımızı Koru!",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Black,
                        color = Color(0xFF0C4A6E),
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "Evde ve okulda yapılan davranışları incele; 'Doğru & Tasarruflu' mu yoksa 'Hatalı & İsraf' mı karar ver!",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF0369A1),
                        textAlign = TextAlign.Center
                    )
                }
            }

            Button(
                onClick = { startGame() },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0284C7)),
                shape = buttonShape,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 64.dp)
                    .testTag("hygiene_start_button")
            ) {
                Text(
                    text = "🌍 Göreve Başla (10 Sahne)",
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
                    .border(2.dp, Color(0xFF38BDF8), RoundedCornerShape(28.dp))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("🌍🏆", fontSize = 52.sp)
                    Text(
                        text = "Doğa Dostu Tasarruf Kahramanı!",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Black,
                        color = Color(0xFF0F172A),
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "${scenes.size} sahneden $correctCount tanesine doğru karar verdin!",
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
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0284C7)),
                        shape = buttonShape,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 56.dp)
                            .testTag("hygiene_replay_button")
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
                            .testTag("hygiene_exit_button")
                    ) {
                        Text("Derslere Dön", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
        return
    }

    val scene = scenes[currentIndex]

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
                    .testTag("hygiene_back_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Geri",
                    tint = Color(0xFF0F172A)
                )
            }
            Text(
                text = "Sahne ${currentIndex + 1} / ${scenes.size}  •  ⭐ $sessionStars",
                fontWeight = FontWeight.Black,
                fontSize = 14.sp,
                color = Color(0xFF0F172A),
                modifier = Modifier.weight(1f)
            )
            IconButton(
                onClick = { speak(scene.sceneText) },
                modifier = Modifier
                    .size(48.dp)
                    .testTag("hygiene_speak_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                    contentDescription = "Sahneyi sesli oku",
                    tint = Color(0xFF0284C7)
                )
            }
        }

        // Dünya & Tasarruf Sayacı
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF064E3B)),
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
                        text = "🌍 Doğa & Tasarruf Koruma",
                        color = Color(0xFF6EE7B7),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Black
                    )
                    Text(
                        text = "%${(ecoProgress * 100).toInt()}",
                        color = Color(0xFFFDE047),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Black
                    )
                }
                Spacer(Modifier.height(6.dp))
                LinearProgressIndicator(
                    progress = { ecoProgress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .clip(RoundedCornerShape(5.dp)),
                    color = Color(0xFF10B981),
                    trackColor = Color(0xFF065F46)
                )
            }
        }

        // Sahne Kartı
        Card(
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            modifier = Modifier
                .fillMaxWidth()
                .border(3.dp, Color(0xFF38BDF8), RoundedCornerShape(28.dp))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = scene.category,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Black,
                    color = Color(0xFF0284C7),
                    textAlign = TextAlign.Center
                )
                Text(scene.emoji, fontSize = 54.sp)
                Text(
                    text = scene.sceneText,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Black,
                    color = Color(0xFF0F172A),
                    textAlign = TextAlign.Center,
                    lineHeight = 25.sp
                )
            }
        }

        val choices = listOf(
            Triple(true, "✅ Doğru ve Tasarruflu Davranış", Color(0xFF16A34A)),
            Triple(false, "❌ Hatalı ve İsraf Eden Davranış", Color(0xFFDC2626))
        )
        choices.forEachIndexed { idx, (value, label, baseColor) ->
            val isPicked = pickedAnswer == value
            val isRight = value == scene.isGoodHabit
            val bg by animateColorAsState(
                targetValue = when {
                    isPicked && isRight -> Color(0xFF10B981)
                    isPicked && !isRight -> Color(0xFFF43F5E)
                    else -> baseColor
                },
                label = "hygOpt_$idx"
            )
            Button(
                onClick = {
                    if (pickedAnswer != null || showFeedback) return@Button
                    pickedAnswer = value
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
                        VoiceAudioManager.playCelebrationVoice(context, true, "Harika karar! ${scene.tip}")
                    } else {
                        streak = 0
                        lastOk = false
                        lastStars = 0
                        onPlaySound("wrong")
                        VoiceAudioManager.playCelebrationVoice(context, false, scene.tip)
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
                    .testTag("hygiene_option_$idx")
            ) {
                Text(
                    text = label,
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
            wrongWord = if (pickedAnswer == true) "✅ Doğru Davranış" else "❌ Hatalı Davranış",
            correctWord = if (scene.isGoodHabit) {
                "✅ Doğru ve Tasarruflu Davranış"
            } else {
                "❌ Hatalı ve İsraf Eden Davranış"
            },
            tip = scene.tip,
            earnedStars = lastStars,
            wrongLabel = "KARARIN",
            correctLabel = "DOĞRU DEĞERLENDİRME",
            onContinue = {
                showFeedback = false
                if (currentIndex + 1 >= scenes.size) {
                    isFinished = true
                    onPlaySound("win")
                } else {
                    currentIndex += 1
                    pickedAnswer = null
                    speak(scenes[currentIndex].sceneText)
                }
            }
        )
    }
}
