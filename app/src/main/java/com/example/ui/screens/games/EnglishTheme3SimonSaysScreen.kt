package com.example.ui.screens.games

import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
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
import androidx.compose.material3.Surface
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
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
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
// 49. Oyun: Simon Says: Body, Eyes & Hair Arena (Grade 2 Theme 3 Final)
// ---------------------------------------------------------------------------

private data class SimonOption(
    val wordEn: String,
    val labelTr: String,
    val emoji: String
)

private data class SimonTask(
    val wordEn: String,
    val rawKey: String,
    val commandEn: String,
    val hintTr: String,
    val visualIcon: String,
    val category: String,
    val distractors: List<Pair<String, String>>
)

private val SIMON_WORD_EMOJI: Map<String, String> = mapOf(
    "shoulder" to "🤷",
    "knee" to "🦵",
    "finger" to "☝️",
    "toe" to "🦶",
    "curly hair" to "👩‍🦱",
    "wavy hair" to "🌊",
    "straight hair" to "👩",
    "blond hair" to "👱",
    "grey hair" to "🧓",
    "short hair" to "💇",
    "long hair" to "💇‍♀️",
    "black hair" to "🖤",
    "brown hair" to "🤎",
    "hazel eyes" to "👁️",
    "green eyes" to "💚",
    "blue eyes" to "💙",
    "brown eyes" to "🤎",
    "eye" to "👀",
    "ear" to "👂",
    "mouth" to "👄",
    "nose" to "👃",
    "arm" to "💪",
    "hand" to "✋",
    "leg" to "🦵",
    "foot" to "👟",
    "head" to "🙂",
    "hair" to "🦱"
)

private val SIMON_SAYS_TASKS = listOf(
    SimonTask(
        wordEn = "shoulder",
        rawKey = "en_shoulder",
        commandEn = "Simon says: Touch your SHOULDER!",
        hintTr = "Omuz",
        visualIcon = "🤷",
        category = "BODY",
        distractors = listOf("knee" to "Diz", "toe" to "Ayak parmağı", "ear" to "Kulak")
    ),
    SimonTask(
        wordEn = "knee",
        rawKey = "en_knee",
        commandEn = "Simon says: Point to your KNEE!",
        hintTr = "Diz",
        visualIcon = "🦵",
        category = "BODY",
        distractors = listOf("shoulder" to "Omuz", "hand" to "El", "nose" to "Burun")
    ),
    SimonTask(
        wordEn = "finger",
        rawKey = "en_finger",
        commandEn = "Simon says: Show your FINGER!",
        hintTr = "El parmağı",
        visualIcon = "☝️",
        category = "BODY",
        distractors = listOf("toe" to "Ayak parmağı", "foot" to "Ayak", "mouth" to "Ağız")
    ),
    SimonTask(
        wordEn = "toe",
        rawKey = "en_toe",
        commandEn = "Simon says: Wiggle your TOE!",
        hintTr = "Ayak parmağı",
        visualIcon = "🦶",
        category = "BODY",
        distractors = listOf("finger" to "El parmağı", "arm" to "Kol", "head" to "Baş")
    ),
    SimonTask(
        wordEn = "curly hair",
        rawKey = "en_curly_hair",
        commandEn = "Simon says: Find CURLY HAIR!",
        hintTr = "Kıvırcık saç",
        visualIcon = "👩‍🦱",
        category = "HAIR",
        distractors = listOf("straight hair" to "Düz saç", "blond hair" to "Sarı saç", "grey hair" to "Gri saç")
    ),
    SimonTask(
        wordEn = "wavy hair",
        rawKey = "en_wavy_hair",
        commandEn = "Simon says: Find WAVY HAIR!",
        hintTr = "Dalgalı saç",
        visualIcon = "🌊",
        category = "HAIR",
        distractors = listOf("short hair" to "Kısa saç", "black hair" to "Siyah saç", "blue eyes" to "Mavi gözler")
    ),
    SimonTask(
        wordEn = "straight hair",
        rawKey = "en_straight_hair",
        commandEn = "Simon says: Find STRAIGHT HAIR!",
        hintTr = "Düz saç",
        visualIcon = "👩",
        category = "HAIR",
        distractors = listOf("curly hair" to "Kıvırcık saç", "hazel eyes" to "Ela gözler", "brown hair" to "Kahverengi saç")
    ),
    SimonTask(
        wordEn = "blond hair",
        rawKey = "en_blond_hair",
        commandEn = "Simon says: Show BLOND HAIR!",
        hintTr = "Sarı saç",
        visualIcon = "👱",
        category = "HAIR",
        distractors = listOf("black hair" to "Siyah saç", "grey hair" to "Gri saç", "green eyes" to "Yeşil gözler")
    ),
    SimonTask(
        wordEn = "grey hair",
        rawKey = "en_grey_hair",
        commandEn = "Simon says: Show GREY HAIR!",
        hintTr = "Gri saç",
        visualIcon = "🧓",
        category = "HAIR",
        distractors = listOf("blond hair" to "Sarı saç", "brown hair" to "Kahverengi saç", "long hair" to "Uzun saç")
    ),
    SimonTask(
        wordEn = "hazel eyes",
        rawKey = "en_hazel_eyes",
        commandEn = "Simon says: Find HAZEL EYES!",
        hintTr = "Ela gözler",
        visualIcon = "👁️",
        category = "EYES",
        distractors = listOf("blue eyes" to "Mavi gözler", "black hair" to "Siyah saç", "ear" to "Kulak")
    ),
    SimonTask(
        wordEn = "green eyes",
        rawKey = "en_green_eyes",
        commandEn = "Simon says: Find GREEN EYES!",
        hintTr = "Yeşil gözler",
        visualIcon = "💚",
        category = "EYES",
        distractors = listOf("brown eyes" to "Kahverengi gözler", "blue eyes" to "Mavi gözler", "mouth" to "Ağız")
    ),
    SimonTask(
        wordEn = "blue eyes",
        rawKey = "en_blue_eyes",
        commandEn = "Simon says: Find BLUE EYES!",
        hintTr = "Mavi gözler",
        visualIcon = "💙",
        category = "EYES",
        distractors = listOf("green eyes" to "Yeşil gözler", "hazel eyes" to "Ela gözler", "nose" to "Burun")
    ),
    SimonTask(
        wordEn = "mouth",
        rawKey = "en_mouth",
        commandEn = "Simon says: Smile with your MOUTH!",
        hintTr = "Ağız",
        visualIcon = "👄",
        category = "BODY",
        distractors = listOf("nose" to "Burun", "ear" to "Kulak", "eye" to "Göz")
    ),
    SimonTask(
        wordEn = "nose",
        rawKey = "en_nose",
        commandEn = "Simon says: Touch your NOSE!",
        hintTr = "Burun",
        visualIcon = "👃",
        category = "BODY",
        distractors = listOf("mouth" to "Ağız", "hand" to "El", "foot" to "Ayak")
    ),
    SimonTask(
        wordEn = "arm",
        rawKey = "en_arm",
        commandEn = "Simon says: Raise your ARM!",
        hintTr = "Kol",
        visualIcon = "💪",
        category = "BODY",
        distractors = listOf("leg" to "Bacak", "foot" to "Ayak", "toe" to "Ayak parmağı")
    ),
    SimonTask(
        wordEn = "foot",
        rawKey = "en_foot",
        commandEn = "Simon says: Stamp your FOOT!",
        hintTr = "Ayak",
        visualIcon = "👟",
        category = "BODY",
        distractors = listOf("hand" to "El", "head" to "Baş", "hair" to "Saç")
    )
)

