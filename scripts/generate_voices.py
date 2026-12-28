import asyncio
import glob
import hashlib
import os
import re
from typing import Dict, Optional
import edge_tts

VOICE = "tr-TR-EmelNeural"
EN_VOICE = "en-US-AnaNeural"
OUTPUT_DIR = "app/src/main/res/raw"

VOICES_MAP = {
    # Genel Kutlama, Teşvik ve Hazine Sandığı Sesleri
    "voice_correct_1": "Harika! Doğru cevap, böyle devam et şampiyon!",
    "voice_correct_2": "Süpersin! Çok dikkatli düşündün ve başardın!",
    "voice_correct_3": "Aferin sana! Yıldızlar seninle parlıyor!",
    "voice_wrong_1": "Üzülme, bir daha deneyelim. Sen bunu kesinlikle başarabilirsin!",
    "voice_wrong_2": "Az kaldı! İpucuna dikkatlice bakıp tekrar seçelim.",
    "voice_chest_win": "Tebrikler! Sürpriz hazine sandığından harika bir ödül kazandın!",
    "voice_daily_done": "Harikasın! Bugünün üçlü karma görevini tamamladın ve on beş bonus yıldız kazandın!",
    "voice_set_acc_done": "Tebrikler! Tüm aksesuar koleksiyonunu tamamladın ve yüz bonus yıldız kazandın!",
    "voice_set_back_done": "Bravo! Tüm geri kartı koleksiyonunu tamamladın ve yetmiş beş bonus yıldız kazandın!",

    # Mağaza Yavru Hayvan Dostları Sesleri
    "pet_fox": "Merhaba! Ben Minik Tilki. Zekânla bugün tüm bulmacaları çözeceğiz!",
    "pet_owl": "Selam bilgin! Ben Bilge Baykuş. Dikkatle okuyup tüm gizemleri çözelim!",
    "pet_panda": "Harikasın! Ben Sevimli Panda. Sağlıklı ve kurallı bir maceraya hazır mısın?",
    "pet_cat": "Miyav! Seninle oyun oynamak çok eğlenceli, haydi yıldızları toplayalım!",
    "pet_dog": "Hav hav! En sadık oyun arkadaşın olarak her soruda yanındayım!",
    "pet_rabbit": "Zıp zıp! Çok hızlı öğreniyorsun, yeni rekorlara koşalım!",
    "pet_bear": "Sıcacık bir merhaba! Ben Tatlı Ayıcık. Birlikte her dersi kolayca başarırız!",
    "pet_lion": "Kükre şampiyon! Ben Kral Aslan. Cesaretinle tüm yıldızları toplayalım!",
    "pet_dragon": "Roar! Kanatlarımızı açtık, bilgi gökyüzünde zirveye uçuyoruz!",
    "pet_unicorn": "Işıl ışıl parlıyorsun! Gökkuşağı enerjisiyle tüm dersleri başaracağız!",

    # 15 Resmi KGM Trafik Levhası Anlatımları
    "kgm_tri_school": "Okul geçidi uyarı levhası. Okul bölgesine yaklaşıldığını bildirir; sürücüler yavaşlamalı, öğrenciler dikkatli geçmelidir.",
    "kgm_tri_pedestrian": "Yaya geçidi yaklaşımı levhası. İleride yaya geçidi bulunduğunu sürücülere önceden haber veren uyarı levhasıdır.",
    "kgm_tri_lights": "Işıklı işaret cihazı levhası. İleride kırmızı, sarı ve yeşil trafik lambalarının bulunduğunu haber verir.",
    "kgm_tri_slippery": "Kaygan yol levhası. Yağmur, kar veya buz nedeniyle yolun kaygan olabileceğini bildiren uyarı levhasıdır.",
    "kgm_tri_bicycle": "Bisiklet geçebilir levhası. Yola bisikletlilerin çıkabileceğini sürücülere bildiren tehlike uyarı levhasıdır.",
    "kgm_oct_stop": "Dur levhası. Kavşağa girmeden önce araçların mutlaka tamamen durması gerektiğini bildirir.",
    "kgm_cir_no_entry": "Girilmez levhası. Bu yönden sokağa veya yola araç girişinin kesinlikle yasak olduğunu bildirir.",
    "kgm_cir_no_pedestrian": "Yaya giremez levhası. Güvenlik nedeniyle yayaların bu yola girmesinin yasak olduğunu bildirir.",
    "kgm_cir_no_vehicles": "Taşıt giremez levhası. Bu yola motorlu taşıtların giremeyeceğini, yaya bölgesi olduğunu bildirir.",
    "kgm_cir_no_bicycle": "Bisiklet giremez levhası. Bu yolda bisiklet sürmenin yasak olduğunu bildiren trafik tanzim levhasıdır.",
    "kgm_cir_speed_30": "Azami hız sınırı otuz levhası. Okul ve şehir içi bölgelerde araçların saatte en fazla otuz kilometre hızla gidebileceğini bildirir.",
    "kgm_sq_pedestrian": "Yaya geçidi bilgi levhası. Yayaların karşıdan karşıya güvenle geçebileceği işaretli alanı gösterir.",
    "kgm_sq_hospital": "Hastane bilgi levhası. Yakında hastane bulunduğunu, korna çalınmaması ve sessiz olunması gerektiğini gösterir.",
    "kgm_sq_bicycle": "Mecburi bisiklet yolu levhası. Bu yolun yalnızca bisiklet sürücülerine ayrılmış güvenli yol olduğunu gösterir.",
    "kgm_sq_parking": "Park yeri bilgi levhası. Araçların trafiği engellemeden düzenli olarak park edebileceği alanı gösterir.",

    # 12 Başarı Kupası Tebrik Sesleri
    "trophy_0": "Minik Kâşif Kupası. İkinci Sınıf Akademisi yolculuğuna ilk adımını attın!",
    "trophy_1": "Trafik Dedektifi Kupası. On yıldıza ulaştın ve trafik levhalarını tanımaya başladın!",
    "trophy_2": "Onluk Bozma Ustası. Yirmi beş yıldızla çıkarma işlemlerinde onluk bozma ustası oldun!",
    "trophy_3": "Beş N bir K Başdedektifi. Kırk yıldızla hikâyelerdeki tüm gizemleri çözmeye başladın!",
    "trophy_4": "Zaman Ustası Kupası. Altmış yıldızla analog saatleri tam, yarım ve çeyrek olarak okuyorsun!",
    "trophy_5": "Sağlıklı Yaşam Yıldızı. Seksen beş yıldızla dengeli beslenme ve hijyen kurallarının ustası oldun!",
    "trophy_6": "Zaman Treni Kaptanı. Yüz on yıldızla olayları oluş sırasına göre hatasız diziyorsun!",
    "trophy_7": "Gizli Kasa Şifrecisi. Yüz kırk yıldızla verilmeyen eksilen ve çıkanı kolayca buluyorsun!",
    "trophy_8": "Doğa ve Tasarruf Kahramanı. Yüz yetmiş beş yıldızla suyu, elektriği ve doğayı koruyan örnek öğrencisin!",
    "trophy_9": "Bağlaç Köprüsü Mimarı. İki yüz on beş yıldızla cümleleri doğru bağlaçlarla birleştiriyorsun!",
    "trophy_10": "Zihinden İşlem Sörfçüsü. İki yüz altmış yıldızla onun katlarıyla zihinden çıkarma şampiyonusun!",
    "trophy_11": "İkinci Sınıf Altın Akademi Efsanesi. Üç yüz yıldıza ulaşarak tüm derslerin en büyük kupasını kazandın!",
}


