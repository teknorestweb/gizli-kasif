package com.example.ui.screens

import android.view.MotionEvent
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInteropFilter
import kotlin.math.cos
import kotlin.math.sin

data class LivingThemeSpec(
    val id: String,
    val emoji: String,
    val name: String,
    val price: Int,
    val description: String,
    val topColor: Long,
    val bottomColor: Long,
    val accentColor: Long
)

val LIVING_THEMES_CATALOG = listOf(
    LivingThemeSpec(
        "theme_forest",
        "🌲",
        "Zümrüt Orman & Ateşböcekleri",
        0,
        "Katmanlı çam dağları ve gecede dans eden altın ateşböcekleri.",
        0xFFECFDF5,
        0xFFD1FAE5,
        0xFF059669
    ),
    LivingThemeSpec(
        "theme_space",
        "🌌",
        "Galaksi & Kayan Yıldızlar",
        35,
        "Halkalı Satürn gezegeni, takımyıldızlar ve süzülen kuyruklu yıldızlar.",
        0xFF0F172A,
        0xFF1E1B4B,
        0xFF6366F1
    ),
    LivingThemeSpec(
        "theme_ocean",
        "🐠",
        "Mercan Resifi & Baloncuklar",
        45,
        "Okyanus ışık hüzmeleri, dalgalanan yosunlar ve yükselen baloncuklar.",
        0xFFE0F2FE,
        0xFFBAE6FD,
        0xFF0284C7
    ),
    LivingThemeSpec(
        "theme_candy",
        "🍭",
        "Şeker Bulutlar & Gökkuşağı",
        55,
        "Pastel gökyüzünde yüzen pamuk bulutlar ve çift katlı gökkuşağı.",
        0xFFFDF2F8,
        0xFFFCE7F3,
        0xFFDB2777
    ),
    LivingThemeSpec(
        "theme_dino",
        "🦖",
        "Dinozor Vadisi & Gün Batımı",
        65,
        "Kızıl gün batımı, tüten sevimli yanardağ ve vadi silüetleri.",
        0xFFFFF7ED,
        0xFFFED7AA,
        0xFFEA580C
    ),
    LivingThemeSpec(
        "theme_aurora",
        "❄️",
        "Kutup Işıkları & Kar Kristalleri",
        75,
        "Gökyüzünde dalgalanan Aurora ışıkları ve süzülen kar taneleri.",
        0xFF0B1120,
        0xFF134E4A,
        0xFF14B8A6
    ),
    LivingThemeSpec(
        "theme_desert",
        "🏜️",
        "Altın Çöl & Piramitler Gecesi",
        85,
        "Dev parlak dolunay, piramit silüetleri ve uçuşan kum parıltıları.",
        0xFFFEF3C7,
        0xFFFDE68A,
        0xFFD97706
    ),
    LivingThemeSpec(
        "theme_cyber",
        "🤖",
        "Siber Teknoloji & Neon Devreler",
        95,
        "Fütüristik neon ızgara ve devre hatlarında akan enerji sinyalleri.",
        0xFF090D16,
        0xFF172554,
        0xFF06B6D4
    )
)

fun normalizeLivingThemeId(rawId: String?): String = when (rawId) {
    "theme_forest", "theme_space", "theme_ocean", "theme_candy",
    "theme_dino", "theme_aurora", "theme_desert", "theme_cyber" -> rawId
    "space" -> "theme_space"
    "candy" -> "theme_candy"
    "aurora" -> "theme_aurora"
    "beach" -> "theme_desert"
    else -> "theme_forest"
}

fun isDarkLivingTheme(themeId: String): Boolean =
    normalizeLivingThemeId(themeId) in setOf("theme_space", "theme_aurora", "theme_cyber")

