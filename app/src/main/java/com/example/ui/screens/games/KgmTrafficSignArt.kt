package com.example.ui.screens.games

import android.graphics.Paint
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import kotlin.math.cos
import kotlin.math.sin

enum class KgmGroup(val label: String, val ruleDescription: String) {
    WARNING(
        "Üçgen Levha (Tehlike Uyarı)",
        "Kırmızı kenarlı beyaz üçgen levhalar ilerideki tehlikeleri haber verir ve yavaşlamamızı ister."
    ),
    PROHIBIT(
        "Kırmızı Yuvarlak / Sekizgen (Yasaklama)",
        "Kırmızı daire ve sekizgen levhalar trafikte uyulması zorunlu yasak ve kuralları bildirir."
    ),
    INFO(
        "Mavi Kare Levha (Bilgi İşareti)",
        "Mavi kare levhalar yayalara ve sürücülere güvenli geçiş veya hizmet yerlerini gösterir."
    )
}

data class KgmVerifiedSign(
    val id: String,
    val title: String,
    val group: KgmGroup,
    val childRule: String
)

val KGM_VERIFIED_SIGNS = listOf(
    // 1. TEHLİKE UYARI LEVHALARI (Kırmızı Kenarlı Beyaz Üçgen)
    KgmVerifiedSign(
        "tri_school",
        "Okul Geçidi (Uyarı)",
        KgmGroup.WARNING,
        "Okul bölgesine yaklaşıldığını bildirir; sürücüler yavaşlamalı, öğrenciler dikkatli geçmelidir."
    ),
    KgmVerifiedSign(
        "tri_pedestrian",
        "Yaya Geçidi Yaklaşımı",
        KgmGroup.WARNING,
        "İleride yaya geçidi bulunduğunu sürücülere önceden haber veren uyarı levhasıdır."
    ),
    KgmVerifiedSign(
        "tri_lights",
        "Işıklı İşaret Cihazı",
        KgmGroup.WARNING,
        "İleride kırmızı, sarı ve yeşil trafik lambalarının bulunduğunu haber verir."
    ),
    KgmVerifiedSign(
        "tri_slippery",
        "Kaygan Yol",
        KgmGroup.WARNING,
        "Yağmur, kar veya buz nedeniyle yolun kaygan olabileceğini bildiren uyarı levhasıdır."
    ),
    KgmVerifiedSign(
        "tri_bicycle",
        "Bisiklet Geçebilir",
        KgmGroup.WARNING,
        "Yola bisikletlilerin çıkabileceğini sürücülere bildiren tehlike uyarı levhasıdır."
    ),

    // 2. TRAFİK TANZİM / YASAKLAMA LEVHALARI (Kırmızı Sekizgen & Kırmızı Daire)
    KgmVerifiedSign(
        "oct_stop",
        "DUR",
        KgmGroup.PROHIBIT,
        "Kavşağa girmeden önce araçların mutlaka tamamen durması gerektiğini bildirir."
    ),
    KgmVerifiedSign(
        "cir_no_entry",
        "Girilmez",
        KgmGroup.PROHIBIT,
        "Bu yönden sokağa veya yola araç girişinin kesinlikle yasak olduğunu bildirir."
    ),
    KgmVerifiedSign(
        "cir_no_pedestrian",
        "Yaya Giremez",
        KgmGroup.PROHIBIT,
        "Güvenlik nedeniyle yayaların bu yola girmesinin yasak olduğunu bildirir."
    ),
    KgmVerifiedSign(
        "cir_no_vehicles",
        "Taşıt Giremez",
        KgmGroup.PROHIBIT,
        "Bu yola motorlu taşıtların giremeyeceğini, yaya bölgesi olduğunu bildirir."
    ),
    KgmVerifiedSign(
        "cir_no_bicycle",
        "Bisiklet Giremez",
        KgmGroup.PROHIBIT,
        "Bu yolda bisiklet sürmenin yasak olduğunu bildiren trafik tanzim levhasıdır."
    ),
    KgmVerifiedSign(
        "cir_speed_30",
        "Azami Hız Sınırı 30",
        KgmGroup.PROHIBIT,
        "Okul ve şehir içi bölgelerde araçların saatte en fazla 30 km hızla gidebileceğini bildirir."
    ),

    // 3. BİLGİ İŞARETLERİ (Mavi Kare)
    KgmVerifiedSign(
        "sq_pedestrian",
        "Yaya Geçidi",
        KgmGroup.INFO,
        "Yayaların karşıdan karşıya güvenle geçebileceği işaretli alanı gösterir."
    ),
    KgmVerifiedSign(
        "sq_hospital",
        "Hastane",
        KgmGroup.INFO,
        "Yakında hastane bulunduğunu, korna çalınmaması ve sessiz olunması gerektiğini gösterir."
    ),
    KgmVerifiedSign(
        "sq_bicycle",
        "Mecburi Bisiklet Yolu",
        KgmGroup.INFO,
        "Bu yolun yalnızca bisiklet sürücülerine ayrılmış güvenli yol olduğunu gösterir."
    ),
    KgmVerifiedSign(
        "sq_parking",
        "Park Yeri",
        KgmGroup.INFO,
        "Araçların trafiği engellemeden düzenli olarak park edebileceği alanı gösterir."
    )
)

