package com.example.ui.screens.games

import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.FeedbackModal
import com.example.ui.screens.AppAppearanceState
import com.example.ui.screens.LocalAppAppearance
import com.example.ui.screens.VoiceAudioManager
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import com.example.ui.screens.LocalAppDesignPalette

private data class EnglishItem(
    val emoji: String,
    val rawKey: String,
    val badge: String,
    val promptTr: String,
    val englishAnswer: String,
    val distractors: List<String>,
    val tipTr: String
)

private val COLORS_NUMBERS_POOL = listOf(
    EnglishItem("🔴", "en_red", "COLORS (RENKLER)", "Kırmızı rengin İngilizcesi nedir?", "Red", listOf("Blue", "Green"), "'Red' İngilizcede Kırmızı anlamına gelir."),
    EnglishItem("🔵", "en_blue", "COLORS (RENKLER)", "Mavi rengin İngilizcesi nedir?", "Blue", listOf("Yellow", "Pink"), "'Blue' İngilizcede Mavi anlamına gelir."),
    EnglishItem("🟡", "en_yellow", "COLORS (RENKLER)", "Sarı rengin İngilizcesi nedir?", "Yellow", listOf("Orange", "Red"), "'Yellow' İngilizcede Sarı anlamına gelir."),
    EnglishItem("🟢", "en_green", "COLORS (RENKLER)", "Yeşil rengin İngilizcesi nedir?", "Green", listOf("Blue", "Pink"), "'Green' İngilizcede Yeşil anlamına gelir."),
    EnglishItem("🟠", "en_orange", "COLORS (RENKLER)", "Turuncu rengin İngilizcesi nedir?", "Orange", listOf("Yellow", "Green"), "'Orange' hem Turuncu rengi hem de Portakal meyvesini anlatır."),
    EnglishItem("🩷", "en_pink", "COLORS (RENKLER)", "Pembe rengin İngilizcesi nedir?", "Pink", listOf("Red", "Blue"), "'Pink' İngilizcede Pembe anlamına gelir."),
    EnglishItem("1️⃣", "en_one", "NUMBERS (SAYILAR)", "1 (Bir) sayısının İngilizcesi nedir?", "One", listOf("Two", "Ten"), "'One' İngilizcede 1 (Bir) demektir."),
    EnglishItem("2️⃣", "en_two", "NUMBERS (SAYILAR)", "2 (İki) sayısının İngilizcesi nedir?", "Two", listOf("Three", "Five"), "'Two' İngilizcede 2 (İki) demektir."),
    EnglishItem("3️⃣", "en_three", "NUMBERS (SAYILAR)", "3 (Üç) sayısının İngilizcesi nedir?", "Three", listOf("One", "Ten"), "'Three' İngilizcede 3 (Üç) demektir."),
    EnglishItem("5️⃣", "en_five", "NUMBERS (SAYILAR)", "5 (Beş) sayısının İngilizcesi nedir?", "Five", listOf("Two", "Three"), "'Five' İngilizcede 5 (Beş) demektir."),
    EnglishItem("🔟", "en_ten", "NUMBERS (SAYILAR)", "10 (On) sayısının İngilizcesi nedir?", "Ten", listOf("One", "Five"), "'Ten' İngilizcede 10 (On) demektir.")
)

private val ANIMALS_GREETINGS_POOL = listOf(
    EnglishItem("🐱", "en_cat", "ANIMALS (HAYVANLAR)", "Sevimli Kedi hayvanının İngilizcesi nedir?", "Cat", listOf("Dog", "Bird"), "'Cat' İngilizcede Kedi demektir."),
    EnglishItem("🐶", "en_dog", "ANIMALS (HAYVANLAR)", "Sadık Köpek hayvanının İngilizcesi nedir?", "Dog", listOf("Cat", "Fish"), "'Dog' İngilizcede Köpek demektir."),
    EnglishItem("🐦", "en_bird", "ANIMALS (HAYVANLAR)", "Uçan Kuş hayvanının İngilizcesi nedir?", "Bird", listOf("Rabbit", "Dog"), "'Bird' İngilizcede Kuş demektir."),
    EnglishItem("🐟", "en_fish", "ANIMALS (HAYVANLAR)", "Yüzen Balık hayvanının İngilizcesi nedir?", "Fish", listOf("Cat", "Bird"), "'Fish' İngilizcede Balık demektir."),
    EnglishItem("🐰", "en_rabbit", "ANIMALS (HAYVANLAR)", "Uzun kulaklı Tavşan hayvanının İngilizcesi nedir?", "Rabbit", listOf("Dog", "Fish"), "'Rabbit' İngilizcede Tavşan demektir."),
    EnglishItem("👋", "en_hello", "GREETINGS (SELAMLAŞMA)", "'Merhaba! Nasılsın?' ifadesinin İngilizcesi nedir?", "Hello! How are you?", listOf("Goodbye! See you!", "Thank you very much!"), "'Hello! How are you?' Merhaba, nasılsın demektir."),
    EnglishItem("🌅", "en_good_morning", "GREETINGS (SELAMLAŞMA)", "Sabah uyanınca söylediğimiz 'Günaydın!' kelimesinin İngilizcesi nedir?", "Good morning!", listOf("Goodbye!", "Hello!"), "'Good morning!' Günaydın anlamına gelir."),
    EnglishItem("🙏", "en_thank_you", "GREETINGS (SELAMLAŞMA)", "Biri bize yardım ettiğinde söylediğimiz 'Çok teşekkür ederim!' ifadesi nedir?", "Thank you very much!", listOf("Good morning!", "Goodbye! See you!"), "'Thank you very much!' Çok teşekkür ederim demektir."),
    EnglishItem("🚪👋", "en_goodbye", "GREETINGS (SELAMLAŞMA)", "Ayrılırken söylediğimiz 'Hoşça kal! Görüşürüz!' ifadesi nedir?", "Goodbye! See you!", listOf("Good morning!", "Hello! How are you?"), "'Goodbye! See you!' Hoşça kal, görüşürüz demektir.")
)

