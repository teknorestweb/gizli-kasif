package com.example.ui.screens.games

import android.graphics.Paint
import android.graphics.Typeface
import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.indication
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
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
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontFamily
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

// ---------------------------------------------------------------------------
// 45. Oyun: Body Map 1-14 (Vücut Haritası Ok Eşleştirme)
// ---------------------------------------------------------------------------

private data class BodyMapQuestion(
    val number: Int,
    val answer: String,
    val meaningTr: String,
    val rawKey: String,
    val targetZone: String,
    val distractors: List<String>,
    val tip: String
)

private val BODY_MAP_QUESTIONS = listOf(
    BodyMapQuestion(1, "hair", "Saç", "en_hair", "HAIR", listOf("head", "ear"), "#1 numara çocuğun saçlarını gösteriyor: hair!"),
    BodyMapQuestion(2, "head", "Baş / Kafa", "en_head", "HEAD", listOf("hair", "shoulder"), "#2 numara baş/kafa bölgesini gösteriyor: head!"),
    BodyMapQuestion(3, "eye", "Göz", "en_eye", "EYE", listOf("ear", "nose"), "#3 numara gözü gösteriyor: eye!"),
    BodyMapQuestion(4, "ear", "Kulak", "en_ear", "EAR", listOf("eye", "mouth"), "#4 numara kulağı gösteriyor: ear!"),
    BodyMapQuestion(5, "nose", "Burun", "en_nose", "NOSE", listOf("mouth", "eye"), "#5 numara burnu gösteriyor: nose!"),
    BodyMapQuestion(6, "mouth", "Ağız", "en_mouth", "MOUTH", listOf("nose", "ear"), "#6 numara gülümseyen ağzı gösteriyor: mouth!"),
    BodyMapQuestion(7, "shoulder", "Omuz", "en_shoulder", "SHOULDER", listOf("arm", "knee"), "#7 numara omzu gösteriyor: shoulder!"),
    BodyMapQuestion(8, "arm", "Kol", "en_arm", "ARM", listOf("leg", "hand"), "#8 numara kolu gösteriyor: arm!"),
    BodyMapQuestion(9, "finger", "El Parmağı", "en_finger", "FINGER", listOf("toe", "hand"), "#9 numara el parmağını gösteriyor: finger!"),
    BodyMapQuestion(10, "hand", "El", "en_hand", "HAND", listOf("foot", "arm"), "#10 numara eli gösteriyor: hand!"),
    BodyMapQuestion(11, "knee", "Diz", "en_knee", "KNEE", listOf("shoulder", "leg"), "#11 numara diz kapağını gösteriyor: knee!"),
    BodyMapQuestion(12, "leg", "Bacak", "en_leg", "LEG", listOf("arm", "foot"), "#12 numara bacağı gösteriyor: leg!"),
    BodyMapQuestion(13, "foot", "Ayak", "en_foot", "FOOT", listOf("hand", "toe"), "#13 numara ayağı gösteriyor: foot!"),
    BodyMapQuestion(14, "toe", "Ayak Parmağı", "en_toe", "TOE", listOf("finger", "knee"), "#14 numara ayak parmağını gösteriyor: toe!")
)

