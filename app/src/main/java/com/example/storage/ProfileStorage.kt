package com.example.storage

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.AppConstants
import com.example.model.UserProfile
import com.example.model.WordItem
import com.example.model.WordStat
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

private val Context.profileDataStore: DataStore<Preferences> by preferencesDataStore(name = "yazim_kasifi_profile")

data class StoreAppearanceData(
    val selectedPet: String = "default",
    val selectedAccessory: String = "acc_none",
    val selectedLivingTheme: String = "theme_forest",
    val selectedFontStyle: String = "rounded",
    val selectedButtonStyle: String = "classic",
    val selectedBackCardStyle: String = "back_default",
    val selectedHeaderStyle: String = "hdr_default",
    val selectedFooterStyle: String = "ftr_default",
    val ownedCostumes: Set<String> = setOf("default"),
    val ownedAccessories: Set<String> = setOf("acc_none"),
    val ownedThemes: Set<String> = setOf("theme_forest"),
    val ownedFonts: Set<String> = setOf("rounded"),
    val ownedButtons: Set<String> = setOf("classic"),
    val ownedBackCards: Set<String> = setOf("back_default"),
    val ownedHeaders: Set<String> = setOf("hdr_default"),
    val ownedFooters: Set<String> = setOf("ftr_default")
)

class ProfileStorage(private val context: Context) {

    private val profileKey = stringPreferencesKey("user_profile_json")
    private val customWordsKey = stringPreferencesKey("custom_words_json")

    private val storePrefs by lazy {
        context.getSharedPreferences("yazim_kasifi_store", Context.MODE_PRIVATE)
    }
    private val accPrefs by lazy {
        context.getSharedPreferences("shop_accessory_prefs", Context.MODE_PRIVATE)
    }

    val profileFlow: Flow<UserProfile> = context.profileDataStore.data.map { prefs ->
        val raw = prefs[profileKey]
        if (raw.isNullOrBlank()) {
            val bonusAlreadyGiven = storePrefs.getBoolean("welcome_bonus_1000_given", false)
            val defaultStars = if (!bonusAlreadyGiven) 1000 else 0
            UserProfile(lastActiveDate = todayString(), totalStars = defaultStars)
        } else {
            decodeProfile(raw)
        }
    }

    val customWordsFlow: Flow<List<WordItem>> = context.profileDataStore.data.map { prefs ->
        val raw = prefs[customWordsKey]
        if (raw.isNullOrBlank()) emptyList() else decodeCustomWords(raw)
    }

    fun getStoreAppearance(): StoreAppearanceData {
        return StoreAppearanceData(
            selectedPet = storePrefs.getString("equipped_costume", "default") ?: "default",
            selectedAccessory = accPrefs.getString("selected_accessory", "acc_none") ?: "acc_none",
            selectedLivingTheme = storePrefs.getString("equipped_theme", "theme_forest") ?: "theme_forest",
            selectedFontStyle = storePrefs.getString("equipped_font", "rounded") ?: "rounded",
            selectedButtonStyle = storePrefs.getString("equipped_button_style", "classic") ?: "classic",
            selectedBackCardStyle = storePrefs.getString("selected_back_card_style", "back_default") ?: "back_default",
            selectedHeaderStyle = storePrefs.getString("equipped_header_style", "hdr_default") ?: "hdr_default",
            selectedFooterStyle = storePrefs.getString("equipped_footer_style", "ftr_default") ?: "ftr_default",
            ownedCostumes = (storePrefs.getStringSet("owned_costumes", setOf("default")) ?: setOf("default")) + "default",
            ownedAccessories = (accPrefs.getStringSet("owned_accessories", setOf("acc_none")) ?: setOf("acc_none")) + "acc_none",
            ownedThemes = (storePrefs.getStringSet("owned_themes", setOf("theme_forest")) ?: setOf("theme_forest")) + "theme_forest",
            ownedFonts = (storePrefs.getStringSet("owned_fonts", setOf("rounded")) ?: setOf("rounded")) + "rounded",
            ownedButtons = (storePrefs.getStringSet("owned_buttons", setOf("classic")) ?: setOf("classic")) + "classic",
            ownedBackCards = (storePrefs.getStringSet("owned_back_cards", setOf("back_default")) ?: setOf("back_default")) + "back_default",
            ownedHeaders = (storePrefs.getStringSet("owned_headers", setOf("hdr_default")) ?: setOf("hdr_default")) + "hdr_default",
            ownedFooters = (storePrefs.getStringSet("owned_footers", setOf("ftr_default")) ?: setOf("ftr_default")) + "ftr_default"
        )
    }

