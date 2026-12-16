package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import com.example.model.SoundType
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.min
import kotlin.math.sin

class SoundEngine {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    @Volatile
    var isEnabled: Boolean = true

    fun play(type: SoundType) {
        if (!isEnabled) return
        scope.launch {
            runCatching {
                val samples = when (type) {
                    SoundType.POP -> generatePop()
                    SoundType.DING_DONG -> generateDingDong()
                    SoundType.BOING -> generateBoing()
                    SoundType.LEVEL_COMPLETE -> generateLevelComplete()
                }
                playPcm(samples)
            }
        }
    }

    private fun generatePop(): ShortArray {
        val durationMs = 65
        val count = (SAMPLE_RATE * durationMs) / 1000
        val out = ShortArray(count)
        var phase = 0.0
        for (i in 0 until count) {
            val t = i.toDouble() / count
            val freq = 480.0 + (440.0 * t)
            val env = envelope(t, attack = 0.12, release = 0.45) * 0.45
            phase += 2.0 * PI * freq / SAMPLE_RATE
            out[i] = (sin(phase) * env * Short.MAX_VALUE).toInt().toShort()
        }
        return out
    }

    private fun generateDingDong(): ShortArray {
        val part1 = synthTone(freqStart = 587.33, freqEnd = 587.33, durationMs = 130, gain = 0.40)
        val part2 = synthTone(freqStart = 880.00, freqEnd = 880.00, durationMs = 240, gain = 0.45)
        return part1 + part2
    }

    private fun generateBoing(): ShortArray {
        val durationMs = 260
        val count = (SAMPLE_RATE * durationMs) / 1000
        val out = ShortArray(count)
        var phase = 0.0
        for (i in 0 until count) {
            val t = i.toDouble() / count
            val wobble = sin(t * 4.5 * PI) * 55.0 * (1.0 - t)
            val freq = 260.0 - (60.0 * t) + wobble
            val env = envelope(t, attack = 0.08, release = 0.35) * 0.38
            phase += 2.0 * PI * freq / SAMPLE_RATE
            out[i] = (sin(phase) * env * Short.MAX_VALUE).toInt().toShort()
        }
        return out
    }

    private fun generateLevelComplete(): ShortArray {
        val n1 = synthTone(523.25, 523.25, 110, 0.38)
        val n2 = synthTone(659.25, 659.25, 110, 0.38)
        val n3 = synthTone(783.99, 783.99, 120, 0.40)
        val n4 = synthTone(1046.50, 1046.50, 280, 0.45)
        return n1 + n2 + n3 + n4
    }

    private fun synthTone(
        freqStart: Double,
        freqEnd: Double,
        durationMs: Int,
        gain: Double
    ): ShortArray {
        val count = (SAMPLE_RATE * durationMs) / 1000
        val out = ShortArray(count)
        var phase = 0.0
        for (i in 0 until count) {
            val t = i.toDouble() / count
            val freq = freqStart + (freqEnd - freqStart) * t
            val env = envelope(t, attack = 0.08, release = 0.35) * gain
            phase += 2.0 * PI * freq / SAMPLE_RATE
            val fundamental = sin(phase)
            val harmonic = sin(phase * 2.0) * 0.15
            out[i] = ((fundamental + harmonic) * env * Short.MAX_VALUE)
                .toInt()
                .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                .toShort()
        }
        return out
    }

    private fun envelope(t: Double, attack: Double, release: Double): Double {
        return when {
            t < attack -> t / attack
            t > 1.0 - release -> min(1.0, (1.0 - t) / release).coerceAtLeast(0.0)
            else -> 1.0
        }
    }

    private fun playPcm(samples: ShortArray) {
        val byteSize = samples.size * 2
        val minBuf = AudioTrack.getMinBufferSize(
            SAMPLE_RATE,
            AudioFormat.CHANNEL_OUT_MONO,
            AudioFormat.ENCODING_PCM_16BIT
        )
        val bufferSize = maxOf(byteSize, minBuf)
        val track = AudioTrack.Builder()
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_GAME)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build()
            )
            .setAudioFormat(
                AudioFormat.Builder()
                    .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                    .setSampleRate(SAMPLE_RATE)
                    .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                    .build()
            )
            .setBufferSizeInBytes(bufferSize)
            .setTransferMode(AudioTrack.MODE_STATIC)
            .build()

        try {
            track.write(samples, 0, samples.size)
            track.play()
            val sleepMs = (samples.size * 1000L) / SAMPLE_RATE + 35L
            Thread.sleep(sleepMs)
        } finally {
            runCatching { track.stop() }
            track.release()
        }
    }

    companion object {
        private const val SAMPLE_RATE = 44100
    }
}
