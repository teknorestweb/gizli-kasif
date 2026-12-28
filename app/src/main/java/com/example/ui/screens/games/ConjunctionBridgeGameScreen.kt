package com.example.ui.screens.games

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.FeedbackModal
import com.example.ui.components.GameOption3DButton
import com.example.ui.screens.AppAppearanceState
import com.example.ui.screens.LocalAppDesignPalette
import com.example.ui.screens.VoiceAudioManager
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.Locale
import kotlin.math.sin

@Composable
private fun StoneArchBridgeCanvas(
    bridgeBuilt: Boolean,
    runnerProgress: Float,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val s = density

        // 1. Kanyon Gökyüzü ve Atmosfer Gradyanı
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(Color(0xFF0C192C), Color(0xFF164E63), Color(0xFF0E7490))
            )
        )

        // Uzak Kanyon Zirveleri
        val bgCliffPath = Path().apply {
            moveTo(0f, h * 0.55f)
            lineTo(w * 0.2f, h * 0.42f)
            lineTo(w * 0.45f, h * 0.52f)
            lineTo(w * 0.75f, h * 0.38f)
            lineTo(w, h * 0.48f)
            lineTo(w, h)
            lineTo(0f, h)
            close()
        }
        drawPath(bgCliffPath, color = Color(0x33000000))

        // 2. Kanyon Nehri (Taban Su Akıntısı)
        val riverTop = h * 0.80f
        val riverPath = Path().apply {
            moveTo(0f, riverTop)
            cubicTo(w * 0.25f, riverTop - 4f * s, w * 0.6f, riverTop + 5f * s, w, riverTop)
            lineTo(w, h)
            lineTo(0f, h)
            close()
        }
        drawPath(
            riverPath,
            brush = Brush.verticalGradient(
                colors = listOf(Color(0xFF0284C7), Color(0xFF082F49)),
                startY = riverTop,
                endY = h
            )
        )

        // Nehir Dalgaları Köpük Çizgisi
        val foamPath = Path().apply {
            moveTo(w * 0.2f, riverTop + 8f * s)
            quadraticTo(w * 0.5f, riverTop + 4f * s, w * 0.8f, riverTop + 10f * s)
        }
        drawPath(
            foamPath,
            color = Color(0x66E0F2FE),
            style = Stroke(
                width = 2f * s,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f * s, 9f * s))
            )
        )

        // 3. Sol ve Sağ Taş Falezler
        val cliffY = h * 0.56f
        val leftCliffW = w * 0.22f
        val rightCliffW = w * 0.22f

        // Sol Falez
        val leftCliff = Path().apply {
            moveTo(0f, cliffY)
            lineTo(leftCliffW, cliffY)
            lineTo(leftCliffW - 8f * s, h * 0.78f)
            lineTo(leftCliffW - 14f * s, h)
            lineTo(0f, h)
            close()
        }
        drawPath(
            leftCliff,
            brush = Brush.horizontalGradient(
                colors = listOf(Color(0xFF334155), Color(0xFF475569)),
                startX = 0f,
                endX = leftCliffW
            )
        )
        // Sol Çimen Tepesi
        drawRoundRect(
            color = Color(0xFF10B981),
            topLeft = Offset(0f, cliffY - 5f * s),
            size = Size(leftCliffW + 2f * s, 10f * s),
            cornerRadius = CornerRadius(4f * s, 4f * s)
        )

        // Sağ Falez
        val rightCliffStart = w - rightCliffW
        val rightCliff = Path().apply {
            moveTo(rightCliffStart, cliffY)
            lineTo(w, cliffY)
            lineTo(w, h)
            lineTo(rightCliffStart + 14f * s, h)
            lineTo(rightCliffStart + 8f * s, h * 0.78f)
            close()
        }
        drawPath(
            rightCliff,
            brush = Brush.horizontalGradient(
                colors = listOf(Color(0xFF475569), Color(0xFF334155)),
                startX = rightCliffStart,
                endX = w
            )
        )
        // Sağ Çimen Tepesi
        drawRoundRect(
            color = Color(0xFF10B981),
            topLeft = Offset(rightCliffStart - 2f * s, cliffY - 5f * s),
            size = Size(rightCliffW + 2f * s, 10f * s),
            cornerRadius = CornerRadius(4f * s, 4f * s)
        )

        // 4. Taş Kemer Köprüsü
        val bridgeStart = leftCliffW
        val bridgeEnd = rightCliffStart
        val bridgeSpan = bridgeEnd - bridgeStart
        val archApexY = cliffY - 14f * s
        val archThickness = 14f * s
        val midX = (bridgeStart + bridgeEnd) / 2f
        val keystoneHalfW = bridgeSpan * 0.12f

        // Sol Kemer Kolu
        val leftArchPath = Path().apply {
            moveTo(bridgeStart, cliffY - 2f * s)
            quadraticTo(bridgeStart + bridgeSpan * 0.2f, archApexY, midX - keystoneHalfW, archApexY)
            lineTo(midX - keystoneHalfW, archApexY + archThickness)
            quadraticTo(bridgeStart + bridgeSpan * 0.2f, archApexY + archThickness, bridgeStart, cliffY + archThickness)
            close()
        }
        drawPath(
            leftArchPath,
            brush = Brush.verticalGradient(
                colors = listOf(Color(0xFF94A3B8), Color(0xFF475569)),
                startY = archApexY,
                endY = archApexY + archThickness
            )
        )

        // Sağ Kemer Kolu
        val rightArchPath = Path().apply {
            moveTo(midX + keystoneHalfW, archApexY)
            quadraticTo(bridgeEnd - bridgeSpan * 0.2f, archApexY, bridgeEnd, cliffY - 2f * s)
            lineTo(bridgeEnd, cliffY + archThickness)
            quadraticTo(bridgeEnd - bridgeSpan * 0.2f, archApexY + archThickness, midX + keystoneHalfW, archApexY + archThickness)
            close()
        }
        drawPath(
            rightArchPath,
            brush = Brush.verticalGradient(
                colors = listOf(Color(0xFF94A3B8), Color(0xFF475569)),
                startY = archApexY,
                endY = archApexY + archThickness
            )
        )

        // Kemer Taş İşleme İşaretleri
        val stoneDotR = 2f * s
        drawCircle(Color(0xFFCBD5E1), radius = stoneDotR, center = Offset(bridgeStart + bridgeSpan * 0.12f, archApexY + 9f * s))
        drawCircle(Color(0xFFCBD5E1), radius = stoneDotR, center = Offset(bridgeStart + bridgeSpan * 0.25f, archApexY + 7f * s))
        drawCircle(Color(0xFFCBD5E1), radius = stoneDotR, center = Offset(bridgeEnd - bridgeSpan * 0.25f, archApexY + 7f * s))
        drawCircle(Color(0xFFCBD5E1), radius = stoneDotR, center = Offset(bridgeEnd - bridgeSpan * 0.12f, archApexY + 9f * s))

        // Kilit Taşı Bölgesi
        if (!bridgeBuilt) {
            // Eksik taş boşluğu (kesikli altın uyarı çizgisi)
            drawRoundRect(
                color = Color(0xAAF59E0B),
                topLeft = Offset(midX - keystoneHalfW, archApexY - 2f * s),
                size = Size(keystoneHalfW * 2f, archThickness + 4f * s),
                cornerRadius = CornerRadius(4f * s, 4f * s),
                style = Stroke(
                    width = 2f * s,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f * s, 4f * s))
                )
            )
        } else {
            // Yerleşen Parlayan Altın Kilit Taşı!
            val keystonePath = Path().apply {
                moveTo(midX - keystoneHalfW - 2f * s, archApexY - 3f * s)
                lineTo(midX + keystoneHalfW + 2f * s, archApexY - 3f * s)
                lineTo(midX + keystoneHalfW * 0.82f, archApexY + archThickness + 3f * s)
                lineTo(midX - keystoneHalfW * 0.82f, archApexY + archThickness + 3f * s)
                close()
            }
            drawPath(
                keystonePath,
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFFFDE047), Color(0xFFF59E0B)),
                    startY = archApexY - 3f * s,
                    endY = archApexY + archThickness + 3f * s
                )
            )
            drawPath(
                keystonePath,
                color = Color(0xFFFEF08A),
                style = Stroke(width = 2f * s)
            )
            // Kilit Taşı Işık Pırıltısı
            drawCircle(Color.White, radius = 3f * s, center = Offset(midX, archApexY + archThickness * 0.45f))
        }

        // 5. Yürüyen Maceracı Kâşif Karakteri
        val charStartX = w * 0.11f
        val charEndX = w * 0.85f
        val charX = charStartX + runnerProgress * (charEndX - charStartX)

        // Kemer üstünden yürürken parabolik yükseklik
        val archNorm = ((charX - bridgeStart) / bridgeSpan).coerceIn(0f, 1f)
        val archHeightOffset = if (charX in bridgeStart..bridgeEnd) {
            sin(archNorm * Math.PI.toFloat()) * (cliffY - archApexY)
        } else {
            0f
        }
        val charY = cliffY - 5f * s - archHeightOffset

        // Yürürken hafif seğirme adımı
        val stepBounce = if (bridgeBuilt && runnerProgress in 0.05f..0.95f) {
            sin(runnerProgress * 24f) * 3f * s
        } else {
            0f
        }
        val finalCharY = charY + stepBounce

        // Karakter Taban Gölgesi
        drawOval(
            color = Color(0x66000000),
            topLeft = Offset(charX - 9f * s, charY - 1f * s),
            size = Size(18f * s, 4.5f * s)
        )

        // Bacaklar
        val legSwing = if (bridgeBuilt && runnerProgress in 0.05f..0.95f) {
            sin(runnerProgress * 24f) * 5f * s
        } else 0f
        drawLine(
            color = Color(0xFF1E293B),
            start = Offset(charX - 3f * s, finalCharY - 9f * s),
            end = Offset(charX - 4f * s - legSwing, finalCharY),
            strokeWidth = 3f * s
        )
        drawLine(
            color = Color(0xFF1E293B),
            start = Offset(charX + 3f * s, finalCharY - 9f * s),
            end = Offset(charX + 4f * s + legSwing, finalCharY),
            strokeWidth = 3f * s
        )

        // Gövde (Mavi Keşif Yeleği)
        drawRoundRect(
            color = Color(0xFF0891B2),
            topLeft = Offset(charX - 7f * s, finalCharY - 23f * s),
            size = Size(14f * s, 15f * s),
            cornerRadius = CornerRadius(4f * s, 4f * s)
        )
        // Sırt Çantası (Kahverengi)
        drawRoundRect(
            color = Color(0xFFB45309),
            topLeft = Offset(charX - 11.5f * s, finalCharY - 21f * s),
            size = Size(6f * s, 12f * s),
            cornerRadius = CornerRadius(2f * s, 2f * s)
        )

        // Kafa
        drawCircle(
            color = Color(0xFFFED7AA),
            radius = 6.5f * s,
            center = Offset(charX, finalCharY - 29f * s)
        )
        // Göz
        drawCircle(
            color = Color(0xFF0F172A),
            radius = 1.2f * s,
            center = Offset(charX + 2.5f * s, finalCharY - 29.5f * s)
        )
        // Keşif Şapkası (Sarı Safari Şapkası)
        drawRoundRect(
            color = Color(0xFFF59E0B),
            topLeft = Offset(charX - 7.5f * s, finalCharY - 37f * s),
            size = Size(15f * s, 6f * s),
            cornerRadius = CornerRadius(3f * s, 3f * s)
        )
        // Şapka Siperliği
        drawRoundRect(
            color = Color(0xFFD97706),
            topLeft = Offset(charX + 1.5f * s, finalCharY - 33f * s),
            size = Size(8f * s, 2.8f * s),
            cornerRadius = CornerRadius(1.5f * s, 1.5f * s)
        )

        // Karşı Kıyı Hedef Bayrağı
        val flagPoleX = w * 0.91f
        val flagPoleTop = cliffY - 38f * s
        drawLine(
            color = Color(0xFFCBD5E1),
            start = Offset(flagPoleX, cliffY - 4f * s),
            end = Offset(flagPoleX, flagPoleTop),
            strokeWidth = 2.8f * s
        )
        val flagPath = Path().apply {
            moveTo(flagPoleX, flagPoleTop)
            lineTo(flagPoleX + 16f * s, flagPoleTop + 7f * s)
            lineTo(flagPoleX, flagPoleTop + 14f * s)
            close()
        }
        drawPath(flagPath, color = Color(0xFFEF4444))
    }
}

