package com.example.ui.screens.games

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.navigationBarsPadding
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
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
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
// 43. Oyun: Hair Salon Studio (Styles & Colors)
// ---------------------------------------------------------------------------

private data class HairSalonQuestion(
    val answer: String,
    val rawKey: String,
    val meaningTr: String,
    val style: String,
    val hairColor: Color,
    val distractors: List<String>,
    val tip: String
)

private val HAIR_SALON_QUESTIONS = listOf(
    HairSalonQuestion(
        answer = "hair",
        rawKey = "en_hair",
        meaningTr = "Saç",
        style = "short",
        hairColor = Color(0xFF4A2E1B),
        distractors = listOf("eye", "hand"),
        tip = "'Hair' İngilizcede saç demektir. (My hair = Benim saçım)"
    ),
    HairSalonQuestion(
        answer = "long hair",
        rawKey = "en_long_hair",
        meaningTr = "Uzun saç",
        style = "long",
        hairColor = Color(0xFF3B2314),
        distractors = listOf("short hair", "curly hair"),
        tip = "'Long' uzun demektir: long hair = uzun saç."
    ),
    HairSalonQuestion(
        answer = "short hair",
        rawKey = "en_short_hair",
        meaningTr = "Kısa saç",
        style = "short",
        hairColor = Color(0xFF3B2314),
        distractors = listOf("long hair", "wavy hair"),
        tip = "'Short' kısa demektir: short hair = kısa saç."
    ),
    HairSalonQuestion(
        answer = "curly hair",
        rawKey = "en_curly_hair",
        meaningTr = "Kıvırcık saç",
        style = "curly",
        hairColor = Color(0xFF271811),
        distractors = listOf("straight hair", "short hair"),
        tip = "'Curly' kıvırcık bukleli saç demektir."
    ),
    HairSalonQuestion(
        answer = "straight hair",
        rawKey = "en_straight_hair",
        meaningTr = "Düz saç",
        style = "straight",
        hairColor = Color(0xFF1F1712),
        distractors = listOf("curly hair", "wavy hair"),
        tip = "'Straight' dümdüz demektir: straight hair = düz saç."
    ),
    HairSalonQuestion(
        answer = "wavy hair",
        rawKey = "en_wavy_hair",
        meaningTr = "Dalgalı saç",
        style = "wavy",
        hairColor = Color(0xFF5C3A21),
        distractors = listOf("straight hair", "short hair"),
        tip = "'Wavy' dalgalı demektir: wavy hair = dalgalı saç."
    ),
    HairSalonQuestion(
        answer = "blond hair",
        rawKey = "en_blond_hair",
        meaningTr = "Sarı saç",
        style = "wavy",
        hairColor = Color(0xFFFACC15),
        distractors = listOf("black hair", "grey hair"),
        tip = "Sarı renkli saç için 'blond hair' (sarışın) ifadesi kullanılır."
    ),
    HairSalonQuestion(
        answer = "brown hair",
        rawKey = "en_brown_hair",
        meaningTr = "Kahverengi saç",
        style = "short",
        hairColor = Color(0xFF78350F),
        distractors = listOf("blond hair", "grey hair"),
        tip = "'Brown' kahverengi demektir: brown hair = kahverengi saç."
    ),
    HairSalonQuestion(
        answer = "black hair",
        rawKey = "en_black_hair",
        meaningTr = "Siyah saç",
        style = "straight",
        hairColor = Color(0xFF111827),
        distractors = listOf("blond hair", "brown hair"),
        tip = "'Black' siyah demektir: black hair = siyah saç."
    ),
    HairSalonQuestion(
        answer = "grey hair",
        rawKey = "en_grey_hair",
        meaningTr = "Gri saç",
        style = "curly",
        hairColor = Color(0xFF9CA3AF),
        distractors = listOf("black hair", "blond hair"),
        tip = "'Grey' gri demektir: grey hair = gri saç."
    )
)

private fun Color.lighten(amount: Float): Color = Color(
    red = (red + amount).coerceIn(0f, 1f),
    green = (green + amount).coerceIn(0f, 1f),
    blue = (blue + amount).coerceIn(0f, 1f),
    alpha = alpha
)

private fun Color.darken(factor: Float): Color = Color(
    red = (red * factor).coerceIn(0f, 1f),
    green = (green * factor).coerceIn(0f, 1f),
    blue = (blue * factor).coerceIn(0f, 1f),
    alpha = alpha
)

