package com.example.ui.screens.games

import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import com.example.ui.screens.LocalAppDesignPalette
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.WordsData
import com.example.model.SoundType
import com.example.model.WordItem
import com.example.ui.components.FeedbackModal
import com.example.ui.components.VersionFooter
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.AmberOnContainer
import com.example.ui.theme.AmberTertiary
import com.example.ui.theme.CorrectGreen
import com.example.ui.theme.CorrectGreenBg
import com.example.ui.theme.CorrectGreenDark
import com.example.ui.theme.IndigoPrimary
import com.example.ui.theme.PinkAccent
import com.example.ui.theme.SkySecondary
import com.example.ui.theme.StreakOrange
import com.example.ui.theme.StreakOrangeBg
import com.example.ui.theme.WrongCoral
import com.example.ui.theme.WrongCoralBg
import com.example.ui.theme.WrongCoralDark
import kotlinx.coroutines.delay
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

private data class RepairKeyOption(
    val id: String,
    val label: String,
    val isCorrect: Boolean
)

private data class RepairPuzzle(
    val prefix: String,
    val suffix: String,
    val wrongPart: String,
    val correctPart: String,
    val options: List<RepairKeyOption>
)

private fun extractRepairPuzzle(word: WordItem): RepairPuzzle {
    val w = word.wrong
    val c = word.correct
    val trLocale = Locale("tr", "TR")

    var start = 0
    while (start < w.length && start < c.length && w[start] == c[start]) {
        start++
    }

    var endW = w.length - 1
    var endC = c.length - 1
    while (endW >= start && endC >= start && w[endW] == c[endC]) {
        endW--
        endC--
    }

    var prefix = c.substring(0, start)
    val suffix: String
    var correctPart = if (endC + 1 >= start) c.substring(start, endC + 1) else ""
    var wrongPart = if (endW + 1 >= start) w.substring(start, endW + 1) else ""

    if (correctPart.isEmpty()) {
        if (start > 0) {
            start--
            prefix = c.substring(0, start)
            correctPart = c.substring(start, (endC + 1).coerceAtLeast(start))
            wrongPart = w.substring(start, (endW + 1).coerceAtLeast(start))
            suffix = c.substring((endC + 1).coerceAtLeast(start))
        } else {
            correctPart = c.take(1)
            wrongPart = w.take(1).ifEmpty { "?" }
            suffix = if (c.length > 1) c.substring(1) else ""
        }
    } else {
        suffix = c.substring(endC + 1)
    }

    val distractors = linkedSetOf<String>()
    if (wrongPart.isNotEmpty() && wrongPart != correctPart) {
        distractors.add(wrongPart)
    }

    val confusableMap = mapOf(
        "s" to listOf("z", "ş"),
        "z" to listOf("s", "ş"),
        "ğ" to listOf("v", "y", "g"),
        "b" to listOf("p", "d"),
        "p" to listOf("b", "f"),
        "f" to listOf("v", "p"),
        "m" to listOf("n", "b"),
        "n" to listOf("m", "l"),
        "o" to listOf("u", "ö"),
        "ö" to listOf("o", "ü"),
        "u" to listOf("ü", "o"),
        "ı" to listOf("i", "u"),
        "i" to listOf("ı", "e"),
        "e" to listOf("a", "i"),
        "a" to listOf("e", "ı"),
        "ç" to listOf("c", "ş"),
        "ş" to listOf("s", "ç"),
        "t" to listOf("d", "k"),
        "d" to listOf("t", "z")
    )

    val firstChar = correctPart.firstOrNull()?.toString()?.lowercase(trLocale) ?: ""
    val mapped = confusableMap[firstChar] ?: listOf("a", "e", "i", "r", "s", "k")

    for (m in mapped) {
        if (distractors.size >= 2) break
        val candidate = if (correctPart.length > 1) m + correctPart.substring(1) else m
        if (candidate != correctPart && candidate.trim().isNotEmpty()) {
            distractors.add(candidate)
        }
    }

    val fallbackChars = listOf("e", "i", "a", "r", "s", "ğ", "ı", "o")
    for (fc in fallbackChars) {
        if (distractors.size >= 2) break
        if (fc != correctPart) distractors.add(fc)
    }

    val optionList = mutableListOf(
        RepairKeyOption(id = "correct", label = correctPart, isCorrect = true)
    )
    distractors.take(2).forEachIndexed { idx, value ->
        optionList.add(
            RepairKeyOption(id = "wrong-$idx", label = value, isCorrect = false)
        )
    }

    return RepairPuzzle(
        prefix = prefix,
        suffix = suffix,
        wrongPart = wrongPart.ifEmpty { "?" },
        correctPart = correctPart,
        options = optionList.shuffled()
    )
}

