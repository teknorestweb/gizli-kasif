package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import kotlin.math.cos
import kotlin.math.sin

private val KgmRed = Color(0xFFD32F2F)
private val KgmBlue = Color(0xFF0054A6)
private val KgmBlack = Color(0xFF14181F)
private val KgmSignalRed = Color(0xFFEF4444)
private val KgmSignalYellow = Color(0xFFFACC15)
private val KgmSignalGreen = Color(0xFF22C55E)

/**
 * Karayolları Genel Müdürlüğü (KGM) standartlarına uygun yüksek kaliteli
 * vektör çizimli resmi Türk trafik işaret levhaları.
 */
@Composable
fun OfficialTrafficSign(
    signId: String,
    modifier: Modifier = Modifier
) {
    BoxWithConstraints(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        val signSize = minOf(maxWidth, maxHeight)
        val density = LocalDensity.current
        val pxSize = with(density) { signSize.toPx() }
        val sp = { factor: Float -> with(density) { (pxSize * factor).toSp() } }

        when (signId) {
            "stop" -> StopSign(size = signSize, fontSize = sp(0.28f))
            "no_entry" -> NoEntrySign(modifier = Modifier.size(signSize))
            "speed_30" -> SpeedLimit30Sign(size = signSize, fontSize = sp(0.40f))
            "no_pedestrian" -> NoPedestrianSign(modifier = Modifier.size(signSize))
            "no_vehicles" -> NoVehiclesSign(modifier = Modifier.size(signSize))
            "pedestrian" -> PedestrianCrossingSign(modifier = Modifier.size(signSize))
            "bicycle" -> BicyclePathSign(modifier = Modifier.size(signSize))
            "hospital" -> HospitalSign(size = signSize, fontSize = sp(0.56f))
            "parking" -> ParkingSign(size = signSize, fontSize = sp(0.56f))
            "school" -> SchoolCrossingSign(modifier = Modifier.size(signSize))
            "traffic_lights" -> TrafficLightsSign(modifier = Modifier.size(signSize))
            "slippery" -> SlipperyRoadSign(modifier = Modifier.size(signSize))
            else -> ParkingSign(size = signSize, fontSize = sp(0.56f))
        }
    }
}

/** TT-2: Resmi Sekizgen Kırmızı "DUR" Levhası */
@Composable
private fun StopSign(
    size: androidx.compose.ui.unit.Dp,
    fontSize: androidx.compose.ui.unit.TextUnit
) {
    Box(
        modifier = Modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val outer = buildOctagonPath(this.size.width / 2f, this.size.height / 2f, this.size.minDimension * 0.48f)
            val rim = buildOctagonPath(this.size.width / 2f, this.size.height / 2f, this.size.minDimension * 0.44f)
            drawPath(outer, KgmRed)
            drawPath(rim, Color.White, style = Stroke(width = this.size.minDimension * 0.032f, join = StrokeJoin.Round))
        }
        Text(
            text = "DUR",
            color = Color.White,
            fontSize = fontSize,
            fontWeight = FontWeight.Black,
            fontFamily = FontFamily.SansSerif,
            letterSpacing = (fontSize.value * 0.05f).sp,
            maxLines = 1
        )
    }
}

private fun buildOctagonPath(cx: Float, cy: Float, r: Float): Path {
    return Path().apply {
        for (i in 0 until 8) {
            val angle = Math.toRadians(22.5 + i * 45.0)
            val x = cx + (r * cos(angle)).toFloat()
            val y = cy + (r * sin(angle)).toFloat()
            if (i == 0) moveTo(x, y) else lineTo(x, y)
        }
        close()
    }
}

/** TT-1: Girişi Olmayan Yol ("Girilmez") */
@Composable
private fun NoEntrySign(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.minDimension
        val cx = size.width / 2f
        val cy = size.height / 2f
        drawCircle(color = Color.White, radius = w * 0.48f, center = Offset(cx, cy))
        drawCircle(color = KgmRed, radius = w * 0.455f, center = Offset(cx, cy))
        drawRoundRect(
            color = Color.White,
            topLeft = Offset(cx - w * 0.31f, cy - w * 0.095f),
            size = Size(w * 0.62f, w * 0.19f),
            cornerRadius = CornerRadius(w * 0.02f, w * 0.02f)
        )
    }
}

