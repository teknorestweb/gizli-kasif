package com.example.ui.screens

import android.speech.tts.TextToSpeech
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.WordItem
import com.example.model.WordStat
import java.util.Locale

private val TR_LOCALE = Locale("tr", "TR")

private val FALLBACK_WORDS = listOf(
    WordItem(1, "horuz", "horoz", 1, "İkinci hecede 'o' harfi vardır."),
    WordItem(2, "gaste", "gazete", 1, "Aradaki 'ze' hecesini yutmamalıyız."),
    WordItem(3, "sovan", "soğan", 1, "'v' değil, yumuşak 'ğ' ile yazılır."),
    WordItem(4, "pisiklet", "bisiklet", 1, "'p' değil, 'b' harfi ile başlar."),
    WordItem(5, "sovuk", "soğuk", 1, "'v' değil, 'ğ' harfi kullanılır."),
    WordItem(6, "sipor", "spor", 1, "'s' ve 'p' arasında 'i' harfi yoktur."),
    WordItem(7, "yalnış", "yanlış", 2, "Yanılmaktan gelir, önce 'n' sonra 'l' gelir."),
    WordItem(8, "kirbit", "kibrit", 2, "Önce 'b', sonra 'r' harfi gelir."),
    WordItem(9, "kiral", "kral", 1, "'k' ve 'r' arasında 'i' harfi yoktur."),
    WordItem(10, "penbe", "pembe", 1, "'b' harfinden önce 'n' değil 'm' gelir."),
    WordItem(11, "öretmen", "öğretmen", 1, "'ö' harfinden sonra 'ğ' vardır."),
    WordItem(12, "doktur", "doktor", 1, "Son hecesi 'tur' değil 'tor'dur."),
    WordItem(13, "mutvak", "mutfak", 1, "'v' değil 'f' harfi ile yazılır."),
    WordItem(14, "matamatik", "matematik", 1, "İkinci hecede 'a' değil 'e' vardır."),
    WordItem(15, "tirafik", "trafik", 1, "'t' ve 'r' arasında 'i' yoktur."),
    WordItem(16, "kirem", "krem", 1, "'k' ve 'r' arasında 'i' yoktur."),
    WordItem(17, "tiren", "tren", 1, "'t' ve 'r' arasında 'i' yoktur."),
    WordItem(18, "öylen", "öğlen", 1, "'y' değil 'ğ' harfi ile yazılır."),
    WordItem(19, "beyenmek", "beğenmek", 2, "'y' değil 'ğ' harfi ile yazılır."),
    WordItem(20, "erezyon", "erozyon", 3, "'e' değil 'o' harfi ile yazılır."),
    WordItem(21, "hopörlör", "hoparlör", 2, "İkinci hecesi 'par' şeklindedir."),
    WordItem(22, "bir kaç", "birkaç", 3, "Bitişik yazılır."),
    WordItem(23, "ard arda", "art arda", 3, "İlk kelime 't' ile biter ve ayrı yazılır."),
    WordItem(24, "iddaa", "iddia", 3, "Sonu 'aa' değil 'ia' ile biter."),
    WordItem(25, "klavuz", "kılavuz", 2, "'k' ve 'l' arasında 'ı' harfi vardır."),
    WordItem(26, "bazan", "bazen", 1, "Son hecesi 'zan' değil 'zen'dir."),
    WordItem(27, "sorna", "sonra", 1, "Önce 'n', sonra 'r' harfi gelir."),
    WordItem(28, "kıravat", "kravat", 1, "'k' ve 'r' arasında 'ı' yoktur."),
    WordItem(29, "sarmısak", "sarımsak", 2, "'r' harfinden sonra 'ı' gelir."),
    WordItem(30, "alış veriş", "alışveriş", 3, "Bitişik yazılır."),
    WordItem(31, "herkez", "herkes", 1, "Sonu 'z' değil 's' harfi ile biter."),
    WordItem(32, "kiprik", "kirpik", 2, "Önce 'r', sonra 'p' harfi gelir."),
    WordItem(33, "ıstırap", "ızdırap", 3, "'s' ve 't' değil, 'z' ve 'd' ile yazılır."),
    WordItem(34, "süpriz", "sürpriz", 2, "İlk hecede 'r' harfi unutulmamalıdır."),
    WordItem(35, "traş", "tıraş", 2, "'t' ve 'r' arasında 'ı' harfi vardır."),
    WordItem(36, "yanlız", "yalnız", 2, "Yalın kelimesinden gelir, önce 'l' sonra 'n' gelir."),
    WordItem(37, "ahçı", "aşçı", 2, "Aş (yemek) kelimesinden gelir, 'ş' ile yazılır."),
    WordItem(38, "cukulata", "çikolata", 1, "'ç' ile başlar ve 'o' harfi vardır."),
    WordItem(39, "herşey", "her şey", 2, "'şey' kelimesi her zaman ayrı yazılır."),
    WordItem(40, "hapşurmak", "hapşırmak", 2, "'u' değil 'ı' harfi ile yazılır."),
    WordItem(41, "satlık", "satılık", 2, "'t' harfinden sonra 'ı' vardır."),
    WordItem(42, "ayle", "aile", 1, "'y' değil 'i' harfi ile yazılır."),
    WordItem(43, "üniverste", "üniversite", 2, "'s' ve 't' arasında 'i' harfi vardır."),
    WordItem(44, "ünvan", "unvan", 3, "TDK kuralına göre 'u' harfi ile başlar."),
    WordItem(45, "şöför", "şoför", 2, "İlk hecesi 'şö' değil 'şo'dur."),
    WordItem(46, "direk", "direkt", 3, "Doğrudan anlamında sonunda 't' harfi vardır."),
    WordItem(47, "antreman", "antrenman", 3, "'e' harfinden sonra 'n' harfi vardır."),
    WordItem(48, "pantilon", "pantolon", 1, "İkinci hecede 'i' değil 'o' vardır."),
    WordItem(49, "seyhat", "seyahat", 2, "'y' harfinden sonra 'a' vardır."),
    WordItem(50, "orjinal", "orijinal", 3, "'r' ve 'j' arasında 'i' harfi vardır.")
)

