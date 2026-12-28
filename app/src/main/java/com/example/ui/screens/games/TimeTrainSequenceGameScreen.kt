package com.example.ui.screens.games

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import kotlin.math.cos
import kotlin.math.sin

@Composable
private fun TimeTrainCanvas(
    trainMoving: Boolean,
    trainProgress: Float,
    selectedCount: Int,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val u = minOf(w / 320f, h / 120f)

        // 1. Gökyüzü / Gece Manzarası Gradyanı
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(Color(0xFF0F172A), Color(0xFF1E293B), Color(0xFF0F172A))
            )
        )

        // Yıldızlar (Gece gökyüzü derinliği)
        drawCircle(Color(0x99FFFFFF), radius = 1.4f * u, center = Offset(w * 0.12f, h * 0.18f))
        drawCircle(Color(0xAAFEF08A), radius = 1.8f * u, center = Offset(w * 0.34f, h * 0.14f))
        drawCircle(Color(0x88FFFFFF), radius = 1.2f * u, center = Offset(w * 0.62f, h * 0.22f))
        drawCircle(Color(0x99E0F2FE), radius = 1.6f * u, center = Offset(w * 0.84f, h * 0.16f))

        // Arka Plan Tepeleri
        val hillsPath = Path().apply {
            moveTo(0f, h * 0.65f)
            quadraticTo(w * 0.25f, h * 0.48f, w * 0.5f, h * 0.62f)
            quadraticTo(w * 0.75f, h * 0.50f, w, h * 0.60f)
            lineTo(w, h)
            lineTo(0f, h)
            close()
        }
        drawPath(hillsPath, color = Color(0x44334155))

        // 2. Raylar ve Traversler
        val railY = h * 0.80f
        // Balast çakıl tabanı
        drawRect(
            color = Color(0xFF1E293B),
            topLeft = Offset(0f, railY - 2f * u),
            size = Size(w, h - railY + 2f * u)
        )

        // Ahşap traversler
        val tieSpacing = 18f * u
        var tieX = 4f * u
        while (tieX < w) {
            drawRoundRect(
                color = Color(0xFF78350F),
                topLeft = Offset(tieX, railY - 2f * u),
                size = Size(9f * u, 11f * u),
                cornerRadius = CornerRadius(2f * u, 2f * u)
            )
            tieX += tieSpacing
        }

        // Çift Çelik Ray Hatları
        drawLine(
            color = Color(0xFF94A3B8),
            start = Offset(0f, railY),
            end = Offset(w, railY),
            strokeWidth = 3f * u
        )
        drawLine(
            color = Color(0xFFE2E8F0),
            start = Offset(0f, railY - 1f * u),
            end = Offset(w, railY - 1f * u),
            strokeWidth = 1f * u
        )
        drawLine(
            color = Color(0xFF64748B),
            start = Offset(0f, railY + 6f * u),
            end = Offset(w, railY + 6f * u),
            strokeWidth = 2.2f * u
        )

        // 3. Tren Boyutları & Pozisyonu
        // Düzen (Soldan Sağa): Vagon 3 -> Vagon 2 -> Vagon 1 -> Lokomotif (Sağda, İleriye Bakan)
        val wagonW = 50f * u
        val wagonH = 26f * u
        val couplerW = 8f * u
        val locoW = 64f * u
        val totalTrainLen = wagonW * 3 + couplerW * 3 + locoW
        val baseStartX = 12f * u
        val maxSlide = (w - totalTrainLen - baseStartX - 10f * u).coerceAtLeast(32f * u)
        val startX = baseStartX + trainProgress * maxSlide

        val w3X = startX
        val w2X = w3X + wagonW + couplerW
        val w1X = w2X + wagonW + couplerW
        val locoX = w1X + wagonW + couplerW

        val wheelAngle = trainProgress * 12f
        fun drawSpokeWheel(cx: Float, cy: Float, r: Float, hubR: Float, hubColor: Color) {
            drawCircle(Color(0xFF0F172A), radius = r, center = Offset(cx, cy))
            val dx = cos(wheelAngle) * (r * 0.72f)
            val dy = sin(wheelAngle) * (r * 0.72f)
            drawLine(Color(0xFF64748B), Offset(cx - dx, cy - dy), Offset(cx + dx, cy + dy), strokeWidth = 1.6f * u)
            drawLine(Color(0xFF64748B), Offset(cx + dy, cy - dx), Offset(cx - dy, cy + dx), strokeWidth = 1.6f * u)
            drawCircle(hubColor, radius = hubR, center = Offset(cx, cy))
        }

        // 4. Lokomotif
        // Ön Far Işık Huzmesi
        val lampX = locoX + locoW
        val lampY = railY - 22f * u
        val beamLen = (if (trainMoving) 68f else 48f) * u
        val beamPath = Path().apply {
            moveTo(lampX, lampY)
            lineTo(lampX + beamLen, lampY - 16f * u)
            lineTo(lampX + beamLen, lampY + 16f * u)
            close()
        }
        drawPath(
            beamPath,
            brush = Brush.horizontalGradient(
                colors = listOf(Color(if (trainMoving) 0xBBFDE047 else 0x88FDE047), Color(0x00FDE047)),
                startX = lampX,
                endX = lampX + beamLen
            )
        )
        drawCircle(Color(0xFFFEF08A), radius = 4f * u, center = Offset(lampX, lampY))

        // Duman Bacası ve Puf Duman Halkaları
        val stackX = locoX + locoW * 0.72f
        val stackTop = railY - 40f * u
        // Baca
        drawRoundRect(
            color = Color(0xFF1E293B),
            topLeft = Offset(stackX - 4f * u, stackTop),
            size = Size(9f * u, 15f * u),
            cornerRadius = CornerRadius(2f * u, 2f * u)
        )
        // Baca Üst Şapkası
        drawRoundRect(
            color = Color(0xFFDC2626),
            topLeft = Offset(stackX - 7f * u, stackTop - 3f * u),
            size = Size(15f * u, 4.5f * u),
            cornerRadius = CornerRadius(2f * u, 2f * u)
        )

        // Duman Puf Halkaları (Geride ve yukarıda süzülen)
        val smokeDrift = trainProgress * 24f * u
        drawCircle(
            color = Color(0xBBF1F5F9),
            radius = (6f + trainProgress * 2f) * u,
            center = Offset(stackX - 8f * u - smokeDrift * 0.4f, stackTop - 8f * u)
        )
        drawCircle(
            color = Color(0x88CBD5E1),
            radius = (9f + trainProgress * 3f) * u,
            center = Offset(stackX - 22f * u - smokeDrift * 0.8f, stackTop - 16f * u)
        )
        drawCircle(
            color = Color(0x5594A3B8),
            radius = (12f + trainProgress * 4f) * u,
            center = Offset(stackX - 38f * u - smokeDrift * 1.2f, stackTop - 24f * u)
        )

        // Lokomotif Gövdesi
        // Kazan (Ön Kırmızı Silindir)
        drawRoundRect(
            brush = Brush.verticalGradient(
                colors = listOf(Color(0xFFEF4444), Color(0xFF991B1B)),
                startY = railY - 27f * u,
                endY = railY - 6f * u
            ),
            topLeft = Offset(locoX + 18f * u, railY - 27f * u),
            size = Size(locoW - 18f * u, 21f * u),
            cornerRadius = CornerRadius(4f * u, 4f * u)
        )
        // Kabin (Arka Kırmızı Köşk)
        drawRoundRect(
            color = Color(0xFFB91C1C),
            topLeft = Offset(locoX, railY - 38f * u),
            size = Size(23f * u, 32f * u),
            cornerRadius = CornerRadius(4f * u, 4f * u)
        )
        // Kabin Çatısı
        drawRoundRect(
            color = Color(0xFF1E293B),
            topLeft = Offset(locoX - 2f * u, railY - 41f * u),
            size = Size(27f * u, 5f * u),
            cornerRadius = CornerRadius(2f * u, 2f * u)
        )
        // Kabin Penceresi
        drawRoundRect(
            color = Color(0xFF67E8F9),
            topLeft = Offset(locoX + 4f * u, railY - 32f * u),
            size = Size(13f * u, 11f * u),
            cornerRadius = CornerRadius(2f * u, 2f * u)
        )

        // Lokomotif Tekerlekleri
        drawSpokeWheel(locoX + 12f * u, railY - 4f * u, 8.5f * u, 3.5f * u, Color(0xFF94A3B8))
        drawSpokeWheel(locoX + 36f * u, railY - 3f * u, 6.5f * u, 2.5f * u, Color(0xFF94A3B8))
        drawSpokeWheel(locoX + 52f * u, railY - 3f * u, 6.5f * u, 2.5f * u, Color(0xFF94A3B8))

        // Kuplör Bağlantı Çubukları
        drawLine(Color(0xFF475569), Offset(w3X + wagonW, railY - 14f * u), Offset(w2X, railY - 14f * u), strokeWidth = 4f * u)
        drawLine(Color(0xFF475569), Offset(w2X + wagonW, railY - 14f * u), Offset(w1X, railY - 14f * u), strokeWidth = 4f * u)
        drawLine(Color(0xFF475569), Offset(w1X + wagonW, railY - 14f * u), Offset(locoX, railY - 14f * u), strokeWidth = 4f * u)

        // 5. Vagonlar ve Kargo Slotları
        val wagonsData = listOf(
            Triple(w1X, Color(0xFF3B82F6), 1), // Vagon 1: Mavi
            Triple(w2X, Color(0xFF8B5CF6), 2), // Vagon 2: Mor
            Triple(w3X, Color(0xFF10B981), 3)  // Vagon 3: Zümrüt Yeşili
        )

        for ((wx, wagonColor, wagonNum) in wagonsData) {
            // Vagon Tabanı ve Gövdesi
            drawRoundRect(
                color = wagonColor,
                topLeft = Offset(wx, railY - 26f * u),
                size = Size(wagonW, wagonH),
                cornerRadius = CornerRadius(4f * u, 4f * u)
            )
            // Vagon Çerçeve Hattı
            drawRoundRect(
                color = Color(0x33000000),
                topLeft = Offset(wx, railY - 26f * u),
                size = Size(wagonW, 4f * u),
                cornerRadius = CornerRadius(2f * u, 2f * u)
            )

            // Vagon Tekerlekleri
            drawSpokeWheel(wx + 10f * u, railY - 3f * u, 5.5f * u, 2f * u, Color(0xFFCBD5E1))
            drawSpokeWheel(wx + wagonW - 10f * u, railY - 3f * u, 5.5f * u, 2f * u, Color(0xFFCBD5E1))

            // Kargo Yükleme Durumu
            val isLoaded = selectedCount >= wagonNum
            val boxW = 24f * u
            val boxH = 15f * u
            val boxX = wx + (wagonW - boxW) / 2f
            val boxY = railY - 26f - boxH + 2f * u

            if (isLoaded) {
                // Altın Kargo Kutusu
                drawRoundRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(Color(0xFFFDE047), Color(0xFFF59E0B)),
                        startY = boxY,
                        endY = boxY + boxH
                    ),
                    topLeft = Offset(boxX, boxY),
                    size = Size(boxW, boxH),
                    cornerRadius = CornerRadius(3f * u, 3f * u)
                )
                // Kargo Şerit Bağı
                drawLine(
                    color = Color(0xFFB45309),
                    start = Offset(boxX + boxW / 2f, boxY),
                    end = Offset(boxX + boxW / 2f, boxY + boxH),
                    strokeWidth = 2.4f * u
                )
                drawLine(
                    color = Color(0xFFB45309),
                    start = Offset(boxX, boxY + boxH / 2f),
                    end = Offset(boxX + boxW, boxY + boxH / 2f),
                    strokeWidth = 2f * u
                )
            } else {
                // Yükleme Bekleyen Boş Kesikli Slot
                drawRoundRect(
                    color = Color(0x8894A3B8),
                    topLeft = Offset(boxX, boxY),
                    size = Size(boxW, boxH),
                    cornerRadius = CornerRadius(3f * u, 3f * u),
                    style = Stroke(
                        width = 1.6f * u,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(4f * u, 4f * u))
                    )
                )
            }
        }
    }
}

