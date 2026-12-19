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

data class BackCardStyleOption(
    val id: String,
    val name: String,
    val price: Int,
    val icon: String,
    val gradientColors: List<Color>,
    val lipColor: Color,
    val borderColor: Color,
    val textColor: Color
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

val PREMIUM_BACK_CARD_STYLES = listOf(
    BackCardStyleOption(
        id = "back_default",
        name = "Klasik Zümrüt Kart",
        price = 0,
        icon = "🌿",
        gradientColors = listOf(Color(0xFF10B981), Color(0xFF059669)),
        lipColor = Color(0xFF047857),
        borderColor = Color(0xFF6EE7B7),
        textColor = Color.White
    ),
    BackCardStyleOption(
        id = "back_gold",
        name = "Kraliyet Altın Kart",
        price = 15,
        icon = "👑",
        gradientColors = listOf(Color(0xFFFACC15), Color(0xFFF97316)),
        lipColor = Color(0xFFB45309),
        borderColor = Color(0xFFFEF08A),
        textColor = Color(0xFF451A03)
    ),
    BackCardStyleOption(
        id = "back_space",
        name = "Uzay Mekiği Kartı",
        price = 20,
        icon = "🚀",
        gradientColors = listOf(Color(0xFF1E1B4B), Color(0xFF4C1D95)),
        lipColor = Color(0xFF0F172A),
        borderColor = Color(0xFF818CF8),
        textColor = Color.White
    ),
    BackCardStyleOption(
        id = "back_candy",
        name = "Şeker Pembesi Kart",
        price = 25,
        icon = "🍬",
        gradientColors = listOf(Color(0xFFEC4899), Color(0xFFD946EF)),
        lipColor = Color(0xFF9D174D),
        borderColor = Color(0xFFFBCFE8),
        textColor = Color.White
    )
)

object AppAppearanceState {
    var equippedCostume by mutableStateOf("default")
    var equippedTheme by mutableStateOf("theme_forest")
    var equippedFont by mutableStateOf("rounded")
    var equippedButtonStyle by mutableStateOf("classic")
    var selectedBackCardStyle by mutableStateOf("back_default")
    var selectedAccessory by mutableStateOf("acc_none")
    var equippedHeaderStyle by mutableStateOf("hdr_default")
    var equippedFooterStyle by mutableStateOf("ftr_default")

    fun loadFromPrefs(context: Context) {
        val prefs = context.getSharedPreferences("yazim_kasifi_store", Context.MODE_PRIVATE)
        val accPrefs = context.getSharedPreferences("shop_accessory_prefs", Context.MODE_PRIVATE)
        equippedCostume = prefs.getString("equipped_costume", "default") ?: "default"
        equippedTheme = normalizeLivingThemeId(prefs.getString("equipped_theme", "theme_forest"))
        equippedFont = prefs.getString("equipped_font", "rounded") ?: "rounded"
        equippedButtonStyle = prefs.getString("equipped_button_style", "classic") ?: "classic"
        selectedBackCardStyle = prefs.getString("selected_back_card_style", "back_default") ?: "back_default"
        selectedAccessory = accPrefs.getString("selected_accessory", "acc_none") ?: "acc_none"
        equippedHeaderStyle = prefs.getString("equipped_header_style", "hdr_default") ?: "hdr_default"
        equippedFooterStyle = prefs.getString("equipped_footer_style", "ftr_default") ?: "ftr_default"
    }

    fun getActiveLivingThemeSpec(): LivingThemeSpec {
        val normalized = normalizeLivingThemeId(equippedTheme)
        return LIVING_THEMES_CATALOG.find { it.id == normalized } ?: LIVING_THEMES_CATALOG.first()
    }

    fun getActiveThemeOption(): StoreThemeOption {
        val spec = getActiveLivingThemeSpec()
        return StoreThemeOption(
            id = spec.id,
            name = spec.name.substringBefore(" &"),
            icon = spec.emoji,
            price = spec.price,
            gradientColors = listOf(Color(spec.topColor), Color(spec.bottomColor)),
            bubbleColor = Color(spec.accentColor)
        )
    }

    fun getActiveFontOption(fontStyleId: String = equippedFont): StoreFontOption =
        PREMIUM_FONTS.find { it.id == fontStyleId } ?: PREMIUM_FONTS.first()

    fun getActiveButtonOption(buttonStyleId: String = equippedButtonStyle): StoreButtonStyleOption =
        PREMIUM_BUTTON_STYLES.find { it.id == buttonStyleId } ?: PREMIUM_BUTTON_STYLES.first()

    fun getActiveHeaderSpec(headerStyleId: String = equippedHeaderStyle): ChromeDesignSpec =
        resolveHeaderDesignSpec(headerStyleId)

    fun getActiveFooterSpec(footerStyleId: String = equippedFooterStyle): ChromeDesignSpec =
        resolveFooterDesignSpec(footerStyleId)

    fun getActiveBackCardOption(backCardStyleId: String = selectedBackCardStyle): BackCardStyleOption {
        val spec = BACK_CARD_THEMES_CATALOG.find { it.id == backCardStyleId }
            ?: BACK_CARD_THEMES_CATALOG.first()
        return BackCardStyleOption(
            id = spec.id,
            name = spec.name,
            price = spec.price,
            icon = spec.emoji,
            gradientColors = listOf(Color(spec.startColor), Color(spec.endColor)),
            lipColor = Color(spec.shadowColor),
            borderColor = Color(spec.borderColor),
            textColor = Color(spec.textColor)
        )
    }

    fun buildAppTypography(fontStyleId: String = equippedFont): Typography {
        val family = getActiveFontOption(fontStyleId).fontFamily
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