@Composable
private fun FullBodyMapCanvas(
    questionNumber: Int,
    targetZone: String,
    pulseScale: Float,
    modifier: Modifier = Modifier
) {
    val badgeTextPaint = remember {
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = android.graphics.Color.WHITE
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
    }

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val u = minOf(w / 280f, h / 210f)
        val cx = w / 2f

        // 1. Pastel Çalışma Kâğıdı Arka Planı & Zemin Gölgesi
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(Color(0xFFF0F9FF), Color(0xFFE0F2FE), Color(0xFFDCFCE7))
            )
        )
        drawOval(
            color = Color(0x280F172A),
            topLeft = Offset(cx - 46f * u, 188f * u),
            size = Size(92f * u, 12f * u)
        )

        val skin = Color(0xFFFDE68A)
        val skinShadow = Color(0xFFFCD34D)
        val shirtMain = Color(0xFF38BDF8)
        val shirtDark = Color(0xFF0284C7)
        val shortsMain = Color(0xFF1D4ED8)
        val shortsDark = Color(0xFF1E3A8A)
        val hairCol = Color(0xFF5C3A21)

        // 2. Bacaklar & Diz Kapakları & Çıplak Ayaklar (5 Parmaklı)
        val leftLegCx = cx - 13f * u
        val rightLegCx = cx + 13f * u
        val legTopY = 126f * u
        val ankleY = 176f * u

        // Sol ve sağ bacak
        drawRoundRect(
            color = skin,
            topLeft = Offset(leftLegCx - 7f * u, legTopY),
            size = Size(14f * u, ankleY - legTopY + 6f * u),
            cornerRadius = CornerRadius(6f * u, 6f * u)
        )
        drawRoundRect(
            color = skin,
            topLeft = Offset(rightLegCx - 7f * u, legTopY),
            size = Size(14f * u, ankleY - legTopY + 6f * u),
            cornerRadius = CornerRadius(6f * u, 6f * u)
        )

        // Diz kapakları vurgusu
        drawArc(
            color = Color(0xFFD97706),
            startAngle = 15f,
            sweepAngle = 150f,
            useCenter = false,
            topLeft = Offset(leftLegCx - 5f * u, 151f * u),
            size = Size(10f * u, 6f * u),
            style = Stroke(width = 1.8f * u, cap = StrokeCap.Round)
        )
        drawArc(
            color = Color(0xFFD97706),
            startAngle = 15f,
            sweepAngle = 150f,
            useCenter = false,
            topLeft = Offset(rightLegCx - 5f * u, 151f * u),
            size = Size(10f * u, 6f * u),
            style = Stroke(width = 1.8f * u, cap = StrokeCap.Round)
        )

        // Sol ayak (dışa dönük çıplak ayak + 5 parmak)
        drawOval(
            color = skin,
            topLeft = Offset(leftLegCx - 17f * u, 177f * u),
            size = Size(26f * u, 13f * u)
        )
        for (t in 0..4) {
            drawCircle(
                color = skinShadow,
                radius = (2.1f - t * 0.16f) * u,
                center = Offset(leftLegCx - 16f * u + t * 3.1f * u, 185f * u - t * 0.25f * u)
            )
            drawCircle(
                color = skin,
                radius = (1.6f - t * 0.14f) * u,
                center = Offset(leftLegCx - 16f * u + t * 3.1f * u, 185f * u - t * 0.25f * u)
            )
        }
        // Sağ ayak (dışa dönük çıplak ayak + 5 parmak)
        drawOval(
            color = skin,
            topLeft = Offset(rightLegCx - 9f * u, 177f * u),
            size = Size(26f * u, 13f * u)
        )
        for (t in 0..4) {
            drawCircle(
                color = skinShadow,
                radius = (2.1f - t * 0.16f) * u,
                center = Offset(rightLegCx + 16f * u - t * 3.1f * u, 185f * u - t * 0.25f * u)
            )
            drawCircle(
                color = skin,
                radius = (1.6f - t * 0.14f) * u,
                center = Offset(rightLegCx + 16f * u - t * 3.1f * u, 185f * u - t * 0.25f * u)
            )
        }

        // 3. Şort
        drawRoundRect(
            color = shortsMain,
            topLeft = Offset(cx - 25f * u, 114f * u),
            size = Size(50f * u, 21f * u),
            cornerRadius = CornerRadius(6f * u, 6f * u)
        )
        // Şort orta çizgisi & paça ayrımı
        drawLine(
            color = shortsDark,
            start = Offset(cx, 124f * u),
            end = Offset(cx, 135f * u),
            strokeWidth = 2.6f * u,
            cap = StrokeCap.Round
        )

        // 4. Açık Kollar & Eller & 5 Parmak
        // Sol kol
        val leftArm = Path().apply {
            moveTo(cx - 24f * u, 74f * u)
            lineTo(cx - 53f * u, 96f * u)
            lineTo(cx - 47f * u, 105f * u)
            lineTo(cx - 20f * u, 87f * u)
            close()
        }
        drawPath(leftArm, color = skin)
        // Sağ kol
        val rightArm = Path().apply {
            moveTo(cx + 24f * u, 74f * u)
            lineTo(cx + 53f * u, 96f * u)
            lineTo(cx + 47f * u, 105f * u)
            lineTo(cx + 20f * u, 87f * u)
            close()
        }
        drawPath(rightArm, color = skin)

        // Sol el (avuç + 5 parmak)
        val lhCx = cx - 54f * u
        val lhCy = 104f * u
        drawCircle(color = skin, radius = 6.5f * u, center = Offset(lhCx, lhCy))
        val lFingers = listOf(
            Offset(-2f, -9f), Offset(-8f, -6f), Offset(-10f, 0f), Offset(-8f, 6f), Offset(-2f, 9f)
        )
        lFingers.forEach { fo ->
            drawLine(
                color = skin,
                start = Offset(lhCx, lhCy),
                end = Offset(lhCx + fo.x * u, lhCy + fo.y * u),
                strokeWidth = 3f * u,
                cap = StrokeCap.Round
            )
        }
        // Sağ el (avuç + 5 parmak)
        val rhCx = cx + 54f * u
        val rhCy = 104f * u
        drawCircle(color = skin, radius = 6.5f * u, center = Offset(rhCx, rhCy))
        val rFingers = listOf(
            Offset(2f, -9f), Offset(8f, -6f), Offset(10f, 0f), Offset(8f, 6f), Offset(2f, 9f)
        )
        rFingers.forEach { fo ->
            drawLine(
                color = skin,
                start = Offset(rhCx, rhCy),
                end = Offset(rhCx + fo.x * u, rhCy + fo.y * u),
                strokeWidth = 3f * u,
                cap = StrokeCap.Round
            )
        }

        // 5. Kapüşonlu Tişört Gövde & Kısa Kollar
        drawRoundRect(
            color = shirtMain,
            topLeft = Offset(cx - 26f * u, 70f * u),
            size = Size(52f * u, 48f * u),
            cornerRadius = CornerRadius(10f * u, 10f * u)
        )
        // Sol/sağ kısa tişört kolu
        val leftSleeve = Path().apply {
            moveTo(cx - 22f * u, 70f * u)
            lineTo(cx - 38f * u, 82f * u)
            lineTo(cx - 31f * u, 92f * u)
            lineTo(cx - 20f * u, 86f * u)
            close()
        }
        val rightSleeve = Path().apply {
            moveTo(cx + 22f * u, 70f * u)
            lineTo(cx + 38f * u, 82f * u)
            lineTo(cx + 31f * u, 92f * u)
            lineTo(cx + 20f * u, 86f * u)
            close()
        }
        drawPath(leftSleeve, color = shirtDark)
        drawPath(rightSleeve, color = shirtDark)
        // Kapüşon yakası ve ipleri
        drawOval(
            color = shirtDark,
            topLeft = Offset(cx - 14f * u, 66f * u),
            size = Size(28f * u, 10f * u)
        )
        drawLine(Color.White, Offset(cx - 5f * u, 74f * u), Offset(cx - 6f * u, 88f * u), strokeWidth = 1.8f * u, cap = StrokeCap.Round)
        drawLine(Color.White, Offset(cx + 5f * u, 74f * u), Offset(cx + 6f * u, 88f * u), strokeWidth = 1.8f * u, cap = StrokeCap.Round)
        // Ön cep detayı
        drawRoundRect(
            color = shirtDark.copy(alpha = 0.25f),
            topLeft = Offset(cx - 14f * u, 96f * u),
            size = Size(28f * u, 14f * u),
            cornerRadius = CornerRadius(5f * u, 5f * u)
        )

        // 6. Boyun, Kulaklar, Kafa, Yüz & Saç
        drawRoundRect(
            color = skinShadow,
            topLeft = Offset(cx - 7f * u, 61f * u),
            size = Size(14f * u, 12f * u),
            cornerRadius = CornerRadius(4f * u, 4f * u)
        )
        val headCy = 41f * u
        val headR = 23f * u
        // Kulaklar
        drawCircle(color = skinShadow, radius = 5.5f * u, center = Offset(cx - headR, headCy + 2f * u))
        drawCircle(color = skinShadow, radius = 5.5f * u, center = Offset(cx + headR, headCy + 2f * u))
        // Baş
        drawCircle(color = skin, radius = headR, center = Offset(cx, headCy))
        // Saç
        val hairPath = Path().apply {
            moveTo(cx - headR * 1.04f, headCy - 2f * u)
            cubicTo(
                cx - headR * 1.15f, headCy - headR * 1.38f,
                cx + headR * 1.15f, headCy - headR * 1.38f,
                cx + headR * 1.04f, headCy - 2f * u
            )
            lineTo(cx + headR * 0.85f, headCy - 10f * u)
            lineTo(cx + 8f * u, headCy - 14f * u)
            lineTo(cx, headCy - 9f * u)
            lineTo(cx - 10f * u, headCy - 15f * u)
            lineTo(cx - headR * 0.85f, headCy - 9f * u)
            close()
        }
        drawPath(hairPath, color = hairCol)

        // Gözler & Parıltı
        drawCircle(Color(0xFF0F172A), radius = 2.8f * u, center = Offset(cx - 8f * u, headCy - 1f * u))
        drawCircle(Color.White, radius = 1f * u, center = Offset(cx - 8.9f * u, headCy - 1.9f * u))
        drawCircle(Color(0xFF0F172A), radius = 2.8f * u, center = Offset(cx + 8f * u, headCy - 1f * u))
        drawCircle(Color.White, radius = 1f * u, center = Offset(cx + 7.1f * u, headCy - 1.9f * u))
        // Burun
        drawArc(
            color = Color(0xFFD97706),
            startAngle = 20f,
            sweepAngle = 140f,
            useCenter = false,
            topLeft = Offset(cx - 2.6f * u, headCy + 2.5f * u),
            size = Size(5.2f * u, 4f * u),
            style = Stroke(width = 1.6f * u, cap = StrokeCap.Round)
        )
        // Gülümseyen Ağız
        drawArc(
            color = Color(0xFFBE123C),
            startAngle = 15f,
            sweepAngle = 150f,
            useCenter = false,
            topLeft = Offset(cx - 7.5f * u, headCy + 6.5f * u),
            size = Size(15f * u, 8.5f * u),
            style = Stroke(width = 2.2f * u, cap = StrokeCap.Round)
        )
        // Pembe Yanaklar
        drawOval(Color(0x55FB7185), Offset(cx - 17f * u, headCy + 3.5f * u), Size(7f * u, 4f * u))
        drawOval(Color(0x55FB7185), Offset(cx + 10f * u, headCy + 3.5f * u), Size(7f * u, 4f * u))

        // 7. Hedef Bölge Koordinatı + Nefes Alan Halka + Numaralı Ok & Rozet
        val (targetPos, badgePos) = when (targetZone) {
            "HAIR" -> Offset(cx + 14f * u, 21f * u) to Offset(cx + 76f * u, 18f * u)
            "HEAD" -> Offset(cx - 18f * u, 28f * u) to Offset(cx - 78f * u, 24f * u)
            "EYE" -> Offset(cx + 8f * u, headCy - 1f * u) to Offset(cx + 76f * u, 38f * u)
            "EAR" -> Offset(cx - headR - 1f * u, headCy + 2f * u) to Offset(cx - 80f * u, 46f * u)
            "NOSE" -> Offset(cx, headCy + 4.5f * u) to Offset(cx + 78f * u, 57f * u)
            "MOUTH" -> Offset(cx, headCy + 11f * u) to Offset(cx - 78f * u, 68f * u)
            "SHOULDER" -> Offset(cx + 27f * u, 74f * u) to Offset(cx + 84f * u, 75f * u)
            "ARM" -> Offset(cx - 42f * u, 92f * u) to Offset(cx - 94f * u, 88f * u)
            "FINGER" -> Offset(cx + 62f * u, 102f * u) to Offset(cx + 104f * u, 98f * u)
            "HAND" -> Offset(cx - 54f * u, 105f * u) to Offset(cx - 102f * u, 114f * u)
            "KNEE" -> Offset(cx + rightLegCx - cx, 153f * u) to Offset(cx + 78f * u, 146f * u)
            "LEG" -> Offset(cx - 13f * u, 142f * u) to Offset(cx - 78f * u, 142f * u)
            "FOOT" -> Offset(cx - 18f * u, 181f * u) to Offset(cx - 82f * u, 174f * u)
            "TOE" -> Offset(cx + 27f * u, 184f * u) to Offset(cx + 84f * u, 182f * u)
            else -> Offset(cx, headCy) to Offset(cx + 76f * u, headCy)
        }

        // Nefes alıp büyüyen parlak kırmızı-altın hedef halkası
        drawCircle(
            color = Color(0x55FACC15),
            radius = 12f * u * pulseScale,
            center = targetPos
        )
        drawCircle(
            color = Color(0xFFEF4444),
            radius = 8.2f * u * (0.94f + (pulseScale - 1f) * 0.6f),
            center = targetPos,
            style = Stroke(width = 2.6f * u)
        )
        drawCircle(
            color = Color(0xFFFACC15),
            radius = 3.2f * u,
            center = targetPos
        )

        // İşaret Oku (Rozetten hedef halkaya)
        val dir = badgePos - targetPos
        val dist = kotlin.math.hypot(dir.x, dir.y).coerceAtLeast(1f)
        val nx = dir.x / dist
        val ny = dir.y / dist
        val arrowStart = Offset(badgePos.x - nx * 13f * u, badgePos.y - ny * 13f * u)
        val arrowTip = Offset(targetPos.x + nx * 9f * u, targetPos.y + ny * 9f * u)

        drawLine(
            color = Color(0xFF0F172A),
            start = arrowStart,
            end = arrowTip,
            strokeWidth = 2.6f * u,
            cap = StrokeCap.Round
        )
        val headLen = 6.5f * u
        val headWing = 4.2f * u
        val arrowHead = Path().apply {
            moveTo(arrowTip.x, arrowTip.y)
            lineTo(arrowTip.x + nx * headLen - ny * headWing, arrowTip.y + ny * headLen + nx * headWing)
            lineTo(arrowTip.x + nx * headLen + ny * headWing, arrowTip.y + ny * headLen - nx * headWing)
            close()
        }
        drawPath(arrowHead, color = Color(0xFF0F172A))

        // Numaralı siyah yuvarlak rozet (1..14)
        drawCircle(color = Color(0xFFFACC15), radius = 13.5f * u, center = badgePos)
        drawCircle(color = Color(0xFF0F172A), radius = 11.8f * u, center = badgePos)
        badgeTextPaint.textSize = 12.5f * u
        val textY = badgePos.y - (badgeTextPaint.descent() + badgeTextPaint.ascent()) / 2f
        drawContext.canvas.nativeCanvas.drawText(
            questionNumber.toString(),
            badgePos.x,
            textY,
            badgeTextPaint
        )
    }
}

