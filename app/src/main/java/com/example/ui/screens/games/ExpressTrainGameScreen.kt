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
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DirectionsTransit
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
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
import com.example.ui.theme.WrongCoral
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

private data class TrainQuestion(
    val word: WordItem,
    val shownText: String,
    val isShownCorrect: Boolean
)

private enum class TrainStatus {
    IDLE,
    PASS,
    STOP
}

@Composable
fun ExpressTrainGameScreen(
    onBack: () -> Unit,
    getSmartWords: (count: Int, levelFilter: Int?) -> List<WordItem>,
    onRecordResult: (wordId: Int, isCorrect: Boolean, starsEarned: Int) -> Unit,
    onPlaySound: (SoundType) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedLevel by remember { mutableStateOf<Int?>(null) }
    var questions by remember { mutableStateOf<List<TrainQuestion>>(emptyList()) }
    var currentIndex by remember { mutableIntStateOf(0) }
    var userAnswered by remember { mutableStateOf<Boolean?>(null) }
    var trainStatus by remember { mutableStateOf(TrainStatus.IDLE) }
    var streak by remember { mutableIntStateOf(0) }
    var sessionStars by remember { mutableIntStateOf(0) }
    var correctCount by remember { mutableIntStateOf(0) }
    var isFinished by remember { mutableStateOf(false) }

    var modalOpen by remember { mutableStateOf(false) }
    var modalIsCorrect by remember { mutableStateOf(false) }
    var modalEarnedStars by remember { mutableIntStateOf(0) }

    fun startLevel(levelFilter: Int?) {
        onPlaySound(SoundType.POP)
        val selected = getSmartWords(12, levelFilter).ifEmpty { WordsData.words.shuffled().take(12) }
        val built = selected.map { w ->
            val showRight = Random.nextBoolean()
            TrainQuestion(
                word = w,
                shownText = if (showRight) w.correct else w.wrong,
                isShownCorrect = showRight
            )
        }
        selectedLevel = levelFilter ?: 0
        questions = built
        currentIndex = 0
        userAnswered = null
        trainStatus = TrainStatus.IDLE
        streak = 0
        sessionStars = 0
        correctCount = 0
        isFinished = false
        modalOpen = false
    }

    LaunchedEffect(userAnswered) {
        val claimed = userAnswered ?: return@LaunchedEffect
        val currentQ = questions.getOrNull(currentIndex) ?: return@LaunchedEffect
        val isPlayerRight = (claimed == currentQ.isShownCorrect)
        delay(450L)
        modalIsCorrect = isPlayerRight
        modalEarnedStars = if (isPlayerRight) {
            if (streak >= 3) 2 else 1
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
                TrainLevelSelectView(
                    onBack = {
                        onPlaySound(SoundType.POP)
                        onBack()
                    },
                    onSelectLevel = { startLevel(it) }
                )
            }

            isFinished -> {
                TrainCelebrationView(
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
                val currentQ = questions.getOrNull(currentIndex)
                if (currentQ != null) {
                    TrainGameplayView(
                        currentIndex = currentIndex,
                        totalQuestions = questions.size,
                        sessionStars = sessionStars,
                        streak = streak,
                        question = currentQ,
                        trainStatus = trainStatus,
                        buttonsEnabled = userAnswered == null,
                        onBackToLevels = {
                            onPlaySound(SoundType.POP)
                            selectedLevel = null
                        },
                        onChoice = { claimedCorrect ->
                            if (modalOpen || userAnswered != null) return@TrainGameplayView
                            userAnswered = claimedCorrect
                            val isPlayerRight = claimedCorrect == currentQ.isShownCorrect
                            if (isPlayerRight) {
                                trainStatus = TrainStatus.PASS
                                val nextStreak = streak + 1
                                val earned = if (nextStreak >= 3) 2 else 1
                                streak = nextStreak
                                sessionStars += earned
                                correctCount += 1
                                onPlaySound(SoundType.DING_DONG)
                                onRecordResult(currentQ.word.id, true, earned)
                            } else {
                                trainStatus = TrainStatus.STOP
                                streak = 0
                                onPlaySound(SoundType.BOING)
                                onRecordResult(currentQ.word.id, false, 0)
                            }
                        }
                    )

                    FeedbackModal(
                        isOpen = modalOpen,
                        isCorrect = modalIsCorrect,
                        wrongWord = currentQ.word.wrong,
                        correctWord = currentQ.word.correct,
                        tip = currentQ.word.tip,
                        earnedStars = modalEarnedStars,
                        onContinue = {
                            modalOpen = false
                            userAnswered = null
                            trainStatus = TrainStatus.IDLE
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
private fun TrainLevelSelectView(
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
                TrainTactileBackButton(onClick = onBack)
                Column {
                    Text(
                        text = "Hızlı Tren",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "Doğru mu, yanlış mı? Makası çevir!",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        item {
            Surface(
                shape = RoundedCornerShape(28.dp),
                color = Color.Transparent,
                border = BorderStroke(2.dp, Color(0xFF5EEAD4)),
                shadowElevation = 4.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            brush = Brush.verticalGradient(
                                colors = listOf(Color(0xFFCCFBF1), Color(0xFFD1FAE5))
                            )
                        )
                        .padding(22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(text = "🚂 🚃 🚃", fontSize = 40.sp)
                    Text(
                        text = "Kelime Ekspresi Geliyor!",
                        style = MaterialTheme.typography.headlineSmall,
                        color = Color(0xFF134E4A),
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "Vagonun üzerindeki kelime doğru yazıldıysa DOĞRU, hatalıysa YANLIŞ butonuna bas!",
                        style = MaterialTheme.typography.bodyLarge,
                        color = Color(0xFF115E59),
                        textAlign = TextAlign.Center
                    )
                }
            }
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                TrainTactileButton(
                    title = "🚉 1. Seviye (Yavaş Hat)",
                    badge = "12 Vagon",
                    topColor = Color(0xFF14B8A6),
                    bottomColor = Color(0xFF0F766E),
                    badgeBg = Color(0xFF0F766E).copy(alpha = 0.6f),
                    textColor = Color.White,
                    testTag = "train_level_1",
                    onClick = { onSelectLevel(1) }
                )

                TrainTactileButton(
                    title = "🚄 2. Seviye (Hızlı Hat)",
                    badge = "Orta",
                    topColor = Color(0xFF0891B2),
                    bottomColor = Color(0xFF155E75),
                    badgeBg = Color(0xFF155E75).copy(alpha = 0.6f),
                    textColor = Color.White,
                    testTag = "train_level_2",
                    onClick = { onSelectLevel(2) }
                )

                TrainTactileButton(
                    title = "⚡ 3. Seviye (Süper Ekspres)",
                    badge = "Zor",
                    topColor = Color(0xFF059669),
                    bottomColor = Color(0xFF065F46),
                    badgeBg = Color(0xFF065F46).copy(alpha = 0.6f),
                    textColor = Color.White,
                    testTag = "train_level_3",
                    onClick = { onSelectLevel(3) }
                )

                TrainTactileButton(
                    title = "🎲 Karışık Sefer",
                    badge = "Tüm Kelimeler",
                    topColor = Color(0xFFFBBF24),
                    bottomColor = Color(0xFFD97706),
                    badgeBg = Color(0xFFB45309).copy(alpha = 0.25f),
                    textColor = Color(0xFF451A03),
                    testTag = "train_level_all",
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
private fun TrainGameplayView(
    currentIndex: Int,
    totalQuestions: Int,
    sessionStars: Int,
    streak: Int,
    question: TrainQuestion,
    trainStatus: TrainStatus,
    buttonsEnabled: Boolean,
    onBackToLevels: () -> Unit,
    onChoice: (Boolean) -> Unit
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
                TrainTactileBackButton(onClick = onBackToLevels)

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Vagon ${currentIndex + 1} / $totalQuestions",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onBackground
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
                        color = Color(0xFF14B8A6),
                        trackColor = Color.White,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(5.dp))
                    )
                }
            }
        }

        // Train Wagon Stage Card
        item {
            TrainWagonCard(
                shownText = question.shownText,
                trainStatus = trainStatus
            )
        }

        // Big DOĞRU / YANLIŞ Track Switch Buttons
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                TrainSwitchButton(
                    label = "DOĞRU",
                    icon = Icons.Rounded.CheckCircle,
                    topColor = CorrectGreen,
                    bottomColor = CorrectGreenDark,
                    enabled = buttonsEnabled,
                    testTag = "train_choice_true",
                    onClick = { onChoice(true) },
                    modifier = Modifier.weight(1f)
                )

                TrainSwitchButton(
                    label = "YANLIŞ",
                    icon = Icons.Rounded.Cancel,
                    topColor = WrongCoral,
                    bottomColor = Color(0xFF9F1239),
                    enabled = buttonsEnabled,
                    testTag = "train_choice_false",
                    onClick = { onChoice(false) },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            VersionFooter()
        }
    }
}

@Composable
private fun TrainWagonCard(
    shownText: String,
    trainStatus: TrainStatus
) {
    val wagonBorder by animateColorAsState(
        targetValue = when (trainStatus) {
            TrainStatus.PASS -> CorrectGreen
            TrainStatus.STOP -> WrongCoral
            TrainStatus.IDLE -> AmberTertiary
        },
        animationSpec = tween(250),
        label = "wagon_border"
    )
    val wagonScale by animateFloatAsState(
        targetValue = if (trainStatus == TrainStatus.PASS) 1.04f else 1f,
        animationSpec = tween(250),
        label = "wagon_scale"
    )

    Surface(
        shape = RoundedCornerShape(30.dp),
        color = Color.Transparent,
        border = BorderStroke(2.5.dp, Color(0xFF5EEAD4)),
        shadowElevation = 5.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(Color(0xFF0F766E), Color(0xFF134E4A))
                    )
                )
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = Color(0xFF115E59)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DirectionsTransit,
                        contentDescription = null,
                        tint = Color(0xFF5EEAD4),
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "BU KELİME DOĞRU MU YAZILMIŞ?",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                        color = Color(0xFFCCFBF1)
                    )
                }
            }

            // Inner Wagon Card
            Surface(
                shape = RoundedCornerShape(26.dp),
                color = Color.White,
                border = BorderStroke(4.dp, wagonBorder),
                shadowElevation = 6.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .graphicsLayer(scaleX = wagonScale, scaleY = wagonScale)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 26.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(text = "🚃", fontSize = 42.sp)
                    Text(
                        text = shownText,
                        style = MaterialTheme.typography.displaySmall.copy(
                            fontSize = 32.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = Color(0xFF0F172A),
                        textAlign = TextAlign.Center
                    )
                }
            }

            // Decorative Railway Track
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(22.dp)
            ) {
                val topY = 5.dp.toPx()
                val bottomY = 17.dp.toPx()
                val sleeperCount = 10
                val step = size.width / sleeperCount

                for (i in 0 until sleeperCount) {
                    val x = (i + 0.5f) * step
                    drawLine(
                        color = Color(0xFF99F6E4).copy(alpha = 0.65f),
                        start = Offset(x, 0f),
                        end = Offset(x, size.height),
                        strokeWidth = 5.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                }

                drawLine(
                    color = Color(0xFF5EEAD4),
                    start = Offset(0f, topY),
                    end = Offset(size.width, topY),
                    strokeWidth = 3.dp.toPx(),
                    cap = StrokeCap.Round
                )
                drawLine(
                    color = Color(0xFF5EEAD4),
                    start = Offset(0f, bottomY),
                    end = Offset(size.width, bottomY),
                    strokeWidth = 3.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }
        }
    }
}

