package com.example.ui.screens

data class PetAccessoryItem(
    val id: String,
    val emoji: String,
    val name: String,
    val price: Int,
    val description: String
)

val PET_ACCESSORIES_LIST = listOf(
    PetAccessoryItem("acc_none", "✨", "Aksesuarsız (Doğal)", 0, "Dostunun doğal ve sevimli görünümü."),
    PetAccessoryItem("acc_ribbon", "🎀", "Pembe Neşe Kurdelesi", 20, "Dostuna çok yakışan şirin ve renkli bir kurdele."),
    PetAccessoryItem("acc_hat", "🎩", "Sihirbaz Şapkası", 25, "Kelime ve sayı sihirbazlarının gizemli şapkası."),
    PetAccessoryItem("acc_glasses", "🕶️", "Süper Kahraman Gözlüğü", 30, "Hızlı düşünen kahramanların havalı gözlüğü."),
    PetAccessoryItem("acc_grad", "🎓", "Akademi Mezuniyet Kepi", 40, "2. sınıf bilginlerinin gurur verici kepi."),
    PetAccessoryItem("acc_crown", "👑", "Altın Kral Tacı", 45, "Şampiyonlara yakışan parlak altın taç."),
    PetAccessoryItem("acc_astro", "🚀", "Uzay Astronot Kaskı", 60, "Yıldızlara yolculuk yapan kâşiflerin özel kaskı.")
)

fun getPetAccessoryEmoji(accessoryId: String): String =
    PET_ACCESSORIES_LIST.find { it.id == accessoryId }?.emoji?.takeIf { accessoryId != "acc_none" } ?: ""

fun getPetVoiceLine(petNameOrEmoji: String): String = when {
    petNameOrEmoji.contains("Tilki") || petNameOrEmoji.contains("🦊") ->
        "Merhaba! Ben Minik Tilki. Zekânla bugün tüm bulmacaları çözeceğiz!"
    petNameOrEmoji.contains("Baykuş") || petNameOrEmoji.contains("🦉") ->
        "Selam bilgin! Ben Bilge Baykuş. Dikkatle okuyup tüm gizemleri çözelim!"
    petNameOrEmoji.contains("Panda") || petNameOrEmoji.contains("🐼") ->
        "Harikasın! Ben Sevimli Panda. Sağlıklı ve kurallı bir maceraya hazır mısın?"
    petNameOrEmoji.contains("Kedi") || petNameOrEmoji.contains("🐱") ->
        "Miyav! Seninle oyun oynamak çok eğlenceli, haydi yıldızları toplayalım!"
    petNameOrEmoji.contains("Köpek") || petNameOrEmoji.contains("🐶") ->
        "Hav hav! En sadık oyun arkadaşın olarak her soruda yanındayım!"
    petNameOrEmoji.contains("Tavşan") || petNameOrEmoji.contains("🐰") ->
        "Zıp zıp! Çok hızlı öğreniyorsun, yeni rekorlara koşalım!"
    petNameOrEmoji.contains("Ayıcık") || petNameOrEmoji.contains("🐻") ->
        "Sıcacık bir merhaba! Ben Tatlı Ayıcık. Birlikte her dersi kolayca başarırız!"
    petNameOrEmoji.contains("Aslan") || petNameOrEmoji.contains("🦁") ->
        "Kükre şampiyon! Ben Kral Aslan. Cesaretinle tüm yıldızları toplayalım!"
    petNameOrEmoji.contains("Ejderha") || petNameOrEmoji.contains("🐉") ->
        "Roar! Kanatlarımızı açtık, bilgi gökyüzünde zirveye uçuyoruz!"
    petNameOrEmoji.contains("Tekboynuz") || petNameOrEmoji.contains("🦄") ->
        "Işıl ışıl parlıyorsun! Gökkuşağı enerjisiyle tüm dersleri başaracağız!"
    else ->
        "Harikasın! Seninle birlikte öğrenmek ve yıldız toplamak çok güzel!"
}