private val CLASSROOM_OBJECTS_POOL = listOf(
    EnglishItem("📕", "en_book", "CLASSROOM (SINIF EŞYALARI)", "Kitap eşyasının İngilizcesi nedir?", "Book", listOf("Pencil", "Desk"), "'Book' İngilizcede Kitap anlamına gelir."),
    EnglishItem("✏️", "en_pencil", "CLASSROOM (SINIF EŞYALARI)", "Kurşun kalemin İngilizcesi nedir?", "Pencil", listOf("Eraser", "Ruler"), "'Pencil' İngilizcede Kurşun kalem anlamına gelir."),
    EnglishItem("🎒", "en_bag", "CLASSROOM (SINIF EŞYALARI)", "Okul çantasının İngilizcesi nedir?", "School bag", listOf("Book", "Scissors"), "'School bag' İngilizcede Okul çantası demektir."),
    EnglishItem("🧽", "en_eraser", "CLASSROOM (SINIF EŞYALARI)", "Hataları sildiğimiz Silginin İngilizcesi nedir?", "Eraser", listOf("Pencil", "Ruler"), "'Eraser' İngilizcede Silgi anlamına gelir."),
    EnglishItem("📏", "en_ruler", "CLASSROOM (SINIF EŞYALARI)", "Ölçü ve çizgi için kullandığımız Cetvelin İngilizcesi nedir?", "Ruler", listOf("Desk", "Book"), "'Ruler' İngilizcede Cetvel demektir."),
    EnglishItem("🪑", "en_desk", "CLASSROOM (SINIF EŞYALARI)", "Sınıfta oturduğumuz Sıra veya Masanın İngilizcesi nedir?", "Desk", listOf("School bag", "Eraser"), "'Desk' İngilizcede Sıra / Çalışma masası demektir."),
    EnglishItem("✂️", "en_scissors", "CLASSROOM (SINIF EŞYALARI)", "Kâğıt kestiğimiz Makasın İngilizcesi nedir?", "Scissors", listOf("Ruler", "Pencil"), "'Scissors' İngilizcede Makas anlamına gelir.")
)

private val BODY_PARTS_POOL = listOf(
    EnglishItem("🧑", "en_head", "MY BODY (VÜCUDUMUZ)", "Baş (Kafa) bölümünün İngilizcesi nedir?", "Head", listOf("Hands", "Nose"), "'Head' İngilizcede Baş anlamına gelir."),
    EnglishItem("👀", "en_eyes", "MY BODY (VÜCUDUMUZ)", "Görmemizi sağlayan Gözlerin İngilizcesi nedir?", "Eyes", listOf("Ears", "Mouth"), "'Eyes' İngilizcede Gözler demektir."),
    EnglishItem("👂", "en_ears", "MY BODY (VÜCUDUMUZ)", "Duymamızı sağlayan Kulakların İngilizcesi nedir?", "Ears", listOf("Eyes", "Head"), "'Ears' İngilizcede Kulaklar demektir."),
    EnglishItem("👃", "en_nose", "MY BODY (VÜCUDUMUZ)", "Koku aldığımız Burnun İngilizcesi nedir?", "Nose", listOf("Mouth", "Ears"), "'Nose' İngilizcede Burun demektir."),
    EnglishItem("👄", "en_mouth", "MY BODY (VÜCUDUMUZ)", "Konuştuğumuz ve yemek yediğimiz Ağzın İngilizcesi nedir?", "Mouth", listOf("Nose", "Hands"), "'Mouth' İngilizcede Ağız anlamına gelir."),
    EnglishItem("👐", "en_hands", "MY BODY (VÜCUDUMUZ)", "Tutma ve alkışlama yaptığımız Ellerin İngilizcesi nedir?", "Hands", listOf("Head", "Eyes"), "'Hands' İngilizcede Eller demektir.")
)