@Composable
fun WordMechanicGameScreen(
    onBack: () -> Unit,
    getSmartWords: (count: Int, levelFilter: Int?) -> List<WordItem>,
    onRecordResult: (wordId: Int, isCorrect: Boolean, starsEarned: Int) -> Unit,
    onPlaySound: (SoundType) -> Unit,
    modifier: Modifier = Modifier,
    allWords: List<WordItem> = WordsData.words
) {
    var selectedLevel by remember { mutableStateOf<Int?>(null) }
    var questions by remember { mutableStateOf<List<WordItem>>(emptyList()) }
    var currentIndex by remember { mutableIntStateOf(0) }
    var pickedOption by remember { mutableStateOf<RepairKeyOption?>(null) }
    var isRepaired by remember { mutableStateOf(false) }
    var streak by remember { mutableIntStateOf(0) }
    var sessionStars by remember { mutableIntStateOf(0) }
    var correctCount by remember { mutableIntStateOf(0) }
    var isFinished by remember { mutableStateOf(false) }

    var modalOpen by remember { mutableStateOf(false) }
    var modalIsCorrect by remember { mutableStateOf(false) }
    var modalEarnedStars by remember { mutableIntStateOf(0) }

    fun startLevel(levelFilter: Int?) {
        onPlaySound(SoundType.POP)
        val selected = getSmartWords(10, levelFilter).ifEmpty { allWords.shuffled().take(10) }
        selectedLevel = levelFilter ?: 0
        questions = selected
        currentIndex = 0
        pickedOption = null
        isRepaired = false
        streak = 0
        sessionStars = 0
        correctCount = 0
        isFinished = false
        modalOpen = false
    }

    LaunchedEffect(pickedOption) {
        val tapped = pickedOption ?: return@LaunchedEffect
        delay(if (tapped.isCorrect) 500L else 450L)
        modalIsCorrect = tapped.isCorrect
        modalEarnedStars = if (tapped.isCorrect) {
            if (streak >= 3) 6 else 3
        } else {
            0
        }
        modalOpen = true
    }

    BackHandler {
        if (selectedLevel != null) {
            onPlaySound(SoundType.POP)
            selectedLevel = null
            isFinished = false
            modalOpen = false
        } else {
            onPlaySound(SoundType.POP)
            onBack()
        }
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        when {
            selectedLevel == null -> {
                MechanicLevelSelectView(
                    onBack = {
                        onPlaySound(SoundType.POP)
                        onBack()
                    },
                    onSelectLevel = { startLevel(it) }
                )
            }

            isFinished -> {
                MechanicCelebrationView(
                    totalQuestions = questions.size,
                    correctCount = correctCount,
                    sessionStars = sessionStars,
                    onReplay = {
                        val lvl = if (selectedLevel == 0) null else selectedLevel
                        startLevel(lvl)
                    },
                    onBackToHub = {
                        onPlaySound(SoundType.POP)
                        onBack()
                    }
                )
            }

            else -> {
                val currentWord = questions.getOrNull(currentIndex)
                if (currentWord != null) {
                    val puzzle = remember(currentIndex, currentWord.id) {
                        extractRepairPuzzle(currentWord)
                    }

                    MechanicGameplayView(
                        currentIndex = currentIndex,
                        totalQuestions = questions.size,
                        sessionStars = sessionStars,
                        streak = streak,
                        puzzle = puzzle,
                        isRepaired = isRepaired,
                        pickedOptionId = pickedOption?.id,
                        onBackToLevels = {
                            onPlaySound(SoundType.POP)
                            selectedLevel = null
                        },
                        onKeyTap = { tapped ->
                            if (modalOpen || pickedOption != null) return@MechanicGameplayView
                            pickedOption = tapped
                            if (tapped.isCorrect) {
                                isRepaired = true
                                val nextStreak = streak + 1
                                val earned = if (nextStreak >= 3) 6 else 3
                                streak = nextStreak
                                sessionStars += earned
                                correctCount += 1
                                onPlaySound(SoundType.DING_DONG)
                                onRecordResult(currentWord.id, true, earned)
                            } else {
                                streak = 0
                                onPlaySound(SoundType.BOING)
                                onRecordResult(currentWord.id, false, 0)
                            }
                        }
                    )

                    FeedbackModal(
                        isOpen = modalOpen,
                        isCorrect = modalIsCorrect,
                        wrongWord = currentWord.wrong,
                        correctWord = currentWord.correct,
                        tip = currentWord.tip,
                        earnedStars = modalEarnedStars,
                        onContinue = {
                            modalOpen = false
                            pickedOption = null
                            isRepaired = false
                            val nextIdx = currentIndex + 1
                            if (nextIdx >= questions.size) {
                                isFinished = true
                                onPlaySound(SoundType.LEVEL_COMPLETE)
                            } else {
                                currentIndex = nextIdx
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun MechanicLevelSelectView(
    onBack: () -> Unit,
    onSelectLevel: (Int?) -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 560.dp),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                MechanicTactileBackButton(onClick = onBack)
                val isDarkTheme = LocalAppDesignPalette.current.isDarkTheme
                Column {
                    Text(
                        text = "Kelime Tamircisi",
                        style = MaterialTheme.typography.headlineMedium,
                        color = if (isDarkTheme) Color.White else MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "Bozuk kelimeleri tamir et!",
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (isDarkTheme) Color(0xFFCBD5E1) else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        item {
            Surface(
                shape = RoundedCornerShape(28.dp),
                color = Color.Transparent,
                border = BorderStroke(2.dp, Color(0xFFFCD34D)),
                shadowElevation = 4.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            brush = Brush.verticalGradient(
                                colors = listOf(Color(0xFFFEF3C7), Color(0xFFFFEDD5))
                            )
                        )
                        .padding(22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(text = "🤖 🔧 ⚙️", fontSize = 40.sp)
                    Text(
                        text = "Tamir Atölyesi Hazır!",
                        style = MaterialTheme.typography.headlineSmall,
                        color = Color(0xFF451A03),
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "Robotun ekranındaki hatalı harfi bul ve alttaki doğru tamir anahtarına dokun!",
                        style = MaterialTheme.typography.bodyLarge,
                        color = Color(0xFF78350F),
                        textAlign = TextAlign.Center
                    )
                }
            }
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                MechanicTactileButton(
                    title = "🔩 1. Seviye (Çırak Tamirci)",
                    badge = "Kolay",
                    topColor = Color(0xFF10B981),
                    bottomColor = Color(0xFF047857),
                    badgeBg = Color(0xFF047857).copy(alpha = 0.55f),
                    textColor = Color.White,
                    testTag = "mechanic_level_1",
                    onClick = { onSelectLevel(1) }
                )

                MechanicTactileButton(
                    title = "🔧 2. Seviye (Usta Tamirci)",
                    badge = "Orta",
                    topColor = Color(0xFFF97316),
                    bottomColor = Color(0xFFC2410C),
                    badgeBg = Color(0xFFC2410C).copy(alpha = 0.55f),
                    textColor = Color.White,
                    testTag = "mechanic_level_2",
                    onClick = { onSelectLevel(2) }
                )

                MechanicTactileButton(
                    title = "⚙️ 3. Seviye (Baş Mühendis)",
                    badge = "Zor",
                    topColor = Color(0xFFF43F5E),
                    bottomColor = Color(0xFFBE123C),
                    badgeBg = Color(0xFFBE123C).copy(alpha = 0.55f),
                    textColor = Color.White,
                    testTag = "mechanic_level_3",
                    onClick = { onSelectLevel(3) }
                )

                MechanicTactileButton(
                    title = "🎲 Karışık Tamir Turu",
                    badge = "Tüm Kelimeler",
                    topColor = Color(0xFFFBBF24),
                    bottomColor = Color(0xFFD97706),
                    badgeBg = Color(0xFFB45309).copy(alpha = 0.25f),
                    textColor = Color(0xFF451A03),
                    testTag = "mechanic_level_all",
                    onClick = { onSelectLevel(null) }
                )
            }
        }

        item {
            VersionFooter()
        }
    }
}

@Composable
private fun MechanicGameplayView(
    currentIndex: Int,
    totalQuestions: Int,
    sessionStars: Int,
    streak: Int,
    puzzle: RepairPuzzle,
    isRepaired: Boolean,
    pickedOptionId: String?,
    onBackToLevels: () -> Unit,
    onKeyTap: (RepairKeyOption) -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 560.dp),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Top Status Bar
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MechanicTactileBackButton(onClick = onBackToLevels)

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val isDarkTheme = LocalAppDesignPalette.current.isDarkTheme
                        Text(
                            text = "Robot ${currentIndex + 1} / $totalQuestions",
                            style = MaterialTheme.typography.titleMedium,
                            color = if (isDarkTheme) Color.White else MaterialTheme.colorScheme.onBackground
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            if (streak >= 2) {
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = StreakOrangeBg
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.LocalFireDepartment,
                                            contentDescription = "Seri",
                                            tint = StreakOrange,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = "${streak}x",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = Color(0xFF9A3412)
                                        )
                                    }
                                }
                            }

                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = AmberContainer
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Star,
                                        contentDescription = "Kazanılan Yıldız",
                                        tint = AmberTertiary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = "+$sessionStars",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = AmberOnContainer
                                    )
                                }
                            }
                        }
                    }

                    LinearProgressIndicator(
                        progress = { (currentIndex + 1).toFloat() / totalQuestions.coerceAtLeast(1) },
                        color = Color(0xFFF97316),
                        trackColor = Color.White,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(5.dp))
                    )
                }
            }
        }

        // Robot Repair Display Card
        item {
            RobotRepairCard(puzzle = puzzle, isRepaired = isRepaired)
        }

        // Repair Key Options
        item {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                val isDarkTheme = LocalAppDesignPalette.current.isDarkTheme
                Text(
                    text = "Doğru Tamir Anahtarını Seç:",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                    color = if (isDarkTheme) Color.White else MaterialTheme.colorScheme.onBackground
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    puzzle.options.forEach { opt ->
                        RepairWrenchKeyButton(
                            option = opt,
                            isPicked = pickedOptionId == opt.id,
                            enabled = pickedOptionId == null,
                            onClick = { onKeyTap(opt) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        item {
            VersionFooter()
        }
    }
}

@Composable
private fun RobotRepairCard(
    puzzle: RepairPuzzle,
    isRepaired: Boolean
) {
    val bgColor by animateColorAsState(
        targetValue = if (isRepaired) CorrectGreenBg else Color(0xFF1E293B),
        animationSpec = tween(300),
        label = "robot_card_bg"
    )
    val borderColor by animateColorAsState(
        targetValue = if (isRepaired) CorrectGreen else Color(0xFF475569),
        animationSpec = tween(300),
        label = "robot_card_border"
    )

    val infiniteTransition = rememberInfiniteTransition(label = "fault_pulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 0.97f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(650, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "fault_pulse_scale"
    )

    Surface(
        shape = RoundedCornerShape(30.dp),
        color = bgColor,
        border = BorderStroke(3.dp, borderColor),
        shadowElevation = 6.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = if (isRepaired) "🤖✨" else "🤖⚡",
                fontSize = 48.sp,
                modifier = Modifier.graphicsLayer(
                    scaleX = if (isRepaired) 1.15f else 1f,
                    scaleY = if (isRepaired) 1.15f else 1f
                )
            )

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = if (isRepaired) CorrectGreen else Color(0xFF334155)
            ) {
                Text(
                    text = if (isRepaired) "HARİKA! ROBOT TAMİR OLDU!" else "HATALI HARFİ DÜZELT!",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                )
            }

            // Word Display with highlighted faulty/repaired segment
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = if (isRepaired) Color.White else Color(0xFF0F172A),
                border = BorderStroke(
                    2.dp,
                    if (isRepaired) CorrectGreen else Color(0xFF64748B)
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 22.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (puzzle.prefix.isNotEmpty()) {
                        Text(
                            text = puzzle.prefix,
                            style = MaterialTheme.typography.displaySmall.copy(
                                fontSize = 30.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            color = if (isRepaired) CorrectGreenDark else Color.White
                        )
                    }

                    val highlightText = if (isRepaired) puzzle.correctPart else puzzle.wrongPart
                    val displayHighlight = if (highlightText == " ") "␣" else highlightText

                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (isRepaired) CorrectGreen else WrongCoralBg,
                        border = BorderStroke(
                            2.5.dp,
                            if (isRepaired) CorrectGreenDark else WrongCoral
                        ),
                        modifier = Modifier
                            .padding(horizontal = 4.dp)
                            .graphicsLayer(
                                scaleX = if (isRepaired) 1.08f else pulseScale,
                                scaleY = if (isRepaired) 1.08f else pulseScale
                            )
                    ) {
                        Text(
                            text = displayHighlight,
                            style = MaterialTheme.typography.displaySmall.copy(
                                fontSize = 30.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            color = if (isRepaired) Color.White else WrongCoralDark,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                        )
                    }

                    if (puzzle.suffix.isNotEmpty()) {
                        Text(
                            text = puzzle.suffix,
                            style = MaterialTheme.typography.displaySmall.copy(
                                fontSize = 30.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            color = if (isRepaired) CorrectGreenDark else Color.White
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RepairWrenchKeyButton(
    option: RepairKeyOption,
    isPicked: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val pressOffset by animateDpAsState(
        targetValue = if (isPressed) 4.dp else 0.dp,
        animationSpec = tween(70),
        label = "key_3d_${option.id}"
    )
    val scale by animateFloatAsState(
        targetValue = if (isPicked && option.isCorrect) 1.04f else 1f,
        animationSpec = tween(220),
        label = "key_scale_${option.id}"
    )

    val (topColor, bottomColor, textColor) = when {
        isPicked && option.isCorrect -> Triple(CorrectGreen, CorrectGreenDark, Color.White)
        isPicked && !option.isCorrect -> Triple(WrongCoral, Color(0xFF9F1239), Color.White)
        else -> Triple(Color(0xFFFBBF24), Color(0xFFD97706), Color(0xFF451A03))
    }

    val displayLabel = if (option.label == " ") "Boşluk" else option.label

    Box(
        modifier = modifier
            .heightIn(min = 90.dp)
            .graphicsLayer(scaleX = scale, scaleY = scale)
    ) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = bottomColor,
            modifier = Modifier
                .fillMaxWidth()
                .height(90.dp)
                .padding(top = 5.dp)
        ) {}

        Surface(
            shape = RoundedCornerShape(22.dp),
            color = topColor,
            border = BorderStroke(2.dp, bottomColor),
            modifier = Modifier
                .fillMaxWidth()
                .height(85.dp)
                .offset(y = pressOffset)
                .clip(RoundedCornerShape(22.dp))
                .clickable(
                    enabled = enabled,
                    interactionSource = interactionSource,
                    indication = ripple(),
                    onClick = onClick
                )
                .testTag("repair_key_${option.id}")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Build,
                    contentDescription = null,
                    tint = textColor.copy(alpha = 0.8f),
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = displayLabel,
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = if (displayLabel.length > 4) 18.sp else 26.sp
                    ),
                    color = textColor,
                    textAlign = TextAlign.Center,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun MechanicCelebrationView(
    totalQuestions: Int,
    correctCount: Int,
    sessionStars: Int,
    onReplay: () -> Unit,
    onBackToHub: () -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "mech_trophy")
    val bounceOffset by infiniteTransition.animateFloat(
        initialValue = -4f,
        targetValue = 4f,
        animationSpec = infiniteRepeatable(
            animation = tween(600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "mech_trophy_y"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        MechanicConfettiOverlay(modifier = Modifier.fillMaxSize())

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 460.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(30.dp),
                color = Color.White,
                border = BorderStroke(3.dp, Color(0xFFFDBA74)),
                shadowElevation = 8.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = Color(0xFFFFEDD5),
                        border = BorderStroke(3.dp, Color(0xFFF97316)),
                        modifier = Modifier
                            .size(84.dp)
                            .offset(y = bounceOffset.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.EmojiEvents,
                                contentDescription = "Kupa",
                                tint = Color(0xFFEA580C),
                                modifier = Modifier.size(46.dp)
                            )
                        }
                    }

                    Text(
                        text = "Süper Tamirci!",
                        style = MaterialTheme.typography.displaySmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center
                    )

                    Text(
                        text = "$totalQuestions bozuk robotun $correctCount tanesini başarıyla tamir ettin!",
                        style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )

                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = AmberContainer,
                        border = BorderStroke(2.dp, AmberTertiary),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Star,
                                contentDescription = null,
                                tint = AmberTertiary,
                                modifier = Modifier.size(32.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "+$sessionStars Yıldız",
                                style = MaterialTheme.typography.headlineMedium,
                                color = AmberOnContainer
                            )
                        }
                    }

                    MechanicTactileButton(
                        title = "Tekrar Tamir Et",
                        badge = "Yeni Tur",
                        topColor = Color(0xFFF97316),
                        bottomColor = Color(0xFFC2410C),
                        badgeBg = Color.White.copy(alpha = 0.22f),
                        textColor = Color.White,
                        icon = Icons.Rounded.Refresh,
                        testTag = "mech_replay_button",
                        onClick = onReplay
                    )

                    MechanicTactileButton(
                        title = "Oyunlara Dön",
                        badge = "Ana Menü",
                        topColor = Color(0xFFF1F5F9),
                        bottomColor = Color(0xFFCBD5E1),
                        badgeBg = Color(0xFFE2E8F0),
                        textColor = Color(0xFF334155),
                        testTag = "mech_back_hub_button",
                        onClick = onBackToHub
                    )
                }
            }

            VersionFooter()
        }
    }
}

@Composable
private fun MechanicTactileBackButton(onClick: () -> Unit) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val pressOffset by animateDpAsState(
        targetValue = if (isPressed) 4.dp else 0.dp,
        animationSpec = tween(70),
        label = "mech_back_3d"
    )

    Box(modifier = Modifier.size(56.dp)) {
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = Color(0xFFCBD5E1),
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 4.dp)
        ) {}
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = Color.White,
            border = BorderStroke(1.5.dp, Color(0xFFE2E8F0)),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .offset(y = pressOffset)
                .clip(RoundedCornerShape(18.dp))
                .clickable(
                    interactionSource = interactionSource,
                    indication = ripple(),
                    onClick = onClick
                )
                .testTag("mechanic_back_button")
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Geri",
                    tint = Color(0xFF334155),
                    modifier = Modifier.size(28.dp)
                )
            }
        }
    }
}