@Composable
private fun TrainSwitchButton(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    topColor: Color,
    bottomColor: Color,
    enabled: Boolean,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val pressOffset by animateDpAsState(
        targetValue = if (isPressed) 5.dp else 0.dp,
        animationSpec = tween(70),
        label = "switch_3d_$testTag"
    )

    Box(
        modifier = modifier.heightIn(min = 96.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(26.dp),
            color = bottomColor,
            modifier = Modifier
                .fillMaxWidth()
                .height(96.dp)
                .padding(top = 7.dp)
        ) {}

        Surface(
            shape = RoundedCornerShape(26.dp),
            color = topColor,
            border = BorderStroke(2.dp, bottomColor),
            modifier = Modifier
                .fillMaxWidth()
                .height(89.dp)
                .offset(y = pressOffset)
                .clip(RoundedCornerShape(26.dp))
                .clickable(
                    enabled = enabled,
                    interactionSource = interactionSource,
                    indication = ripple(),
                    onClick = onClick
                )
                .testTag(testTag)
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(32.dp)
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = label,
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = Color.White
                )
            }
        }
    }
}

@Composable
private fun TrainCelebrationView(
    totalQuestions: Int,
    correctCount: Int,
    sessionStars: Int,
    onReplay: () -> Unit,
    onBackToHub: () -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "train_trophy")
    val bounceOffset by infiniteTransition.animateFloat(
        initialValue = -4f,
        targetValue = 4f,
        animationSpec = infiniteRepeatable(
            animation = tween(600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "train_trophy_y"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        TrainConfettiOverlay(modifier = Modifier.fillMaxSize())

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
                border = BorderStroke(3.dp, Color(0xFF5EEAD4)),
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
                        color = Color(0xFFCCFBF1),
                        border = BorderStroke(3.dp, Color(0xFF14B8A6)),
                        modifier = Modifier
                            .size(84.dp)
                            .offset(y = bounceOffset.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.EmojiEvents,
                                contentDescription = "Kupa",
                                tint = Color(0xFF0D9488),
                                modifier = Modifier.size(46.dp)
                            )
                        }
                    }

                    Text(
                        text = "Harika Makinist!",
                        style = MaterialTheme.typography.displaySmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center
                    )

                    Text(
                        text = "$totalQuestions vagonun $correctCount tanesini doğru yöne gönderdin!",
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

                    TrainTactileButton(
                        title = "Yeni Sefer Başlat",
                        badge = "Tekrar Oyna",
                        topColor = Color(0xFF0D9488),
                        bottomColor = Color(0xFF115E59),
                        badgeBg = Color.White.copy(alpha = 0.22f),
                        textColor = Color.White,
                        icon = Icons.Rounded.Refresh,
                        testTag = "train_replay_button",
                        onClick = onReplay
                    )

                    TrainTactileButton(
                        title = "Oyunlara Dön",
                        badge = "Ana Menü",
                        topColor = Color(0xFFF1F5F9),
                        bottomColor = Color(0xFFCBD5E1),
                        badgeBg = Color(0xFFE2E8F0),
                        textColor = Color(0xFF334155),
                        testTag = "train_back_hub_button",
                        onClick = onBackToHub
                    )
                }
            }

            VersionFooter()
        }
    }
}

@Composable
private fun TrainTactileBackButton(onClick: () -> Unit) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val pressOffset by animateDpAsState(
        targetValue = if (isPressed) 4.dp else 0.dp,
        animationSpec = tween(70),
        label = "train_back_3d"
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
                .testTag("train_back_button")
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
private fun TrainTactileButton(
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
        label = "train_btn_$testTag"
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
private fun TrainConfettiOverlay(modifier: Modifier = Modifier) {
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
        label = "train_win_confetti"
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