private val FRUITS_FOOD_POOL = listOf(
    EnglishItem("🍎", "en_apple", "FRUITS (MEYVELER)", "Kırmızı ve sağlıklı Elmanın İngilizcesi nedir?", "Apple", listOf("Banana", "Grapes"), "'Apple' İngilizcede Elma anlamına gelir."),
    EnglishItem("🍌", "en_banana", "FRUITS (MEYVELER)", "Sarı ve lezzetli Muzun İngilizcesi nedir?", "Banana", listOf("Apple", "Orange"), "'Banana' İngilizcede Muz demektir."),
    EnglishItem("🍊", "en_orange", "FRUITS (MEYVELER)", "C vitamini deposu Portakalın İngilizcesi nedir?", "Orange", listOf("Watermelon", "Milk"), "'Orange' İngilizcede Portakal demektir."),
    EnglishItem("🍇", "en_grapes", "FRUITS (MEYVELER)", "Salkım salkım Üzümün İngilizcesi nedir?", "Grapes", listOf("Banana", "Apple"), "'Grapes' İngilizcede Üzüm anlamına gelir."),
    EnglishItem("🍉", "en_watermelon", "FRUITS (MEYVELER)", "Yazın yediğimiz sulu Karpuzun İngilizcesi nedir?", "Watermelon", listOf("Orange", "Grapes"), "'Watermelon' İngilizcede Karpuz demektir."),
    EnglishItem("🥛", "en_milk", "DRINKS (İÇECEKLER)", "Kemiklerimizi güçlendiren Sütün İngilizcesi nedir?", "Milk", listOf("Apple", "Watermelon"), "'Milk' İngilizcede Süt demektir.")
)

private val FAMILY_FEELINGS_POOL = listOf(
    EnglishItem("👩", "en_mother", "MY FAMILY (AİLEMİZ)", "Bizi çok seven Annemizin İngilizcesi nedir?", "Mother", listOf("Father", "Sister"), "'Mother' İngilizcede Anne demektir."),
    EnglishItem("👨", "en_father", "MY FAMILY (AİLEMİZ)", "Babamızın İngilizce karşılığı nedir?", "Father", listOf("Mother", "Brother"), "'Father' İngilizcede Baba demektir."),
    EnglishItem("👧", "en_sister", "MY FAMILY (AİLEMİZ)", "Kız kardeş kelimesinin İngilizcesi nedir?", "Sister", listOf("Brother", "Mother"), "'Sister' İngilizcede Kız kardeş demektir."),
    EnglishItem("👦", "en_brother", "MY FAMILY (AİLEMİZ)", "Erkek kardeş kelimesinin İngilizcesi nedir?", "Brother", listOf("Sister", "Father"), "'Brother' İngilizcede Erkek kardeş demektir."),
    EnglishItem("😄", "en_happy", "FEELINGS (DUYGULAR)", "'Ben mutluyum!' cümlesinin İngilizcesi nedir?", "I am happy!", listOf("I am sad.", "Mother"), "'I am happy!' Ben mutluyum anlamına gelir."),
    EnglishItem("😢", "en_sad", "FEELINGS (DUYGULAR)", "'Ben üzgünüm.' cümlesinin İngilizcesi nedir?", "I am sad.", listOf("I am happy!", "Father"), "'I am sad.' Ben üzgünüm anlamına gelir.")
)

@Composable
fun EnglishColorsNumbersGameScreen(
    onAddStars: (Int) -> Unit,
    onPlaySound: (String) -> Unit,
    onBack: () -> Unit
) {
    EnglishQuizEngine(
        gameTitle = "Colors & Numbers (Renkler & Sayılar)",
        gameSubtitle = "2. Sınıf İngilizce Atölyesi • Sesli Telaffuz",
        bannerEmoji = "🎨🔢🇬🇧",
        bannerHeading = "Renkleri ve Sayıları İngilizce Öğren!",
        bannerDesc = "Ekrandaki rengin veya sayının İngilizce karşılığını seç, gerçek İngilizce telaffuzunu dinle ve yıldızları topla!",
        accentColor = Color(0xFF7C3AED),
        bannerBg = Color(0xFFF3E8FF),
        pool = COLORS_NUMBERS_POOL,
        onAddStars = onAddStars,
        onPlaySound = onPlaySound,
        onBack = onBack
    )
}

@Composable
fun EnglishAnimalsGreetingsGameScreen(
    onAddStars: (Int) -> Unit,
    onPlaySound: (String) -> Unit,
    onBack: () -> Unit
) {
    EnglishQuizEngine(
        gameTitle = "Animals & Greetings (Hayvanlar & Selamlaşma)",
        gameSubtitle = "2. Sınıf İngilizce Atölyesi • Sesli Telaffuz",
        bannerEmoji = "🐶👋🇬🇧",
        bannerHeading = "Sevimli Hayvanlar ve Selamlaşma!",
        bannerDesc = "Hayvanların İngilizce adlarını ve günlük selamlaşma cümlelerini öğren, yıldızları topla!",
        accentColor = Color(0xFFDB2777),
        bannerBg = Color(0xFFFCE7F3),
        pool = ANIMALS_GREETINGS_POOL,
        onAddStars = onAddStars,
        onPlaySound = onPlaySound,
        onBack = onBack
    )
}