@Composable
private fun HairPortraitCanvas(
    style: String,
    hairColor: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val u = minOf(w / 240f, h / 160f)
        val cx = w / 2f
        val headCy = h * 0.49f
        val headR = 39f * u
        val darkHair = hairColor.darken(0.72f)
        val sheenHair = hairColor.lighten(0.20f)

        // 1. Kuaför Aynası Arka Planı
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(Color(0xFFFDF2F8), Color(0xFFFCE7F3), Color(0xFFEDE9FE))
            )
        )
        // Ayna ışıkları (sol-sağ sıcak studio noktaları)
        val bulbYPositions = listOf(h * 0.22f, h * 0.48f, h * 0.74f)
        bulbYPositions.forEach { by ->
            drawCircle(Color(0x66FDE047), radius = 10f * u, center = Offset(18f * u, by))
            drawCircle(Color(0xFFFFFBEB), radius = 4.5f * u, center = Offset(18f * u, by))
            drawCircle(Color(0x66FDE047), radius = 10f * u, center = Offset(w - 18f * u, by))
            drawCircle(Color(0xFFFFFBEB), radius = 4.5f * u, center = Offset(w - 18f * u, by))
        }
        // Çapraz ayna yansıma çizgisi
        val mirrorGloss = Path().apply {
            moveTo(w * 0.18f, 0f)
            lineTo(w * 0.30f, 0f)
            lineTo(w * 0.12f, h)
            lineTo(w * 0.04f, h)
            close()
        }
        drawPath(mirrorGloss, color = Color(0x44FFFFFF))

        // 2. Arka Saç Katmanı (Yüzün ve omuzların arkasında kalan dolgun saç)
        when (style) {
            "long" -> {
                val backLong = Path().apply {
                    moveTo(cx - headR * 1.18f, headCy - headR * 0.45f)
                    cubicTo(
                        cx - headR * 1.38f, headCy + headR * 0.9f,
                        cx - headR * 1.35f, h * 0.92f,
                        cx - headR * 1.12f, h * 0.98f
                    )
                    lineTo(cx + headR * 1.12f, h * 0.98f)
                    cubicTo(
                        cx + headR * 1.35f, h * 0.92f,
                        cx + headR * 1.38f, headCy + headR * 0.9f,
                        cx + headR * 1.18f, headCy - headR * 0.45f
                    )
                    close()
                }
                drawPath(backLong, color = darkHair)
            }
            "curly" -> {
                val curlOffsets = listOf(
                    Offset(-44f, -12f) to 16f,
                    Offset(-48f, 8f) to 17f,
                    Offset(-43f, 26f) to 15f,
                    Offset(44f, -12f) to 16f,
                    Offset(48f, 8f) to 17f,
                    Offset(43f, 26f) to 15f,
                    Offset(-32f, -34f) to 17f,
                    Offset(-12f, -44f) to 18f,
                    Offset(12f, -44f) to 18f,
                    Offset(32f, -34f) to 17f,
                    Offset(0f, -48f) to 16f
                )
                curlOffsets.forEach { (off, rad) ->
                    val center = Offset(cx + off.x * u, headCy + off.y * u)
                    drawCircle(color = darkHair, radius = (rad + 2f) * u, center = center)
                    drawCircle(color = hairColor, radius = rad * u, center = center)
                    drawCircle(
                        color = sheenHair.copy(alpha = 0.45f),
                        radius = rad * 0.42f * u,
                        center = Offset(center.x - 3f * u, center.y - 4f * u)
                    )
                }
            }
            "wavy" -> {
                val leftWave = Path().apply {
                    moveTo(cx - headR * 0.85f, headCy - headR * 0.65f)
                    cubicTo(
                        cx - headR * 1.55f, headCy - headR * 0.1f,
                        cx - headR * 0.95f, headCy + headR * 0.45f,
                        cx - headR * 1.48f, headCy + headR * 1.05f
                    )
                    cubicTo(
                        cx - headR * 1.2f, headCy + headR * 1.45f,
                        cx - headR * 0.72f, headCy + headR * 1.38f,
                        cx - headR * 0.55f, headCy + headR * 1.0f
                    )
                    lineTo(cx - headR * 0.55f, headCy - headR * 0.4f)
                    close()
                }
                val rightWave = Path().apply {
                    moveTo(cx + headR * 0.85f, headCy - headR * 0.65f)
                    cubicTo(
                        cx + headR * 1.55f, headCy - headR * 0.1f,
                        cx + headR * 0.95f, headCy + headR * 0.45f,
                        cx + headR * 1.48f, headCy + headR * 1.05f
                    )
                    cubicTo(
                        cx + headR * 1.2f, headCy + headR * 1.45f,
                        cx + headR * 0.72f, headCy + headR * 1.38f,
                        cx + headR * 0.55f, headCy + headR * 1.0f
                    )
                    lineTo(cx + headR * 0.55f, headCy - headR * 0.4f)
                    close()
                }
                drawPath(leftWave, color = hairColor)
                drawPath(rightWave, color = hairColor)
                // Dalga kıvrım vurguları
                val waveLineL = Path().apply {
                    moveTo(cx - headR * 1.05f, headCy - headR * 0.25f)
                    cubicTo(
                        cx - headR * 1.40f, headCy + headR * 0.15f,
                        cx - headR * 0.95f, headCy + headR * 0.55f,
                        cx - headR * 1.30f, headCy + headR * 1.0f
                    )
                }
                val waveLineR = Path().apply {
                    moveTo(cx + headR * 1.05f, headCy - headR * 0.25f)
                    cubicTo(
                        cx + headR * 1.40f, headCy + headR * 0.15f,
                        cx + headR * 0.95f, headCy + headR * 0.55f,
                        cx + headR * 1.30f, headCy + headR * 1.0f
                    )
                }
                drawPath(waveLineL, color = sheenHair, style = Stroke(width = 3.5f * u, cap = StrokeCap.Round))
                drawPath(waveLineR, color = sheenHair, style = Stroke(width = 3.5f * u, cap = StrokeCap.Round))
            }
            "straight" -> {
                val bob = Path().apply {
                    moveTo(cx - headR * 1.15f, headCy - headR * 0.55f)
                    lineTo(cx - headR * 1.24f, headCy + headR * 1.15f)
                    quadraticTo(cx, headCy + headR * 1.28f, cx + headR * 1.24f, headCy + headR * 1.15f)
                    lineTo(cx + headR * 1.15f, headCy - headR * 0.55f)
                    close()
                }
                drawPath(bob, color = darkHair)
            }
        }

        // 3. Boyun ve Omuzlar / Tişört
        drawRoundRect(
            color = Color(0xFFFCD34D),
            topLeft = Offset(cx - 12f * u, headCy + headR * 0.80f),
            size = Size(24f * u, 24f * u),
            cornerRadius = CornerRadius(6f * u, 6f * u)
        )
        val shirtPath = Path().apply {
            moveTo(cx - 56f * u, h)
            quadraticTo(cx - 48f * u, headCy + headR * 1.08f, cx - 14f * u, headCy + headR * 1.12f)
            quadraticTo(cx, headCy + headR * 1.30f, cx + 14f * u, headCy + headR * 1.12f)
            quadraticTo(cx + 48f * u, headCy + headR * 1.08f, cx + 56f * u, h)
            close()
        }
        drawPath(shirtPath, color = Color(0xFFEC4899))
        // Yaka şeridi
        drawOval(
            color = Color(0xFFFBCFE8),
            topLeft = Offset(cx - 16f * u, headCy + headR * 1.02f),
            size = Size(32f * u, 11f * u),
            style = Stroke(width = 3f * u)
        )

        // Uzun saç ön uçlarını omuz üstüne sarkıt
        if (style == "long") {
            val leftLock = Path().apply {
                moveTo(cx - headR * 0.96f, headCy - headR * 0.2f)
                lineTo(cx - headR * 1.18f, h * 0.96f)
                quadraticTo(cx - headR * 0.92f, h * 1.02f, cx - headR * 0.72f, h * 0.94f)
                lineTo(cx - headR * 0.70f, headCy + headR * 0.1f)
                close()
            }
            val rightLock = Path().apply {
                moveTo(cx + headR * 0.96f, headCy - headR * 0.2f)
                lineTo(cx + headR * 1.18f, h * 0.96f)
                quadraticTo(cx + headR * 0.92f, h * 1.02f, cx + headR * 0.72f, h * 0.94f)
                lineTo(cx + headR * 0.70f, headCy + headR * 0.1f)
                close()
            }
            drawPath(leftLock, color = hairColor)
            drawPath(rightLock, color = hairColor)
            drawLine(
                color = sheenHair.copy(alpha = 0.65f),
                start = Offset(cx - headR * 0.94f, headCy + headR * 0.15f),
                end = Offset(cx - headR * 1.02f, h * 0.85f),
                strokeWidth = 3.5f * u,
                cap = StrokeCap.Round
            )
            drawLine(
                color = sheenHair.copy(alpha = 0.65f),
                start = Offset(cx + headR * 0.94f, headCy + headR * 0.15f),
                end = Offset(cx + headR * 1.02f, h * 0.85f),
                strokeWidth = 3.5f * u,
                cap = StrokeCap.Round
            )
        }

        // 4. Kulaklar
        drawCircle(color = Color(0xFFFCD34D), radius = 9f * u, center = Offset(cx - headR * 0.98f, headCy + 2f * u))
        drawCircle(color = Color(0xFFFCD34D), radius = 9f * u, center = Offset(cx + headR * 0.98f, headCy + 2f * u))

        // 5. Yüz (Sevimli çocuk yüzü)
        drawOval(
            color = Color(0xFFFDE68A),
            topLeft = Offset(cx - headR, headCy - headR * 1.04f),
            size = Size(headR * 2f, headR * 2.04f)
        )
        // Pembe yanaklar
        drawOval(
            color = Color(0x66FB7185),
            topLeft = Offset(cx - headR * 0.72f, headCy + 5f * u),
            size = Size(16f * u, 9f * u)
        )
        drawOval(
            color = Color(0x66FB7185),
            topLeft = Offset(cx + headR * 0.72f - 16f * u, headCy + 5f * u),
            size = Size(16f * u, 9f * u)
        )
        // Gözler & Parıltı
        val eyeY = headCy - 2f * u
        val eyeOffset = 15f * u
        drawCircle(color = Color(0xFF1E293B), radius = 4.6f * u, center = Offset(cx - eyeOffset, eyeY))
        drawCircle(color = Color.White, radius = 1.8f * u, center = Offset(cx - eyeOffset - 1.5f * u, eyeY - 1.5f * u))
        drawCircle(color = Color(0xFF1E293B), radius = 4.6f * u, center = Offset(cx + eyeOffset, eyeY))
        drawCircle(color = Color.White, radius = 1.8f * u, center = Offset(cx + eyeOffset - 1.5f * u, eyeY - 1.5f * u))

        // Kaşlar
        val browColor = darkHair.copy(alpha = 0.85f)
        drawLine(browColor, Offset(cx - eyeOffset - 6f * u, eyeY - 10f * u), Offset(cx - eyeOffset + 6f * u, eyeY - 11f * u), strokeWidth = 2.6f * u, cap = StrokeCap.Round)
        drawLine(browColor, Offset(cx + eyeOffset - 6f * u, eyeY - 11f * u), Offset(cx + eyeOffset + 6f * u, eyeY - 10f * u), strokeWidth = 2.6f * u, cap = StrokeCap.Round)

        // Burun
        drawArc(
            color = Color(0xFFD97706),
            startAngle = 20f,
            sweepAngle = 140f,
            useCenter = false,
            topLeft = Offset(cx - 4f * u, headCy + 4f * u),
            size = Size(8f * u, 6f * u),
            style = Stroke(width = 2.2f * u, cap = StrokeCap.Round)
        )
        // Gülümseme
        drawArc(
            color = Color(0xFFBE123C),
            startAngle = 15f,
            sweepAngle = 150f,
            useCenter = false,
            topLeft = Offset(cx - 12f * u, headCy + 10f * u),
            size = Size(24f * u, 14f * u),
            style = Stroke(width = 3f * u, cap = StrokeCap.Round)
        )

        // 6. Ön Saç & Kakül Katmanı
        when (style) {
            "short" -> {
                val cap = Path().apply {
                    moveTo(cx - headR * 1.08f, headCy - 2f * u)
                    cubicTo(
                        cx - headR * 1.18f, headCy - headR * 1.32f,
                        cx + headR * 1.18f, headCy - headR * 1.32f,
                        cx + headR * 1.08f, headCy - 2f * u
                    )
                    lineTo(cx + headR * 0.92f, headCy - 14f * u)
                    lineTo(cx + headR * 0.56f, headCy - 18f * u)
                    lineTo(cx + headR * 0.30f, headCy - 11f * u)
                    lineTo(cx + 2f * u, headCy - 21f * u)
                    lineTo(cx - headR * 0.28f, headCy - 10f * u)
                    lineTo(cx - headR * 0.60f, headCy - 20f * u)
                    lineTo(cx - headR * 0.92f, headCy - 14f * u)
                    close()
                }
                drawPath(cap, color = hairColor)
                // Parlaklık şeridi
                drawArc(
                    color = sheenHair.copy(alpha = 0.6f),
                    startAngle = 210f,
                    sweepAngle = 120f,
                    useCenter = false,
                    topLeft = Offset(cx - headR * 0.72f, headCy - headR * 0.98f),
                    size = Size(headR * 1.44f, headR * 0.65f),
                    style = Stroke(width = 4.5f * u, cap = StrokeCap.Round)
                )
            }
            "curly" -> {
                val frontCurls = listOf(
                    Offset(-28f, -28f) to 13f,
                    Offset(-12f, -34f) to 14f,
                    Offset(8f, -34f) to 14f,
                    Offset(26f, -28f) to 13f
                )
                frontCurls.forEach { (off, rad) ->
                    val center = Offset(cx + off.x * u, headCy + off.y * u)
                    drawCircle(color = hairColor, radius = rad * u, center = center)
                    drawCircle(
                        color = sheenHair.copy(alpha = 0.5f),
                        radius = rad * 0.38f * u,
                        center = Offset(center.x - 2f * u, center.y - 3f * u)
                    )
                }
            }
            "straight" -> {
                // Düz saç yan perdeleri + düz kakül
                val straightTop = Path().apply {
                    moveTo(cx - headR * 1.15f, headCy - headR * 0.1f)
                    cubicTo(
                        cx - headR * 1.18f, headCy - headR * 1.32f,
                        cx + headR * 1.18f, headCy - headR * 1.32f,
                        cx + headR * 1.15f, headCy - headR * 0.1f
                    )
                    lineTo(cx + headR * 0.92f, headCy + headR * 1.12f)
                    lineTo(cx + headR * 0.78f, headCy + headR * 1.05f)
                    lineTo(cx + headR * 0.80f, headCy - 16f * u)
                    lineTo(cx - headR * 0.80f, headCy - 16f * u)
                    lineTo(cx - headR * 0.78f, headCy + headR * 1.05f)
                    lineTo(cx - headR * 0.92f, headCy + headR * 1.12f)
                    close()
                }
                drawPath(straightTop, color = hairColor)
                // Düz saç yatay parlaklık halkası
                drawLine(
                    color = sheenHair.copy(alpha = 0.65f),
                    start = Offset(cx - headR * 0.65f, headCy - headR * 0.65f),
                    end = Offset(cx + headR * 0.65f, headCy - headR * 0.65f),
                    strokeWidth = 5f * u,
                    cap = StrokeCap.Round
                )
            }
            "long", "wavy" -> {
                val crown = Path().apply {
                    moveTo(cx - headR * 1.06f, headCy - 4f * u)
                    cubicTo(
                        cx - headR * 1.16f, headCy - headR * 1.35f,
                        cx + headR * 1.16f, headCy - headR * 1.35f,
                        cx + headR * 1.06f, headCy - 4f * u
                    )
                    quadraticTo(cx + headR * 0.48f, headCy - headR * 0.42f, cx, headCy - headR * 0.66f)
                    quadraticTo(cx - headR * 0.48f, headCy - headR * 0.42f, cx - headR * 1.06f, headCy - 4f * u)
                    close()
                }
                drawPath(crown, color = hairColor)
                drawArc(
                    color = sheenHair.copy(alpha = 0.55f),
                    startAngle = 215f,
                    sweepAngle = 110f,
                    useCenter = false,
                    topLeft = Offset(cx - headR * 0.75f, headCy - headR * 0.98f),
                    size = Size(headR * 1.5f, headR * 0.6f),
                    style = Stroke(width = 4.5f * u, cap = StrokeCap.Round)
                )
            }
        }
    }
}

