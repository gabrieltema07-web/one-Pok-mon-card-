package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.sin

class SoundEffectsManager {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var activeSoundJob: Job? = null

    @Volatile
    var enabled: Boolean = true

    fun playCardSelect() {
        playSequence(listOf(523.25 to 55, 659.25 to 65))
    }

    fun playCardDraw() {
        playSequence(listOf(392.0 to 50, 440.0 to 55))
    }

    fun playSpecialCard() {
        playSequence(listOf(587.33 to 60, 783.99 to 65, 987.77 to 95))
    }

    fun playUnoShout() {
        playSequence(listOf(659.25 to 70, 880.0 to 70, 1046.5 to 140))
    }

    fun playErrorBuzz() {
        playSequence(listOf(220.0 to 80, 174.61 to 110))
    }

    fun playVictoryFanfare() {
        playSequence(
            listOf(
                523.25 to 90,
                659.25 to 90,
                783.99 to 90,
                1046.50 to 220
            )
        )
    }

    fun playDefeatTone() {
        playSequence(
            listOf(
                392.0 to 120,
                349.23 to 120,
                311.13 to 220
            )
        )
    }

    private fun playSequence(notes: List<Pair<Double, Int>>) {
        if (!enabled) return
        activeSoundJob?.cancel()
        activeSoundJob = scope.launch {
            runCatching {
                val sampleRate = 22050
                val totalSamples = notes.sumOf { (sampleRate * it.second) / 1000 }
                if (totalSamples <= 0) return@runCatching
                val buffer = ShortArray(totalSamples)
                var offset = 0
                for ((freq, durationMs) in notes) {
                    val count = (sampleRate * durationMs) / 1000
                    for (i in 0 until count) {
                        val t = i.toDouble() / sampleRate
                        // Retro soft square/sine blend with quick fade-out envelope
                        val env = 1.0 - (i.toDouble() / count) * 0.65
                        val wave = sin(2.0 * PI * freq * t) + 0.35 * sin(6.0 * PI * freq * t)
                        val sample = (wave * 0.22 * env * Short.MAX_VALUE).toInt()
                            .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                        buffer[offset + i] = sample.toShort()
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
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .setBufferSizeInBytes(buffer.size * 2)
                    .build()

                track.write(buffer, 0, buffer.size)
                track.play()
                val totalDuration = notes.sumOf { it.second }.toLong() + 80L
                kotlinx.coroutines.delay(totalDuration)
                track.stop()
                track.release()
            }
        }
    }
}