/** TT-29: Azami Hız Sınırlaması (30) */
@Composable
private fun SpeedLimit30Sign(
    size: androidx.compose.ui.unit.Dp,
    fontSize: androidx.compose.ui.unit.TextUnit
) {
    Box(
        modifier = Modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = this.size.minDimension
            val cx = this.size.width / 2f
            val cy = this.size.height / 2f
            drawCircle(color = Color.White, radius = w * 0.47f, center = Offset(cx, cy))
            drawCircle(
                color = KgmRed,
                radius = w * 0.42f,
                center = Offset(cx, cy),
                style = Stroke(width = w * 0.11f)
            )
        }
        Text(
            text = "30",
            color = KgmBlack,
            fontSize = fontSize,
            fontWeight = FontWeight.Black,
            fontFamily = FontFamily.SansSerif,
            maxLines = 1
        )
    }
}

/** TT-19: Yaya Giremez */
@Composable
private fun NoPedestrianSign(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.minDimension
        val cx = size.width / 2f
        val cy = size.height / 2f
        drawCircle(color = Color.White, radius = w * 0.47f, center = Offset(cx, cy))
        drawCircle(
            color = KgmRed,
            radius = w * 0.42f,
            center = Offset(cx, cy),
            style = Stroke(width = w * 0.105f)
        )

        // Official walking pedestrian pictogram
        drawWalkingPedestrian(
            centerX = cx,
            topY = cy - w * 0.25f,
            height = w * 0.50f,
            color = KgmBlack
        )

        // Diagonal red prohibition bar with thin white halo for crisp separation
        val offset = w * 0.285f
        drawLine(
            color = Color.White,
            start = Offset(cx - offset, cy - offset),
            end = Offset(cx + offset, cy + offset),
            strokeWidth = w * 0.105f,
            cap = StrokeCap.Butt
        )
        drawLine(
            color = KgmRed,
            start = Offset(cx - offset, cy - offset),
            end = Offset(cx + offset, cy + offset),
            strokeWidth = w * 0.078f,
            cap = StrokeCap.Butt
        )
    }
}

/** TT-8 / TT-10: Motorlu Taşıt Giremez */
@Composable
private fun NoVehiclesSign(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.minDimension
        val cx = size.width / 2f
        val cy = size.height / 2f
        drawCircle(color = Color.White, radius = w * 0.47f, center = Offset(cx, cy))
        drawCircle(
            color = KgmRed,
            radius = w * 0.42f,
            center = Offset(cx, cy),
            style = Stroke(width = w * 0.105f)
        )

        // Front-facing car silhouette (official TT-8 / TT-10 style)
        val carW = w * 0.46f
        val carLeft = cx - carW / 2f
        val carTop = cy - w * 0.20f

        // Cabin
        val cabin = Path().apply {
            moveTo(carLeft + carW * 0.18f, carTop)
            lineTo(carLeft + carW * 0.82f, carTop)
            lineTo(carLeft + carW * 0.91f, carTop + w * 0.16f)
            lineTo(carLeft + carW * 0.09f, carTop + w * 0.16f)
            close()
        }
        drawPath(cabin, KgmBlack)

        // Windshield cutout
        val windshield = Path().apply {
            moveTo(carLeft + carW * 0.23f, carTop + w * 0.04f)
            lineTo(carLeft + carW * 0.77f, carTop + w * 0.04f)
            lineTo(carLeft + carW * 0.84f, carTop + w * 0.145f)
            lineTo(carLeft + carW * 0.16f, carTop + w * 0.145f)
            close()
        }
        drawPath(windshield, Color.White)

        // Side mirrors
        drawRoundRect(
            color = KgmBlack,
            topLeft = Offset(carLeft - w * 0.02f, carTop + w * 0.105f),
            size = Size(w * 0.07f, w * 0.042f),
            cornerRadius = CornerRadius(w * 0.015f, w * 0.015f)
        )
        drawRoundRect(
            color = KgmBlack,
            topLeft = Offset(carLeft + carW - w * 0.05f, carTop + w * 0.105f),
            size = Size(w * 0.07f, w * 0.042f),
            cornerRadius = CornerRadius(w * 0.015f, w * 0.015f)
        )

        // Lower body
        drawRoundRect(
            color = KgmBlack,
            topLeft = Offset(carLeft, carTop + w * 0.145f),
            size = Size(carW, w * 0.16f),
            cornerRadius = CornerRadius(w * 0.04f, w * 0.04f)
        )

        // Headlights
        drawCircle(
            color = Color.White,
            radius = w * 0.036f,
            center = Offset(carLeft + carW * 0.17f, carTop + w * 0.22f)
        )
        drawCircle(
            color = Color.White,
            radius = w * 0.036f,
            center = Offset(carLeft + carW * 0.83f, carTop + w * 0.22f)
        )

        // Grille
        drawRoundRect(
            color = Color.White,
            topLeft = Offset(cx - carW * 0.19f, carTop + w * 0.21f),
            size = Size(carW * 0.38f, w * 0.025f),
            cornerRadius = CornerRadius(w * 0.01f, w * 0.01f)
        )

        // Wheels
        drawRoundRect(
            color = KgmBlack,
            topLeft = Offset(carLeft + carW * 0.07f, carTop + w * 0.28f),
            size = Size(carW * 0.19f, w * 0.095f),
            cornerRadius = CornerRadius(w * 0.02f, w * 0.02f)
        )
        drawRoundRect(
            color = KgmBlack,
            topLeft = Offset(carLeft + carW * 0.74f, carTop + w * 0.28f),
            size = Size(carW * 0.19f, w * 0.095f),
            cornerRadius = CornerRadius(w * 0.02f, w * 0.02f)
        )
    }
}

