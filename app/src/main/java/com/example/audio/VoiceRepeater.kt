package com.example.audio

import android.annotation.SuppressLint
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.AudioTrack
import android.media.MediaRecorder
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.sqrt

class VoiceRepeater {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val sampleRate = 16000
    private var recordingJob: Job? = null
    private var playbackJob: Job? = null
    private val maxDurationSamples = sampleRate * 6

    @Volatile
    private var shouldStopRecording = false

    @SuppressLint("MissingPermission")
    fun startRecording(
        onAmplitude: (Float) -> Unit,
        onFinished: (ShortArray) -> Unit,
        onError: () -> Unit
    ) {
        stopAll()
        shouldStopRecording = false

        recordingJob = scope.launch {
            var recorder: AudioRecord? = null
            try {
                val minBuf = AudioRecord.getMinBufferSize(
                    sampleRate,
                    AudioFormat.CHANNEL_IN_MONO,
                    AudioFormat.ENCODING_PCM_16BIT
                )
                if (minBuf <= 0) {
                    onError()
                    return@launch
                }
                recorder = AudioRecord(
                    MediaRecorder.AudioSource.MIC,
                    sampleRate,
                    AudioFormat.CHANNEL_IN_MONO,
                    AudioFormat.ENCODING_PCM_16BIT,
                    minBuf * 2
                )
                if (recorder.state != AudioRecord.STATE_INITIALIZED) {
                    onError()
                    return@launch
                }

                val collected = ShortArray(maxDurationSamples)
                val readChunk = ShortArray(minBuf.coerceAtLeast(512))
                var totalRead = 0

                recorder.startRecording()
                while (isActive && !shouldStopRecording && totalRead < maxDurationSamples) {
                    val count = recorder.read(readChunk, 0, readChunk.size)
                    if (count > 0) {
                        val copyCount = minOf(count, maxDurationSamples - totalRead)
                        System.arraycopy(readChunk, 0, collected, totalRead, copyCount)
                        totalRead += copyCount

                        var sumSq = 0.0
                        for (i in 0 until count) {
                            val norm = readChunk[i] / 32768.0
                            sumSq += norm * norm
                        }
                        val rms = sqrt(sumSq / count.coerceAtLeast(1)).toFloat()
                        onAmplitude((rms * 4.2f).coerceIn(0f, 1f))
                    }
                }
                recorder.stop()
                recorder.release()
                recorder = null

                val trimmed = trimSilence(collected.copyOf(totalRead))
                onAmplitude(0f)
                onFinished(trimmed)
            } catch (_: Exception) {
                onAmplitude(0f)
                onError()
            } finally {
                runCatching { recorder?.release() }
            }
        }
    }

    fun stopRecording() {
        shouldStopRecording = true
    }

    fun playPitchShifted(
        pcmData: ShortArray,
        pitchFactor: Float,
        onAmplitude: (Float) -> Unit,
        onComplete: () -> Unit
    ) {
        if (pcmData.size < sampleRate / 8) {
            onComplete()
            return
        }
        playbackJob?.cancel()
        playbackJob = scope.launch {
            var track: AudioTrack? = null
            try {
                val targetRate = (sampleRate * pitchFactor.coerceIn(0.6f, 1.9f)).toInt()
                val minBuf = AudioTrack.getMinBufferSize(
                    targetRate,
                    AudioFormat.CHANNEL_OUT_MONO,
                    AudioFormat.ENCODING_PCM_16BIT
                )
                track = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_GAME)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(targetRate)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(minBuf.coerceAtLeast(2048))
                    .setTransferMode(AudioTrack.MODE_STREAM)
                    .build()

                track.play()
                val chunkSize = 512
                var idx = 0
                while (isActive && idx < pcmData.size) {
                    val end = minOf(idx + chunkSize, pcmData.size)
                    val len = end - idx
                    val chunk = pcmData.copyOfRange(idx, end)

                    var peak = 0
                    for (s in chunk) {
                        val a = abs(s.toInt())
                        if (a > peak) peak = a
                    }
                    onAmplitude((peak / 18000f).coerceIn(0f, 1f))
                    track.write(chunk, 0, len)
                    idx = end
                }
                track.stop()
                track.release()
                track = null
            } catch (_: Exception) {
                // Ignore playback interruption
            } finally {
                runCatching { track?.release() }
                onAmplitude(0f)
                onComplete()
            }
        }
    }

    fun stopAll() {
        shouldStopRecording = true
        recordingJob?.cancel()
        playbackJob?.cancel()
    }

    private fun trimSilence(data: ShortArray): ShortArray {
        val threshold = 420
        var start = 0
        while (start < data.size && abs(data[start].toInt()) < threshold) start++
        var end = data.size - 1
        while (end > start && abs(data[end].toInt()) < threshold) end--
        val padStart = (start - 600).coerceAtLeast(0)
        val padEnd = (end + 1200).coerceAtMost(data.size)
        return if (padEnd > padStart) data.copyOfRange(padStart, padEnd) else data
    }
}