private data class SequenceStory(
    val stationName: String,
    val emojiSteps: List<String>,
    val steps: List<String>,
    val tip: String
)

private val TIME_TRAIN_STORIES = listOf(
    SequenceStory(
        "Çiçekli Vadi İstasyonu",
        listOf("🌱", "🚿", "🌻"),
        listOf(
            "Toprağa küçük bir tohum ekti.",
            "Her gün düzenli olarak suladı.",
            "Tohum büyüdü ve sarı çiçek açtı."
        ),
        "Önce tohum ekilir, sonra sulanır ve en son çiçek açar."
    ),
    SequenceStory(
        "Mavi Göl İstasyonu",
        listOf("😴", "🪥", "🎒"),
        listOf(
            "Sabah erkenden uyandı.",
            "Elini yüzünü yıkayıp dişlerini fırçaladı.",
            "Çantasını takıp okula gitti."
        ),
        "Önce uyanırız, sonra hazırlanırız ve en son okula gideriz."
    ),
    SequenceStory(
        "Güneşli Bahçe İstasyonu",
        listOf("🍎", "🧼", "😋"),
        listOf(
            "Sepetten kırmızı bir elma aldı.",
            "Elmayı bol suyla tertemiz yıkadı.",
            "Yıkadığı elmayı afiyetle yedi."
        ),
        "Meyveleri yemeden önce mutlaka yıkamalıyız."
    ),
    SequenceStory(
        "Karlı Dağ İstasyonu",
        listOf("❄️", "⛄", "🥕"),
        listOf(
            "Bahçeye bembeyaz kar yağdı.",
            "Kardan yuvarlak toplar yapıp üst üste koydu.",
            "Kardan adamın burnuna havuç taktı."
        ),
        "Önce kar yağar, sonra gövde yapılır ve en son havuç burun takılır."
    ),
    SequenceStory(
        "Fırın Ustası İstasyonu",
        listOf("🌾", "🥣", "🍞"),
        listOf(
            "Değirmende buğdaylar öğütülüp un oldu.",
            "Fırıncı un, su ve mayayla hamur yoğurdu.",
            "Sıcak fırında mis gibi ekmek pişti."
        ),
        "Buğday önce una, sonra hamura ve en son ekmeğe dönüşür."
    ),
    SequenceStory(
        "Kuş Yuvası İstasyonu",
        listOf("🪹", "🥚", "🐤"),
        listOf(
            "Anne kuş dallardan yumuşak bir yuva yaptı.",
            "Yuvasına üç tane minik yumurta bıraktı.",
            "Yumurtalar çatladı ve sevimli yavrular çıktı."
        ),
        "Önce yuva yapılır, sonra yumurta bırakılır ve yavrular çıkar."
    ),
    SequenceStory(
        "Resim Atölyesi İstasyonu",
        listOf("📄", "✏️", "🎨"),
        listOf(
            "Masanın üzerine beyaz resim kâğıdını koydu.",
            "Kurşun kalemle güzel bir ev çizdi.",
            "Sulu boya ile çizdiği resmi renklendirdi."
        ),
        "Önce kâğıt hazırlanır, sonra çizilir ve en son boyanır."
    ),
    SequenceStory(
        "Yağmur Bulutu İstasyonu",
        listOf("☁️", "🌧️", "🌈"),
        listOf(
            "Gökyüzünde gri bulutlar toplandı.",
            "Bulutlardan şıpır şıpır yağmur yağdı.",
            "Yağmur durunca gökyüzünde gökkuşağı çıktı."
        ),
        "Önce bulutlar toplanır, sonra yağmur yağar ve ardından gökkuşağı çıkar."
    )
)

