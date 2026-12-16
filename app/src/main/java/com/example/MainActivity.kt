package com.example

import android.content.Context
import android.content.SharedPreferences
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.WordsData
import com.example.model.BottomTab
import com.example.model.GameType
import com.example.model.SoundType
import com.example.ui.components.BottomNavBar
import com.example.ui.components.GamePreviewDialog
import com.example.ui.components.JoyfulBackground
import com.example.ui.components.ProfileNameDialog
import com.example.ui.components.TopHeaderBar
import com.example.ui.screens.AdventureQuestsScreen
import com.example.ui.screens.AppAppearanceState
import com.example.ui.screens.CustomWordsScreen
import com.example.ui.screens.DictionaryScreen
import com.example.ui.screens.GamesHubScreen
import com.example.ui.screens.StatsScreen
import com.example.ui.screens.StoreScreen
import com.example.ui.screens.games.BalloonPopGameScreen
import com.example.ui.screens.games.DuelGameScreen
import com.example.ui.screens.games.ExpressTrainGameScreen
import com.example.ui.screens.games.MemoryMatchGameScreen
import com.example.ui.screens.games.PotionCauldronGameScreen
import com.example.ui.screens.games.SentenceDetectiveGameScreen
import com.example.ui.screens.games.SpaceBridgeGameScreen
import com.example.ui.screens.games.StoryWorkshopGameScreen
import com.example.ui.screens.games.TimeRushGameScreen
import com.example.ui.screens.games.VoiceDictationGameScreen
import com.example.ui.screens.games.WordMechanicGameScreen
import com.example.ui.theme.YazimKasifiTheme
import com.example.viewmodel.AppViewModel
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        AppAppearanceState.loadFromPrefs(this)
        setContent {
            YazimKasifiTheme {
                YazimKasifiApp()
            }
        }
    }
}