@Composable
fun HairSalonStudioGameScreen(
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
    var questions by remember { mutableStateOf<List<HairSalonQuestion>>(emptyList()) }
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
        val q = HAIR_SALON_QUESTIONS.shuffled()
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
        Theme3IntroScreen(
            title = "Hair Salon: Styles & Colors",
            subtitle = "Grade 2 Theme 3 • Saç Şekilleri & Renkler",
            emojiBanner = "💇‍♀️✨🪞",
            cardTitle = "Kuaför Stüdyosunda Saçı Tanı!",
            cardDesc = "Aynadaki sevimli çocuğun saç şeklini (long, short, curly, straight, wavy) ve rengini (blond, brown, black, grey) doğru İngilizce ifadeyle eşleştir!",
            startButtonText = "💇‍♀️ Stüdyoyu Aç (10 Soru)",
            accentColor = Color(0xFFDB2777),
            cardBg = Color(0xFFFDF2F8),
            cardBorder = Color(0xFFF472B6),
            cardTitleColor = Color(0xFF9D174D),
            cardDescColor = Color(0xFF831843),
            isDarkTheme = isDarkTheme,
            fontFamily = fontFamily,
            backTestTag = "hair_salon_back_button",
            startTestTag = "hair_salon_start_button",
            onBack = onBack,
            onStart = { startGame() }
        )
        return
    }

    if (isFinished) {
        Theme3FinishScreen(
            emoji = "💇‍♀️🏆",
            title = "Harika Kuaför Ustası!",
            summary = "${questions.size} saç modelinden $correctCount tanesini doğru bildin!",
            sessionStars = sessionStars,
            accentColor = Color(0xFFDB2777),
            borderColor = Color(0xFFF472B6),
            buttonShape = buttonShape,
            fontFamily = fontFamily,
            replayTestTag = "hair_salon_replay_button",
            exitTestTag = "hair_salon_exit_button",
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
        // Üst İlerleme Çubuğu & Ses Butonu
        Theme3TopBar(
            label = "Model ${currentIndex + 1} / ${questions.size}  •  ⭐ $sessionStars",
            progress = progress,
            accentColor = Color(0xFFDB2777),
            trackColor = Color(0xFFFCE7F3),
            fontFamily = fontFamily,
            backTestTag = "hair_salon_back_button",
            speakTestTag = "hair_salon_speak_button",
            onBack = { isStarted = false },
            onSpeak = { VoiceAudioManager.playEnglishWord(context, currentQ.rawKey, currentQ.answer) }
        )

        // Özel Canvas Kuaför Portre Sahnesi
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            modifier = Modifier
                .fillMaxWidth()
                .border(3.dp, Color(0xFFF472B6), RoundedCornerShape(24.dp))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                HairPortraitCanvas(
                    style = currentQ.style,
                    hairColor = currentQ.hairColor,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(160.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .border(2.dp, Color(0xFFF9A8D4), RoundedCornerShape(18.dp))
                )
                Text(
                    text = "İpucu: ${currentQ.meaningTr}",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Black,
                    fontFamily = fontFamily,
                    color = Color(0xFF9D174D),
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "Dinle ve doğru İngilizce saç ifadesini seç!",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = fontFamily,
                    color = Color(0xFF64748B),
                    textAlign = TextAlign.Center
                )
            }
        }

        // 3D Şık Butonları
        currentOptions.forEachIndexed { idx, opt ->
            val isPicked = pickedOption == opt
            val isRight = opt == currentQ.answer
            GameOption3DButton(
                text = "💇‍♀️  $opt",
                baseColor = Color(0xFFDB2777),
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
                    .testTag("hair_salon_option_$idx")
            )
        }
    }

    if (showFeedback) {
        FeedbackModal(
            isOpen = true,
            isCorrect = lastOk,
            wrongWord = pickedOption ?: "",
            correctWord = "${currentQ.answer} (${currentQ.meaningTr})",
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
// 44. Oyun: Magic Eyes Explorer (Colors & Plural)
// ---------------------------------------------------------------------------

private data class MagicEyesQuestion(
    val answer: String,
    val rawKey: String,
    val meaningTr: String,
    val single: Boolean,
    val irisColor: Color,
    val innerRing: Color? = null,
    val distractors: List<String>,
    val tip: String
)

private val MAGIC_EYES_QUESTIONS = listOf(
    MagicEyesQuestion(
        answer = "eye",
        rawKey = "en_eye",
        meaningTr = "Tek göz (Tekil)",
        single = true,
        irisColor = Color(0xFF3B82F6),
        distractors = listOf("eyes", "ear"),
        tip = "1 tane göz için tekil 'eye' kullanılır!"
    ),
    MagicEyesQuestion(
        answer = "eyes",
        rawKey = "en_eyes",
        meaningTr = "Gözler (Çoğul - İki göz)",
        single = false,
        irisColor = Color(0xFF3B82F6),
        distractors = listOf("eye", "hair"),
        tip = "2 tane göz için çoğul '-s' takısı gelir: eyes!"
    ),
    MagicEyesQuestion(
        answer = "blue eyes",
        rawKey = "en_blue_eyes",
        meaningTr = "Mavi gözler",
        single = false,
        irisColor = Color(0xFF2563EB),
        distractors = listOf("green eyes", "brown eyes"),
        tip = "'Blue' mavi demektir: blue eyes = mavi gözler."
    ),
    MagicEyesQuestion(
        answer = "green eyes",
        rawKey = "en_green_eyes",
        meaningTr = "Yeşil gözler",
        single = false,
        irisColor = Color(0xFF16A34A),
        distractors = listOf("blue eyes", "hazel eyes"),
        tip = "'Green' yeşil demektir: green eyes = yeşil gözler."
    ),
    MagicEyesQuestion(
        answer = "brown eyes",
        rawKey = "en_brown_eyes",
        meaningTr = "Kahverengi gözler",
        single = false,
        irisColor = Color(0xFF78350F),
        distractors = listOf("blue eyes", "green eyes"),
        tip = "'Brown' kahverengi demektir: brown eyes = kahverengi gözler."
    ),
    MagicEyesQuestion(
        answer = "hazel eyes",
        rawKey = "en_hazel_eyes",
        meaningTr = "Ela gözler (Yeşil-kehribar geçişli)",
        single = false,
        irisColor = Color(0xFFB45309),
        innerRing = Color(0xFF65A30D),
        distractors = listOf("black hair", "blue eyes"),
        tip = "Yeşil ve kehribar/kahverengi karışımı göz rengine 'hazel eyes' (ela) denir!"
    ),
    MagicEyesQuestion(
        answer = "blue eyes",
        rawKey = "en_blue_eyes",
        meaningTr = "Mavi renkli gözler",
        single = false,
        irisColor = Color(0xFF0284C7),
        distractors = listOf("brown eyes", "hazel eyes"),
        tip = "Gök mavisi gözler için 'blue eyes' ifadesi kullanılır."
    ),
    MagicEyesQuestion(
        answer = "hazel eyes",
        rawKey = "en_hazel_eyes",
        meaningTr = "Ela renkli gözler",
        single = false,
        irisColor = Color(0xFFD97706),
        innerRing = Color(0xFF4D7C0F),
        distractors = listOf("green eyes", "blue eyes"),
        tip = "Ela gözler hem yeşil hem de altın-kehribar tonlarını birlikte taşır: hazel eyes!"
    )
)

private fun DrawScope.drawDetailedEye(
    cx: Float,
    cy: Float,
    eyeHalfW: Float,
    eyeHalfH: Float,
    irisColor: Color,
    innerRing: Color?,
    blinkProgress: Float,
    u: Float
) {
    // Kaş yayı
    val browPath = Path().apply {
        moveTo(cx - eyeHalfW * 0.92f, cy - eyeHalfH * 1.48f)
        quadraticTo(cx, cy - eyeHalfH * 2.02f, cx + eyeHalfW * 0.92f, cy - eyeHalfH * 1.42f)
    }
    drawPath(
        browPath,
        color = Color(0xFF334155),
        style = Stroke(width = 5f * u, cap = StrokeCap.Round)
    )

    // Kirpikler (üst kenar)
    val lashCount = 5
    for (i in 0 until lashCount) {
        val t = (i.toFloat() / (lashCount - 1)) * 2f - 1f // -1..1
        val lx = cx + t * eyeHalfW * 0.72f
        val ly = cy - eyeHalfH * (1f - t * t * 0.52f)
        drawLine(
            color = Color(0xFF0F172A),
            start = Offset(lx, ly),
            end = Offset(lx + t * 8f * u, ly - 10f * u),
            strokeWidth = 2.6f * u,
            cap = StrokeCap.Round
        )
    }

    // Badem göz şekli (Sklera)
    val scleraPath = Path().apply {
        moveTo(cx - eyeHalfW, cy)
        quadraticTo(cx, cy - eyeHalfH * 1.75f, cx + eyeHalfW, cy)
        quadraticTo(cx, cy + eyeHalfH * 1.65f, cx - eyeHalfW, cy)
        close()
    }
    drawPath(scleraPath, color = Color.White)

    // İris & Göz Bebeği (Sklera içine kırpılmış)
    clipPath(scleraPath) {
        val irisR = eyeHalfH * 0.92f
        // Dış iris halkası
        drawCircle(
            color = irisColor.darken(0.65f),
            radius = irisR,
            center = Offset(cx, cy)
        )
        // Ana iris gövdesi
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(irisColor.lighten(0.18f), irisColor, irisColor.darken(0.75f)),
                center = Offset(cx, cy),
                radius = irisR
            ),
            radius = irisR * 0.91f,
            center = Offset(cx, cy)
        )
        // Ela gözler için yeşil-kehribar çift tonlu iç halka
        if (innerRing != null) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(innerRing, innerRing.copy(alpha = 0.75f), Color.Transparent),
                    center = Offset(cx, cy),
                    radius = irisR * 0.70f
                ),
                radius = irisR * 0.70f,
                center = Offset(cx, cy)
            )
            drawCircle(
                color = innerRing,
                radius = irisR * 0.56f,
                center = Offset(cx, cy),
                style = Stroke(width = 2.8f * u)
            )
        }
        // Siyah göz bebeği
        drawCircle(
            color = Color(0xFF0F172A),
            radius = irisR * 0.42f,
            center = Offset(cx, cy)
        )
        // Parlak ışık yansımaları
        drawCircle(
            color = Color.White,
            radius = irisR * 0.19f,
            center = Offset(cx - irisR * 0.28f, cy - irisR * 0.28f)
        )
        drawCircle(
            color = Color(0xCCFFFFFF),
            radius = irisR * 0.09f,
            center = Offset(cx + irisR * 0.22f, cy + irisR * 0.20f)
        )

        // Göz kırpma kapağı animasyonu (yukarıdan aşağı iner)
        if (blinkProgress > 0.01f) {
            val lidBottom = (cy - eyeHalfH * 1.15f) + blinkProgress * (eyeHalfH * 2.35f)
            drawRect(
                color = Color(0xFFFDE68A),
                topLeft = Offset(cx - eyeHalfW - 4f * u, cy - eyeHalfH * 1.4f),
                size = Size(eyeHalfW * 2f + 8f * u, (lidBottom - (cy - eyeHalfH * 1.4f)).coerceAtLeast(0f))
            )
            drawLine(
                color = Color(0xFF0F172A),
                start = Offset(cx - eyeHalfW, lidBottom),
                end = Offset(cx + eyeHalfW, lidBottom),
                strokeWidth = 3f * u,
                cap = StrokeCap.Round
            )
        }
    }

    // Dış göz çizgisi
    drawPath(
        scleraPath,
        color = Color(0xFF0F172A),
        style = Stroke(width = 3.2f * u)
    )
    // Kapalı göz gülümseyen kirpik kıvrımı
    if (blinkProgress > 0.85f) {
        drawArc(
            color = Color(0xFF0F172A),
            startAngle = 15f,
            sweepAngle = 150f,
            useCenter = false,
            rect = Rect(cx - eyeHalfW * 0.85f, cy - eyeHalfH * 0.45f, cx + eyeHalfW * 0.85f, cy + eyeHalfH * 0.5f),
            style = Stroke(width = 3.2f * u, cap = StrokeCap.Round)
        )
    }
}

