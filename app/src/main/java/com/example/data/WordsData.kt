package com.example.data

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.DirectionsTransit
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.FilterVintage
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.ui.graphics.Color
import com.example.model.GameModeInfo
import com.example.model.StorePreviewItem
import com.example.model.WordItem

object WordsData {

    val words: List<WordItem> = listOf(
        WordItem(1, "horuz", "horoz", 1, "İkinci hecede 'o' harfi vardır."),
        WordItem(2, "gaste", "gazete", 1, "Aradaki 'ze' hecesini yutmamalıyız."),
        WordItem(3, "sovan", "soğan", 1, "'v' değil, yumuşak 'ğ' ile yazılır."),
        WordItem(4, "pisiklet", "bisiklet", 1, "'p' değil, 'b' harfi ile başlar."),
        WordItem(5, "sovuk", "soğuk", 1, "'v' değil, 'ğ' harfi kullanılır."),
        WordItem(6, "sipor", "spor", 1, "'s' ve 'p' arasında 'i' harfi yoktur."),
        WordItem(7, "yalnış", "yanlış", 2, "Yanılmaktan gelir, önce 'n' sonra 'l' gelir."),
        WordItem(8, "kirbit", "kibrit", 2, "Önce 'b', sonra 'r' harfi gelir."),
        WordItem(9, "kiral", "kral", 1, "'k' ve 'r' arasında 'i' harfi yoktur."),
        WordItem(10, "penbe", "pembe", 1, "'b' harfinden önce 'n' değil 'm' gelir."),
        WordItem(11, "öretmen", "öğretmen", 1, "'ö' harfinden sonra 'ğ' vardır."),
        WordItem(12, "doktur", "doktor", 1, "Son hecesi 'tur' değil 'tor'dur."),
        WordItem(13, "mutvak", "mutfak", 1, "'v' değil 'f' harfi ile yazılır."),
        WordItem(14, "matamatik", "matematik", 1, "İkinci hecede 'a' değil 'e' vardır."),
        WordItem(15, "tirafik", "trafik", 1, "'t' ve 'r' arasında 'i' yoktur."),
        WordItem(16, "kirem", "krem", 1, "'k' ve 'r' arasında 'i' yoktur."),
        WordItem(17, "tiren", "tren", 1, "'t' ve 'r' arasında 'i' yoktur."),
        WordItem(18, "öylen", "öğlen", 1, "'y' değil 'ğ' harfi ile yazılır."),
        WordItem(19, "beyenmek", "beğenmek", 2, "'y' değil 'ğ' harfi ile yazılır."),
        WordItem(20, "erezyon", "erozyon", 3, "'e' değil 'o' harfi ile yazılır."),
        WordItem(21, "hopörlör", "hoparlör", 2, "İkinci hecesi 'par' şeklindedir."),
        WordItem(22, "bir kaç", "birkaç", 3, "Bitişik yazılır."),
        WordItem(23, "ard arda", "art arda", 3, "İlk kelime 't' ile biter ve ayrı yazılır."),
        WordItem(24, "iddaa", "iddia", 3, "Sonu 'aa' değil 'ia' ile biter."),
        WordItem(25, "klavuz", "kılavuz", 2, "'k' ve 'l' arasında 'ı' harfi vardır."),
        WordItem(26, "bazan", "bazen", 1, "Son hecesi 'zan' değil 'zen'dir."),
        WordItem(27, "sorna", "sonra", 1, "Önce 'n', sonra 'r' harfi gelir."),
        WordItem(28, "kıravat", "kravat", 1, "'k' ve 'r' arasında 'ı' yoktur."),
        WordItem(29, "sarmısak", "sarımsak", 2, "'r' harfinden sonra 'ı' gelir."),
        WordItem(30, "alış veriş", "alışveriş", 3, "Bitişik yazılır."),
        WordItem(31, "herkez", "herkes", 1, "Sonu 'z' değil 's' harfi ile biter."),
        WordItem(32, "kiprik", "kirpik", 2, "Önce 'r', sonra 'p' harfi gelir."),
        WordItem(33, "ıstırap", "ızdırap", 3, "'s' ve 't' değil, 'z' ve 'd' ile yazılır."),
        WordItem(34, "süpriz", "sürpriz", 2, "İlk hecede 'r' harfi unutulmamalıdır."),
        WordItem(35, "traş", "tıraş", 2, "'t' ve 'r' arasında 'ı' harfi vardır."),
        WordItem(36, "yanlız", "yalnız", 2, "Yalın kelimesinden gelir, önce 'l' sonra 'n' gelir."),
        WordItem(37, "ahçı", "aşçı", 2, "Aş (yemek) kelimesinden gelir, 'ş' ile yazılır."),
        WordItem(38, "cukulata", "çikolata", 1, "'ç' ile başlar ve 'o' harfi vardır."),
        WordItem(39, "herşey", "her şey", 2, "'şey' kelimesi her zaman ayrı yazılır."),
        WordItem(40, "hapşurmak", "hapşırmak", 2, "'u' değil 'ı' harfi ile yazılır."),
        WordItem(41, "satlık", "satılık", 2, "'t' harfinden sonra 'ı' vardır."),
        WordItem(42, "ayle", "aile", 1, "'y' değil 'i' harfi ile yazılır."),
        WordItem(43, "üniverste", "üniversite", 2, "'s' ve 't' arasında 'i' harfi vardır."),
        WordItem(44, "ünvan", "unvan", 3, "TDK kuralına göre 'u' harfi ile başlar."),
        WordItem(45, "şöför", "şoför", 2, "İlk hecesi 'şö' değil 'şo'dur."),
        WordItem(46, "direk", "direkt", 3, "Doğrudan anlamında sonunda 't' harfi vardır."),
        WordItem(47, "antreman", "antrenman", 3, "'e' harfinden sonra 'n' harfi vardır."),
        WordItem(48, "pantilon", "pantolon", 1, "İkinci hecede 'i' değil 'o' vardır."),
        WordItem(49, "seyhat", "seyahat", 2, "'y' harfinden sonra 'a' vardır."),
        WordItem(50, "orjinal", "orijinal", 3, "'r' ve 'j' arasında 'i' harfi vardır.")
    )

