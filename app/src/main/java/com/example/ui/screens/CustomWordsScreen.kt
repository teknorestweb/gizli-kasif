package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AddCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.School
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.WordItem
import com.example.ui.components.VersionFooter
import com.example.ui.theme.CorrectGreen
import com.example.ui.theme.CorrectGreenBg
import com.example.ui.theme.CorrectGreenDark
import com.example.ui.theme.WrongCoralBg
import com.example.ui.theme.WrongCoralDark
import java.util.Locale

@Composable
fun CustomWordsScreen(
    customWords: List<WordItem>,
    onAddWord: (wrong: String, correct: String, level: Int, tip: String) -> Unit,
    onDeleteWord: (Int) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBack() }

    val trLocale = remember { Locale("tr", "TR") }
    var correctInput by remember { mutableStateOf("") }
    var wrongInput by remember { mutableStateOf("") }
    var tipInput by remember { mutableStateOf("") }
    var selectedLevel by remember { mutableIntStateOf(1) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var successMessage by remember { mutableStateOf<String?>(null) }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Surface(
                        onClick = onBack,
                        shape = RoundedCornerShape(16.dp),
                        color = Color.White,
                        border = BorderStroke(1.5.dp, Color(0xFFCBD5E1)),
                        modifier = Modifier
                            .size(52.dp)
                            .testTag("custom_words_back_button")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Geri",
                                tint = Color(0xFF334155)
                            )
                        }
                    }

                    val isDarkTheme = isDarkLivingTheme(LocalAppAppearance.current.selectedLivingTheme)
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Öğretmen & Veli Paneli",
                            style = MaterialTheme.typography.headlineSmall,
                            color = if (isDarkTheme) Color.White else Color(0xFF0F172A)
                        )
                        Text(
                            text = "Özel kelime ekle, tüm 10 oyunda pratik yap!",
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (isDarkTheme) Color(0xFFCBD5E1) else Color(0xFF475569)
                        )
                    }
                }
            }

            item {
                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(2.dp, Color(0xFF818CF8)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.School,
                                contentDescription = null,
                                tint = Color(0xFF4F46E5)
                            )
                            Text(
                                text = "Yeni Kelime Ekle",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                color = Color(0xFF1E293B)
                            )
                        }

                        OutlinedTextField(
                            value = correctInput,
                            onValueChange = {
                                correctInput = it
                                errorMessage = null
                                successMessage = null
                            },
                            label = { Text("Doğru Yazılışı (ör. kitaplık)") },
                            singleLine = true,
                            shape = RoundedCornerShape(16.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = CorrectGreen,
                                unfocusedBorderColor = Color(0xFFCBD5E1)
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("custom_correct_input")
                        )

                        OutlinedTextField(
                            value = wrongInput,
                            onValueChange = {
                                wrongInput = it
                                errorMessage = null
                                successMessage = null
                            },
                            label = { Text("Yanlış Yazılışı (ör. kitaplıh)") },
                            singleLine = true,
                            shape = RoundedCornerShape(16.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = WrongCoralDark,
                                unfocusedBorderColor = Color(0xFFCBD5E1)
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("custom_wrong_input")
                        )

                        OutlinedTextField(
                            value = tipInput,
                            onValueChange = {
                                tipInput = it
                                errorMessage = null
                            },
                            label = { Text("İpucu (İsteğe bağlı)") },
                            placeholder = { Text("Ör. Son harfi 'k' ile biter.") },
                            maxLines = 2,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("custom_tip_input")
                        )

                        Text(
                            text = "Zorluk Seviyesi",
                            style = MaterialTheme.typography.labelLarge,
                            color = Color(0xFF334155)
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            listOf(1 to "Seviye 1", 2 to "Seviye 2", 3 to "Seviye 3").forEach { (lvl, label) ->
                                FilterChip(
                                    selected = selectedLevel == lvl,
                                    onClick = { selectedLevel = lvl },
                                    label = { Text(label, fontWeight = FontWeight.Bold) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = Color(0xFF4F46E5),
                                        selectedLabelColor = Color.White
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                )
                            }
                        }

                        if (errorMessage != null) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = WrongCoralBg,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = errorMessage!!,
                                    color = WrongCoralDark,
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                    modifier = Modifier.padding(12.dp)
                                )
                            }
                        }

                        if (successMessage != null) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = CorrectGreenBg,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = successMessage!!,
                                    color = CorrectGreenDark,
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                    modifier = Modifier.padding(12.dp)
                                )
                            }
                        }

                        Button(
                            onClick = {
                                val cleanCorrect = correctInput.trim().lowercase(trLocale)
                                val cleanWrong = wrongInput.trim().lowercase(trLocale)
                                val cleanTip = tipInput.trim()
                                when {
                                    cleanCorrect.isBlank() || cleanWrong.isBlank() -> {
                                        errorMessage = "Lütfen hem doğru hem de yanlış yazılışı girin."
                                    }
                                    cleanCorrect == cleanWrong -> {
                                        errorMessage = "Doğru ve yanlış yazılış birbirinden farklı olmalıdır."
                                    }
                                    else -> {
                                        val finalTip = cleanTip.ifBlank {
                                            "Doğru yazılışı '$cleanCorrect' şeklindedir."
                                        }
                                        onAddWord(cleanWrong, cleanCorrect, selectedLevel, finalTip)
                                        correctInput = ""
                                        wrongInput = ""
                                        tipInput = ""
                                        errorMessage = null
                                        successMessage = "'$cleanCorrect' eklendi! Artık tüm oyunlarda çıkacak."
                                    }
                                }
                            },
                            shape = RoundedCornerShape(18.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4F46E5)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(56.dp)
                                .testTag("custom_save_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AddCircle,
                                contentDescription = null,
                                tint = Color.White
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "Özel Kelimeyi Kaydet",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White
                            )
                        }
                    }
                }
            }

            item {
                Text(
                    text = "Eklenen Özel Kelimeler (${customWords.size})",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                    color = MaterialTheme.colorScheme.onBackground
                )
            }

            if (customWords.isEmpty()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = Color.White.copy(alpha = 0.9f),
                        border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Henüz özel kelime eklenmedi. Çocuğunuzun okulda veya ödevde zorlandığı kelimeleri yukarıdan ekleyebilirsiniz.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color(0xFF64748B),
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }
            } else {
                items(customWords, key = { it.id }) { word ->
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = Color.White,
                        border = BorderStroke(1.5.dp, Color(0xFFE2E8F0)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = word.wrong,
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            textDecoration = TextDecoration.LineThrough,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = WrongCoralDark
                                    )
                                    Text("→", color = Color(0xFF4F46E5), fontWeight = FontWeight.Black)
                                    Text(
                                        text = word.correct,
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                        color = CorrectGreenDark
                                    )
                                }
                                Text(
                                    text = "Seviye ${word.level} • ${word.tip}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color(0xFF64748B)
                                )
                            }

                            IconButton(
                                onClick = { onDeleteWord(word.id) },
                                modifier = Modifier.testTag("delete_custom_word_${word.id}")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.DeleteOutline,
                                    contentDescription = "Kelimeyi Sil",
                                    tint = WrongCoralDark
                                )
                            }
                        }
                    }
                }
            }

            item {
                VersionFooter()
            }
        }
    }
}
