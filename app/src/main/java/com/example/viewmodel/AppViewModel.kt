package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.SoundEngine
import com.example.data.WordsData
import com.example.model.BottomTab
import com.example.model.DictionaryFilter
import com.example.model.GameModeInfo
import com.example.model.GameType
import com.example.model.LevelProgress
import com.example.model.SoundType
import com.example.model.UserProfile
import com.example.model.WordItem
import com.example.model.WordNeedPractice
import com.example.model.WordStat
import com.example.storage.ProfileStorage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Locale

data class AppUiState(
    val profile: UserProfile = UserProfile(),
    val currentTab: BottomTab = BottomTab.GAMES,
    val dictionaryFilter: DictionaryFilter = DictionaryFilter.ALL,
    val searchQuery: String = "",
    val selectedGamePreview: GameModeInfo? = null,
    val activeGameId: Int? = null,
    val isAdventureQuestsOpen: Boolean = false,
    val isCustomWordsOpen: Boolean = false,
    val isNameDialogVisible: Boolean = false,
    val allWords: List<WordItem> = WordsData.words,
    val customWords: List<WordItem> = emptyList(),
    val filteredWords: List<WordItem> = WordsData.words,
    val levelProgressList: List<LevelProgress> = emptyList(),
    val wordsNeedingPractice: List<WordNeedPractice> = emptyList(),
    val favoriteCount: Int = 0
)

class AppViewModel(application: Application) : AndroidViewModel(application) {

    private val storage = ProfileStorage(application.applicationContext)
    private val soundEngine = SoundEngine()
    private val trLocale = Locale("tr", "TR")

    private val currentTabFlow = MutableStateFlow(BottomTab.GAMES)
    private val filterFlow = MutableStateFlow(DictionaryFilter.ALL)
    private val searchFlow = MutableStateFlow("")
    private val selectedGameFlow = MutableStateFlow<GameModeInfo?>(null)
    private val activeGameIdFlow = MutableStateFlow<Int?>(null)
    private val adventureQuestsOpenFlow = MutableStateFlow(false)
    private val customWordsOpenFlow = MutableStateFlow(false)
    private val nameDialogFlow = MutableStateFlow(false)

    private data class OverlayNavState(
        val gamePreview: GameModeInfo?,
        val activeGameId: Int?,
        val adventureOpen: Boolean,
        val customWordsOpen: Boolean,
        val showNameDialog: Boolean
    )

