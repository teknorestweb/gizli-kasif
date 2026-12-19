package com.example.ui.screens

import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

data class ChromeDesignSpec(
    val id: String,
    val emoji: String,
    val name: String,
    val price: Int,
    val description: String,
    val startColor: Long,
    val endColor: Long,
    val borderColor: Long,
    val contentColor: Long,
    val activePillColor: Long
)

val PREMIUM_HEADER_CATALOG = listOf(
    ChromeDesignSpec(
        "hdr_default",
        "🌿",
        "Zümrüt Orman Şeridi",
        0,
        "Ferah yeşil tonlu, göz dostu klasik üst başlık.",
        0xFFECFDF5,
        0xFFD1FAE5,
        0xFF10B981,
        0xFF065F46,
        0xFFA7F3D0
    ),
    ChromeDesignSpec(
        "hdr_gold",
        "👑",
        "Kraliyet Altın Tacı",
        30,
        "Parlak altın varak çerçeveli şampiyon başlığı.",
        0xFFFEF9C3,
        0xFFFDE68A,
        0xFFF59E0B,
        0xFF78350F,
        0xFFFCD34D
    ),
    ChromeDesignSpec(
        "hdr_space",
        "🚀",
        "Galaksi Yıldız Kokpiti",
        40,
        "Gece mavisi ve neon mor yıldızlı uzay üst barı.",
        0xFF1E1B4B,
        0xFF312E81,
        0xFF818CF8,
        0xFFFFFFFF,
        0xFF4338CA
    ),
    ChromeDesignSpec(
        "hdr_candy",
        "🍬",
        "Şeker Bulut Kuşağı",
        45,
        "Pastel pembe ve çilek kreması dokulu neşeli başlık.",
        0xFFFDF2F8,
        0xFFFCE7F3,
        0xFFEC4899,
        0xFF831843,
        0xFFFBCFE8
    ),
    ChromeDesignSpec(
        "hdr_hero",
        "⚡",
        "Süper Kahraman Kalkanı",
        50,
        "Güçlü lacivert-kırmızı zırhlı kahraman üst barı.",
        0xFF1E3A8A,
        0xFF991B1B,
        0xFFEF4444,
        0xFFFFFFFF,
        0xFFDC2626
    ),
    ChromeDesignSpec(
        "hdr_rainbow",
        "🌈",
        "Gökkuşağı Kristal Bar",
        60,
        "Gökyüzü mavisi ve lavanta prizma geçişli sihirli bar.",
        0xFFE0F2FE,
        0xFFF3E8FF,
        0xFF8B5CF6,
        0xFF3B0764,
        0xFFDDD6FE
    )
)

val PREMIUM_FOOTER_CATALOG = listOf(
    ChromeDesignSpec(
        "ftr_default",
        "🍃",
        "Klasik Doğa Rıhtımı",
        0,
        "Temiz beyaz-zümrüt geçişli modern alt menü.",
        0xFFFFFFFF,
        0xFFECFDF5,
        0xFF10B981,
        0xFF065F46,
        0xFFD1FAE5
    ),
    ChromeDesignSpec(
        "ftr_space",
        "🛸",
        "Uzay İstasyonu Rıhtımı",
        35,
        "Parlayan neon vurgulu koyu uzay navigasyon barı.",
        0xFF0F172A,
        0xFF1E1B4B,
        0xFF6366F1,
        0xFFFFFFFF,
        0xFF312E81
    ),
    ChromeDesignSpec(
        "ftr_castle",
        "🏰",
        "Altın Şato Köprüsü",
        45,
        "Sıcak altın ve kehribar çerçeveli kraliyet menüsü.",
        0xFFFFFBEB,
        0xFFFEF3C7,
        0xFFD97706,
        0xFF78350F,
        0xFFFDE68A
    ),
    ChromeDesignSpec(
        "ftr_candy",
        "🍭",
        "Pamuk Şeker Bulvarı",
        50,
        "Yumuşak pembe tonlu tatlı navigasyon rıhtımı.",
        0xFFFFF1F2,
        0xFFFCE7F3,
        0xFFF43F5E,
        0xFF881337,
        0xFFFECDD3
    ),
    ChromeDesignSpec(
        "ftr_ocean",
        "🌊",
        "Mercan Resifi Güvertesi",
        55,
        "Turkuaz okyanus esintili canlı alt menü barı.",
        0xFFF0F9FF,
        0xFFE0F2FE,
        0xFF0284C7,
        0xFF0C4A6E,
        0xFFBAE6FD
    ),
    ChromeDesignSpec(
        "ftr_dragon",
        "🐉",
        "Ejderha Ateşi Rıhtımı",
        65,
        "Kraliyet moru ve altın işlemeli efsanevi menü.",
        0xFF2E1065,
        0xFF4C1D95,
        0xFFFACC15,
        0xFFFEF08A,
        0xFF6D28D9
    )
)

