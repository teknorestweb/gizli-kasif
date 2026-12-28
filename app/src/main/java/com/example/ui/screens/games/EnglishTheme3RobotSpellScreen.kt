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
import androidx.compose.material.icons.automirrored.rounded.Backspace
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
import androidx.compose.ui.graphics.PathEffect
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
import kotlin.math.cos
import kotlin.math.sin

// ---------------------------------------------------------------------------
// 47. Oyun: Robot Body Doctor (Biyonik Tamir Atölyesi)
// ---------------------------------------------------------------------------

private data class RobotDoctorTask(
    val answer: String,
    val rawKey: String,
    val promptTr: String,
    val part: String,
    val distractors: List<String>,
    val tip: String
)

private val ROBOT_DOCTOR_TASKS = listOf(
    RobotDoctorTask("shoulder", "en_shoulder", "Robotun OMUZ eklemi gevşemiş! Hangi parçayı sıkmalıyız?", "SHOULDER", listOf("knee", "toe"), "Omuz İngilizcede 'shoulder' demektir."),
    RobotDoctorTask("knee", "en_knee", "Robot yürürken DİZ kapağı gıcırdıyor! Hangi parçayı yağlamalıyız?", "KNEE", listOf("shoulder", "ear"), "Diz İngilizcede 'knee' demektir (baştaki 'k' okunmaz!)."),
    RobotDoctorTask("arm", "en_arm", "Robotun sağ KOL sensörü sinyal veriyor! Hangi bölüm?", "ARM", listOf("leg", "foot"), "Kol İngilizcede 'arm' demektir."),
    RobotDoctorTask("hand", "en_hand", "Robot el sallamak için EL parçasını arıyor!", "HAND", listOf("foot", "head"), "El İngilizcede 'hand' demektir."),
    RobotDoctorTask("finger", "en_finger", "Robot düğmeye basmak için EL PARMAĞI ucunu kalibre ediyor!", "FINGER", listOf("toe", "knee"), "El parmağı İngilizcede 'finger' demektir."),
    RobotDoctorTask("leg", "en_leg", "Robotun zıplaması için BACAK yayını güçlendir!", "LEG", listOf("arm", "nose"), "Bacak İngilizcede 'leg' demektir."),
    RobotDoctorTask("foot", "en_foot", "Robotun dengede durması için AYAK tabanını tamir et!", "FOOT", listOf("hand", "ear"), "Ayak İngilizcede 'foot' demektir."),
    RobotDoctorTask("toe", "en_toe", "Robotun en uçtaki AYAK PARMAĞI sensörünü tak!", "TOE", listOf("finger", "mouth"), "Ayak parmağı İngilizcede 'toe' demektir."),
    RobotDoctorTask("head", "en_head", "Robotun ana işlemcisi BAŞ / KAFA bölümünde! Hangisi?", "HEAD", listOf("foot", "knee"), "Baş/kafa İngilizcede 'head' demektir."),
    RobotDoctorTask("eye", "en_eye", "Robotun lazer GÖZ kamerasını temizleyelim!", "EYE", listOf("ear", "mouth"), "Göz İngilizcede 'eye' demektir."),
    RobotDoctorTask("ear", "en_ear", "Robot sesimizi duymak için KULAK mikrofonunu açıyor!", "EAR", listOf("nose", "eye"), "Kulak İngilizcede 'ear' demektir."),
    RobotDoctorTask("mouth", "en_mouth", "Robot şarkı söylemek için AĞIZ hoparlörünü çalıştırıyor!", "MOUTH", listOf("nose", "hand"), "Ağız İngilizcede 'mouth' demektir.")
)