@Composable
fun BodyMapPinpointGameScreen(
    onAddStars: (Int) -> Unit,
    onPlaySound: (String) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val palette = LocalAppDesignPalette.current
    val fontFamily = palette.fontFamily
    val isDarkTheme = palette.isDarkTheme
    val btnStyle = AppAppearanceState.getActiveButtonOption()
    val buttonShape = RoundedCornerShape(btnStyle.cornerRadius)

    DisposableEffect(Unit) {
        onDispose { VoiceAudioManager.stopAll() }
    }

    val pulseTransition = rememberInfiniteTransition(label = "bodyPinPulse")
    val pulseScale by pulseTransition.animateFloat(
        initialValue = 0.90f,
        targetValue = 1.28f,
        animationSpec = infiniteRepeatable(
            animation = tween(780, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseScale"
    )

    var isStarted by remember { mutableStateOf(false) }
    var questions by remember { mutableStateOf<List<BodyMapQuestion>>(emptyList()) }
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

    fun startGame() {
        onPlaySound("pop")
        val q = BODY_MAP_QUESTIONS.shuffled()
        questions = q
        currentIndex = 0
        currentOptions = (q[0].distractors + q[0].answer).shuffled()
        pickedOption = null
        streak = 0
        sessionStars = 0
        correctCount = 0
        isFinished = false
        showFeedback = false
        isStarted = true
        VoiceAudioManager.playEnglishWord(context, q[0].rawKey, q[0].answer)
    }

    if (!isStarted) {
        Theme3BodyIntroScreen(
            title = "Body Map 1-14",
            subtitle = "Grade 2 Theme 3 • Vücut Haritası Ok Eşleştirme",
            emojiBanner = "🧒🎯✨",
            cardTitle = "Numaralı Ok Hangi Bölgeyi Gösteriyor?",
            cardDesc = "Tam boy çocuk figüründeki 1'den 14'e kadar işaretli vücut bölümlerini (hair, head, eye, ear, nose, mouth, shoulder, arm, finger, hand, knee, leg, foot, toe) İngilizce bul!",
            startButtonText = "🧒 Vücut Haritasını Başlat (14 Soru)",
            accentColor = Color(0xFF0D9488),
            cardBg = Color(0xFFF0FDFA),
            cardBorder = Color(0xFF2DD4BF),
            cardTitleColor = Color(0xFF115E59),
            cardDescColor = Color(0xFF134E4A),
            isDarkTheme = isDarkTheme,
            fontFamily = fontFamily,
            backTestTag = "body_map_back_button",
            startTestTag = "body_map_start_button",
            onBack = onBack,
            onStart = { startGame() }
        )
        return
    }

    if (isFinished) {
        Theme3BodyFinishScreen(
            emoji = "🧒🏆",
            title = "Vücut Haritası Şampiyonu!",
            summary = "${questions.size} vücut bölümünden $correctCount tanesini doğru bildin!",
            sessionStars = sessionStars,
            accentColor = Color(0xFF0D9488),
            borderColor = Color(0xFF2DD4BF),
            buttonShape = buttonShape,
            fontFamily = fontFamily,
            replayTestTag = "body_map_replay_button",
            exitTestTag = "body_map_exit_button",
            onReplay = { startGame() },
            onExit = onBack
        )
        return
    }

    val currentQ = questions[currentIndex]
    val progress = (currentIndex + 1).toFloat() / questions.size.coerceAtLeast(1).toFloat()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Theme3BodyTopBar(
            label = "Bölüm ${currentIndex + 1} / ${questions.size}  •  ⭐ $sessionStars",
            progress = progress,
            accentColor = Color(0xFF0D9488),
            trackColor = Color(0xFFCCFBF1),
            fontFamily = fontFamily,
            backTestTag = "body_map_back_button",
            speakTestTag = "body_map_speak_button",
            onBack = { isStarted = false },
            onSpeak = { VoiceAudioManager.playEnglishWord(context, currentQ.rawKey, currentQ.answer) }
        )

        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            modifier = Modifier
                .fillMaxWidth()
                .border(3.dp, Color(0xFF2DD4BF), RoundedCornerShape(24.dp))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FullBodyMapCanvas(
                    questionNumber = currentQ.number,
                    targetZone = currentQ.targetZone,
                    pulseScale = pulseScale,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(210.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .border(2.dp, Color(0xFF99F6E4), RoundedCornerShape(18.dp))
                )
                Text(
                    text = "#${currentQ.number} İpucu: ${currentQ.meaningTr}",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Black,
                    fontFamily = fontFamily,
                    color = Color(0xFF0F766E),
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "Okun işaret ettiği bölgenin İngilizcesini seç!",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = fontFamily,
                    color = Color(0xFF64748B),
                    textAlign = TextAlign.Center
                )
            }
        }

        currentOptions.forEachIndexed { idx, opt ->
            val isPicked = pickedOption == opt
            val isRight = opt == currentQ.answer
            GameOption3DButton(
                text = "🎯  $opt",
                baseColor = Color(0xFF0D9488),
                isPicked = isPicked,
                isCorrect = isRight,
                enabled = pickedOption == null && !showFeedback,
                fontFamily = fontFamily,
                onClick = {
                    if (pickedOption != null || showFeedback) return@GameOption3DButton
                    pickedOption = opt
                    VoiceAudioManager.playEnglishWord(context, currentQ.rawKey, currentQ.answer)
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
                    } else {
                        streak = 0
                        lastOk = false
                        lastStars = 0
                        onPlaySound("wrong")
                    }
                    scope.launch {
                        delay(700)
                        showFeedback = true
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("body_map_option_$idx")
            )
        }
    }

    if (showFeedback) {
        FeedbackModal(
            isOpen = true,
            isCorrect = lastOk,
            wrongWord = pickedOption ?: "",
            correctWord = "#${currentQ.number} ${currentQ.answer} (${currentQ.meaningTr})",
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
                    val nextQ = questions[currentIndex]
                    currentOptions = (nextQ.distractors + nextQ.answer).shuffled()
                    VoiceAudioManager.playEnglishWord(context, nextQ.rawKey, nextQ.answer)
                }
            }
        )
    }
}

