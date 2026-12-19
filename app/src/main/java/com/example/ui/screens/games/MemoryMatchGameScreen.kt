package com.example.ui.screens.games

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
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
import com.example.ui.screens.LocalAppDesignPalette
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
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
import com.example.ui.theme.PinkAccent
import com.example.ui.theme.SkySecondary
import com.example.ui.theme.WrongCoralDark
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

private enum class CardType {
    WRONG,
    CORRECT
}

private data class MemoryCard(
    val uid: String,
    val wordId: Int,
    val text: String,
    val type: CardType,
    val isFlipped: Boolean = false,
    val isMatched: Boolean = false
)

@Composable
fun MemoryMatchGameScreen(
    onBack: () -> Unit,
    getSmartWords: (count: Int, levelFilter: Int?) -> List<WordItem>,
    onRecordResult: (wordId: Int, isCorrect: Boolean, starsEarned: Int) -> Unit,
    onPlaySound: (SoundType) -> Unit,
    modifier: Modifier = Modifier,
    allWords: List<WordItem> = WordsData.words
) {
    var selectedPairCount by remember { mutableStateOf<Int?>(null) }
    var cards by remember { mutableStateOf<List<MemoryCard>>(emptyList()) }
    var flippedIds by remember { mutableStateOf<List<String>>(emptyList()) }
    var moves by remember { mutableIntStateOf(0) }
    var matchedPairs by remember { mutableIntStateOf(0) }
    var sessionStars by remember { mutableIntStateOf(0) }
    var lastMatchedTip by remember { mutableStateOf<String?>(null) }
    var activeWords by remember { mutableStateOf<List<WordItem>>(emptyList()) }
    var isFinished by remember { mutableStateOf(false) }

    fun startGame(pairCount: Int) {
        onPlaySound(SoundType.POP)
        val chosen = getSmartWords(pairCount, null).ifEmpty {
            allWords.shuffled().take(pairCount)
        }
        activeWords = chosen
        val deck = mutableListOf<MemoryCard>()
        chosen.forEach { w ->
            deck.add(
                MemoryCard(
                    uid = "${w.id}-wrong",
                    wordId = w.id,
                    text = w.wrong,
                    type = CardType.WRONG
                )
            )
            deck.add(
                MemoryCard(
                    uid = "${w.id}-correct",
                    wordId = w.id,
                    text = w.correct,
                    type = CardType.CORRECT
                )
            )
        }
        selectedPairCount = pairCount
        cards = deck.shuffled()
        flippedIds = emptyList()
        moves = 0
        matchedPairs = 0
        sessionStars = 0
        lastMatchedTip = null
        isFinished = false
    }

    LaunchedEffect(flippedIds) {
        if (flippedIds.size != 2) return@LaunchedEffect
        val firstId = flippedIds[0]
        val secondId = flippedIds[1]
        val firstCard = cards.find { it.uid == firstId }
        val secondCard = cards.find { it.uid == secondId }
        if (firstCard == null || secondCard == null) return@LaunchedEffect

        moves += 1

        if (firstCard.wordId == secondCard.wordId && firstCard.type != secondCard.type) {
            onPlaySound(SoundType.DING_DONG)
            val earned = 3
            sessionStars += earned
            onRecordResult(firstCard.wordId, true, earned)

            val matchedWord = activeWords.find { it.id == firstCard.wordId }
            if (matchedWord != null) {
                lastMatchedTip = "✅ ${matchedWord.wrong} ➔ ${matchedWord.correct}: ${matchedWord.tip}"
            }

            delay(500L)
            cards = cards.map { c ->
                if (c.wordId == firstCard.wordId) {
                    c.copy(isMatched = true, isFlipped = true)
                } else {
                    c
                }
            }
            flippedIds = emptyList()
            val nextMatched = matchedPairs + 1
            matchedPairs = nextMatched

            val targetPairs = selectedPairCount ?: 0
            if (targetPairs > 0 && nextMatched >= targetPairs) {
                isFinished = true
                onPlaySound(SoundType.LEVEL_COMPLETE)
            }
        } else {
            onPlaySound(SoundType.BOING)
            delay(950L)
            cards = cards.map { c ->
                if (c.uid == firstId || c.uid == secondId) {
                    c.copy(isFlipped = false)
                } else {
                    c
                }
            }
            flippedIds = emptyList()
        }
    }

    BackHandler {
        if (selectedPairCount != null) {
            onPlaySound(SoundType.POP)
            selectedPairCount = null
            isFinished = false
            flippedIds = emptyList()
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
            selectedPairCount == null -> {
                MemoryLevelSelectView(
                    onBack = {
                        onPlaySound(SoundType.POP)
                        onBack()
                    },
                    onSelectPairCount = { startGame(it) }
                )
            }

            isFinished -> {
                MemoryCelebrationView(
                    pairCount = selectedPairCount ?: 4,
                    moves = moves,
                    sessionStars = sessionStars,
                    onReplay = { startGame(selectedPairCount ?: 4) },
                    onBackToHub = {
                        onPlaySound(SoundType.POP)
                        onBack()
                    }
                )
            }

            else -> {
                MemoryGameplayView(
                    cards = cards,
                    matchedPairs = matchedPairs,
                    totalPairs = selectedPairCount ?: 4,
                    moves = moves,
                    sessionStars = sessionStars,
                    lastMatchedTip = lastMatchedTip,
                    canFlip = flippedIds.size < 2,
                    onBackToLevels = {
                        onPlaySound(SoundType.POP)
                        selectedPairCount = null
                        flippedIds = emptyList()
                    },
                    onCardTap = { tapped ->
                        if (tapped.isFlipped || tapped.isMatched || flippedIds.size >= 2) {
                            return@MemoryGameplayView
                        }
                        onPlaySound(SoundType.POP)
                        cards = cards.map { c ->
                            if (c.uid == tapped.uid) c.copy(isFlipped = true) else c
                        }
                        flippedIds = flippedIds + tapped.uid
                    }
                )
            }
        }
    }
}