private fun DrawScope.drawArc(
    color: Color,
    startAngle: Float,
    sweepAngle: Float,
    useCenter: Boolean,
    rect: Rect,
    style: Stroke
) {
    drawArc(
        color = color,
        startAngle = startAngle,
        sweepAngle = sweepAngle,
        useCenter = useCenter,
        topLeft = rect.topLeft,
        size = rect.size,
        style = style
    )
}

@Composable
private fun MagicEyesCanvas(
    single: Boolean,
    irisColor: Color,
    innerRing: Color?,
    questionKey: Int,
    modifier: Modifier = Modifier
) {
    val blinkAnim = remember { Animatable(0f) }

    LaunchedEffect(questionKey) {
        while (true) {
            delay(2600)
            blinkAnim.animateTo(1f, animationSpec = tween(110, easing = FastOutSlowInEasing))
            blinkAnim.animateTo(0f, animationSpec = tween(140, easing = FastOutSlowInEasing))
        }
    }

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val u = minOf(w / 280f, h / 150f)

        // Sıcak ten tonunda çerçeveli büyüleyici sahne
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(Color(0xFFFEF3C7), Color(0xFFFDE68A), Color(0xFFFCD34D))
            )
        )
        // Yumuşak ışıltı noktaları
        drawCircle(Color(0x55FFFFFF), radius = 5f * u, center = Offset(w * 0.12f, h * 0.20f))
        drawCircle(Color(0x66FFFFFF), radius = 3.5f * u, center = Offset(w * 0.88f, h * 0.22f))
        drawCircle(Color(0x44FFFFFF), radius = 4f * u, center = Offset(w * 0.16f, h * 0.80f))
        drawCircle(Color(0x55FFFFFF), radius = 4f * u, center = Offset(w * 0.86f, h * 0.78f))

        val cy = h * 0.56f
        val blink = blinkAnim.value

        if (single) {
            drawDetailedEye(
                cx = w / 2f,
                cy = cy,
                eyeHalfW = 58f * u,
                eyeHalfH = 34f * u,
                irisColor = irisColor,
                innerRing = innerRing,
                blinkProgress = blink,
                u = u
            )
        } else {
            val offset = 62f * u
            drawDetailedEye(
                cx = w / 2f - offset,
                cy = cy,
                eyeHalfW = 46f * u,
                eyeHalfH = 29f * u,
                irisColor = irisColor,
                innerRing = innerRing,
                blinkProgress = blink,
                u = u
            )
            drawDetailedEye(
                cx = w / 2f + offset,
                cy = cy,
                eyeHalfW = 46f * u,
                eyeHalfH = 29f * u,
                irisColor = irisColor,
                innerRing = innerRing,
                blinkProgress = blink,
                u = u
            )
        }
    }
}

