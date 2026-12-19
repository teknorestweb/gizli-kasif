package com.example.ui.screens.games

import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import com.example.ui.components.MascotAvatar
import com.example.ui.screens.AppAppearanceState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.example.ui.screens.LocalAppDesignPalette
import androidx.compose.ui.unit.sp
import com.example.data.WordsData
import com.example.model.SoundType
import com.example.model.WordItem
import com.example.ui.components.FeedbackModal
import com.example.ui.components.VersionFooter
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private val SENTENCE_MAP: Map<Int, String> = mapOf(
    1 to "Sabah kümesteki ___ erkenden öttü.",
    2 to "Dedem kahvaltıda ___ okuyor.",
    3 to "Annem yemeğe doğranmış ___ ekledi.",
    4 to "Parkta yeni ___ sürdüm.",
    5 to "Kışın hava çok ___ olur.",
    6 to "Sağlıklı olmak için her gün ___ yapmalıyız.",
    7 to "Sorunun cevabını ___ işaretlemişim.",
    8 to "Babam kamp ateşini yakmak için ___ kullandı.",
    9 to "Masaldaki ___ altın tacını taktı.",
    10 to "Kız kardeşim en çok ___ rengini sever.",
    11 to "Sınıfımıza yeni bir ___ geldi.",
    12 to "Hasta olunca muayene için ___ yanına gittik.",
    13 to "Annem ___ dolabından tencereyi çıkardı.",
    14 to "Bugün ___ dersinde toplama işlemi yaptık.",
    15 to "Okula giderken ___ ışığına dikkat etmeliyiz.",
    16 to "Güneşe çıkmadan önce yüzüme ___ sürdüm.",
    17 to "Uzun ___ rayların üzerinde hızla ilerliyor.",
    18 to "Okuldan ___ vaktinde eve döndük.",
    19 to "Çizdiğim resmi herkes çok ___.",
    20 to "Ağaç dikmek toprağı ve ___ tehlikesini önler.",
    21 to "Müzik dinlemek için bilgisayara ___ bağladık.",
    22 to "Kırtasiyeden ___ tane renkli kalem aldım.",
    23 to "İki golü ___ atınca maçı kazandık.",
    24 to "Arkadaşım haklı olduğu konusunda ___ etti.",
    25 to "Yolculuğa çıkmadan önce harita ve ___ aldık.",
    26 to "Hafta sonları ___ dedemlere gideriz.",
    27 to "Ödevimi bitirdikten ___ oyun oynayacağım.",
    28 to "Babam bayramda takım elbisesine ___ taktı.",
    29 to "Mantı sosuna biraz da ___ ekledik.",
    30 to "Annemle marketten haftalık ___ yaptık.",
    31 to "Teneffüs zili çalınca ___ bahçeye çıktı.",
    32 to "Gözlerimizi tozdan korumak için ___lerimiz vardır.",
    33 to "Diş ağrısı insana büyük ___ verir.",
    34 to "Doğum günümde bana harika bir ___ hazırlamışlar.",
    35 to "Babam sabah banyoda ___ oldu.",
    36 to "Evde ___ kalınca kitap okudum.",
    37 to "Okul yemekhanesindeki ___ çok lezzetli yemekler yapıyor.",
    38 to "Bayramda misafirlere sütlü ___ ikram ettik.",
    39 to "Çantamdaki ___ yerli yerinde duruyor.",
    40 to "Tozlu odaya girince ardı ardına ___.",
    41 to "Mahalledeki ___ evin camına ilan asmışlar.",
    42 to "Bayramda bütün ___ büyüklerimizi ziyaret ettik.",
    43 to "Ablam bu yıl ___ sınavını kazandı.",
    44 to "Başarılı doktora profesör ___ verildi.",
    45 to "Okul servisinin ___ çok dikkatli araba kullanıyor.",
    46 to "Eve uğramadan ___ kursa gittim.",
    47 to "Futbol takımı maçtan önce sıkı ___ yaptı.",
    48 to "Yeni aldığım mavi ___ çok rahat.",
    49 to "Yaz tatilinde uçakla uzun bir ___ çıktık.",
    50 to "Müzedeki bu vazo çok eski ve ___ bir eser."
)

private fun buildDetectiveDistractor(correct: String): String {
    return when {
        correct.contains("ğ") -> correct.replaceFirst("ğ", "y")
        correct.contains("ı") -> correct.replaceFirst("ı", "i")
        correct.contains("i") -> correct.replaceFirst("i", "ı")
        correct.contains("o") -> correct.replaceFirst("o", "u")
        correct.contains("e") -> correct.replaceFirst("e", "a")
        correct.contains(" ") -> correct.replace(" ", "")
        else -> correct + "r"
    }
}

