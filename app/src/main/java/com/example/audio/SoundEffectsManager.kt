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
import kotlin.random.Random

/**
 * Lightweight procedural tabletop audio synthesizer (no external sound files required).
 * All playback runs safely off the main thread and degrades silently on restricted devices.
 */
class SoundEffectsManager {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val sampleRate = 22050

    fun playDiceTick() {
        playAsync {
            val len = (sampleRate * 0.045).toInt()
            val samples = ShortArray(len) { i ->
                val t = i.toDouble() / sampleRate
                val env = exp(-t * 95.0)
                val click = (Random.nextDouble() * 2.0 - 1.0) * 0.35
                val wood = sin(2.0 * PI * 320.0 * t) * 0.65
                ((click + wood) * env * 14000.0).toInt().coerceIn(-32767, 32767).toShort()
            }
            samples
        }
    }

    fun playDiceLand() {
        playAsync {
            val len = (sampleRate * 0.09).toInt()
            val samples = ShortArray(len) { i ->
                val t = i.toDouble() / sampleRate
                val env = exp(-t * 48.0)
                val tone = sin(2.0 * PI * 210.0 * t) * 0.65 + sin(2.0 * PI * 420.0 * t) * 0.35
                (tone * env * 16000.0).toInt().coerceIn(-32767, 32767).toShort()
            }
            samples
        }
    }

    fun playTokenStep() {
        playAsync {
            val len = (sampleRate * 0.075).toInt()
            val samples = ShortArray(len) { i ->
                val t = i.toDouble() / sampleRate
                val env = exp(-t * 52.0)
                val freq = 520.0 + 180.0 * (i.toDouble() / len)
                (sin(2.0 * PI * freq * t) * env * 12000.0).toInt().coerceIn(-32767, 32767).toShort()
            }
            samples
        }
    }

    fun playCapture() {
        playAsync {
            val len = (sampleRate * 0.24).toInt()
            val samples = ShortArray(len) { i ->
                val t = i.toDouble() / sampleRate
                val env = exp(-t * 14.0)
                val freq = 580.0 * exp(-t * 6.5) + 120.0
                val wave = sin(2.0 * PI * freq * t) + 0.35 * sin(2.0 * PI * freq * 2.0 * t)
                (wave * env * 17000.0).toInt().coerceIn(-32767, 32767).toShort()
            }
            samples
        }
    }

    fun playSafeChime() {
        playAsync {
            concatNotes(
                listOf(659.25 to 0.08, 880.0 to 0.14),
                amplitude = 11000.0
            )
        }
    }

    fun playSixBonus() {
        playAsync {
            concatNotes(
                listOf(523.25 to 0.07, 659.25 to 0.07, 783.99 to 0.14),
                amplitude = 13000.0
            )
        }
    }

    fun playHomeReached() {
        playAsync {
            concatNotes(
                listOf(523.25 to 0.08, 659.25 to 0.08, 783.99 to 0.08, 1046.5 to 0.24),
                amplitude = 14000.0
            )
        }
    }

    fun playVictory() {
        playAsync {
            concatNotes(
                listOf(
                    523.25 to 0.11,
                    659.25 to 0.11,
                    783.99 to 0.11,
                    1046.5 to 0.28,
                    783.99 to 0.10,
                    1046.5 to 0.36
                ),
                amplitude = 15500.0
            )
        }
    }

    fun playForfeit() {
        playAsync {
            concatNotes(
                listOf(330.0 to 0.11, 277.18 to 0.12, 220.0 to 0.20),
                amplitude = 12000.0
            )
        }
    }

    private fun concatNotes(notes: List<Pair<Double, Double>>, amplitude: Double): ShortArray {
        val totalSamples = notes.sumOf { (sampleRate * it.second).toInt() }
        val out = ShortArray(totalSamples)
        var offset = 0
        for ((freq, duration) in notes) {
            val count = (sampleRate * duration).toInt()
            for (i in 0 until count) {
                val t = i.toDouble() / sampleRate
                val attack = (i / (sampleRate * 0.008)).coerceAtMost(1.0)
                val decay = exp(-t * 10.5)
                val wave = sin(2.0 * PI * freq * t) * 0.8 + sin(2.0 * PI * freq * 2.0 * t) * 0.2
                out[offset + i] = (wave * attack * decay * amplitude)
                    .toInt()
                    .coerceIn(-32767, 32767)
                    .toShort()
            }
            offset += count
        }
        return out
    }

    private fun playAsync(generator: () -> ShortArray) {
        scope.launch {
            runCatching {
                val pcm = generator()
                val byteSize = pcm.size * 2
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
                    .setBufferSizeInBytes(byteSize.coerceAtLeast(4096))
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()
                track.write(pcm, 0, pcm.size)
                track.play()
                val durationMs = ((pcm.size.toDouble() / sampleRate) * 1000.0).toLong() + 120L
                kotlinx.coroutines.delay(durationMs)
                track.stop()
                track.release()
            }
        }
    }
}