data class ResolvedCardPalette(
    val surfaceColor: Color,
    val shadowColor: Color,
    val borderColor: Color,
    val badgeBgColor: Color,
    val titleColor: Color,
    val subtitleColor: Color,
    val fontFamily: FontFamily,
    val cornerRadius: Dp = 22.dp,
    val buttonBorderColor: Color? = null,
    val buttonBorderWidth: Dp = 0.dp,
    val isDarkTheme: Boolean = false
)

fun resolveDynamicCardPalette(
    themeId: String,
    fontStyleId: String,
    buttonStyleId: String
): ResolvedCardPalette {
    val font = AppAppearanceState.getActiveFontOption(fontStyleId).fontFamily
    val btnStyle = AppAppearanceState.getActiveButtonOption(buttonStyleId)
    val normalizedTheme = normalizeLivingThemeId(themeId)
    val isDark = isDarkLivingTheme(normalizedTheme)
    val base = when (normalizedTheme) {
        "theme_space" -> ResolvedCardPalette(Color(0xFF1E1B4B), Color(0xFF090D16), Color(0xFF6366F1), Color(0xFF312E81), Color.White, Color(0xFFC7D2FE), font, btnStyle.cornerRadius, btnStyle.borderColor, btnStyle.borderWidth, true)
        "theme_aurora" -> ResolvedCardPalette(Color(0xFF0F292E), Color(0xFF041316), Color(0xFF2DD4BF), Color(0xFF134E4A), Color.White, Color(0xFF99F6E4), font, btnStyle.cornerRadius, btnStyle.borderColor, btnStyle.borderWidth, true)
        "theme_cyber" -> ResolvedCardPalette(Color(0xFF0F172A), Color(0xFF020617), Color(0xFF06B6D4), Color(0xFF164E63), Color.White, Color(0xFFA5F3FC), font, btnStyle.cornerRadius, btnStyle.borderColor, btnStyle.borderWidth, true)
        "theme_candy" -> ResolvedCardPalette(Color(0xFFFFF5F7), Color(0xFFFBCFE8), Color(0xFFF472B6), Color(0xFFFCE7F3), Color(0xFF831843), Color(0xFF9D174D), font, btnStyle.cornerRadius, btnStyle.borderColor, btnStyle.borderWidth, false)
        "theme_ocean" -> ResolvedCardPalette(Color(0xFFF0F9FF), Color(0xFFBAE6FD), Color(0xFF38BDF8), Color(0xFFE0F2FE), Color(0xFF0C4A6E), Color(0xFF0369A1), font, btnStyle.cornerRadius, btnStyle.borderColor, btnStyle.borderWidth, false)
        "theme_dino" -> ResolvedCardPalette(Color(0xFFFFF7ED), Color(0xFFFED7AA), Color(0xFFFB923C), Color(0xFFFFEDD5), Color(0xFF7C2D12), Color(0xFF9A3412), font, btnStyle.cornerRadius, btnStyle.borderColor, btnStyle.borderWidth, false)
        "theme_desert" -> ResolvedCardPalette(Color(0xFFFFFBEB), Color(0xFFFDE68A), Color(0xFFF59E0B), Color(0xFFFEF3C7), Color(0xFF78350F), Color(0xFF92400E), font, btnStyle.cornerRadius, btnStyle.borderColor, btnStyle.borderWidth, false)
        else -> ResolvedCardPalette(Color.White, Color(0xFFA7F3D0), Color(0xFF34D399), Color(0xFFECFDF5), Color(0xFF064E3B), Color(0xFF047857), font, btnStyle.cornerRadius, btnStyle.borderColor, btnStyle.borderWidth, false)
    }
    return if (buttonStyleId.contains("gold", true) && !isDark) {
        base.copy(borderColor = Color(0xFFF59E0B), shadowColor = Color(0xFFFCD34D))
    } else if (buttonStyleId.contains("gold", true) && isDark) {
        base.copy(borderColor = Color(0xFFFBBF24))
    } else if (buttonStyleId.contains("crystal", true)) {
        base.copy(borderColor = Color(0xFF38BDF8))
    } else {
        base
    }
}

fun resolveHeaderDesignSpec(id: String): ChromeDesignSpec =
    PREMIUM_HEADER_CATALOG.find { it.id == id } ?: PREMIUM_HEADER_CATALOG.first()

fun resolveFooterDesignSpec(id: String): ChromeDesignSpec =
    PREMIUM_FOOTER_CATALOG.find { it.id == id } ?: PREMIUM_FOOTER_CATALOG.first()

data class AppAppearanceSnapshot(
    val selectedLivingTheme: String = "theme_forest",
    val selectedFontStyle: String = "rounded",
    val selectedButtonStyle: String = "classic",
    val selectedBackCardStyle: String = "back_default",
    val selectedHeaderStyle: String = "hdr_default",
    val selectedFooterStyle: String = "ftr_default",
    val selectedPet: String = "default",
    val selectedAccessory: String = "acc_none"
)

val LocalAppAppearance = compositionLocalOf { AppAppearanceSnapshot() }

val LocalAppDesignPalette = compositionLocalOf {
    resolveDynamicCardPalette("theme_forest", "rounded", "classic")
}