private fun buildSimonOptions(task: SimonTask): List<SimonOption> {
    val correct = SimonOption(
        wordEn = task.wordEn,
        labelTr = task.hintTr,
        emoji = task.visualIcon
    )
    val others = task.distractors.map { (en, tr) ->
        SimonOption(
            wordEn = en,
            labelTr = tr,
            emoji = SIMON_WORD_EMOJI[en] ?: "⭐"
        )
    }
    return (others + correct).shuffled()
}

private fun categoryAccentColors(category: String): Pair<Color, Color> = when (category) {
    "HAIR" -> Color(0xFFA855F7) to Color(0xFFF472B6)
    "EYES" -> Color(0xFF10B981) to Color(0xFF2DD4BF)
    else -> Color(0xFF06B6D4) to Color(0xFF3B82F6)
}

private fun categoryBadgeLabel(category: String): String = when (category) {
    "HAIR" -> "HAIR • SAÇ"
    "EYES" -> "EYES • GÖZ"
    else -> "BODY • VÜCUT"
}

private fun DrawScope.drawFourPointStar(
    center: Offset,
    outerRadius: Float,
    color: Color
) {
    val inner = outerRadius * 0.36f
    val path = Path().apply {
        for (i in 0 until 8) {
            val angle = Math.toRadians((i * 45.0) - 90.0)
            val r = if (i % 2 == 0) outerRadius else inner
            val px = center.x + (cos(angle) * r).toFloat()
            val py = center.y + (sin(angle) * r).toFloat()
            if (i == 0) moveTo(px, py) else lineTo(px, py)
        }
        close()
    }
    drawPath(path, color = color)
}

