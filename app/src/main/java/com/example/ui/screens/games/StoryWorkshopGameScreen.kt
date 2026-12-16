package com.example.ui.screens.games

import android.speech.tts.TextToSpeech
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.FeedbackModal
import java.util.Locale
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private data class StoryStep(
    val wordId: Int,
    val beforeText: String,
    val correctWord: String,
    val wrongWord: String,
    val afterText: String,
    val tip: String
)

private data class MiniStory(
    val id: Int,
    val title: String,
    val icon: String,
    val themeColor: Color,
    val steps: List<StoryStep>
)

private val STORIES = listOf(
    MiniStory(
        id = 1,
        title = "Çiftlikte Neşeli Sabah",
        icon = "🐓",
        themeColor = Color(0xFF10B981),
        steps = listOf(
            StoryStep(1, "Sabah güneş doğunca kümesin önündeki kırmızı ", "horoz", "horuz", " yüksek sesle öttü.", "İkinci hecede 'o' harfi vardır."),
            StoryStep(2, "Kahvaltı masasında oturan dedem gözlüğünü takıp ", "gazete", "gaste", " okumaya başladı.", "Aradaki 'ze' hecesini yutmamalıyız."),
            StoryStep(13, "Annem ise neşeyle ", "mutfak", "mutvak", " tezgâhında taze sebzeleri hazırlıyordu.", "'v' değil 'f' harfi ile yazılır."),
            StoryStep(3, "Çorbanın içine lezzet vermesi için doğranmış ", "soğan", "sovan", " ekledi.", "'v' değil, yumuşak 'ğ' ile yazılır."),
            StoryStep(31, "Güzel kokuları duyan ", "herkes", "herkez", " koşarak kahvaltı masasına toplandı.", "Sonu 'z' değil 's' harfi ile biter.")
        )
    ),
    MiniStory(
        id = 2,
        title = "Parktaki Büyük Yarış",
        icon = "🚲",
        themeColor = Color(0xFF0EA5E9),
        steps = listOf(
            StoryStep(4, "Hafta sonu güneş açınca yeni aldığım mavi ", "bisiklet", "pisiklet", " ile sokağa çıktım.", "'p' değil, 'b' harfi ile başlar."),
            StoryStep(15, "Yolun karşısına geçerken ", "trafik", "tirafik", " kurallarına çok dikkat ettim.", "'t' ve 'r' arasında 'i' yoktur."),
            StoryStep(6, "Parka varınca arkadaşlarımla birlikte eğlenceli ", "spor", "sipor", " hareketleri yaptık.", "'s' ve 'p' arasında 'i' harfi yoktur."),
            StoryStep(27, "Biraz dinlendikten ", "sonra", "sorna", " bisiklet yarışı düzenledik.", "Önce 'n', sonra 'r' harfi gelir."),
            StoryStep(34, "Yarışın sonunda kazananlara küçük bir ", "sürpriz", "süpriz", " madalya verildi.", "İlk hecede 'r' harfi unutulmamalıdır.")
        )
    ),
    MiniStory(
        id = 3,
        title = "Masal Şatosundaki Şölen",
        icon = "👑",
        themeColor = Color(0xFF8B5CF6),
        steps = listOf(
            StoryStep(9, "Uzak ülkelerin birinde çok iyi kalpli bir ", "kral", "kiral", " yaşarmış.", "'k' ve 'r' arasında 'i' harfi yoktur."),
            StoryStep(10, "Şatonun bahçesinde mis kokulu ", "pembe", "penbe", " güller açarmış.", "'b' harfinden önce 'n' değil 'm' gelir."),
            StoryStep(38, "Sarayın aşçısı bayram için bol sütlü ", "çikolata", "cukulata", " hazırlamış.", "'ç' ile başlar ve 'o' harfi vardır."),
            StoryStep(36, "İyi kalpli hükümdar bu tatlıları sarayda ", "yalnız", "yanlız", " başına yemek istememiş.", "Yalın kelimesinden gelir, önce 'l' sonra 'n' gelir."),
            StoryStep(42, "Bütün şehirdeki her ", "aile", "ayle", " sarayın bahçesindeki şölene davet edilmiş.", "'y' değil 'i' harfi ile yazılır.")
        )
    ),
    MiniStory(
        id = 4,
        title = "Okulda Bilim Günü",
        icon = "🦉",
        themeColor = Color(0xFFF59E0B),
        steps = listOf(
            StoryStep(11, "Sabah sınıfa giren ", "öğretmen", "öretmen", " tahtaya renkli şekiller çizdi.", "'ö' harfinden sonra 'ğ' vardır."),
            StoryStep(14, "Bugün ilk dersimiz olan ", "matematik", "matamatik", " saatinde bulmaca çözdük.", "İkinci hecede 'a' değil 'e' vardır."),
            StoryStep(7, "Arkadaşım soruyu aceleyle okuyunca önce ", "yanlış", "yalnış", " cevabı işaretledi.", "Yanılmaktan gelir, önce 'n' sonra 'l' gelir."),
            StoryStep(19, "İpucunu görünce hatasını düzeltti ve bu başarısını herkes çok ", "beğenmek", "beyenmek", " zorunda kaldı.", "'y' değil 'ğ' harfi ile yazılır."),
            StoryStep(17, "Okul çıkışında hep birlikte oyuncak ", "tren", "tiren", " maketini inceledik.", "'t' ve 'r' arasında 'i' yoktur.")
        )
    ),
    MiniStory(
        id = 5,
        title = "Küçük Kâşifin Gezisi",
        icon = "🧭",
        themeColor = Color(0xFFEC4899),
        steps = listOf(
            StoryStep(25, "Orman gezisine çıkmadan önce yanımıza harita ve ", "kılavuz", "klavuz", " aldık.", "'k' ve 'l' arasında 'ı' harfi vardır."),
            StoryStep(28, "Rehber amcamız yakasına şık bir ", "kravat", "kıravat", " takmıştı.", "'k' ve 'r' arasında 'ı' yoktur."),
            StoryStep(45, "Gezi otobüsünün usta ", "şoför", "şöför", " amcası bizi güvenle dağ yolundan geçirdi.", "İlk hecesi 'şö' değil 'şo'dur."),
            StoryStep(49, "Bütün sınıf için bu uzun ", "seyahat", "seyhat", " unutulmaz bir anı oldu.", "'y' değil 'l' harfi... 'y' harfinden sonra 'a' vardır."),
            StoryStep(50, "Müzede gördüğümüz çok eski ve ", "orijinal", "orjinal", " eşyalar hepimizi şaşırttı.", "'r' ve 'j' arasında 'i' harfi vardır.")
        )
    )
)

