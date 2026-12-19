package com.example.ui.screens.games

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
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
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Cloud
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
import com.example.ui.screens.LocalAppDesignPalette
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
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
import com.example.ui.theme.CorrectGreenDark
import com.example.ui.theme.IndigoPrimary
import com.example.ui.theme.PinkAccent
import com.example.ui.theme.SkySecondary
import com.example.ui.theme.StreakOrange
import com.example.ui.theme.StreakOrangeBg
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

private data class BalloonTheme(
    val topColor: Color,
    val bottomColor: Color,
    val borderColor: Color,
    val stringColor: Color
)

private data class BalloonOption(
    val id: String,
    val text: String,
    val isCorrect: Boolean,
    val theme: BalloonTheme,
    val phaseOffsetMs: Int
)

private val BALLOON_THEMES = listOf(
    BalloonTheme(Color(0xFFFB7185), Color(0xFFE11D48), Color(0xFFBE123C), Color(0xFFE11D48)),
    BalloonTheme(Color(0xFF38BDF8), Color(0xFF0284C7), Color(0xFF0369A1), Color(0xFF0284C7)),
    BalloonTheme(Color(0xFFFBBF24), Color(0xFFF97316), Color(0xFFC2410C), Color(0xFFEA580C)),
    BalloonTheme(Color(0xFF34D399), Color(0xFF059669), Color(0xFF047857), Color(0xFF059669)),
    BalloonTheme(Color(0xFFA78BFA), Color(0xFF7C3AED), Color(0xFF6D28D9), Color(0xFF7C3AED))
)

private fun makeExtraWrongVariant(word: WordItem): String {
    val w = word.correct
    if (w.contains('ğ')) return w.replaceFirst('ğ', 'y')
    if (w.contains('ı')) return w.replaceFirst('ı', 'i')
    if (w.contains('i')) return w.replaceFirst('i', 'ı')
    if (w.contains('o')) return w.replaceFirst('o', 'u')
    if (w.contains('e')) return w.replaceFirst('e', 'a')
    if (w.contains(' ')) return w.replaceFirst(" ", "")
    return "${w}r"
}

private fun buildBalloonOptions(word: WordItem, level: Int): List<BalloonOption> {
    val shuffledThemes = BALLOON_THEMES.shuffled()
    val list = mutableListOf(
        BalloonOption(
            id = "correct",
            text = word.correct,
            isCorrect = true,
            theme = shuffledThemes[0],
            phaseOffsetMs = 0
        ),
        BalloonOption(
            id = "wrong-1",
            text = word.wrong,
            isCorrect = false,
            theme = shuffledThemes[1],
            phaseOffsetMs = 250
        )
    )

    if (level == 2 || level == 3 || level == 0) {
        val extra = makeExtraWrongVariant(word)
        if (extra != word.correct && extra != word.wrong) {
            list.add(
                BalloonOption(
                    id = "wrong-2",
                    text = extra,
                    isCorrect = false,
                    theme = shuffledThemes[2],
                    phaseOffsetMs = 500
                )
            )
        }
    }
    return list.shuffled()
}

