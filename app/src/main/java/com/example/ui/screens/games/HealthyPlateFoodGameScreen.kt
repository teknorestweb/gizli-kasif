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

private enum class FoodGroupOption(val label: String, val badgeColor: Long) {
    BUILDER("🥚 Yapıcı & Onarıcı (Süt, Yumurta, Et, Baklagil)", 0xFF2563EB),
    REGULATOR("🥦 Düzenleyici (Sebze ve Meyveler)", 0xFF16A34A),
    ENERGY("🍞 Enerji Verici (Tam Buğday Ekmek, Tahıl)", 0xFFD97706),
    AVOID("🚫 Uzak Tut (Asitli İçecek, Cips, Şekerleme)", 0xFFDC2626)
}

private data class FoodItemQuestion(
    val emoji: String,
    val name: String,
    val correctGroup: FoodGroupOption,
    val tip: String
)

private val FOOD_PYRAMID_ITEMS = listOf(
    FoodItemQuestion(
        "🥚",
        "Haşlanmış Yumurta",
        FoodGroupOption.BUILDER,
        "Yumurta kaslarımızı ve kemiklerimizi geliştiren en güçlü yapıcı-onarıcı besindir."
    ),
    FoodItemQuestion(
        "🥦",
        "Taze Brokoli",
        FoodGroupOption.REGULATOR,
        "Sebzeler vücudumuzu hastalıklara karşı koruyan düzenleyici vitaminlerle doludur."
    ),
    FoodItemQuestion(
        "🥤",
        "Gazlı Asitli İçecek",
        FoodGroupOption.AVOID,
        "Asitli ve şekerli içecekler dişlerimize ve midemize zarar verir; yerine su veya ayran içmeliyiz."
    ),
    FoodItemQuestion(
        "🥛",
        "Bir Bardak Süt",
        FoodGroupOption.BUILDER,
        "Süt ve peynir kemiklerimizin uzamasını ve dişlerimizin sağlam olmasını sağlar."
    ),
    FoodItemQuestion(
        "🍞",
        "Tam Buğday Ekmeği",
        FoodGroupOption.ENERGY,
        "Tahıllar gün boyu koşup oyun oynamamız ve ders çalışmamız için enerji verir."
    ),
    FoodItemQuestion(
        "🍎",
        "Kırmızı Elma",
        FoodGroupOption.REGULATOR,
        "Meyveler bağışıklığımızı güçlendiren düzenleyici besin grubundadır."
    ),
    FoodItemQuestion(
        "🍟",
        "Paketli Cips",
        FoodGroupOption.AVOID,
        "Aşırı tuzlu ve yağlı paketli cipsler sağlığımıza zararlıdır; uzak durmalıyız."
    ),
    FoodItemQuestion(
        "🐟",
        "Izgara Balık",
        FoodGroupOption.BUILDER,
        "Balık hem zekâmızı geliştirir hem de vücudumuzu onaran protein kaynağıdır."
    ),
    FoodItemQuestion(
        "🥕",
        "Taze Havuç",
        FoodGroupOption.REGULATOR,
        "Havuç göz sağlığımızı koruyan harika bir düzenleyici sebzedir."
    ),
    FoodItemQuestion(
        "🍬",
        "Renkli Şekerleme",
        FoodGroupOption.AVOID,
        "Fazla şekerli gıdalar dişlerimizi çürütür; sağlıklı öğün tabağında yer almaz."
    )
)

