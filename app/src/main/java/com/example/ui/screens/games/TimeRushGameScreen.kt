package com.example.ui.screens.games

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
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
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import com.example.ui.screens.LocalAppDesignPalette
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.WordsData
import com.example.model.SoundType
import com.example.model.WordItem
import com.example.ui.components.VersionFooter
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.AmberOnContainer
import com.example.ui.theme.AmberTertiary
import com.example.ui.theme.CorrectGreen
import com.example.ui.theme.CorrectGreenBg
import com.example.ui.theme.CorrectGreenDark
import com.example.ui.theme.IndigoPrimary
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.PinkAccent
import com.example.ui.theme.SkySecondary
import com.example.ui.theme.StreakOrange
import com.example.ui.theme.StreakOrangeBg
import com.example.ui.theme.VioletAccent
import com.example.ui.theme.WrongCoral
import com.example.ui.theme.WrongCoralBg
import com.example.ui.theme.WrongCoralDark
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

private data class TimeRushOption(
    val text: String,
    val isCorrect: Boolean
)

private data class TimeRushFlash(
    val text: String,
    val isGood: Boolean
)

@Composable
fun TimeRushGameScreen(
    onBack: () -> Unit,
    getSmartWords: (count: Int, levelFilter: Int?) -> List<WordItem>,
    onRecordResult: (wordId: Int, isCorrect: Boolean, starsEarned: Int) -> Unit,
    onPlaySound: (SoundType) -> Unit,
    modifier: Modifier = Modifier,
    allWords: List<WordItem> = WordsData.words
) {
    var selectedDuration by remember { mutableStateOf<Int?>(null) }
    var sessionSeed by remember { mutableIntStateOf(0) }
    var timeLeft by remember { mutableIntStateOf(60) }
    var pool by remember { mutableStateOf<List<WordItem>>(emptyList()) }
    var currentIndex by remember { mutableIntStateOf(0) }
    var options by remember { mutableStateOf<List<TimeRushOption>>(emptyList()) }
    var streak by remember { mutableIntStateOf(0) }
    var correctCount by remember { mutableIntStateOf(0) }
    var sessionStars by remember { mutableIntStateOf(0) }
    var flashMessage by remember { mutableStateOf<TimeRushFlash?>(null) }
    var isFinished by remember { mutableStateOf(false) }

    fun buildTurn(word: WordItem): List<TimeRushOption> {
        return listOf(
            TimeRushOption(text = word.correct, isCorrect = true),
            TimeRushOption(text = word.wrong, isCorrect = false)
        ).shuffled()
    }

    fun startGame(duration: Int) {
        onPlaySound(SoundType.POP)
        val selected = getSmartWords(50, null).ifEmpty {
            allWords.shuffled().take(50)
        }
        selectedDuration = duration
        sessionSeed += 1
        timeLeft = duration
        pool = selected
        currentIndex = 0
        streak = 0
        correctCount = 0
        sessionStars = 0
        flashMessage = null
        isFinished = false
        options = if (selected.isNotEmpty()) buildTurn(selected[0]) else emptyList()
    }

    LaunchedEffect(selectedDuration, isFinished, sessionSeed) {
        if (selectedDuration == null || isFinished) return@LaunchedEffect
        while (isActive && timeLeft > 0) {
            delay(1000L)
            val next = (timeLeft - 1).coerceAtLeast(0)
            timeLeft = next
            if (next == 0) {
                isFinished = true
                onPlaySound(SoundType.LEVEL_COMPLETE)
                break
            }
        }
    }

    fun handleAnswer(isCorrect: Boolean) {
        if (isFinished || pool.isEmpty()) return
        val currentWord = pool[currentIndex % pool.size]

        if (isCorrect) {
            val nextStreak = streak + 1
            val earned = if (nextStreak >= 5) 6 else 3
            streak = nextStreak
            correctCount += 1
            sessionStars += earned
            onPlaySound(SoundType.DING_DONG)
            onRecordResult(currentWord.id, true, earned)
            flashMessage = TimeRushFlash(
                text = "Harika! +$earned Yıldız (${currentWord.correct})",
                isGood = true
            )
        } else {
            streak = 0
            onPlaySound(SoundType.BOING)
            onRecordResult(currentWord.id, false, 0)
            flashMessage = TimeRushFlash(
                text = "Doğrusu: ${currentWord.correct}",
                isGood = false
            )
        }

        val nextIdx = currentIndex + 1
        currentIndex = nextIdx
        options = buildTurn(pool[nextIdx % pool.size])
    }

    BackHandler {
        if (selectedDuration != null) {
            onPlaySound(SoundType.POP)
            selectedDuration = null
            isFinished = false
            flashMessage = null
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
            selectedDuration == null -> {
                TimeRushDurationSelectView(
                    onBack = {
                        onPlaySound(SoundType.POP)
                        onBack()
                    },
                    onSelectDuration = { startGame(it) }
                )
            }

            isFinished -> {
                TimeRushCelebrationView(
                    durationSeconds = selectedDuration ?: 60,
                    correctCount = correctCount,
                    sessionStars = sessionStars,
                    onReplay = { startGame(selectedDuration ?: 60) },
                    onBackToHub = {
                        onPlaySound(SoundType.POP)
                        onBack()
                    }
                )
            }

            else -> {
                TimeRushGameplayView(
                    totalDuration = selectedDuration ?: 60,
                    timeLeft = timeLeft,
                    streak = streak,
                    sessionStars = sessionStars,
                    flashMessage = flashMessage,
                    options = options,
                    onBackToDurations = {
                        onPlaySound(SoundType.POP)
                        selectedDuration = null
                        flashMessage = null
                    },
                    onAnswer = { handleAnswer(it) }
                )
            }
        }
    }
}