@Composable
fun BalloonPopGameScreen(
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
    var balloons by remember { mutableStateOf<List<BalloonOption>>(emptyList()) }
    var poppedBalloon by remember { mutableStateOf<BalloonOption?>(null) }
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
        val normalizedLevel = levelFilter ?: 0
        selectedLevel = normalizedLevel
        questions = selected
        currentIndex = 0
        streak = 0
        sessionStars = 0
        correctCount = 0
        isFinished = false
        poppedBalloon = null
        modalOpen = false
        balloons = buildBalloonOptions(selected.first(), normalizedLevel)
    }

    // Delayed modal reveal after pop animation (280ms)
    LaunchedEffect(poppedBalloon) {
        val tapped = poppedBalloon ?: return@LaunchedEffect
        delay(280L)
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
            // 1. Level Selection Screen
            selectedLevel == null -> {
                LevelSelectView(
                    onBack = {
                        onPlaySound(SoundType.POP)
                        onBack()
                    },
                    onSelectLevel = { startLevel(it) }
                )
            }

            // 2. End of Session Celebration Screen
            isFinished -> {
                CelebrationView(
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

            // 3. Active Gameplay Screen
            else -> {
                val currentWord = questions.getOrNull(currentIndex)
                if (currentWord != null) {
                    GameplayView(
                        currentIndex = currentIndex,
                        totalQuestions = questions.size,
                        sessionStars = sessionStars,
                        streak = streak,
                        balloons = balloons,
                        poppedId = poppedBalloon?.id,
                        onBackToLevels = {
                            onPlaySound(SoundType.POP)
                            selectedLevel = null
                        },
                        onBalloonTap = { tapped ->
                            if (modalOpen || poppedBalloon != null) return@GameplayView
                            poppedBalloon = tapped
                            if (tapped.isCorrect) {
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
                        wrongWord = if (!modalIsCorrect && poppedBalloon != null) {
                            poppedBalloon!!.text
                        } else {
                            currentWord.wrong
                        },
                        correctWord = currentWord.correct,
                        tip = currentWord.tip,
                        earnedStars = modalEarnedStars,
                        onContinue = {
                            modalOpen = false
                            poppedBalloon = null
                            val nextIdx = currentIndex + 1
                            if (nextIdx >= questions.size) {
                                isFinished = true
                                onPlaySound(SoundType.LEVEL_COMPLETE)
                            } else {
                                currentIndex = nextIdx
                                balloons = buildBalloonOptions(questions[nextIdx], selectedLevel ?: 0)
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun LevelSelectView(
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
                TactileBackButton(onClick = onBack)
                val isDarkTheme = LocalAppDesignPalette.current.isDarkTheme
                Column {
                    Text(
                        text = "Balon Avcısı",
                        style = MaterialTheme.typography.headlineMedium,
                        color = if (isDarkTheme) Color.White else MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "Doğru yazılı balonu patlat!",
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (isDarkTheme) Color(0xFFCBD5E1) else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        item {
            Surface(
                shape = RoundedCornerShape(28.dp),
                color = Color.White,
                border = BorderStroke(2.dp, Color(0xFFBAE6FD)),
                shadowElevation = 4.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(text = "🎈", fontSize = 44.sp)
                    Text(
                        text = "Hangi Seviyede Uçalım?",
                        style = MaterialTheme.typography.headlineSmall,
                        color = Color(0xFF0C4A6E),
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "Ekrandaki balonlardan sadece DOĞRU yazılanı patlat!",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                TactileLevelButton(
                    title = "🌱 1. Seviye (Başlangıç)",
                    badge = "2 Balon",
                    topColor = Color(0xFF10B981),
                    bottomColor = Color(0xFF047857),
                    badgeBg = Color(0xFF047857).copy(alpha = 0.55f),
                    textColor = Color.White,
                    testTag = "level_1_button",
                    onClick = { onSelectLevel(1) }
                )

                TactileLevelButton(
                    title = "🚀 2. Seviye (Orta)",
                    badge = "3 Balon",
                    topColor = Color(0xFF0EA5E9),
                    bottomColor = Color(0xFF0369A1),
                    badgeBg = Color(0xFF0369A1).copy(alpha = 0.55f),
                    textColor = Color.White,
                    testTag = "level_2_button",
                    onClick = { onSelectLevel(2) }
                )

                TactileLevelButton(
                    title = "👑 3. Seviye (Usta)",
                    badge = "Zor Kelimeler",
                    topColor = Color(0xFF8B5CF6),
                    bottomColor = Color(0xFF6D28D9),
                    badgeBg = Color(0xFF6D28D9).copy(alpha = 0.55f),
                    textColor = Color.White,
                    testTag = "level_3_button",
                    onClick = { onSelectLevel(3) }
                )

                TactileLevelButton(
                    title = "🎲 Karışık Maraton",
                    badge = "Tüm Kelimeler",
                    topColor = Color(0xFFFBBF24),
                    bottomColor = Color(0xFFD97706),
                    badgeBg = Color(0xFFB45309).copy(alpha = 0.22f),
                    textColor = Color(0xFF451A03),
                    testTag = "level_all_button",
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
private fun GameplayView(
    currentIndex: Int,
    totalQuestions: Int,
    sessionStars: Int,
    streak: Int,
    balloons: List<BalloonOption>,
    poppedId: String?,
    onBackToLevels: () -> Unit,
    onBalloonTap: (BalloonOption) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 560.dp)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Top Status Bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            TactileBackButton(onClick = onBackToLevels)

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
                        text = "Soru ${currentIndex + 1} / $totalQuestions",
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
                    color = CorrectGreen,
                    trackColor = Color.White,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .clip(RoundedCornerShape(5.dp))
                )
            }
        }

        // Instruction Banner
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = Color.White,
            border = BorderStroke(2.dp, Color(0xFFBAE6FD)),
            shadowElevation = 3.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.AutoAwesome,
                    contentDescription = null,
                    tint = AmberTertiary,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "DOĞRU yazılan balona dokun!",
                    style = MaterialTheme.typography.titleLarge,
                    color = Color(0xFF0C4A6E)
                )
            }
        }

        // Sky & Floating Balloons Arena
        Surface(
            shape = RoundedCornerShape(30.dp),
            color = Color.Transparent,
            border = BorderStroke(2.dp, Color(0xFFBAE6FD)),
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color(0xFFBAE6FD),
                                Color(0xFFE0F2FE),
                                Color(0xFFF0F9FF)
                            )
                        )
                    )
                    .padding(16.dp)
            ) {
                // Decorative Clouds
                Icon(
                    imageVector = Icons.Rounded.Cloud,
                    contentDescription = null,
                    tint = Color.White.copy(alpha = 0.75f),
                    modifier = Modifier
                        .size(72.dp)
                        .align(Alignment.TopStart)
                        .offset(x = 8.dp, y = 4.dp)
                )
                Icon(
                    imageVector = Icons.Rounded.Cloud,
                    contentDescription = null,
                    tint = Color.White.copy(alpha = 0.65f),
                    modifier = Modifier
                        .size(56.dp)
                        .align(Alignment.TopEnd)
                        .offset(x = (-10).dp, y = 18.dp)
                )
                Icon(
                    imageVector = Icons.Rounded.Cloud,
                    contentDescription = null,
                    tint = Color.White.copy(alpha = 0.6f),
                    modifier = Modifier
                        .size(64.dp)
                        .align(Alignment.BottomStart)
                        .offset(x = 18.dp, y = (-12).dp)
                )

                // Balloons Column
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(vertical = 8.dp),
                    verticalArrangement = Arrangement.SpaceEvenly,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    balloons.forEach { balloon ->
                        FloatingBalloonButton(
                            balloon = balloon,
                            isPopped = poppedId == balloon.id,
                            enabled = poppedId == null,
                            onClick = { onBalloonTap(balloon) }
                        )
                    }
                }
            }
        }

        VersionFooter()
    }
}

@Composable
private fun FloatingBalloonButton(
    balloon: BalloonOption,
    isPopped: Boolean,
    enabled: Boolean,
    onClick: () -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "float_${balloon.id}")
    val floatOffset by infiniteTransition.animateFloat(
        initialValue = -6f,
        targetValue = 6f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = 1800 + balloon.phaseOffsetMs,
                easing = FastOutSlowInEasing
            ),
            repeatMode = RepeatMode.Reverse
        ),
        label = "float_y_${balloon.id}"
    )

    val popScale by animateFloatAsState(
        targetValue = if (isPopped) 1.28f else 1f,
        animationSpec = tween(durationMillis = 220),
        label = "pop_scale_${balloon.id}"
    )
    val popAlpha by animateFloatAsState(
        targetValue = if (isPopped) 0f else 1f,
        animationSpec = tween(durationMillis = 220),
        label = "pop_alpha_${balloon.id}"
    )

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .offset(y = floatOffset.dp)
            .graphicsLayer(scaleX = popScale, scaleY = popScale)
            .alpha(popAlpha)
    ) {
        // Balloon Body (min 84dp height, rounded pill/oval with gloss)
        Box(
            modifier = Modifier
                .fillMaxWidth(0.84f)
                .widthIn(max = 280.dp)
                .heightIn(min = 84.dp)
        ) {
            // Bottom 3D lip
            Surface(
                shape = RoundedCornerShape(50),
                color = balloon.theme.borderColor,
                modifier = Modifier
                    .matchParentSize()
                    .padding(top = 6.dp)
            ) {}

            // Balloon face
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 78.dp)
                    .padding(bottom = 6.dp)
                    .clip(RoundedCornerShape(50))
                    .background(
                        brush = Brush.verticalGradient(
                            colors = listOf(balloon.theme.topColor, balloon.theme.bottomColor)
                        )
                    )
                    .clickable(enabled = enabled, onClick = onClick)
                    .testTag("balloon_${balloon.id}"),
                contentAlignment = Alignment.Center
            ) {
                // Gloss highlight at top-left
                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .offset(x = 22.dp, y = 12.dp)
                        .size(width = 32.dp, height = 12.dp)
                        .clip(RoundedCornerShape(50))
                        .background(Color.White.copy(alpha = 0.35f))
                )

                Text(
                    text = balloon.text,
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 26.sp
                    ),
                    color = Color.White,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 16.dp)
                )
            }
        }

        // Balloon Knot & Wavy String
        if (!isPopped) {
            Canvas(modifier = Modifier.size(width = 24.dp, height = 34.dp)) {
                val cx = size.width / 2f
                val knot = Path().apply {
                    moveTo(cx - 6f, 0f)
                    lineTo(cx + 6f, 0f)
                    lineTo(cx, 10f)
                    close()
                }
                drawPath(path = knot, color = balloon.theme.stringColor)

                val stringPath = Path().apply {
                    moveTo(cx, 10f)
                    quadraticTo(cx - 8f, 20f, cx, 26f)
                    quadraticTo(cx + 8f, 31f, cx, size.height)
                }
                drawPath(
                    path = stringPath,
                    color = balloon.theme.stringColor.copy(alpha = 0.75f),
                    style = Stroke(width = 2.5f * density, cap = StrokeCap.Round)
                )
            }
        }
    }
}

