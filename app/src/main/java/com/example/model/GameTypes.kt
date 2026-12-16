package com.example.model

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector

object AppConstants {
    const val APP_VERSION = "v1.4.1"
    const val DEFAULT_PLAYER_NAME = "Minik Kâşif"
}

enum class GameType(val id: Int) {
    BALLOON_POP(1),
    SPACE_BRIDGE(2),
    WORD_MECHANIC(3),
    EXPRESS_TRAIN(4),
    MEMORY_MATCH(5),
    TIME_RUSH(6),
    SENTENCE_DETECTIVE(7),
    VOICE_DICTATION(8),
    FRIEND_DUEL(9),
    POTION_CAULDRON(10),
    STORY_WORKSHOP(11);

    companion object {
        fun fromId(id: Int?): GameType? = entries.firstOrNull { it.id == id }
    }
}

data class WordItem(
    val id: Int,
    val wrong: String,
    val correct: String,
    val level: Int,
    val tip: String
)

data class WordStat(
    val wordId: Int,
    val correctCount: Int = 0,
    val wrongCount: Int = 0,
    val lastSeen: Long = 0L,
    val isFavorite: Boolean = false
) {
    val totalAttempts: Int get() = correctCount + wrongCount
    val accuracyPercent: Int
        get() = if (totalAttempts == 0) 0 else ((correctCount * 100f) / totalAttempts).toInt()
}

data class UserProfile(
    val playerName: String = AppConstants.DEFAULT_PLAYER_NAME,
    val hasCompletedOnboarding: Boolean = false,
    val totalStars: Int = 0,
    val streak: Int = 1,
    val lastActiveDate: String = "",
    val totalSolved: Int = 0,
    val totalCorrect: Int = 0,
    val soundEnabled: Boolean = true,
    val wordStats: Map<Int, WordStat> = emptyMap()
) {
    val accuracyPercent: Int
        get() = if (totalSolved == 0) 0 else ((totalCorrect * 100f) / totalSolved).toInt()
}

data class LevelProgress(
    val level: Int,
    val title: String,
    val totalWords: Int,
    val practicedWords: Int,
    val masteredWords: Int,
    val accuracyPercent: Int
)

data class WordNeedPractice(
    val word: WordItem,
    val stat: WordStat
)

data class GameModeInfo(
    val id: Int,
    val title: String,
    val subtitle: String,
    val description: String,
    val badgeText: String,
    val accentColor: Color,
    val containerColor: Color,
    val icon: ImageVector
)

data class StorePreviewItem(
    val id: String,
    val title: String,
    val description: String,
    val starCost: Int,
    val icon: ImageVector,
    val accentColor: Color
)

enum class BottomTab(val route: String, val label: String) {
    GAMES("games", "Oyunlar"),
    DICTIONARY("dictionary", "Sözlük"),
    STATS("stats", "İstatistikler"),
    STORE("store", "Mağaza")
}

enum class DictionaryFilter(val label: String) {
    ALL("Tümü"),
    LEVEL_1("Seviye 1"),
    LEVEL_2("Seviye 2"),
    LEVEL_3("Seviye 3"),
    FAVORITES("Favoriler")
}

enum class SoundType {
    POP,
    DING_DONG,
    BOING,
    LEVEL_COMPLETE
}