@Composable
private fun SimonSaysArenaCanvas(
    category: String,
    streak: Int,
    isCelebrating: Boolean,
    ringAngleDeg: Float,
    pulse: Float,
    jumpProgress: Float,
    modifier: Modifier = Modifier
) {
    val (primaryNeon, secondaryNeon) = categoryAccentColors(category)
    val isComboFire = streak >= 3
    val ringColorA = if (isComboFire) Color(0xFFFBBF24) else primaryNeon
    val ringColorB = if (isComboFire) Color(0xFFF97316) else secondaryNeon

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val u = minOf(w / 320f, h / 170f)
        val cx = w / 2f
        val cy = h * 0.52f

        // 1. Gece Yarışma Stüdyosu Arka Planı
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(Color(0xFF0B1120), Color(0xFF1E1B4B), Color(0xFF0F172A))
            )
        )

        // 2. Nefes Alıp Parlayan Neon Spot Işıkları
        val spotAlpha = 0.16f + pulse * 0.16f
        val sway = (pulse - 0.5f) * 20f * u
        val leftBeam = Path().apply {
            moveTo(14f * u, 0f)
            lineTo(54f * u, 0f)
            lineTo(cx + 38f * u + sway, h)
            lineTo(cx - 72f * u + sway, h)
            close()
        }
        drawPath(
            path = leftBeam,
            brush = Brush.verticalGradient(
                colors = listOf(ringColorA.copy(alpha = spotAlpha * 1.4f), Color.Transparent)
            )
        )
        val rightBeam = Path().apply {
            moveTo(w - 54f * u, 0f)
            lineTo(w - 14f * u, 0f)
            lineTo(cx + 72f * u - sway, h)
            lineTo(cx - 38f * u - sway, h)
            close()
        }
        drawPath(
            path = rightBeam,
            brush = Brush.verticalGradient(
                colors = listOf(ringColorB.copy(alpha = spotAlpha * 1.4f), Color.Transparent)
            )
        )

        // Arka sahne küçük yıldız ışıkları
        val bgStars = listOf(
            Offset(0.10f, 0.24f), Offset(0.18f, 0.72f), Offset(0.24f, 0.18f),
            Offset(0.76f, 0.20f), Offset(0.84f, 0.74f), Offset(0.91f, 0.28f)
        )
        bgStars.forEachIndexed { idx, pt ->
            val twinkle = if (idx % 2 == 0) pulse else 1f - pulse
            drawFourPointStar(
                center = Offset(w * pt.x, h * pt.y),
                outerRadius = (4.5f + twinkle * 3.5f) * u,
                color = (if (idx % 2 == 0) ringColorA else Color(0xFFFDE68A)).copy(alpha = 0.45f + twinkle * 0.45f)
            )
        }

        // 3. Işıklı Sahne Zemin Platformu
        val floorY = h - 18f * u
        drawOval(
            brush = Brush.radialGradient(
                colors = listOf(ringColorA.copy(alpha = 0.42f), Color.Transparent),
                center = Offset(cx, floorY),
                radius = 96f * u
            ),
            topLeft = Offset(cx - 96f * u, floorY - 12f * u),
            size = Size(192f * u, 24f * u)
        )
        drawOval(
            color = ringColorA.copy(alpha = 0.6f),
            topLeft = Offset(cx - 72f * u, floorY - 7f * u),
            size = Size(144f * u, 14f * u),
            style = Stroke(width = 2f * u)
        )

        // 4. Dönen Yıldızlı Simon Says Enerji Halkası
        val outerR = (63f + pulse * 4f) * u
        val innerR = (50f + pulse * 2.5f) * u

        // Yumuşak neon hale
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    (if (isCelebrating) Color(0xFF34D399) else ringColorA).copy(alpha = 0.28f),
                    Color.Transparent
                ),
                center = Offset(cx, cy),
                radius = outerR + 18f * u
            ),
            radius = outerR + 18f * u,
            center = Offset(cx, cy)
        )

        // Dış dönen kesikli halka
        drawArc(
            color = ringColorA,
            startAngle = ringAngleDeg,
            sweepAngle = 290f,
            useCenter = false,
            topLeft = Offset(cx - outerR, cy - outerR),
            size = Size(outerR * 2f, outerR * 2f),
            style = Stroke(
                width = 3.5f * u,
                cap = StrokeCap.Round,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(14f * u, 10f * u), 0f)
            )
        )

        // Ters dönen iç enerji halkası
        drawArc(
            color = if (isCelebrating) Color(0xFF34D399) else ringColorB,
            startAngle = -ringAngleDeg * 1.4f,
            sweepAngle = 220f,
            useCenter = false,
            topLeft = Offset(cx - innerR, cy - innerR),
            size = Size(innerR * 2f, innerR * 2f),
            style = Stroke(width = 2.6f * u, cap = StrokeCap.Round)
        )

        // Halka üzerinde dönen yıldızlar & kombo altın alev parıltıları
        val orbCount = if (isComboFire) 8 else 4
        for (i in 0 until orbCount) {
            val angleDeg = ringAngleDeg + (i * (360f / orbCount))
            val rad = Math.toRadians(angleDeg.toDouble())
            val sx = cx + (cos(rad) * outerR).toFloat()
            val sy = cy + (sin(rad) * outerR).toFloat()
            drawFourPointStar(
                center = Offset(sx, sy),
                outerRadius = (if (isComboFire) 9.5f else 7.2f) * u,
                color = if (isComboFire) {
                    if (i % 2 == 0) Color(0xFFFDE047) else Color(0xFFFB923C)
                } else {
                    if (i % 2 == 0) Color(0xFFFDE68A) else Color.White
                }
            )
        }

        // Kombo >= 3 altın alev/kıvılcım halkası
        if (isComboFire || isCelebrating) {
            val burstColor = if (isCelebrating) Color(0xFF6EE7B7) else Color(0xFFF59E0B)
            for (k in 0 until 12) {
                val rad = Math.toRadians((k * 30.0) + ringAngleDeg * 0.5)
                val r0 = outerR + 6f * u
                val r1 = outerR + (14f + pulse * 10f) * u
                drawLine(
                    color = burstColor.copy(alpha = 0.85f),
                    start = Offset(cx + (cos(rad) * r0).toFloat(), cy + (sin(rad) * r0).toFloat()),
                    end = Offset(cx + (cos(rad) * r1).toFloat(), cy + (sin(rad) * r1).toFloat()),
                    strokeWidth = 2.6f * u,
                    cap = StrokeCap.Round
                )
            }
        }

        // 5. Neşeli Yarışma Sunucusu Karakteri
        val jumpY = -jumpProgress * 12f * u
        val hostCy = cy + 6f * u + jumpY

        // Kollar (Sol el selam verir / zıplar, sağ el mikrofon tutar)
        val lShoulder = Offset(cx - 20f * u, hostCy + 16f * u)
        val lHand = Offset(cx - 39f * u, hostCy + (if (isCelebrating || isComboFire) -8f else 4f - pulse * 5f) * u)
        drawLine(Color(0xFF4F46E5), lShoulder, lHand, strokeWidth = 8.5f * u, cap = StrokeCap.Round)
        drawCircle(Color(0xFFFDE68A), 5.5f * u, lHand)

        val rShoulder = Offset(cx + 20f * u, hostCy + 16f * u)
        val rHand = Offset(cx + 35f * u, hostCy + 3f * u - pulse * 2f * u)
        drawLine(Color(0xFF4F46E5), rShoulder, rHand, strokeWidth = 8.5f * u, cap = StrokeCap.Round)
        drawCircle(Color(0xFFFDE68A), 5.2f * u, rHand)

        // Gövde (Şık yarışma sunucusu ceketi)
        drawRoundRect(
            brush = Brush.verticalGradient(
                colors = listOf(Color(0xFF6366F1), Color(0xFF4338CA)),
                startY = hostCy + 8f * u,
                endY = hostCy + 42f * u
            ),
            topLeft = Offset(cx - 22f * u, hostCy + 8f * u),
            size = Size(44f * u, 34f * u),
            cornerRadius = CornerRadius(12f * u, 12f * u)
        )
        // Beyaz gömlek üçgeni
        val shirt = Path().apply {
            moveTo(cx - 8f * u, hostCy + 8f * u)
            lineTo(cx + 8f * u, hostCy + 8f * u)
            lineTo(cx, hostCy + 24f * u)
            close()
        }
        drawPath(shirt, Color.White)
        // Altın papyon
        val bowTie = Path().apply {
            moveTo(cx, hostCy + 13f * u)
            lineTo(cx - 9f * u, hostCy + 9f * u)
            lineTo(cx - 9f * u, hostCy + 17f * u)
            close()
            moveTo(cx, hostCy + 13f * u)
            lineTo(cx + 9f * u, hostCy + 9f * u)
            lineTo(cx + 9f * u, hostCy + 17f * u)
            close()
        }
        drawPath(bowTie, if (isComboFire) Color(0xFFFDE047) else Color(0xFFF59E0B))
        drawCircle(Color(0xFFFEF08A), 2.5f * u, Offset(cx, hostCy + 13f * u))

        // Mikrofon (Sağ elde parlak gümüş mikrofon + ses dalgaları)
        val micTop = Offset(rHand.x + 3f * u, rHand.y - 12f * u)
        drawLine(Color(0xFF475569), rHand, micTop, strokeWidth = 3.5f * u, cap = StrokeCap.Round)
        drawCircle(Color(0xFFE2E8F0), 6.2f * u, micTop)
        drawCircle(ringColorA, 3.2f * u, Offset(micTop.x - 1f * u, micTop.y - 1f * u))
        // Ses dalgası yayları
        drawArc(
            color = ringColorA.copy(alpha = 0.55f + pulse * 0.35f),
            startAngle = -55f,
            sweepAngle = 110f,
            useCenter = false,
            topLeft = Offset(micTop.x - 6f * u, micTop.y - 10f * u),
            size = Size(20f * u, 20f * u),
            style = Stroke(width = 2f * u, cap = StrokeCap.Round)
        )

        // Kafa
        val headY = hostCy - 14f * u
        drawCircle(Color(0xFFFED7AA), 23f * u, Offset(cx, headY))
        // Saç / Taç Bandı
        drawArc(
            color = Color(0xFF312E81),
            startAngle = 180f,
            sweepAngle = 180f,
            useCenter = true,
            topLeft = Offset(cx - 24f * u, headY - 24f * u),
            size = Size(48f * u, 30f * u)
        )
        // Parlak Yıldız Taç
        drawRoundRect(
            color = if (isComboFire) Color(0xFFFBBF24) else ringColorA,
            topLeft = Offset(cx - 21f * u, headY - 12f * u),
            size = Size(42f * u, 5f * u),
            cornerRadius = CornerRadius(3f * u, 3f * u)
        )
        drawFourPointStar(
            center = Offset(cx, headY - 10f * u),
            outerRadius = (6.5f + pulse * 1.4f) * u,
            color = Color(0xFFFEF08A)
        )

        // Yanaklar
        drawCircle(Color(0x66FB7185), 4.5f * u, Offset(cx - 12f * u, headY + 4f * u))
        drawCircle(Color(0x66FB7185), 4.5f * u, Offset(cx + 12f * u, headY + 4f * u))

        // Gözler (Canlı ve neşeli)
        drawCircle(Color(0xFF0F172A), 3.2f * u, Offset(cx - 8f * u, headY - 1f * u))
        drawCircle(Color(0xFF0F172A), 3.2f * u, Offset(cx + 8f * u, headY - 1f * u))
        drawCircle(Color.White, 1.2f * u, Offset(cx - 9f * u, headY - 2f * u))
        drawCircle(Color.White, 1.2f * u, Offset(cx + 7f * u, headY - 2f * u))

        // Gülümseme
        drawArc(
            color = Color(0xFF9F1239),
            startAngle = 15f,
            sweepAngle = 150f,
            useCenter = true,
            topLeft = Offset(cx - 8f * u, headY + 2f * u),
            size = Size(16f * u, (if (isCelebrating) 13f else 10f) * u)
        )
    }
}

