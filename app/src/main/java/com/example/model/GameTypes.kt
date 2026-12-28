package com.example.model

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector

object AppConstants {
    const val APP_VERSION = "v1.5.03"
    const val DEFAULT_PLAYER_NAME = "Minik Kâşif"
}

enum class SubjectCategory(val label: String) {
    ALL("Tümü"),
    TURKISH("Türkçe"),
    MATH("Matematik"),
    LIFE_SCIENCE("Hayat Bilgisi"),
    ENGLISH("İngilizce")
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
    STORY_WORKSHOP(11),
    TRAFFIC_SIGNS(12),
    ROCKET_MATH(13),
    CLOCK_EXPLORER(14),
    MULTIPLICATION_BALLOONS(15),
    SAFE_LIFE_EXPLORER(16),
    PLACE_VALUE_COMPARE(17),
    SHAPES_AND_MONEY(18),
    HEALTHY_LIVING(19),
    SEASONS_DIRECTIONS(20),
    CAUSE_EFFECT_MONSTER(21),
    TIME_TRAIN_SEQUENCE(22),
    DETECTIVE_OWL_5N1K(23),
    CONJUNCTION_BRIDGE(24),
    HEALTHY_HABITS_WHEEL(25),
    TRAFFIC_SHAPE_MEANING(26),
    REGROUPING_SUBTRACTION(27),
    MENTAL_SUBTRACTION_SURFER(28),
    SECRET_VAULT_MISSING(29),
    HEALTHY_PLATE_FOOD(30),
    SEASONAL_PRODUCE_BASKET(31),
    HYGIENE_SAVING_HERO(32),
    MARKET_TWO_STEP_MATH(33),
    SAFE_CROSSING_SIMULATOR(34),
    TRAFFIC_LIGHTS_POLICE(35),
    ENGLISH_COLORS_NUMBERS(36),
    ENGLISH_ANIMALS_GREETINGS(37),
    ENGLISH_WORD_BUILDER(38),
    ENGLISH_CLASSROOM_OBJECTS(39),
    ENGLISH_BODY_PARTS(40),
    ENGLISH_FRUITS_FOOD(41),
    ENGLISH_FAMILY_FEELINGS(42),
    ENGLISH_HAIR_SALON(43),
    ENGLISH_MAGIC_EYES(44),
    ENGLISH_BODY_MAP_PINPOINT(45),
    ENGLISH_AVATAR_DETECTIVE(46),
    ENGLISH_ROBOT_DOCTOR(47),
    ENGLISH_TRACE_SPELL(48),
    ENGLISH_SIMON_SAYS_ARENA(49);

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
    val icon: ImageVector,
    val subject: SubjectCategory = SubjectCategory.TURKISH,
    val subCategory: String = ""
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
    DAILY("daily", "Günlük"),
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