    fun saveSelectedPet(petId: String) {
        storePrefs.edit().putString("equipped_costume", petId).apply()
    }
    fun saveSelectedAccessory(accId: String) {
        accPrefs.edit().putString("selected_accessory", accId).apply()
    }
    fun saveSelectedTheme(themeId: String) {
        storePrefs.edit().putString("equipped_theme", themeId).apply()
    }
    fun saveSelectedFont(fontId: String) {
        storePrefs.edit().putString("equipped_font", fontId).apply()
    }
    fun saveSelectedButtonStyle(btnId: String) {
        storePrefs.edit().putString("equipped_button_style", btnId).apply()
    }
    fun saveSelectedBackCardStyle(cardId: String) {
        storePrefs.edit().putString("selected_back_card_style", cardId).apply()
    }
    fun saveSelectedHeaderStyle(headerId: String) {
        storePrefs.edit().putString("equipped_header_style", headerId).apply()
    }
    fun saveSelectedFooterStyle(footerId: String) {
        storePrefs.edit().putString("equipped_footer_style", footerId).apply()
    }
    fun saveOwnedCostumes(costumes: Set<String>) {
        storePrefs.edit().putStringSet("owned_costumes", costumes + "default").apply()
    }
    fun saveOwnedAccessories(accessories: Set<String>) {
        accPrefs.edit().putStringSet("owned_accessories", accessories + "acc_none").apply()
    }
    fun saveOwnedThemes(themes: Set<String>) {
        storePrefs.edit().putStringSet("owned_themes", themes + "theme_forest").apply()
    }
    fun saveOwnedFonts(fonts: Set<String>) {
        storePrefs.edit().putStringSet("owned_fonts", fonts + "rounded").apply()
    }
    fun saveOwnedButtons(buttons: Set<String>) {
        storePrefs.edit().putStringSet("owned_buttons", buttons + "classic").apply()
    }
    fun saveOwnedBackCards(cards: Set<String>) {
        storePrefs.edit().putStringSet("owned_back_cards", cards + "back_default").apply()
    }
    fun saveOwnedHeaders(headers: Set<String>) {
        storePrefs.edit().putStringSet("owned_headers", headers + "hdr_default").apply()
    }
    fun saveOwnedFooters(footers: Set<String>) {
        storePrefs.edit().putStringSet("owned_footers", footers + "ftr_default").apply()
    }

    suspend fun ensureDailyStreakInitialized() {
        val today = todayString()
        val yesterday = yesterdayString()
        context.profileDataStore.edit { prefs ->
            val current = prefs[profileKey]?.let { decodeProfile(it) }
                ?: UserProfile(lastActiveDate = today)

            val updatedStreak = when (current.lastActiveDate) {
                "" -> 1
                today -> current.streak.coerceAtLeast(1)
                yesterday -> current.streak + 1
                else -> 1
            }

            val bonusPrefs = context.getSharedPreferences("yazim_kasifi_store", Context.MODE_PRIVATE)
            val bonusAlreadyGiven = bonusPrefs.getBoolean("welcome_bonus_1000_given", false)
            val startingStars = if (!bonusAlreadyGiven) {
                bonusPrefs.edit().putBoolean("welcome_bonus_1000_given", true).apply()
                if (current.totalStars == 0) 1000 else current.totalStars
            } else {
                current.totalStars
            }

            val updated = current.copy(
                streak = updatedStreak,
                lastActiveDate = today,
                totalStars = startingStars.coerceAtLeast(0)
            )
            prefs[profileKey] = encodeProfile(updated)
        }
    }

    suspend fun savePlayerName(name: String, markOnboardingDone: Boolean = true) {
        val cleanName = name.trim().ifBlank { AppConstants.DEFAULT_PLAYER_NAME }
        updateProfile { current ->
            current.copy(
                playerName = cleanName,
                hasCompletedOnboarding = if (markOnboardingDone) true else current.hasCompletedOnboarding,
                lastActiveDate = current.lastActiveDate.ifBlank { todayString() }
            )
        }
    }