// ---------------------------------------------------------------------------
// 46. Oyun: Avatar Detective (Saç & Göz Kombinasyonu Dedektifi)
// ---------------------------------------------------------------------------

private data class AvatarLookSpec(
    val hairStyle: String, // long, short, curly, wavy, straight
    val hairColorName: String,
    val hairColor: Color,
    val eyeColorName: String,
    val eyeColor: Color,
    val eyeInnerRing: Color? = null
)

private data class AvatarDetectiveQuest(
    val promptEn: String,
    val promptTr: String,
    val speakKey: String,
    val target: AvatarLookSpec,
    val wrongA: AvatarLookSpec,
    val wrongB: AvatarLookSpec,
    val tip: String
)

private val HAIR_COLOR_MAP = mapOf(
    "blond" to Color(0xFFFACC15),
    "brown" to Color(0xFF78350F),
    "black" to Color(0xFF111827),
    "grey" to Color(0xFF9CA3AF)
)

private val EYE_COLOR_MAP = mapOf(
    "blue" to (Color(0xFF2563EB) to null),
    "green" to (Color(0xFF16A34A) to null),
    "brown" to (Color(0xFF78350F) to null),
    "hazel" to (Color(0xFFB45309) to Color(0xFF65A30D))
)

private fun makeLook(style: String, hairName: String, eyeName: String): AvatarLookSpec {
    val (eyeCol, inner) = EYE_COLOR_MAP[eyeName] ?: (Color(0xFF2563EB) to null)
    return AvatarLookSpec(
        hairStyle = style,
        hairColorName = hairName,
        hairColor = HAIR_COLOR_MAP[hairName] ?: Color(0xFF4A2E1B),
        eyeColorName = eyeName,
        eyeColor = eyeCol,
        eyeInnerRing = inner
    )
}