@Composable
private fun TimeRushDurationSelectView(
    onBack: () -> Unit,
    onSelectDuration: (Int) -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 600.dp),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                TimeRushTactileBackButton(
                    testTag = "timerush_back_button",
                    onClick = onBack
                )
                val isDarkTheme = LocalAppDesignPalette.current.isDarkTheme
                Column {
                    Text(
                        text = "Zaman Yarışı",
                        style = MaterialTheme.typography.headlineSmall,
                        color = if (isDarkTheme) Color.White else InkPrimary
                    )
                    Text(
                        text = "Süre bitmeden hazineyi topla!",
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
                border = BorderStroke(2.dp, Color(0xFFF59E0B)),
                shadowElevation = 4.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            brush = Brush.verticalGradient(
                                colors = listOf(Color(0xFFFEF3C7), Color(0xFFFDE68A))
                            )
                        )
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    TreasureGemArtwork(modifier = Modifier.size(84.dp))
                    Text(
                        text = "Hazine Avı Başlıyor!",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                        color = AmberOnContainer,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "Süre bitene kadar doğru yazılı kelimelere hızla dokun ve yıldızları topla! 5 seri yakalarsan her doğru +2 yıldız kazandırır.",
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                        color = Color(0xFF92400E),
                        textAlign = TextAlign.Center
                    )
                }
            }
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                TimeRushTactileButton(
                    title = "Hızlı Tur (45 Saniye)",
                    badge = "Isınma",
                    topColor = Color(0xFFFBBF24),
                    bottomColor = Color(0xFFD97706),
                    badgeBg = Color(0xFF92400E).copy(alpha = 0.16f),
                    textColor = Color(0xFF451A03),
                    icon = Icons.Rounded.Bolt,
                    testTag = "timerush_duration_45",
                    onClick = { onSelectDuration(45) }
                )

                TimeRushTactileButton(
                    title = "Klasik Yarış (60 Saniye)",
                    badge = "1 Dakika",
                    topColor = Color(0xFFF97316),
                    bottomColor = Color(0xFFC2410C),
                    badgeBg = Color.White.copy(alpha = 0.22f),
                    textColor = Color.White,
                    icon = Icons.Rounded.LocalFireDepartment,
                    testTag = "timerush_duration_60",
                    onClick = { onSelectDuration(60) }
                )

                TimeRushTactileButton(
                    title = "Süper Maraton (90 Saniye)",
                    badge = "Rekor Modu",
                    topColor = Color(0xFFF43F5E),
                    bottomColor = Color(0xFFBE123C),
                    badgeBg = Color.White.copy(alpha = 0.22f),
                    textColor = Color.White,
                    icon = Icons.Rounded.EmojiEvents,
                    testTag = "timerush_duration_90",
                    onClick = { onSelectDuration(90) }
                )
            }
        }

        item {
            VersionFooter()
        }
    }
}