@Composable
private fun SimonSaysOption3DCard(
    option: SimonOption,
    isPicked: Boolean,
    isCorrect: Boolean,
    showReveal: Boolean,
    enabled: Boolean,
    baseAccent: Color,
    isDarkTheme: Boolean,
    fontFamily: FontFamily,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val btnStyle = AppAppearanceState.getActiveButtonOption()
    val shape = RoundedCornerShape(btnStyle.cornerRadius.coerceAtMost(20.dp))

    val topColor by animateColorAsState(
        targetValue = when {
            showReveal && isCorrect -> Color(0xFF10B981)
            showReveal && isPicked && !isCorrect -> Color(0xFFEF4444)
            isDarkTheme -> Color(0xFF1E293B)
            else -> Color.White
        },
        label = "simonOptTop"
    )
    val lipColor by animateColorAsState(
        targetValue = when {
            showReveal && isCorrect -> Color(0xFF047857)
            showReveal && isPicked && !isCorrect -> Color(0xFFB91C1C)
            else -> baseAccent.copy(alpha = 0.85f)
        },
        label = "simonOptLip"
    )
    val borderColor by animateColorAsState(
        targetValue = when {
            showReveal && isCorrect -> Color(0xFF047857)
            showReveal && isPicked && !isCorrect -> Color(0xFFB91C1C)
            else -> baseAccent
        },
        label = "simonOptBorder"
    )
    val textColor = when {
        showReveal && (isCorrect || isPicked) -> Color.White
        isDarkTheme -> Color.White
        else -> Color(0xFF0F172A)
    }
    val subColor = when {
        showReveal && (isCorrect || isPicked) -> Color.White.copy(alpha = 0.92f)
        isDarkTheme -> Color(0xFFCBD5E1)
        else -> Color(0xFF64748B)
    }

    val pressOffset by animateFloatAsState(
        targetValue = if (isPressed && enabled) 4f else 0f,
        animationSpec = spring(stiffness = Spring.StiffnessHigh),
        label = "simonOptPress"
    )

    Box(
        modifier = modifier
            .heightIn(min = 90.dp)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = enabled,
                role = Role.Button,
                onClick = onClick
            )
    ) {
        // 3D Alt Taban Gölgesi
        Box(
            modifier = Modifier
                .matchParentSize()
                .offset(y = 5.dp)
                .background(lipColor, shape)
        )
        // Ana Üst Yüzey
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 90.dp)
                .offset(y = pressOffset.dp)
                .clip(shape)
                .background(topColor, shape)
                .border(2.5.dp, borderColor, shape)
                .indication(interactionSource, ripple(color = baseAccent.copy(alpha = 0.25f)))
                .padding(horizontal = 10.dp, vertical = 10.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(text = option.emoji, fontSize = 28.sp)
                Text(
                    text = option.labelTr,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Black,
                    fontFamily = fontFamily,
                    color = textColor,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                if (showReveal) {
                    Text(
                        text = option.wordEn,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = fontFamily,
                        color = subColor,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
fun SimonSaysBodyRushGameScreen(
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

    val infinite = rememberInfiniteTransition(label = "simonArena")
    val ringAngleDeg by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(7200, easing = LinearEasing), RepeatMode.Restart),
        label = "ringAngle"
    )
    val pulse by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(820, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "arenaPulse"
    )

    var isStarted by remember { mutableStateOf(false) }
    var tasks by remember { mutableStateOf<List<SimonTask>>(emptyList()) }
    var currentIndex by remember { mutableIntStateOf(0) }
    var currentOptions by remember { mutableStateOf<List<SimonOption>>(emptyList()) }
    var pickedOption by remember { mutableStateOf<SimonOption?>(null) }
    var isCelebrating by remember { mutableStateOf(false) }
    var streak by remember { mutableIntStateOf(0) }
    var bestStreak by remember { mutableIntStateOf(0) }
    var sessionStars by remember { mutableIntStateOf(0) }
    var correctCount by remember { mutableIntStateOf(0) }
    var isFinished by remember { mutableStateOf(false) }
    var showFeedback by remember { mutableStateOf(false) }
    var lastOk by remember { mutableStateOf(false) }
    var lastStars by remember { mutableIntStateOf(0) }

    val jumpProgress by animateFloatAsState(
        targetValue = if (isCelebrating) 1f else 0f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMediumLow),
        label = "hostJump"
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
        val selected = SIMON_SAYS_TASKS.shuffled().take(10)
        tasks = selected
        currentIndex = 0
        currentOptions = buildSimonOptions(selected[0])
        pickedOption = null
        isCelebrating = false
        streak = 0
        bestStreak = 0
        sessionStars = 0
        correctCount = 0
        isFinished = false
        showFeedback = false
        isStarted = true
        VoiceAudioManager.playEnglishWord(context, selected[0].rawKey, selected[0].wordEn)
    }

    if (!isStarted) {
        Theme3SimonIntroScreen(
            isDarkTheme = isDarkTheme,
            fontFamily = fontFamily,
            onBack = onBack,
            onStart = { startGame() }
        )
        return
    }

    if (isFinished) {
        Theme3SimonFinishScreen(
            summary = "${tasks.size} turdan $correctCount doğru! En yüksek kombo: 🔥 $bestStreak",
            sessionStars = sessionStars,
            isDarkTheme = isDarkTheme,
            buttonShape = buttonShape,
            fontFamily = fontFamily,
            onReplay = { startGame() },
            onExit = onBack
        )
        return
    }

    val currentTask = tasks[currentIndex]
    val (catPrimary, catSecondary) = categoryAccentColors(currentTask.category)
    val progress = (currentIndex + 1).toFloat() / tasks.size.coerceAtLeast(1).toFloat()
    val hasAnswered = pickedOption != null

    Column(
        modifier = Modifier
            .fillMaxSize()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Theme3SimonTopBar(
            label = "Tur ${currentIndex + 1} / ${tasks.size}  •  ⭐ $sessionStars",
            streak = streak,
            progress = progress,
            accentColor = if (streak >= 3) Color(0xFFF59E0B) else catPrimary,
            isDarkTheme = isDarkTheme,
            fontFamily = fontFamily,
            onBack = { isStarted = false },
            onSpeak = { VoiceAudioManager.playEnglishWord(context, currentTask.rawKey, currentTask.wordEn) }
        )

        // Işıklı Yarışma Sahnesi & Kombo Enerji Halkası (170.dp)
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = if (isDarkTheme) Color(0xFF0F172A) else Color(0xFF1E1B4B)),
            modifier = Modifier
                .fillMaxWidth()
                .border(
                    width = 3.dp,
                    color = when {
                        isCelebrating -> Color(0xFF10B981)
                        streak >= 3 -> Color(0xFFF59E0B)
                        else -> catPrimary
                    },
                    shape = RoundedCornerShape(24.dp)
                )
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(170.dp)
                    .clip(RoundedCornerShape(21.dp))
            ) {
                SimonSaysArenaCanvas(
                    category = currentTask.category,
                    streak = streak,
                    isCelebrating = isCelebrating,
                    ringAngleDeg = ringAngleDeg,
                    pulse = pulse,
                    jumpProgress = jumpProgress,
                    modifier = Modifier.fillMaxSize()
                )

                // Kategori rozeti
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = catPrimary.copy(alpha = 0.88f),
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(10.dp)
                ) {
                    Text(
                        text = categoryBadgeLabel(currentTask.category),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Black,
                        fontFamily = fontFamily,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }

                // Kombo rozeti
                if (streak >= 2) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (streak >= 3) Color(0xFFF59E0B) else catSecondary,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(10.dp)
                    ) {
                        Text(
                            text = if (streak >= 3) "🔥 x$streak (2x ⭐)" else "⚡ x$streak",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Black,
                            fontFamily = fontFamily,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }
        }

        // Komut Kartı + Tekrar Dinle (Listen)
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(
                containerColor = if (isDarkTheme) Color(0xFF1E293B) else Color.White
            ),
            modifier = Modifier
                .fillMaxWidth()
                .border(2.dp, catPrimary.copy(alpha = 0.55f), RoundedCornerShape(20.dp))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = currentTask.commandEn,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Black,
                    fontFamily = fontFamily,
                    color = if (isDarkTheme) Color.White else Color(0xFF0F172A),
                    textAlign = TextAlign.Center
                )
                Button(
                    onClick = {
                        onPlaySound("pop")
                        VoiceAudioManager.playEnglishWord(context, currentTask.rawKey, currentTask.wordEn)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = catPrimary),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("simon_says_listen_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                        contentDescription = "İngilizce komutu dinle",
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "🔊 Tekrar Dinle (Listen)",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Black,
                        fontFamily = fontFamily,
                        color = Color.White
                    )
                }
            }
        }

        // 2x2 Grid — 4 Dokunsal 3D Seçenek Kartı
        val rows = currentOptions.chunked(2)
        rows.forEachIndexed { rowIdx, rowItems ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                rowItems.forEachIndexed { colIdx, option ->
                    val optionIdx = rowIdx * 2 + colIdx
                    val isPicked = pickedOption == option
                    val isRight = option.wordEn == currentTask.wordEn
                    SimonSaysOption3DCard(
                        option = option,
                        isPicked = isPicked,
                        isCorrect = isRight,
                        showReveal = hasAnswered,
                        enabled = !hasAnswered && !showFeedback,
                        baseAccent = catPrimary,
                        isDarkTheme = isDarkTheme,
                        fontFamily = fontFamily,
                        onClick = {
                            if (pickedOption != null || showFeedback) return@SimonSaysOption3DCard
                            pickedOption = option
                            VoiceAudioManager.playEnglishWord(context, currentTask.rawKey, currentTask.wordEn)
                            if (isRight) {
                                val nextStreak = streak + 1
                                val earned = if (nextStreak >= 3) 6 else 3
                                streak = nextStreak
                                if (nextStreak > bestStreak) bestStreak = nextStreak
                                sessionStars += earned
                                correctCount += 1
                                isCelebrating = true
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
                            .testTag("simon_says_option_$optionIdx")
                    )
                }
            }
        }
        Spacer(Modifier.height(6.dp))
    }

    if (showFeedback) {
        FeedbackModal(
            isOpen = true,
            isCorrect = lastOk,
            wrongWord = pickedOption?.let { "${it.labelTr} (${it.wordEn})" } ?: "",
            correctWord = "${currentTask.wordEn.uppercase()} = ${currentTask.hintTr}",
            tip = "Simon Says! '${currentTask.wordEn}' İngilizcede '${currentTask.hintTr}' demektir. ${if (streak >= 3) "🔥 Harika $streak'li kombo!" else ""}",
            earnedStars = lastStars,
            wrongLabel = "SEÇİMİN",
            correctLabel = "DOĞRU EŞLEŞME",
            onContinue = {
                showFeedback = false
                if (currentIndex + 1 >= tasks.size) {
                    isFinished = true
                    onPlaySound("win")
                } else {
                    currentIndex += 1
                    pickedOption = null
                    isCelebrating = false
                    val nextTask = tasks[currentIndex]
                    currentOptions = buildSimonOptions(nextTask)
                    VoiceAudioManager.playEnglishWord(context, nextTask.rawKey, nextTask.wordEn)
                }
            }
        )
    }
}

