package com.example.ui.screens.games

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.RocketLaunch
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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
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

private data class MeteorOption(
    val id: String,
    val text: String,
    val isCorrect: Boolean
)

private fun makeSpaceVariant(word: WordItem): String {
    val w = word.correct
    if (w.contains('ğ')) return w.replaceFirst('ğ', 'g')
    if (w.contains('ş')) return w.replaceFirst('ş', 's')
    if (w.contains('ç')) return w.replaceFirst('ç', 'c')
    if (w.contains('ı')) return w.replaceFirst('ı', 'i')
    if (w.contains('o')) return w.replaceFirst('o', 'u')
    if (w.contains(' ')) return w.replaceFirst(" ", "")
    return "${w}k"
}

private fun buildSpaceOptions(word: WordItem, level: Int): List<MeteorOption> {
    val list = mutableListOf(
        MeteorOption(id = "correct", text = word.correct, isCorrect = true),
        MeteorOption(id = "wrong-1", text = word.wrong, isCorrect = false)
    )
    if (level == 2 || level == 3 || level == 0) {
        val extra = makeSpaceVariant(word)
        if (extra != word.correct && extra != word.wrong) {
            list.add(MeteorOption(id = "wrong-2", text = extra, isCorrect = false))
        }
    }
    return list.shuffled()
}