@Composable
fun HealthyPlateFoodGameScreen(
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
    var items by remember { mutableStateOf<List<FoodItemQuestion>>(emptyList()) }
    var currentIndex by remember { mutableIntStateOf(0) }
    var pickedGroup by remember { mutableStateOf<FoodGroupOption?>(null) }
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

    val growthProgress by animateFloatAsState(
        targetValue = (correctCount / 10f).coerceIn(0.08f, 1f),
        label = "growth"
    )

    fun startGame() {
        onPlaySound("pop")
        val q = FOOD_PYRAMID_ITEMS.shuffled()
        items = q
        currentIndex = 0
        pickedGroup = null
        streak = 0
        sessionStars = 0
        correctCount = 0
        isFinished = false
        showFeedback = false
        isStarted = true
        if (q.isNotEmpty()) speak("${q[0].name} hangi gruba girer?")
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
                        .testTag("plate_back_button")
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
                        text = "Besin Piramidi & Öğün Tabağı",
                        fontSize = 21.sp,
                        fontWeight = FontWeight.Black,
                        color = if (isDarkTheme) Color.White else Color(0xFF1E293B)
                    )
                    Text(
                        text = "2. Sınıf Hayat Bilgisi 13-14. Hafta: Dengeli Beslenme",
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
                    .border(2.dp, Color(0xFF4ADE80), RoundedCornerShape(26.dp))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("🍽️🥚🥦🍞", fontSize = 42.sp)
                    Text(
                        text = "Sağlıklı Öğün Tabağını Hazırla!",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Black,
                        color = Color(0xFF14532D),
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "Ekrana gelen besinleri Yapıcı-Onarıcı, Düzenleyici ve Enerji Verici tabaklara yerleştir; zararlı yiyecekleri uzak tut!",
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
                    .heightIn(min = 64.dp)
                    .testTag("plate_start_button")
            ) {
                Text(
                    text = "🍽️ Tabağı Hazırlamaya Başla (10 Besin)",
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
                    .border(2.dp, Color(0xFF4ADE80), RoundedCornerShape(28.dp))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("🍽️🏆", fontSize = 52.sp)
                    Text(
                        text = "Sağlıklı Beslenme Uzmanı!",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Black,
                        color = Color(0xFF0F172A),
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "${items.size} besinden $correctCount tanesini doğru gruba yerleştirdin!",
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
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 56.dp)
                            .testTag("plate_replay_button")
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
                            .testTag("plate_exit_button")
                    ) {
                        Text("Derslere Dön", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
        return
    }

    val item = items[currentIndex]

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
                    .testTag("plate_back_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Geri",
                    tint = Color(0xFF0F172A)
                )
            }
            Text(
                text = "Besin ${currentIndex + 1} / ${items.size}  •  ⭐ $sessionStars",
                fontWeight = FontWeight.Black,
                fontSize = 14.sp,
                color = Color(0xFF0F172A),
                modifier = Modifier.weight(1f)
            )
            IconButton(
                onClick = { speak("${item.name} hangi gruba girer?") },
                modifier = Modifier
                    .size(48.dp)
                    .testTag("plate_speak_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                    contentDescription = "Besini sesli oku",
                    tint = Color(0xFF16A34A)
                )
            }
        }

        // Büyüme ve Sağlık Cetveli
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
                        text = "📏 Sağlıklı Büyüme & Güç",
                        color = Color(0xFF86EFAC),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Black
                    )
                    Text(
                        text = "%${(growthProgress * 100).toInt()}",
                        color = Color(0xFFFDE047),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Black
                    )
                }
                Spacer(Modifier.height(6.dp))
                LinearProgressIndicator(
                    progress = { growthProgress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .clip(RoundedCornerShape(5.dp)),
                    color = Color(0xFF22C55E),
                    trackColor = Color(0xFF166534)
                )
            }
        }

        // Besin Kartı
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
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "BU BESİN HANGİ GRUBA GİRER?",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Black,
                    color = Color(0xFF15803D)
                )
                Spacer(Modifier.height(8.dp))
                Text(item.emoji, fontSize = 54.sp)
                Spacer(Modifier.height(4.dp))
                Text(
                    text = item.name,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Black,
                    color = Color(0xFF0F172A),
                    textAlign = TextAlign.Center
                )
            }
        }

        FoodGroupOption.entries.forEachIndexed { idx, grp ->
            val isPicked = pickedGroup == grp
            val isRight = grp == item.correctGroup
            val bg by animateColorAsState(
                targetValue = when {
                    isPicked && isRight -> Color(0xFF10B981)
                    isPicked && !isRight -> Color(0xFFF43F5E)
                    else -> Color(grp.badgeColor)
                },
                label = "foodGrp_$idx"
            )
            Button(
                onClick = {
                    if (pickedGroup != null || showFeedback) return@Button
                    pickedGroup = grp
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
                        VoiceAudioManager.playCelebrationVoice(context, true, "Harika! ${item.tip}")
                    } else {
                        streak = 0
                        lastOk = false
                        lastStars = 0
                        onPlaySound("wrong")
                        VoiceAudioManager.playCelebrationVoice(context, false, "Doğrusu: ${item.correctGroup.label}")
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
                    .heightIn(min = 58.dp)
                    .testTag("plate_option_$idx")
            ) {
                Text(
                    text = grp.label,
                    fontSize = 14.sp,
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
            wrongWord = pickedGroup?.label ?: "",
            correctWord = "${item.name} → ${item.correctGroup.label}",
            tip = item.tip,
            earnedStars = lastStars,
            wrongLabel = "SEÇİMİN",
            correctLabel = "DOĞRU GRUP",
            onContinue = {
                showFeedback = false
                if (currentIndex + 1 >= items.size) {
                    isFinished = true
                    onPlaySound("win")
                } else {
                    currentIndex += 1
                    pickedGroup = null
                    speak("${items[currentIndex].name} hangi gruba girer?")
                }
            }
        )
    }
}
