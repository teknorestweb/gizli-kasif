package com.example.ui.screens

import android.content.Context
import android.media.MediaPlayer
import android.speech.tts.TextToSpeech
import java.util.Locale

object VoiceAudioManager {
    private var mediaPlayer: MediaPlayer? = null
    private var tts: TextToSpeech? = null
    private var ttsReady: Boolean = false
    private var ttsInitializing: Boolean = false
    private var pendingFallbackText: String? = null
    private var enTts: TextToSpeech? = null
    private var enTtsReady: Boolean = false
    private var enTtsInitializing: Boolean = false
    private var pendingEnFallbackText: String? = null

    fun initFallback(context: Context) {
        if (tts != null || ttsInitializing) return
        val appContext = context.applicationContext
        ttsInitializing = true
        try {
            var engine: TextToSpeech? = null
            engine = TextToSpeech(appContext) { status ->
                ttsInitializing = false
                if (status == TextToSpeech.SUCCESS) {
                    val trLocale = Locale.forLanguageTag("tr-TR")
                    var res = engine?.setLanguage(trLocale) ?: TextToSpeech.LANG_NOT_SUPPORTED
                    if (res == TextToSpeech.LANG_MISSING_DATA ||
                        res == TextToSpeech.LANG_NOT_SUPPORTED
                    ) {
                        res = engine?.setLanguage(Locale.getDefault()) ?: TextToSpeech.LANG_NOT_SUPPORTED
                    }
                    engine?.setSpeechRate(0.90f)
                    ttsReady = res != TextToSpeech.LANG_MISSING_DATA &&
                        res != TextToSpeech.LANG_NOT_SUPPORTED
                    val queued = pendingFallbackText
                    pendingFallbackText = null
                    if (ttsReady && !queued.isNullOrBlank()) {
                        try {
                            engine?.speak(
                                queued,
                                TextToSpeech.QUEUE_FLUSH,
                                null,
                                "v_fallback_${queued.hashCode()}"
                            )
                        } catch (_: Exception) {
                        }
                    }
                } else {
                    ttsReady = false
                    pendingFallbackText = null
                }
            }
            tts = engine
        } catch (_: Exception) {
            ttsInitializing = false
            ttsReady = false
            pendingFallbackText = null
        }
    }

    fun playHumanVoice(context: Context, rawName: String, fallbackText: String) {
        stopPlaybackOnly()
        val appContext = context.applicationContext
        try {
            val resId = appContext.resources.getIdentifier(rawName, "raw", appContext.packageName)
            if (resId != 0) {
                val player = MediaPlayer.create(appContext, resId)
                if (player != null) {
                    mediaPlayer = player
                    player.setOnCompletionListener { mp ->
                        releasePlayer(mp)
                    }
                    player.setOnErrorListener { mp, _, _ ->
                        releasePlayer(mp)
                        speakFallback(appContext, fallbackText)
                        true
                    }
                    player.start()
                    return
                }
            }
        } catch (_: Exception) {
            stopPlaybackOnly()
        }
        speakFallback(appContext, fallbackText)
    }

    private val ttsCleanRegex = Regex(
        "[\u2022\u2190-\u21FF\u2300-\u23FF\u25A0-\u2BFF\uFE00-\uFE0F\u200D]|[\\uD800-\\uDBFF][\\uDC00-\\uDFFF]"
    )

    fun cleanTurkishTtsText(text: String): String {
        return ttsCleanRegex.replace(text, " ").trim().replace(Regex("\\s+"), " ")
    }

    fun computeTurkishMp3Key(text: String): String {
        val clean = cleanTurkishTtsText(text)
        val md = java.security.MessageDigest.getInstance("MD5")
        val digest = md.digest(clean.toByteArray(Charsets.UTF_8))
        val hex = digest.joinToString("") { "%02x".format(it) }.take(10)
        return "tr_q_$hex"
    }

    fun speakTurkishSmart(context: Context, text: String) {
        val clean = cleanTurkishTtsText(text)
        if (clean.isBlank()) return
        val key = computeTurkishMp3Key(clean)
        playHumanVoice(context, key, clean)
    }

    fun speakFallback(context: Context, text: String) {
        val clean = cleanTurkishTtsText(text).ifBlank { return }
        stopPlaybackOnly()
        val appContext = context.applicationContext
        if (ttsReady && tts != null) {
            try {
                tts?.speak(
                    clean,
                    TextToSpeech.QUEUE_FLUSH,
                    null,
                    "v_fallback_${clean.hashCode()}"
                )
            } catch (_: Exception) {
            }
        } else {
            pendingFallbackText = clean
            initFallback(appContext)
        }
    }

