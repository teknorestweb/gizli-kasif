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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.FeedbackModal
import com.example.ui.components.OfficialTrafficSign
import com.example.ui.screens.AppAppearanceState
import com.example.ui.screens.LocalAppAppearance
import com.example.ui.screens.VoiceAudioManager
import com.example.ui.screens.isDarkLivingTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private data class TrafficSignItem(
    val id: String,
    val title: String,
    val code: String,
    val tip: String,
    val category: String // "WARNING", "PROHIBIT", "INFO"
)

private val TRAFFIC_SIGNS = listOf(
    TrafficSignItem(
        id = "pedestrian",
        title = "Yaya Geçidi",
        code = "B-14a",
        tip = "Yayaların karşıdan karşıya güvenle geçebileceği yeri gösterir.",
        category = "INFO"
    ),
    TrafficSignItem(
        id = "school",
        title = "Okul Geçidi",
        code = "T-14b",
        tip = "Okul önlerinde araçların yavaşlaması ve öğrencilere yol vermesi gerektiğini bildirir.",
        category = "WARNING"
    ),
    TrafficSignItem(
        id = "stop",
        title = "Dur",
        code = "TT-2",
        tip = "Araçların kavşağa girmeden önce mutlaka tamamen durması gerektiğini bildirir.",
        category = "PROHIBIT"
    ),
    TrafficSignItem(
        id = "no_entry",
        title = "Girilmez",
        code = "TT-1",
        tip = "Bu yönden sokağa veya yola araç girişinin yasak olduğunu gösterir.",
        category = "PROHIBIT"
    ),
    TrafficSignItem(
        id = "no_pedestrian",
        title = "Yaya Giremez",
        code = "TT-19",
        tip = "Güvenlik nedeniyle yayaların bu yola girmesinin yasak olduğunu bildirir.",
        category = "PROHIBIT"
    ),
    TrafficSignItem(
        id = "bicycle",
        title = "Bisiklet Yolu",
        code = "TT-37",
        tip = "Bu yolun yalnızca bisiklet sürücülerine ayrıldığını gösterir.",
        category = "INFO"
    ),
    TrafficSignItem(
        id = "traffic_lights",
        title = "Işıklı İşaret Cihazı",
        code = "T-18",
        tip = "İleride kırmızı, sarı ve yeşil trafik lambalarının bulunduğunu haber verir.",
        category = "WARNING"
    ),
    TrafficSignItem(
        id = "hospital",
        title = "Hastane",
        code = "B-21",
        tip = "Yakında hastane bulunduğunu ve sessiz olunması gerektiğini gösterir.",
        category = "INFO"
    ),
    TrafficSignItem(
        id = "speed_30",
        title = "Hız Sınırı 30",
        code = "TT-29",
        tip = "Araçların saatte en fazla 30 kilometre hızla gidebileceğini bildirir.",
        category = "PROHIBIT"
    ),
    TrafficSignItem(
        id = "slippery",
        title = "Kaygan Yol",
        code = "T-17",
        tip = "Yağmur veya buz nedeniyle yolun kaygan olabileceğini, dikkatli gidilmesini bildirir.",
        category = "WARNING"
    ),
    TrafficSignItem(
        id = "parking",
        title = "Park Yeri",
        code = "P-1",
        tip = "Araçların düzenli olarak park edebileceği güvenli alanı gösterir.",
        category = "INFO"
    ),
    TrafficSignItem(
        id = "no_vehicles",
        title = "Taşıt Giremez",
        code = "TT-10",
        tip = "Bu yola motorlu taşıtların giremeyeceğini bildirir.",
        category = "PROHIBIT"
    )
)