@Composable
private fun TimeRushGameplayView(
    totalDuration: Int,
    timeLeft: Int,
    streak: Int,
    sessionStars: Int,
    flashMessage: TimeRushFlash?,
    options: List<TimeRushOption>,
    onBackToDurations: () -> Unit,
    onAnswer: (Boolean) -> Unit
) {
    val isUrgent = timeLeft <= 10
    val infiniteTransition = rememberInfiniteTransition(label = "urgent_pulse")
    val urgentScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = if (isUrgent) 1.07f else 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(420, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "urgent_timer_scale"
    )

    val timerBg by animateColorAsState(
        targetValue = if (isUrgent) WrongCoralBg else AmberContainer,
        animationSpec = tween(250),
        label = "timer_bg"
    )
    val timerBorder by animateColorAsState(
        targetValue = if (isUrgent) WrongCoral else AmberTertiary,
        animationSpec = tween(250),
        label = "timer_border"
    )
    val timerInk by animateColorAsState(
        targetValue = if (isUrgent) WrongCoralDark else AmberOnContainer,
        animationSpec = tween(250),
        label = "timer_ink"
    )

    val progressTarget = if (totalDuration > 0) {
        (timeLeft.toFloat() / totalDuration.toFloat()).coerceIn(0f, 1f)
    } else 0f
    val animatedProgress by animateFloatAsState(
        targetValue = progressTarget,
        animationSpec = tween(350),
        label = "timer_progress"
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 600.dp),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = Color.White.copy(alpha = 0.96f),
                border = BorderStroke(2.dp, Color(0xFFFDE68A)),
                shadowElevation = 3.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TimeRushTactileBackButton(
                            testTag = "timerush_gameplay_back_button",
                            onClick = onBackToDurations,
                            compact = true
                        )

                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = timerBg,
                            border = BorderStroke(2.dp, timerBorder),
                            modifier = Modifier
                                .scale(if (isUrgent) urgentScale else 1f)
                                .testTag("timerush_countdown_pill")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Timer,
                                    contentDescription = "Kalan süre",
                                    tint = timerInk,
                                    modifier = Modifier.size(22.dp)
                                )
                                Text(
                                    text = "$timeLeft sn",
                                    style = MaterialTheme.typography.titleLarge.copy(
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 20.sp
                                    ),
                                    color = timerInk
                                )
                            }
                        }

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (streak >= 2) {
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = StreakOrangeBg,
                                    border = BorderStroke(1.5.dp, StreakOrange)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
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
                                            style = MaterialTheme.typography.labelLarge.copy(
                                                fontWeight = FontWeight.ExtraBold
                                            ),
                                            color = Color(0xFF9A3412)
                                        )
                                    }
                                }
                            }

                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = CorrectGreenBg,
                                border = BorderStroke(1.5.dp, CorrectGreen)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Star,
                                        contentDescription = "Oturum yıldızı",
                                        tint = AmberTertiary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = "$sessionStars",
                                        style = MaterialTheme.typography.labelLarge.copy(
                                            fontWeight = FontWeight.ExtraBold
                                        ),
                                        color = CorrectGreenDark
                                    )
                                }
                            }
                        }
                    }

                    LinearProgressIndicator(
                        progress = { animatedProgress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(8.dp)),
                        color = if (isUrgent) WrongCoral else AmberTertiary,
                        trackColor = Color(0xFFFEF3C7),
                        strokeCap = StrokeCap.Round
                    )
                }
            }
        }

        item {
            AnimatedVisibility(
                visible = flashMessage != null,
                enter = fadeIn(tween(150)),
                exit = fadeOut(tween(150))
            ) {
                val msg = flashMessage
                if (msg != null) {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = if (msg.isGood) CorrectGreenBg else WrongCoralBg,
                        border = BorderStroke(2.dp, if (msg.isGood) CorrectGreen else WrongCoral),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("timerush_flash_banner")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 11.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = if (msg.isGood) Icons.Rounded.CheckCircle else Icons.Rounded.Info,
                                contentDescription = null,
                                tint = if (msg.isGood) CorrectGreenDark else WrongCoralDark,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = msg.text,
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontWeight = FontWeight.ExtraBold
                                ),
                                color = if (msg.isGood) CorrectGreenDark else WrongCoralDark,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }
        }

        item {
            Surface(
                shape = RoundedCornerShape(28.dp),
                color = Color.White.copy(alpha = 0.96f),
                border = BorderStroke(2.dp, Color(0xFFFDE68A)),
                shadowElevation = 5.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = VioletAccent.copy(alpha = 0.12f),
                        border = BorderStroke(1.dp, VioletAccent.copy(alpha = 0.35f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                tint = VioletAccent,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "DOĞRU YAZILANI HIZLA SEÇ!",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    letterSpacing = 0.6.sp
                                ),
                                color = VioletAccent
                            )
                        }
                    }

                    options.forEachIndexed { idx, opt ->
                        TimeRushWordOptionButton(
                            text = opt.text,
                            testTag = "timerush_option_$idx",
                            onClick = { onAnswer(opt.isCorrect) }
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = AmberContainer.copy(alpha = 0.7f)
                    ) {
                        Text(
                            text = if (streak >= 5) {
                                "Süper Seri Aktif! Her doğru cevap +2 Yıldız!"
                            } else {
                                "İpucu: Arka arkaya 5 doğru yaparsan +2 Yıldız kazanırsın!"
                            },
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.Bold
                            ),
                            color = AmberOnContainer,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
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
private fun TimeRushWordOptionButton(
    text: String,
    testTag: String,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val pressOffset by animateDpAsState(
        targetValue = if (isPressed) 5.dp else 0.dp,
        animationSpec = tween(60),
        label = "tr_opt_3d_$testTag"
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 84.dp)
            .height(84.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = Color(0xFFF59E0B),
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 6.dp)
        ) {}

        Surface(
            shape = RoundedCornerShape(24.dp),
            color = if (isPressed) Color(0xFFFEF3C7) else Color.White,
            border = BorderStroke(2.5.dp, Color(0xFFFCD34D)),
            modifier = Modifier
                .fillMaxWidth()
                .height(78.dp)
                .offset(y = pressOffset)
                .clip(RoundedCornerShape(24.dp))
                .clickable(
                    interactionSource = interactionSource,
                    indication = ripple(),
                    onClick = onClick
                )
                .testTag(testTag)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp)
            ) {
                Text(
                    text = text,
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 28.sp
                    ),
                    color = InkPrimary,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun TimeRushCelebrationView(
    durationSeconds: Int,
    correctCount: Int,
    sessionStars: Int,
    onReplay: () -> Unit,
    onBackToHub: () -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "tr_trophy_bounce")
    val trophyOffset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = -10f,
        animationSpec = infiniteRepeatable(
            animation = tween(700, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "tr_trophy_offset"
    )

    Box(modifier = Modifier.fillMaxSize()) {
        TimeRushConfettiOverlay(modifier = Modifier.fillMaxSize())

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 560.dp)
                .align(Alignment.TopCenter),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Surface(
                    shape = RoundedCornerShape(30.dp),
                    color = Color.White,
                    border = BorderStroke(3.dp, AmberTertiary),
                    shadowElevation = 8.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = AmberContainer,
                            border = BorderStroke(3.dp, AmberTertiary),
                            modifier = Modifier
                                .size(88.dp)
                                .offset(y = trophyOffset.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.EmojiEvents,
                                    contentDescription = "Kupa",
                                    tint = Color(0xFFD97706),
                                    modifier = Modifier.size(48.dp)
                                )
                            }
                        }

                        Text(
                            text = "Süre Doldu!",
                            style = MaterialTheme.typography.headlineMedium.copy(
                                fontWeight = FontWeight.ExtraBold
                            ),
                            color = InkPrimary,
                            textAlign = TextAlign.Center
                        )

                        Text(
                            text = "$durationSeconds saniyede tam $correctCount kelimeyi doğru yakaladın!",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold
                            ),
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
                                    modifier = Modifier.size(34.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "+$sessionStars Yıldız",
                                    style = MaterialTheme.typography.headlineMedium.copy(
                                        fontWeight = FontWeight.ExtraBold
                                    ),
                                    color = AmberOnContainer
                                )
                            }
                        }

                        TimeRushTactileButton(
                            title = "Rekoru Kır!",
                            badge = "Tekrar Oyna",
                            topColor = AmberTertiary,
                            bottomColor = Color(0xFFB45309),
                            badgeBg = Color.White.copy(alpha = 0.24f),
                            textColor = Color.White,
                            icon = Icons.Rounded.Refresh,
                            testTag = "timerush_replay_button",
                            onClick = onReplay
                        )

                        TimeRushTactileButton(
                            title = "Oyunlara Dön",
                            badge = "Ana Menü",
                            topColor = Color(0xFFF1F5F9),
                            bottomColor = Color(0xFFCBD5E1),
                            badgeBg = Color(0xFFE2E8F0),
                            textColor = Color(0xFF334155),
                            testTag = "timerush_back_hub_button",
                            onClick = onBackToHub
                        )
                    }
                }
            }

            item {
                VersionFooter()
            }
        }
    }
}

