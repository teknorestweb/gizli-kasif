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
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.WordsData
import com.example.model.BottomTab
import com.example.model.GameType
import com.example.model.SoundType
import com.example.ui.components.BottomNavBar
import com.example.ui.components.GamePreviewDialog
import com.example.ui.components.ProfileNameDialog
import com.example.ui.components.TopHeaderBar
import com.example.ui.screens.AdventureQuestsScreen
import com.example.ui.screens.AppAppearanceSnapshot
import com.example.ui.screens.AppAppearanceState
import com.example.ui.screens.CustomWordsScreen
import com.example.ui.screens.DailyAcademyScreen
import com.example.ui.screens.GamesHubScreen
import com.example.ui.screens.LivingWorldBackdrop
import com.example.ui.screens.LocalAppAppearance
import com.example.ui.screens.LocalAppDesignPalette
import com.example.ui.screens.StatsScreen
import com.example.ui.screens.StoreScreen
import com.example.ui.screens.VoiceAudioManager
import com.example.ui.screens.normalizeLivingThemeId
import com.example.ui.screens.resolveDynamicCardPalette
import com.example.ui.screens.games.BalloonPopGameScreen
import com.example.ui.screens.games.CauseEffectMonsterGameScreen
import com.example.ui.screens.games.ClockExplorerGameScreen
import com.example.ui.screens.games.ConjunctionBridgeGameScreen
import com.example.ui.screens.games.DetectiveOwl5N1KGameScreen
import com.example.ui.screens.games.DuelGameScreen
import com.example.ui.screens.games.EnglishAnimalsGreetingsGameScreen
import com.example.ui.screens.games.EnglishBodyPartsGameScreen
import com.example.ui.screens.games.EnglishClassroomObjectsGameScreen
import com.example.ui.screens.games.EnglishColorsNumbersGameScreen
import com.example.ui.screens.games.EnglishFamilyFeelingsGameScreen
import com.example.ui.screens.games.EnglishFruitsFoodGameScreen
import com.example.ui.screens.games.EnglishWordBuilderGameScreen
import com.example.ui.screens.games.HairSalonStudioGameScreen
import com.example.ui.screens.games.MagicEyesExplorerGameScreen
import com.example.ui.screens.games.BodyMapPinpointGameScreen
import com.example.ui.screens.games.AvatarLookBuilderGameScreen
import com.example.ui.screens.games.RobotBodyDoctorGameScreen
import com.example.ui.screens.games.TraceAndSpellWordsGameScreen
import com.example.ui.screens.games.SimonSaysBodyRushGameScreen
import com.example.ui.screens.games.ExpressTrainGameScreen
import com.example.ui.screens.games.HealthyHabitsWheelGameScreen
import com.example.ui.screens.games.HealthyLivingGameScreen
import com.example.ui.screens.games.HealthyPlateFoodGameScreen
import com.example.ui.screens.games.HygieneSavingHeroGameScreen
import com.example.ui.screens.games.MarketTwoStepMathGameScreen
import com.example.ui.screens.games.MemoryMatchGameScreen
import com.example.ui.screens.games.MentalSubtractionSurferGameScreen
import com.example.ui.screens.games.MultiplicationBalloonsGameScreen
import com.example.ui.screens.games.PlaceValueCompareGameScreen
import com.example.ui.screens.games.PotionCauldronGameScreen
import com.example.ui.screens.games.RegroupingSubtractionGameScreen
import com.example.ui.screens.games.RocketMathGameScreen
import com.example.ui.screens.games.SafeCrossingSimulatorGameScreen
import com.example.ui.screens.games.SafeLifeExplorerGameScreen
import com.example.ui.screens.games.SeasonalProduceBasketGameScreen
import com.example.ui.screens.games.SeasonsDirectionsGameScreen
import com.example.ui.screens.games.SecretVaultMissingNumberGameScreen
import com.example.ui.screens.games.SentenceDetectiveGameScreen
import com.example.ui.screens.games.ShapesAndMoneyGameScreen
import com.example.ui.screens.games.SpaceBridgeGameScreen
import com.example.ui.screens.games.StoryWorkshopGameScreen
import com.example.ui.screens.games.TimeRushGameScreen
import com.example.ui.screens.games.TimeTrainSequenceGameScreen
import com.example.ui.screens.games.TrafficLightsAndPoliceGameScreen
import com.example.ui.screens.games.TrafficShapeMeaningGameScreen
import com.example.ui.screens.games.TrafficSignsGameScreen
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
        VoiceAudioManager.initFallback(this)
        setContent {
            YazimKasifiTheme(
                typography = AppAppearanceState.buildAppTypography()
            ) {
                YazimKasifiApp()
            }
        }
    }

    override fun onDestroy() {
        VoiceAudioManager.stopAll()
        super.onDestroy()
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
    val storePrefs = remember {
        context.getSharedPreferences("yazim_kasifi_store", Context.MODE_PRIVATE)
    }
    val accPrefs = remember {
        context.getSharedPreferences("shop_accessory_prefs", Context.MODE_PRIVATE)
    }

    var selectedLivingTheme by remember {
        mutableStateOf(normalizeLivingThemeId(storePrefs.getString("equipped_theme", "theme_forest")))
    }
    var selectedFontStyle by remember {
        mutableStateOf(storePrefs.getString("equipped_font", "rounded") ?: "rounded")
    }
    var selectedButtonStyle by remember {
        mutableStateOf(storePrefs.getString("equipped_button_style", "classic") ?: "classic")
    }
    var selectedBackCardStyle by remember {
        mutableStateOf(storePrefs.getString("selected_back_card_style", "back_default") ?: "back_default")
    }
    var selectedHeaderStyle by remember {
        mutableStateOf(storePrefs.getString("equipped_header_style", "hdr_default") ?: "hdr_default")
    }
    var selectedFooterStyle by remember {
        mutableStateOf(storePrefs.getString("equipped_footer_style", "ftr_default") ?: "ftr_default")
    }
    var selectedPet by remember {
        mutableStateOf(storePrefs.getString("equipped_costume", "default") ?: "default")
    }
    var selectedAccessory by remember {
        mutableStateOf(accPrefs.getString("selected_accessory", "acc_none") ?: "acc_none")
    }

    fun syncAllAppearanceFromPrefs() {
        AppAppearanceState.loadFromPrefs(context)
        selectedLivingTheme = AppAppearanceState.equippedTheme
        selectedFontStyle = AppAppearanceState.equippedFont
        selectedButtonStyle = AppAppearanceState.equippedButtonStyle
        selectedBackCardStyle = AppAppearanceState.selectedBackCardStyle
        selectedHeaderStyle = AppAppearanceState.equippedHeaderStyle
        selectedFooterStyle = AppAppearanceState.equippedFooterStyle
        selectedPet = AppAppearanceState.equippedCostume
        selectedAccessory = AppAppearanceState.selectedAccessory
    }

    LaunchedEffect(Unit) {
        syncAllAppearanceFromPrefs()
    }

    val prefListener = remember {
        SharedPreferences.OnSharedPreferenceChangeListener { _, _ ->
            syncAllAppearanceFromPrefs()
        }
    }

    DisposableEffect(storePrefs, accPrefs) {
        storePrefs.registerOnSharedPreferenceChangeListener(prefListener)
        accPrefs.registerOnSharedPreferenceChangeListener(prefListener)
        onDispose {
            storePrefs.unregisterOnSharedPreferenceChangeListener(prefListener)
            accPrefs.unregisterOnSharedPreferenceChangeListener(prefListener)
        }
    }

    DisposableEffect(uiState.activeGameId) {
        onDispose {
            VoiceAudioManager.stopAll()
        }
    }

    if (uiState.currentTab != BottomTab.GAMES) {
        BackHandler {
            VoiceAudioManager.stopAll()
            viewModel.selectTab(BottomTab.GAMES)
        }
    }

    val appearanceSnapshot = remember(
        selectedLivingTheme,
        selectedFontStyle,
        selectedButtonStyle,
        selectedBackCardStyle,
        selectedHeaderStyle,
        selectedFooterStyle,
        selectedPet,
        selectedAccessory
    ) {
        AppAppearanceSnapshot(
            selectedLivingTheme = selectedLivingTheme,
            selectedFontStyle = selectedFontStyle,
            selectedButtonStyle = selectedButtonStyle,
            selectedBackCardStyle = selectedBackCardStyle,
            selectedHeaderStyle = selectedHeaderStyle,
            selectedFooterStyle = selectedFooterStyle,
            selectedPet = selectedPet,
            selectedAccessory = selectedAccessory
        )
    }

    val designPalette = remember(
        selectedLivingTheme,
        selectedFontStyle,
        selectedButtonStyle
    ) {
        resolveDynamicCardPalette(
            themeId = selectedLivingTheme,
            fontStyleId = selectedFontStyle,
            buttonStyleId = selectedButtonStyle
        )
    }

    YazimKasifiTheme(
        typography = AppAppearanceState.buildAppTypography(selectedFontStyle)
    ) {
        CompositionLocalProvider(
            LocalAppAppearance provides appearanceSnapshot,
            LocalAppDesignPalette provides designPalette
        ) {
            LivingWorldBackdrop(themeId = selectedLivingTheme) {
                ProvideTextStyle(
                    value = TextStyle(fontFamily = designPalette.fontFamily)
                ) {
                    Scaffold(
                        modifier = Modifier.fillMaxSize(),
                        containerColor = Color.Transparent,
                        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                        topBar = {
                            TopHeaderBar(
                                playerName = uiState.profile.playerName,
                                totalStars = uiState.profile.totalStars,
                                streak = uiState.profile.streak,
                                soundEnabled = uiState.profile.soundEnabled,
                                onEditNameClick = { viewModel.openNameDialog() },
                                onToggleSoundClick = { viewModel.toggleSound() },
                                headerStyleId = selectedHeaderStyle
                            )
                        },
                        bottomBar = {
                            if (uiState.activeGameId == null && !uiState.isAdventureQuestsOpen && !uiState.isCustomWordsOpen) {
                                BottomNavBar(
                                    currentTab = uiState.currentTab,
                                    onSelectTab = { viewModel.selectTab(it) },
                                    footerStyleId = selectedFooterStyle,
                                    buttonStyleId = selectedButtonStyle
                                )
                            }
                        }
                    ) { innerPadding ->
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
                GameType.TRAFFIC_SIGNS.id -> {
                    TrafficSignsGameScreen(
                        onAddStars = { starsEarned ->
                            viewModel.addBonusStars(starsEarned)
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
                GameType.ROCKET_MATH.id -> {
                    RocketMathGameScreen(
                        onAddStars = { starsEarned ->
                            viewModel.addBonusStars(starsEarned)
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
                GameType.CLOCK_EXPLORER.id -> {
                    ClockExplorerGameScreen(
                        onAddStars = { starsEarned ->
                            viewModel.addBonusStars(starsEarned)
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
                GameType.MULTIPLICATION_BALLOONS.id -> {
                    MultiplicationBalloonsGameScreen(
                        onAddStars = { starsEarned ->
                            viewModel.addBonusStars(starsEarned)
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
                GameType.SAFE_LIFE_EXPLORER.id -> {
                    SafeLifeExplorerGameScreen(
                        onAddStars = { starsEarned ->
                            viewModel.addStars(starsEarned)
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
                GameType.PLACE_VALUE_COMPARE.id -> {
                    PlaceValueCompareGameScreen(
                        onAddStars = { starsEarned ->
                            viewModel.addStars(starsEarned)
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
                GameType.SHAPES_AND_MONEY.id -> {
                    ShapesAndMoneyGameScreen(
                        onAddStars = { starsEarned ->
                            viewModel.addStars(starsEarned)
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
                GameType.HEALTHY_LIVING.id -> {
                    HealthyLivingGameScreen(
                        onAddStars = { starsEarned ->
                            viewModel.addStars(starsEarned)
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
                GameType.SEASONS_DIRECTIONS.id -> {
                    SeasonsDirectionsGameScreen(
                        onAddStars = { starsEarned ->
                            viewModel.addStars(starsEarned)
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
                GameType.CAUSE_EFFECT_MONSTER.id -> {
                    CauseEffectMonsterGameScreen(
                        onAddStars = { starsEarned ->
                            viewModel.addStars(starsEarned)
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
                GameType.TIME_TRAIN_SEQUENCE.id -> {
                    TimeTrainSequenceGameScreen(
                        onAddStars = { starsEarned ->
                            viewModel.addStars(starsEarned)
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
                GameType.DETECTIVE_OWL_5N1K.id -> {
                    DetectiveOwl5N1KGameScreen(
                        onAddStars = { starsEarned ->
                            viewModel.addStars(starsEarned)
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
                GameType.CONJUNCTION_BRIDGE.id -> {
                    ConjunctionBridgeGameScreen(
                        onAddStars = { starsEarned ->
                            viewModel.addStars(starsEarned)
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
                GameType.HEALTHY_HABITS_WHEEL.id -> {
                    HealthyHabitsWheelGameScreen(
                        onAddStars = { starsEarned ->
                            viewModel.addStars(starsEarned)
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
                GameType.TRAFFIC_SHAPE_MEANING.id -> {
                    TrafficShapeMeaningGameScreen(
                        onAddStars = { starsEarned ->
                            viewModel.addStars(starsEarned)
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
                GameType.REGROUPING_SUBTRACTION.id -> {
                    RegroupingSubtractionGameScreen(
                        onAddStars = { starsEarned ->
                            viewModel.addStars(starsEarned)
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
                GameType.MENTAL_SUBTRACTION_SURFER.id -> {
                    MentalSubtractionSurferGameScreen(
                        onAddStars = { starsEarned ->
                            viewModel.addStars(starsEarned)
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
                GameType.SECRET_VAULT_MISSING.id -> {
                    SecretVaultMissingNumberGameScreen(
                        onAddStars = { starsEarned ->
                            viewModel.addStars(starsEarned)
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
                GameType.HEALTHY_PLATE_FOOD.id -> {
                    HealthyPlateFoodGameScreen(
                        onAddStars = { starsEarned ->
                            viewModel.addStars(starsEarned)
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
                GameType.SEASONAL_PRODUCE_BASKET.id -> {
                    SeasonalProduceBasketGameScreen(
                        onAddStars = { starsEarned ->
                            viewModel.addStars(starsEarned)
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
                GameType.HYGIENE_SAVING_HERO.id -> {
                    HygieneSavingHeroGameScreen(
                        onAddStars = { starsEarned ->
                            viewModel.addStars(starsEarned)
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
                GameType.MARKET_TWO_STEP_MATH.id -> {
                    MarketTwoStepMathGameScreen(
                        onAddStars = { starsEarned ->
                            viewModel.addStars(starsEarned)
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
                GameType.SAFE_CROSSING_SIMULATOR.id -> {
                    SafeCrossingSimulatorGameScreen(
                        onAddStars = { starsEarned ->
                            viewModel.addStars(starsEarned)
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
                GameType.TRAFFIC_LIGHTS_POLICE.id -> {
                    TrafficLightsAndPoliceGameScreen(
                        onAddStars = { starsEarned ->
                            viewModel.addStars(starsEarned)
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
                GameType.ENGLISH_COLORS_NUMBERS.id -> {
                    EnglishColorsNumbersGameScreen(
                        onAddStars = { starsEarned ->
                            viewModel.addStars(starsEarned)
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
                GameType.ENGLISH_ANIMALS_GREETINGS.id -> {
                    EnglishAnimalsGreetingsGameScreen(
                        onAddStars = { starsEarned ->
                            viewModel.addStars(starsEarned)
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
                GameType.ENGLISH_WORD_BUILDER.id -> {
                    EnglishWordBuilderGameScreen(
                        onAddStars = { starsEarned ->
                            viewModel.addStars(starsEarned)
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
                GameType.ENGLISH_CLASSROOM_OBJECTS.id -> {
                    EnglishClassroomObjectsGameScreen(
                        onAddStars = { starsEarned ->
                            viewModel.addStars(starsEarned)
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
                GameType.ENGLISH_BODY_PARTS.id -> {
                    EnglishBodyPartsGameScreen(
                        onAddStars = { starsEarned ->
                            viewModel.addStars(starsEarned)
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
                GameType.ENGLISH_FRUITS_FOOD.id -> {
                    EnglishFruitsFoodGameScreen(
                        onAddStars = { starsEarned ->
                            viewModel.addStars(starsEarned)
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
                GameType.ENGLISH_FAMILY_FEELINGS.id -> {
                    EnglishFamilyFeelingsGameScreen(
                        onAddStars = { starsEarned ->
                            viewModel.addStars(starsEarned)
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
                GameType.ENGLISH_HAIR_SALON.id -> {
                    HairSalonStudioGameScreen(
                        onAddStars = { starsEarned ->
                            viewModel.addStars(starsEarned)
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
                GameType.ENGLISH_MAGIC_EYES.id -> {
                    MagicEyesExplorerGameScreen(
                        onAddStars = { starsEarned ->
                            viewModel.addStars(starsEarned)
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
                GameType.ENGLISH_BODY_MAP_PINPOINT.id -> {
                    BodyMapPinpointGameScreen(
                        onAddStars = { starsEarned ->
                            viewModel.addStars(starsEarned)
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
                GameType.ENGLISH_AVATAR_DETECTIVE.id -> {
                    AvatarLookBuilderGameScreen(
                        onAddStars = { starsEarned ->
                            viewModel.addStars(starsEarned)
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
                GameType.ENGLISH_ROBOT_DOCTOR.id -> {
                    RobotBodyDoctorGameScreen(
                        onAddStars = { starsEarned ->
                            viewModel.addStars(starsEarned)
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
                GameType.ENGLISH_TRACE_SPELL.id -> {
                    TraceAndSpellWordsGameScreen(
                        onAddStars = { starsEarned ->
                            viewModel.addStars(starsEarned)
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
                GameType.ENGLISH_SIMON_SAYS_ARENA.id -> {
                    SimonSaysBodyRushGameScreen(
                        onAddStars = { starsEarned ->
                            viewModel.addStars(starsEarned)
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
                                totalStars = uiState.profile.totalStars,
                                equippedCostumeId = selectedPet,
                                equippedAccessoryId = selectedAccessory,
                                equippedThemeId = selectedLivingTheme,
                                equippedFontId = selectedFontStyle,
                                equippedButtonStyleId = selectedButtonStyle,
                                selectedBackCardStyle = selectedBackCardStyle,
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
                        BottomTab.DAILY -> {
                            DailyAcademyScreen(
                                totalStars = uiState.profile.totalStars,
                                selectedBackCardStyle = selectedBackCardStyle,
                                equippedThemeId = selectedLivingTheme,
                                equippedFontId = selectedFontStyle,
                                equippedButtonStyleId = selectedButtonStyle,
                                onAddStars = { starsEarned ->
                                    viewModel.addStars(starsEarned)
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
                                },
                                equippedThemeId = selectedLivingTheme,
                                equippedFontId = selectedFontStyle,
                                equippedButtonStyleId = selectedButtonStyle,
                                equippedCostumeId = selectedPet,
                                equippedAccessoryId = selectedAccessory
                            )
                        }
                        BottomTab.STORE -> {
                            StoreScreen(
                                availableStars = uiState.profile.totalStars,
                                onSpendStars = { amount ->
                                    viewModel.spendStars(amount)
                                },
                                onAddStars = { amount ->
                                    viewModel.addStars(amount)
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
                                selectedPet = selectedPet,
                                selectedAccessory = selectedAccessory,
                                selectedLivingTheme = selectedLivingTheme,
                                selectedFontStyle = selectedFontStyle,
                                selectedButtonStyle = selectedButtonStyle,
                                selectedBackCardStyle = selectedBackCardStyle,
                                selectedHeaderStyle = selectedHeaderStyle,
                                selectedFooterStyle = selectedFooterStyle,
                                onPetChanged = { selectedPet = it },
                                onAccessoryChanged = { selectedAccessory = it },
                                onThemeChanged = { selectedLivingTheme = it },
                                onFontChanged = { selectedFontStyle = it },
                                onButtonStyleChanged = { selectedButtonStyle = it },
                                onBackCardChanged = { selectedBackCardStyle = it },
                                onHeaderStyleChanged = { selectedHeaderStyle = it },
                                onFooterStyleChanged = { selectedFooterStyle = it }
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
        }
    }
    }

    CompositionLocalProvider(
        LocalAppAppearance provides appearanceSnapshot,
        LocalAppDesignPalette provides designPalette
    ) {
        ProvideTextStyle(value = TextStyle(fontFamily = designPalette.fontFamily)) {
            uiState.selectedGamePreview?.let { game ->
                GamePreviewDialog(
                    game = game,
                    onDismiss = { viewModel.dismissGamePreview() },
                    onGoToDictionary = {
                        viewModel.dismissGamePreview()
                        viewModel.selectTab(BottomTab.DAILY)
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
    }
}