@Composable
fun TrafficSignsGameScreen(
    onAddStars: (Int) -> Unit,
    onPlaySound: (String) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val isDarkTheme = isDarkLivingTheme(LocalAppAppearance.current.selectedLivingTheme)
    val btnStyle = AppAppearanceState.getActiveButtonOption()
    val buttonShape = RoundedCornerShape(btnStyle.cornerRadius)
    val buttonBorder = if (btnStyle.borderColor != null && btnStyle.borderWidth > 0.dp) {
        BorderStroke(btnStyle.borderWidth, btnStyle.borderColor)
    } else null

    DisposableEffect(Unit) {
        onDispose { VoiceAudioManager.stopAll() }
    }

    fun toKgmRawId(id: String): String = when (id) {
        "pedestrian" -> "kgm_sq_pedestrian"
        "school" -> "kgm_tri_school"
        "stop" -> "kgm_oct_stop"
        "no_entry" -> "kgm_cir_no_entry"
        "no_pedestrian" -> "kgm_cir_no_pedestrian"
        "bicycle" -> "kgm_sq_bicycle"
        "traffic_lights" -> "kgm_tri_lights"
        "hospital" -> "kgm_sq_hospital"
        "speed_30" -> "kgm_cir_speed_30"
        "slippery" -> "kgm_tri_slippery"
        "parking" -> "kgm_sq_parking"
        "no_vehicles" -> "kgm_cir_no_vehicles"
        else -> "kgm_$id"
    }

    fun speak(text: String) {
        VoiceAudioManager.speakTurkishSmart(context, text)
    }

    var isStarted by remember { mutableStateOf(false) }
    var questions by remember { mutableStateOf<List<TrafficSignItem>>(emptyList()) }
    var currentIndex by remember { mutableIntStateOf(0) }
    var options by remember { mutableStateOf<List<TrafficSignItem>>(emptyList()) }
    var pickedId by remember { mutableStateOf<String?>(null) }
    var streak by remember { mutableIntStateOf(0) }
    var sessionStars by remember { mutableIntStateOf(0) }
    var correctCount by remember { mutableIntStateOf(0) }
    var isFinished by remember { mutableStateOf(false) }
    var showFeedback by remember { mutableStateOf(false) }
    var lastOk by remember { mutableStateOf(false) }
    var lastStars by remember { mutableIntStateOf(0) }
    var lastWrongTitle by remember { mutableStateOf("") }

    BackHandler {
        VoiceAudioManager.stopAll()
        if (isStarted && !isFinished) {
            isStarted = false
        } else {
            onBack()
        }
    }

    fun prepareTurn(item: TrafficSignItem) {
        val distractors = TRAFFIC_SIGNS.filter { it.id != item.id }.shuffled().take(2)
        options = (listOf(item) + distractors).shuffled()
        pickedId = null
    }

    fun startGame() {
        onPlaySound("pop")
        val picked = TRAFFIC_SIGNS.shuffled().take(10)
        questions = picked
        currentIndex = 0
        streak = 0
        sessionStars = 0
        correctCount = 0
        isFinished = false
        showFeedback = false
        isStarted = true
        if (picked.isNotEmpty()) prepareTurn(picked[0])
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
                        onClick = {
                            VoiceAudioManager.stopAll()
                            onBack()
                        },
                        modifier = Modifier
                            .size(52.dp)
                            .background(Color.White, RoundedCornerShape(16.dp))
                            .testTag("traffic_back_button")
                    ) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Geri",
                            tint = Color(0xFF0F172A)
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "Trafik İşaretleri",
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Black,
                            color = if (isDarkTheme) Color.White else Color(0xFF1E293B)
                        )
                        Text(
                            text = "Sosyal & Hayat Bilgisi Atölyesi",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isDarkTheme) Color(0xFFCBD5E1) else Color(0xFF64748B)
                        )
                    }
                }

                Card(
                    shape = RoundedCornerShape(26.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFEF3C7)),
                    border = BorderStroke(2.dp, Color(0xFFF59E0B))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OfficialTrafficSign(signId = "stop", modifier = Modifier.size(64.dp))
                            OfficialTrafficSign(signId = "school", modifier = Modifier.size(68.dp))
                            OfficialTrafficSign(signId = "pedestrian", modifier = Modifier.size(64.dp))
                        }
                        Text(
                            text = "Trafik Dedektifi Ol!",
                            fontSize = 21.sp,
                            fontWeight = FontWeight.Black,
                            color = Color(0xFF78350F)
                        )
                        Text(
                            text = "Resmi trafik levhalarının anlamını seç, güvenli trafik kurallarını öğren ve yıldız topla!",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF92400E),
                            textAlign = TextAlign.Center
                        )
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = Color.White.copy(alpha = 0.85f)
                        ) {
                            Text(
                                text = "12 Resmi KGM Levhası • Sesli Anlatım • Bonus Seri Yıldızları",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color(0xFFB45309),
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }

                Button(
                    onClick = { startGame() },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEA580C)),
                    shape = buttonShape,
                    border = buttonBorder,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(68.dp)
                        .testTag("traffic_start_button")
                ) {
                    Text(
                        text = "🚦 Oyuna Başla (10 Levha)",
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
                    border = BorderStroke(3.dp, Color(0xFFFB923C))
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OfficialTrafficSign(signId = "traffic_lights", modifier = Modifier.size(56.dp))
                            OfficialTrafficSign(signId = "pedestrian", modifier = Modifier.size(52.dp))
                        }
                        Text(
                            text = "Süper Trafik Kâşifi!",
                            fontSize = 26.sp,
                            fontWeight = FontWeight.Black,
                            color = Color(0xFF1E293B)
                        )
                        Text(
                            text = "${questions.size} trafik levhasından $correctCount tanesini doğru bildin!",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF475569),
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "+$sessionStars ⭐",
                            fontSize = 30.sp,
                            fontWeight = FontWeight.Black,
                            color = Color(0xFFD97706)
                        )
                        Button(
                            onClick = { startGame() },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEA580C)),
                            shape = buttonShape,
                            border = buttonBorder,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(56.dp)
                                .testTag("traffic_replay_button")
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
                                .height(50.dp)
                                .testTag("traffic_finish_back_button")
                        ) {
                            Text("Derslere Dön", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
            return@Box
        }

        val currentSign = questions[currentIndex]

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
                    IconButton(onClick = {
                        VoiceAudioManager.stopAll()
                        isStarted = false
                    }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Geri", tint = Color(0xFF0F172A))
                    }
                    Text(
                        text = "Levha ${currentIndex + 1} / ${questions.size}  •  ⭐ $sessionStars",
                        fontWeight = FontWeight.Black,
                        fontSize = 15.sp,
                        color = Color(0xFF1E293B)
                    )
                }
                IconButton(
                    onClick = { speak("Bu trafik işaretinin anlamı nedir?") },
                    modifier = Modifier.testTag("traffic_speak_prompt_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                        contentDescription = "Soruyu Dinle",
                        tint = Color(0xFFEA580C)
                    )
                }
            }

            // Official Turkish KGM Traffic Sign Card
            Card(
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(3.dp, Color(0xFFFB923C), RoundedCornerShape(28.dp))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "BU TRAFİK İŞARETİNİN ANLAMI NEDİR?",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Black,
                        color = Color(0xFFC2410C),
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(16.dp))
                    OfficialTrafficSign(
                        signId = currentSign.id,
                        modifier = Modifier
                            .size(164.dp)
                            .testTag("traffic_sign_display_${currentSign.id}")
                    )
                    Spacer(Modifier.height(10.dp))
                    val categoryLabel = when (currentSign.category) {
                        "WARNING" -> "Tehlike Uyarı İşareti"
                        "PROHIBIT" -> "Trafik Tanzim İşareti"
                        else -> "Bilgi İşareti"
                    }
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = when (currentSign.category) {
                            "WARNING" -> Color(0xFFFEF3C7)
                            "PROHIBIT" -> Color(0xFFFFE4E6)
                            else -> Color(0xFFDBEAFE)
                        }
                    ) {
                        Text(
                            text = categoryLabel,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = when (currentSign.category) {
                                "WARNING" -> Color(0xFF92400E)
                                "PROHIBIT" -> Color(0xFF9F1239)
                                else -> Color(0xFF1E40AF)
                            },
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                        )
                    }
                }
            }

            // 3 Large Answer Buttons
            options.forEach { opt ->
                val isPicked = pickedId == opt.id
                val isRight = opt.id == currentSign.id
                val bg by animateColorAsState(
                    targetValue = when {
                        isPicked && isRight -> Color(0xFF10B981)
                        isPicked && !isRight -> Color(0xFFF43F5E)
                        pickedId != null && isRight -> Color(0xFF10B981)
                        else -> Color(0xFF0284C7)
                    },
                    label = "traffic_opt_bg_${opt.id}"
                )
                Button(
                    onClick = {
                        if (pickedId != null || showFeedback) return@Button
                        pickedId = opt.id
                        if (isRight) {
                            val nextS = streak + 1
                            val earned = if (nextS >= 3) 6 else 3
                            streak = nextS
                            sessionStars += earned
                            correctCount += 1
                            lastOk = true
                            lastStars = earned
                            lastWrongTitle = opt.title
                            onPlaySound("correct")
                            onAddStars(earned)
                            VoiceAudioManager.playHumanVoice(
                                context,
                                toKgmRawId(currentSign.id),
                                "${currentSign.title}. ${currentSign.tip}"
                            )
                        } else {
                            streak = 0
                            lastOk = false
                            lastStars = 0
                            lastWrongTitle = opt.title
                            onPlaySound("wrong")
                            VoiceAudioManager.playCelebrationVoice(context, false, "Doğrusu ${currentSign.title}")
                        }
                        scope.launch {
                            delay(650)
                            showFeedback = true
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = bg),
                    shape = buttonShape,
                    border = buttonBorder,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(68.dp)
                        .testTag("traffic_option_${opt.id}")
                ) {
                    Text(
                        text = opt.title,
                        fontSize = 21.sp,
                        fontWeight = FontWeight.Black,
                        color = Color.White,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }

    if (showFeedback) {
        val currentSign = questions[currentIndex]
        FeedbackModal(
            isOpen = true,
            isCorrect = lastOk,
            wrongWord = lastWrongTitle.ifBlank { "Yanlış Seçim" },
            correctWord = currentSign.title,
            tip = "[${currentSign.code}] ${currentSign.tip}",
            earnedStars = lastStars,
            wrongLabel = "SEÇİMİN",
            correctLabel = "DOĞRU İŞARET",
            onContinue = {
                showFeedback = false
                if (currentIndex + 1 >= questions.size) {
                    isFinished = true
                    onPlaySound("win")
                } else {
                    currentIndex += 1
                    prepareTurn(questions[currentIndex])
                }
            }
        )
    }
}
