package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.model.GameModeInfo
import com.example.model.WordItem
import com.example.ui.screens.AppAppearanceState
import com.example.ui.screens.LocalAppAppearance
import com.example.ui.screens.LocalAppDesignPalette
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.AmberOnContainer
import com.example.ui.theme.CorrectGreen
import com.example.ui.theme.CorrectGreenBg
import com.example.ui.theme.CorrectGreenDark
import com.example.ui.theme.WrongCoral
import com.example.ui.theme.WrongCoralBg
import com.example.ui.theme.WrongCoralDark
import com.example.ui.theme.YazimKasifiTheme

@Composable
fun GamePreviewDialog(
    game: GameModeInfo,
    onDismiss: () -> Unit,
    onGoToDictionary: () -> Unit
) {
    val appearance = LocalAppAppearance.current
    val designPalette = LocalAppDesignPalette.current
    val btnShape = RoundedCornerShape(designPalette.cornerRadius)
    val cardShape = RoundedCornerShape(designPalette.cornerRadius.coerceIn(20.dp, 30.dp))
    val btnBorder = if (designPalette.buttonBorderColor != null && designPalette.buttonBorderWidth > 0.dp) {
        BorderStroke(designPalette.buttonBorderWidth, designPalette.buttonBorderColor)
    } else null

    Dialog(onDismissRequest = onDismiss) {
        YazimKasifiTheme(
            typography = AppAppearanceState.buildAppTypography(appearance.selectedFontStyle)
        ) {
            ProvideTextStyle(value = TextStyle(fontFamily = designPalette.fontFamily)) {
                Surface(
                    shape = cardShape,
                    color = MaterialTheme.colorScheme.surface,
                    border = btnBorder,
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
                    color = game.containerColor,
                    modifier = Modifier.size(72.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = game.icon,
                            contentDescription = null,
                            tint = game.accentColor,
                            modifier = Modifier.size(38.dp)
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = AmberContainer
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = AmberOnContainer,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Yakında v0.1.00'da açılacak!",
                            style = MaterialTheme.typography.labelLarge,
                            color = AmberOnContainer
                        )
                    }
                }

                Text(
                    text = game.title,
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center
                )

                Text(
                    text = game.description,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )

                Text(
                    text = "Oyun açılana kadar Günlük sekmesindeki 3'lü karma görevleri çözerek yıldız toplayabilirsin!",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary,
                    textAlign = TextAlign.Center
                )

                Button(
                    onClick = onGoToDictionary,
                    shape = btnShape,
                    border = btnBorder,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .testTag("preview_go_daily_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.MenuBook,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Günlük Görevlere Git",
                        style = MaterialTheme.typography.titleMedium
                    )
                }

                OutlinedButton(
                    onClick = onDismiss,
                    shape = btnShape,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .testTag("preview_close_button")
                ) {
                    Text(
                        text = "Tamam",
                        style = MaterialTheme.typography.titleMedium
                    )
                }
            }
        }
        }
        }
    }
}

/**
 * Pedagogical Error Teaching Card prepared for v0.1.00 game modules:
 * Never punishes the child; displays the wrong word alongside the correct spelling & tip in green.
 */
@Composable
fun PedagogicalCorrectionCard(
    word: WordItem,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = CorrectGreenBg,
        border = BorderStroke(2.dp, CorrectGreen)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = null,
                    tint = CorrectGreenDark,
                    modifier = Modifier.size(22.dp)
                )
                Text(
                    text = "Doğrusunu Öğrenelim!",
                    style = MaterialTheme.typography.titleMedium,
                    color = CorrectGreenDark
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = WrongCoralBg
                ) {
                    Text(
                        text = word.wrong,
                        style = MaterialTheme.typography.titleMedium.copy(
                            textDecoration = TextDecoration.LineThrough
                        ),
                        color = WrongCoralDark,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }

                Text(
                    text = "→",
                    style = MaterialTheme.typography.titleLarge,
                    color = CorrectGreenDark
                )

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color.White,
                    border = BorderStroke(1.5.dp, CorrectGreen)
                ) {
                    Text(
                        text = word.correct,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = CorrectGreenDark,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Lightbulb,
                    contentDescription = null,
                    tint = CorrectGreenDark,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = word.tip,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                    color = CorrectGreenDark
                )
            }
        }
    }
}
