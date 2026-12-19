package com.example.ui.screens.games

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.SoundType
import com.example.model.WordItem
import com.example.ui.components.FeedbackModal
import kotlin.math.roundToInt
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import com.example.ui.screens.LocalAppDesignPalette

private data class TrainQ(val word: WordItem, val shownText: String, val isShownCorrect: Boolean)

private val WAGON_COLORS = listOf(
    Color(0xFF10B981), Color(0xFF0EA5E9), Color(0xFF8B5CF6),
    Color(0xFFF59E0B), Color(0xFFEC4899), Color(0xFF14B8A6)
)

@Composable
fun ExpressTrainGameScreen(
    onBack: () -> Unit,
    getSmartWords: (Int, Int?) -> List<WordItem>,
    onRecordResult: (Int, Boolean, Int) -> Unit,
    onPlaySound: (SoundType) -> Unit,
    allWords: List<WordItem>
) {
    val scope = rememberCoroutineScope()
    val haptic = LocalHapticFeedback.current
    var selectedLevel by remember { mutableStateOf<Int?>(null) }
    var questions by remember { mutableStateOf<List<TrainQ>>(emptyList()) }
    var currentIndex by remember { mutableIntStateOf(0) }
    var wagons by remember { mutableStateOf<List<String>>(emptyList()) }
    var maxWagons by remember { mutableIntStateOf(0) }
    var state by remember { mutableStateOf("IDLE") } // IDLE, OK, FAIL
    var stars by remember { mutableIntStateOf(0) }
    var correctCount by remember { mutableIntStateOf(0) }
    var isFinished by remember { mutableStateOf(false) }
    var showFeedback by remember { mutableStateOf(false) }
    var lastOk by remember { mutableStateOf(false) }
    var lastStars by remember { mutableIntStateOf(0) }

    val trainScroll = rememberScrollState()
    val shake = remember { Animatable(0f) }

    LaunchedEffect(state) {
        if (state == "FAIL") {
            repeat(4) {
                shake.animateTo(14f, tween(50))
                shake.animateTo(-14f, tween(50))
            }
            shake.animateTo(0f, tween(50))
        }
    }

    LaunchedEffect(wagons.size) {
        if (wagons.isNotEmpty()) trainScroll.animateScrollTo(trainScroll.maxValue)
    }

    fun start(lvl: Int?) {
        onPlaySound(SoundType.POP)
        val picked = getSmartWords(12, lvl).ifEmpty { allWords.shuffled().take(12) }
        selectedLevel = lvl ?: 0
        questions = picked.map { w ->
            val ok = listOf(true, false).random()
            TrainQ(w, if (ok) w.correct else w.wrong, ok)
        }
        currentIndex = 0; wagons = emptyList(); maxWagons = 0
        state = "IDLE"; stars = 0; correctCount = 0; isFinished = false; showFeedback = false
    }

    if (selectedLevel == null) {
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack, modifier = Modifier.size(52.dp).background(Color.White, RoundedCornerShape(16.dp))) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, "Geri", tint = Color(0xFF0F172A))
                }
                Spacer(Modifier.width(12.dp))
                val isDarkTheme = LocalAppDesignPalette.current.isDarkTheme
                Column {
                    Text("Hızlı Tren", fontSize = 24.sp, fontWeight = FontWeight.Black, color = if (isDarkTheme) Color.White else Color(0xFF1E293B))
                    Text("Doğru bildikçe vagonlar uzasın!", fontSize = 14.sp, color = if (isDarkTheme) Color(0xFFCBD5E1) else Color(0xFF64748B))
                }
            }
            Card(shape = RoundedCornerShape(24.dp), colors = CardDefaults.cardColors(containerColor = Color(0xFFCCFBF1))) {
                Column(Modifier.padding(18.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("🚂🚃🚃🚃", fontSize = 40.sp)
                    Text("Her doğruda yeni vagon eklenir, yanlışta vagonlar ayrılır!", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color(0xFF134E4A), textAlign = TextAlign.Center)
                }
            }
            listOf(1 to "🚉 1. Seviye", 2 to "🚄 2. Seviye", 3 to "⚡ 3. Seviye", null to "🎲 Karışık").forEach { (lvl, label) ->
                Button(
                    onClick = { start(lvl) },
                    colors = ButtonDefaults.buttonColors(containerColor = if (lvl == null) Color(0xFFF59E0B) else Color(0xFF0D9488)),
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.fillMaxWidth().height(64.dp)
                ) {
                    Text(label, fontSize = 19.sp, fontWeight = FontWeight.Black, color = Color.White)
                }
            }
        }
        return
    }

    if (isFinished) {
        Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
            Card(shape = RoundedCornerShape(28.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                Column(Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("🚂🏆", fontSize = 50.sp)
                    Text("Harika Makinist!", fontSize = 26.sp, fontWeight = FontWeight.Black)
                    Text("$correctCount/${questions.size} Doğru • En Uzun Tren: $maxWagons Vagon", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    Text("+$stars ⭐", fontSize = 26.sp, fontWeight = FontWeight.Black, color = Color(0xFFD97706))
                    Button(onClick = { start(if (selectedLevel == 0) null else selectedLevel) }, modifier = Modifier.fillMaxWidth().height(56.dp)) {
                        Icon(Icons.Default.Refresh, null); Spacer(Modifier.width(8.dp)); Text("Tekrar Oyna", fontWeight = FontWeight.Black)
                    }
                    OutlinedButton(onClick = onBack, modifier = Modifier.fillMaxWidth().height(50.dp)) { Text("Oyunlara Dön") }
                }
            }
        }
        return
    }

    val q = questions[currentIndex]

    fun answer(claimedRight: Boolean) {
        if (state != "IDLE" || showFeedback) return
        val isRight = (claimedRight == q.isShownCorrect)
        if (isRight) {
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            state = "OK"
            val nextWagons = wagons + q.word.correct
            wagons = nextWagons
            if (nextWagons.size > maxWagons) maxWagons = nextWagons.size
            val earned = if (nextWagons.size >= 3) 6 else 3
            stars += earned; correctCount += 1; lastOk = true; lastStars = earned
            onPlaySound(SoundType.DING_DONG); onRecordResult(q.word.id, true, earned)
        } else {
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            state = "FAIL"
            wagons = emptyList()
            lastOk = false; lastStars = 0
            onPlaySound(SoundType.BOING); onRecordResult(q.word.id, false, 0)
        }
        scope.launch { delay(500); showFeedback = true }
    }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth().background(Color.White, RoundedCornerShape(18.dp)).padding(10.dp)) {
            IconButton(onClick = { selectedLevel = null }) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Geri", tint = Color(0xFF0F172A)) }
            Text("Soru ${currentIndex + 1}/${questions.size} • 🚃 ${wagons.size} Vagon • ⭐ $stars", fontWeight = FontWeight.Black, fontSize = 14.sp, color = Color(0xFF0F172A))
        }

        // Dinamik Uzayan Tren Alanı
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = if (state == "FAIL") Color(0xFFFFE4E6) else Color(0xFFE0F2FE)),
            modifier = Modifier.fillMaxWidth().offset { IntOffset(shake.value.roundToInt(), 0) }
                .border(3.dp, if (state == "FAIL") Color(0xFFF43F5E) else Color(0xFF38BDF8), RoundedCornerShape(24.dp))
        ) {
            Column(Modifier.padding(14.dp)) {
                Text(
                    when (state) {
                        "OK" -> "🎉 Yeni vagon eklendi!"
                        "FAIL" -> "💥 Eyvah! Vagonlar ayrıldı, tren sıfırlandı!"
                        else -> "🚂 Tren Uzunluğu: ${wagons.size} Vagon"
                    },
                    fontSize = 12.sp, fontWeight = FontWeight.Black,
                    color = if (state == "FAIL") Color(0xFFBE123C) else Color(0xFF0369A1)
                )
                Spacer(Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth().horizontalScroll(trainScroll)) {
                    Box(Modifier.height(44.dp).clip(RoundedCornerShape(12.dp)).background(Color(0xFFEF4444)).padding(horizontal = 12.dp), contentAlignment = Alignment.Center) {
                        Text("🚂", fontSize = 22.sp)
                    }
                    wagons.forEachIndexed { idx, txt ->
                        Box(Modifier.width(8.dp).height(5.dp).background(Color(0xFF334155)))
                        Box(
                            Modifier.height(42.dp).clip(RoundedCornerShape(10.dp)).background(WAGON_COLORS[idx % WAGON_COLORS.size]).padding(horizontal = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("🚃 $txt", fontSize = 13.sp, fontWeight = FontWeight.Black, color = Color.White)
                        }
                    }
                }
                Text("══╩══╩══╩══╩══╩══╩══╩══╩══╩══", fontSize = 11.sp, color = Color(0xFF64748B), maxLines = 1)
            }
        }
        Card(shape = RoundedCornerShape(26.dp), colors = CardDefaults.cardColors(containerColor = Color.White), modifier = Modifier.fillMaxWidth().border(3.dp, Color(0xFFFBBF24), RoundedCornerShape(26.dp))) {
            Column(Modifier.fillMaxWidth().padding(22.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text("BU KELİME DOĞRU MU YAZILMIŞ?", fontSize = 12.sp, fontWeight = FontWeight.Black, color = Color(0xFF92400E))
                Spacer(Modifier.height(8.dp))
                Text(q.shownText, fontSize = 34.sp, fontWeight = FontWeight.Black, color = Color(0xFF1E293B))
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
            Button(onClick = { answer(true) }, colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981)), shape = RoundedCornerShape(20.dp), modifier = Modifier.weight(1f).height(82.dp)) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.CheckCircle, null, tint = Color.White, modifier = Modifier.size(30.dp))
                    Text("DOĞRU", fontSize = 19.sp, fontWeight = FontWeight.Black, color = Color.White)
                }
            }
            Button(onClick = { answer(false) }, colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF43F5E)), shape = RoundedCornerShape(20.dp), modifier = Modifier.weight(1f).height(82.dp)) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.Close, null, tint = Color.White, modifier = Modifier.size(30.dp))
                    Text("YANLIŞ", fontSize = 19.sp, fontWeight = FontWeight.Black, color = Color.White)
                }
            }
        }
    }
    if (showFeedback) {
        FeedbackModal(
            isOpen = showFeedback,
            isCorrect = lastOk, wrongWord = q.word.wrong, correctWord = q.word.correct, tip = q.word.tip, earnedStars = lastStars,
            onContinue = {
                showFeedback = false; state = "IDLE"
                if (currentIndex + 1 >= questions.size) { isFinished = true; onPlaySound(SoundType.LEVEL_COMPLETE) } else currentIndex += 1
            }
        )
    }
}