@Composable
private fun MemoryLevelSelectView(
    onBack: () -> Unit,
    onSelectPairCount: (Int) -> Unit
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
                MemoryTactileBackButton(onClick = onBack)
                val isDarkTheme = LocalAppDesignPalette.current.isDarkTheme
                Column {
                    Text(
                        text = "Kart Eşleştirme",
                        style = MaterialTheme.typography.headlineMedium,
                        color = if (isDarkTheme) Color.White else MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "Yanlış ve doğru çiftleri bul!",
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
                border = BorderStroke(2.dp, Color(0xFFF9A8D4)),
                shadowElevation = 4.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            brush = Brush.verticalGradient(
                                colors = listOf(Color(0xFFFCE7F3), Color(0xFFFFE4E6))
                            )
                        )
                        .padding(22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(text = "🃏 ✨ 🧠", fontSize = 40.sp)
                    Text(
                        text = "Hafıza Kartları Hazır!",
                        style = MaterialTheme.typography.headlineSmall,
                        color = Color(0xFF831843),
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "Kartları çevir, YANLIŞ yazılan kelimeyi DOĞRU yazılışıyla eşleştir!",
                        style = MaterialTheme.typography.bodyLarge,
                        color = Color(0xFF9D174D),
                        textAlign = TextAlign.Center
                    )
                }
            }
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                MemoryTactileButton(
                    title = "🌸 Kolay Masa (8 Kart)",
                    badge = "4 Çift",
                    topColor = Color(0xFFEC4899),
                    bottomColor = Color(0xFFBE185D),
                    badgeBg = Color(0xFFBE185D).copy(alpha = 0.6f),
                    textColor = Color.White,
                    testTag = "memory_level_4",
                    onClick = { onSelectPairCount(4) }
                )

                MemoryTactileButton(
                    title = "💎 Orta Masa (12 Kart)",
                    badge = "6 Çift",
                    topColor = Color(0xFFC026D3),
                    bottomColor = Color(0xFF86198F),
                    badgeBg = Color(0xFF86198F).copy(alpha = 0.6f),
                    textColor = Color.White,
                    testTag = "memory_level_6",
                    onClick = { onSelectPairCount(6) }
                )

                MemoryTactileButton(
                    title = "👑 Usta Masa (16 Kart)",
                    badge = "8 Çift",
                    topColor = Color(0xFF9333EA),
                    bottomColor = Color(0xFF6B21A8),
                    badgeBg = Color(0xFF6B21A8).copy(alpha = 0.6f),
                    textColor = Color.White,
                    testTag = "memory_level_8",
                    onClick = { onSelectPairCount(8) }
                )
            }
        }

        item {
            VersionFooter()
        }
    }
}