@Composable
fun MagicEyesExplorerGameScreen(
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
    var questions by remember { mutableStateOf<List<MagicEyesQuestion>>(emptyList()) }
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
        val q = MAGIC_EYES_QUESTIONS.shuffled()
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
        Theme3IntroScreen(
            title = "Magic Eyes: Colors & Plural",
            subtitle = "Grade 2 Theme 3 • Göz Renkleri & Tekil/Çoğul",
            emojiBanner = "👁️✨🌈",
            cardTitle = "Sihirli Gözleri Keşfet!",
            cardDesc = "Tekil (eye) ve çoğul (eyes) farkına dikkat et! Mavi (blue), yeşil (green), kahverengi (brown) ve ela (hazel) gözleri kırparken tanı!",
            startButtonText = "👁️ Göz Macerasına Başla (8 Soru)",
            accentColor = Color(0xFF0284C7),
            cardBg = Color(0xFFF0F9FF),
            cardBorder = Color(0xFF38BDF8),
            cardTitleColor = Color(0xFF0C4A6E),
            cardDescColor = Color(0xFF075985),
            isDarkTheme = isDarkTheme,
            fontFamily = fontFamily,
            backTestTag = "magic_eyes_back_button",
            startTestTag = "magic_eyes_start_button",
            onBack = onBack,
            onStart = { startGame() }
        )
        return
    }

    if (isFinished) {
        Theme3FinishScreen(
            emoji = "👁️🏆",
            title = "Süper Göz Dedektifi!",
            summary = "${questions.size} göz kartından $correctCount tanesini doğru eşleştirdin!",
            sessionStars = sessionStars,
            accentColor = Color(0xFF0284C7),
            borderColor = Color(0xFF38BDF8),
            buttonShape = buttonShape,
            fontFamily = fontFamily,
            replayTestTag = "magic_eyes_replay_button",
            exitTestTag = "magic_eyes_exit_button",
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
        Theme3TopBar(
            label = "Soru ${currentIndex + 1} / ${questions.size}  •  ⭐ $sessionStars",
            progress = progress,
            accentColor = Color(0xFF0284C7),
            trackColor = Color(0xFFE0F2FE),
            fontFamily = fontFamily,
            backTestTag = "magic_eyes_back_button",
            speakTestTag = "magic_eyes_speak_button",
            onBack = { isStarted = false },
            onSpeak = { VoiceAudioManager.playEnglishWord(context, currentQ.rawKey, currentQ.answer) }
        )

        // Özel Canvas Göz Kırpan Canlı Gözler Sahnesi
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            modifier = Modifier
                .fillMaxWidth()
                .border(3.dp, Color(0xFF38BDF8), RoundedCornerShape(24.dp))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MagicEyesCanvas(
                    single = currentQ.single,
                    irisColor = currentQ.irisColor,
                    innerRing = currentQ.innerRing,
                    questionKey = currentIndex,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(150.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .border(2.dp, Color(0xFF7DD3FC), RoundedCornerShape(18.dp))
                )
                Text(
                    text = "İpucu: ${currentQ.meaningTr}",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Black,
                    fontFamily = fontFamily,
                    color = Color(0xFF0369A1),
                    textAlign = TextAlign.Center
                )
                Text(
                    text = if (currentQ.single) "Dikkat: Tek göz var (Tekil)!" else "Dikkat: İki göz var (Çoğul)!",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = fontFamily,
                    color = Color(0xFF64748B),
                    textAlign = TextAlign.Center
                )
            }
        }

        // 3D Şık Butonları
        currentOptions.forEachIndexed { idx, opt ->
            val isPicked = pickedOption == opt
            val isRight = opt == currentQ.answer
            GameOption3DButton(
                text = "👁️  $opt",
                baseColor = Color(0xFF0284C7),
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
                    .testTag("magic_eyes_option_$idx")
            )
        }
    }

    if (showFeedback) {
        FeedbackModal(
            isOpen = true,
            isCorrect = lastOk,
            wrongWord = pickedOption ?: "",
            correctWord = "${currentQ.answer} (${currentQ.meaningTr})",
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
// Ortak Theme 3 Giriş / Üst Çubuk / Bitiş Yardımcıları
// ---------------------------------------------------------------------------

@Composable
private fun Theme3IntroScreen(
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
private fun Theme3TopBar(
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
private fun Theme3FinishScreen(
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