@Composable
private fun CelebrationView(
    totalQuestions: Int,
    correctCount: Int,
    sessionStars: Int,
    onReplay: () -> Unit,
    onBackToHub: () -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "trophy_bounce")
    val bounceOffset by infiniteTransition.animateFloat(
        initialValue = -4f,
        targetValue = 4f,
        animationSpec = infiniteRepeatable(
            animation = tween(600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "trophy_y"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        WinConfettiOverlay(modifier = Modifier.fillMaxSize())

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
                border = BorderStroke(3.dp, Color(0xFFFCD34D)),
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
                        color = AmberContainer,
                        border = BorderStroke(3.dp, AmberTertiary),
                        modifier = Modifier
                            .size(84.dp)
                            .offset(y = bounceOffset.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.EmojiEvents,
                                contentDescription = "Kupa",
                                tint = AmberTertiary,
                                modifier = Modifier.size(46.dp)
                            )
                        }
                    }

                    Text(
                        text = "Harika Uçuştu!",
                        style = MaterialTheme.typography.displaySmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center
                    )

                    Text(
                        text = "$totalQuestions sorudan $correctCount tanesini doğru patlattın!",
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

                    TactileLevelButton(
                        title = "Tekrar Oyna",
                        badge = "Yeni Tur",
                        topColor = CorrectGreen,
                        bottomColor = CorrectGreenDark,
                        badgeBg = Color.White.copy(alpha = 0.2f),
                        textColor = Color.White,
                        icon = Icons.Rounded.Refresh,
                        testTag = "replay_button",
                        onClick = onReplay
                    )

                    TactileLevelButton(
                        title = "Oyunlara Dön",
                        badge = "Ana Menü",
                        topColor = IndigoPrimary,
                        bottomColor = Color(0xFF312E81),
                        badgeBg = Color.White.copy(alpha = 0.2f),
                        textColor = Color.White,
                        testTag = "back_to_hub_button",
                        onClick = onBackToHub
                    )
                }
            }

            VersionFooter()
        }
    }
}

@Composable
private fun TactileBackButton(onClick: () -> Unit) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val pressOffset by animateDpAsState(
        targetValue = if (isPressed) 4.dp else 0.dp,
        animationSpec = tween(70),
        label = "back_3d"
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
                .testTag("game_back_button")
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
private fun TactileLevelButton(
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
        label = "lvl_3d_$testTag"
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
private fun WinConfettiOverlay(modifier: Modifier = Modifier) {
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
        label = "win_confetti"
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