@Composable
private fun MechanicTactileButton(
    title: String,
    badge: String,
    topColor: Color,
    bottomColor: Color,
    badgeBg: Color,
    textColor: Color,
    testTag: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector? = null,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val pressOffset by animateDpAsState(
        targetValue = if (isPressed) 4.dp else 0.dp,
        animationSpec = tween(70),
        label = "mech_btn_$testTag"
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(68.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = bottomColor,
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 5.dp)
        ) {}

        Surface(
            shape = RoundedCornerShape(22.dp),
            color = topColor,
            modifier = Modifier
                .fillMaxWidth()
                .height(63.dp)
                .offset(y = pressOffset)
                .clip(RoundedCornerShape(22.dp))
                .clickable(
                    interactionSource = interactionSource,
                    indication = ripple(),
                    onClick = onClick
                )
                .testTag(testTag)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 18.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (icon != null) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = textColor,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 18.sp
                        ),
                        color = textColor
                    )
                }

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = badgeBg
                ) {
                    Text(
                        text = badge,
                        style = MaterialTheme.typography.labelMedium,
                        color = textColor,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun MechanicConfettiOverlay(modifier: Modifier = Modifier) {
    val particles = remember {
        val colors = listOf(AmberTertiary, CorrectGreen, IndigoPrimary, PinkAccent, SkySecondary)
        List(50) { idx ->
            Triple(
                ((-160f + Random.nextFloat() * 140f) * (PI / 180f)).toFloat(),
                280f + Random.nextFloat() * 420f,
                colors[idx % colors.size]
            )
        }
    }
    var started by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { started = true }

    val progress by animateFloatAsState(
        targetValue = if (started) 1f else 0f,
        animationSpec = tween(1500, easing = LinearEasing),
        label = "mech_win_confetti"
    )

    Canvas(modifier = modifier) {
        if (progress >= 1f) return@Canvas
        val ox = size.width / 2f
        val oy = size.height * 0.4f
        val alpha = (1f - progress).coerceIn(0f, 1f)

        particles.forEachIndexed { idx, (angle, speed, color) ->
            val dist = speed * progress * density
            val gravity = 320f * progress * progress * density
            val x = ox + cos(angle) * dist
            val y = oy + sin(angle) * dist + gravity
            val sz = (7f + (idx % 5)) * density
            rotate(degrees = (idx * 37f) + progress * 360f, pivot = Offset(x, y)) {
                drawRect(
                    color = color.copy(alpha = alpha),
                    topLeft = Offset(x - sz / 2f, y - sz / 2f),
                    size = Size(sz, sz * 0.65f)
                )
            }
        }
    }
}