    suspend fun setSoundEnabled(enabled: Boolean) {
        updateProfile { current ->
            current.copy(soundEnabled = enabled)
        }
    }

    suspend fun toggleFavorite(wordId: Int) {
        updateProfile { current ->
            val existing = current.wordStats[wordId] ?: WordStat(wordId = wordId)
            val updatedStat = existing.copy(
                isFavorite = !existing.isFavorite,
                lastSeen = if (existing.lastSeen == 0L) System.currentTimeMillis() else existing.lastSeen
            )
            val updatedMap = current.wordStats.toMutableMap().apply {
                put(wordId, updatedStat)
            }
            current.copy(wordStats = updatedMap)
        }
    }

    suspend fun recordAnswer(wordId: Int, isCorrect: Boolean, earnedStars: Int = if (isCorrect) 3 else 0) {
        val now = System.currentTimeMillis()
        val today = todayString()
        updateProfile { current ->
            val existing = current.wordStats[wordId] ?: WordStat(wordId = wordId)
            val updatedStat = existing.copy(
                correctCount = existing.correctCount + if (isCorrect) 1 else 0,
                wrongCount = existing.wrongCount + if (!isCorrect) 1 else 0,
                lastSeen = now
            )
            val updatedMap = current.wordStats.toMutableMap().apply {
                put(wordId, updatedStat)
            }
            val safeEarned = earnedStars.coerceAtLeast(0)
            current.copy(
                totalStars = (current.totalStars + safeEarned).coerceAtLeast(0),
                totalSolved = current.totalSolved + 1,
                totalCorrect = current.totalCorrect + if (isCorrect) 1 else 0,
                lastActiveDate = today,
                wordStats = updatedMap
            )
        }
    }

    suspend fun addBonusStars(stars: Int) {
        if (stars <= 0) return
        updateProfile { current ->
            current.copy(totalStars = (current.totalStars + stars).coerceAtLeast(0))
        }
    }

    suspend fun spendStars(amount: Int) {
        if (amount <= 0) return
        updateProfile { current ->
            if (current.totalStars >= amount) {
                current.copy(totalStars = (current.totalStars - amount).coerceAtLeast(0))
            } else {
                current
            }
        }
    }

    suspend fun addCustomWord(wrong: String, correct: String, level: Int, tip: String) {
        val cleanWrong = wrong.trim()
        val cleanCorrect = correct.trim()
        if (cleanWrong.isEmpty() || cleanCorrect.isEmpty() || cleanWrong == cleanCorrect) return
        val clampedLevel = level.coerceIn(1, 3)
        val cleanTip = tip.trim().ifEmpty { "Doğru yazılışı '$cleanCorrect' şeklindedir." }

        context.profileDataStore.edit { prefs ->
            val current = prefs[customWordsKey]?.let { decodeCustomWords(it) } ?: emptyList()
            val nextId = (current.maxOfOrNull { it.id } ?: 1000).coerceAtLeast(1000) + 1
            val updated = current + WordItem(
                id = nextId,
                wrong = cleanWrong,
                correct = cleanCorrect,
                level = clampedLevel,
                tip = cleanTip
            )
            prefs[customWordsKey] = encodeCustomWords(updated)
        }
    }

    suspend fun deleteCustomWord(wordId: Int) {
        context.profileDataStore.edit { prefs ->
            val current = prefs[customWordsKey]?.let { decodeCustomWords(it) } ?: emptyList()
            val updated = current.filterNot { it.id == wordId }
            prefs[customWordsKey] = encodeCustomWords(updated)
        }
    }

    private suspend fun updateProfile(transform: (UserProfile) -> UserProfile) {
        context.profileDataStore.edit { prefs ->
            val current = prefs[profileKey]?.let { decodeProfile(it) }
                ?: UserProfile(lastActiveDate = todayString())
            val next = transform(current)
            prefs[profileKey] = encodeProfile(next)
        }
    }