private val AVATAR_DETECTIVE_QUESTS = listOf(
    AvatarDetectiveQuest(
        promptEn = "Long blond hair & blue eyes",
        promptTr = "Uzun sarı saç ve mavi gözler",
        speakKey = "en_long_hair",
        target = makeLook("long", "blond", "blue"),
        wrongA = makeLook("short", "blond", "green"),
        wrongB = makeLook("long", "brown", "blue"),
        tip = "Long = uzun, blond = sarı, blue eyes = mavi gözler!"
    ),
    AvatarDetectiveQuest(
        promptEn = "Curly black hair & brown eyes",
        promptTr = "Kıvırcık siyah saç ve kahverengi gözler",
        speakKey = "en_curly_hair",
        target = makeLook("curly", "black", "brown"),
        wrongA = makeLook("straight", "black", "brown"),
        wrongB = makeLook("curly", "grey", "green"),
        tip = "Curly = kıvırcık, black = siyah, brown eyes = kahverengi gözler!"
    ),
    AvatarDetectiveQuest(
        promptEn = "Wavy brown hair & green eyes",
        promptTr = "Dalgalı kahverengi saç ve yeşil gözler",
        speakKey = "en_wavy_hair",
        target = makeLook("wavy", "brown", "green"),
        wrongA = makeLook("wavy", "blond", "blue"),
        wrongB = makeLook("short", "brown", "green"),
        tip = "Wavy = dalgalı, brown = kahverengi, green eyes = yeşil gözler!"
    ),
    AvatarDetectiveQuest(
        promptEn = "Short grey hair & hazel eyes",
        promptTr = "Kısa gri saç ve ela gözler",
        speakKey = "en_grey_hair",
        target = makeLook("short", "grey", "hazel"),
        wrongA = makeLook("curly", "grey", "blue"),
        wrongB = makeLook("short", "black", "hazel"),
        tip = "Short = kısa, grey = gri, hazel eyes = ela gözler!"
    ),
    AvatarDetectiveQuest(
        promptEn = "Straight black hair & green eyes",
        promptTr = "Düz siyah saç ve yeşil gözler",
        speakKey = "en_straight_hair",
        target = makeLook("straight", "black", "green"),
        wrongA = makeLook("curly", "black", "green"),
        wrongB = makeLook("straight", "brown", "blue"),
        tip = "Straight = düz, black = siyah, green eyes = yeşil gözler!"
    ),
    AvatarDetectiveQuest(
        promptEn = "Curly blond hair & hazel eyes",
        promptTr = "Kıvırcık sarı saç ve ela gözler",
        speakKey = "en_blond_hair",
        target = makeLook("curly", "blond", "hazel"),
        wrongA = makeLook("wavy", "blond", "blue"),
        wrongB = makeLook("curly", "brown", "brown"),
        tip = "Curly = kıvırcık, blond = sarı, hazel eyes = ela gözler!"
    ),
    AvatarDetectiveQuest(
        promptEn = "Long brown hair & blue eyes",
        promptTr = "Uzun kahverengi saç ve mavi gözler",
        speakKey = "en_brown_hair",
        target = makeLook("long", "brown", "blue"),
        wrongA = makeLook("long", "blond", "brown"),
        wrongB = makeLook("short", "brown", "blue"),
        tip = "Long = uzun, brown = kahverengi, blue eyes = mavi gözler!"
    ),
    AvatarDetectiveQuest(
        promptEn = "Short black hair & blue eyes",
        promptTr = "Kısa siyah saç ve mavi gözler",
        speakKey = "en_short_hair",
        target = makeLook("short", "black", "blue"),
        wrongA = makeLook("short", "grey", "brown"),
        wrongB = makeLook("straight", "black", "green"),
        tip = "Short = kısa, black = siyah, blue eyes = mavi gözler!"
    ),
    AvatarDetectiveQuest(
        promptEn = "Wavy blond hair & brown eyes",
        promptTr = "Dalgalı sarı saç ve kahverengi gözler",
        speakKey = "en_brown_eyes",
        target = makeLook("wavy", "blond", "brown"),
        wrongA = makeLook("long", "blond", "hazel"),
        wrongB = makeLook("wavy", "black", "brown"),
        tip = "Wavy = dalgalı, blond = sarı, brown eyes = kahverengi gözler!"
    ),
    AvatarDetectiveQuest(
        promptEn = "Straight brown hair & hazel eyes",
        promptTr = "Düz kahverengi saç ve ela gözler",
        speakKey = "en_hazel_eyes",
        target = makeLook("straight", "brown", "hazel"),
        wrongA = makeLook("curly", "brown", "blue"),
        wrongB = makeLook("straight", "grey", "hazel"),
        tip = "Straight = düz, brown = kahverengi, hazel eyes = ela gözler!"
    )
)

private fun Color.shade(factor: Float): Color = Color(
    red = (red * factor).coerceIn(0f, 1f),
    green = (green * factor).coerceIn(0f, 1f),
    blue = (blue * factor).coerceIn(0f, 1f),
    alpha = alpha
)

private fun Color.tint(amount: Float): Color = Color(
    red = (red + amount).coerceIn(0f, 1f),
    green = (green + amount).coerceIn(0f, 1f),
    blue = (blue + amount).coerceIn(0f, 1f),
    alpha = alpha
)