@Composable
fun SentenceDetectiveGameScreen(
    onBack: () -> Unit,
    getSmartWords: (count: Int, levelFilter: Int?) -> List<WordItem>,
    onRecordResult: (wordId: Int, isCorrect: Boolean, starsEarned: Int) -> Unit,
    onPlaySound: (SoundType) -> Unit,
    modifier: Modifier = Modifier,
    allWords: List<WordItem> = WordsData.words
) {
    val scope = rememberCoroutineScope()
    var selectedLevel by remember { mutableStateOf<Int?>(null) }
    var questions by remember { mutableStateOf<List<WordItem>>(emptyList()) }
    var currentIndex by remember { mutableIntStateOf(0) }
    var options by remember { mutableStateOf<List<Pair<String, Boolean>>>(emptyList()) }
    var pickedOption by remember { mutableStateOf<String?>(null) }
    var isFilledCorrectly by remember { mutableStateOf(false) }
    var streak by remember { mutableIntStateOf(0) }
    var sessionStars by remember { mutableIntStateOf(0) }
    var correctCount by remember { mutableIntStateOf(0) }
    var isFinished by remember { mutableStateOf(false) }
    var showFeedback by remember { mutableStateOf(false) }
    var lastAnswerCorrect by remember { mutableStateOf(false) }
    var lastEarnedStars by remember { mutableIntStateOf(0) }

    fun prepareOptions(word: WordItem, lvl: Int) {
        val list = mutableListOf(
            word.correct to true,
            word.wrong to false
        )
        if (lvl != 1) {
            val extra = buildDetectiveDistractor(word.correct)
            if (extra != word.correct && extra != word.wrong) {
                list.add(extra to false)
            }
        }
        options = list.shuffled()
        pickedOption = null
        isFilledCorrectly = false
    }

    fun startLevel(level: Int?) {
        onPlaySound(SoundType.POP)
        val picked = getSmartWords(10, level).ifEmpty {
            allWords.shuffled().take(10)
        }
        selectedLevel = level ?: 0
        questions = picked
        currentIndex = 0
        streak = 0
        sessionStars = 0
        correctCount = 0
        isFinished = false
        showFeedback = false
        if (picked.isNotEmpty()) {
            prepareOptions(picked[0], level ?: 0)
        }
    }

    BackHandler {
        if (selectedLevel != null) {
            onPlaySound(SoundType.POP)
            selectedLevel = null
            isFinished = false
            showFeedback = false
        } else {
            onPlaySound(SoundType.POP)
            onBack()
        }
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        if (selectedLevel == null) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 600.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Detective3DButton(
                        onClick = {
                            onPlaySound(SoundType.POP)
                            onBack()
                        },
                        containerColor = Color.White,
                        shadowColor = Color(0xFFCBD5E1),
                        modifier = Modifier
                            .size(56.dp)
                            .testTag("detective_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Geri",
                            tint = Color(0xFF334155)
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    val isDarkTheme = LocalAppDesignPalette.current.isDarkTheme
                    Column {
                        Text(
                            text = "Cümle Dedektifi",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Black,
                            color = if (isDarkTheme) Color.White else Color(0xFF1E293B)
                        )
                        Text(
                            text = "Cümledeki gizli doğru kelimeyi bul!",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (isDarkTheme) Color(0xFFCBD5E1) else Color(0xFF64748B)
                        )
                    }
                }

                Card(
                    shape = RoundedCornerShape(28.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFEDE9FE)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(2.dp, Color(0xFFC4B5FD), RoundedCornerShape(28.dp))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        MascotAvatar(costumeId = AppAppearanceState.equippedCostume, size = 64.dp)
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = "Dedektif Dostun Görevde!",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Black,
                            color = Color(0xFF4C1D95),
                            textAlign = TextAlign.Center
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "Cümleyi dikkatle oku, boşluğa gelecek kelimenin DOĞRU yazılışını yakala!",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF5B21B6),
                            textAlign = TextAlign.Center
                        )
                    }
                }

                val levels = listOf(
                    Triple(1, "🔍 1. Seviye (Çırak Dedektif)", Color(0xFF6366F1) to Color(0xFF4338CA)),
                    Triple(2, "🕵️ 2. Seviye (Usta Dedektif)", Color(0xFF7C3AED) to Color(0xFF5B21B6)),
                    Triple(3, "🏆 3. Seviye (Baş Dedektif)", Color(0xFF9333EA) to Color(0xFF6B21A8)),
                    Triple(null, "🎲 Karışık Dedektif Turu", Color(0xFFF59E0B) to Color(0xFFD97706))
                )

                levels.forEachIndexed { idx, (lvl, title, colors) ->
                    Detective3DButton(
                        onClick = { startLevel(lvl) },
                        containerColor = colors.first,
                        shadowColor = colors.second,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(68.dp)
                            .testTag("detective_level_${lvl ?: "mix"}_$idx")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = title,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Black,
                                color = if (lvl == null) Color(0xFF451A03) else Color.White
                            )
                            Icon(
                                imageVector = Icons.Rounded.Search,
                                contentDescription = null,
                                tint = if (lvl == null) Color(0xFF451A03) else Color.White
                            )
                        }
                    }
                }

                VersionFooter()
            }
            return@Box
        }

        if (isFinished) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 560.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Card(
                    shape = RoundedCornerShape(32.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(4.dp, Color(0xFFA78BFA), RoundedCornerShape(32.dp))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Text("🕵️‍♂️🎉", fontSize = 54.sp)
                        Text(
                            text = "Harika Dedektif!",
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Black,
                            color = Color(0xFF1E293B),
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "${questions.size} cümleden $correctCount tanesini hatasız çözdün!",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF475569),
                            textAlign = TextAlign.Center
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .background(Color(0xFFFEF3C7), RoundedCornerShape(20.dp))
                                .border(2.dp, Color(0xFFFCD34D), RoundedCornerShape(20.dp))
                                .padding(horizontal = 20.dp, vertical = 12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Star,
                                contentDescription = null,
                                tint = Color(0xFFF59E0B),
                                modifier = Modifier.size(32.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "+$sessionStars Yıldız",
                                fontSize = 26.sp,
                                fontWeight = FontWeight.Black,
                                color = Color(0xFF78350F)
                            )
                        }

                        Detective3DButton(
                            onClick = { startLevel(if (selectedLevel == 0) null else selectedLevel) },
                            containerColor = Color(0xFF7C3AED),
                            shadowColor = Color(0xFF5B21B6),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(60.dp)
                                .testTag("detective_replay_button")
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.Refresh,
                                    contentDescription = null,
                                    tint = Color.White
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = "Yeni Görev Başlat",
                                    fontSize = 19.sp,
                                    fontWeight = FontWeight.Black,
                                    color = Color.White
                                )
                            }
                        }

                        Detective3DButton(
                            onClick = {
                                onPlaySound(SoundType.POP)
                                onBack()
                            },
                            containerColor = Color(0xFFF1F5F9),
                            shadowColor = Color(0xFFCBD5E1),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(56.dp)
                                .testTag("detective_back_hub_button")
                        ) {
                            Text(
                                text = "Oyunlara Dön",
                                fontSize = 17.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color(0xFF334155)
                            )
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))
                VersionFooter()
            }
            return@Box
        }

        val currentWord = questions.getOrNull(currentIndex)
        if (currentWord != null) {
            val rawSentence = SENTENCE_MAP[currentWord.id] ?: "Bu cümlede ___ kelimesi doğru yazılmalıdır."
            val parts = rawSentence.split("___")
            val beforeBlank = parts.getOrElse(0) { "" }
            val afterBlank = parts.getOrElse(1) { "" }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 600.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color.White, RoundedCornerShape(20.dp))
                        .border(2.dp, Color(0xFFE0E7FF), RoundedCornerShape(20.dp))
                        .padding(10.dp)
                ) {
                    Detective3DButton(
                        onClick = {
                            onPlaySound(SoundType.POP)
                            selectedLevel = null
                        },
                        containerColor = Color(0xFFF1F5F9),
                        shadowColor = Color(0xFFCBD5E1),
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("detective_gameplay_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Geri",
                            tint = Color(0xFF334155)
                        )
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "İpucu ${currentIndex + 1} / ${questions.size}",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color(0xFF64748B)
                            )
                            Text(
                                text = "⭐ $sessionStars",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Black,
                                color = Color(0xFFD97706)
                            )
                        }
                        Spacer(Modifier.height(4.dp))
                        LinearProgressIndicator(
                            progress = { (currentIndex + 1).toFloat() / questions.size.toFloat() },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(10.dp)
                                .clip(CircleShape),
                            color = Color(0xFF7C3AED),
                            trackColor = Color(0xFFE2E8F0)
                        )
                    }

                    if (streak >= 2) {
                        Box(
                            modifier = Modifier
                                .background(Color(0xFFFFEDD5), RoundedCornerShape(14.dp))
                                .border(1.dp, Color(0xFFFB923C), RoundedCornerShape(14.dp))
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = "🔥 ${streak}x",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Black,
                                color = Color(0xFFEA580C)
                            )
                        }
                    }
                }

                Card(
                    shape = RoundedCornerShape(28.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(3.dp, Color(0xFFC4B5FD), RoundedCornerShape(28.dp))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .background(Color(0xFFEDE9FE), CircleShape)
                                .padding(horizontal = 14.dp, vertical = 6.dp)
                        ) {
                            MascotAvatar(costumeId = AppAppearanceState.equippedCostume, size = 24.dp)
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "BOŞLUĞA HANGİ KELİME GELMELİ?",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Black,
                                color = Color(0xFF5B21B6)
                            )
                        }
                        Spacer(Modifier.height(18.dp))
                        Text(
                            text = buildAnnotatedString {
                                append(beforeBlank)
                                withStyle(
                                    style = SpanStyle(
                                        color = if (isFilledCorrectly) Color(0xFF059669) else Color(0xFFB45309),
                                        background = if (isFilledCorrectly) Color(0xFFD1FAE5) else Color(0xFFFEF08A),
                                        fontWeight = FontWeight.Black
                                    )
                                ) {
                                    append(if (isFilledCorrectly) " ${currentWord.correct} " else "  [  ?  ]  ")
                                }
                                append(afterBlank)
                            },
                            fontSize = 23.sp,
                            lineHeight = 34.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFF1E293B),
                            textAlign = TextAlign.Center
                        )
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    options.forEachIndexed { idx, (optionText, isRight) ->
                        val isPicked = pickedOption == optionText
                        val bgColor by animateColorAsState(
                            targetValue = when {
                                isPicked && isRight -> Color(0xFF10B981)
                                isPicked && !isRight -> Color(0xFFF43F5E)
                                else -> Color(0xFF6366F1)
                            },
                            label = "btnBg_$idx"
                        )
                        val shColor = when {
                            isPicked && isRight -> Color(0xFF047857)
                            isPicked && !isRight -> Color(0xFFBE123C)
                            else -> Color(0xFF4338CA)
                        }

                        Detective3DButton(
                            onClick = {
                                if (pickedOption != null || showFeedback) return@Detective3DButton
                                pickedOption = optionText
                                if (isRight) {
                                    isFilledCorrectly = true
                                    val nextStreak = streak + 1
                                    val stars = if (nextStreak >= 3) 6 else 3
                                    streak = nextStreak
                                    sessionStars += stars
                                    correctCount += 1
                                    lastAnswerCorrect = true
                                    lastEarnedStars = stars
                                    onPlaySound(SoundType.DING_DONG)
                                    onRecordResult(currentWord.id, true, stars)
                                } else {
                                    streak = 0
                                    lastAnswerCorrect = false
                                    lastEarnedStars = 0
                                    onPlaySound(SoundType.BOING)
                                    onRecordResult(currentWord.id, false, 0)
                                }
                                scope.launch {
                                    delay(420)
                                    showFeedback = true
                                }
                            },
                            containerColor = bgColor,
                            shadowColor = shColor,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(72.dp)
                                .testTag("detective_option_$idx")
                        ) {
                            Text(
                                text = optionText,
                                fontSize = 25.sp,
                                fontWeight = FontWeight.Black,
                                color = Color.White
                            )
                        }
                    }
                }

                VersionFooter()
            }

            FeedbackModal(
                isOpen = showFeedback,
                isCorrect = lastAnswerCorrect,
                wrongWord = currentWord.wrong,
                correctWord = currentWord.correct,
                tip = currentWord.tip,
                earnedStars = lastEarnedStars,
                onContinue = {
                    showFeedback = false
                    if (currentIndex + 1 >= questions.size) {
                        isFinished = true
                        onPlaySound(SoundType.LEVEL_COMPLETE)
                    } else {
                        currentIndex += 1
                        prepareOptions(questions[currentIndex], selectedLevel ?: 0)
                    }
                }
            )
        }
    }
}

@Composable
private fun Detective3DButton(
    onClick: () -> Unit,
    containerColor: Color,
    shadowColor: Color,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.97f else 1f,
        label = "detective_btn_scale"
    )
    Box(
        modifier = modifier
            .scale(scale)
            .clip(RoundedCornerShape(20.dp))
            .background(shadowColor)
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(),
                onClick = onClick
            )
            .padding(bottom = if (isPressed) 0.dp else 5.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(20.dp))
                .background(containerColor),
            contentAlignment = Alignment.Center,
            content = content
        )
    }
}