private data class BridgeQuestion(
    val leftPart: String,
    val rightPart: String,
    val correctBridge: String,
    val wrongBridges: List<String>,
    val fullSentence: String,
    val tip: String
)

private val BRIDGE_QUESTIONS = listOf(
    BridgeQuestion(
        "Okula geç kaldım",
        "sabah alarmı duymadım.",
        "çünkü",
        listOf("ve", "ama"),
        "Okula geç kaldım çünkü sabah alarmı duymadım.",
        "'Çünkü' kelimesi olayın nedenini açıklamak için iki cümleyi birbirine bağlar."
    ),
    BridgeQuestion(
        "Çok yağmur yağdı",
        "sokaklar göle döndü.",
        "bu yüzden",
        listOf("çünkü", "veya"),
        "Çok yağmur yağdı bu yüzden sokaklar göle döndü.",
        "Önce neden, sonra sonuç söylendiğinde 'bu yüzden' bağlacı kullanılır."
    ),
    BridgeQuestion(
        "Dişlerimi düzenli fırçaladım",
        "hiç çürümesinler.",
        "ki",
        listOf("ama", "çünkü"),
        "Dişlerimi düzenli fırçaladım ki hiç çürümesinler.",
        "Amaç bildiren cümleleri birbirine bağlarken 'ki' kullanabiliriz."
    ),
    BridgeQuestion(
        "Sağlıklı büyümek",
        "her sabah süt içerim.",
        "için",
        listOf("ama", "fakat"),
        "Sağlıklı büyümek için her sabah süt içerim.",
        "Bir hedef veya amaç belirtirken 'için' kelimesi köprü kurar."
    ),
    BridgeQuestion(
        "Dışarı çıkmak istedim",
        "kar yağmaya başladı.",
        "ama",
        listOf("çünkü", "bu yüzden"),
        "Dışarı çıkmak istedim ama kar yağmaya başladı.",
        "Düşüncenin yönü değiştiğinde 'ama' bağlacı kullanılır."
    ),
    BridgeQuestion(
        "Kırtasiyeden kırmızı kalem",
        "mavi silgi aldım.",
        "ve",
        listOf("çünkü", "bu yüzden"),
        "Kırtasiyeden kırmızı kalem ve mavi silgi aldım.",
        "Aynı görevdeki iki kelimeyi birbirine 've' bağlacı bağlar."
    ),
    BridgeQuestion(
        "Montumu yanıma almadım",
        "akşam çok üşüdüm.",
        "bu yüzden",
        listOf("çünkü", "ve"),
        "Montumu yanıma almadım bu yüzden akşam çok üşüdüm.",
        "Neden-sonuç ilişkisinde sonucu başlatırken 'bu yüzden' kullanılır."
    ),
    BridgeQuestion(
        "Kitabı bir solukta bitirdim",
        "macera çok heyecanlıydı.",
        "çünkü",
        listOf("bu yüzden", "ama"),
        "Kitabı bir solukta bitirdim çünkü macera çok heyecanlıydı.",
        "Sebebini açıklarken 'çünkü' bağlacı köprüyü tamamlar."
    ),
    BridgeQuestion(
        "Çiçekler susuz kalmıştı",
        "yaprakları solmuştu.",
        "bu yüzden",
        listOf("çünkü", "ama"),
        "Çiçekler susuz kalmıştı bu yüzden yaprakları solmuştu.",
        "Susuz kalması neden, solması sonuç olduğu için 'bu yüzden' kullanılır."
    ),
    BridgeQuestion(
        "Spor yapmayı çok seviyorum",
        "vücudum enerjik oluyor.",
        "çünkü",
        listOf("ama", "veya"),
        "Spor yapmayı çok seviyorum çünkü vücudum enerjik oluyor.",
        "Sevme nedenini açıklamak için 'çünkü' bağlacı kullanılır."
    )
)