@Composable
private fun AvatarCandidatePortraitCanvas(
    spec: AvatarLookSpec,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val u = minOf(w / 100f, h / 118f)
        val cx = w / 2f
        val headCy = h * 0.48f
        val headR = 26f * u
        val darkHair = spec.hairColor.shade(0.72f)
        val sheenHair = spec.hairColor.tint(0.22f)

        // Yumuşak stüdyo fonu
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(Color(0xFFF5F3FF), Color(0xFFEDE9FE))
            )
        )

        // Arka saç katmanı
        when (spec.hairStyle) {
            "long" -> {
                val backLong = Path().apply {
                    moveTo(cx - headR * 1.18f, headCy - headR * 0.45f)
                    cubicTo(cx - headR * 1.38f, headCy + headR * 0.9f, cx - headR * 1.32f, h * 0.94f, cx - headR * 1.10f, h * 0.99f)
                    lineTo(cx + headR * 1.10f, h * 0.99f)
                    cubicTo(cx + headR * 1.32f, h * 0.94f, cx + headR * 1.38f, headCy + headR * 0.9f, cx + headR * 1.18f, headCy - headR * 0.45f)
                    close()
                }
                drawPath(backLong, color = darkHair)
            }
            "curly" -> {
                val curls = listOf(
                    Offset(-29f, -8f) to 11f, Offset(-32f, 5f) to 11.5f, Offset(-28f, 17f) to 10f,
                    Offset(29f, -8f) to 11f, Offset(32f, 5f) to 11.5f, Offset(28f, 17f) to 10f,
                    Offset(-21f, -23f) to 11.5f, Offset(-8f, -29f) to 12f,
                    Offset(8f, -29f) to 12f, Offset(21f, -23f) to 11.5f, Offset(0f, -32f) to 11f
                )
                curls.forEach { (off, r) ->
                    val c = Offset(cx + off.x * u, headCy + off.y * u)
                    drawCircle(darkHair, (r + 1.5f) * u, c)
                    drawCircle(spec.hairColor, r * u, c)
                }
            }
            "wavy" -> {
                val lw = Path().apply {
                    moveTo(cx - headR * 0.8f, headCy - headR * 0.65f)
                    cubicTo(cx - headR * 1.5f, headCy - headR * 0.1f, cx - headR * 0.9f, headCy + headR * 0.5f, cx - headR * 1.45f, headCy + headR * 1.1f)
                    lineTo(cx - headR * 0.6f, headCy + headR * 1.1f)
                    close()
                }
                val rw = Path().apply {
                    moveTo(cx + headR * 0.8f, headCy - headR * 0.65f)
                    cubicTo(cx + headR * 1.5f, headCy - headR * 0.1f, cx + headR * 0.9f, headCy + headR * 0.5f, cx + headR * 1.45f, headCy + headR * 1.1f)
                    lineTo(cx + headR * 0.6f, headCy + headR * 1.1f)
                    close()
                }
                drawPath(lw, color = spec.hairColor)
                drawPath(rw, color = spec.hairColor)
                drawPath(
                    Path().apply {
                        moveTo(cx - headR * 1.05f, headCy - headR * 0.25f)
                        cubicTo(cx - headR * 1.38f, headCy + headR * 0.15f, cx - headR * 0.92f, headCy + headR * 0.55f, cx - headR * 1.28f, headCy + headR * 1.0f)
                    },
                    color = sheenHair,
                    style = Stroke(width = 2.5f * u, cap = StrokeCap.Round)
                )
                drawPath(
                    Path().apply {
                        moveTo(cx + headR * 1.05f, headCy - headR * 0.25f)
                        cubicTo(cx + headR * 1.38f, headCy + headR * 0.15f, cx + headR * 0.92f, headCy + headR * 0.55f, cx + headR * 1.28f, headCy + headR * 1.0f)
                    },
                    color = sheenHair,
                    style = Stroke(width = 2.5f * u, cap = StrokeCap.Round)
                )
            }
            "straight" -> {
                val bob = Path().apply {
                    moveTo(cx - headR * 1.14f, headCy - headR * 0.55f)
                    lineTo(cx - headR * 1.20f, headCy + headR * 1.12f)
                    quadraticTo(cx, headCy + headR * 1.22f, cx + headR * 1.20f, headCy + headR * 1.12f)
                    lineTo(cx + headR * 1.14f, headCy - headR * 0.55f)
                    close()
                }
                drawPath(bob, color = darkHair)
            }
        }

        // Boyun & Tişört
        drawRoundRect(
            color = Color(0xFFFCD34D),
            topLeft = Offset(cx - 8f * u, headCy + headR * 0.78f),
            size = Size(16f * u, 16f * u),
            cornerRadius = CornerRadius(4f * u, 4f * u)
        )
        drawPath(
            Path().apply {
                moveTo(cx - 34f * u, h)
                quadraticTo(cx - 30f * u, headCy + headR * 1.05f, cx - 10f * u, headCy + headR * 1.12f)
                lineTo(cx + 10f * u, headCy + headR * 1.12f)
                quadraticTo(cx + 30f * u, headCy + headR * 1.05f, cx + 34f * u, h)
                close()
            },
            color = Color(0xFF8B5CF6)
        )

        // Uzun saç ön perçemleri omuzlarda
        if (spec.hairStyle == "long") {
            drawPath(
                Path().apply {
                    moveTo(cx - headR * 0.96f, headCy - headR * 0.2f)
                    lineTo(cx - headR * 1.15f, h * 0.97f)
                    lineTo(cx - headR * 0.72f, h * 0.95f)
                    lineTo(cx - headR * 0.70f, headCy + headR * 0.1f)
                    close()
                },
                color = spec.hairColor
            )
            drawPath(
                Path().apply {
                    moveTo(cx + headR * 0.96f, headCy - headR * 0.2f)
                    lineTo(cx + headR * 1.15f, h * 0.97f)
                    lineTo(cx + headR * 0.72f, h * 0.95f)
                    lineTo(cx + headR * 0.70f, headCy + headR * 0.1f)
                    close()
                },
                color = spec.hairColor
            )
        }

        // Kulaklar & Yüz
        drawCircle(Color(0xFFFCD34D), 6f * u, Offset(cx - headR * 0.97f, headCy + 2f * u))
        drawCircle(Color(0xFFFCD34D), 6f * u, Offset(cx + headR * 0.97f, headCy + 2f * u))
        drawOval(
            color = Color(0xFFFDE68A),
            topLeft = Offset(cx - headR, headCy - headR * 1.03f),
            size = Size(headR * 2f, headR * 2.04f)
        )

        // Canlı Renkli Büyük Gözler (Mavi / Yeşil / Kahverengi / Çift Tonlu Ela)
        val eyeY = headCy + 1f * u
        val eyeOff = 10.5f * u
        listOf(cx - eyeOff, cx + eyeOff).forEach { ex ->
            drawOval(
                color = Color.White,
                topLeft = Offset(ex - 6.8f * u, eyeY - 5.4f * u),
                size = Size(13.6f * u, 10.8f * u)
            )
            drawCircle(color = spec.eyeColor.shade(0.75f), radius = 4.9f * u, center = Offset(ex, eyeY))
            drawCircle(color = spec.eyeColor, radius = 4.2f * u, center = Offset(ex, eyeY))
            if (spec.eyeInnerRing != null) {
                drawCircle(color = spec.eyeInnerRing, radius = 2.9f * u, center = Offset(ex, eyeY))
            }
            drawCircle(color = Color(0xFF0F172A), radius = 2.0f * u, center = Offset(ex, eyeY))
            drawCircle(color = Color.White, radius = 1.1f * u, center = Offset(ex - 1.5f * u, eyeY - 1.5f * u))
            drawOval(
                color = Color(0xFF0F172A),
                topLeft = Offset(ex - 6.8f * u, eyeY - 5.4f * u),
                size = Size(13.6f * u, 10.8f * u),
                style = Stroke(width = 1.2f * u)
            )
        }

        // Yanaklar & Gülümseme
        drawOval(Color(0x66FB7185), Offset(cx - headR * 0.72f, headCy + 6f * u), Size(9.5f * u, 5.2f * u))
        drawOval(Color(0x66FB7185), Offset(cx + headR * 0.72f - 9.5f * u, headCy + 6f * u), Size(9.5f * u, 5.2f * u))
        drawArc(
            color = Color(0xFFBE123C),
            startAngle = 15f,
            sweepAngle = 150f,
            useCenter = false,
            topLeft = Offset(cx - 8f * u, headCy + 7.5f * u),
            size = Size(16f * u, 9f * u),
            style = Stroke(width = 2.2f * u, cap = StrokeCap.Round)
        )

        // Ön Saç & Kakül Katmanı
        when (spec.hairStyle) {
            "short" -> {
                drawPath(
                    Path().apply {
                        moveTo(cx - headR * 1.07f, headCy - 1f * u)
                        cubicTo(cx - headR * 1.16f, headCy - headR * 1.32f, cx + headR * 1.16f, headCy - headR * 1.32f, cx + headR * 1.07f, headCy - 1f * u)
                        lineTo(cx + headR * 0.85f, headCy - 11f * u)
                        lineTo(cx + 9f * u, headCy - 14f * u)
                        lineTo(cx, headCy - 8f * u)
                        lineTo(cx - 10f * u, headCy - 14f * u)
                        lineTo(cx - headR * 0.85f, headCy - 10f * u)
                        close()
                    },
                    color = spec.hairColor
                )
            }
            "curly" -> {
                listOf(
                    Offset(-18f, -19f) to 8.5f, Offset(-7f, -23f) to 9.2f,
                    Offset(7f, -23f) to 9.2f, Offset(18f, -19f) to 8.5f
                ).forEach { (off, r) ->
                    val c = Offset(cx + off.x * u, headCy + off.y * u)
                    drawCircle(spec.hairColor, r * u, c)
                    drawCircle(sheenHair.copy(alpha = 0.4f), r * 0.35f * u, Offset(c.x - 1.5f * u, c.y - 2f * u))
                }
            }
            "straight" -> {
                drawPath(
                    Path().apply {
                        moveTo(cx - headR * 1.14f, headCy - headR * 0.08f)
                        cubicTo(cx - headR * 1.16f, headCy - headR * 1.32f, cx + headR * 1.16f, headCy - headR * 1.32f, cx + headR * 1.14f, headCy - headR * 0.08f)
                        lineTo(cx + headR * 0.92f, headCy + headR * 1.08f)
                        lineTo(cx + headR * 0.78f, headCy + headR * 1.02f)
                        lineTo(cx + headR * 0.80f, headCy - 11f * u)
                        lineTo(cx - headR * 0.80f, headCy - 11f * u)
                        lineTo(cx - headR * 0.78f, headCy + headR * 1.02f)
                        lineTo(cx - headR * 0.92f, headCy + headR * 1.08f)
                        close()
                    },
                    color = spec.hairColor
                )
                drawLine(sheenHair.copy(alpha = 0.6f), Offset(cx - headR * 0.58f, headCy - headR * 0.62f), Offset(cx + headR * 0.58f, headCy - headR * 0.62f), strokeWidth = 3.2f * u, cap = StrokeCap.Round)
            }
            "long", "wavy" -> {
                drawPath(
                    Path().apply {
                        moveTo(cx - headR * 1.06f, headCy - 3f * u)
                        cubicTo(cx - headR * 1.14f, headCy - headR * 1.34f, cx + headR * 1.14f, headCy - headR * 1.34f, cx + headR * 1.06f, headCy - 3f * u)
                        quadraticTo(cx + headR * 0.45f, headCy - headR * 0.42f, cx, headCy - headR * 0.65f)
                        quadraticTo(cx - headR * 0.45f, headCy - headR * 0.42f, cx - headR * 1.06f, headCy - 3f * u)
                        close()
                    },
                    color = spec.hairColor
                )
            }
        }
    }
}