ENGLISH_VOICES_MAP = {
    "en_red": "Red",
    "en_blue": "Blue",
    "en_yellow": "Yellow",
    "en_green": "Green",
    "en_orange": "Orange",
    "en_pink": "Pink",
    "en_one": "One",
    "en_two": "Two",
    "en_three": "Three",
    "en_five": "Five",
    "en_ten": "Ten",
    "en_cat": "Cat",
    "en_dog": "Dog",
    "en_bird": "Bird",
    "en_fish": "Fish",
    "en_rabbit": "Rabbit",
    "en_hello": "Hello! How are you?",
    "en_good_morning": "Good morning!",
    "en_thank_you": "Thank you very much!",
    "en_goodbye": "Goodbye! See you!",
    "en_apple": "Apple",
    "en_book": "Book",
    "en_milk": "Milk",
    "en_sun": "Sun",
    "en_star": "Star",
    "en_tree": "Tree",
    "en_bus": "Bus",
    "en_pencil": "Pencil",
    "en_bag": "School bag",
    "en_eraser": "Eraser",
    "en_ruler": "Ruler",
    "en_desk": "Desk",
    "en_scissors": "Scissors",
    "en_head": "Head",
    "en_eyes": "Eyes",
    "en_ears": "Ears",
    "en_nose": "Nose",
    "en_mouth": "Mouth",
    "en_hands": "Hands",
    "en_banana": "Banana",
    "en_grapes": "Grapes",
    "en_watermelon": "Watermelon",
    "en_mother": "Mother",
    "en_father": "Father",
    "en_sister": "Sister",
    "en_brother": "Brother",
    "en_happy": "I am happy!",
    "en_sad": "I am sad.",
    # Grade 2 Theme 3: Hair, Eyes & Body Parts
    "en_hair": "Hair",
    "en_long_hair": "Long hair",
    "en_short_hair": "Short hair",
    "en_curly_hair": "Curly hair",
    "en_straight_hair": "Straight hair",
    "en_wavy_hair": "Wavy hair",
    "en_blond_hair": "Blond hair",
    "en_brown_hair": "Brown hair",
    "en_black_hair": "Black hair",
    "en_grey_hair": "Grey hair",
    "en_eye": "Eye",
    "en_blue_eyes": "Blue eyes",
    "en_green_eyes": "Green eyes",
    "en_brown_eyes": "Brown eyes",
    "en_hazel_eyes": "Hazel eyes",
    "en_ear": "Ear",
    "en_shoulder": "Shoulder",
    "en_arm": "Arm",
    "en_hand": "Hand",
    "en_finger": "Finger",
    "en_leg": "Leg",
    "en_knee": "Knee",
    "en_foot": "Foot",
    "en_toe": "Toe",
}