@Composable
fun StoryWorkshopGameScreen(
    onRecordResult: (Int, Boolean, Int) -> Unit,
    onPlaySound: (String) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var tts by remember { mutableStateOf<TextToSpeech?>(null) }
    var ttsReady by remember { mutableStateOf(false) }

    DisposableEffect(context) {
        var engine: TextToSpeech? = null
        try {
            engine = TextToSpeech(context) { st ->
                if (st == TextToSpeech.SUCCESS) {
                    val res = engine?.setLanguage(Locale("tr", "TR"))
                    if (res == TextToSpeech.LANG_MISSING_DATA || res == TextToSpeech.LANG_NOT_SUPPORTED) {
                        engine?.setLanguage(Locale.getDefault())
                    }
                    engine?.setSpeechRate(0.85f)
                    ttsReady = true
                }
            }
            tts = engine
        } catch (_: Exception) { ttsReady = false }
        onDispose { try { engine?.stop(); engine?.shutdown() } catch (_: Exception) {} }
    }

    fun speakText(text: String) {
        try {
            if (ttsReady && tts != null) tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "story_${text.hashCode()}")
            else onPlaySound("pop")
        } catch (_: Exception) { onPlaySound("pop") }
    }

    var selectedStory by remember { mutableStateOf<MiniStory?>(null) }
    var stepIndex by remember { mutableIntStateOf(0) }
    var options by remember { mutableStateOf<List<Pair<String, Boolean>>>(emptyList()) }
    var picked by remember { mutableStateOf<String?>(null) }
    var filledOk by remember { mutableStateOf(false) }
    var earnedStars by remember { mutableIntStateOf(0) }
    var isCompleted by remember { mutableStateOf(false) }
    var showFeedback by remember { mutableStateOf(false) }
    var lastOk by remember { mutableStateOf(false) }
    var lastStars by remember { mutableIntStateOf(0) }

    fun loadStep(story: MiniStory, idx: Int) {
        val st = story.steps[idx]
        options = listOf(st.correctWord to true, st.wrongWord to false).shuffled()
        picked = null
        filledOk = false
    }

    fun startStory(story: MiniStory) {
        onPlaySound("pop")
        selectedStory = story
        stepIndex = 0
        earnedStars = 0
        isCompleted = false
        showFeedback = false
        loadStep(story, 0)
    }

    if (selectedStory == null) {
        Column(
            modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack, modifier = Modifier.size(52.dp).background(Color.White, RoundedCornerShape(16.dp))) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, "Geri")
                }
                Spacer(Modifier.width(12.dp))
                Column {
                    Text("Sesli Masal Atölyesi", fontSize = 23.sp, fontWeight = FontWeight.Black, color = Color(0xFF1E293B))
                    Text("Masalı doğru kelimelerle tamamla ve dinle!", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color(0xFF64748B))
                }
            }

            Card(shape = RoundedCornerShape(24.dp), colors = CardDefaults.cardColors(containerColor = Color(0xFFFEF3C7))) {
                Column(Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("📖🎧🦉", fontSize = 38.sp)
                    Text("Anlamlı kısa masallardaki boşlukları doldur, sonunda tüm masalı sesli dinle!", fontSize = 14.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, color = Color(0xFF78350F))
                }
            }
            STORIES.forEach { st ->
                Button(
                    onClick = { startStory(st) },
                    colors = ButtonDefaults.buttonColors(containerColor = st.themeColor),
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier.fillMaxWidth().height(68.dp)
                ) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("${st.icon}  ${st.title}", fontSize = 18.sp, fontWeight = FontWeight.Black, color = Color.White)
                        Icon(Icons.Default.MenuBook, null, tint = Color.White)
                    }
                }
            }
        }
        return
    }

    val story = selectedStory!!

    if (isCompleted) {
        val fullStoryText = story.steps.joinToString(" ") { "${it.beforeText}${it.correctWord}${it.afterText}" }
        LaunchedEffect(Unit) { speakText(fullStoryText) }
        Column(
            modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Card(
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                modifier = Modifier.fillMaxWidth().border(3.dp, story.themeColor, RoundedCornerShape(28.dp))
            ) {
                Column(Modifier.padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("${story.icon}🎉", fontSize = 46.sp)
                    Text("Masal Tamamlandı!", fontSize = 24.sp, fontWeight = FontWeight.Black, color = Color(0xFF1E293B))
                    Text("+$earnedStars ⭐ Yıldız Kazandın", fontSize = 18.sp, fontWeight = FontWeight.Black, color = Color(0xFFD97706))
                    Box(
                        modifier = Modifier.fillMaxWidth().background(Color(0xFFF8FAFC), RoundedCornerShape(18.dp))
                            .border(1.5.dp, Color(0xFFE2E8F0), RoundedCornerShape(18.dp)).padding(14.dp)
                    ) {
                        Text(fullStoryText, fontSize = 16.sp, lineHeight = 25.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1E293B))
                    }
                    Button(
                        onClick = { speakText(fullStoryText) },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0EA5E9)),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth().height(56.dp)
                    ) {
                        Icon(Icons.AutoMirrored.Filled.VolumeUp, null, tint = Color.White)
                        Spacer(Modifier.width(8.dp))
                        Text("Tüm Masalı Sesli Dinle", fontSize = 17.sp, fontWeight = FontWeight.Black, color = Color.White)
                    }
                    OutlinedButton(onClick = { selectedStory = null }, modifier = Modifier.fillMaxWidth().height(50.dp)) {
                        Text("Başka Masal Seç", fontWeight = FontWeight.Black)
                    }
                }
            }
        }
        return
    }

    val step = story.steps[stepIndex]

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth().background(Color.White, RoundedCornerShape(18.dp)).padding(10.dp)) {
            IconButton(onClick = { selectedStory = null }) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Geri") }
            Text("${story.title} (${stepIndex + 1}/${story.steps.size}) • ⭐ $earnedStars", fontWeight = FontWeight.Black, fontSize = 13.sp)
        }
        Card(
            shape = RoundedCornerShape(26.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            modifier = Modifier.fillMaxWidth().border(3.dp, story.themeColor, RoundedCornerShape(26.dp))
        ) {
            Column(Modifier.padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("${story.icon} CÜMLEDEKİ BOŞLUĞU DOĞRU YAZILIŞLA TAMAMLA", fontSize = 12.sp, fontWeight = FontWeight.Black, color = story.themeColor)
                Text(
                    text = buildAnnotatedString {
                        append(step.beforeText)
                        withStyle(
                            SpanStyle(
                                color = if (filledOk) Color(0xFF059669) else Color(0xFFB45309),
                                background = if (filledOk) Color(0xFFD1FAE5) else Color(0xFFFEF08A),
                                fontWeight = FontWeight.Black
                            )
                        ) {
                            append(if (filledOk) step.correctWord else "  [  ?  ]  ")
                        }
                        append(step.afterText)
                    },
                    fontSize = 21.sp,
                    lineHeight = 32.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFF1E293B),
                    textAlign = TextAlign.Center
                )
            }
        }
        options.forEach { (optText, isRight) ->
            val isPicked = picked == optText
            Button(
                onClick = {
                    if (picked != null || showFeedback) return@Button
                    picked = optText
                    if (isRight) {
                        filledOk = true
                        earnedStars += 2
                        lastOk = true
                        lastStars = 2
                        onPlaySound("correct")
                        onRecordResult(step.wordId, true, 2)
                        speakText("${step.beforeText}${step.correctWord}${step.afterText}")
                        scope.launch { delay(1400); showFeedback = true }
                    } else {
                        lastOk = false
                        lastStars = 0
                        onPlaySound("wrong")
                        onRecordResult(step.wordId, false, 0)
                        scope.launch { delay(550); showFeedback = true }
                    }
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = when {
                        isPicked && isRight -> Color(0xFF10B981)
                        isPicked && !isRight -> Color(0xFFF43F5E)
                        else -> story.themeColor
                    }
                ),
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth().height(70.dp)
            ) {
                Text(optText, fontSize = 25.sp, fontWeight = FontWeight.Black, color = Color.White)
            }
        }
    }
    if (showFeedback) {
        FeedbackModal(
            isOpen = showFeedback,
            isCorrect = lastOk, wrongWord = step.wrongWord, correctWord = step.correctWord, tip = step.tip, earnedStars = lastStars,
            onContinue = {
                showFeedback = false
                if (stepIndex + 1 >= story.steps.size) {
                    isCompleted = true
                    onPlaySound("win")
                } else {
                    stepIndex += 1
                    loadStep(story, stepIndex)
                }
            }
        )
    }
}