@Composable
private fun AvatarCandidate3DCard(
    badgeLabel: String,
    spec: AvatarLookSpec,
    isPicked: Boolean,
    isCorrect: Boolean,
    enabled: Boolean,
    fontFamily: FontFamily,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val offsetY by animateFloatAsState(
        targetValue = if (pressed && enabled) 4f else 0f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "avatarCardPress"
    )
    val borderCol by animateColorAsState(
        targetValue = when {
            isPicked && isCorrect -> Color(0xFF10B981)
            isPicked && !isCorrect -> Color(0xFFF43F5E)
            else -> Color(0xFF8B5CF6)
        },
        label = "avatarCardBorder"
    )
    val bgCol by animateColorAsState(
        targetValue = when {
            isPicked && isCorrect -> Color(0xFFD1FAE5)
            isPicked && !isCorrect -> Color(0xFFFFE4E6)
            else -> Color.White
        },
        label = "avatarCardBg"
    )
    val shape = RoundedCornerShape(20.dp)

    Box(
        modifier = modifier
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = enabled,
                role = Role.Button,
                onClick = onClick
            )
    ) {
        // Alt 3D Taban
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .matchParentSize()
                .padding(top = 5.dp)
                .background(borderCol.shade(0.76f), shape)
        )
        // Üst Kart Yüzeyi
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 5.dp)
                .offset(y = offsetY.dp)
                .clip(shape)
                .background(bgCol)
                .indication(interactionSource, ripple(color = borderCol.copy(alpha = 0.25f)))
                .border(2.5.dp, borderCol, shape)
                .padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .background(borderCol, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = badgeLabel,
                    color = Color.White,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Black,
                    fontFamily = fontFamily
                )
            }
            AvatarCandidatePortraitCanvas(
                spec = spec,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(118.dp)
                    .clip(RoundedCornerShape(14.dp))
            )
        }
    }
}

@Composable
fun AvatarLookBuilderGameScreen(
    onAddStars: (Int) -> Unit,
    onPlaySound: (String) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val palette = LocalAppDesignPalette.current
    val fontFamily = palette.fontFamily
    val isDarkTheme = palette.isDarkTheme
    val btnStyle = AppAppearanceState.getActiveButtonOption()
    val buttonShape = RoundedCornerShape(btnStyle.cornerRadius)

    DisposableEffect(Unit) {
        onDispose { VoiceAudioManager.stopAll() }
    }

    var isStarted by remember { mutableStateOf(false) }
    var quests by remember { mutableStateOf<List<AvatarDetectiveQuest>>(emptyList()) }
    var currentIndex by remember { mutableIntStateOf(0) }
    var candidates by remember { mutableStateOf<List<Pair<AvatarLookSpec, Boolean>>>(emptyList()) }
    var pickedIndex by remember { mutableStateOf<Int?>(null) }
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

    fun prepareQuest(q: AvatarDetectiveQuest) {
        candidates = listOf(q.target to true, q.wrongA to false, q.wrongB to false).shuffled()
        pickedIndex = null
        VoiceAudioManager.playEnglishWord(context, q.speakKey, q.promptEn)
    }

    fun startGame() {
        onPlaySound("pop")
        val list = AVATAR_DETECTIVE_QUESTS.shuffled()
        quests = list
        currentIndex = 0
        streak = 0
        sessionStars = 0
        correctCount = 0
        isFinished = false
        showFeedback = false
        isStarted = true
        prepareQuest(list[0])
    }

    if (!isStarted) {
        Theme3BodyIntroScreen(
            title = "Avatar Detective",
            subtitle = "Grade 2 Theme 3 • Saç & Göz Dedektifi",
            emojiBanner = "🎨🕵️‍♀️✨",
            cardTitle = "Tarif Edilen Arkadaşı Bul!",
            cardDesc = "İngilizce saç şekli, saç rengi ve göz rengi tarifini oku/dinle; yan yana dizilen A, B, C portre kartları arasından doğru karakteri seç!",
            startButtonText = "🎨 Dedektifliği Başlat (10 Görev)",
            accentColor = Color(0xFF7C3AED),
            cardBg = Color(0xFFF5F3FF),
            cardBorder = Color(0xFFA78BFA),
            cardTitleColor = Color(0xFF5B21B6),
            cardDescColor = Color(0xFF4C1D95),
            isDarkTheme = isDarkTheme,
            fontFamily = fontFamily,
            backTestTag = "avatar_detective_back_button",
            startTestTag = "avatar_detective_start_button",
            onBack = onBack,
            onStart = { startGame() }
        )
        return
    }

    if (isFinished) {
        Theme3BodyFinishScreen(
            emoji = "🎨🏆",
            title = "Baş Dedektif Oldun!",
            summary = "${quests.size} karakter görevinden $correctCount tanesini doğru çözdün!",
            sessionStars = sessionStars,
            accentColor = Color(0xFF7C3AED),
            borderColor = Color(0xFFA78BFA),
            buttonShape = buttonShape,
            fontFamily = fontFamily,
            replayTestTag = "avatar_detective_replay_button",
            exitTestTag = "avatar_detective_exit_button",
            onReplay = { startGame() },
            onExit = onBack
        )
        return
    }

    val currentQ = quests[currentIndex]
    val progress = (currentIndex + 1).toFloat() / quests.size.coerceAtLeast(1).toFloat()
    val labels = listOf("A", "B", "C")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Theme3BodyTopBar(
            label = "Görev ${currentIndex + 1} / ${quests.size}  •  ⭐ $sessionStars",
            progress = progress,
            accentColor = Color(0xFF7C3AED),
            trackColor = Color(0xFFEDE9FE),
            fontFamily = fontFamily,
            backTestTag = "avatar_detective_back_button",
            speakTestTag = "avatar_detective_speak_button",
            onBack = { isStarted = false },
            onSpeak = { VoiceAudioManager.playEnglishWord(context, currentQ.speakKey, currentQ.promptEn) }
        )

        // İngilizce & Türkçe Görev Kartı
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            modifier = Modifier
                .fillMaxWidth()
                .border(3.dp, Color(0xFFA78BFA), RoundedCornerShape(24.dp))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "🕵️‍♂️ KİMİ ARIYORUZ?",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Black,
                    fontFamily = fontFamily,
                    color = Color(0xFF7C3AED)
                )
                Text(
                    text = "\"${currentQ.promptEn}\"",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Black,
                    fontFamily = fontFamily,
                    color = Color(0xFF1E1B4B),
                    textAlign = TextAlign.Center
                )
                Text(
                    text = currentQ.promptTr,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = fontFamily,
                    color = Color(0xFF64748B),
                    textAlign = TextAlign.Center
                )
            }
        }

        // Yan Yana 3 Adet Tıklanabilir 3D Portre Kartı (A, B, C)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            candidates.forEachIndexed { idx, (spec, isRight) ->
                AvatarCandidate3DCard(
                    badgeLabel = labels.getOrElse(idx) { "${idx + 1}" },
                    spec = spec,
                    isPicked = pickedIndex == idx,
                    isCorrect = isRight,
                    enabled = pickedIndex == null && !showFeedback,
                    fontFamily = fontFamily,
                    onClick = {
                        if (pickedIndex != null || showFeedback) return@AvatarCandidate3DCard
                        pickedIndex = idx
                        VoiceAudioManager.playEnglishWord(context, currentQ.speakKey, currentQ.promptEn)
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
                        } else {
                            streak = 0
                            lastOk = false
                            lastStars = 0
                            onPlaySound("wrong")
                        }
                        scope.launch {
                            delay(700)
                            showFeedback = true
                        }
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("avatar_candidate_$idx")
                )
            }
        }

        GameOption3DButton(
            text = "🔊 Tarifi Tekrar Dinle",
            baseColor = Color(0xFF7C3AED),
            fontFamily = fontFamily,
            onClick = { VoiceAudioManager.playEnglishWord(context, currentQ.speakKey, currentQ.promptEn) },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("avatar_detective_listen_button")
        )
    }

    if (showFeedback) {
        val pickedLabel = pickedIndex?.let { labels.getOrNull(it) } ?: ""
        val correctLabelLetter = labels.getOrElse(candidates.indexOfFirst { it.second }.coerceAtLeast(0)) { "A" }
        FeedbackModal(
            isOpen = true,
            isCorrect = lastOk,
            wrongWord = "Seçenek $pickedLabel",
            correctWord = "Seçenek $correctLabelLetter: ${currentQ.promptEn}",
            tip = currentQ.tip,
            earnedStars = lastStars,
            wrongLabel = "SEÇİMİN",
            correctLabel = "DOĞRU KARAKTER",
            onContinue = {
                showFeedback = false
                if (currentIndex + 1 >= quests.size) {
                    isFinished = true
                    onPlaySound("win")
                } else {
                    currentIndex += 1
                    prepareQuest(quests[currentIndex])
                }
            }
        )
    }
}