    val uiState: StateFlow<AppUiState> = combine(
        storage.profileFlow,
        storage.customWordsFlow,
        currentTabFlow,
        combine(filterFlow, searchFlow) { filter, query -> filter to query },
        combine(
            selectedGameFlow,
            activeGameIdFlow,
            adventureQuestsOpenFlow,
            customWordsOpenFlow,
            nameDialogFlow
        ) { game, activeId, adventureOpen, customOpen, dialog ->
            OverlayNavState(game, activeId, adventureOpen, customOpen, dialog)
        }
    ) { profile, customWords, tab, filterAndQuery, overlay ->
        val (filter, query) = filterAndQuery
        val (gamePreview, activeGameId, adventureOpen, customWordsOpen, showNameDialog) = overlay
        soundEngine.isEnabled = profile.soundEnabled

        val combinedWords = WordsData.words + customWords
        val trimmedQuery = query.trim().lowercase(trLocale)
        val filtered = combinedWords.filter { word ->
            val stat = profile.wordStats[word.id]
            val matchesFilter = when (filter) {
                DictionaryFilter.ALL -> true
                DictionaryFilter.LEVEL_1 -> word.level == 1
                DictionaryFilter.LEVEL_2 -> word.level == 2
                DictionaryFilter.LEVEL_3 -> word.level == 3
                DictionaryFilter.FAVORITES -> stat?.isFavorite == true
            }
            val matchesSearch = if (trimmedQuery.isEmpty()) {
                true
            } else {
                word.correct.lowercase(trLocale).contains(trimmedQuery) ||
                    word.wrong.lowercase(trLocale).contains(trimmedQuery) ||
                    word.tip.lowercase(trLocale).contains(trimmedQuery)
            }
            matchesFilter && matchesSearch
        }

        val levelProgress = (1..3).map { level ->
            val levelWords = combinedWords.filter { it.level == level }
            var practiced = 0
            var mastered = 0
            var correctSum = 0
            var attemptSum = 0
            levelWords.forEach { word ->
                val stat = profile.wordStats[word.id]
                if (stat != null && stat.totalAttempts > 0) {
                    practiced++
                    correctSum += stat.correctCount
                    attemptSum += stat.totalAttempts
                    if (stat.correctCount >= 2 && stat.accuracyPercent >= 70) {
                        mastered++
                    }
                }
            }
            val accuracy = if (attemptSum == 0) 0 else ((correctSum * 100f) / attemptSum).toInt()
            val title = when (level) {
                1 -> "Seviye 1 • Temel Kelimeler"
                2 -> "Seviye 2 • Dikkat İsteyenler"
                else -> "Seviye 3 • Usta Kâşif"
            }
            LevelProgress(
                level = level,
                title = title,
                totalWords = levelWords.size,
                practicedWords = practiced,
                masteredWords = mastered,
                accuracyPercent = accuracy
            )
        }

        val needPractice = combinedWords.mapNotNull { word ->
            val stat = profile.wordStats[word.id]
            if (stat != null && stat.wrongCount > 0) {
                WordNeedPractice(word = word, stat = stat)
            } else {
                null
            }
        }.sortedWith(
            compareByDescending<WordNeedPractice> { it.stat.wrongCount }
                .thenBy { it.stat.accuracyPercent }
        )

        val favCount = profile.wordStats.values.count { it.isFavorite }

        AppUiState(
            profile = profile,
            currentTab = tab,
            dictionaryFilter = filter,
            searchQuery = query,
            selectedGamePreview = gamePreview,
            activeGameId = activeGameId,
            isAdventureQuestsOpen = adventureOpen,
            isCustomWordsOpen = customWordsOpen,
            isNameDialogVisible = showNameDialog || !profile.hasCompletedOnboarding,
            allWords = combinedWords,
            customWords = customWords,
            filteredWords = filtered,
            levelProgressList = levelProgress,
            wordsNeedingPractice = needPractice,
            favoriteCount = favCount
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = AppUiState()
    )

    init {
        viewModelScope.launch {
            storage.ensureDailyStreakInitialized()
        }
    }

    fun selectTab(tab: BottomTab) {
        if (currentTabFlow.value != tab) {
            soundEngine.play(SoundType.POP)
            currentTabFlow.value = tab
        }
    }

    fun setDictionaryFilter(filter: DictionaryFilter) {
        soundEngine.play(SoundType.POP)
        filterFlow.value = filter
    }

    fun setSearchQuery(query: String) {
        searchFlow.value = query
    }

    fun toggleFavorite(wordId: Int) {
        soundEngine.play(SoundType.POP)
        viewModelScope.launch {
            storage.toggleFavorite(wordId)
        }
    }

    fun toggleSound() {
        val nextEnabled = !uiState.value.profile.soundEnabled
        soundEngine.isEnabled = nextEnabled
        if (nextEnabled) {
            soundEngine.play(SoundType.POP)
        }
        viewModelScope.launch {
            storage.setSoundEnabled(nextEnabled)
        }
    }

    fun openGame(game: GameModeInfo) {
        soundEngine.play(SoundType.POP)
        if (GameType.fromId(game.id) != null) {
            activeGameIdFlow.value = game.id
        } else {
            selectedGameFlow.value = game
        }
    }

    fun closeActiveGame() {
        activeGameIdFlow.value = null
    }

    fun openAdventureQuests() {
        soundEngine.play(SoundType.POP)
        adventureQuestsOpenFlow.value = true
    }

    fun closeAdventureQuests() {
        adventureQuestsOpenFlow.value = false
    }

    fun openCustomWords() {
        soundEngine.play(SoundType.POP)
        customWordsOpenFlow.value = true
    }

    fun closeCustomWords() {
        soundEngine.play(SoundType.POP)
        customWordsOpenFlow.value = false
    }

    fun addCustomWord(wrong: String, correct: String, level: Int, tip: String) {
        soundEngine.play(SoundType.DING_DONG)
        viewModelScope.launch {
            storage.addCustomWord(wrong, correct, level, tip)
        }
    }

    fun deleteCustomWord(wordId: Int) {
        soundEngine.play(SoundType.POP)
        viewModelScope.launch {
            storage.deleteCustomWord(wordId)
        }
    }

    fun claimQuestReward(stars: Int) {
        viewModelScope.launch {
            storage.addBonusStars(stars)
        }
    }

    fun addBonusStars(stars: Int) {
        if (stars <= 0) return
        viewModelScope.launch {
            storage.addBonusStars(stars)
        }
    }

    fun addStars(stars: Int) = addBonusStars(stars)

    fun spendStars(amount: Int): Boolean {
        if (amount <= 0) return true
        val available = uiState.value.profile.totalStars
        if (available < amount) return false
        viewModelScope.launch {
            storage.spendStars(amount)
        }
        return true
    }

    fun dismissGamePreview() {
        soundEngine.play(SoundType.POP)
        selectedGameFlow.value = null
    }

    fun recordGameResult(wordId: Int, isCorrect: Boolean, starsEarned: Int) {
        viewModelScope.launch {
            storage.recordAnswer(
                wordId = wordId,
                isCorrect = isCorrect,
                earnedStars = starsEarned
            )
        }
    }

    fun openNameDialog() {
        soundEngine.play(SoundType.POP)
        nameDialogFlow.value = true
    }

    fun dismissNameDialog() {
        soundEngine.play(SoundType.POP)
        nameDialogFlow.value = false
        if (!uiState.value.profile.hasCompletedOnboarding) {
            viewModelScope.launch {
                storage.savePlayerName(uiState.value.profile.playerName, markOnboardingDone = true)
            }
        }
    }

    fun savePlayerName(name: String) {
        soundEngine.play(SoundType.DING_DONG)
        nameDialogFlow.value = false
        viewModelScope.launch {
            storage.savePlayerName(name, markOnboardingDone = true)
        }
    }

    fun playSound(type: SoundType) {
        soundEngine.play(type)
    }

    fun getWordStat(wordId: Int): WordStat? = uiState.value.profile.wordStats[wordId]

    fun getSmartPracticeWords(count: Int = 10, levelFilter: Int? = null): List<WordItem> {
        return storage.getSmartPracticeWords(
            allWords = uiState.value.allWords,
            wordStats = uiState.value.profile.wordStats,
            count = count,
            levelFilter = levelFilter
        )
    }
}