@Composable
private fun MemoryGameplayView(
    cards: List<MemoryCard>,
    matchedPairs: Int,
    totalPairs: Int,
    moves: Int,
    sessionStars: Int,
    lastMatchedTip: String?,
    canFlip: Boolean,
    onBackToLevels: () -> Unit,
    onCardTap: (MemoryCard) -> Unit
) {
    BoxWithConstraints(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        val columns = if (maxWidth >= 600.dp) 4 else 2
        val chunkedCards = cards.chunked(columns)

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Top Status Bar
            item {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = Color.White,
                    border = BorderStroke(1.5.dp, Color(0xFFFBCFE8)),
                    shadowElevation = 2.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            MemoryTactileBackButton(onClick = onBackToLevels)
                            Column {
                                Text(
                                    text = "Çift: $matchedPairs/$totalPairs",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                    color = Color(0xFF831843)
                                )
                                Text(
                                    text = "Hamle: $moves",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = AmberContainer
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Star,
                                    contentDescription = "Yıldız",
                                    tint = AmberTertiary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = "+$sessionStars",
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                                    color = AmberOnContainer
                                )
                            }
                        }
                    }
                }
            }

            // Last Matched Tip Banner
            item {
                AnimatedVisibility(visible = lastMatchedTip != null) {
                    lastMatchedTip?.let { tipText ->
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = CorrectGreenBg,
                            border = BorderStroke(1.5.dp, CorrectGreen),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AutoAwesome,
                                    contentDescription = null,
                                    tint = CorrectGreenDark,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = tipText,
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                    color = CorrectGreenDark
                                )
                            }
                        }
                    }
                }
            }

            // Card Grid
            items(chunkedCards.size) { rowIndex ->
                val rowCards = chunkedCards[rowIndex]
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    rowCards.forEach { card ->
                        MemoryCardTile(
                            card = card,
                            canFlip = canFlip,
                            onClick = { onCardTap(card) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    repeat(columns - rowCards.size) {
                        Spacer(modifier = Modifier.weight(1f))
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
private fun MemoryCardTile(
    card: MemoryCard,
    canFlip: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val revealed = card.isFlipped || card.isMatched
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val pressOffset by animateDpAsState(
        targetValue = if (isPressed && !revealed) 4.dp else 0.dp,
        animationSpec = tween(70),
        label = "mem_card_${card.uid}"
    )

    val bottomColor = when {
        card.isMatched -> Color(0xFF34D399)
        revealed && card.type == CardType.CORRECT -> CorrectGreenDark
        revealed && card.type == CardType.WRONG -> Color(0xFFD97706)
        else -> Color(0xFF9F1239)
    }

    val borderColor = when {
        card.isMatched -> Color(0xFF34D399)
        revealed && card.type == CardType.CORRECT -> Color(0xFF047857)
        revealed && card.type == CardType.WRONG -> Color(0xFFF59E0B)
        else -> Color(0xFFBE185D)
    }

    val faceAlpha = if (card.isMatched) 0.88f else 1f

    Box(
        modifier = modifier
            .heightIn(min = 94.dp)
            .alpha(faceAlpha)
    ) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = bottomColor,
            modifier = Modifier
                .fillMaxWidth()
                .height(94.dp)
                .padding(top = 5.dp)
        ) {}

        Surface(
            shape = RoundedCornerShape(20.dp),
            color = Color.Transparent,
            border = BorderStroke(2.dp, borderColor),
            modifier = Modifier
                .fillMaxWidth()
                .height(89.dp)
                .offset(y = pressOffset)
                .clip(RoundedCornerShape(20.dp))
                .clickable(
                    enabled = !revealed && canFlip,
                    interactionSource = interactionSource,
                    indication = ripple(),
                    onClick = onClick
                )
                .testTag("memory_card_${card.uid}")
        ) {
            val bgModifier = when {
                card.isMatched -> Modifier.background(CorrectGreenBg)
                revealed && card.type == CardType.CORRECT -> Modifier.background(CorrectGreen)
                revealed && card.type == CardType.WRONG -> Modifier.background(AmberContainer)
                else -> Modifier.background(
                    brush = Brush.verticalGradient(
                        colors = listOf(Color(0xFFEC4899), Color(0xFFE11D48))
                    )
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .then(bgModifier)
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                if (revealed) {
                    val tagText = if (card.type == CardType.CORRECT) "✓ DOĞRU" else "✗ YANLIŞ"
                    val tagColor = when {
                        card.isMatched -> CorrectGreenDark
                        card.type == CardType.CORRECT -> Color.White.copy(alpha = 0.9f)
                        else -> WrongCoralDark
                    }
                    val mainTextColor = when {
                        card.isMatched -> CorrectGreenDark
                        card.type == CardType.CORRECT -> Color.White
                        else -> WrongCoralDark
                    }

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = tagText,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                            color = tagColor
                        )
                        Text(
                            text = card.text,
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = if (card.text.length > 9) 17.sp else 21.sp
                            ),
                            color = mainTextColor,
                            textAlign = TextAlign.Center,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                } else {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.HelpOutline,
                        contentDescription = "Kapalı Kart",
                        tint = Color.White.copy(alpha = 0.9f),
                        modifier = Modifier.size(34.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun MemoryCelebrationView(
    pairCount: Int,
    moves: Int,
    sessionStars: Int,
    onReplay: () -> Unit,
    onBackToHub: () -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "mem_trophy")
    val bounceOffset by infiniteTransition.animateFloat(
        initialValue = -4f,
        targetValue = 4f,
        animationSpec = infiniteRepeatable(
            animation = tween(600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "mem_trophy_y"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        MemoryConfettiOverlay(modifier = Modifier.fillMaxSize())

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
                border = BorderStroke(3.dp, Color(0xFFF9A8D4)),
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
                        color = Color(0xFFFCE7F3),
                        border = BorderStroke(3.dp, PinkAccent),
                        modifier = Modifier
                            .size(84.dp)
                            .offset(y = bounceOffset.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.EmojiEvents,
                                contentDescription = "Kupa",
                                tint = PinkAccent,
                                modifier = Modifier.size(46.dp)
                            )
                        }
                    }

                    Text(
                        text = "Süper Hafıza!",
                        style = MaterialTheme.typography.displaySmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center
                    )

                    Text(
                        text = "Tüm $pairCount çifti toplam $moves hamlede eşleştirdin!",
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

                    MemoryTactileButton(
                        title = "Kartları Yeniden Karıştır",
                        badge = "Tekrar Oyna",
                        topColor = PinkAccent,
                        bottomColor = Color(0xFFBE185D),
                        badgeBg = Color.White.copy(alpha = 0.22f),
                        textColor = Color.White,
                        icon = Icons.Rounded.Refresh,
                        testTag = "mem_replay_button",
                        onClick = onReplay
                    )

                    MemoryTactileButton(
                        title = "Oyunlara Dön",
                        badge = "Ana Menü",
                        topColor = Color(0xFFF1F5F9),
                        bottomColor = Color(0xFFCBD5E1),
                        badgeBg = Color(0xFFE2E8F0),
                        textColor = Color(0xFF334155),
                        testTag = "mem_back_hub_button",
                        onClick = onBackToHub
                    )
                }
            }

            VersionFooter()
        }
    }
}

@Composable
private fun MemoryTactileBackButton(onClick: () -> Unit) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val pressOffset by animateDpAsState(
        targetValue = if (isPressed) 4.dp else 0.dp,
        animationSpec = tween(70),
        label = "mem_back_3d"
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
                .testTag("memory_back_button")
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
private fun MemoryTactileButton(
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
        label = "mem_btn_$testTag"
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
private fun MemoryConfettiOverlay(modifier: Modifier = Modifier) {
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
        label = "mem_win_confetti"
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