    val gameModes: List<GameModeInfo> = listOf(
        GameModeInfo(
            id = 1,
            title = "1. Balon Avcısı",
            subtitle = "Doğru yazılan balonu patlat!",
            description = "Gökyüzünde süzülen balonların içindeki kelimelerden doğru yazılanı seç, yanlış balonları es geç!",
            badgeText = "Oyna! • Aktif",
            accentColor = Color(0xFFEC4899),
            containerColor = Color(0xFFFDF2F8),
            icon = Icons.Rounded.FilterVintage
        ),
        GameModeInfo(
            id = 2,
            title = "2. Uzay Köprüsü",
            subtitle = "Doğru kelimeyle köprüyü kur!",
            description = "Bilge Baykuş'un uzay gemisi karşı gezegene geçebilsin diye doğru yazılmış taşları seç!",
            badgeText = "Oyna! • Aktif",
            accentColor = Color(0xFF4F46E5),
            containerColor = Color(0xFFEEF2FF),
            icon = Icons.Rounded.RocketLaunch
        ),
        GameModeInfo(
            id = 3,
            title = "3. Kelime Tamircisi",
            subtitle = "Eksik veya yanlış harfi onar!",
            description = "Hatalı yazılmış kelimelerdeki bozuk harfi bul, doğru harfi yerine yerleştir ve tamir et!",
            badgeText = "Oyna! • Aktif",
            accentColor = Color(0xFFF59E0B),
            containerColor = Color(0xFFFFFBEB),
            icon = Icons.Rounded.Build
        ),
        GameModeInfo(
            id = 4,
            title = "4. Hızlı Tren",
            subtitle = "Doğru rayı seç, trene yol ver!",
            description = "İstasyona yaklaşan tren için doğru yazılan kelimenin bulunduğu rayı hızlıca işaretle!",
            badgeText = "Oyna! • Aktif",
            accentColor = Color(0xFF0EA5E9),
            containerColor = Color(0xFFF0F9FF),
            icon = Icons.Rounded.DirectionsTransit
        ),
        GameModeInfo(
            id = 5,
            title = "5. Kart Eşleştirme",
            subtitle = "Yanlış ve doğru çiftleri bul!",
            description = "Hafıza kartlarını çevirerek yanlış yazımlarla onların doğru karşılıklarını eşleştir!",
            badgeText = "Oyna! • Aktif",
            accentColor = Color(0xFF10B981),
            containerColor = Color(0xFFECFDF5),
            icon = Icons.Rounded.GridView
        ),
        GameModeInfo(
            id = 6,
            title = "6. Zaman Yarışı",
            subtitle = "Süre dolmadan rekor kır!",
            description = "60 saniye içinde karşına çıkan kelimelerin doğru yazılışını seç ve en yüksek yıldızı topla!",
            badgeText = "Oyna! • Aktif",
            accentColor = Color(0xFF8B5CF6),
            containerColor = Color(0xFFF5F3FF),
            icon = Icons.Rounded.Timer
        ),
        GameModeInfo(
            id = 7,
            title = "7. Cümle Dedektifi",
            subtitle = "Cümledeki doğru kelimeyi bul!",
            description = "Dedektif Baykuş ile cümleleri oku, boşluğa gelecek kelimenin doğru yazılışını yakala!",
            badgeText = "Oyna! • Aktif",
            accentColor = Color(0xFF7C3AED),
            containerColor = Color(0xFFEDE9FE),
            icon = Icons.Rounded.Search
        ),
        GameModeInfo(
            id = 8,
            title = "8. Sesli Dikte",
            subtitle = "Kelimeyi dinle, doğru yazımını seç!",
            description = "Hoparlörden kelimeyi dinle, kulak kesil ve kartlardan doğru yazılanı yakala!",
            badgeText = "Oyna! • Aktif",
            accentColor = Color(0xFF0284C7),
            containerColor = Color(0xFFE0F2FE),
            icon = Icons.AutoMirrored.Rounded.VolumeUp
        ),
        GameModeInfo(
            id = 9,
            title = "9. Arkadaş Düellosu",
            subtitle = "2 kişi aynı telefonda karşılıklı yarış!",
            description = "Telefonu masaya koyun! Üst taraf 180° dönük 2. Oyuncu, alt taraf 1. Oyuncu için hazırlanır. Doğru kelimeye ilk basan puanı kapar!",
            badgeText = "2 Kişilik • Aktif",
            accentColor = Color(0xFF1E3A8A),
            containerColor = Color(0xFFFEF3C7),
            icon = Icons.Rounded.EmojiEvents
        ),
        GameModeInfo(
            id = 10,
            title = "10. Sihirli İksir Kazanı",
            subtitle = "Harfleri sırayla diz, doğru kelimeyi oluştur!",
            description = "Harf baloncuklarına sırayla dokunarak kelimenin doğru yazılışını sihirli kazanda birleştir!",
            badgeText = "Yeni • Sihirli",
            accentColor = Color(0xFF9333EA),
            containerColor = Color(0xFFF3E8FF),
            icon = Icons.Rounded.Science
        ),
        GameModeInfo(
            id = 11,
            title = "11. Sesli Masal Atölyesi",
            subtitle = "Masalları doğru kelimelerle tamamla ve dinle!",
            description = "Anlamlı kısa masallardaki boşlukları doğru yazımlarla doldur, sonunda tüm masalı sesli dinle!",
            badgeText = "Yeni • Masal",
            accentColor = Color(0xFFD97706),
            containerColor = Color(0xFFFEF3C7),
            icon = Icons.Rounded.School
        )
    )