@Composable
private fun BionicRobotCanvas(
    faultyPart: String,
    isRepaired: Boolean,
    isDarkTheme: Boolean,
    radarPulse: Float,
    jumpOffset: Float,
    modifier: Modifier = Modifier
) {
    val fixPaint = remember {
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = android.graphics.Color.WHITE
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
    }

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val u = minOf(w / 280f, h / 215f)
        val cx = w / 2f
        val jumpY = -jumpOffset * 16f * u

        // 1. Teknoloji Stüdyosu Arka Plan & Perspektif Zemin
        drawRect(
            brush = Brush.verticalGradient(
                colors = if (isDarkTheme) {
                    listOf(Color(0xFF0F172A), Color(0xFF1E293B), Color(0xFF0B1120))
                } else {
                    listOf(Color(0xFFE0F2FE), Color(0xFFECFEFF), Color(0xFFCFFAFE))
                }
            )
        )
        // Zemin Platformu ve Izgara Çizgileri
        val floorY = 186f * u
        val gridCol = if (isDarkTheme) Color(0x2238BDF8) else Color(0x330284C7)
        for (gx in 1..7) {
            val xPos = w * (gx / 8f)
            drawLine(gridCol, Offset(xPos, 0f), Offset(xPos, floorY), strokeWidth = 1f * u)
        }
        drawRect(
            color = if (isDarkTheme) Color(0xFF1E3A8A).copy(alpha = 0.35f) else Color(0xFF7DD3FC).copy(alpha = 0.4f),
            topLeft = Offset(0f, floorY),
            size = Size(w, h - floorY)
        )
        drawOval(
            color = if (isDarkTheme) Color(0x66000000) else Color(0x260F172A),
            topLeft = Offset(cx - 52f * u, floorY - 4f * u),
            size = Size(104f * u, 14f * u)
        )

        val metalLight = Color(0xFFE2E8F0)
        val metalMid = Color(0xFF94A3B8)
        val metalDark = Color(0xFF334155)
        val accentBlue = Color(0xFF0284C7)
        val accentCyan = if (isRepaired) Color(0xFF10B981) else Color(0xFF22D3EE)
        val armLift = jumpOffset * 18f * u

        // 2. Bacaklar, Diz Kapakları & Ayaklar / Ayak Parmakları
        val lLegX = cx - 18f * u
        val rLegX = cx + 18f * u
        val legTop = 132f * u + jumpY
        val legBottom = 178f * u + jumpY

        listOf(lLegX, rLegX).forEach { lx ->
            drawRoundRect(
                color = metalMid,
                topLeft = Offset(lx - 8f * u, legTop),
                size = Size(16f * u, legBottom - legTop),
                cornerRadius = CornerRadius(6f * u, 6f * u)
            )
            // Diz Eklemi (yuvarlak cıvata)
            drawCircle(metalDark, 7f * u, Offset(lx, 155f * u + jumpY))
            drawCircle(accentCyan, 3.6f * u, Offset(lx, 155f * u + jumpY))
        }
        // Ayak Tabanları & 3'er Biyonik Ayak Parmağı
        listOf(lLegX - 6f * u, rLegX + 6f * u).forEachIndexed { i, fx ->
            drawRoundRect(
                color = accentBlue,
                topLeft = Offset(fx - 13f * u, legBottom - 3f * u),
                size = Size(26f * u, 12f * u),
                cornerRadius = CornerRadius(5f * u, 5f * u)
            )
            val toeDir = if (i == 0) -1f else 1f
            for (t in 0..2) {
                drawCircle(
                    color = metalLight,
                    radius = 2.6f * u,
                    center = Offset(fx + toeDir * (12f * u), legBottom + (1f + t * 3.4f) * u)
                )
            }
        }

        // 3. Eklemli Omuzlar, Kollar, Eller & 5 Parmak
        val lShoulder = Offset(cx - 38f * u, 82f * u + jumpY)
        val rShoulder = Offset(cx + 38f * u, 82f * u + jumpY)
        val lHand = Offset(cx - 66f * u, 118f * u + jumpY - armLift)
        val rHand = Offset(cx + 66f * u, 118f * u + jumpY - armLift)

        // Kol çubukları
        drawLine(metalMid, lShoulder, lHand, strokeWidth = 10f * u, cap = StrokeCap.Round)
        drawLine(metalMid, rShoulder, rHand, strokeWidth = 10f * u, cap = StrokeCap.Round)
        // Omuz küreleri
        listOf(lShoulder, rShoulder).forEach { sp ->
            drawCircle(metalDark, 9.5f * u, sp)
            drawCircle(accentBlue, 6f * u, sp)
        }
        // Eller & Parmaklar
        listOf(lHand to -1f, rHand to 1f).forEach { (hp, dir) ->
            drawCircle(metalDark, 8f * u, hp)
            drawCircle(metalLight, 5.5f * u, hp)
            val fingers = listOf(
                Offset(dir * 4f, -9f), Offset(dir * 9f, -5f), Offset(dir * 10f, 0f),
                Offset(dir * 8f, 6f), Offset(dir * 3f, 9f)
            )
            fingers.forEach { fo ->
                drawLine(metalLight, hp, Offset(hp.x + fo.x * u, hp.y + fo.y * u), strokeWidth = 2.8f * u, cap = StrokeCap.Round)
            }
        }

        // 4. Robot Gövde & Enerji Çekirdeği
        drawRoundRect(
            brush = Brush.verticalGradient(
                colors = listOf(metalLight, metalMid),
                startY = 74f * u + jumpY,
                endY = 136f * u + jumpY
            ),
            topLeft = Offset(cx - 34f * u, 74f * u + jumpY),
            size = Size(68f * u, 60f * u),
            cornerRadius = CornerRadius(14f * u, 14f * u)
        )
        drawRoundRect(
            color = metalDark,
            topLeft = Offset(cx - 34f * u, 74f * u + jumpY),
            size = Size(68f * u, 60f * u),
            cornerRadius = CornerRadius(14f * u, 14f * u),
            style = Stroke(width = 2.5f * u)
        )
        // Parlayan Enerji Çekirdeği
        val coreCenter = Offset(cx, 102f * u + jumpY)
        drawCircle(accentCyan.copy(alpha = 0.35f), (15f + radarPulse * 3f) * u, coreCenter)
        drawCircle(metalDark, 12f * u, coreCenter)
        drawCircle(accentCyan, 8.5f * u, coreCenter)
        drawCircle(Color.White, 3.2f * u, Offset(coreCenter.x - 2f * u, coreCenter.y - 2f * u))

        // 5. Boyun, Anten, Kulak Mikrofonları & LED Yüz Ekranı
        drawRoundRect(
            color = metalDark,
            topLeft = Offset(cx - 9f * u, 66f * u + jumpY),
            size = Size(18f * u, 11f * u),
            cornerRadius = CornerRadius(3f * u, 3f * u)
        )
        // Anten
        drawLine(metalDark, Offset(cx, 25f * u + jumpY), Offset(cx, 12f * u + jumpY), strokeWidth = 3f * u, cap = StrokeCap.Round)
        val antGlowR = (if (isRepaired) 10f else 6f) * u
        drawCircle(if (isRepaired) Color(0x6634D399) else Color(0x55FACC15), antGlowR * (0.9f + radarPulse * 0.25f), Offset(cx, 10f * u + jumpY))
        drawCircle(if (isRepaired) Color(0xFF10B981) else Color(0xFFFACC15), 4.8f * u, Offset(cx, 10f * u + jumpY))

        // Kulak Mikrofonları
        drawRoundRect(accentBlue, Offset(cx - 34f * u, 38f * u + jumpY), Size(8f * u, 18f * u), CornerRadius(3f * u, 3f * u))
        drawRoundRect(accentBlue, Offset(cx + 26f * u, 38f * u + jumpY), Size(8f * u, 18f * u), CornerRadius(3f * u, 3f * u))

        // Kafa Gövdesi
        drawRoundRect(
            color = metalLight,
            topLeft = Offset(cx - 28f * u, 24f * u + jumpY),
            size = Size(56f * u, 44f * u),
            cornerRadius = CornerRadius(14f * u, 14f * u)
        )
        drawRoundRect(
            color = metalDark,
            topLeft = Offset(cx - 28f * u, 24f * u + jumpY),
            size = Size(56f * u, 44f * u),
            cornerRadius = CornerRadius(14f * u, 14f * u),
            style = Stroke(width = 2.5f * u)
        )
        // LED Visor Ekran
        drawRoundRect(
            color = Color(0xFF0F172A),
            topLeft = Offset(cx - 21f * u, 32f * u + jumpY),
            size = Size(42f * u, 28f * u),
            cornerRadius = CornerRadius(8f * u, 8f * u)
        )
        // LED Gözler
        drawCircle(accentCyan, 4.8f * u, Offset(cx - 10f * u, 42f * u + jumpY))
        drawCircle(Color.White, 1.8f * u, Offset(cx - 11.4f * u, 40.6f * u + jumpY))
        drawCircle(accentCyan, 4.8f * u, Offset(cx + 10f * u, 42f * u + jumpY))
        drawCircle(Color.White, 1.8f * u, Offset(cx + 8.6f * u, 40.6f * u + jumpY))
        // LED Ağız Hoparlörü
        drawArc(
            color = accentCyan,
            startAngle = 15f,
            sweepAngle = 150f,
            useCenter = false,
            topLeft = Offset(cx - 10f * u, 46f * u + jumpY),
            size = Size(20f * u, 10f * u),
            style = Stroke(width = 2.5f * u, cap = StrokeCap.Round)
        )

        // 6. Arızalı / Tamir Edilmiş Parça İşareti
        val targetPos = when (faultyPart) {
            "SHOULDER" -> rShoulder
            "KNEE" -> Offset(rLegX, 155f * u + jumpY)
            "ARM" -> Offset(cx + 53f * u, 101f * u + jumpY - armLift * 0.5f)
            "HAND" -> lHand
            "FINGER" -> Offset(rHand.x + 10f * u, rHand.y)
            "LEG" -> Offset(lLegX, 144f * u + jumpY)
            "FOOT" -> Offset(rLegX + 6f * u, legBottom + 2f * u)
            "TOE" -> Offset(lLegX - 18f * u, legBottom + 4f * u)
            "HEAD" -> Offset(cx, 28f * u + jumpY)
            "EYE" -> Offset(cx + 10f * u, 42f * u + jumpY)
            "EAR" -> Offset(cx - 30f * u, 47f * u + jumpY)
            "MOUTH" -> Offset(cx, 54f * u + jumpY)
            else -> coreCenter
        }

        if (isRepaired) {
            // Parlak zümrüt yeşili kalkan halkası
            drawCircle(Color(0x4410B981), 17f * u, targetPos)
            drawCircle(Color(0xFF10B981), 12.5f * u, targetPos, style = Stroke(width = 3.2f * u))
            drawLine(Color.White, Offset(targetPos.x - 5f * u, targetPos.y), Offset(targetPos.x - 1f * u, targetPos.y + 4f * u), strokeWidth = 2.8f * u, cap = StrokeCap.Round)
            drawLine(Color.White, Offset(targetPos.x - 1f * u, targetPos.y + 4f * u), Offset(targetPos.x + 6f * u, targetPos.y - 4f * u), strokeWidth = 2.8f * u, cap = StrokeCap.Round)
        } else {
            // Yanıp sönen turuncu radar halkası + 4 kıvılcım + "FIX!" etiketi
            val ringR = (10f + radarPulse * 7f) * u
            drawCircle(Color(0x33F97316), ringR, targetPos)
            drawCircle(Color(0xFFF97316), 10.5f * u, targetPos, style = Stroke(width = 2.8f * u))
            val sparkBase = 13f * u + radarPulse * 5f * u
            for (i in 0..3) {
                val ang = Math.toRadians((45 + i * 90).toDouble())
                val sx = targetPos.x + cos(ang).toFloat() * sparkBase
                val sy = targetPos.y + sin(ang).toFloat() * sparkBase
                val ex = targetPos.x + cos(ang).toFloat() * (sparkBase + 6f * u)
                val ey = targetPos.y + sin(ang).toFloat() * (sparkBase + 6f * u)
                drawLine(Color(0xFFFACC15), Offset(sx, sy), Offset(ex, ey), strokeWidth = 2.4f * u, cap = StrokeCap.Round)
            }
            // "FIX!" rozeti (kenardan taşmayacak şekilde)
            val pillW = 36f * u
            val pillH = 16f * u
            val pillX = (targetPos.x - pillW / 2f).coerceIn(6f * u, w - pillW - 6f * u)
            val pillY = (targetPos.y - 29f * u).coerceIn(6f * u, h - pillH - 6f * u)
            drawRoundRect(
                color = Color(0xFFEA580C),
                topLeft = Offset(pillX, pillY),
                size = Size(pillW, pillH),
                cornerRadius = CornerRadius(8f * u, 8f * u)
            )
            fixPaint.textSize = 9.5f * u
            val ty = pillY + pillH / 2f - (fixPaint.descent() + fixPaint.ascent()) / 2f
            drawContext.canvas.nativeCanvas.drawText("FIX!", pillX + pillW / 2f, ty, fixPaint)
        }
    }
}