@Composable
private fun TreasureGemArtwork(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        // Glowing aura circle
        drawCircle(
            color = Color(0xFFF59E0B).copy(alpha = 0.2f),
            radius = w * 0.46f,
            center = Offset(w * 0.5f, h * 0.5f)
        )

        // Gem body (violet-cyan crystal)
        val gemPath = Path().apply {
            moveTo(w * 0.28f, h * 0.24f)
            lineTo(w * 0.72f, h * 0.24f)
            lineTo(w * 0.88f, h * 0.44f)
            lineTo(w * 0.50f, h * 0.84f)
            lineTo(w * 0.12f, h * 0.44f)
            close()
        }
        drawPath(
            path = gemPath,
            brush = Brush.linearGradient(
                colors = listOf(Color(0xFF38BDF8), Color(0xFF6366F1), Color(0xFF8B5CF6))
            )
        )

        // Top facet highlight
        val topFacet = Path().apply {
            moveTo(w * 0.28f, h * 0.24f)
            lineTo(w * 0.72f, h * 0.24f)
            lineTo(w * 0.60f, h * 0.44f)
            lineTo(w * 0.40f, h * 0.44f)
            close()
        }
        drawPath(
            path = topFacet,
            color = Color.White.copy(alpha = 0.45f)
        )

        // Center facet
        val centerFacet = Path().apply {
            moveTo(w * 0.40f, h * 0.44f)
            lineTo(w * 0.60f, h * 0.44f)
            lineTo(w * 0.50f, h * 0.84f)
            close()
        }
        drawPath(
            path = centerFacet,
            color = Color.White.copy(alpha = 0.22f)
        )

        // Small golden sparkles
        drawCircle(
            color = Color(0xFFFBBF24),
            radius = w * 0.055f,
            center = Offset(w * 0.16f, h * 0.22f)
        )
        drawCircle(
            color = Color(0xFFFBBF24),
            radius = w * 0.045f,
            center = Offset(w * 0.84f, h * 0.24f)
        )
    }
}