/** B-14a: Resmi Türk "Yaya Geçidi" Levhası (Mavi kare, beyaz üçgen, yaya ve zebra çizgileri) */
@Composable
private fun PedestrianCrossingSign(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.minDimension
        drawBlueInfoFrame(w)

        // Inner white triangle
        val tri = Path().apply {
            moveTo(w * 0.50f, w * 0.14f)
            lineTo(w * 0.87f, w * 0.84f)
            lineTo(w * 0.13f, w * 0.84f)
            close()
        }
        drawPath(tri, Color.White)

        // Official zebra crossing stripes at the bottom of the triangle
        val stripeTop = w * 0.70f
        val stripeBottom = w * 0.82f
        val stripes = listOf(
            Pair(0.27f to 0.32f, 0.20f to 0.27f),
            Pair(0.39f to 0.44f, 0.36f to 0.42f),
            Pair(0.51f to 0.56f, 0.51f to 0.57f),
            Pair(0.63f to 0.68f, 0.66f to 0.73f)
        )
        stripes.forEach { (top, bot) ->
            val p = Path().apply {
                moveTo(w * top.first, stripeTop)
                lineTo(w * top.second, stripeTop)
                lineTo(w * bot.second, stripeBottom)
                lineTo(w * bot.first, stripeBottom)
                close()
            }
            drawPath(p, KgmBlack)
        }

        // Walking pedestrian silhouette crossing on top of zebra
        drawWalkingPedestrian(
            centerX = w * 0.50f,
            topY = w * 0.30f,
            height = w * 0.41f,
            color = KgmBlack
        )
    }
}

