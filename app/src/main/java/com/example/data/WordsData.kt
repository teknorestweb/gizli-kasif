package com.example.data

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.DirectionsTransit
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Exposure
import androidx.compose.material.icons.rounded.FilterVintage
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.HealthAndSafety
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.ShoppingBasket
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Traffic
import androidx.compose.ui.graphics.Color
import com.example.model.GameModeInfo
import com.example.model.StorePreviewItem
import com.example.model.SubjectCategory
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
            icon = Icons.Rounded.FilterVintage,
            subCategory = "kelime_yazim"
        ),
        GameModeInfo(
            id = 2,
            title = "2. Uzay Köprüsü",
            subtitle = "Doğru kelimeyle köprüyü kur!",
            description = "Bilge Baykuş'un uzay gemisi karşı gezegene geçebilsin diye doğru yazılmış taşları seç!",
            badgeText = "Oyna! • Aktif",
            accentColor = Color(0xFF4F46E5),
            containerColor = Color(0xFFEEF2FF),
            icon = Icons.Rounded.RocketLaunch,
            subCategory = "kelime_yazim"
        ),
        GameModeInfo(
            id = 3,
            title = "3. Kelime Tamircisi",
            subtitle = "Eksik veya yanlış harfi onar!",
            description = "Hatalı yazılmış kelimelerdeki bozuk harfi bul, doğru harfi yerine yerleştir ve tamir et!",
            badgeText = "Oyna! • Aktif",
            accentColor = Color(0xFFF59E0B),
            containerColor = Color(0xFFFFFBEB),
            icon = Icons.Rounded.Build,
            subCategory = "kelime_yazim"
        ),
        GameModeInfo(
            id = 4,
            title = "4. Hızlı Tren",
            subtitle = "Doğru rayı seç, trene yol ver!",
            description = "İstasyona yaklaşan tren için doğru yazılan kelimenin bulunduğu rayı hızlıca işaretle!",
            badgeText = "Oyna! • Aktif",
            accentColor = Color(0xFF0EA5E9),
            containerColor = Color(0xFFF0F9FF),
            icon = Icons.Rounded.DirectionsTransit,
            subCategory = "kelime_yazim"
        ),
        GameModeInfo(
            id = 5,
            title = "5. Kart Eşleştirme",
            subtitle = "Yanlış ve doğru çiftleri bul!",
            description = "Hafıza kartlarını çevirerek yanlış yazımlarla onların doğru karşılıklarını eşleştir!",
            badgeText = "Oyna! • Aktif",
            accentColor = Color(0xFF10B981),
            containerColor = Color(0xFFECFDF5),
            icon = Icons.Rounded.GridView,
            subCategory = "okuma_hikaye"
        ),
        GameModeInfo(
            id = 6,
            title = "6. Zaman Yarışı",
            subtitle = "Süre dolmadan rekor kır!",
            description = "60 saniye içinde karşına çıkan kelimelerin doğru yazılışını seç ve en yüksek yıldızı topla!",
            badgeText = "Oyna! • Aktif",
            accentColor = Color(0xFF8B5CF6),
            containerColor = Color(0xFFF5F3FF),
            icon = Icons.Rounded.Timer,
            subCategory = "kelime_yazim"
        ),
        GameModeInfo(
            id = 7,
            title = "7. Cümle Dedektifi",
            subtitle = "Cümledeki doğru kelimeyi bul!",
            description = "Dedektif Baykuş ile cümleleri oku, boşluğa gelecek kelimenin doğru yazılışını yakala!",
            badgeText = "Oyna! • Aktif",
            accentColor = Color(0xFF7C3AED),
            containerColor = Color(0xFFEDE9FE),
            icon = Icons.Rounded.Search,
            subCategory = "okuma_hikaye"
        ),
        GameModeInfo(
            id = 8,
            title = "8. Sesli Dikte",
            subtitle = "Kelimeyi dinle, doğru yazımını seç!",
            description = "Hoparlörden kelimeyi dinle, kulak kesil ve kartlardan doğru yazılanı yakala!",
            badgeText = "Oyna! • Aktif",
            accentColor = Color(0xFF0284C7),
            containerColor = Color(0xFFE0F2FE),
            icon = Icons.AutoMirrored.Rounded.VolumeUp,
            subCategory = "okuma_hikaye"
        ),
        GameModeInfo(
            id = 9,
            title = "9. Arkadaş Düellosu",
            subtitle = "2 kişi aynı telefonda karşılıklı yarış!",
            description = "Telefonu masaya koyun! Üst taraf 180° dönük 2. Oyuncu, alt taraf 1. Oyuncu için hazırlanır. Doğru kelimeye ilk basan puanı kapar!",
            badgeText = "2 Kişilik • Aktif",
            accentColor = Color(0xFF1E3A8A),
            containerColor = Color(0xFFFEF3C7),
            icon = Icons.Rounded.EmojiEvents,
            subCategory = "kelime_yazim"
        ),
        GameModeInfo(
            id = 10,
            title = "10. Sihirli İksir Kazanı",
            subtitle = "Harfleri sırayla diz, doğru kelimeyi oluştur!",
            description = "Harf baloncuklarına sırayla dokunarak kelimenin doğru yazılışını sihirli kazanda birleştir!",
            badgeText = "Yeni • Sihirli",
            accentColor = Color(0xFF9333EA),
            containerColor = Color(0xFFF3E8FF),
            icon = Icons.Rounded.Science,
            subCategory = "kelime_yazim"
        ),
        GameModeInfo(
            id = 11,
            title = "11. Sesli Masal Atölyesi",
            subtitle = "Masalları doğru kelimelerle tamamla ve dinle!",
            description = "Anlamlı kısa masallardaki boşlukları doğru yazımlarla doldur, sonunda tüm masalı sesli dinle!",
            badgeText = "Yeni • Masal",
            accentColor = Color(0xFFD97706),
            containerColor = Color(0xFFFEF3C7),
            icon = Icons.Rounded.School,
            subCategory = "okuma_hikaye"
        ),
        GameModeInfo(
            id = 12,
            title = "12. Trafik İşaretleri Dedektifi",
            subtitle = "Resmi KGM levhalarını tanı, kuralları öğren!",
            description = "Gerçek resmi trafik işaretlerinin anlamını tahmin et, güvenli trafik kurallarını sesli dinleyerek öğren!",
            badgeText = "Hayat Bilgisi • Aktif",
            accentColor = Color(0xFFEA580C),
            containerColor = Color(0xFFFFEDD5),
            icon = Icons.Rounded.Traffic,
            subject = SubjectCategory.LIFE_SCIENCE,
            subCategory = "trafik_guvenli"
        ),
        GameModeInfo(
            id = 13,
            title = "13. Roket Matematik",
            subtitle = "Toplama & çıkarma ile roketini uçur!",
            description = "2. sınıf toplama ve çıkarma sorularını doğru çözerek roketini uzaya gönder ve yıldız topla!",
            badgeText = "Matematik • Aktif",
            accentColor = Color(0xFF4F46E5),
            containerColor = Color(0xFFE0E7FF),
            icon = Icons.Rounded.RocketLaunch,
            subject = SubjectCategory.MATH,
            subCategory = "sayilar_islem"
        ),
        GameModeInfo(
            id = 14,
            title = "14. Akıllı Saat Kâşifi",
            subtitle = "Tam, yarım ve çeyrek saatleri oku!",
            description = "Analog saat üzerindeki kırmızı akrep ve mavi yelkovana bakarak saatin kaç olduğunu bul!",
            badgeText = "Matematik • Aktif",
            accentColor = Color(0xFF0D9488),
            containerColor = Color(0xFFCCFBF1),
            icon = Icons.Rounded.Schedule,
            subject = SubjectCategory.MATH,
            subCategory = "olcme_geometri"
        ),
        GameModeInfo(
            id = 15,
            title = "15. Çarpım & Ritmik Balonlar",
            subtitle = "1-5 çarpım tablosu ve ritmik sayma!",
            description = "2'şer, 3'er, 4'er, 5'er ritmik sayma ve çarpma balonlarını doğru çözerek patlat!",
            badgeText = "Matematik • Aktif",
            accentColor = Color(0xFFDB2777),
            containerColor = Color(0xFFFCE7F3),
            icon = Icons.Rounded.Calculate,
            subject = SubjectCategory.MATH,
            subCategory = "sayilar_islem"
        ),
        GameModeInfo(
            id = 16,
            title = "16. Güvenli Hayat & Doğa Kâşifi",
            subtitle = "112, geri dönüşüm, yönler ve mevsimler!",
            description = "Acil durumlar, geri dönüşüm, yön bulma, güvenli yolculuk ve mevsimleri eğlenerek öğren!",
            badgeText = "Hayat Bilgisi • Aktif",
            accentColor = Color(0xFF16A34A),
            containerColor = Color(0xFFDCFCE7),
            icon = Icons.Rounded.Public,
            subject = SubjectCategory.LIFE_SCIENCE,
            subCategory = "trafik_guvenli"
        ),
        GameModeInfo(
            id = 17,
            title = "17. Basamak Değeri & Karşılaştırma",
            subtitle = "Onluk, birlik ve < > = sembolleri!",
            description = "Onlar-birler basamağını bul ve sayıları küçüktür, büyüktür, eşittir işaretleriyle karşılaştır!",
            badgeText = "Matematik • Yeni",
            accentColor = Color(0xFF0284C7),
            containerColor = Color(0xFFE0F2FE),
            icon = Icons.Rounded.Exposure,
            subject = SubjectCategory.MATH,
            subCategory = "sayilar_islem"
        ),
        GameModeInfo(
            id = 18,
            title = "18. Geometrik Şekiller & Paralarımız",
            subtitle = "Şekilleri tanı, TL ve kuruş hesapla!",
            description = "Üçgen, kare, dikdörtgen, çember, beşgen ve küpü keşfet; Türk Lirası ve kuruş hesabı yap!",
            badgeText = "Matematik • Yeni",
            accentColor = Color(0xFFD97706),
            containerColor = Color(0xFFFEF3C7),
            icon = Icons.Rounded.Category,
            subject = SubjectCategory.MATH,
            subCategory = "olcme_geometri"
        ),
        GameModeInfo(
            id = 19,
            title = "19. Sağlıklı Beslenme & Hijyen",
            subtitle = "Kahvaltı, diş fırçalama ve hijyen!",
            description = "Sağlıklı beslenme, el yıkama, diş fırçalama, düzenli uyku ve mevsime uygun giyim senaryoları!",
            badgeText = "Hayat Bilgisi • Yeni",
            accentColor = Color(0xFF059669),
            containerColor = Color(0xFFD1FAE5),
            icon = Icons.Rounded.HealthAndSafety,
            subject = SubjectCategory.LIFE_SCIENCE,
            subCategory = "saglik_dunyamiz"
        ),
        GameModeInfo(
            id = 20,
            title = "20. Mevsimler, Yönler & Bayramlarımız",
            subtitle = "Ana yönler, 12 ay ve milli günlerimiz!",
            description = "Kuzey-Güney-Doğu-Batı, 4 mevsim, 29 Ekim, 23 Nisan, 19 Mayıs, 30 Ağustos ve yardımlaşma!",
            badgeText = "Hayat Bilgisi • Yeni",
            accentColor = Color(0xFF7C3AED),
            containerColor = Color(0xFFEDE9FE),
            icon = Icons.Rounded.Explore,
            subject = SubjectCategory.LIFE_SCIENCE,
            subCategory = "saglik_dunyamiz"
        ),
        GameModeInfo(
            id = 21,
            title = "21. Sebep-Sonuç Canavarları",
            subtitle = "Doğru sonucu bul, dostunu evrimleştir!",
            description = "Neden cümlesine uygun sonuç balonunu patlat; yumurtan yavru dosta, ejderhaya ve taçlı efsaneye dönüşsün!",
            badgeText = "Türkçe • Yeni",
            accentColor = Color(0xFF9333EA),
            containerColor = Color(0xFFFAF5FF),
            icon = Icons.Rounded.AutoAwesome,
            subject = SubjectCategory.TURKISH,
            subCategory = "okuma_hikaye"
        ),
        GameModeInfo(
            id = 22,
            title = "22. Zaman Treni: Olayları Sırala!",
            subtitle = "Vagonları 1-2-3 oluş sırasına diz!",
            description = "Karışık verilen olaylara Önce, Sonra ve En Son sırasına göre dokun; treni 8 istasyonda hareket ettir!",
            badgeText = "Türkçe • Yeni",
            accentColor = Color(0xFF0284C7),
            containerColor = Color(0xFFE0F2FE),
            icon = Icons.Rounded.DirectionsTransit,
            subject = SubjectCategory.TURKISH,
            subCategory = "okuma_hikaye"
        ),
        GameModeInfo(
            id = 23,
            title = "23. Dedektif Baykuş: 5N1K",
            subtitle = "Gizemi çöz, Elmas Rozet kazan!",
            description = "Kısa hikâyeleri oku ve dinle; Kim, Ne, Nerede, Ne Zaman, Nasıl, Niçin sorularıyla 8 vakayı çöz!",
            badgeText = "Türkçe • Yeni",
            accentColor = Color(0xFFD97706),
            containerColor = Color(0xFFFEF3C7),
            icon = Icons.Rounded.Search,
            subject = SubjectCategory.TURKISH,
            subCategory = "okuma_hikaye"
        ),
        GameModeInfo(
            id = 24,
            title = "24. Bağlaç Köprüsü",
            subtitle = "Doğru bağlacı seç, köprüyü kur!",
            description = "İki yarım cümleyi çünkü, bu yüzden, için, ama, ve bağlaçlarıyla birleştir; 4 parkurda karşıya geç!",
            badgeText = "Türkçe • Yeni",
            accentColor = Color(0xFF0891B2),
            containerColor = Color(0xFFCFFAFE),
            icon = Icons.Rounded.Explore,
            subject = SubjectCategory.TURKISH,
            subCategory = "okuma_hikaye"
        ),
        GameModeInfo(
            id = 25,
            title = "25. Sağlıklı Alışkanlıklar Çarkı",
            subtitle = "Sağlık ve sporda neden-sonuç!",
            description = "Günlük hayattaki sağlık, hijyen ve spor durumlarının sonucunu tahmin et; Süper Sağlık Kahramanı ol!",
            badgeText = "Türkçe • Yeni",
            accentColor = Color(0xFF059669),
            containerColor = Color(0xFFD1FAE5),
            icon = Icons.Rounded.HealthAndSafety,
            subject = SubjectCategory.TURKISH,
            subCategory = "okuma_hikaye"
        ),
        GameModeInfo(
            id = 26,
            title = "26. Levha Şekli & KGM Doğrulama",
            subtitle = "Üçgen, yuvarlak ve mavi kare!",
            description = "15 resmi KGM levhasının önce şekil/renk sınıfını, ardından doğru adını ve kuralını öğren!",
            badgeText = "Hayat Bilgisi • Yeni",
            accentColor = Color(0xFFDC2626),
            containerColor = Color(0xFFFEE2E2),
            icon = Icons.Rounded.Traffic,
            subject = SubjectCategory.LIFE_SCIENCE,
            subCategory = "trafik_guvenli"
        ),
        GameModeInfo(
            id = 27,
            title = "27. Onluk Bozma Fabrikası",
            subtitle = "Onlukları boz, bloklarla çıkar!",
            description = "Mavi onluk ve turuncu birlik bloklarıyla onluk bozmalı çıkarma işlemlerini görsel olarak çöz!",
            badgeText = "Matematik • Yeni",
            accentColor = Color(0xFF2563EB),
            containerColor = Color(0xFFDBEAFE),
            icon = Icons.Rounded.Calculate,
            subject = SubjectCategory.MATH,
            subCategory = "sayilar_islem"
        ),
        GameModeInfo(
            id = 28,
            title = "28. Zihinden Çıkarma Sörfçüsü",
            subtitle = "10'un katlarıyla dalgaları aş!",
            description = "80 - 30 ve 64 - 10 gibi işlemleri zihinden çöz, sörfçünü Altın Ada'ya ulaştır!",
            badgeText = "Matematik • Yeni",
            accentColor = Color(0xFF0284C7),
            containerColor = Color(0xFFE0F2FE),
            icon = Icons.Rounded.Exposure,
            subject = SubjectCategory.MATH,
            subCategory = "sayilar_islem"
        ),
        GameModeInfo(
            id = 29,
            title = "29. Gizli Kasa Dedektifi",
            subtitle = "Kilitli sayıyı bul, kasayı aç!",
            description = "Toplama ve çıkarma ilişkisiyle verilmeyen çıkan ve eksileni bul; 10 hazine kasasının kilidini aç!",
            badgeText = "Matematik • Yeni",
            accentColor = Color(0xFFD97706),
            containerColor = Color(0xFFFEF3C7),
            icon = Icons.Rounded.Search,
            subject = SubjectCategory.MATH,
            subCategory = "sayilar_islem"
        ),
        GameModeInfo(
            id = 30,
            title = "30. Besin Piramidi & Öğün Tabağı",
            subtitle = "Dengeli beslen, güçlü büyü!",
            description = "Besinleri Yapıcı-Onarıcı, Düzenleyici ve Enerji Verici tabaklara yerleştir; zararlı gıdaları uzak tut!",
            badgeText = "Hayat Bilgisi • Yeni",
            accentColor = Color(0xFF16A34A),
            containerColor = Color(0xFFDCFCE7),
            icon = Icons.Rounded.HealthAndSafety,
            subject = SubjectCategory.LIFE_SCIENCE,
            subCategory = "saglik_dunyamiz"
        ),
        GameModeInfo(
            id = 31,
            title = "31. Mevsim Sepeti: Meyve & Sebze",
            subtitle = "Kış ve yaz sepetlerini doldur!",
            description = "Meyve ve sebzeleri doğru mevsim sepetine yerleştir, vitamin yıldızlarını topla!",
            badgeText = "Hayat Bilgisi • Yeni",
            accentColor = Color(0xFFD97706),
            containerColor = Color(0xFFFEF3C7),
            icon = Icons.Rounded.FilterVintage,
            subject = SubjectCategory.LIFE_SCIENCE,
            subCategory = "saglik_dunyamiz"
        ),
        GameModeInfo(
            id = 32,
            title = "32. Temizlik & Tasarruf Kahramanı",
            subtitle = "Su, elektrik ve hijyen görevleri!",
            description = "Evde ve okulda yapılan 10 davranışı incele; doğru ve tasarruflu mu yoksa israf mı karar ver!",
            badgeText = "Hayat Bilgisi • Yeni",
            accentColor = Color(0xFF0284C7),
            containerColor = Color(0xFFE0F2FE),
            icon = Icons.Rounded.Public,
            subject = SubjectCategory.LIFE_SCIENCE,
            subCategory = "saglik_dunyamiz"
        ),
        GameModeInfo(
            id = 33,
            title = "33. Pazar Sepeti: 2 Adımlı Problemler",
            subtitle = "Manav, fırın ve okul servisi problemleri!",
            description = "10 günlük hayat hikâyesini adım adım çöz; önce ilk işlemi yap, sonra doğru sonuca ulaş!",
            badgeText = "Matematik • Yeni",
            accentColor = Color(0xFF2563EB),
            containerColor = Color(0xFFDBEAFE),
            icon = Icons.Rounded.ShoppingBasket,
            subject = SubjectCategory.MATH,
            subCategory = "sayilar_islem"
        ),
        GameModeInfo(
            id = 34,
            title = "34. Güvenli Yolculuk Simülatörü",
            subtitle = "Karşıdan karşıya geçiş ve kaldırım kuralları!",
            description = "Yaya geçidi, alt-üst geçit, okul servisi ve araç içi güvenlik senaryolarında doğru kararı ver!",
            badgeText = "Hayat Bilgisi • Yeni",
            accentColor = Color(0xFF16A34A),
            containerColor = Color(0xFFDCFCE7),
            icon = Icons.Rounded.Traffic,
            subject = SubjectCategory.LIFE_SCIENCE,
            subCategory = "trafik_guvenli"
        ),
        GameModeInfo(
            id = 35,
            title = "35. Trafik Işıkları & Polis Ustası",
            subtitle = "Trafik lambaları ve polis işaretlerini öğren!",
            description = "Araç ve yaya trafik ışıkları ile trafik polisinin el işaretlerinin anlamlarını öğrenerek trafik ustası ol!",
            badgeText = "Hayat Bilgisi • Yeni",
            accentColor = Color(0xFFEA580C),
            containerColor = Color(0xFFFEF3C7),
            icon = Icons.Rounded.Traffic,
            subject = SubjectCategory.LIFE_SCIENCE,
            subCategory = "trafik_guvenli"
        ),
        GameModeInfo(
            id = 36,
            title = "36. Colors & Numbers",
            subtitle = "Renkler ve sayıların İngilizcesini dinle & seç!",
            description = "Red, Blue, Yellow, One, Two, Ten kelimelerini görsel ve sesli telaffuzla öğren!",
            badgeText = "İngilizce • Yeni",
            accentColor = Color(0xFF7C3AED),
            containerColor = Color(0xFFF3E8FF),
            icon = Icons.Rounded.Palette,
            subject = SubjectCategory.ENGLISH,
            subCategory = "eng_colors_numbers"
        ),
        GameModeInfo(
            id = 37,
            title = "37. Animals & Greetings",
            subtitle = "Hayvanlar ve günlük selamlaşma kalıpları!",
            description = "Cat, Dog, Bird, Hello ve Good morning ifadelerini sesli telaffuzla eğlenerek pekiştir!",
            badgeText = "İngilizce • Yeni",
            accentColor = Color(0xFFDB2777),
            containerColor = Color(0xFFFCE7F3),
            icon = Icons.Rounded.School,
            subject = SubjectCategory.ENGLISH,
            subCategory = "eng_animals_greetings"
        ),
        GameModeInfo(
            id = 38,
            title = "38. English Word Builder (Harf Ustası)",
            subtitle = "Eksik harfi tamamla, okunuşunu dinle!",
            description = "10 temel İngilizce kelimenin eksik harfini bularak yazılışını ve sesli telaffuzunu öğren!",
            badgeText = "İngilizce • Yeni",
            accentColor = Color(0xFF6D28D9),
            containerColor = Color(0xFFEDE9FE),
            icon = Icons.Rounded.AutoAwesome,
            subject = SubjectCategory.ENGLISH,
            subCategory = "eng_colors_numbers"
        ),
        GameModeInfo(
            id = 39,
            title = "39. Classroom Objects",
            subtitle = "Sınıf eşyalarının İngilizcesini dinle & seç!",
            description = "Book, Pencil, School bag, Eraser, Ruler, Desk ve Scissors kelimelerini sesli öğren!",
            badgeText = "İngilizce • Yeni",
            accentColor = Color(0xFF0284C7),
            containerColor = Color(0xFFE0F2FE),
            icon = Icons.Rounded.School,
            subject = SubjectCategory.ENGLISH,
            subCategory = "eng_colors_numbers"
        ),
        GameModeInfo(
            id = 40,
            title = "40. My Body & Face",
            subtitle = "Vücudumuzun bölümlerini İngilizce öğren!",
            description = "Head, Eyes, Ears, Nose, Mouth ve Hands kelimelerini doğru seçerek telaffuzunu dinle!",
            badgeText = "İngilizce • Yeni",
            accentColor = Color(0xFF0D9488),
            containerColor = Color(0xFFCCFBF1),
            icon = Icons.Rounded.HealthAndSafety,
            subject = SubjectCategory.ENGLISH,
            subCategory = "eng_animals_greetings"
        ),
        GameModeInfo(
            id = 41,
            title = "41. Yummy Fruits & Food",
            subtitle = "Meyveler ve içeceklerin İngilizcesini keşfet!",
            description = "Apple, Banana, Orange, Grapes, Watermelon ve Milk kelimelerini görsel ve sesli çalış!",
            badgeText = "İngilizce • Yeni",
            accentColor = Color(0xFFEA580C),
            containerColor = Color(0xFFFFEDD5),
            icon = Icons.Rounded.ShoppingBasket,
            subject = SubjectCategory.ENGLISH,
            subCategory = "eng_colors_numbers"
        ),
        GameModeInfo(
            id = 42,
            title = "42. My Family & Feelings",
            subtitle = "Aile bireylerini ve duyguları öğren!",
            description = "Mother, Father, Sister, Brother ile I am happy / sad cümlelerini eğlenceli quiz ile pekiştir!",
            badgeText = "İngilizce • Yeni",
            accentColor = Color(0xFF9333EA),
            containerColor = Color(0xFFF3E8FF),
            icon = Icons.Rounded.AutoAwesome,
            subject = SubjectCategory.ENGLISH,
            subCategory = "eng_animals_greetings"
        ),
        GameModeInfo(
            id = 43,
            title = "43. Hair Salon: Styles & Colors",
            subtitle = "Saç şekilleri ve renklerini aynada tanı!",
            description = "Long, short, curly, straight, wavy ile blond, brown, black, grey saç modellerini sesli öğren!",
            badgeText = "Theme 3 • Yeni",
            accentColor = Color(0xFFDB2777),
            containerColor = Color(0xFFFDF2F8),
            icon = Icons.Rounded.AutoAwesome,
            subject = SubjectCategory.ENGLISH,
            subCategory = "eng_theme3_body_eyes_hair"
        ),
        GameModeInfo(
            id = 44,
            title = "44. Magic Eyes: Colors & Plural",
            subtitle = "Göz renkleri ve tekil/çoğul (eye / eyes)!",
            description = "Blue, green, brown ve hazel eyes renklerini göz kırpan canlı Canvas sahnede keşfet!",
            badgeText = "Theme 3 • Yeni",
            accentColor = Color(0xFF0284C7),
            containerColor = Color(0xFFF0F9FF),
            icon = Icons.Rounded.Palette,
            subject = SubjectCategory.ENGLISH,
            subCategory = "eng_theme3_body_eyes_hair"
        ),
        GameModeInfo(
            id = 45,
            title = "45. Body Map 1-14 (Vücut Haritası)",
            subtitle = "Numaralı oku takip et, vücut bölümünü bul!",
            description = "Tam boy çocuk figüründeki 1-14 numaralı bölgeleri (hair, head, eye, ear, nose, mouth, shoulder, arm, finger, hand, knee, leg, foot, toe) sesli öğren!",
            badgeText = "Theme 3 • Yeni",
            accentColor = Color(0xFF0D9488),
            containerColor = Color(0xFFF0FDFA),
            icon = Icons.Rounded.HealthAndSafety,
            subject = SubjectCategory.ENGLISH,
            subCategory = "eng_theme3_body_eyes_hair"
        ),
        GameModeInfo(
            id = 46,
            title = "46. Avatar Detective (Saç & Göz Dedektifi)",
            subtitle = "Saç + göz rengi tarifinden doğru karakteri seç!",
            description = "İngilizce saç şekli, rengi ve göz rengi kombinasyonlarını 3 canlı 3D portre kartı arasından bul!",
            badgeText = "Theme 3 • Yeni",
            accentColor = Color(0xFF7C3AED),
            containerColor = Color(0xFFF5F3FF),
            icon = Icons.Rounded.AutoAwesome,
            subject = SubjectCategory.ENGLISH,
            subCategory = "eng_theme3_body_eyes_hair"
        ),
        GameModeInfo(
            id = 47,
            title = "47. Robot Body Doctor (Biyonik Tamir)",
            subtitle = "Arızalı robot parçasını bul, robotu zıplat!",
            description = "Biyonik oyuncak robotta radar halkasıyla işaretli vücut bölümlerini (shoulder, knee, arm, hand, finger, leg, foot, toe, head, eye, ear, mouth) tamir et!",
            badgeText = "Theme 3 • Yeni",
            accentColor = Color(0xFFEA580C),
            containerColor = Color(0xFFFFF7ED),
            icon = Icons.Rounded.HealthAndSafety,
            subject = SubjectCategory.ENGLISH,
            subCategory = "eng_theme3_body_eyes_hair"
        ),
        GameModeInfo(
            id = 48,
            title = "48. Trace & Spell (Harf Defteri)",
            subtitle = "4 çizgili defterde eksik harfleri tamamla!",
            description = "Theme 3 kelimelerini ilkokul güzel yazı defterinde ahşap harf taşlarıyla yazarak ve sesli dinleyerek öğren!",
            badgeText = "Theme 3 • Yeni",
            accentColor = Color(0xFFB45309),
            containerColor = Color(0xFFFFFBEB),
            icon = Icons.Rounded.AutoAwesome,
            subject = SubjectCategory.ENGLISH,
            subCategory = "eng_theme3_body_eyes_hair"
        ),
        GameModeInfo(
            id = 49,
            title = "⚡ Simon Says: Body & Hair Arena",
            subtitle = "Işıklı yarışma sahnesinde 16 karma görevi yakala!",
            description = "Theme 3 final arenasında Body Parts (14) ve Eyes & Hair (15) kelimelerini sesli komutlarla, dönen enerji halkasında ve 2x2 hızlı 3D kartlarla tekrar et!",
            badgeText = "Theme 3 • Final",
            accentColor = Color(0xFF6366F1),
            containerColor = Color(0xFFEEF2FF),
            icon = Icons.Rounded.AutoAwesome,
            subject = SubjectCategory.ENGLISH,
            subCategory = "eng_theme3_body_eyes_hair"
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