@Composable
private fun TimeRushTactileBackButton(
    testTag: String,
    onClick: () -> Unit,
    compact: Boolean = false
) {
    val boxSize = if (compact) 48.dp else 56.dp
    val faceHeight = if (compact) 44.dp else 52.dp
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val pressOffset by animateDpAsState(
        targetValue = if (isPressed) 4.dp else 0.dp,
        animationSpec = tween(70),
        label = "tr_back_3d_$testTag"
    )

    Box(modifier = Modifier.size(boxSize)) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = Color(0xFFCBD5E1),
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 4.dp)
        ) {}
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = Color.White,
            border = BorderStroke(1.5.dp, Color(0xFFE2E8F0)),
            modifier = Modifier
                .fillMaxWidth()
                .height(faceHeight)
                .offset(y = pressOffset)
                .clip(RoundedCornerShape(16.dp))
                .clickable(
                    interactionSource = interactionSource,
                    indication = ripple(),
                    onClick = onClick
                )
                .testTag(testTag)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Geri",
                    tint = Color(0xFF334155),
                    modifier = Modifier.size(if (compact) 24.dp else 28.dp)
                )
            }
        }
    }
}

@Composable
private fun TimeRushTactileButton(
    title: String,
    badge: String,
    topColor: Color,
    bottomColor: Color,
    badgeBg: Color,
    textColor: Color,
    testTag: String,
    icon: ImageVector? = null,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val pressOffset by animateDpAsState(
        targetValue = if (isPressed) 4.dp else 0.dp,
        animationSpec = tween(70),
        label = "tr_btn_$testTag"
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
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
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
                        color = textColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = badgeBg
                ) {
                    Text(
                        text = badge,
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.ExtraBold
                        ),
                        color = textColor,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun TimeRushConfettiOverlay(modifier: Modifier = Modifier) {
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
        label = "tr_win_confetti"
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
