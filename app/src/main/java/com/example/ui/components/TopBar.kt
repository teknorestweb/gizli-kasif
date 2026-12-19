package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.screens.LocalAppAppearance
import com.example.ui.screens.resolveHeaderDesignSpec
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.AmberOnContainer
import com.example.ui.theme.AmberTertiary
import com.example.ui.theme.StreakOrange
import com.example.ui.theme.StreakOrangeBg

@Composable
fun TopHeaderBar(
    playerName: String,
    totalStars: Int,
    streak: Int,
    soundEnabled: Boolean,
    onEditNameClick: () -> Unit,
    onToggleSoundClick: () -> Unit,
    headerStyleId: String = LocalAppAppearance.current.selectedHeaderStyle,
    modifier: Modifier = Modifier
) {
    val spec = resolveHeaderDesignSpec(headerStyleId)
    val startColor = Color(spec.startColor)
    val endColor = Color(spec.endColor)
    val borderColor = Color(spec.borderColor)
    val contentColor = Color(spec.contentColor)
    val activePillColor = Color(spec.activePillColor)

    Surface(
        modifier = modifier.fillMaxWidth(),
        color = Color.Transparent,
        shadowElevation = 4.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.horizontalGradient(listOf(startColor, endColor)))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Player Name Pill with Header Icon Badge (min 48dp touch target)
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = activePillColor,
                    border = BorderStroke(1.5.dp, borderColor.copy(alpha = 0.7f)),
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .heightIn(min = 48.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .clickable(onClick = onEditNameClick)
                        .testTag("profile_name_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.28f))
                                .border(1.2.dp, borderColor.copy(alpha = 0.8f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = spec.emoji,
                                fontSize = 15.sp
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = playerName,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Black),
                            color = contentColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(
                            imageVector = Icons.Rounded.Edit,
                            contentDescription = "İsmi Düzenle",
                            tint = contentColor.copy(alpha = 0.85f),
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                // Stars, Streak, Sound controls
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    // Stars badge
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = AmberContainer,
                        border = BorderStroke(1.4.dp, borderColor.copy(alpha = 0.5f)),
                        modifier = Modifier.testTag("stars_badge")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Star,
                                contentDescription = "Yıldızlar",
                                tint = AmberTertiary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = totalStars.toString(),
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                                color = AmberOnContainer
                            )
                        }
                    }

                    // Streak badge
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = StreakOrangeBg,
                        border = BorderStroke(1.4.dp, borderColor.copy(alpha = 0.5f)),
                        modifier = Modifier.testTag("streak_badge")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.LocalFireDepartment,
                                contentDescription = "Günlük Seri",
                                tint = StreakOrange,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(3.dp))
                            Text(
                                text = streak.toString(),
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                                color = Color(0xFF9A3412)
                            )
                        }
                    }

                    // Sound Toggle Button (default 48dp IconButton touch target)
                    IconButton(
                        onClick = onToggleSoundClick,
                        colors = IconButtonDefaults.filledIconButtonColors(
                            containerColor = if (soundEnabled) {
                                activePillColor
                            } else {
                                activePillColor.copy(alpha = 0.45f)
                            },
                            contentColor = if (soundEnabled) {
                                contentColor
                            } else {
                                contentColor.copy(alpha = 0.65f)
                            }
                        ),
                        modifier = Modifier
                            .border(1.4.dp, borderColor.copy(alpha = 0.65f), CircleShape)
                            .testTag("sound_toggle_button")
                    ) {
                        Icon(
                            imageVector = if (soundEnabled) {
                                Icons.AutoMirrored.Rounded.VolumeUp
                            } else {
                                Icons.AutoMirrored.Rounded.VolumeOff
                            },
                            contentDescription = if (soundEnabled) "Sesi Kapat" else "Sesi Aç",
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }

            // Alt çerçeve şeridi
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.5.dp)
                    .background(borderColor)
            )
        }
    }
}