@Composable
fun RobotBodyDoctorGameScreen(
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

    val infinite = rememberInfiniteTransition(label = "robotRadar")
    val radarPulse by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(720, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "radarPulse"
    )

    var isStarted by remember { mutableStateOf(false) }
    var tasks by remember { mutableStateOf<List<RobotDoctorTask>>(emptyList()) }
    var currentIndex by remember { mutableIntStateOf(0) }
    var currentOptions by remember { mutableStateOf<List<String>>(emptyList()) }
    var pickedOption by remember { mutableStateOf<String?>(null) }
    var isRepaired by remember { mutableStateOf(false) }
    var streak by remember { mutableIntStateOf(0) }
    var sessionStars by remember { mutableIntStateOf(0) }
    var correctCount by remember { mutableIntStateOf(0) }
    var isFinished by remember { mutableStateOf(false) }
    var showFeedback by remember { mutableStateOf(false) }
    var lastOk by remember { mutableStateOf(false) }
    var lastStars by remember { mutableIntStateOf(0) }

    val jumpOffset by animateFloatAsState(
        targetValue = if (isRepaired) 1f else 0f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMediumLow),
        label = "robotJump"
    )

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
        val list = ROBOT_DOCTOR_TASKS.shuffled()
        tasks = list
        currentIndex = 0
        currentOptions = (list[0].distractors + list[0].answer).shuffled()
        pickedOption = null
        isRepaired = false
        streak = 0
        sessionStars = 0
        correctCount = 0
        isFinished = false
        showFeedback = false
        isStarted = true
        VoiceAudioManager.playEnglishWord(context, list[0].rawKey, list[0].answer)
    }

    if (!isStarted) {
        Theme3RobotIntroScreen(
            title = "Robot Body Doctor",
            subtitle = "Grade 2 Theme 3 • Biyonik Tamir Atölyesi",
            emojiBanner = "🤖🔧⚡",
            cardTitle = "Oyuncak Robotu Tamir Et!",
            cardDesc = "Robotun parıldayan radar halkasındaki arızalı vücut parçasını bul (shoulder, knee, arm, hand, finger, leg, foot, toe, head, eye, ear, mouth) ve onu yeniden zıplat!",
            startButtonText = "🤖 Atölyeyi Başlat (12 Görev)",
            accentColor = Color(0xFFEA580C),
            cardBg = Color(0xFFFFF7ED),
            cardBorder = Color(0xFFFB923C),
            cardTitleColor = Color(0xFF9A3412),
            cardDescColor = Color(0xFF7C2D12),
            isDarkTheme = isDarkTheme,
            fontFamily = fontFamily,
            backTestTag = "robot_doctor_back_button",
            startTestTag = "robot_doctor_start_button",
            onBack = onBack,
            onStart = { startGame() }
        )
        return
    }

    if (isFinished) {
        Theme3RobotFinishScreen(
            emoji = "🤖🏆",
            title = "Süper Robot Doktoru!",
            summary = "${tasks.size} biyonik tamirden $correctCount tanesini başarıyla tamamladın!",
            sessionStars = sessionStars,
            accentColor = Color(0xFFEA580C),
            borderColor = Color(0xFFFB923C),
            buttonShape = buttonShape,
            fontFamily = fontFamily,
            replayTestTag = "robot_doctor_replay_button",
            exitTestTag = "robot_doctor_exit_button",
            onReplay = { startGame() },
            onExit = onBack
        )
        return
    }

    val currentT = tasks[currentIndex]
    val progress = (currentIndex + 1).toFloat() / tasks.size.coerceAtLeast(1).toFloat()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Theme3RobotTopBar(
            label = "Tamir ${currentIndex + 1} / ${tasks.size}  •  ⭐ $sessionStars",
            progress = progress,
            accentColor = Color(0xFFEA580C),
            trackColor = Color(0xFFFFEDD5),
            fontFamily = fontFamily,
            backTestTag = "robot_doctor_back_button",
            speakTestTag = "robot_doctor_speak_button",
            onBack = { isStarted = false },
            onSpeak = { VoiceAudioManager.playEnglishWord(context, currentT.rawKey, currentT.answer) }
        )

        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = if (isDarkTheme) Color(0xFF1E293B) else Color.White),
            modifier = Modifier
                .fillMaxWidth()
                .border(3.dp, if (isRepaired) Color(0xFF10B981) else Color(0xFFFB923C), RoundedCornerShape(24.dp))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                BionicRobotCanvas(
                    faultyPart = currentT.part,
                    isRepaired = isRepaired,
                    isDarkTheme = isDarkTheme,
                    radarPulse = radarPulse,
                    jumpOffset = jumpOffset,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(215.dp)
                        .clip(RoundedCornerShape(18.dp))
                )
                Text(
                    text = if (isRepaired) "✅ Tamir edildi: ${currentT.answer}!" else currentT.promptTr,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Black,
                    fontFamily = fontFamily,
                    color = when {
                        isRepaired -> Color(0xFF10B981)
                        isDarkTheme -> Color.White
                        else -> Color(0xFF9A3412)
                    },
                    textAlign = TextAlign.Center
                )
            }
        }

        currentOptions.forEachIndexed { idx, opt ->
            val isPicked = pickedOption == opt
            val isRight = opt == currentT.answer
            GameOption3DButton(
                text = "🔧  $opt",
                baseColor = Color(0xFFEA580C),
                isPicked = isPicked,
                isCorrect = isRight,
                enabled = pickedOption == null && !showFeedback,
                fontFamily = fontFamily,
                onClick = {
                    if (pickedOption != null || showFeedback) return@GameOption3DButton
                    pickedOption = opt
                    VoiceAudioManager.playEnglishWord(context, currentT.rawKey, currentT.answer)
                    if (isRight) {
                        val nextS = streak + 1
                        val earned = if (nextS >= 3) 6 else 3
                        streak = nextS
                        sessionStars += earned
                        correctCount += 1
                        isRepaired = true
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
                        delay(800)
                        showFeedback = true
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("robot_doctor_option_$idx")
            )
        }
    }

    if (showFeedback) {
        FeedbackModal(
            isOpen = true,
            isCorrect = lastOk,
            wrongWord = pickedOption ?: "",
            correctWord = currentT.answer,
            tip = currentT.tip,
            earnedStars = lastStars,
            wrongLabel = "SEÇİMİN",
            correctLabel = "DOĞRU PARÇA",
            onContinue = {
                showFeedback = false
                if (currentIndex + 1 >= tasks.size) {
                    isFinished = true
                    onPlaySound("win")
                } else {
                    currentIndex += 1
                    pickedOption = null
                    isRepaired = false
                    val nextT = tasks[currentIndex]
                    currentOptions = (nextT.distractors + nextT.answer).shuffled()
                    VoiceAudioManager.playEnglishWord(context, nextT.rawKey, nextT.answer)
                }
            }
        )
    }
}