@Composable
fun EnglishClassroomObjectsGameScreen(
    onAddStars: (Int) -> Unit,
    onPlaySound: (String) -> Unit,
    onBack: () -> Unit
) {
    EnglishQuizEngine(
        gameTitle = "Classroom Objects (Sınıf Eşyaları)",
        gameSubtitle = "2. Sınıf İngilizce • Ünite: In the Classroom",
        bannerEmoji = "🎒✏️📏🇬🇧",
        bannerHeading = "Sınıf Eşyalarını İngilizce Tanı!",
        bannerDesc = "Kitap, kalem, çanta, silgi ve cetvel gibi sınıf eşyalarının İngilizce karşılıklarını dinle ve seç!",
        accentColor = Color(0xFF0284C7),
        bannerBg = Color(0xFFE0F2FE),
        pool = CLASSROOM_OBJECTS_POOL,
        onAddStars = onAddStars,
        onPlaySound = onPlaySound,
        onBack = onBack
    )
}

@Composable
fun EnglishBodyPartsGameScreen(
    onAddStars: (Int) -> Unit,
    onPlaySound: (String) -> Unit,
    onBack: () -> Unit
) {
    EnglishQuizEngine(
        gameTitle = "My Body & Face (Vücudumuz)",
        gameSubtitle = "2. Sınıf İngilizce • Ünite: Body Parts",
        bannerEmoji = "🧑👀👂👐🇬🇧",
        bannerHeading = "Vücudumuzun Bölümlerini Öğren!",
        bannerDesc = "Head, Eyes, Ears, Nose, Mouth ve Hands kelimelerini doğru seçerek sesli telaffuzunu dinle!",
        accentColor = Color(0xFF0D9488),
        bannerBg = Color(0xFFCCFBF1),
        pool = BODY_PARTS_POOL,
        onAddStars = onAddStars,
        onPlaySound = onPlaySound,
        onBack = onBack
    )
}

@Composable
fun EnglishFruitsFoodGameScreen(
    onAddStars: (Int) -> Unit,
    onPlaySound: (String) -> Unit,
    onBack: () -> Unit
) {
    EnglishQuizEngine(
        gameTitle = "Yummy Fruits & Food (Meyveler)",
        gameSubtitle = "2. Sınıf İngilizce • Ünite: Fruits & Drinks",
        bannerEmoji = "🍎🍌🍇🍉🇬🇧",
        bannerHeading = "Lezzetli Meyveler ve Süt!",
        bannerDesc = "Elma, muz, portakal, üzüm, karpuz ve sütün İngilizce adlarını sesli dinleyerek keşfet!",
        accentColor = Color(0xFFEA580C),
        bannerBg = Color(0xFFFFEDD5),
        pool = FRUITS_FOOD_POOL,
        onAddStars = onAddStars,
        onPlaySound = onPlaySound,
        onBack = onBack
    )
}

@Composable
fun EnglishFamilyFeelingsGameScreen(
    onAddStars: (Int) -> Unit,
    onPlaySound: (String) -> Unit,
    onBack: () -> Unit
) {
    EnglishQuizEngine(
        gameTitle = "My Family & Feelings (Ailem & Duygular)",
        gameSubtitle = "2. Sınıf İngilizce • Ünite: Family & Emotions",
        bannerEmoji = "👨‍👩‍👧‍👦😄😢🇬🇧",
        bannerHeading = "Ailemiz ve Duygularımız!",
        bannerDesc = "Mother, Father, Sister, Brother ile I am happy / sad ifadelerini öğren ve yıldızları kap!",
        accentColor = Color(0xFF9333EA),
        bannerBg = Color(0xFFF3E8FF),
        pool = FAMILY_FEELINGS_POOL,
        onAddStars = onAddStars,
        onPlaySound = onPlaySound,
        onBack = onBack
    )
}

