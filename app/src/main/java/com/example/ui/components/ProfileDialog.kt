package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.model.AppConstants
import com.example.ui.screens.AppAppearanceState
import com.example.ui.screens.LocalAppAppearance
import com.example.ui.screens.LocalAppDesignPalette
import com.example.ui.theme.YazimKasifiTheme

@Composable
fun ProfileNameDialog(
    initialName: String,
    isFirstTime: Boolean,
    onSaveName: (String) -> Unit,
    onStartAsDefault: () -> Unit
) {
    val appearance = LocalAppAppearance.current
    val designPalette = LocalAppDesignPalette.current
    val btnShape = RoundedCornerShape(designPalette.cornerRadius)
    val cardShape = RoundedCornerShape(designPalette.cornerRadius.coerceIn(20.dp, 30.dp))
    val btnBorder = if (designPalette.buttonBorderColor != null && designPalette.buttonBorderWidth > 0.dp) {
        BorderStroke(designPalette.buttonBorderWidth, designPalette.buttonBorderColor)
    } else null

    var nameInput by remember(initialName) {
        mutableStateOf(
            if (isFirstTime && initialName == AppConstants.DEFAULT_PLAYER_NAME) "" else initialName
        )
    }

    Dialog(
        onDismissRequest = { if (!isFirstTime) onStartAsDefault() },
        properties = DialogProperties(dismissOnBackPress = !isFirstTime, dismissOnClickOutside = !isFirstTime)
    ) {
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
                        MascotAvatar(
                            costumeId = appearance.selectedPet,
                            size = 84.dp
                        )

                        Text(
                            text = if (isFirstTime) "Yazım Kâşifi'ne Hoş Geldin!" else "Adını Güncelle",
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Center
                        )

                        Text(
                            text = "Sana nasıl hitap etmemizi istersin? İstersen hemen 'Minik Kâşif' olarak da başlayabilirsin.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )

                        OutlinedTextField(
                            value = nameInput,
                            onValueChange = { if (it.length <= 20) nameInput = it },
                            label = { Text("Adın veya Takma Adın") },
                            placeholder = { Text(AppConstants.DEFAULT_PLAYER_NAME) },
                            singleLine = true,
                            shape = RoundedCornerShape(18.dp),
                            keyboardOptions = KeyboardOptions(
                                capitalization = KeyboardCapitalization.Words,
                                imeAction = ImeAction.Done
                            ),
                            keyboardActions = KeyboardActions(
                                onDone = {
                                    onSaveName(nameInput.ifBlank { AppConstants.DEFAULT_PLAYER_NAME })
                                }
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("player_name_input")
                        )

                        Spacer(modifier = Modifier.height(2.dp))

                        Button(
                            onClick = {
                                onSaveName(nameInput.ifBlank { AppConstants.DEFAULT_PLAYER_NAME })
                            },
                            shape = btnShape,
                            border = btnBorder,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(56.dp)
                                .testTag("save_name_button")
                        ) {
                            Text(
                                text = if (nameInput.isBlank()) "Kaydet ve Başla" else "Kaydet",
                                style = MaterialTheme.typography.titleMedium
                            )
                        }

                        if (isFirstTime) {
                            OutlinedButton(
                                onClick = { onSaveName(AppConstants.DEFAULT_PLAYER_NAME) },
                                shape = btnShape,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(56.dp)
                                    .testTag("default_explorer_button")
                            ) {
                                Text(
                                    text = "${AppConstants.DEFAULT_PLAYER_NAME} Olarak Başla",
                                    style = MaterialTheme.typography.titleMedium
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