@Composable
fun SpaceBridgeGameScreen(
    onBack: () -> Unit,
    getSmartWords: (count: Int, levelFilter: Int?) -> List<WordItem>,
    onRecordResult: (wordId: Int, isCorrect: Boolean, starsEarned: Int) -> Unit,
    onPlaySound: (SoundType) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedLevel by remember { mutableStateOf<Int?>(null) }
    var questions by remember { mutableStateOf<List<WordItem>>(emptyList()) }
    var currentIndex by remember { mutableIntStateOf(0) }
    var options by remember { mutableStateOf<List<MeteorOption>>(emptyList()) }
    var pickedOption by remember { mutableStateOf<MeteorOption?>(null) }
    var bridgeActive by remember { mutableStateOf(false) }
    var streak by remember { mutableIntStateOf(0) }
    var sessionStars by remember { mutableIntStateOf(0) }
    var correctCount by remember { mutableIntStateOf(0) }
    var isFinished by remember { mutableStateOf(false) }

    var modalOpen by remember { mutableStateOf(false) }
    var modalIsCorrect by remember { mutableStateOf(false) }
    var modalEarnedStars by remember { mutableIntStateOf(0) }

    fun startLevel(levelFilter: Int?) {
        onPlaySound(SoundType.POP)
        val selected = getSmartWords(10, levelFilter).ifEmpty { WordsData.words.shuffled().take(10) }
        val normalized = levelFilter ?: 0
        selectedLevel = normalized
        questions = selected
        currentIndex = 0
        streak = 0
        sessionStars = 0
        correctCount = 0
        isFinished = false
        pickedOption = null
        bridgeActive = false
        modalOpen = false
        options = buildSpaceOptions(selected.first(), normalized)
    }

    LaunchedEffect(pickedOption) {
        val tapped = pickedOption ?: return@LaunchedEffect
        delay(if (tapped.isCorrect) 550L else 450L)
        modalIsCorrect = tapped.isCorrect
        modalEarnedStars = if (tapped.isCorrect) {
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
                SpaceLevelSelectView(
                    onBack = {
                        onPlaySound(SoundType.POP)
                        onBack()
                    },
                    onSelectLevel = { startLevel(it) }
                )
            }

            isFinished -> {
                SpaceCelebrationView(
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
                    SpaceGameplayView(
                        currentIndex = currentIndex,
                        totalQuestions = questions.size,
                        sessionStars = sessionStars,
                        streak = streak,
                        bridgeActive = bridgeActive,
                        options = options,
                        pickedOptionId = pickedOption?.id,
                        onBackToLevels = {
                            onPlaySound(SoundType.POP)
                            selectedLevel = null
                        },
                        onOptionTap = { tapped ->
                            if (modalOpen || pickedOption != null) return@SpaceGameplayView
                            pickedOption = tapped
                            if (tapped.isCorrect) {
                                bridgeActive = true
                                val nextStreak = streak + 1
                                val earned = if (nextStreak >= 3) 2 else 1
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
                        wrongWord = if (!modalIsCorrect && pickedOption != null) {
                            pickedOption!!.text
                        } else {
                            currentWord.wrong
                        },
                        correctWord = currentWord.correct,
                        tip = currentWord.tip,
                        earnedStars = modalEarnedStars,
                        onContinue = {
                            modalOpen = false
                            pickedOption = null
                            bridgeActive = false
                            val nextIdx = currentIndex + 1
                            if (nextIdx >= questions.size) {
                                isFinished = true
                                onPlaySound(SoundType.LEVEL_COMPLETE)
                            } else {
                                currentIndex = nextIdx
                                options = buildSpaceOptions(questions[nextIdx], selectedLevel ?: 0)
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun SpaceLevelSelectView(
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
                SpaceTactileBackButton(onClick = onBack)
                Column {
                    Text(
                        text = "Uzay Köprüsü",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "Astronotu gezegene ulaştır!",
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
                border = BorderStroke(2.dp, Color(0xFF818CF8)),
                shadowElevation = 6.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            brush = Brush.verticalGradient(
                                colors = listOf(Color(0xFF312E81), Color(0xFF0F172A))
                            )
                        )
                        .padding(22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(text = "🧑‍🚀 🚀 🪐", fontSize = 40.sp)
                    Text(
                        text = "Uzay Görevi Başlıyor!",
                        style = MaterialTheme.typography.headlineSmall,
                        color = Color(0xFFFCD34D),
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "Doğru yazılı göktaşına dokunarak ışın köprüsünü kur ve astronotu karşıya geçir!",
                        style = MaterialTheme.typography.bodyLarge,
                        color = Color(0xFFE0E7FF),
                        textAlign = TextAlign.Center
                    )
                }
            }
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                SpaceTactileButton(
                    title = "🌙 1. Seviye (Ay Yürüyüşü)",
                    badge = "2 Taş",
                    topColor = Color(0xFF6366F1),
                    bottomColor = Color(0xFF3730A3),
                    badgeBg = Color(0xFF312E81).copy(alpha = 0.7f),
                    textColor = Color.White,
                    testTag = "space_level_1",
                    onClick = { onSelectLevel(1) }
                )

                SpaceTactileButton(
                    title = "🪐 2. Seviye (Satürn Halkası)",
                    badge = "3 Taş",
                    topColor = Color(0xFF8B5CF6),
                    bottomColor = Color(0xFF5B21B6),
                    badgeBg = Color(0xFF4C1D95).copy(alpha = 0.7f),
                    textColor = Color.White,
                    testTag = "space_level_2",
                    onClick = { onSelectLevel(2) }
                )

                SpaceTactileButton(
                    title = "🌌 3. Seviye (Galaksi Ustası)",
                    badge = "Zor Kelimeler",
                    topColor = Color(0xFFC026D3),
                    bottomColor = Color(0xFF701A75),
                    badgeBg = Color(0xFF701A75).copy(alpha = 0.75f),
                    textColor = Color.White,
                    testTag = "space_level_3",
                    onClick = { onSelectLevel(3) }
                )

                SpaceTactileButton(
                    title = "✨ Karışık Uzay Turu",
                    badge = "Tüm Kelimeler",
                    topColor = Color(0xFFFBBF24),
                    bottomColor = Color(0xFFD97706),
                    badgeBg = Color(0xFFB45309).copy(alpha = 0.25f),
                    textColor = Color(0xFF451A03),
                    testTag = "space_level_all",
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
private fun SpaceGameplayView(
    currentIndex: Int,
    totalQuestions: Int,
    sessionStars: Int,
    streak: Int,
    bridgeActive: Boolean,
    options: List<MeteorOption>,
    pickedOptionId: String?,
    onBackToLevels: () -> Unit,
    onOptionTap: (MeteorOption) -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 560.dp),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Top Status Bar
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SpaceTactileBackButton(onClick = onBackToLevels)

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
                            text = "Adım ${currentIndex + 1} / $totalQuestions",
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
                        color = SkySecondary,
                        trackColor = Color.White,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(5.dp))
                    )
                }
            }
        }

        // Cosmic Space Bridge Stage
        item {
            SpaceBridgeStageCard(bridgeActive = bridgeActive)
        }

        // Meteor Options
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                options.forEach { opt ->
                    val isPicked = pickedOptionId == opt.id
                    MeteorOptionButton(
                        option = opt,
                        isPicked = isPicked,
                        enabled = pickedOptionId == null,
                        onClick = { onOptionTap(opt) }
                    )
                }
            }
        }

        item {
            VersionFooter()
        }
    }
}

@Composable
private fun SpaceBridgeStageCard(bridgeActive: Boolean) {
    val bridgeProgress by animateFloatAsState(
        targetValue = if (bridgeActive) 1f else 0f,
        animationSpec = tween(durationMillis = 500, easing = FastOutSlowInEasing),
        label = "beam_bridge_progress"
    )
    val astronautScale by animateFloatAsState(
        targetValue = if (bridgeActive) 1.15f else 1f,
        animationSpec = tween(durationMillis = 450),
        label = "astronaut_scale"
    )

    val starTwinkle = rememberInfiniteTransition(label = "stars")
    val starAlpha by starTwinkle.animateFloat(
        initialValue = 0.35f,
        targetValue = 0.95f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "star_alpha"
    )

    Surface(
        shape = RoundedCornerShape(30.dp),
        color = Color.Transparent,
        border = BorderStroke(2.5.dp, Color(0xFF6366F1)),
        shadowElevation = 6.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(Color(0xFF1E1B4B), Color(0xFF0F172A))
                    )
                )
                .padding(18.dp)
        ) {
            // Twinkling Star Field
            Canvas(
                modifier = Modifier
                    .matchParentSize()
                    .alpha(starAlpha)
            ) {
                val starPoints = listOf(
                    0.12f to 0.18f, 0.28f to 0.35f, 0.48f to 0.12f,
                    0.72f to 0.24f, 0.88f to 0.15f, 0.18f to 0.82f,
                    0.56f to 0.88f, 0.84f to 0.78f
                )
                starPoints.forEachIndexed { idx, (rx, ry) ->
                    drawCircle(
                        color = Color.White,
                        radius = (2f + (idx % 3)) * density,
                        center = Offset(size.width * rx, size.height * ry)
                    )
                }
            }

            Column(
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.RocketLaunch,
                            contentDescription = null,
                            tint = Color(0xFF38BDF8),
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "UZAY KÖPRÜSÜ",
                            style = MaterialTheme.typography.labelLarge,
                            color = Color(0xFF7DD3FC)
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFFF59E0B)
                    ) {
                        Text(
                            text = "DOĞRU TAŞI SEÇ!",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                            color = Color(0xFF451A03),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }

                // Planets + Beam Bridge + Animated Astronaut
                BoxWithConstraints(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(104.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    val planetSize = 62.dp
                    val travelDistance = (maxWidth - planetSize).coerceAtLeast(0.dp)
                    val astroX = travelDistance * bridgeProgress
                    val astroY = if (bridgeActive) (-8).dp else 0.dp

                    // Bridge Track & Active Beam
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 30.dp)
                            .height(12.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(Color.White.copy(alpha = 0.14f))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .fillMaxWidth(bridgeProgress)
                                .background(
                                    brush = Brush.horizontalGradient(
                                        colors = listOf(
                                            Color(0xFF22D3EE),
                                            Color(0xFF34D399),
                                            Color(0xFFFCD34D)
                                        )
                                    )
                                )
                        )
                    }

                    // Left Starting Planet
                    Surface(
                        shape = CircleShape,
                        color = Color(0xFF312E81),
                        border = BorderStroke(2.5.dp, Color(0xFF38BDF8)),
                        modifier = Modifier
                            .size(planetSize)
                            .align(Alignment.CenterStart)
                    ) {}

                    // Right Target Planet (Saturn)
                    Surface(
                        shape = CircleShape,
                        color = Color(0xFF4C1D95),
                        border = BorderStroke(2.5.dp, Color(0xFFFBBF24)),
                        modifier = Modifier
                            .size(planetSize)
                            .align(Alignment.CenterEnd)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(text = "🪐", fontSize = 30.sp)
                        }
                    }

                    // Moving Astronaut
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(planetSize)
                            .offset(x = astroX, y = astroY)
                            .graphicsLayer(scaleX = astronautScale, scaleY = astronautScale)
                    ) {
                        Text(text = "🧑‍🚀", fontSize = 32.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun MeteorOptionButton(
    option: MeteorOption,
    isPicked: Boolean,
    enabled: Boolean,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val pressOffset by animateDpAsState(
        targetValue = if (isPressed) 4.dp else 0.dp,
        animationSpec = tween(70),
        label = "meteor_press_${option.id}"
    )
    val scale by animateFloatAsState(
        targetValue = if (isPicked && option.isCorrect) 1.03f else 1f,
        animationSpec = tween(220),
        label = "meteor_scale_${option.id}"
    )

    val (topColor, bottomColor, borderColor) = when {
        isPicked && option.isCorrect -> Triple(CorrectGreen, Color(0xFF047857), Color(0xFF065F46))
        isPicked && !option.isCorrect -> Triple(WrongCoral, Color(0xFF9F1239), Color(0xFF881337))
        else -> Triple(Color(0xFF3730A3), Color(0xFF1E1B4B), Color(0xFF818CF8))
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(72.dp)
            .graphicsLayer(scaleX = scale, scaleY = scale)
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
            border = BorderStroke(2.dp, borderColor),
            modifier = Modifier
                .fillMaxWidth()
                .height(67.dp)
                .offset(y = pressOffset)
                .clip(RoundedCornerShape(22.dp))
                .clickable(
                    enabled = enabled,
                    interactionSource = interactionSource,
                    indication = ripple(),
                    onClick = onClick
                )
                .testTag("meteor_${option.id}")
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 20.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(text = "☄️", fontSize = 24.sp)
                Text(
                    text = option.text,
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 26.sp
                    ),
                    color = Color.White,
                    textAlign = TextAlign.Center
                )
                Icon(
                    imageVector = Icons.Rounded.AutoAwesome,
                    contentDescription = null,
                    tint = Color(0xFFFCD34D),
                    modifier = Modifier.size(22.dp)
                )
            }
        }
    }
}