@Composable
private fun EnglishQuizEngine(
    gameTitle: String,
    gameSubtitle: String,
    bannerEmoji: String,
    bannerHeading: String,
    bannerDesc: String,
    accentColor: Color,
    bannerBg: Color,
    pool: List<EnglishItem>,
    onAddStars: (Int) -> Unit,
    onPlaySound: (String) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val appearance = LocalAppAppearance.current
    val btnStyle = AppAppearanceState.getActiveButtonOption(appearance.selectedButtonStyle)
    val buttonShape = RoundedCornerShape(btnStyle.cornerRadius.coerceIn(14.dp, 26.dp))

    var isStarted by remember { mutableStateOf(false) }
    var questions by remember { mutableStateOf<List<EnglishItem>>(emptyList()) }
    var currentIndex by remember { mutableIntStateOf(0) }
    var currentOptions by remember { mutableStateOf<List<String>>(emptyList()) }
    var pickedOption by remember { mutableStateOf<String?>(null) }
    var streak by remember { mutableIntStateOf(0) }
    var sessionStars by remember { mutableIntStateOf(0) }
    var correctCount by remember { mutableIntStateOf(0) }
    var isFinished by remember { mutableStateOf(false) }
    var showFeedback by remember { mutableStateOf(false) }
    var lastOk by remember { mutableStateOf(false) }
    var lastStars by remember { mutableIntStateOf(0) }

    DisposableEffect(Unit) {
        onDispose {
            VoiceAudioManager.stopAll()
        }
    }

    BackHandler {
        if (showFeedback) {
            showFeedback = false
        } else if (isStarted && !isFinished) {
            VoiceAudioManager.stopAll()
            isStarted = false
        } else {
            VoiceAudioManager.stopAll()
            onBack()
        }
    }

    fun startGame() {
        onPlaySound("pop")
        val q = pool.shuffled().take(9)
        questions = q
        currentIndex = 0
        currentOptions = if (q.isNotEmpty()) {
            (q[0].distractors + q[0].englishAnswer).shuffled()
        } else {
            emptyList()
        }
        pickedOption = null
        streak = 0
        sessionStars = 0
        correctCount = 0
        isFinished = false
        showFeedback = false
        isStarted = true
    }

    if (!isStarted) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = {
                        VoiceAudioManager.stopAll()
                        onBack()
                    },
                    modifier = Modifier
                        .size(52.dp)
                        .background(Color.White, RoundedCornerShape(16.dp))
                        .testTag("eng_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Geri",
                        tint = Color(0xFF0F172A)
                    )
                }
                Spacer(Modifier.width(12.dp))
                val isDarkTheme = LocalAppDesignPalette.current.isDarkTheme
                Column {
                    Text(
                        text = gameTitle,
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Black,
                        color = if (isDarkTheme) Color.White else Color(0xFF1E293B)
                    )
                    Text(
                        text = gameSubtitle,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isDarkTheme) Color(0xFFCBD5E1) else Color(0xFF64748B)
                    )
                }
            }

            Card(
                shape = RoundedCornerShape(26.dp),
                colors = CardDefaults.cardColors(containerColor = bannerBg),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(2.5.dp, accentColor.copy(alpha = 0.45f), RoundedCornerShape(26.dp))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(bannerEmoji, fontSize = 42.sp)
                    Text(
                        text = bannerHeading,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Black,
                        color = accentColor,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = bannerDesc,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF334155),
                        textAlign = TextAlign.Center
                    )
                }
            }

            Button(
                onClick = { startGame() },
                colors = ButtonDefaults.buttonColors(containerColor = accentColor),
                shape = buttonShape,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 68.dp)
                    .testTag("eng_start_button")
            ) {
                Text(
                    text = "🇬🇧 Start Game (Oyuna Başla)",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Black,
                    color = Color.White
                )
            }
        }
        return
    }

    if (isFinished) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Card(
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(2.5.dp, accentColor, RoundedCornerShape(28.dp))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("🇬🇧🏆", fontSize = 52.sp)
                    Text(
                        text = "Great Job! Harikasın!",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Black,
                        color = Color(0xFF0F172A),
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "${questions.size} İngilizce sorudan $correctCount tanesini doğru bildin!",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF334155),
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "+$sessionStars ⭐",
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Black,
                        color = Color(0xFFD97706)
                    )
                    Button(
                        onClick = { startGame() },
                        colors = ButtonDefaults.buttonColors(containerColor = accentColor),
                        shape = buttonShape,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 56.dp)
                            .testTag("eng_replay_button")
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = null, tint = Color.White)
                        Spacer(Modifier.width(8.dp))
                        Text("Play Again (Tekrar)", fontWeight = FontWeight.Black, color = Color.White)
                    }
                    OutlinedButton(
                        onClick = {
                            VoiceAudioManager.stopAll()
                            onBack()
                        },
                        shape = buttonShape,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 50.dp)
                            .testTag("eng_finish_back_button")
                    ) {
                        Text("Derslere Dön", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
        return
    }

    val item = questions[currentIndex]

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White, RoundedCornerShape(18.dp))
                .padding(horizontal = 8.dp, vertical = 6.dp)
        ) {
            IconButton(
                onClick = {
                    VoiceAudioManager.stopAll()
                    isStarted = false
                },
                modifier = Modifier.testTag("eng_play_back_button")
            ) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Geri", tint = Color(0xFF0F172A))
            }
            Text(
                text = "Question ${currentIndex + 1} / ${questions.size}  •  ⭐ $sessionStars",
                fontWeight = FontWeight.Black,
                fontSize = 14.sp,
                color = Color(0xFF0F172A),
                modifier = Modifier.weight(1f)
            )
            IconButton(
                onClick = {
                    VoiceAudioManager.playEnglishWord(context, item.rawKey, item.englishAnswer)
                },
                modifier = Modifier.testTag("eng_speak_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                    contentDescription = "İngilizce Telaffuzu Dinle",
                    tint = accentColor
                )
            }
        }

        LinearProgressIndicator(
            progress = { (currentIndex + 1).toFloat() / questions.size.toFloat() },
            color = accentColor,
            trackColor = Color.White.copy(alpha = 0.7f),
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(8.dp))
        )

        Card(
            shape = RoundedCornerShape(26.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            modifier = Modifier
                .fillMaxWidth()
                .border(3.dp, accentColor, RoundedCornerShape(26.dp))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = item.badge,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Black,
                    color = accentColor
                )
                Text(item.emoji, fontSize = 56.sp)
                Text(
                    text = item.promptTr,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Black,
                    color = Color(0xFF0F172A),
                    textAlign = TextAlign.Center
                )
            }
        }

        currentOptions.forEachIndexed { optIdx, opt ->
            val isPicked = pickedOption == opt
            val isRight = opt == item.englishAnswer
            val bg by animateColorAsState(
                targetValue = when {
                    isPicked && isRight -> Color(0xFF10B981)
                    isPicked && !isRight -> Color(0xFFF43F5E)
                    else -> accentColor
                },
                label = "enOpt_$optIdx"
            )
            Button(
                onClick = {
                    if (pickedOption != null || showFeedback) return@Button
                    pickedOption = opt
                    VoiceAudioManager.playEnglishWord(context, item.rawKey, item.englishAnswer)
                    if (isRight) {
                        val nextS = streak + 1
                        val earned = if (nextS >= 3) 6 else 3
                        streak = nextS
                        sessionStars += earned
                        correctCount += 1
                        lastOk = true
                        lastStars = earned
                        onPlaySound("correct")
                        onAddStars(earned)
                    } else {
                        streak = 0
                        lastOk = false
                        lastStars = 0
                        onPlaySound("wrong")
                    }
                    scope.launch {
                        delay(650)
                        showFeedback = true
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = bg),
                shape = buttonShape,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 64.dp)
                    .testTag("eng_option_$optIdx")
            ) {
                Text(
                    text = "🔊 $opt",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Black,
                    color = Color.White,
                    textAlign = TextAlign.Center
                )
            }
        }
    }

    if (showFeedback) {
        FeedbackModal(
            isOpen = true,
            isCorrect = lastOk,
            wrongWord = pickedOption ?: "",
            correctWord = item.englishAnswer,
            tip = item.tipTr,
            earnedStars = lastStars,
            wrongLabel = "SEÇİMİN",
            correctLabel = "DOĞRU İNGİLİZCE",
            onContinue = {
                showFeedback = false
                if (currentIndex + 1 >= questions.size) {
                    isFinished = true
                    onPlaySound("win")
                    VoiceAudioManager.playHumanVoice(
                        context,
                        "voice_win_game",
                        "Great job! Harikasın, İngilizce oyununu başarıyla tamamladın!"
                    )
                } else {
                    currentIndex += 1
                    pickedOption = null
                    currentOptions = (questions[currentIndex].distractors + questions[currentIndex].englishAnswer).shuffled()
                }
            }
        )
    }
}