/** TT-37: Resmi Mavi "Bisiklet Yolu" Levhası */
@Composable
private fun BicyclePathSign(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.minDimension
        val cx = size.width / 2f
        val cy = size.height / 2f
        drawCircle(color = Color.White, radius = w * 0.48f, center = Offset(cx, cy))
        drawCircle(color = KgmBlue, radius = w * 0.45f, center = Offset(cx, cy))
        drawCircle(
            color = Color.White,
            radius = w * 0.42f,
            center = Offset(cx, cy),
            style = Stroke(width = w * 0.024f)
        )

        val strokeW = w * 0.040f
        val wheelR = w * 0.135f
        val leftWheel = Offset(cx - w * 0.21f, cy + w * 0.09f)
        val rightWheel = Offset(cx + w * 0.21f, cy + w * 0.09f)
        val crank = Offset(cx - w * 0.02f, cy + w * 0.09f)
        val seatTop = Offset(cx - w * 0.09f, cy - w * 0.11f)
        val headTop = Offset(cx + w * 0.14f, cy - w * 0.11f)
        val headBot = Offset(cx + w * 0.16f, cy - w * 0.05f)

        // Wheels
        drawCircle(Color.White, radius = wheelR, center = leftWheel, style = Stroke(width = strokeW))
        drawCircle(Color.White, radius = wheelR, center = rightWheel, style = Stroke(width = strokeW))
        drawCircle(Color.White, radius = w * 0.025f, center = leftWheel)
        drawCircle(Color.White, radius = w * 0.025f, center = rightWheel)

        // Frame tubes
        drawLine(Color.White, leftWheel, crank, strokeWidth = strokeW, cap = StrokeCap.Round)
        drawLine(Color.White, leftWheel, seatTop, strokeWidth = strokeW, cap = StrokeCap.Round)
        drawLine(Color.White, crank, seatTop, strokeWidth = strokeW, cap = StrokeCap.Round)
        drawLine(Color.White, crank, headBot, strokeWidth = strokeW, cap = StrokeCap.Round)
        drawLine(Color.White, seatTop, headTop, strokeWidth = strokeW, cap = StrokeCap.Round)
        // Fork
        drawLine(Color.White, rightWheel, headTop, strokeWidth = strokeW, cap = StrokeCap.Round)

        // Seat post + saddle
        drawLine(Color.White, seatTop, Offset(seatTop.x - w * 0.02f, seatTop.y - w * 0.06f), strokeWidth = strokeW * 0.9f, cap = StrokeCap.Round)
        drawLine(Color.White, Offset(seatTop.x - w * 0.08f, seatTop.y - w * 0.06f), Offset(seatTop.x + w * 0.05f, seatTop.y - w * 0.06f), strokeWidth = strokeW * 1.15f, cap = StrokeCap.Round)

        // Handlebar stem + curved bar
        val barBase = Offset(headTop.x - w * 0.01f, headTop.y - w * 0.065f)
        drawLine(Color.White, headTop, barBase, strokeWidth = strokeW * 0.9f, cap = StrokeCap.Round)
        drawLine(Color.White, Offset(barBase.x - w * 0.04f, barBase.y), Offset(barBase.x + w * 0.06f, barBase.y), strokeWidth = strokeW * 1.05f, cap = StrokeCap.Round)
    }
}

/** B-21: Resmi Türk "Hastane" Levhası (Mavi kare, beyaz "H") */
@Composable
private fun HospitalSign(
    size: androidx.compose.ui.unit.Dp,
    fontSize: androidx.compose.ui.unit.TextUnit
) {
    Box(
        modifier = Modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawBlueInfoFrame(this.size.minDimension)
        }
        Text(
            text = "H",
            color = Color.White,
            fontSize = fontSize,
            fontWeight = FontWeight.Black,
            fontFamily = FontFamily.SansSerif,
            maxLines = 1
        )
    }
}

/** P-1: Resmi Türk "Park Yeri" Levhası (Mavi kare, beyaz "P") */
@Composable
private fun ParkingSign(
    size: androidx.compose.ui.unit.Dp,
    fontSize: androidx.compose.ui.unit.TextUnit
) {
    Box(
        modifier = Modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawBlueInfoFrame(this.size.minDimension)
        }
        Text(
            text = "P",
            color = Color.White,
            fontSize = fontSize,
            fontWeight = FontWeight.Black,
            fontFamily = FontFamily.SansSerif,
            maxLines = 1
        )
    }
}

/** T-14b: Resmi Türk "Okul Geçidi" Levhası (Kırmızı üçgen, çantalı yürüyen iki çocuk) */
@Composable
private fun SchoolCrossingSign(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.minDimension
        drawWarningTriangle(w)

        // Larger older student on the left with backpack
        drawSchoolChild(
            centerX = w * 0.43f,
            headY = w * 0.45f,
            scale = w * 0.34f,
            color = KgmBlack,
            hasBackpack = true
        )
        // Smaller younger student on the right with backpack
        drawSchoolChild(
            centerX = w * 0.60f,
            headY = w * 0.51f,
            scale = w * 0.27f,
            color = KgmBlack,
            hasBackpack = true
        )
    }
}

/** T-18: Resmi Türk "Işıklı İşaret Cihazı" Levhası */
@Composable
private fun TrafficLightsSign(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.minDimension
        drawWarningTriangle(w)

        // Vertical black traffic signal box
        val boxW = w * 0.17f
        val boxH = w * 0.43f
        val boxLeft = w * 0.50f - boxW / 2f
        val boxTop = w * 0.36f
        drawRoundRect(
            color = KgmBlack,
            topLeft = Offset(boxLeft, boxTop),
            size = Size(boxW, boxH),
            cornerRadius = CornerRadius(w * 0.045f, w * 0.045f)
        )

        // Red, Yellow, Green lit signal lenses
        val lensR = w * 0.053f
        drawCircle(KgmSignalRed, radius = lensR, center = Offset(w * 0.50f, boxTop + boxH * 0.21f))
        drawCircle(KgmSignalYellow, radius = lensR, center = Offset(w * 0.50f, boxTop + boxH * 0.50f))
        drawCircle(KgmSignalGreen, radius = lensR, center = Offset(w * 0.50f, boxTop + boxH * 0.79f))
    }
}