@Composable
fun ConjunctionBridgeGameScreen(
    onAddStars: (Int) -> Unit,
    onPlaySound: (String) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val btnStyle = AppAppearanceState.getActiveButtonOption()
    val buttonShape = RoundedCornerShape(btnStyle.cornerRadius)
    val trLocale = remember { Locale.forLanguageTag("tr-TR") }

    DisposableEffect(Unit) {
        onDispose { VoiceAudioManager.stopAll() }
    }

    fun speak(text: String) {
        VoiceAudioManager.speakTurkishSmart(context, text)
    }

    var isStarted by remember { mutableStateOf(false) }
    var questions by remember { mutableStateOf<List<BridgeQuestion>>(emptyList()) }
    var currentIndex by remember { mutableIntStateOf(0) }
    var currentOptions by remember { mutableStateOf<List<String>>(emptyList()) }
    var pickedOption by remember { mutableStateOf<String?>(null) }
    var bridgeBuilt by remember { mutableStateOf(false) }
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

    val worldTheme = when {
        correctCount >= 8 -> "🚀 Uzay Yörünge Parkuru"
        correctCount >= 5 -> "☁️ Gökkuşağı Bulut Parkuru"
        correctCount >= 2 -> "🏞️ Mavi Şelale Parkuru"
        else -> "🌲 Zümrüt Orman Parkuru"
    }

    val runnerProgress by animateFloatAsState(
        targetValue = if (bridgeBuilt) 1f else 0f,
        animationSpec = tween(durationMillis = 700, easing = FastOutSlowInEasing),
        label = "runner"
    )

    fun startGame() {
        onPlaySound("pop")
        val q = BRIDGE_QUESTIONS.shuffled()
        questions = q
        currentIndex = 0
        currentOptions = (q[0].wrongBridges + q[0].correctBridge).shuffled()
        pickedOption = null
        bridgeBuilt = false
        streak = 0
        sessionStars = 0
        correctCount = 0
        isFinished = false
        showFeedback = false
        isStarted = true
        speak("${q[0].leftPart} ... ${q[0].rightPart}")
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
                        .testTag("bridge_back_button")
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
                        text = "Bağlaç Köprüsü",
                        fontSize = 23.sp,
                        fontWeight = FontWeight.Black,
                        color = if (isDarkTheme) Color.White else Color(0xFF1E293B)
                    )
                    Text(
                        text = "2. Sınıf Türkçe: Cümle Kurma & Bağlaçlar",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isDarkTheme) Color(0xFFCBD5E1) else Color(0xFF64748B)
                    )
                }
            }

            Card(
                shape = RoundedCornerShape(26.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFECFEFF)),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(2.dp, Color(0xFF22D3EE), RoundedCornerShape(26.dp))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("🏃🌉✨", fontSize = 44.sp)
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "Köprüyü Kur, Karşıya Geç!",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Black,
                        color = Color(0xFF155E75),
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "İki yarım cümle arasındaki boşluğa doğru bağlaç taşını yerleştir (çünkü, bu yüzden, için, ama, ve) ve kahramanını karşıya geçir!",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF164E63),
                        textAlign = TextAlign.Center
                    )
                }
            }

            Button(
                onClick = { startGame() },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0891B2)),
                shape = buttonShape,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 64.dp)
                    .testTag("bridge_start_button")
            ) {
                Text(
                    text = "🌉 Köprü Macerasına Başla (10 Soru)",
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
                    .border(2.dp, Color(0xFF22D3EE), RoundedCornerShape(28.dp))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("🌉🏆", fontSize = 52.sp)
                    Text(
                        text = "Köprü Ustası Oldun!",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Black,
                        color = Color(0xFF0F172A),
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "Ulaştığın Evren: $worldTheme",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Black,
                        color = Color(0xFF0E7490),
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "${questions.size} köprüden $correctCount tanesini sağlam kurdun!",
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
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0891B2)),
                        shape = buttonShape,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 56.dp)
                            .testTag("bridge_replay_button")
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
                            .testTag("bridge_exit_button")
                    ) {
                        Text("Derslere Dön", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
        return
    }

    val currentQ = questions[currentIndex]
    val progress = (currentIndex + 1).toFloat() / questions.size.coerceAtLeast(1).toFloat()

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
                        .testTag("bridge_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Geri",
                        tint = Color(0xFF0F172A)
                    )
                }
                Text(
                    text = "Köprü ${currentIndex + 1} / ${questions.size}  •  ⭐ $sessionStars",
                    fontWeight = FontWeight.Black,
                    fontSize = 14.sp,
                    color = Color(0xFF0F172A),
                    modifier = Modifier.weight(1f)
                )
                IconButton(
                    onClick = { speak("${currentQ.leftPart} ... ${currentQ.rightPart}") },
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("bridge_speak_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                        contentDescription = "Cümleyi sesli oku",
                        tint = Color(0xFF0891B2)
                    )
                }
            }
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp)),
                color = Color(0xFF0891B2),
                trackColor = Color(0xFFCFFAFE)
            )
        }

        // Taş Kemer Köprüsü & Kanyon Canvas Sahnesi
        Card(
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A)),
            modifier = Modifier
                .fillMaxWidth()
                .border(2.dp, Color(0xFF06B6D4), RoundedCornerShape(22.dp))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = worldTheme,
                        color = Color(0xFF67E8F9),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Black,
                        fontFamily = LocalAppDesignPalette.current.fontFamily
                    )
                    Text(
                        text = if (bridgeBuilt) "✨ Kilit Taşı Yerleşti!" else "⚠️ Eksik Kilit Taşı",
                        color = if (bridgeBuilt) Color(0xFFFDE047) else Color(0xFFFCA5A5),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = LocalAppDesignPalette.current.fontFamily
                    )
                }
                Spacer(Modifier.height(8.dp))
                StoneArchBridgeCanvas(
                    bridgeBuilt = bridgeBuilt,
                    runnerProgress = runnerProgress,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp)
                        .clip(RoundedCornerShape(14.dp))
                )
            }
        }

        // İki Yarım Cümle Kartı
        Card(
            shape = RoundedCornerShape(26.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            modifier = Modifier
                .fillMaxWidth()
                .border(3.dp, Color(0xFF06B6D4), RoundedCornerShape(26.dp))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = currentQ.leftPart,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Black,
                    color = Color(0xFF0F172A),
                    textAlign = TextAlign.Center
                )
                Box(
                    modifier = Modifier
                        .background(
                            color = if (bridgeBuilt) Color(0xFFD1FAE5) else Color(0xFFCFFAFE),
                            shape = RoundedCornerShape(12.dp)
                        )
                        .border(2.dp, Color(0xFF0891B2), RoundedCornerShape(12.dp))
                        .padding(horizontal = 20.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = if (bridgeBuilt) {
                            currentQ.correctBridge.uppercase(trLocale)
                        } else {
                            "[  ?  ]"
                        },
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Black,
                        color = Color(0xFF0E7490)
                    )
                }
                Text(
                    text = currentQ.rightPart,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Black,
                    color = Color(0xFF0F172A),
                    textAlign = TextAlign.Center
                )
            }
        }

        // Bağlaç Taşları (GameOption3DButton)
        currentOptions.forEachIndexed { optIdx, opt ->
            val isPicked = pickedOption == opt
            val isRight = opt == currentQ.correctBridge
            GameOption3DButton(
                text = "🪨 $opt",
                baseColor = Color(0xFF0891B2),
                isPicked = isPicked,
                isCorrect = isRight,
                enabled = pickedOption == null && !showFeedback,
                fontFamily = LocalAppDesignPalette.current.fontFamily,
                onClick = {
                    if (pickedOption != null || showFeedback) return@GameOption3DButton
                    pickedOption = opt
                    if (isRight) {
                        val nextS = streak + 1
                        val earned = if (nextS >= 3) 6 else 3
                        streak = nextS
                        sessionStars += earned
                        correctCount += 1
                        lastOk = true
                        lastStars = earned
                        bridgeBuilt = true
                        onPlaySound("correct")
                        onAddStars(earned)
                        speak(currentQ.fullSentence)
                    } else {
                        streak = 0
                        lastOk = false
                        lastStars = 0
                        onPlaySound("wrong")
                        VoiceAudioManager.playCelebrationVoice(context, false, "Doğru bağlaç: ${currentQ.correctBridge}")
                    }
                    scope.launch {
                        delay(750)
                        showFeedback = true
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("bridge_option_$optIdx")
            )
        }
    }

    if (showFeedback) {
        FeedbackModal(
            isOpen = true,
            isCorrect = lastOk,
            wrongWord = pickedOption ?: "",
            correctWord = currentQ.fullSentence,
            tip = currentQ.tip,
            earnedStars = lastStars,
            wrongLabel = "SEÇİMİN",
            correctLabel = "DOĞRU CÜMLE",
            onContinue = {
                showFeedback = false
                if (currentIndex + 1 >= questions.size) {
                    isFinished = true
                    onPlaySound("win")
                } else {
                    currentIndex += 1
                    pickedOption = null
                    bridgeBuilt = false
                    currentOptions = (
                        questions[currentIndex].wrongBridges +
                            questions[currentIndex].correctBridge
                        ).shuffled()
                    speak("${questions[currentIndex].leftPart} ... ${questions[currentIndex].rightPart}")
                }
            }
        )
    }
}