// ---------------------------------------------------------------------------
// 48. Oyun: Trace & Spell (İlkokul Defteri Harf Tamamlama)
// ---------------------------------------------------------------------------

private data class TraceSpellWord(
    val fullWord: String,
    val meaningTr: String,
    val rawKey: String,
    val template: String,
    val missing: List<Char>,
    val distractors: List<Char>,
    val tip: String
)

private val TRACE_SPELL_WORDS = listOf(
    TraceSpellWord("CURLY HAIR", "Kıvırcık saç", "en_curly_hair", "C _ R L _   H A I R", listOf('U', 'Y'), listOf('A', 'E', 'O'), "Kıvırcık saç: C-U-R-L-Y H-A-I-R"),
    TraceSpellWord("WAVY HAIR", "Dalgalı saç", "en_wavy_hair", "W _ V _   H A I R", listOf('A', 'Y'), listOf('E', 'O', 'U'), "Dalgalı saç: W-A-V-Y H-A-I-R"),
    TraceSpellWord("STRAIGHT HAIR", "Düz saç", "en_straight_hair", "S T R _ I G H _   H A I R", listOf('A', 'T'), listOf('E', 'P', 'K'), "Düz saç: S-T-R-A-I-G-H-T H-A-I-R"),
    TraceSpellWord("BLOND HAIR", "Sarı saç", "en_blond_hair", "B L _ N _   H A I R", listOf('O', 'D'), listOf('A', 'T', 'E'), "Sarı saç: B-L-O-N-D H-A-I-R"),
    TraceSpellWord("GREY HAIR", "Gri saç", "en_grey_hair", "G R _ _   H A I R", listOf('E', 'Y'), listOf('A', 'I', 'O'), "Gri saç: G-R-E-Y H-A-I-R"),
    TraceSpellWord("HAZEL EYES", "Ela gözler", "en_hazel_eyes", "H _ Z _ L   E Y E S", listOf('A', 'E'), listOf('O', 'I', 'U'), "Ela gözler: H-A-Z-E-L E-Y-E-S"),
    TraceSpellWord("GREEN EYES", "Yeşil gözler", "en_green_eyes", "G R _ _ N   E Y E S", listOf('E', 'E'), listOf('A', 'I', 'O'), "Yeşil gözler: G-R-E-E-N E-Y-E-S"),
    TraceSpellWord("BROWN EYES", "Kahverengi gözler", "en_brown_eyes", "B R _ _ N   E Y E S", listOf('O', 'W'), listOf('A', 'V', 'U'), "Kahverengi gözler: B-R-O-W-N E-Y-E-S"),
    TraceSpellWord("SHOULDER", "Omuz", "en_shoulder", "S H _ U L D _ R", listOf('O', 'E'), listOf('A', 'I', 'U'), "Omuz: S-H-O-U-L-D-E-R"),
    TraceSpellWord("FINGER", "El parmağı", "en_finger", "F _ N G _ R", listOf('I', 'E'), listOf('A', 'O', 'U'), "El parmağı: F-I-N-G-E-R"),
    TraceSpellWord("KNEE", "Diz", "en_knee", "K N _ _", listOf('E', 'E'), listOf('A', 'I', 'O'), "Diz: K-N-E-E"),
    TraceSpellWord("MOUTH", "Ağız", "en_mouth", "M _ _ T H", listOf('O', 'U'), listOf('A', 'E', 'I'), "Ağız: M-O-U-T-H")
)