private data class SpellingWord(
    val emoji: String,
    val rawKey: String,
    val meaningTr: String,
    val maskedWord: String,
    val fullWord: String,
    val missingLetter: String,
    val distractors: List<String>,
    val tipTr: String
)

private val SPELLING_WORDS_POOL = listOf(
    SpellingWord("🍎", "en_apple", "Elma", "A _ P L E", "APPLE", "P", listOf("B", "M"), "Elma İngilizcede A-P-P-L-E (Apple) şeklinde yazılır."),
    SpellingWord("🐱", "en_cat", "Kedi", "C _ T", "CAT", "A", listOf("O", "U"), "Kedi İngilizcede C-A-T (Cat) şeklinde yazılır."),
    SpellingWord("🐶", "en_dog", "Köpek", "D _ G", "DOG", "O", listOf("A", "E"), "Köpek İngilizcede D-O-G (Dog) şeklinde yazılır."),
    SpellingWord("📕", "en_book", "Kitap", "B _ O K", "BOOK", "O", listOf("A", "U"), "Kitap İngilizcede B-O-O-K (Book) şeklinde yazılır."),
    SpellingWord("☀️", "en_sun", "Güneş", "S _ N", "SUN", "U", listOf("A", "I"), "Güneş İngilizcede S-U-N (Sun) şeklinde yazılır."),
    SpellingWord("⭐", "en_star", "Yıldız", "S T _ R", "STAR", "A", listOf("O", "E"), "Yıldız İngilizcede S-T-A-R (Star) şeklinde yazılır."),
    SpellingWord("🌳", "en_tree", "Ağaç", "T R _ E", "TREE", "E", listOf("A", "O"), "Ağaç İngilizcede T-R-E-E (Tree) şeklinde yazılır."),
    SpellingWord("🚌", "en_bus", "Otobüs", "B _ S", "BUS", "U", listOf("O", "A"), "Otobüs İngilizcede B-U-S (Bus) şeklinde yazılır."),
    SpellingWord("🐟", "en_fish", "Balık", "F _ S H", "FISH", "I", listOf("E", "A"), "Balık İngilizcede F-I-S-H (Fish) şeklinde yazılır."),
    SpellingWord("🥛", "en_milk", "Süt", "M _ L K", "MILK", "I", listOf("A", "U"), "Süt İngilizcede M-I-L-K (Milk) şeklinde yazılır.")
)

