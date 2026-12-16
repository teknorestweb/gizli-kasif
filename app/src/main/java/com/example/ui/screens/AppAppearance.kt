package com.example.ui.screens

import android.content.Context
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Typography
import androidx.compose.runtime.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class StoreThemeOption(
    val id: String,
    val name: String,
    val icon: String,
    val price: Int,
    val gradientColors: List<Color>,
    val bubbleColor: Color
)

data class StoreFontOption(
    val id: String,
    val name: String,
    val sampleText: String,
    val price: Int,
    val fontFamily: FontFamily
)

data class StoreButtonStyleOption(
    val id: String,
    val name: String,
    val icon: String,
    val price: Int,
    val cornerRadius: Dp,
    val borderColor: Color?,
    val borderWidth: Dp
)

val PREMIUM_THEMES = listOf(
    StoreThemeOption("sky", "Pastel Gökyüzü", "☁️", 0, listOf(Color(0xFFE0F2FE), Color(0xFFEEF2FF), Color(0xFFFEF3C7)), Color(0xFF38BDF8)),
    StoreThemeOption("forest", "Sihirli Orman", "🌲", 20, listOf(Color(0xFFD1FAE5), Color(0xFFECFDF5), Color(0xFFFEF9C3)), Color(0xFF34D399)),
    StoreThemeOption("candy", "Şeker Diyarı", "🍭", 35, listOf(Color(0xFFFCE7F3), Color(0xFFF3E8FF), Color(0xFFFFEDD5)), Color(0xFFF472B6)),
    StoreThemeOption("beach", "Güneşli Kumsal", "🏖️", 50, listOf(Color(0xFFFEF3C7), Color(0xFFFFEDD5), Color(0xFFCCFBF1)), Color(0xFFF59E0B)),
    StoreThemeOption("space", "Yıldızlı Galaksi", "🌌", 65, listOf(Color(0xFFDBEAFE), Color(0xFFE0E7FF), Color(0xFFEDE9FE)), Color(0xFF818CF8)),
    StoreThemeOption("aurora", "Kuzey Işıkları", "✨", 85, listOf(Color(0xFFCCFBF1), Color(0xFFE0E7FF), Color(0xFFFCE7F3)), Color(0xFF2DD4BF))
)

val PREMIUM_FONTS = listOf(
    StoreFontOption("rounded", "Klasik Yuvarlak", "Aa Bb Çç", 0, FontFamily.SansSerif),
    StoreFontOption("serif", "Masal Kitabı", "Aa Bb Çç", 25, FontFamily.Serif),
    StoreFontOption("cursive", "El Yazısı Stili", "Aa Bb Çç", 45, FontFamily.Cursive),
    StoreFontOption("mono", "Daktilo Yazısı", "Aa Bb Çç", 60, FontFamily.Monospace)
)

val PREMIUM_BUTTON_STYLES = listOf(
    StoreButtonStyleOption("classic", "Klasik 3D", "🟦", 0, 20.dp, null, 0.dp),
    StoreButtonStyleOption("pill", "Yumuşak Kapsül", "💊", 25, 32.dp, Color.White.copy(alpha = 0.6f), 2.dp),
    StoreButtonStyleOption("gold_frame", "Altın Çerçeve", "🖼️", 45, 22.dp, Color(0xFFFBBF24), 3.dp),
    StoreButtonStyleOption("crystal", "Kristal Parıltı", "💎", 70, 16.dp, Color(0xFF7DD3FC), 3.dp)
)

object AppAppearanceState {
    var equippedCostume by mutableStateOf("default")
    var equippedTheme by mutableStateOf("sky")
    var equippedFont by mutableStateOf("rounded")
    var equippedButtonStyle by mutableStateOf("classic")

    fun loadFromPrefs(context: Context) {
        val prefs = context.getSharedPreferences("yazim_kasifi_store", Context.MODE_PRIVATE)
        equippedCostume = prefs.getString("equipped_costume", "default") ?: "default"
        equippedTheme = prefs.getString("equipped_theme", "sky") ?: "sky"
        equippedFont = prefs.getString("equipped_font", "rounded") ?: "rounded"
        equippedButtonStyle = prefs.getString("equipped_button_style", "classic") ?: "classic"
    }

    fun getActiveThemeOption(): StoreThemeOption =
        PREMIUM_THEMES.find { it.id == equippedTheme } ?: PREMIUM_THEMES.first()

    fun getActiveFontOption(): StoreFontOption =
        PREMIUM_FONTS.find { it.id == equippedFont } ?: PREMIUM_FONTS.first()

    fun getActiveButtonOption(): StoreButtonStyleOption =
        PREMIUM_BUTTON_STYLES.find { it.id == equippedButtonStyle } ?: PREMIUM_BUTTON_STYLES.first()

    fun buildAppTypography(): Typography {
        val family = getActiveFontOption().fontFamily
        val defaultTypo = Typography()
        return Typography(
            displayLarge = defaultTypo.displayLarge.copy(fontFamily = family),
            displayMedium = defaultTypo.displayMedium.copy(fontFamily = family),
            displaySmall = defaultTypo.displaySmall.copy(fontFamily = family),
            headlineLarge = defaultTypo.headlineLarge.copy(fontFamily = family),
            headlineMedium = defaultTypo.headlineMedium.copy(fontFamily = family),
            headlineSmall = defaultTypo.headlineSmall.copy(fontFamily = family),
            titleLarge = defaultTypo.titleLarge.copy(fontFamily = family),
            titleMedium = defaultTypo.titleMedium.copy(fontFamily = family),
            titleSmall = defaultTypo.titleSmall.copy(fontFamily = family),
            bodyLarge = defaultTypo.bodyLarge.copy(fontFamily = family),
            bodyMedium = defaultTypo.bodyMedium.copy(fontFamily = family),
            bodySmall = defaultTypo.bodySmall.copy(fontFamily = family),
            labelLarge = defaultTypo.labelLarge.copy(fontFamily = family),
            labelMedium = defaultTypo.labelMedium.copy(fontFamily = family),
            labelSmall = defaultTypo.labelSmall.copy(fontFamily = family)
        )
    }
}