private fun buildDisplaySlots(fullWord: String, template: String): List<List<Triple<Char, Int, Boolean>>> {
    // Returns list of lines; each char is (actualChar, missingSlotIndex or -1, isMissing)
    val words = fullWord.split(" ")
    val templateWords = template.split(Regex("\\s{2,}")).map { it.replace(" ", "") }
    var missingCounter = 0
    return words.mapIndexed { wIdx, word ->
        val tmpl = templateWords.getOrElse(wIdx) { word }
        word.mapIndexed { cIdx, ch ->
            val tCh = tmpl.getOrElse(cIdx) { ch }
            if (tCh == '_') {
                val slot = missingCounter++
                Triple(ch, slot, true)
            } else {
                Triple(ch, -1, false)
            }
        }
    }
}

@Composable
private fun HandwritingNotebookCanvas(
    lines: List<List<Triple<Char, Int, Boolean>>>,
    filledLetters: List<Char>,
    pencilBob: Float,
    modifier: Modifier = Modifier
) {
    val inkPaint = remember {
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
        }
    }
    val tracePaint = remember {
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
            style = Paint.Style.STROKE
        }
    }

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val u = minOf(w / 320f, h / 165f)

        // 1. Sıcak Defter Kâğıdı Arka Planı & Sol Spiral Halkaları
        drawRect(color = Color(0xFFFFFBEB))
        drawLine(Color(0xFFFCA5A5), Offset(28f * u, 0f), Offset(28f * u, h), strokeWidth = 1.6f * u)
        for (i in 0..4) {
            val ry = (20f + i * 31f) * u
            drawCircle(Color(0xFFCBD5E1), 5.2f * u, Offset(10f * u, ry))
            drawCircle(Color(0xFF475569), 3.4f * u, Offset(10f * u, ry))
        }

        // 2. Gerçek İlkokul 4 Çizgili Yazı Kılavuzu (1 veya 2 satır)
        val lineCount = lines.size.coerceAtLeast(1)
        val bandHeight = if (lineCount == 1) 72f * u else 58f * u
        val startTop = if (lineCount == 1) 48f * u else 24f * u
        val lineGap = if (lineCount == 1) 0f else 18f * u
        val dashEffect = PathEffect.dashPathEffect(floatArrayOf(6f * u, 4f * u))

        lines.forEachIndexed { lineIdx, chars ->
            val topY = startTop + lineIdx * (bandHeight + lineGap)
            val midY = topY + bandHeight * 0.48f
            val baseY = topY + bandHeight * 0.86f
            val bottomY = topY + bandHeight

            // Üst pembe/mavi kılavuz çizgisi
            drawLine(Color(0xFF60A5FA), Offset(32f * u, topY), Offset(w - 14f * u, topY), strokeWidth = 1.4f * u)
            // Orta kesikli çizgi (trace kılavuzu)
            drawLine(Color(0xFFF472B6), Offset(32f * u, midY), Offset(w - 14f * u, midY), strokeWidth = 1.4f * u, pathEffect = dashEffect)
            // Alt taban çizgisi (ana yazı hattı)
            drawLine(Color(0xFF2563EB), Offset(32f * u, baseY), Offset(w - 14f * u, baseY), strokeWidth = 2.0f * u)
            // En alt sınır çizgisi
            drawLine(Color(0x6660A5FA), Offset(32f * u, bottomY), Offset(w - 14f * u, bottomY), strokeWidth = 1.0f * u)

            // Harfleri çiz
            val usableW = (w - 56f * u).coerceAtLeast(120f * u)
            val charStep = (usableW / chars.size.coerceAtLeast(1)).coerceAtMost(32f * u)
            val rowStartX = 36f * u + (usableW - charStep * chars.size) / 2f + charStep / 2f
            val textSizePx = (if (lineCount == 1) 36f else 31f) * u
            inkPaint.textSize = textSizePx
            tracePaint.textSize = textSizePx
            tracePaint.strokeWidth = 1.6f * u

            chars.forEachIndexed { cIdx, (actualChar, slotIdx, isMissing) ->
                val cx = rowStartX + cIdx * charStep
                if (!isMissing) {
                    // Mevcut harf — koyu mürekkep
                    inkPaint.color = android.graphics.Color.rgb(15, 23, 42)
                    drawContext.canvas.nativeCanvas.drawText(actualChar.toString(), cx, baseY - 2f * u, inkPaint)
                } else {
                    val chosen = filledLetters.getOrNull(slotIdx)
                    if (chosen != null) {
                        val isMatch = chosen == actualChar
                        // Altın/zümrüt parıltı arka planı
                        drawCircle(
                            color = if (isMatch) Color(0x55FACC15) else Color(0x44FB7185),
                            radius = 16f * u,
                            center = Offset(cx, baseY - 12f * u)
                        )
                        inkPaint.color = if (isMatch) {
                            android.graphics.Color.rgb(15, 118, 110)
                        } else {
                            android.graphics.Color.rgb(225, 29, 72)
                        }
                        drawContext.canvas.nativeCanvas.drawText(chosen.toString(), cx, baseY - 2f * u, inkPaint)
                    } else {
                        // Eksik noktalı iz (trace) stili + alt boşluk vurgusu
                        val isNext = slotIdx == filledLetters.size
                        if (isNext) {
                            drawRoundRect(
                                color = Color(0x44FDE047),
                                topLeft = Offset(cx - charStep * 0.42f, topY + 6f * u),
                                size = Size(charStep * 0.84f, baseY - topY - 4f * u),
                                cornerRadius = CornerRadius(6f * u, 6f * u)
                            )
                        }
                        tracePaint.color = android.graphics.Color.argb(95, 100, 116, 139)
                        drawContext.canvas.nativeCanvas.drawText(actualChar.toString(), cx, baseY - 2f * u, tracePaint)
                        drawLine(
                            color = if (isNext) Color(0xFFD97706) else Color(0xFF94A3B8),
                            start = Offset(cx - charStep * 0.34f, baseY + 2f * u),
                            end = Offset(cx + charStep * 0.34f, baseY + 2f * u),
                            strokeWidth = if (isNext) 2.8f * u else 1.8f * u,
                            cap = StrokeCap.Round
                        )
                    }
                }
            }
        }

        // 3. Sağ Üstte Hareketli Kurşun Kalem Çizimi
        val px = w - 26f * u
        val py = 16f * u + pencilBob * 6f * u
        val pencilBody = Path().apply {
            moveTo(px, py)
            lineTo(px + 10f * u, py - 10f * u)
            lineTo(px + 16f * u, py - 4f * u)
            lineTo(px + 6f * u, py + 6f * u)
            close()
        }
        drawPath(pencilBody, color = Color(0xFFFACC15))
        drawPath(pencilBody, color = Color(0xFFB45309), style = Stroke(width = 1.2f * u))
        // Kalem ucu
        val tip = Path().apply {
            moveTo(px - 4f * u, py + 10f * u)
            lineTo(px, py)
            lineTo(px + 6f * u, py + 6f * u)
            close()
        }
        drawPath(tip, color = Color(0xFFFDE68A))
        drawCircle(Color(0xFF0F172A), 1.8f * u, Offset(px - 3.5f * u, py + 9.5f * u))
    }
}