@Composable
private fun Theme3SimonIntroScreen(
    isDarkTheme: Boolean,
    fontFamily: FontFamily,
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
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("simon_says_back_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Geri",
                    tint = if (isDarkTheme) Color.White else Color(0xFF0F172A)
                )
            }
            Column {
                Text(
                    text = "Simon Says Arena",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Black,
                    fontFamily = fontFamily,
                    color = if (isDarkTheme) Color.White else Color(0xFF0F172A)
                )
                Text(
                    text = "Grade 2 Theme 3 Final • Body, Eyes & Hair",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = fontFamily,
                    color = if (isDarkTheme) Color(0xFFCBD5E1) else Color(0xFF64748B)
                )
            }
        }

        Card(
            shape = RoundedCornerShape(26.dp),
            colors = CardDefaults.cardColors(containerColor = if (isDarkTheme) Color(0xFF1E293B) else Color(0xFFEEF2FF)),
            modifier = Modifier
                .fillMaxWidth()
                .border(2.dp, Color(0xFF6366F1), RoundedCornerShape(26.dp))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("⚡🎤🏆", fontSize = 44.sp)
                Text(
                    text = "Body, Eyes & Hair Büyük Final!",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Black,
                    fontFamily = fontFamily,
                    color = if (isDarkTheme) Color.White else Color(0xFF312E81),
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "16 karma görevden seçilen 10 hızlı turda Simon'ın İngilizce komutlarını dinle ve 2x2 arenadan doğru karşılığı seç! 3'lü komboda çift yıldız (+6 ⭐) kazan!",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = fontFamily,
                    color = if (isDarkTheme) Color(0xFFCBD5E1) else Color(0xFF4338CA),
                    textAlign = TextAlign.Center
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("BODY", "HAIR", "EYES").forEach { cat ->
                        val (c, _) = categoryAccentColors(cat)
                        Surface(shape = RoundedCornerShape(10.dp), color = c.copy(alpha = 0.16f)) {
                            Text(
                                text = cat,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Black,
                                fontFamily = fontFamily,
                                color = if (isDarkTheme) Color.White else c,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }
        }

        GameOption3DButton(
            text = "⚡ Arenayı Başlat (10 Tur)",
            baseColor = Color(0xFF6366F1),
            fontFamily = fontFamily,
            onClick = onStart,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("simon_says_start_button")
        )
    }
}

@Composable
private fun Theme3SimonTopBar(
    label: String,
    streak: Int,
    progress: Float,
    accentColor: Color,
    isDarkTheme: Boolean,
    fontFamily: FontFamily,
    onBack: () -> Unit,
    onSpeak: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(if (isDarkTheme) Color(0xFF1E293B) else Color.White, RoundedCornerShape(18.dp))
            .padding(horizontal = 8.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("simon_says_back_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Geri",
                    tint = if (isDarkTheme) Color.White else Color(0xFF0F172A)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = label,
                    fontWeight = FontWeight.Black,
                    fontFamily = fontFamily,
                    fontSize = 14.sp,
                    color = if (isDarkTheme) Color.White else Color(0xFF0F172A)
                )
                if (streak >= 1) {
                    Text(
                        text = if (streak >= 3) "🔥 Kombo x$streak — 2x Yıldız!" else "Seri: $streak",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = fontFamily,
                        color = if (streak >= 3) Color(0xFFF59E0B) else accentColor
                    )
                }
            }
            IconButton(
                onClick = onSpeak,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("simon_says_speak_icon_button")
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
                .height(7.dp)
                .clip(RoundedCornerShape(4.dp)),
            color = accentColor,
            trackColor = accentColor.copy(alpha = 0.2f)
        )
    }
}