/** T-17: Resmi Türk "Kaygan Yol" Levhası (Sürüklenen otomobil ve dalgalı lastik izleri) */
@Composable
private fun SlipperyRoadSign(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.minDimension
        drawWarningTriangle(w)

        // Wavy S-curved black tire skid marks
        val skid1 = Path().apply {
            moveTo(w * 0.40f, w * 0.62f)
            cubicTo(w * 0.33f, w * 0.67f, w * 0.50f, w * 0.72f, w * 0.35f, w * 0.79f)
        }
        val skid2 = Path().apply {
            moveTo(w * 0.59f, w * 0.62f)
            cubicTo(w * 0.52f, w * 0.67f, w * 0.70f, w * 0.72f, w * 0.55f, w * 0.79f)
        }
        drawPath(skid1, KgmBlack, style = Stroke(width = w * 0.032f, cap = StrokeCap.Round))
        drawPath(skid2, KgmBlack, style = Stroke(width = w * 0.032f, cap = StrokeCap.Round))

        // Slightly tilted rear-view car skidding at top
        rotate(degrees = 14f, pivot = Offset(w * 0.50f, w * 0.52f)) {
            val carW = w * 0.28f
            val carLeft = w * 0.50f - carW / 2f
            val carTop = w * 0.42f

            // Cabin
            val cabin = Path().apply {
                moveTo(carLeft + carW * 0.18f, carTop)
                lineTo(carLeft + carW * 0.82f, carTop)
                lineTo(carLeft + carW * 0.92f, carTop + w * 0.085f)
                lineTo(carLeft + carW * 0.08f, carTop + w * 0.085f)
                close()
            }
            drawPath(cabin, KgmBlack)

            // Rear window
            val win = Path().apply {
                moveTo(carLeft + carW * 0.23f, carTop + w * 0.022f)
                lineTo(carLeft + carW * 0.77f, carTop + w * 0.022f)
                lineTo(carLeft + carW * 0.84f, carTop + w * 0.075f)
                lineTo(carLeft + carW * 0.16f, carTop + w * 0.075f)
                close()
            }
            drawPath(win, Color.White)

            // Lower car body
            drawRoundRect(
                color = KgmBlack,
                topLeft = Offset(carLeft, carTop + w * 0.08f),
                size = Size(carW, w * 0.075f),
                cornerRadius = CornerRadius(w * 0.022f, w * 0.022f)
            )
            // Rear wheels
            drawRoundRect(
                color = KgmBlack,
                topLeft = Offset(carLeft + carW * 0.06f, carTop + w * 0.145f),
                size = Size(carW * 0.20f, w * 0.048f),
                cornerRadius = CornerRadius(w * 0.014f, w * 0.014f)
            )
            drawRoundRect(
                color = KgmBlack,
                topLeft = Offset(carLeft + carW * 0.74f, carTop + w * 0.145f),
                size = Size(carW * 0.20f, w * 0.048f),
                cornerRadius = CornerRadius(w * 0.014f, w * 0.014f)
            )
        }
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawBlueInfoFrame(w: Float) {
    drawRoundRect(
        color = KgmBlue,
        topLeft = Offset(w * 0.05f, w * 0.05f),
        size = Size(w * 0.90f, w * 0.90f),
        cornerRadius = CornerRadius(w * 0.11f, w * 0.11f)
    )
    drawRoundRect(
        color = Color.White,
        topLeft = Offset(w * 0.095f, w * 0.095f),
        size = Size(w * 0.81f, w * 0.81f),
        cornerRadius = CornerRadius(w * 0.075f, w * 0.075f),
        style = Stroke(width = w * 0.032f)
    )
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawWarningTriangle(w: Float) {
    val tri = Path().apply {
        moveTo(w * 0.50f, w * 0.095f)
        lineTo(w * 0.91f, w * 0.84f)
        lineTo(w * 0.09f, w * 0.84f)
        close()
    }
    drawPath(tri, Color.White)
    drawPath(
        path = tri,
        color = KgmRed,
        style = Stroke(
            width = w * 0.105f,
            join = StrokeJoin.Round,
            cap = StrokeCap.Round
        )
    )
    // Clean crisp white inner fill over the inner half of the thick stroke
    val inner = Path().apply {
        moveTo(w * 0.50f, w * 0.21f)
        lineTo(w * 0.81f, w * 0.785f)
        lineTo(w * 0.19f, w * 0.785f)
        close()
    }
    drawPath(inner, Color.White)
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawWalkingPedestrian(
    centerX: Float,
    topY: Float,
    height: Float,
    color: Color
) {
    val headR = height * 0.105f
    val headCenter = Offset(centerX - height * 0.04f, topY + headR)
    drawCircle(color = color, radius = headR, center = headCenter)

    val neck = Offset(centerX - height * 0.02f, topY + headR * 2.25f)
    val shoulder = Offset(centerX - height * 0.02f, topY + height * 0.29f)
    val hip = Offset(centerX + height * 0.03f, topY + height * 0.58f)

    // Torso
    drawLine(color, neck, hip, strokeWidth = height * 0.12f, cap = StrokeCap.Round)

    // Front swinging arm (leftward)
    drawLine(
        color,
        shoulder,
        Offset(centerX - height * 0.22f, topY + height * 0.44f),
        strokeWidth = height * 0.075f,
        cap = StrokeCap.Round
    )
    // Back swinging arm (rightward)
    drawLine(
        color,
        shoulder,
        Offset(centerX + height * 0.18f, topY + height * 0.48f),
        strokeWidth = height * 0.075f,
        cap = StrokeCap.Round
    )

    // Striding front leg (left)
    drawLine(
        color,
        hip,
        Offset(centerX - height * 0.14f, topY + height * 0.78f),
        strokeWidth = height * 0.088f,
        cap = StrokeCap.Round
    )
    drawLine(
        color,
        Offset(centerX - height * 0.14f, topY + height * 0.78f),
        Offset(centerX - height * 0.21f, topY + height * 0.96f),
        strokeWidth = height * 0.082f,
        cap = StrokeCap.Round
    )

    // Striding back leg (right)
    drawLine(
        color,
        hip,
        Offset(centerX + height * 0.17f, topY + height * 0.76f),
        strokeWidth = height * 0.088f,
        cap = StrokeCap.Round
    )
    drawLine(
        color,
        Offset(centerX + height * 0.17f, topY + height * 0.76f),
        Offset(centerX + height * 0.24f, topY + height * 0.96f),
        strokeWidth = height * 0.082f,
        cap = StrokeCap.Round
    )
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawSchoolChild(
    centerX: Float,
    headY: Float,
    scale: Float,
    color: Color,
    hasBackpack: Boolean
) {
    val headR = scale * 0.13f
    drawCircle(color = color, radius = headR, center = Offset(centerX, headY))

    val shoulderY = headY + headR * 1.65f
    val hipY = headY + scale * 0.56f
    val footY = headY + scale * 0.95f

    if (hasBackpack) {
        drawRoundRect(
            color = color,
            topLeft = Offset(centerX + scale * 0.07f, shoulderY + scale * 0.01f),
            size = Size(scale * 0.12f, scale * 0.25f),
            cornerRadius = CornerRadius(scale * 0.04f, scale * 0.04f)
        )
    }

    // Body
    drawLine(
        color,
        Offset(centerX, shoulderY),
        Offset(centerX + scale * 0.01f, hipY),
        strokeWidth = scale * 0.14f,
        cap = StrokeCap.Round
    )
    // Arms
    drawLine(
        color,
        Offset(centerX, shoulderY + scale * 0.03f),
        Offset(centerX - scale * 0.17f, shoulderY + scale * 0.20f),
        strokeWidth = scale * 0.075f,
        cap = StrokeCap.Round
    )
    drawLine(
        color,
        Offset(centerX, shoulderY + scale * 0.03f),
        Offset(centerX + scale * 0.14f, shoulderY + scale * 0.22f),
        strokeWidth = scale * 0.075f,
        cap = StrokeCap.Round
    )
    // Walking legs
    drawLine(
        color,
        Offset(centerX, hipY),
        Offset(centerX - scale * 0.13f, footY),
        strokeWidth = scale * 0.088f,
        cap = StrokeCap.Round
    )
    drawLine(
        color,
        Offset(centerX, hipY),
        Offset(centerX + scale * 0.14f, footY),
        strokeWidth = scale * 0.088f,
        cap = StrokeCap.Round
    )
}