AAPT2_KEY_RE = re.compile(r"^[a-z0-9_]+$")
TTS_CLEAN_RE = re.compile(
    r"[\u2022\u2190-\u21FF\u2300-\u23FF\u25A0-\u2BFF\uFE00-\uFE0F\u200D\U00010000-\U0010FFFF]"
)


def clean_turkish_tts_text(text: str) -> str:
    cleaned = TTS_CLEAN_RE.sub(" ", text)
    return re.sub(r"\s+", " ", cleaned).strip()


def compute_tr_mp3_key(text: str) -> str:
    clean = clean_turkish_tts_text(text)
    h = hashlib.md5(clean.encode("utf-8")).hexdigest()[:10]
    return f"tr_q_{h}"


def extract_turkish_game_sentences() -> Dict[str, str]:
    turkish_chars = set("çğıöşüÇĞİÖŞÜ")
    extracted: Dict[str, str] = {}
    for kt_file in sorted(glob.glob("app/src/main/java/**/*.kt", recursive=True)):
        try:
            with open(kt_file, "r", encoding="utf-8") as f:
                content = f.read()
            # Çift tırnak içindeki 12-220 karakterlik doğal Türkçe cümleleri yakala
            for m in re.finditer(r'"([^"\\]{12,220})"', content):
                raw = re.sub(r"\s+", " ", m.group(1).strip())
                if "$" in raw or "{" in raw or "http" in raw or "_" in raw:
                    continue
                cleaned = clean_turkish_tts_text(raw)
                if len(cleaned) < 12 or len(cleaned.split()) < 3:
                    continue
                if any(ch in turkish_chars for ch in cleaned):
                    key = compute_tr_mp3_key(cleaned)
                    if AAPT2_KEY_RE.fullmatch(key):
                        extracted[key] = cleaned
        except Exception as exc:
            print(f"[WARN] Failed reading {kt_file}: {exc}")
    return extracted


async def generate_one(
    name: str,
    text: str,
    voice: str = VOICE,
    sem: Optional[asyncio.Semaphore] = None,
) -> bool:
    if not AAPT2_KEY_RE.fullmatch(name):
        print(f"[SKIP] Invalid AAPT2 raw filename: {name}")
        return False

    output_path = os.path.join(OUTPUT_DIR, f"{name}.mp3")

    async def _run() -> bool:
        last_error = None
        for attempt in range(1, 4):
            try:
                communicate = edge_tts.Communicate(text, voice)
                await communicate.save(output_path)
                if os.path.exists(output_path) and os.path.getsize(output_path) > 0:
                    print(f"[OK] {output_path}")
                    return True
                raise RuntimeError("Generated empty MP3 file")
            except Exception as exc:
                last_error = exc
                try:
                    if os.path.exists(output_path):
                        os.remove(output_path)
                except OSError:
                    pass
                print(f"[RETRY {attempt}/3] {name}: {exc}")
                await asyncio.sleep(1.5 * attempt)
        print(f"[WARN] Skipping '{name}' after 3 failed attempts: {last_error}")
        return False

    if sem is not None:
        async with sem:
            return await _run()
    return await _run()


async def main() -> None:
    os.makedirs(OUTPUT_DIR, exist_ok=True)
    sem = asyncio.Semaphore(6)
    extracted_tr = extract_turkish_game_sentences()

    for key in list(VOICES_MAP.keys()) + list(ENGLISH_VOICES_MAP.keys()) + list(extracted_tr.keys()):
        if not AAPT2_KEY_RE.fullmatch(key):
            raise ValueError(f"Unsafe AAPT2 raw resource key detected: '{key}'")

    tasks = []
    for name, text in VOICES_MAP.items():
        tasks.append(generate_one(name, text, VOICE, sem))
    for name, text in ENGLISH_VOICES_MAP.items():
        tasks.append(generate_one(name, text, EN_VOICE, sem))
    for name, text in extracted_tr.items():
        if name not in VOICES_MAP:
            tasks.append(generate_one(name, text, VOICE, sem))

    results = await asyncio.gather(*tasks, return_exceptions=False)
    ok_count = sum(1 for ok in results if ok)
    print(
        f"Generated {ok_count}/{len(results)} MP3 files "
        f"({len(VOICES_MAP)} core TR + {len(extracted_tr)} extracted TR + "
        f"{len(ENGLISH_VOICES_MAP)} EN) in {OUTPUT_DIR}"
    )


if __name__ == "__main__":
    asyncio.run(main())
