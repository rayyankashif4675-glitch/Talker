package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.sin
import kotlin.random.Random

class SoundEffectsManager {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    @Volatile
    var enabled: Boolean = true

    private val sampleRate = 22050

    fun playPop() = playToneSequence(listOf(Tone(520f, 880f, 0.07f, 0.5f)))

    fun playCoin() = playToneSequence(
        listOf(
            Tone(988f, 988f, 0.06f, 0.45f),
            Tone(1319f, 1319f, 0.14f, 0.5f)
        )
    )

    fun playButtonTap() = playToneSequence(listOf(Tone(440f, 520f, 0.04f, 0.25f)))

    fun playJump() = playToneSequence(listOf(Tone(260f, 720f, 0.16f, 0.45f)))

    fun playBonk() = playToneSequence(
        listOf(
            Tone(240f, 95f, 0.14f, 0.6f),
            Tone(160f, 120f, 0.09f, 0.35f)
        )
    )

    fun playGiggle() = playToneSequence(
        listOf(
            Tone(620f, 780f, 0.06f, 0.35f),
            Tone(680f, 860f, 0.06f, 0.35f),
            Tone(720f, 920f, 0.07f, 0.35f),
            Tone(650f, 840f, 0.08f, 0.35f)
        )
    )

    fun playCrunch() = playNoiseBurst(durationSec = 0.14f, volume = 0.45f, lowPassAlpha = 0.35f)

    fun playBubble() = playToneSequence(
        listOf(Tone(380f, 960f, 0.08f, 0.35f))
    )

    fun playShower() = playNoiseBurst(durationSec = 0.35f, volume = 0.22f, lowPassAlpha = 0.18f)

    fun playFlush() = playNoiseBurst(durationSec = 0.55f, volume = 0.32f, lowPassAlpha = 0.12f)

    fun playWhoopee() = playToneSequence(
        listOf(
            Tone(155f, 110f, 0.14f, 0.5f),
            Tone(125f, 92f, 0.18f, 0.45f),
            Tone(115f, 80f, 0.12f, 0.35f)
        )
    )

    fun playSneeze() {
        playToneSequence(listOf(Tone(400f, 760f, 0.1f, 0.3f)))
        playNoiseBurst(durationSec = 0.18f, volume = 0.42f, lowPassAlpha = 0.4f)
    }

    fun playSpicy() = playToneSequence(
        listOf(
            Tone(300f, 950f, 0.14f, 0.45f),
            Tone(950f, 420f, 0.18f, 0.45f)
        )
    )

    fun playBurp() = playToneSequence(
        listOf(
            Tone(180f, 120f, 0.22f, 0.45f),
            Tone(130f, 90f, 0.15f, 0.35f)
        )
    )

    fun playLevelUp() = playToneSequence(
        listOf(
            Tone(523f, 523f, 0.08f, 0.45f),
            Tone(659f, 659f, 0.08f, 0.45f),
            Tone(784f, 784f, 0.08f, 0.45f),
            Tone(1046f, 1046f, 0.22f, 0.55f)
        )
    )

    private data class Tone(
        val startFreq: Float,
        val endFreq: Float,
        val durationSec: Float,
        val volume: Float
    )

    private fun playToneSequence(tones: List<Tone>) {
        if (!enabled) return
        scope.launch {
            runCatching {
                val totalSamples = tones.sumOf { (it.durationSec * sampleRate).toInt() }
                if (totalSamples <= 0) return@runCatching
                val buffer = ShortArray(totalSamples)
                var offset = 0
                var phase = 0.0
                for (tone in tones) {
                    val count = (tone.durationSec * sampleRate).toInt()
                    for (i in 0 until count) {
                        val t = i.toFloat() / count.coerceAtLeast(1)
                        val freq = tone.startFreq + (tone.endFreq - tone.startFreq) * t
                        phase += 2.0 * PI * freq / sampleRate
                        val env = when {
                            t < 0.08f -> t / 0.08f
                            t > 0.8f -> (1f - t) / 0.2f
                            else -> 1f
                        }
                        val sample = sin(phase) * env * tone.volume * Short.MAX_VALUE
                        buffer[offset + i] = sample.toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
                    }
                    offset += count
                }
                writeAndPlayPcm(buffer)
            }
        }
    }

    private fun playNoiseBurst(durationSec: Float, volume: Float, lowPassAlpha: Float) {
        if (!enabled) return
        scope.launch {
            runCatching {
                val count = (durationSec * sampleRate).toInt()
                val buffer = ShortArray(count)
                var prev = 0f
                for (i in 0 until count) {
                    val t = i.toFloat() / count.coerceAtLeast(1)
                    val white = Random.nextFloat() * 2f - 1f
                    prev += lowPassAlpha * (white - prev)
                    val env = if (t < 0.1f) t / 0.1f else 1f - t
                    buffer[i] = (prev * env * volume * Short.MAX_VALUE).toInt()
                        .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
                }
                writeAndPlayPcm(buffer)
            }
        }
    }

    private fun writeAndPlayPcm(samples: ShortArray) {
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
            .setBufferSizeInBytes(samples.size * 2)
            .setTransferMode(AudioTrack.MODE_STATIC)
            .build()
        track.write(samples, 0, samples.size)
        track.play()
        val durationMs = (samples.size * 1000L / sampleRate) + 120L
        Thread.sleep(durationMs)
        track.stop()
        track.release()
    }
}
