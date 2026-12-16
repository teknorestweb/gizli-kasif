# Yazım Kâşifi (v1.0.0) 🦉✨

2. sınıf (7–8 yaş) öğrencileri için **Türkçe yazım kurallarını** eğlenceli, pedagojik ve oyunlaştırılmış bir yaklaşımla öğreten yerli Android (Kotlin + Jetpack Compose + Material 3) eğitim uygulamasıdır.

---

## 🎮 8 Farklı Eğitici Yazım Oyunu

1. **Balon Avcısı** — Gökyüzünde süzülen balonlardan doğru yazılmış kelimeyi seçerek patlat!
2. **Uzay Köprüsü** — Bilge Baykuş'un uzay gemisi karşı gezegene geçebilsin diye doğru yazılı taşlarla köprü kur!
3. **Kelime Tamircisi** — Hatalı yazılmış kelimelerdeki bozuk harfi bul, doğru harfle onar!
4. **Hızlı Tren** — Yaklaşan tren için kelimenin doğru mu yanlış mı yazıldığına hızlıca karar ver!
5. **Kart Eşleştirme** — Kapalı hafıza kartlarını çevirerek kelimenin yanlış yazılışı ile doğru karşılığını eşleştir!
6. **Zaman Yarışı** — 45, 60 veya 90 saniyelik süre dolmadan seri bonuslarıyla yıldız hazinesini topla!
7. **Cümle Dedektifi** — 50 özgün cümle ipucunu okuyarak boşluğa gelecek kelimenin doğru yazılışını yakala!
8. **Sesli Dikte** — Türkçe sesli okuma (Text-to-Speech) desteğiyle kelimeyi dinle ve doğru yazılışını seç!

---

## 🌟 Öne Çıkan Özellikler

- **Pedagojik Hata Öğretimi:** Çocuk yanlış cevap verdiğinde canı yanıp oyun bitmez; hemen yanında kelimenin **doğru yazılışı** ve **Bilge Baykuş'un İpucu** kartı gösterilerek kalıcı öğrenme sağlanır.
- **Akıllı Pratik Motoru:** Kullanıcının en çok hata yaptığı kelimeleri önceliklendirerek oyun turlarına otomatik olarak yerleştirir.
- **Bilge Baykuş Maskotu:** Dokunulabilir, zıplayan ve 8 farklı motivasyon sözü söyleyen etkileşimli maskot.
- **Macera Haritası & Günlük Görevler:** Her gün yenilenen 3 günlük görevle ekstra yıldız ödülleri ve 10 duraklı Yıldız Macera Haritası.
- **Ödül Mağazası:** Kazanılan yıldızlarla Bilge Baykuş için 6 farklı kostüm ve uygulama için 4 farklı pastel arka plan teması açılabilir.
- **Başarı Karnesi & Özel Hata Kampı:** Genel doğruluk oranı, Altın/Gümüş/Tekrar rozetleri, dikkat edilmesi gereken kelimeler listesi ve tek tıkla başlatılabilen **Hata Kampı** mini oyunu.
- **Etkileşimli Yazım Sözlüğü:** 50 temel kelimede seviye filtresi, arama ve favorilere ekleme desteği.
- **Harici Dosyasız Ses Motoru:** `AudioTrack` ile kodla sentezlenen çocuk dostu ses efektleri (üst bardan tek dokunuşla açılıp kapatılabilir).
- **Tamamen Çevrimdışı & Kalıcı:** Veri ve istatistikler cihaz içinde `DataStore` ve `SharedPreferences` ile güvenle saklanır.

---

## 📱 Android Telefona APK Kurulum Adımları

1. Bu deponun sağ tarafındaki **Releases** bölümüne (veya **Actions → Build Android APK**) girin.
2. En güncel sürümden **`Yazim-Kasifi-v1.0.0.apk`** dosyasını Android telefonunuza indirin.
3. İndirilen `.apk` dosyasına dokunun.
4. Android güvenlik uyarısı çıkarsa **Ayarlar → Bu kaynaktan izin ver** seçeneğini etkinleştirin.
5. **Yükle** butonuna dokunun ve kurulum tamamlandığında ana ekrandaki **Yazım Kâşifi** simgesinden oyunu başlatın!

---

## 🛠️ Geliştiriciler İçin Yerel Derleme

Proje Gradle Kotlin DSL ile yapılandırılmıştır (`compileSdk = 36`, `minSdk = 24`, `targetSdk = 36`):

```bash
# Debug APK oluşturmak için:
./gradlew assembleDebug
```

Çıktı APK dosyası `app/build/outputs/apk/debug/` klasöründe üretilir.