@Composable
private fun WoodLetter3DTile(
    letter: Char,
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
        label = "woodTileY"
    )
    val bg by animateColorAsState(
        targetValue = if (enabled) Color(0xFFD97706) else Color(0xFFE2E8F0),
        label = "woodTileBg"
    )
    val lip = if (enabled) Color(0xFF92400E) else Color(0xFFCBD5E1)
    val shape = RoundedCornerShape(16.dp)

    Box(
        modifier = modifier
            .heightIn(min = 58.dp)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = enabled,
                role = Role.Button,
                onClick = onClick
            )
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .matchParentSize()
                .padding(top = 5.dp)
                .background(lip, shape)
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 5.dp)
                .offset(y = offsetY.dp)
                .heightIn(min = 53.dp)
                .clip(shape)
                .background(bg)
                .indication(interactionSource, ripple(color = Color.White.copy(alpha = 0.35f)))
                .border(2.dp, if (enabled) Color(0xFFFDE68A) else Color(0xFFCBD5E1), shape),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = letter.toString(),
                fontSize = 24.sp,
                fontWeight = FontWeight.Black,
                fontFamily = fontFamily,
                color = if (enabled) Color.White else Color(0xFF94A3B8)
            )
        }
    }
}

@Composable
fun TraceAndSpellWordsGameScreen(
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

    val pencilTransition = rememberInfiniteTransition(label = "pencilBob")
    val pencilBob by pencilTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(900, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "pencilAnim"
    )

    var isStarted by remember { mutableStateOf(false) }
    var words by remember { mutableStateOf<List<TraceSpellWord>>(emptyList()) }
    var currentIndex by remember { mutableIntStateOf(0) }
    var tileLetters by remember { mutableStateOf<List<Char>>(emptyList()) }
    var usedTileIndices by remember { mutableStateOf<List<Int>>(emptyList()) }
    var streak by remember { mutableIntStateOf(0) }
    var sessionStars by remember { mutableIntStateOf(0) }
    var correctCount by remember { mutableIntStateOf(0) }
    var isFinished by remember { mutableStateOf(false) }
    var showFeedback by remember { mutableStateOf(false) }
    var lastOk by remember { mutableStateOf(false) }
    var lastStars by remember { mutableIntStateOf(0) }
    var isEvaluating by remember { mutableStateOf(false) }

    BackHandler {
        if (showFeedback) {
            showFeedback = false
        } else if (isStarted && !isFinished) {
            isStarted = false
        } else {
            onBack()
        }
    }

    fun setupWord(w: TraceSpellWord) {
        tileLetters = (w.missing + w.distractors).shuffled()
        usedTileIndices = emptyList()
        isEvaluating = false
        VoiceAudioManager.playEnglishWord(context, w.rawKey, w.fullWord)
    }

    fun startGame() {
        onPlaySound("pop")
        val list = TRACE_SPELL_WORDS.shuffled()
        words = list
        currentIndex = 0
        streak = 0
        sessionStars = 0
        correctCount = 0
        isFinished = false
        showFeedback = false
        isStarted = true
        setupWord(list[0])
    }

    if (!isStarted) {
        Theme3RobotIntroScreen(
            title = "Trace & Spell",
            subtitle = "Grade 2 Theme 3 • İlkokul Harf Defteri",
            emojiBanner = "✏️📓🔤",
            cardTitle = "Noktalı Harfleri Tamamla!",
            cardDesc = "4 çizgili güzel yazı defterinde soluk görünen 2 eksik harfi alttaki ahşap harf taşlarıyla sırayla tamamla ve doğru İngilizce telaffuzunu dinle!",
            startButtonText = "✏️ Defteri Aç (12 Kelime)",
            accentColor = Color(0xFFB45309),
            cardBg = Color(0xFFFFFBEB),
            cardBorder = Color(0xFFFBBF24),
            cardTitleColor = Color(0xFF92400E),
            cardDescColor = Color(0xFF78350F),
            isDarkTheme = isDarkTheme,
            fontFamily = fontFamily,
            backTestTag = "trace_spell_back_button",
            startTestTag = "trace_spell_start_button",
            onBack = onBack,
            onStart = { startGame() }
        )
        return
    }

    if (isFinished) {
        Theme3RobotFinishScreen(
            emoji = "✏️🏆",
            title = "Güzel Yazı Şampiyonu!",
            summary = "${words.size} defter kelimesinden $correctCount tanesini hatasız tamamladın!",
            sessionStars = sessionStars,
            accentColor = Color(0xFFB45309),
            borderColor = Color(0xFFFBBF24),
            buttonShape = buttonShape,
            fontFamily = fontFamily,
            replayTestTag = "trace_spell_replay_button",
            exitTestTag = "trace_spell_exit_button",
            onReplay = { startGame() },
            onExit = onBack
        )
        return
    }

    val currentW = words[currentIndex]
    val progress = (currentIndex + 1).toFloat() / words.size.coerceAtLeast(1).toFloat()
    val lines = remember(currentW) { buildDisplaySlots(currentW.fullWord, currentW.template) }
    val filledLetters = usedTileIndices.map { tileLetters[it] }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Theme3RobotTopBar(
            label = "Kelime ${currentIndex + 1} / ${words.size}  •  ⭐ $sessionStars",
            progress = progress,
            accentColor = Color(0xFFB45309),
            trackColor = Color(0xFFFEF3C7),
            fontFamily = fontFamily,
            backTestTag = "trace_spell_back_button",
            speakTestTag = "trace_spell_speak_button",
            onBack = { isStarted = false },
            onSpeak = { VoiceAudioManager.playEnglishWord(context, currentW.rawKey, currentW.fullWord) }
        )

        // Özel Canvas 4 Çizgili İlkokul Yazı Defteri
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFFFFBEB)),
            modifier = Modifier
                .fillMaxWidth()
                .border(3.dp, Color(0xFFFBBF24), RoundedCornerShape(24.dp))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                HandwritingNotebookCanvas(
                    lines = lines,
                    filledLetters = filledLetters,
                    pencilBob = pencilBob,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(165.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .border(1.5.dp, Color(0xFFFDE68A), RoundedCornerShape(16.dp))
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Anlamı: ${currentW.meaningTr}",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Black,
                        fontFamily = fontFamily,
                        color = Color(0xFF92400E)
                    )
                    IconButton(
                        onClick = {
                            if (usedTileIndices.isNotEmpty() && !isEvaluating) {
                                onPlaySound("pop")
                                usedTileIndices = usedTileIndices.dropLast(1)
                            }
                        },
                        enabled = usedTileIndices.isNotEmpty() && !isEvaluating,
                        modifier = Modifier
                            .size(48.dp)
                            .background(Color(0xFFFEF3C7), CircleShape)
                            .testTag("trace_spell_undo_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Backspace,
                            contentDescription = "Son harfi sil",
                            tint = if (usedTileIndices.isNotEmpty()) Color(0xFF92400E) else Color(0xFFCBD5E1)
                        )
                    }
                }
            }
        }

        // 5 Adet 3D Ahşap Harf Taşı
        Text(
            text = "EKSİK ${currentW.missing.size} HARFİ SIRAYLA SEÇ:",
            fontSize = 12.sp,
            fontWeight = FontWeight.Black,
            fontFamily = fontFamily,
            color = if (isDarkTheme) Color(0xFFFDE68A) else Color(0xFF78350F)
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            tileLetters.forEachIndexed { idx, ch ->
                val isUsed = usedTileIndices.contains(idx)
                WoodLetter3DTile(
                    letter = ch,
                    enabled = !isUsed && !isEvaluating && !showFeedback && usedTileIndices.size < currentW.missing.size,
                    fontFamily = fontFamily,
                    onClick = {
                        if (isUsed || isEvaluating || showFeedback) return@WoodLetter3DTile
                        val nextUsed = usedTileIndices + idx
                        usedTileIndices = nextUsed
                        onPlaySound("pop")
                        if (nextUsed.size == currentW.missing.size) {
                            isEvaluating = true
                            val pickedChars = nextUsed.map { tileLetters[it] }
                            val isRight = pickedChars == currentW.missing
                            VoiceAudioManager.playEnglishWord(context, currentW.rawKey, currentW.fullWord)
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
                                delay(750)
                                showFeedback = true
                            }
                        }
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("trace_spell_tile_$idx")
                )
            }
        }
    }

    if (showFeedback) {
        FeedbackModal(
            isOpen = true,
            isCorrect = lastOk,
            wrongWord = filledLetters.joinToString(" - "),
            correctWord = currentW.fullWord,
            tip = currentW.tip,
            earnedStars = lastStars,
            wrongLabel = "YAZDIĞIN",
            correctLabel = "DOĞRU YAZILIŞ",
            onContinue = {
                showFeedback = false
                if (currentIndex + 1 >= words.size) {
                    isFinished = true
                    onPlaySound("win")
                } else {
                    currentIndex += 1
                    setupWord(words[currentIndex])
                }
            }
        )
    }
}

// ---------------------------------------------------------------------------
// Yerel Giriş / Üst Çubuk / Bitiş Yardımcıları
// ---------------------------------------------------------------------------

@Composable
private fun Theme3RobotIntroScreen(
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
private fun Theme3RobotTopBar(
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
private fun Theme3RobotFinishScreen(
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