@Composable
fun EnglishWordBuilderGameScreen(
    onAddStars: (Int) -> Unit,
    onPlaySound: (String) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val appearance = LocalAppAppearance.current
    val btnStyle = AppAppearanceState.getActiveButtonOption(appearance.selectedButtonStyle)
    val buttonShape = RoundedCornerShape(btnStyle.cornerRadius.coerceIn(14.dp, 26.dp))

    var isStarted by remember { mutableStateOf(false) }
    var questions by remember { mutableStateOf<List<SpellingWord>>(emptyList()) }
    var currentIndex by remember { mutableIntStateOf(0) }
    var letterOptions by remember { mutableStateOf<List<String>>(emptyList()) }
    var pickedLetter by remember { mutableStateOf<String?>(null) }
    var streak by remember { mutableIntStateOf(0) }
    var sessionStars by remember { mutableIntStateOf(0) }
    var correctCount by remember { mutableIntStateOf(0) }
    var isFinished by remember { mutableStateOf(false) }
    var showFeedback by remember { mutableStateOf(false) }
    var lastOk by remember { mutableStateOf(false) }
    var lastStars by remember { mutableIntStateOf(0) }

    DisposableEffect(Unit) {
        onDispose {
            VoiceAudioManager.stopAll()
        }
    }

    BackHandler {
        if (showFeedback) {
            showFeedback = false
        } else if (isStarted && !isFinished) {
            VoiceAudioManager.stopAll()
            isStarted = false
        } else {
            VoiceAudioManager.stopAll()
            onBack()
        }
    }

    fun startGame() {
        onPlaySound("pop")
        val q = SPELLING_WORDS_POOL.shuffled()
        questions = q
        currentIndex = 0
        letterOptions = if (q.isNotEmpty()) {
            (q[0].distractors + q[0].missingLetter).shuffled()
        } else {
            emptyList()
        }
        pickedLetter = null
        streak = 0
        sessionStars = 0
        correctCount = 0
        isFinished = false
        showFeedback = false
        isStarted = true
    }

    if (!isStarted) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = {
                        VoiceAudioManager.stopAll()
                        onBack()
                    },
                    modifier = Modifier
                        .size(52.dp)
                        .background(Color.White, RoundedCornerShape(16.dp))
                        .testTag("eng_builder_back_button")
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Geri", tint = Color(0xFF0F172A))
                }
                Spacer(Modifier.width(12.dp))
                val isDarkTheme = LocalAppDesignPalette.current.isDarkTheme
                Column {
                    Text(
                        text = "English Word Builder (Harf Ustası)",
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Black,
                        color = if (isDarkTheme) Color.White else Color(0xFF1E293B)
                    )
                    Text(
                        text = "2. Sınıf İngilizce • Eksik Harfi Tamamla",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isDarkTheme) Color(0xFFCBD5E1) else Color(0xFF64748B)
                    )
                }
            }

            Card(
                shape = RoundedCornerShape(26.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFEDE9FE)),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(2.5.dp, Color(0xFFA78BFA), RoundedCornerShape(26.dp))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("🔤🐝🇬🇧", fontSize = 42.sp)
                    Text(
                        text = "İngilizce Kelimelerin Eksik Harfini Bul!",
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Black,
                        color = Color(0xFF5B21B6),
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "Resme ve Türkçe anlamına bakarak İngilizce kelimedeki eksik harfi seç, doğru okunuşunu dinle ve yıldızları topla!",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF334155),
                        textAlign = TextAlign.Center
                    )
                }
            }

            Button(
                onClick = { startGame() },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6D28D9)),
                shape = buttonShape,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 68.dp)
                    .testTag("eng_builder_start_button")
            ) {
                Text(
                    text = "🔤 Start Spelling (10 Kelime)",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Black,
                    color = Color.White
                )
            }
        }
        return
    }

    if (isFinished) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Card(
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(2.5.dp, Color(0xFF7C3AED), RoundedCornerShape(28.dp))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("🐝🏆", fontSize = 52.sp)
                    Text(
                        text = "Spelling Champion!",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Black,
                        color = Color(0xFF0F172A),
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "${questions.size} İngilizce kelimeden $correctCount tanesini hatasız tamamladın!",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF334155),
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "+$sessionStars ⭐",
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Black,
                        color = Color(0xFFD97706)
                    )
                    Button(
                        onClick = { startGame() },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6D28D9)),
                        shape = buttonShape,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 56.dp)
                            .testTag("eng_builder_replay_button")
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = null, tint = Color.White)
                        Spacer(Modifier.width(8.dp))
                        Text("Play Again (Tekrar)", fontWeight = FontWeight.Black, color = Color.White)
                    }
                    OutlinedButton(
                        onClick = {
                            VoiceAudioManager.stopAll()
                            onBack()
                        },
                        shape = buttonShape,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 50.dp)
                            .testTag("eng_builder_finish_back_button")
                    ) {
                        Text("Derslere Dön", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
        return
    }

    val item = questions[currentIndex]

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White, RoundedCornerShape(18.dp))
                .padding(horizontal = 8.dp, vertical = 6.dp)
        ) {
            IconButton(
                onClick = {
                    VoiceAudioManager.stopAll()
                    isStarted = false
                },
                modifier = Modifier.testTag("eng_builder_play_back_button")
            ) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Geri", tint = Color(0xFF0F172A))
            }
            Text(
                text = "Word ${currentIndex + 1} / ${questions.size}  •  ⭐ $sessionStars",
                fontWeight = FontWeight.Black,
                fontSize = 14.sp,
                color = Color(0xFF0F172A),
                modifier = Modifier.weight(1f)
            )
            IconButton(
                onClick = {
                    VoiceAudioManager.playEnglishWord(context, item.rawKey, item.fullWord)
                },
                modifier = Modifier.testTag("eng_builder_speak_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                    contentDescription = "İngilizce Kelimeyi Dinle",
                    tint = Color(0xFF6D28D9)
                )
            }
        }

        LinearProgressIndicator(
            progress = { (currentIndex + 1).toFloat() / questions.size.toFloat() },
            color = Color(0xFF6D28D9),
            trackColor = Color.White.copy(alpha = 0.7f),
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(8.dp))
        )

        Card(
            shape = RoundedCornerShape(26.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            modifier = Modifier
                .fillMaxWidth()
                .border(3.dp, Color(0xFF7C3AED), RoundedCornerShape(26.dp))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "TÜRKÇESİ: ${item.meaningTr.uppercase()}",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Black,
                    color = Color(0xFF6D28D9)
                )
                Text(item.emoji, fontSize = 58.sp)
                Text(
                    text = if (pickedLetter == item.missingLetter) item.fullWord else item.maskedWord,
                    fontSize = 34.sp,
                    fontWeight = FontWeight.Black,
                    color = Color(0xFF0F172A),
                    letterSpacing = 4.sp
                )
            }
        }

        letterOptions.forEachIndexed { optIdx, letter ->
            val isPicked = pickedLetter == letter
            val isRight = letter == item.missingLetter
            val bg by animateColorAsState(
                targetValue = when {
                    isPicked && isRight -> Color(0xFF10B981)
                    isPicked && !isRight -> Color(0xFFF43F5E)
                    else -> Color(0xFF6D28D9)
                },
                label = "ltrOpt_$optIdx"
            )
            Button(
                onClick = {
                    if (pickedLetter != null || showFeedback) return@Button
                    pickedLetter = letter
                    VoiceAudioManager.playEnglishWord(context, item.rawKey, item.fullWord)
                    if (isRight) {
                        val nextS = streak + 1
                        val earned = if (nextS >= 3) 6 else 3
                        streak = nextS
                        sessionStars += earned
                        correctCount += 1
                        lastOk = true
                        lastStars = earned
                        onPlaySound("correct")
                        onAddStars(earned)
                    } else {
                        streak = 0
                        lastOk = false
                        lastStars = 0
                        onPlaySound("wrong")
                    }
                    scope.launch {
                        delay(650)
                        showFeedback = true
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = bg),
                shape = buttonShape,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 64.dp)
                    .testTag("eng_builder_option_$optIdx")
            ) {
                Text(
                    text = "🔤  $letter",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Black,
                    color = Color.White
                )
            }
        }
    }

    if (showFeedback) {
        FeedbackModal(
            isOpen = true,
            isCorrect = lastOk,
            wrongWord = pickedLetter ?: "",
            correctWord = "${item.fullWord} (${item.meaningTr})",
            tip = item.tipTr,
            earnedStars = lastStars,
            wrongLabel = "SEÇTİĞİN HARF",
            correctLabel = "DOĞRU KELİME",
            onContinue = {
                showFeedback = false
                if (currentIndex + 1 >= questions.size) {
                    isFinished = true
                    onPlaySound("win")
                    VoiceAudioManager.playHumanVoice(
                        context,
                        "voice_win_game",
                        "Great job! Harikasın, tüm kelimeleri doğru tamamladın!"
                    )
                } else {
                    currentIndex += 1
                    pickedLetter = null
                    letterOptions = (questions[currentIndex].distractors + questions[currentIndex].missingLetter).shuffled()
                }
            }
        )
    }
}