@Composable
private fun SpaceCelebrationView(
    totalQuestions: Int,
    correctCount: Int,
    sessionStars: Int,
    onReplay: () -> Unit,
    onBackToHub: () -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "space_trophy")
    val bounceOffset by infiniteTransition.animateFloat(
        initialValue = -4f,
        targetValue = 4f,
        animationSpec = infiniteRepeatable(
            animation = tween(600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "space_trophy_y"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        SpaceConfettiOverlay(modifier = Modifier.fillMaxSize())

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
                border = BorderStroke(3.dp, Color(0xFF818CF8)),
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
                        color = Color(0xFFE0E7FF),
                        border = BorderStroke(3.dp, IndigoPrimary),
                        modifier = Modifier
                            .size(84.dp)
                            .offset(y = bounceOffset.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.EmojiEvents,
                                contentDescription = "Kupa",
                                tint = IndigoPrimary,
                                modifier = Modifier.size(46.dp)
                            )
                        }
                    }

                    Text(
                        text = "Görev Tamamlandı!",
                        style = MaterialTheme.typography.displaySmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center
                    )

                    Text(
                        text = "$totalQuestions köprüden $correctCount tanesini başarıyla kurdun!",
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

                    SpaceTactileButton(
                        title = "Yeni Uzay Görevi",
                        badge = "Tekrar Oyna",
                        topColor = IndigoPrimary,
                        bottomColor = Color(0xFF312E81),
                        badgeBg = Color.White.copy(alpha = 0.2f),
                        textColor = Color.White,
                        icon = Icons.Rounded.Refresh,
                        testTag = "space_replay_button",
                        onClick = onReplay
                    )

                    SpaceTactileButton(
                        title = "Oyunlara Dön",
                        badge = "Ana Menü",
                        topColor = Color(0xFFF1F5F9),
                        bottomColor = Color(0xFFCBD5E1),
                        badgeBg = Color(0xFFE2E8F0),
                        textColor = Color(0xFF334155),
                        testTag = "space_back_hub_button",
                        onClick = onBackToHub
                    )
                }
            }

            VersionFooter()
        }
    }
}

@Composable
private fun SpaceTactileBackButton(onClick: () -> Unit) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val pressOffset by animateDpAsState(
        targetValue = if (isPressed) 4.dp else 0.dp,
        animationSpec = tween(70),
        label = "space_back_3d"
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
                .testTag("space_back_button")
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
private fun SpaceTactileButton(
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
        label = "space_btn_$testTag"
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
private fun SpaceConfettiOverlay(modifier: Modifier = Modifier) {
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
        label = "space_win_confetti"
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