    fun playPetVoice(context: Context, petNameOrEmoji: String) {
        val rawName = when {
            petNameOrEmoji.contains("Tilki") || petNameOrEmoji.contains("🦊") -> "pet_fox"
            petNameOrEmoji.contains("Baykuş") || petNameOrEmoji.contains("🦉") -> "pet_owl"
            petNameOrEmoji.contains("Panda") || petNameOrEmoji.contains("🐼") -> "pet_panda"
            petNameOrEmoji.contains("Kedi") || petNameOrEmoji.contains("🐱") -> "pet_cat"
            petNameOrEmoji.contains("Köpek") || petNameOrEmoji.contains("🐶") -> "pet_dog"
            petNameOrEmoji.contains("Tavşan") || petNameOrEmoji.contains("🐰") -> "pet_rabbit"
            petNameOrEmoji.contains("Ayıcık") || petNameOrEmoji.contains("🐻") -> "pet_bear"
            petNameOrEmoji.contains("Aslan") || petNameOrEmoji.contains("🦁") -> "pet_lion"
            petNameOrEmoji.contains("Ejderha") || petNameOrEmoji.contains("🐉") -> "pet_dragon"
            petNameOrEmoji.contains("Tekboynuz") || petNameOrEmoji.contains("🦄") -> "pet_unicorn"
            else -> ""
        }
        val fallback = getPetVoiceLine(petNameOrEmoji)
        if (rawName.isNotEmpty()) {
            playHumanVoice(context, rawName, fallback)
        } else {
            speakTurkishSmart(context, fallback)
        }
    }

    fun playCelebrationVoice(context: Context, isCorrect: Boolean, customFallback: String = "") {
        val rawName = if (isCorrect) {
            listOf("voice_correct_1", "voice_correct_2", "voice_correct_3").random()
        } else {
            listOf("voice_wrong_1", "voice_wrong_2").random()
        }
        val fallback = customFallback.ifBlank {
            if (isCorrect) {
                "Harika! Doğru cevap, böyle devam et şampiyon!"
            } else {
                "Üzülme, bir daha deneyelim. Sen bunu başarabilirsin!"
            }
        }
        playHumanVoice(context, rawName, fallback)
    }

    private fun initEnglishFallback(context: Context) {
        if (enTts != null || enTtsInitializing) return
        val appContext = context.applicationContext
        enTtsInitializing = true
        try {
            var engine: TextToSpeech? = null
            engine = TextToSpeech(appContext) { status ->
                enTtsInitializing = false
                if (status == TextToSpeech.SUCCESS) {
                    var res = engine?.setLanguage(Locale.US) ?: TextToSpeech.LANG_NOT_SUPPORTED
                    if (res == TextToSpeech.LANG_MISSING_DATA ||
                        res == TextToSpeech.LANG_NOT_SUPPORTED
                    ) {
                        res = engine?.setLanguage(Locale.ENGLISH) ?: TextToSpeech.LANG_NOT_SUPPORTED
                    }
                    engine?.setSpeechRate(0.88f)
                    enTtsReady = res != TextToSpeech.LANG_MISSING_DATA &&
                        res != TextToSpeech.LANG_NOT_SUPPORTED
                    val queued = pendingEnFallbackText
                    pendingEnFallbackText = null
                    if (enTtsReady && !queued.isNullOrBlank()) {
                        try {
                            engine?.speak(
                                queued,
                                TextToSpeech.QUEUE_FLUSH,
                                null,
                                "v_en_fallback_${queued.hashCode()}"
                            )
                        } catch (_: Exception) {
                        }
                    }
                } else {
                    enTtsReady = false
                    pendingEnFallbackText = null
                }
            }
            enTts = engine
        } catch (_: Exception) {
            enTtsInitializing = false
            enTtsReady = false
            pendingEnFallbackText = null
        }
    }

    private fun speakEnglishFallback(context: Context, englishText: String) {
        if (englishText.isBlank()) return
        stopPlaybackOnly()
        val appContext = context.applicationContext
        if (enTtsReady && enTts != null) {
            try {
                enTts?.speak(
                    englishText,
                    TextToSpeech.QUEUE_FLUSH,
                    null,
                    "v_en_fallback_${englishText.hashCode()}"
                )
            } catch (_: Exception) {
            }
        } else {
            pendingEnFallbackText = englishText
            initEnglishFallback(appContext)
        }
    }

    fun playEnglishWord(context: Context, rawKey: String, englishText: String) {
        stopPlaybackOnly()
        val appContext = context.applicationContext
        try {
            if (rawKey.isNotBlank()) {
                val resId = appContext.resources.getIdentifier(rawKey, "raw", appContext.packageName)
                if (resId != 0) {
                    val player = MediaPlayer.create(appContext, resId)
                    if (player != null) {
                        mediaPlayer = player
                        player.setOnCompletionListener { mp ->
                            releasePlayer(mp)
                        }
                        player.setOnErrorListener { mp, _, _ ->
                            releasePlayer(mp)
                            speakEnglishFallback(appContext, englishText)
                            true
                        }
                        player.start()
                        return
                    }
                }
            }
        } catch (_: Exception) {
            stopPlaybackOnly()
        }
        speakEnglishFallback(appContext, englishText)
    }

    private fun releasePlayer(mp: MediaPlayer?) {
        if (mp == null) return
        try {
            mp.release()
        } catch (_: Exception) {
        }
        if (mediaPlayer === mp) {
            mediaPlayer = null
        }
    }

    private fun stopPlaybackOnly() {
        val current = mediaPlayer
        mediaPlayer = null
        if (current != null) {
            try {
                if (current.isPlaying) current.stop()
            } catch (_: Exception) {
            }
            try {
                current.release()
            } catch (_: Exception) {
            }
        }
        try {
            tts?.stop()
        } catch (_: Exception) {
        }
        try {
            enTts?.stop()
        } catch (_: Exception) {
        }
    }

    fun stopAll() {
        pendingFallbackText = null
        pendingEnFallbackText = null
        stopPlaybackOnly()
    }
}
