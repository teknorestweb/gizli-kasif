package com.example.ui.screens

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.LockClock
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.WordsData
import com.example.model.AppConstants
import com.example.model.GameModeInfo
import com.example.model.GameType
import com.example.ui.components.MascotWelcomeCard
import com.example.ui.components.VersionFooter
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.AmberOnContainer

@Composable
fun GamesHubScreen(
    playerName: String,
    equippedCostumeId: String = AppAppearanceState.equippedCostume,
    onMascotTap: () -> Unit,
    onPlayNowClick: () -> Unit,
    onAdventureClick: () -> Unit,
    onGameCardClick: (GameModeInfo) -> Unit,
    modifier: Modifier = Modifier
) {
    BoxWithConstraints(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        val columns = if (maxWidth >= 600.dp) 3 else 2
        val chunkedGames = WordsData.gameModes.chunked(columns)

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                MascotWelcomeCard(
                    playerName = playerName,
                    equippedCostumeId = AppAppearanceState.equippedCostume,
                    onMascotTap = onMascotTap,
                    onPlayNowClick = onPlayNowClick
                )
            }

            item {
                AdventureBannerButton(onClick = onAdventureClick)
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Oyun Modları",
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "10 eğlenceli yazım macerası seni bekliyor!",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = AmberContainer,
                        border = BorderStroke(1.5.dp, Color(0xFFF59E0B))
                    ) {
                        Text(
                            text = AppConstants.APP_VERSION,
                            style = MaterialTheme.typography.labelLarge,
                            color = AmberOnContainer,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            items(chunkedGames.size) { rowIndex ->
                val rowItems = chunkedGames[rowIndex]
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(IntrinsicSize.Max),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    rowItems.forEach { game ->
                        GameModePreviewCard(
                            game = game,
                            onClick = { onGameCardClick(game) },
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                        )
                    }
                    repeat(columns - rowItems.size) {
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
private fun GameModePreviewCard(
    game: GameModeInfo,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val pressOffset by animateDpAsState(
        targetValue = if (isPressed) 4.dp else 0.dp,
        animationSpec = tween(durationMillis = 70),
        label = "card_3d_press_${game.id}"
    )

    val isDuel = game.id == GameType.FRIEND_DUEL.id
    val isPotion = game.id == GameType.POTION_CAULDRON.id
    val isPlayable = GameType.fromId(game.id) != null
    val btnStyle = AppAppearanceState.getActiveButtonOption()
    val cardRadius = btnStyle.cornerRadius.coerceAtLeast(20.dp)
    val cardShape = RoundedCornerShape(cardRadius)

    // 3D Tactile Game Card (border-b-4 active:translate-y-1 active:border-b-0)
    Box(
        modifier = modifier.heightIn(min = 186.dp)
    ) {
        // Thick colorful bottom 3D lip
        Surface(
            shape = cardShape,
            color = when {
                isDuel -> Color(0xFFB45309)
                isPotion -> Color(0xFF6B21A8)
                else -> game.accentColor.copy(alpha = 0.85f)
            },
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 5.dp)
        ) {}

        // Interactive top face
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = 5.dp)
                .offset(y = pressOffset)
                .clip(cardShape)
                .clickable(
                    interactionSource = interactionSource,
                    indication = ripple(),
                    onClick = onClick
                )
                .testTag("game_card_${game.id}"),
            shape = cardShape,
            color = when {
                isDuel -> Color(0xFF1E3A8A)
                isPotion -> Color(0xFF7E22CE)
                else -> Color.White
            },
            border = when {
                btnStyle.borderColor != null && btnStyle.borderWidth > 0.dp -> {
                    BorderStroke(btnStyle.borderWidth, btnStyle.borderColor)
                }
                isDuel -> BorderStroke(2.5.dp, Color(0xFFFBBF24))
                isPotion -> BorderStroke(2.5.dp, Color(0xFFE879F9))
                else -> BorderStroke(2.dp, game.accentColor.copy(alpha = 0.55f))
            }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(14.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Surface(
                        shape = CircleShape,
                        color = game.containerColor,
                        border = BorderStroke(
                            1.5.dp,
                            when {
                                isDuel -> Color(0xFFFBBF24)
                                isPotion -> Color(0xFFD8B4FE)
                                else -> game.accentColor.copy(alpha = 0.35f)
                            }
                        ),
                        modifier = Modifier.size(48.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = game.icon,
                                contentDescription = null,
                                tint = when {
                                    isDuel -> Color(0xFFD97706)
                                    isPotion -> Color(0xFF9333EA)
                                    else -> game.accentColor
                                },
                                modifier = Modifier.size(26.dp)
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = when {
                            isDuel -> Color(0xFFFBBF24)
                            isPotion -> Color(0xFFF3E8FF)
                            isPlayable -> Color(0xFFD1FAE5)
                            else -> MaterialTheme.colorScheme.surfaceVariant
                        }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Icon(
                                imageVector = if (isPlayable) Icons.Rounded.PlayArrow else Icons.Rounded.LockClock,
                                contentDescription = null,
                                tint = when {
                                    isDuel -> Color(0xFF78350F)
                                    isPotion -> Color(0xFF6B21A8)
                                    isPlayable -> Color(0xFF047857)
                                    else -> MaterialTheme.colorScheme.onSurfaceVariant
                                },
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = if (isPlayable) "Açık" else "Yakında",
                                style = MaterialTheme.typography.labelSmall,
                                color = when {
                                    isDuel -> Color(0xFF78350F)
                                    isPotion -> Color(0xFF6B21A8)
                                    isPlayable -> Color(0xFF047857)
                                    else -> MaterialTheme.colorScheme.onSurfaceVariant
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = game.title,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = if (isDuel || isPotion) Color.White else MaterialTheme.colorScheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = game.subtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = when {
                            isDuel -> Color(0xFFDBEAFE)
                            isPotion -> Color(0xFFF3E8FF)
                            else -> MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = when {
                        isDuel -> Color(0xFFFBBF24)
                        isPotion -> Color(0xFFE879F9)
                        isPlayable -> Color(0xFF10B981)
                        else -> game.accentColor
                    }
                ) {
                    Text(
                        text = game.badgeText,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                        color = if (isDuel || isPotion) Color(0xFF1E293B) else Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun AdventureBannerButton(
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val pressOffset by animateDpAsState(
        targetValue = if (isPressed) 5.dp else 0.dp,
        animationSpec = tween(durationMillis = 70),
        label = "adventure_banner_press"
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(68.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = Color(0xFFC2410C),
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 5.dp)
        ) {}

        Surface(
            shape = RoundedCornerShape(22.dp),
            color = Color.Transparent,
            border = BorderStroke(2.dp, Color(0xFFFDE047)),
            modifier = Modifier
                .fillMaxWidth()
                .height(63.dp)
                .offset(y = pressOffset)
                .clip(RoundedCornerShape(22.dp))
                .background(
                    brush = Brush.horizontalGradient(
                        colors = listOf(Color(0xFFF59E0B), Color(0xFFF97316))
                    )
                )
                .clickable(
                    interactionSource = interactionSource,
                    indication = ripple(),
                    onClick = onClick
                )
                .testTag("adventure_quests_button")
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
                    modifier = Modifier.weight(1f)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = Color.White.copy(alpha = 0.24f),
                        modifier = Modifier.size(40.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.EmojiEvents,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "🗺️ Macera Haritası & Günlük Görevler",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color.White
                ) {
                    Text(
                        text = "Ödül Kazan!",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = Color(0xFFB45309),
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }
        }
    }
}
