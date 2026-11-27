package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

class SoundEffectsEngine {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    @Volatile
    var enabled: Boolean = true

    fun playSpawn() {
        if (!enabled) return
        playNotes(listOf(420.0 to 55, 580.0 to 65))
    }

    fun playMerge(tier: Int) {
        if (!enabled) return
        val baseFreq = 392.0 * (1.0 + (tier.coerceIn(1, 6) - 1) * 0.14)
        playNotes(
            listOf(
                baseFreq to 60,
                baseFreq * 1.25 to 75,
                baseFreq * 1.5 to 110
            )
        )
    }

    fun playServeOrder() {
        if (!enabled) return
        playNotes(
            listOf(
                523.25 to 65,
                659.25 to 65,
                783.99 to 75,
                1046.50 to 140
            )
        )
    }

    fun playRenovateFanfare() {
        if (!enabled) return
        playNotes(
            listOf(
                440.0 to 70,
                554.37 to 70,
                659.25 to 80,
                880.0 to 180
            )
        )
    }

    fun playErrorSoft() {
        if (!enabled) return
        playNotes(listOf(220.0 to 80, 185.0 to 90))
    }

    private fun playNotes(notes: List<Pair<Double, Int>>) {
        scope.launch {
            runCatching {
                val sampleRate = 22050
                val totalSamples = notes.sumOf { (sampleRate * it.second) / 1000 }
                val buffer = ShortArray(totalSamples)
                var offset = 0
                for ((freq, durationMs) in notes) {
                    val count = (sampleRate * durationMs) / 1000
                    for (i in 0 until count) {
                        val t = i.toDouble() / sampleRate
                        val envelope = exp(-6.5 * i.toDouble() / count)
                        val wave = sin(2.0 * PI * freq * t) * 0.7 +
                            sin(4.0 * PI * freq * t) * 0.2
                        buffer[offset + i] = (wave * envelope * 9000.0).toInt()
                            .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
                    }
                    offset += count
                }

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
                            .setSampleRate(sampleRate)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(buffer.size * 2)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()

                track.write(buffer, 0, buffer.size)
                track.play()
                val sleepMs = notes.sumOf { it.second }.toLong() + 60L
                kotlinx.coroutines.delay(sleepMs)
                track.stop()
                track.release()
            }
        }
    }
}