    val storePreviewItems: List<StorePreviewItem> = listOf(
        StorePreviewItem(
            id = "cape_gold",
            title = "Altın Pelerin",
            description = "Bilge Baykuş için parlak yıldızlı kâşif pelerini",
            starCost = 25,
            icon = Icons.Rounded.AutoAwesome,
            accentColor = Color(0xFFF59E0B)
        ),
        StorePreviewItem(
            id = "glasses_star",
            title = "Yıldız Gözlük",
            description = "Kelimeleri daha hızlı gören özel çerçeveli gözlük",
            starCost = 40,
            icon = Icons.Rounded.Star,
            accentColor = Color(0xFF4F46E5)
        ),
        StorePreviewItem(
            id = "hat_scholar",
            title = "Büyük Kâşif Şapkası",
            description = "Tüm seviyeleri tamamlayanlara özel şapka",
            starCost = 75,
            icon = Icons.Rounded.School,
            accentColor = Color(0xFF10B981)
        ),
        StorePreviewItem(
            id = "theme_space",
            title = "Uzay Teması",
            description = "Ana ekranı yıldızlı galaksi arka planına dönüştür",
            starCost = 100,
            icon = Icons.Rounded.Palette,
            accentColor = Color(0xFFEC4899)
        ),
        StorePreviewItem(
            id = "trophy_master",
            title = "Yazım Ustası Kupası",
            description = "Profilinde parlayan özel kupa rozeti",
            starCost = 150,
            icon = Icons.Rounded.EmojiEvents,
            accentColor = Color(0xFF0EA5E9)
        )
    )
}