@Composable
fun DictionaryScreen(
    words: List<WordItem>,
    wordStatsMap: Map<Int, WordStat>,
    onToggleFavorite: (Int) -> Unit,
    onOpenCustomWords: () -> Unit,
    onPlaySound: (String) -> Unit
) {
    val context = LocalContext.current
    var ttsInstance by remember { mutableStateOf<TextToSpeech?>(null) }
    var ttsReady by remember { mutableStateOf(false) }

    DisposableEffect(context) {
        var engine: TextToSpeech? = null
        try {
            engine = TextToSpeech(context) { status ->
                if (status == TextToSpeech.SUCCESS) {
                    val res = engine?.setLanguage(TR_LOCALE)
                    engine?.setSpeechRate(0.85f)
                    ttsReady = res != TextToSpeech.LANG_MISSING_DATA && res != TextToSpeech.LANG_NOT_SUPPORTED
                }
            }
            ttsInstance = engine
        } catch (_: Exception) { ttsReady = false }
        onDispose { try { engine?.stop(); engine?.shutdown() } catch (_: Exception) {} }
    }

    fun speakWord(text: String) {
        try {
            if (ttsReady && ttsInstance != null) ttsInstance?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "d_${text.hashCode()}")
            else onPlaySound("pop")
        } catch (_: Exception) { onPlaySound("pop") }
    }

    var searchQuery by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf("ALL") }
    var isFlashcardMode by remember { mutableStateOf(false) }
    var cardIdx by remember { mutableIntStateOf(0) }
    var flipped by remember { mutableStateOf(false) }
    var expandedId by remember { mutableStateOf<Int?>(null) }

    val mergedWords = remember(words) {
        (FALLBACK_WORDS + words).distinctBy { it.id }.sortedBy { it.id }
    }

    val filtered = remember(mergedWords, wordStatsMap, searchQuery, selectedFilter) {
        val q = searchQuery.trim().lowercase(TR_LOCALE)
        mergedWords.filter { w ->
            val st = wordStatsMap[w.id]
            val matchQ = q.isEmpty() || w.correct.lowercase(TR_LOCALE).contains(q) || w.wrong.lowercase(TR_LOCALE).contains(q)
            val matchF = when (selectedFilter) {
                "L1" -> w.level == 1; "L2" -> w.level == 2; "L3" -> w.level == 3
                "FAV" -> st?.isFavorite == true
                "TROUBLE" -> (st?.wrongCount ?: 0) > 0 && (st?.wrongCount ?: 0) >= (st?.correctCount ?: 0)
                else -> true
            }
            matchQ && matchF
        }
    }

    LaunchedEffect(filtered.size, selectedFilter, searchQuery, isFlashcardMode) { cardIdx = 0; flipped = false }

    Column(
        modifier = Modifier.fillMaxWidth().height(680.dp).padding(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth().background(Color.White, RoundedCornerShape(20.dp)).border(2.dp, Color(0xFF7DD3FC), RoundedCornerShape(20.dp)).padding(12.dp)
        ) {
            Column(Modifier.weight(1f)) {
                Text("📖 Kelime Hazinem", fontSize = 20.sp, fontWeight = FontWeight.Black, color = Color(0xFF1E293B))
                Text("${filtered.size} kelime hazır • Kartlara dokun!", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0284C7))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = { onPlaySound("pop"); isFlashcardMode = !isFlashcardMode },
                    colors = ButtonDefaults.buttonColors(containerColor = if (isFlashcardMode) Color(0xFF8B5CF6) else Color(0xFF0EA5E9)),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text(if (isFlashcardMode) "Liste" else "Kartlar", fontWeight = FontWeight.Black, color = Color.White)
                }
                IconButton(
                    onClick = { onPlaySound("pop"); onOpenCustomWords() },
                    modifier = Modifier.size(42.dp).clip(RoundedCornerShape(14.dp)).background(Color(0xFF10B981))
                ) { Icon(Icons.Default.Add, "Ekle", tint = Color.White) }
            }
        }
        OutlinedTextField(
            value = searchQuery, onValueChange = { searchQuery = it }, singleLine = true,
            placeholder = { Text("Kelime ara... (Örn: herkes, tren)", fontSize = 14.sp) },
            leadingIcon = { Icon(Icons.Default.Search, null, tint = Color(0xFF0284C7)) },
            shape = RoundedCornerShape(16.dp),
            colors = OutlinedTextFieldDefaults.colors(focusedContainerColor = Color.White, unfocusedContainerColor = Color.White),
            modifier = Modifier.fillMaxWidth()
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState())) {
            listOf("ALL" to "📚 Tümü (${mergedWords.size})", "L1" to "🌱 1.Sv", "L2" to "🚀 2.Sv", "L3" to "👑 3.Sv", "FAV" to "⭐ Favori", "TROUBLE" to "🔥 Zor").forEach { (k, lbl) ->
                val sel = selectedFilter == k
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.height(36.dp).clip(RoundedCornerShape(12.dp)).background(if (sel) Color(0xFF4F46E5) else Color.White)
                        .border(1.5.dp, if (sel) Color(0xFF312E81) else Color(0xFFCBD5E1), RoundedCornerShape(12.dp))
                        .clickable { onPlaySound("pop"); selectedFilter = k }.padding(horizontal = 12.dp)
                ) { Text(lbl, fontSize = 12.sp, fontWeight = FontWeight.Black, color = if (sel) Color.White else Color(0xFF334155)) }
            }
        }
        if (filtered.isEmpty()) {
            Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = Color.White), modifier = Modifier.fillMaxWidth()) {
                Text("🔍 Kelime bulunamadı.", fontWeight = FontWeight.Bold, modifier = Modifier.padding(24.dp))
            }
            return@Column
        }
        if (isFlashcardMode) {
            val idx = cardIdx.coerceIn(0, filtered.lastIndex)
            val w = filtered[idx]
            val st = wordStatsMap[w.id]
            Card(
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(containerColor = if (flipped) Color(0xFFECFDF5) else Color.White),
                modifier = Modifier.fillMaxWidth().weight(1f).border(3.dp, if (flipped) Color(0xFF10B981) else Color(0xFF8B5CF6), RoundedCornerShape(28.dp))
                    .clickable { flipped = !flipped; if (flipped) speakWord(w.correct) else onPlaySound("pop") }
            ) {
                Column(Modifier.fillMaxSize().padding(18.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.SpaceBetween) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text(if (flipped) "✓ DOĞRU YAZILIŞI" else "✗ YANLIŞ YAZILIŞI", fontWeight = FontWeight.Black, color = if (flipped) Color(0xFF059669) else Color(0xFFE11D48))
                        IconButton(onClick = { onPlaySound("pop"); onToggleFavorite(w.id) }) {
                            Icon(if (st?.isFavorite == true) Icons.Default.Star else Icons.Default.StarBorder, null, tint = Color(0xFFF59E0B))
                        }
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(if (flipped) w.correct else w.wrong, fontSize = 34.sp, fontWeight = FontWeight.Black, color = if (flipped) Color(0xFF065F46) else Color(0xFFE11D48), textDecoration = if (flipped) TextDecoration.None else TextDecoration.LineThrough)
                        Spacer(Modifier.height(8.dp))
                        Text(if (flipped) "💡 ${w.tip}" else "Doğrusunu görmek için karta dokun!", fontSize = 14.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                    }
                    Button(onClick = { speakWord(w.correct) }, colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0EA5E9))) {
                        Icon(Icons.AutoMirrored.Filled.VolumeUp, null, tint = Color.White); Spacer(Modifier.width(6.dp)); Text("Dinle", fontWeight = FontWeight.Black, color = Color.White)
                    }
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(onClick = { onPlaySound("pop"); flipped = false; cardIdx = if (idx > 0) idx - 1 else filtered.lastIndex }, modifier = Modifier.weight(1f).height(50.dp)) { Text("⬅️ Önceki", fontWeight = FontWeight.Black) }
                Button(onClick = { onPlaySound("pop"); flipped = false; cardIdx = (idx + 1) % filtered.size }, colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF7C3AED)), modifier = Modifier.weight(1f).height(50.dp)) { Text("Sonraki ➡️", fontWeight = FontWeight.Black, color = Color.White) }
            }
            return@Column
        }
        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), contentPadding = PaddingValues(bottom = 80.dp), modifier = Modifier.fillMaxWidth().weight(1f)) {
            items(filtered, key = { it.id }) { word ->
                val st = wordStatsMap[word.id]
                val isFav = st?.isFavorite == true
                val isExp = expandedId == word.id
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    modifier = Modifier.fillMaxWidth().border(1.5.dp, if (isFav) Color(0xFFFBBF24) else Color(0xFFE2E8F0), RoundedCornerShape(20.dp))
                        .clickable { expandedId = if (isExp) null else word.id; speakWord(word.correct) }
                ) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("${word.level}. Seviye", fontSize = 11.sp, fontWeight = FontWeight.Black, color = Color(0xFF64748B))
                            Row {
                                IconButton(onClick = { speakWord(word.correct) }, modifier = Modifier.size(34.dp)) { Icon(Icons.AutoMirrored.Filled.VolumeUp, null, tint = Color(0xFF0284C7)) }
                                IconButton(onClick = { onPlaySound("pop"); onToggleFavorite(word.id) }, modifier = Modifier.size(34.dp)) {
                                    Icon(if (isFav) Icons.Default.Star else Icons.Default.StarBorder, null, tint = if (isFav) Color(0xFFF59E0B) else Color(0xFF94A3B8))
                                }
                            }
                        }
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth().background(Brush.horizontalGradient(listOf(Color(0xFFFFF1F2), Color(0xFFECFDF5))), RoundedCornerShape(12.dp)).padding(10.dp)) {
                            Text(word.wrong, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color(0xFFE11D48), textDecoration = TextDecoration.LineThrough)
                            Text("  ➔  ", fontWeight = FontWeight.Black, color = Color(0xFF64748B))
                            Text(word.correct, fontSize = 21.sp, fontWeight = FontWeight.Black, color = Color(0xFF059669))
                        }
                        Text("💡 ${word.tip}", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color(0xFF475569))
                        AnimatedVisibility(visible = isExp) {
                            Text("📊 Doğru: ${st?.correctCount ?: 0} • Yanlış: ${st?.wrongCount ?: 0} • ${word.correct.length} Harf", fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF3730A3))
                        }
                    }
                }
            }
        }
    }
}