    private fun encodeProfile(profile: UserProfile): String {
        val root = JSONObject()
        root.put("playerName", profile.playerName)
        root.put("hasCompletedOnboarding", profile.hasCompletedOnboarding)
        root.put("totalStars", profile.totalStars)
        root.put("streak", profile.streak)
        root.put("lastActiveDate", profile.lastActiveDate)
        root.put("totalSolved", profile.totalSolved)
        root.put("totalCorrect", profile.totalCorrect)
        root.put("soundEnabled", profile.soundEnabled)

        val statsArray = JSONArray()
        profile.wordStats.values.forEach { stat ->
            val obj = JSONObject()
            obj.put("wordId", stat.wordId)
            obj.put("correctCount", stat.correctCount)
            obj.put("wrongCount", stat.wrongCount)
            obj.put("lastSeen", stat.lastSeen)
            obj.put("isFavorite", stat.isFavorite)
            statsArray.put(obj)
        }
        root.put("wordStats", statsArray)
        return root.toString()
    }

    private fun decodeProfile(raw: String): UserProfile {
        return runCatching {
            val root = JSONObject(raw)
            val statsMap = mutableMapOf<Int, WordStat>()
            val statsArray = root.optJSONArray("wordStats") ?: JSONArray()
            for (i in 0 until statsArray.length()) {
                val obj = statsArray.getJSONObject(i)
                val wordId = obj.getInt("wordId")
                statsMap[wordId] = WordStat(
                    wordId = wordId,
                    correctCount = obj.optInt("correctCount", 0),
                    wrongCount = obj.optInt("wrongCount", 0),
                    lastSeen = obj.optLong("lastSeen", 0L),
                    isFavorite = obj.optBoolean("isFavorite", false)
                )
            }
            UserProfile(
                playerName = root.optString("playerName", AppConstants.DEFAULT_PLAYER_NAME)
                    .ifBlank { AppConstants.DEFAULT_PLAYER_NAME },
                hasCompletedOnboarding = root.optBoolean("hasCompletedOnboarding", false),
                totalStars = root.optInt("totalStars", 0).coerceAtLeast(0),
                streak = root.optInt("streak", 1).coerceAtLeast(1),
                lastActiveDate = root.optString("lastActiveDate", todayString()),
                totalSolved = root.optInt("totalSolved", 0),
                totalCorrect = root.optInt("totalCorrect", 0),
                soundEnabled = root.optBoolean("soundEnabled", true),
                wordStats = statsMap
            )
        }.getOrElse {
            UserProfile(lastActiveDate = todayString())
        }
    }

    private fun encodeCustomWords(words: List<WordItem>): String {
        val array = JSONArray()
        words.forEach { w ->
            val obj = JSONObject()
            obj.put("id", w.id)
            obj.put("wrong", w.wrong)
            obj.put("correct", w.correct)
            obj.put("level", w.level)
            obj.put("tip", w.tip)
            array.put(obj)
        }
        return array.toString()
    }

    private fun decodeCustomWords(raw: String): List<WordItem> {
        return runCatching {
            val array = JSONArray(raw)
            buildList {
                for (i in 0 until array.length()) {
                    val obj = array.getJSONObject(i)
                    val wrong = obj.optString("wrong", "").trim()
                    val correct = obj.optString("correct", "").trim()
                    if (wrong.isNotEmpty() && correct.isNotEmpty()) {
                        add(
                            WordItem(
                                id = obj.optInt("id", 1001 + i),
                                wrong = wrong,
                                correct = correct,
                                level = obj.optInt("level", 1).coerceIn(1, 3),
                                tip = obj.optString("tip", "")
                            )
                        )
                    }
                }
            }
        }.getOrElse { emptyList() }
    }

    private fun todayString(): String {
        val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        return fmt.format(Date())
    }

    private fun yesterdayString(): String {
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, -1)
        val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        return fmt.format(cal.time)
    }

    fun getSmartPracticeWords(
        allWords: List<WordItem>,
        wordStats: Map<Int, WordStat>,
        count: Int = 10,
        levelFilter: Int? = null
    ): List<WordItem> {
        val filtered = if (levelFilter != null) {
            allWords.filter { it.level == levelFilter }
        } else {
            allWords
        }
        val pool = filtered.ifEmpty { allWords }

        val scored = pool.map { word ->
            val st = wordStats[word.id]
            val wrong = st?.wrongCount ?: 0
            val correct = st?.correctCount ?: 0
            val priority = (wrong * 3.0) - correct + (kotlin.random.Random.nextDouble() * 2.0)
            word to priority
        }

        return scored
            .sortedByDescending { it.second }
            .take(count.coerceAtMost(scored.size).coerceAtLeast(0))
            .map { it.first }
    }
}