@Composable
fun TimeTrainSequenceGameScreen(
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
    var stories by remember { mutableStateOf<List<SequenceStory>>(emptyList()) }
    var currentIndex by remember { mutableIntStateOf(0) }
    var selectedOrder by remember { mutableStateOf<List<Int>>(emptyList()) }
    var shuffledIndices by remember { mutableStateOf<List<Int>>(listOf(0, 1, 2)) }
    var trainMoving by remember { mutableStateOf(false) }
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

    val trainProgress by animateFloatAsState(
        targetValue = if (trainMoving) 1f else 0f,
        animationSpec = tween(durationMillis = 850, easing = FastOutSlowInEasing),
        label = "trainMove"
    )

    fun setupStory(idx: Int, list: List<SequenceStory>) {
        selectedOrder = emptyList()
        trainMoving = false
        var perm = listOf(0, 1, 2).shuffled()
        if (perm == listOf(0, 1, 2)) perm = listOf(2, 0, 1)
        shuffledIndices = perm
        speak("${list[idx].stationName}. Olayları oluş sırasına göre vagonlara diz!")
    }

    fun startGame() {
        onPlaySound("pop")
        val picked = TIME_TRAIN_STORIES.shuffled()
        stories = picked
        currentIndex = 0
        streak = 0
        sessionStars = 0
        correctCount = 0
        isFinished = false
        showFeedback = false
        isStarted = true
        setupStory(0, picked)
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
                        .testTag("time_train_back_button")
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
                        text = "Zaman Treni: Olayları Sırala!",
                        fontSize = 21.sp,
                        fontWeight = FontWeight.Black,
                        color = if (isDarkTheme) Color.White else Color(0xFF1E293B)
                    )
                    Text(
                        text = "2. Sınıf Türkçe: Olayların Oluş Sırası",
                        fontSize = 14.sp,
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
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("🚂🚃🚃🚃", fontSize = 44.sp)
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "Vagonları Doğru Sıraya Diz!",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Black,
                        color = Color(0xFF0C4A6E),
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "Karışık verilen olaylara oluş sırasına göre (1. Önce, 2. Sonra, 3. En Son) dokun, vagonları doldur ve treni yeni istasyona hareket ettir!",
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
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 64.dp)
                    .testTag("time_train_start_button")
            ) {
                Text(
                    text = "🚂 Yolculuğu Başlat (8 İstasyon)",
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
                    Text("🚂🏆", fontSize = 52.sp)
                    Text(
                        text = "Tüm İstasyonlar Tamamlandı!",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Black,
                        color = Color(0xFF0F172A),
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "${stories.size} hikâyeden $correctCount tanesini doğru sıraya dizdin!",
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
                            .testTag("time_train_replay_button")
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
                            .testTag("time_train_exit_button")
                    ) {
                        Text("Derslere Dön", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
        return
    }

    val story = stories[currentIndex]
    val progress = (currentIndex + 1).toFloat() / stories.size.coerceAtLeast(1).toFloat()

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
                        .testTag("time_train_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Geri",
                        tint = Color(0xFF0F172A)
                    )
                }
                Text(
                    text = "İstasyon ${currentIndex + 1} / ${stories.size}  •  ⭐ $sessionStars",
                    fontWeight = FontWeight.Black,
                    fontSize = 14.sp,
                    color = Color(0xFF0F172A),
                    modifier = Modifier.weight(1f)
                )
                IconButton(
                    onClick = {
                        speak("${story.stationName}. Olayları oluş sırasına göre vagonlara diz!")
                    },
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("time_train_speak_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                        contentDescription = "İstasyonu sesli oku",
                        tint = Color(0xFF0284C7)
                    )
                }
            }
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp)),
                color = Color(0xFF0284C7),
                trackColor = Color(0xFFE0F2FE)
            )
        }

        // Hareketli Lokomotif ve 3 Vagon Alanı
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFF0F9FF)),
            modifier = Modifier
                .fillMaxWidth()
                .border(2.dp, Color(0xFF38BDF8), RoundedCornerShape(24.dp))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "📍 ${story.stationName}",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Black,
                    color = Color(0xFF0369A1),
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(6.dp))
                TimeTrainCanvas(
                    trainMoving = trainMoving,
                    trainProgress = trainProgress,
                    selectedCount = selectedOrder.size,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(130.dp)
                        .clip(RoundedCornerShape(16.dp))
                )
                Spacer(Modifier.height(8.dp))
                val labels = listOf("1. ÖNCE", "2. SONRA", "3. EN SON")
                for (slot in 0..2) {
                    val assignedIdx = selectedOrder.getOrNull(slot)
                    Card(
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (assignedIdx != null) Color(0xFFDBEAFE) else Color.White
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 52.dp)
                            .padding(vertical = 3.dp)
                            .border(
                                2.dp,
                                if (assignedIdx != null) Color(0xFF2563EB) else Color(0xFFCBD5E1),
                                RoundedCornerShape(14.dp)
                            )
                            .clickable(enabled = assignedIdx != null && !trainMoving && !showFeedback) {
                                onPlaySound("pop")
                                selectedOrder = selectedOrder.filterNot { it == assignedIdx }
                            }
                            .testTag("time_train_slot_$slot")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = labels[slot],
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Black,
                                color = Color(0xFF1D4ED8)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = if (assignedIdx != null) {
                                    "${story.emojiSteps[assignedIdx]} ${story.steps[assignedIdx]}"
                                } else {
                                    "Aşağıdan olayı seç..."
                                },
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (assignedIdx != null) Color(0xFF0F172A) else Color(0xFF94A3B8)
                            )
                        }
                    }
                }
            }
        }

        // Karışık Olay Kartları (GameOption3DButton)
        val isDarkActive = LocalAppDesignPalette.current.isDarkTheme
        Text(
            text = "KARIŞIK OLAY KARTLARI (Sırayla Dokun):",
            fontSize = 12.sp,
            fontWeight = FontWeight.Black,
            color = if (isDarkActive) Color(0xFFCBD5E1) else Color(0xFF475569),
            fontFamily = LocalAppDesignPalette.current.fontFamily
        )
        shuffledIndices.forEachIndexed { pos, stepIdx ->
            val alreadyUsed = selectedOrder.contains(stepIdx)
            GameOption3DButton(
                text = "${story.emojiSteps[stepIdx]}  ${story.steps[stepIdx]}",
                baseColor = Color(0xFF0284C7),
                enabled = !alreadyUsed && !trainMoving && !showFeedback,
                fontFamily = LocalAppDesignPalette.current.fontFamily,
                onClick = {
                    if (alreadyUsed || selectedOrder.size >= 3 || showFeedback) return@GameOption3DButton
                    onPlaySound("pop")
                    selectedOrder = selectedOrder + stepIdx
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("time_train_choice_$pos")
            )
        }

        // Hareket Et Kontrol Butonu (GameOption3DButton)
        if (selectedOrder.size == 3 && !showFeedback) {
            GameOption3DButton(
                text = "🚂 Treni Hareket Ettir!",
                baseColor = Color(0xFF16A34A),
                enabled = !trainMoving,
                fontFamily = LocalAppDesignPalette.current.fontFamily,
                onClick = {
                    val isRight = selectedOrder == listOf(0, 1, 2)
                    if (isRight) {
                        val nextS = streak + 1
                        val earned = if (nextS >= 3) 6 else 3
                        streak = nextS
                        sessionStars += earned
                        correctCount += 1
                        lastOk = true
                        lastStars = earned
                        trainMoving = true
                        onPlaySound("correct")
                        onAddStars(earned)
                        VoiceAudioManager.playCelebrationVoice(context, true, "Çuf çuf! Harika sıraladın: ${story.steps.joinToString(" ")}")
                    } else {
                        streak = 0
                        lastOk = false
                        lastStars = 0
                        onPlaySound("wrong")
                        VoiceAudioManager.playCelebrationVoice(context, false, "Doğru sıra şöyle olmalıydı: ${story.steps.joinToString(" ")}")
                    }
                    scope.launch {
                        delay(850)
                        showFeedback = true
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("time_train_check_button")
            )
        }
    }

    if (showFeedback) {
        FeedbackModal(
            isOpen = true,
            isCorrect = lastOk,
            wrongWord = "Yanlış Sıralama",
            correctWord = story.steps.joinToString(" ➡️ "),
            tip = story.tip,
            earnedStars = lastStars,
            wrongLabel = "SIRALAMAN",
            correctLabel = "DOĞRU SIRA",
            onContinue = {
                showFeedback = false
                if (currentIndex + 1 >= stories.size) {
                    isFinished = true
                    onPlaySound("win")
                } else {
                    currentIndex += 1
                    setupStory(currentIndex, stories)
                }
            }
        )
    }
}