@Composable
private fun Theme3SimonFinishScreen(
    summary: String,
    sessionStars: Int,
    isDarkTheme: Boolean,
    buttonShape: RoundedCornerShape,
    fontFamily: FontFamily,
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
            colors = CardDefaults.cardColors(containerColor = if (isDarkTheme) Color(0xFF1E293B) else Color.White),
            modifier = Modifier
                .fillMaxWidth()
                .border(2.dp, Color(0xFF6366F1), RoundedCornerShape(28.dp))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("⚡🏆🎉", fontSize = 52.sp)
                Text(
                    text = "Simon Says Şampiyonu!",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Black,
                    fontFamily = fontFamily,
                    color = if (isDarkTheme) Color.White else Color(0xFF0F172A),
                    textAlign = TextAlign.Center
                )
                Text(
                    text = summary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = fontFamily,
                    color = if (isDarkTheme) Color(0xFFCBD5E1) else Color(0xFF475569),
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
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6366F1)),
                    shape = buttonShape,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 56.dp)
                        .testTag("simon_says_replay_button")
                ) {
                    Icon(imageVector = Icons.Default.Refresh, contentDescription = null, tint = Color.White)
                    Spacer(Modifier.width(8.dp))
                    Text("Tekrar Oyna", fontWeight = FontWeight.Black, fontFamily = fontFamily, color = Color.White)
                }
                OutlinedButton(
                    onClick = onExit,
                    shape = buttonShape,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 50.dp)
                        .testTag("simon_says_exit_button")
                ) {
                    Text(
                        text = "Derslere Dön",
                        fontWeight = FontWeight.Bold,
                        fontFamily = fontFamily,
                        color = if (isDarkTheme) Color.White else Color(0xFF334155)
                    )
                }
            }
        }
    }
}