@Composable
fun YazimKasifiApp(
    viewModel: AppViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    val context = LocalContext.current
    LaunchedEffect(Unit) {
        AppAppearanceState.loadFromPrefs(context)
    }

    val storePrefs = remember {
        context.getSharedPreferences("yazim_kasifi_store", Context.MODE_PRIVATE)
    }
    var equippedCostume by remember {
        mutableStateOf(storePrefs.getString("equipped_costume", "default") ?: "default")
    }
    var equippedTheme by remember {
        mutableStateOf(storePrefs.getString("equipped_theme", "sky") ?: "sky")
    }

    DisposableEffect(storePrefs) {
        val listener = SharedPreferences.OnSharedPreferenceChangeListener { prefs, key ->
            AppAppearanceState.loadFromPrefs(context)
            when (key) {
                "equipped_costume" -> {
                    equippedCostume = prefs.getString("equipped_costume", "default") ?: "default"
                }
                "equipped_theme" -> {
                    equippedTheme = prefs.getString("equipped_theme", "sky") ?: "sky"
                }
            }
        }
        storePrefs.registerOnSharedPreferenceChangeListener(listener)
        onDispose {
            storePrefs.unregisterOnSharedPreferenceChangeListener(listener)
        }
    }

    if (uiState.currentTab != BottomTab.GAMES) {
        BackHandler {
            viewModel.selectTab(BottomTab.GAMES)
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = androidx.compose.material3.MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            TopHeaderBar(
                playerName = uiState.profile.playerName,
                totalStars = uiState.profile.totalStars,
                streak = uiState.profile.streak,
                soundEnabled = uiState.profile.soundEnabled,
                onEditNameClick = { viewModel.openNameDialog() },
                onToggleSoundClick = { viewModel.toggleSound() }
            )
        },
        bottomBar = {
            if (uiState.activeGameId == null && !uiState.isAdventureQuestsOpen && !uiState.isCustomWordsOpen) {
                BottomNavBar(
                    currentTab = uiState.currentTab,
                    onSelectTab = { viewModel.selectTab(it) }
                )
            }
        }
    ) { innerPadding ->
        JoyfulBackground(themeId = equippedTheme) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .let { mod ->
                        if (uiState.activeGameId != null || uiState.isAdventureQuestsOpen || uiState.isCustomWordsOpen) {
                            mod.navigationBarsPadding()
                        } else {
                            mod
                        }
                    }
            ) {
            when (uiState.activeGameId) {
                1 -> {
                    BalloonPopGameScreen(
                        onBack = { viewModel.closeActiveGame() },
                        getSmartWords = { count, levelFilter ->
                            viewModel.getSmartPracticeWords(count, levelFilter)
                        },
                        onRecordResult = { wordId, isCorrect, starsEarned ->
                            viewModel.recordGameResult(wordId, isCorrect, starsEarned)
                        },
                        onPlaySound = { sound ->
                            viewModel.playSound(sound)
                        },
                        allWords = uiState.allWords
                    )
                }
                2 -> {
                    SpaceBridgeGameScreen(
                        onBack = { viewModel.closeActiveGame() },
                        getSmartWords = { count, levelFilter ->
                            viewModel.getSmartPracticeWords(count, levelFilter)
                        },
                        onRecordResult = { wordId, isCorrect, starsEarned ->
                            viewModel.recordGameResult(wordId, isCorrect, starsEarned)
                        },
                        onPlaySound = { sound ->
                            viewModel.playSound(sound)
                        },
                        allWords = uiState.allWords
                    )
                }
                3 -> {
                    WordMechanicGameScreen(
                        onBack = { viewModel.closeActiveGame() },
                        getSmartWords = { count, levelFilter ->
                            viewModel.getSmartPracticeWords(count, levelFilter)
                        },
                        onRecordResult = { wordId, isCorrect, starsEarned ->
                            viewModel.recordGameResult(wordId, isCorrect, starsEarned)
                        },
                        onPlaySound = { sound ->
                            viewModel.playSound(sound)
                        },
                        allWords = uiState.allWords
                    )
                }
                4 -> {
                    ExpressTrainGameScreen(
                        onBack = { viewModel.closeActiveGame() },
                        getSmartWords = { count, levelFilter ->
                            viewModel.getSmartPracticeWords(count, levelFilter)
                        },
                        onRecordResult = { wordId, isCorrect, starsEarned ->
                            viewModel.recordGameResult(wordId, isCorrect, starsEarned)
                        },
                        onPlaySound = { sound ->
                            viewModel.playSound(sound)
                        },
                        allWords = uiState.allWords
                    )
                }
                5 -> {
                    MemoryMatchGameScreen(
                        onBack = { viewModel.closeActiveGame() },
                        getSmartWords = { count, levelFilter ->
                            viewModel.getSmartPracticeWords(count, levelFilter)
                        },
                        onRecordResult = { wordId, isCorrect, starsEarned ->
                            viewModel.recordGameResult(wordId, isCorrect, starsEarned)
                        },
                        onPlaySound = { sound ->
                            viewModel.playSound(sound)
                        },
                        allWords = uiState.allWords
                    )
                }
                6 -> {
                    TimeRushGameScreen(
                        onBack = { viewModel.closeActiveGame() },
                        getSmartWords = { count, levelFilter ->
                            viewModel.getSmartPracticeWords(count, levelFilter)
                        },
                        onRecordResult = { wordId, isCorrect, starsEarned ->
                            viewModel.recordGameResult(wordId, isCorrect, starsEarned)
                        },
                        onPlaySound = { sound ->
                            viewModel.playSound(sound)
                        },
                        allWords = uiState.allWords
                    )
                }
                GameType.SENTENCE_DETECTIVE.id -> {
                    SentenceDetectiveGameScreen(
                        onBack = { viewModel.closeActiveGame() },
                        getSmartWords = { count, levelFilter ->
                            viewModel.getSmartPracticeWords(count, levelFilter)
                        },
                        onRecordResult = { wordId, isCorrect, starsEarned ->
                            viewModel.recordGameResult(wordId, isCorrect, starsEarned)
                        },
                        onPlaySound = { sound ->
                            viewModel.playSound(sound)
                        },
                        allWords = uiState.allWords
                    )
                }
                GameType.VOICE_DICTATION.id -> {
                    VoiceDictationGameScreen(
                        onBack = { viewModel.closeActiveGame() },
                        getSmartWords = { count, levelFilter ->
                            viewModel.getSmartPracticeWords(count, levelFilter)
                        },
                        onRecordResult = { wordId, isCorrect, starsEarned ->
                            viewModel.recordGameResult(wordId, isCorrect, starsEarned)
                        },
                        onPlaySound = { sound ->
                            viewModel.playSound(sound)
                        },
                        allWords = uiState.allWords
                    )
                }
                GameType.FRIEND_DUEL.id -> {
                    DuelGameScreen(
                        words = uiState.allWords,
                        onRecordResult = { wordId, isCorrect, starsEarned ->
                            viewModel.recordGameResult(wordId, isCorrect, starsEarned)
                        },
                        onPlaySound = { soundKey ->
                            val soundType = when (soundKey) {
                                "correct" -> SoundType.DING_DONG
                                "wrong" -> SoundType.BOING
                                "win" -> SoundType.LEVEL_COMPLETE
                                else -> SoundType.POP
                            }
                            viewModel.playSound(soundType)
                        },
                        onBack = { viewModel.closeActiveGame() }
                    )
                }
                GameType.POTION_CAULDRON.id -> {
                    PotionCauldronGameScreen(
                        words = uiState.allWords,
                        onGetSmartWords = { count, levelFilter ->
                            viewModel.getSmartPracticeWords(count, levelFilter)
                        },
                        onRecordResult = { wordId, isCorrect, starsEarned ->
                            viewModel.recordGameResult(wordId, isCorrect, starsEarned)
                        },
                        onPlaySound = { soundKey ->
                            val soundType = when (soundKey) {
                                "correct" -> SoundType.DING_DONG
                                "wrong" -> SoundType.BOING
                                "win" -> SoundType.LEVEL_COMPLETE
                                else -> SoundType.POP
                            }
                            viewModel.playSound(soundType)
                        },
                        onBack = { viewModel.closeActiveGame() }
                    )
                }
                GameType.STORY_WORKSHOP.id -> {
                    StoryWorkshopGameScreen(
                        onRecordResult = { wordId, isCorrect, starsEarned ->
                            viewModel.recordGameResult(wordId, isCorrect, starsEarned)
                        },
                        onPlaySound = { soundKey ->
                            val soundType = when (soundKey) {
                                "correct" -> SoundType.DING_DONG
                                "wrong" -> SoundType.BOING
                                "win" -> SoundType.LEVEL_COMPLETE
                                else -> SoundType.POP
                            }
                            viewModel.playSound(soundType)
                        },
                        onBack = { viewModel.closeActiveGame() }
                    )
                }
                else -> {
                if (uiState.isCustomWordsOpen) {
                    CustomWordsScreen(
                        customWords = uiState.customWords,
                        onAddWord = { wrong, correct, level, tip ->
                            viewModel.addCustomWord(wrong, correct, level, tip)
                        },
                        onDeleteWord = { wordId ->
                            viewModel.deleteCustomWord(wordId)
                        },
                        onBack = { viewModel.closeCustomWords() }
                    )
                } else if (uiState.isAdventureQuestsOpen) {
                    AdventureQuestsScreen(
                        totalCorrectWords = uiState.profile.totalCorrect,
                        totalSolvedWords = uiState.profile.totalSolved,
                        currentStreak = uiState.profile.streak,
                        onClaimReward = { stars ->
                            viewModel.claimQuestReward(stars)
                        },
                        onPlaySound = { sound ->
                            viewModel.playSound(sound)
                        },
                        onStartQuickPlay = {
                            viewModel.closeAdventureQuests()
                            viewModel.openGame(WordsData.gameModes.random())
                        },
                        onBack = {
                            viewModel.closeAdventureQuests()
                        }
                    )
                } else {
                Crossfade(
                    targetState = uiState.currentTab,
                    label = "main_tab_crossfade"
                ) { tab ->
                    when (tab) {
                        BottomTab.GAMES -> {
                            GamesHubScreen(
                                playerName = uiState.profile.playerName,
                                equippedCostumeId = AppAppearanceState.equippedCostume,
                                onMascotTap = {
                                    viewModel.playSound(SoundType.POP)
                                },
                                onPlayNowClick = {
                                    viewModel.openGame(WordsData.gameModes.first())
                                },
                                onAdventureClick = {
                                    viewModel.openAdventureQuests()
                                },
                                onGameCardClick = { game ->
                                    viewModel.openGame(game)
                                }
                            )
                        }
                        BottomTab.DICTIONARY -> {
                            DictionaryScreen(
                                words = uiState.allWords,
                                wordStatsMap = uiState.profile.wordStats,
                                onToggleFavorite = { viewModel.toggleFavorite(it) },
                                onOpenCustomWords = { viewModel.openCustomWords() },
                                onPlaySound = { soundKey ->
                                    val soundType = when (soundKey) {
                                        "correct" -> SoundType.DING_DONG
                                        "wrong" -> SoundType.BOING
                                        "win" -> SoundType.LEVEL_COMPLETE
                                        else -> SoundType.POP
                                    }
                                    viewModel.playSound(soundType)
                                }
                            )
                        }
                        BottomTab.STATS -> {
                            StatsScreen(
                                userName = uiState.profile.playerName,
                                totalStars = uiState.profile.totalStars,
                                streak = uiState.profile.streak,
                                words = uiState.allWords,
                                wordStatsMap = uiState.profile.wordStats,
                                onRecordResult = { wordId, isCorrect, starsEarned ->
                                    viewModel.recordGameResult(wordId, isCorrect, starsEarned)
                                },
                                onPlaySound = { soundKey ->
                                    val soundType = when (soundKey) {
                                        "correct" -> SoundType.DING_DONG
                                        "wrong" -> SoundType.BOING
                                        "win" -> SoundType.LEVEL_COMPLETE
                                        else -> SoundType.POP
                                    }
                                    viewModel.playSound(soundType)
                                }
                            )
                        }
                        BottomTab.STORE -> {
                            StoreScreen(
                                availableStars = uiState.profile.totalStars,
                                onSpendStars = { amount ->
                                    viewModel.spendStars(amount)
                                },
                                onPlaySound = { soundKey ->
                                    val soundType = when (soundKey) {
                                        "correct" -> SoundType.DING_DONG
                                        "wrong" -> SoundType.BOING
                                        "win" -> SoundType.LEVEL_COMPLETE
                                        else -> SoundType.POP
                                    }
                                    viewModel.playSound(soundType)
                                }
                            )
                        }
                    }
                }
                }
                }
            }
            }
        }
    }

    uiState.selectedGamePreview?.let { game ->
        GamePreviewDialog(
            game = game,
            onDismiss = { viewModel.dismissGamePreview() },
            onGoToDictionary = {
                viewModel.dismissGamePreview()
                viewModel.selectTab(BottomTab.DICTIONARY)
            }
        )
    }

    if (uiState.isNameDialogVisible) {
        ProfileNameDialog(
            initialName = uiState.profile.playerName,
            isFirstTime = !uiState.profile.hasCompletedOnboarding,
            onSaveName = { viewModel.savePlayerName(it) },
            onStartAsDefault = { viewModel.dismissNameDialog() }
        )
    }
}