// ---------------------------------------------------------------------------
// Yerel Giriş / Üst Çubuk / Bitiş Yardımcıları
// ---------------------------------------------------------------------------

@Composable
private fun Theme3BodyIntroScreen(
    title: String,
    subtitle: String,
    emojiBanner: String,
    cardTitle: String,
    cardDesc: String,
    startButtonText: String,
    accentColor: Color,
    cardBg: Color,
    cardBorder: Color,
    cardTitleColor: Color,
    cardDescColor: Color,
    isDarkTheme: Boolean,
    fontFamily: FontFamily,
    backTestTag: String,
    startTestTag: String,
    onBack: () -> Unit,
    onStart: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .navigationBarsPadding()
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
                    .testTag(backTestTag)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Geri",
                    tint = Color(0xFF0F172A)
                )
            }
            Spacer(Modifier.width(12.dp))
            Column {
                Text(
                    text = title,
                    fontSize = 21.sp,
                    fontWeight = FontWeight.Black,
                    fontFamily = fontFamily,
                    color = if (isDarkTheme) Color.White else Color(0xFF1E293B)
                )
                Text(
                    text = subtitle,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = fontFamily,
                    color = if (isDarkTheme) Color(0xFFCBD5E1) else Color(0xFF64748B)
                )
            }
        }

        Card(
            shape = RoundedCornerShape(26.dp),
            colors = CardDefaults.cardColors(containerColor = cardBg),
            modifier = Modifier
                .fillMaxWidth()
                .border(2.dp, cardBorder, RoundedCornerShape(26.dp))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(emojiBanner, fontSize = 44.sp)
                Spacer(Modifier.height(6.dp))
                Text(
                    text = cardTitle,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Black,
                    fontFamily = fontFamily,
                    color = cardTitleColor,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = cardDesc,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = fontFamily,
                    color = cardDescColor,
                    textAlign = TextAlign.Center
                )
            }
        }

        GameOption3DButton(
            text = startButtonText,
            baseColor = accentColor,
            fontFamily = fontFamily,
            onClick = onStart,
            modifier = Modifier
                .fillMaxWidth()
                .testTag(startTestTag)
        )
    }
}

@Composable
private fun Theme3BodyTopBar(
    label: String,
    progress: Float,
    accentColor: Color,
    trackColor: Color,
    fontFamily: FontFamily,
    backTestTag: String,
    speakTestTag: String,
    onBack: () -> Unit,
    onSpeak: () -> Unit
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
                onClick = onBack,
                modifier = Modifier
                    .size(48.dp)
                    .testTag(backTestTag)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Geri",
                    tint = Color(0xFF0F172A)
                )
            }
            Text(
                text = label,
                fontWeight = FontWeight.Black,
                fontFamily = fontFamily,
                fontSize = 14.sp,
                color = Color(0xFF0F172A),
                modifier = Modifier.weight(1f)
            )
            IconButton(
                onClick = onSpeak,
                modifier = Modifier
                    .size(48.dp)
                    .testTag(speakTestTag)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                    contentDescription = "İngilizce telaffuzu dinle",
                    tint = accentColor
                )
            }
        }
        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp)),
            color = accentColor,
            trackColor = trackColor
        )
    }
}

@Composable
private fun Theme3BodyFinishScreen(
    emoji: String,
    title: String,
    summary: String,
    sessionStars: Int,
    accentColor: Color,
    borderColor: Color,
    buttonShape: RoundedCornerShape,
    fontFamily: FontFamily,
    replayTestTag: String,
    exitTestTag: String,
    onReplay: () -> Unit,
    onExit: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .navigationBarsPadding()
            .padding(16.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Card(
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            modifier = Modifier
                .fillMaxWidth()
                .border(2.dp, borderColor, RoundedCornerShape(28.dp))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(emoji, fontSize = 52.sp)
                Text(
                    text = title,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Black,
                    fontFamily = fontFamily,
                    color = Color(0xFF0F172A),
                    textAlign = TextAlign.Center
                )
                Text(
                    text = summary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = fontFamily,
                    color = Color(0xFF475569),
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "+$sessionStars ⭐",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Black,
                    fontFamily = fontFamily,
                    color = Color(0xFFD97706)
                )
                Button(
                    onClick = onReplay,
                    colors = ButtonDefaults.buttonColors(containerColor = accentColor),
                    shape = buttonShape,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 56.dp)
                        .testTag(replayTestTag)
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
                        fontFamily = fontFamily,
                        color = Color.White
                    )
                }
                OutlinedButton(
                    onClick = onExit,
                    shape = buttonShape,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 50.dp)
                        .testTag(exitTestTag)
                ) {
                    Text("Derslere Dön", fontWeight = FontWeight.Bold, fontFamily = fontFamily)
                }
            }
        }
    }
}