@Composable
fun KgmVerifiedSignCanvas(signId: String, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val s = minOf(w, h)
        val cx = w / 2f
        val cy = h / 2f

        val boldText = Paint().apply {
            isAntiAlias = true
            isFakeBoldText = true
            textAlign = Paint.Align.CENTER
        }

        val kgmRed = Color(0xFFDC2626)
        val kgmBlue = Color(0xFF1D4ED8)
        val kgmInk = Color(0xFF0F172A)

        fun drawStickPerson(px: Float, py: Float, scale: Float, color: Color) {
            val u = s * scale
            drawCircle(color, radius = 0.055f * u, center = Offset(px, py - 0.145f * u))
            drawLine(
                color = color,
                start = Offset(px, py - 0.085f * u),
                end = Offset(px, py + 0.06f * u),
                strokeWidth = 0.048f * u,
                cap = StrokeCap.Round
            )
            drawLine(
                color = color,
                start = Offset(px - 0.08f * u, py - 0.02f * u),
                end = Offset(px + 0.08f * u, py - 0.02f * u),
                strokeWidth = 0.038f * u,
                cap = StrokeCap.Round
            )
            drawLine(
                color = color,
                start = Offset(px, py + 0.055f * u),
                end = Offset(px - 0.065f * u, py + 0.175f * u),
                strokeWidth = 0.04f * u,
                cap = StrokeCap.Round
            )
            drawLine(
                color = color,
                start = Offset(px, py + 0.055f * u),
                end = Offset(px + 0.065f * u, py + 0.175f * u),
                strokeWidth = 0.04f * u,
                cap = StrokeCap.Round
            )
        }

        fun drawBicycleIcon(bx: Float, by: Float, scale: Float, color: Color) {
            val u = s * scale
            val wr = 0.085f * u
            val strokeW = 0.028f * u
            val leftWheel = Offset(bx - 0.13f * u, by + 0.06f * u)
            val rightWheel = Offset(bx + 0.13f * u, by + 0.06f * u)
            val seatTop = Offset(bx - 0.02f * u, by - 0.035f * u)
            val handleTop = Offset(bx + 0.09f * u, by - 0.035f * u)
            val pedal = Offset(bx + 0.01f * u, by + 0.06f * u)

            drawCircle(color, radius = wr, center = leftWheel, style = Stroke(width = strokeW))
            drawCircle(color, radius = wr, center = rightWheel, style = Stroke(width = strokeW))
            drawLine(color, leftWheel, seatTop, strokeWidth = strokeW, cap = StrokeCap.Round)
            drawLine(color, seatTop, handleTop, strokeWidth = strokeW, cap = StrokeCap.Round)
            drawLine(color, handleTop, rightWheel, strokeWidth = strokeW, cap = StrokeCap.Round)
            drawLine(color, seatTop, pedal, strokeWidth = strokeW, cap = StrokeCap.Round)
            drawLine(color, pedal, handleTop, strokeWidth = strokeW * 0.85f, cap = StrokeCap.Round)
        }

        when {
            signId == "oct_stop" -> {
                val r = s * 0.45f
                val oct = Path()
                for (i in 0 until 8) {
                    val ang = Math.toRadians(22.5 + i * 45.0)
                    val x = cx + (r * cos(ang)).toFloat()
                    val y = cy + (r * sin(ang)).toFloat()
                    if (i == 0) oct.moveTo(x, y) else oct.lineTo(x, y)
                }
                oct.close()
                drawPath(oct, kgmRed)
                drawPath(oct, Color.White, style = Stroke(width = s * 0.032f, join = StrokeJoin.Round))
                boldText.color = android.graphics.Color.WHITE
                boldText.textSize = s * 0.25f
                drawContext.canvas.nativeCanvas.drawText("DUR", cx, cy + s * 0.09f, boldText)
            }

            signId == "cir_no_entry" -> {
                drawCircle(kgmRed, radius = s * 0.44f, center = Offset(cx, cy))
                drawCircle(Color.White, radius = s * 0.44f, center = Offset(cx, cy), style = Stroke(width = s * 0.022f))
                drawRoundRect(
                    color = Color.White,
                    topLeft = Offset(cx - s * 0.29f, cy - s * 0.08f),
                    size = Size(s * 0.58f, s * 0.16f),
                    cornerRadius = CornerRadius(s * 0.025f, s * 0.025f)
                )
            }

            signId.startsWith("cir_") -> {
                val r = s * 0.41f
                drawCircle(Color.White, radius = r, center = Offset(cx, cy))
                drawCircle(kgmRed, radius = r, center = Offset(cx, cy), style = Stroke(width = s * 0.095f))
                when (signId) {
                    "cir_speed_30" -> {
                        boldText.color = android.graphics.Color.parseColor("#0F172A")
                        boldText.textSize = s * 0.36f
                        drawContext.canvas.nativeCanvas.drawText("30", cx, cy + s * 0.125f, boldText)
                    }
                    "cir_no_pedestrian" -> {
                        drawStickPerson(cx, cy, 1.15f, kgmInk)
                        drawLine(
                            color = kgmRed,
                            start = Offset(cx - s * 0.27f, cy - s * 0.27f),
                            end = Offset(cx + s * 0.27f, cy + s * 0.27f),
                            strokeWidth = s * 0.068f
                        )
                    }
                    "cir_no_bicycle" -> {
                        drawBicycleIcon(cx, cy, 1.15f, kgmInk)
                        drawLine(
                            color = kgmRed,
                            start = Offset(cx - s * 0.27f, cy - s * 0.27f),
                            end = Offset(cx + s * 0.27f, cy + s * 0.27f),
                            strokeWidth = s * 0.068f
                        )
                    }
                    "cir_no_vehicles" -> {
                        // Taşıt giremez: Boş beyaz daire + kalın kırmızı çerçeve (KGM resmi standardı)
                    }
                }
            }

            signId.startsWith("sq_") -> {
                val pad = s * 0.07f
                val side = s * 0.86f
                val corner = CornerRadius(s * 0.10f, s * 0.10f)
                drawRoundRect(kgmBlue, Offset(pad, pad), Size(side, side), corner)
                drawRoundRect(Color.White, Offset(pad, pad), Size(side, side), corner, style = Stroke(width = s * 0.025f))
                when (signId) {
                    "sq_hospital" -> {
                        boldText.color = android.graphics.Color.WHITE
                        boldText.textSize = s * 0.50f
                        drawContext.canvas.nativeCanvas.drawText("H", cx, cy + s * 0.18f, boldText)
                    }
                    "sq_parking" -> {
                        boldText.color = android.graphics.Color.WHITE
                        boldText.textSize = s * 0.50f
                        drawContext.canvas.nativeCanvas.drawText("P", cx, cy + s * 0.18f, boldText)
                    }
                    "sq_bicycle" -> {
                        drawBicycleIcon(cx, cy - s * 0.02f, 1.35f, Color.White)
                    }
                    "sq_pedestrian" -> {
                        val tri = Path().apply {
                            moveTo(cx, s * 0.18f)
                            lineTo(s * 0.82f, s * 0.80f)
                            lineTo(s * 0.18f, s * 0.80f)
                            close()
                        }
                        drawPath(tri, Color.White)
                        drawStickPerson(cx, cy + s * 0.07f, 0.9f, kgmInk)
                    }
                }
            }

            signId.startsWith("tri_") -> {
                val tri = Path().apply {
                    moveTo(cx, s * 0.11f)
                    lineTo(s * 0.90f, s * 0.86f)
                    lineTo(s * 0.10f, s * 0.86f)
                    close()
                }
                drawPath(tri, Color.White)
                drawPath(tri, kgmRed, style = Stroke(width = s * 0.078f, join = StrokeJoin.Round))
                when (signId) {
                    "tri_school" -> {
                        drawStickPerson(cx - s * 0.08f, cy + s * 0.12f, 0.85f, kgmInk)
                        drawStickPerson(cx + s * 0.09f, cy + s * 0.16f, 0.68f, kgmInk)
                    }
                    "tri_pedestrian" -> {
                        drawStickPerson(cx, cy + s * 0.13f, 0.86f, kgmInk)
                    }
                    "tri_lights" -> {
                        drawRoundRect(
                            color = Color(0xFF1E293B),
                            topLeft = Offset(cx - s * 0.08f, cy - s * 0.09f),
                            size = Size(s * 0.16f, s * 0.38f),
                            cornerRadius = CornerRadius(s * 0.035f, s * 0.035f)
                        )
                        drawCircle(Color(0xFFEF4444), radius = s * 0.042f, center = Offset(cx, cy - s * 0.01f))
                        drawCircle(Color(0xFFFACC15), radius = s * 0.042f, center = Offset(cx, cy + s * 0.10f))
                        drawCircle(Color(0xFF22C55E), radius = s * 0.042f, center = Offset(cx, cy + s * 0.21f))
                    }
                    "tri_bicycle" -> {
                        drawBicycleIcon(cx, cy + s * 0.14f, 0.82f, kgmInk)
                    }
                    "tri_slippery" -> {
                        drawRoundRect(
                            color = kgmInk,
                            topLeft = Offset(cx - s * 0.11f, cy - s * 0.04f),
                            size = Size(s * 0.22f, s * 0.12f),
                            cornerRadius = CornerRadius(s * 0.025f, s * 0.025f)
                        )
                        drawLine(
                            color = kgmInk,
                            start = Offset(cx - s * 0.08f, cy + s * 0.10f),
                            end = Offset(cx + s * 0.08f, cy + s * 0.26f),
                            strokeWidth = s * 0.03f,
                            cap = StrokeCap.Round
                        )
                        drawLine(
                            color = kgmInk,
                            start = Offset(cx + s * 0.08f, cy + s * 0.10f),
                            end = Offset(cx - s * 0.08f, cy + s * 0.26f),
                            strokeWidth = s * 0.03f,
                            cap = StrokeCap.Round
                        )
                    }
                }
            }
        }
    }
}