private data class TouchSparkle(val x: Float, val y: Float, val createdAt: Long)

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun LivingWorldBackdrop(
    themeId: String,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val normalizedId = remember(themeId) { normalizeLivingThemeId(themeId) }
    val spec = remember(normalizedId) {
        LIVING_THEMES_CATALOG.find { it.id == normalizedId } ?: LIVING_THEMES_CATALOG.first()
    }
    val inf = rememberInfiniteTransition(label = "worldAnim")
    val phase by inf.animateFloat(
        initialValue = 0f,
        targetValue = 6.28318f,
        animationSpec = infiniteRepeatable(tween(12000, easing = LinearEasing), RepeatMode.Restart),
        label = "phase"
    )
    val drift by inf.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(9000, easing = LinearEasing), RepeatMode.Restart),
        label = "drift"
    )

    val sparkles = remember { mutableStateListOf<TouchSparkle>() }

    Box(
        modifier = modifier
            .fillMaxSize()
            .pointerInteropFilter { event ->
                if (event.action == MotionEvent.ACTION_DOWN) {
                    val now = System.currentTimeMillis()
                    sparkles.removeAll { now - it.createdAt > 750L }
                    sparkles.add(TouchSparkle(event.x, event.y, now))
                }
                false // Dokunuşları alt bileşenlere ilet, kesinlikle engelleme!
            }
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // 1. Ana Atmosfer Degradesi
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(Color(spec.topColor), Color(spec.bottomColor))
                )
            )

            // 2. Temaya Özel Katmanlı Sahne Çizimleri
            when (spec.id) {
                "theme_space" -> {
                    // Halkalı Satürn Gezegeni (Sağ Üst)
                    val px = w * 0.80f
                    val py = h * 0.16f
                    drawCircle(
                        Color(0xFFF59E0B).copy(alpha = 0.28f),
                        radius = w * 0.11f,
                        center = Offset(px, py)
                    )
                    drawOval(
                        color = Color(0xFFFDE047).copy(alpha = 0.35f),
                        topLeft = Offset(px - w * 0.19f, py - w * 0.035f),
                        size = Size(w * 0.38f, w * 0.07f),
                        style = Stroke(width = 5f)
                    )
                    // Kayan Yıldız
                    val sx = w * (1.1f - drift * 1.3f)
                    val sy = h * (0.08f + drift * 0.35f)
                    drawLine(
                        color = Color.White.copy(alpha = 0.55f),
                        start = Offset(sx, sy),
                        end = Offset(sx + 75f, sy - 35f),
                        strokeWidth = 4f
                    )
                    // Parlayan Yıldızlar
                    for (i in 0..18) {
                        val rx = ((i * 73) % 100) / 100f * w
                        val ry = ((i * 41) % 100) / 100f * h
                        val alpha = 0.25f + 0.35f * sin(phase + i).coerceIn(0f, 1f)
                        drawCircle(
                            Color.White.copy(alpha = alpha),
                            radius = if (i % 3 == 0) 4.5f else 2.5f,
                            center = Offset(rx, ry)
                        )
                    }
                }

                "theme_ocean" -> {
                    // Su Altı Güneş Hüzmeleri
                    for (i in 0..3) {
                        val rayPath = Path().apply {
                            moveTo(w * (0.15f + i * 0.22f), 0f)
                            lineTo(w * (0.28f + i * 0.22f), 0f)
                            lineTo(w * (0.45f + i * 0.18f), h * 0.75f)
                            lineTo(w * (0.05f + i * 0.18f), h * 0.75f)
                            close()
                        }
                        drawPath(rayPath, Color.White.copy(alpha = 0.16f))
                    }
                    // Dalgalanan Yosunlar (Alt Katman)
                    for (i in 0..4) {
                        val baseX = w * (0.10f + i * 0.20f)
                        val sway = sin(phase + i * 1.1f) * 20f
                        val weed = Path().apply {
                            moveTo(baseX, h)
                            quadraticTo(baseX + sway, h * 0.90f, baseX - sway * 0.5f, h * 0.80f)
                            quadraticTo(baseX + sway * 0.6f, h * 0.90f, baseX + 18f, h)
                            close()
                        }
                        drawPath(weed, Color(0xFF0284C7).copy(alpha = 0.16f))
                    }
                    // Yükselen Hava Baloncukları
                    for (i in 0..14) {
                        val bx = ((i * 67 + 19) % 100) / 100f * w + sin(phase + i) * 14f
                        val by = h * (1f - ((drift + i * 0.07f) % 1f))
                        val br = 6f + (i % 4) * 4f
                        drawCircle(
                            Color.White.copy(alpha = 0.45f),
                            radius = br,
                            center = Offset(bx, by),
                            style = Stroke(width = 2.5f)
                        )
                    }
                }

                "theme_candy" -> {
                    // Çift Katlı Gökkuşağı
                    val arcCenter = Offset(w * 0.5f, h * 0.42f)
                    val rainbowColors = listOf(
                        Color(0xFFF43F5E),
                        Color(0xFFFB923C),
                        Color(0xFFFACC15),
                        Color(0xFF4ADE80),
                        Color(0xFF38BDF8)
                    )
                    rainbowColors.forEachIndexed { idx, col ->
                        val r = w * (0.46f - idx * 0.03f)
                        drawArc(
                            color = col.copy(alpha = 0.22f),
                            startAngle = 180f,
                            sweepAngle = 180f,
                            useCenter = false,
                            topLeft = Offset(arcCenter.x - r, arcCenter.y - r),
                            size = Size(r * 2, r * 2),
                            style = Stroke(width = 12f)
                        )
                    }
                    // Yüzen Pamuk Bulutlar
                    for (i in 0..4) {
                        val cx = ((w * (drift + i * 0.24f)) % (w + 180f)) - 90f
                        val cy = h * (0.12f + (i % 3) * 0.11f)
                        drawCircle(Color.White.copy(alpha = 0.65f), radius = 34f, center = Offset(cx, cy))
                        drawCircle(Color.White.copy(alpha = 0.65f), radius = 26f, center = Offset(cx + 28f, cy + 4f))
                        drawCircle(Color.White.copy(alpha = 0.65f), radius = 24f, center = Offset(cx - 26f, cy + 6f))
                    }
                }

                "theme_dino" -> {
                    // Gün Batımı Güneşi ve Yanardağ Silüeti
                    drawCircle(
                        Color(0xFFF97316).copy(alpha = 0.26f),
                        radius = w * 0.22f,
                        center = Offset(w * 0.25f, h * 0.24f)
                    )
                    val volcano = Path().apply {
                        moveTo(w * 0.45f, h)
                        lineTo(w * 0.68f, h * 0.66f)
                        lineTo(w * 0.78f, h * 0.66f)
                        lineTo(w, h)
                        close()
                    }
                    drawPath(volcano, Color(0xFF9A3412).copy(alpha = 0.16f))
                    // Yükselen Duman Halkaları
                    for (i in 0..3) {
                        val sy = h * (0.62f - ((drift + i * 0.25f) % 0.35f))
                        drawCircle(
                            Color(0xFFEA580C).copy(alpha = 0.22f),
                            radius = 14f + i * 5f,
                            center = Offset(w * 0.73f + sin(phase + i) * 12f, sy)
                        )
                    }
                }

                "theme_aurora" -> {
                    // Dalgalanan Kutup Işıkları (Aurora)
                    val auroraPath = Path().apply {
                        moveTo(0f, h * 0.25f)
                        cubicTo(
                            w * 0.3f,
                            h * (0.12f + 0.06f * sin(phase)),
                            w * 0.7f,
                            h * (0.34f - 0.06f * cos(phase)),
                            w,
                            h * 0.18f
                        )
                        lineTo(w, h * 0.42f)
                        lineTo(0f, h * 0.42f)
                        close()
                    }
                    drawPath(auroraPath, Color(0xFF2DD4BF).copy(alpha = 0.20f))
                    // Süzülen Kar Kristalleri
                    for (i in 0..18) {
                        val sx = ((i * 59) % 100) / 100f * w + sin(phase + i) * 18f
                        val sy = h * ((drift + i * 0.055f) % 1f)
                        drawCircle(Color.White.copy(alpha = 0.55f), radius = 4f, center = Offset(sx, sy))
                    }
                }

                "theme_desert" -> {
                    // Dolunay ve Piramitler
                    drawCircle(
                        Color(0xFFFEF08A).copy(alpha = 0.75f),
                        radius = w * 0.12f,
                        center = Offset(w * 0.78f, h * 0.16f)
                    )
                    val pyr1 = Path().apply {
                        moveTo(w * 0.08f, h)
                        lineTo(w * 0.35f, h * 0.70f)
                        lineTo(w * 0.62f, h)
                        close()
                    }
                    val pyr2 = Path().apply {
                        moveTo(w * 0.48f, h)
                        lineTo(w * 0.72f, h * 0.75f)
                        lineTo(w * 0.96f, h)
                        close()
                    }
                    drawPath(pyr1, Color(0xFFB45309).copy(alpha = 0.15f))
                    drawPath(pyr2, Color(0xFF92400E).copy(alpha = 0.12f))
                    // Uçuşan Kum Parıltıları
                    for (i in 0..12) {
                        val sx = ((i * 63) % 100) / 100f * w + cos(phase + i) * 18f
                        val sy = h * (0.55f + ((i * 31) % 40) / 100f)
                        val glow = 0.20f + 0.35f * sin(phase + i).coerceIn(0f, 1f)
                        drawCircle(Color(0xFFD97706).copy(alpha = glow), radius = 4f, center = Offset(sx, sy))
                    }
                }

                "theme_cyber" -> {
                    // Neon Izgara & Enerji Hatları
                    val step = w / 6f
                    for (i in 1..5) {
                        drawLine(
                            Color(0xFF06B6D4).copy(alpha = 0.18f),
                            Offset(step * i, 0f),
                            Offset(step * i, h),
                            strokeWidth = 2f
                        )
                    }
                    val scanY = h * drift
                    drawLine(
                        Color(0xFF22D3EE).copy(alpha = 0.35f),
                        Offset(0f, scanY),
                        Offset(w, scanY),
                        strokeWidth = 4f
                    )
                    // Devre Düğümleri
                    for (i in 1..5) {
                        val ny = h * (((drift + i * 0.19f) % 1f))
                        drawCircle(
                            Color(0xFF22D3EE).copy(alpha = 0.42f),
                            radius = 5f,
                            center = Offset(step * i, ny)
                        )
                    }
                }

                else -> {
                    // Zümrüt Orman & Dans Eden Ateşböcekleri
                    val hills = Path().apply {
                        moveTo(0f, h * 0.84f)
                        cubicTo(w * 0.35f, h * 0.74f, w * 0.65f, h * 0.90f, w, h * 0.80f)
                        lineTo(w, h)
                        lineTo(0f, h)
                        close()
                    }
                    drawPath(hills, Color(0xFF10B981).copy(alpha = 0.16f))
                    for (i in 0..14) {
                        val fx = ((i * 71) % 100) / 100f * w + cos(phase + i) * 20f
                        val fy = ((i * 47) % 100) / 100f * h + sin(phase + i) * 20f
                        val glow = 0.25f + 0.45f * sin(phase * 1.5f + i).coerceIn(0f, 1f)
                        drawCircle(Color(0xFFFACC15).copy(alpha = glow), radius = 5.5f, center = Offset(fx, fy))
                    }
                }
            }

            // 3. Dokunmatik Sihir Parıltıları
            val now = System.currentTimeMillis()
            sparkles.forEach { sp ->
                val age = (now - sp.createdAt).coerceAtLeast(0L) / 750f
                if (age < 1f) {
                    val alpha = (1f - age) * 0.75f
                    val dist = age * 65f
                    for (k in 0..5) {
                        val ang = Math.toRadians(k * 60.0)
                        val px = sp.x + (dist * cos(ang)).toFloat()
                        val py = sp.y + (dist * sin(ang)).toFloat()
                        drawCircle(
                            Color(spec.accentColor).copy(alpha = alpha),
                            radius = 6f * (1f - age * 0.5f),
                            center = Offset(px, py)
                        )
                    }
                }
            }
        }
        content()
    }
}
