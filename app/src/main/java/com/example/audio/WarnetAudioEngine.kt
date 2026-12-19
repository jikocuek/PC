package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin
import kotlin.random.Random

/**
 * Procedural synthesizer audio engine (no external MP3 license risks).
 * Produces lo-fi ambient synth music, rain texture, cash chimes,
 * keyboard clicks, footsteps, repair wrench, door chime, and notifications.
 */
class WarnetAudioEngine {
    private val sampleRate = 22050
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var musicJob: Job? = null

    @Volatile var musicVolume: Float = 0.45f
    @Volatile var sfxVolume: Float = 0.75f
    @Volatile var isRaining: Boolean = false
    @Volatile var isMuted: Boolean = false

    fun startAmbience() {
        if (musicJob?.isActive == true) return
        musicJob = scope.launch {
            val chordNotes = listOf(
                floatArrayOf(220f, 261.6f, 329.6f, 392f),   // Am7
                floatArrayOf(174.6f, 220f, 261.6f, 329.6f), // Fmaj7
                floatArrayOf(196f, 246.9f, 293.7f, 349.2f), // G7
                floatArrayOf(164.8f, 196f, 246.9f, 329.6f)  // Em7
            )
            var chordIdx = 0
            while (isActive) {
                val vol = if (isMuted) 0f else musicVolume * 0.16f
                if (vol > 0.005f) {
                    val notes = chordNotes[chordIdx % chordNotes.size]
                    val durSec = 2.6f
                    val count = (sampleRate * durSec).toInt()
                    val pcm = ShortArray(count)
                    for (i in 0 until count) {
                        val t = i.toFloat() / sampleRate
                        val env = (t / 0.25f).coerceAtMost(1f) * ((durSec - t) / 0.45f).coerceIn(0f, 1f)
                        var s = 0f
                        for (n in notes) {
                            s += sin(2.0 * PI * n * t).toFloat() * 0.22f
                        }
                        if (isRaining) {
                            s += (Random.nextFloat() * 2f - 1f) * 0.14f
                        }
                        pcm[i] = (s * env * vol * 32767f).toInt().coerceIn(-32767, 32767).toShort()
                    }
                    playPcm(pcm)
                    chordIdx++
                } else {
                    delay(400)
                }
            }
        }
    }

    fun stopAmbience() {
        musicJob?.cancel()
        musicJob = null
    }

    fun playCash() = playToneSequence(floatArrayOf(880f, 1174.7f, 1568f), 0.07f, 0.28f)
    fun playNotification() = playToneSequence(floatArrayOf(659.25f, 987.77f), 0.08f, 0.24f)
    fun playError() = playToneSequence(floatArrayOf(220f, 174f), 0.12f, 0.25f)
    fun playDoor() = playToneSequence(floatArrayOf(523.25f, 659.25f, 783.99f), 0.08f, 0.22f)
    fun playRepair() = playToneSequence(floatArrayOf(340f, 520f, 680f, 880f), 0.055f, 0.22f)

    fun playClick() {
        if (isMuted || sfxVolume <= 0.01f) return
        scope.launch {
            val count = (sampleRate * 0.032f).toInt()
            val pcm = ShortArray(count)
            for (i in 0 until count) {
                val t = i.toFloat() / sampleRate
                val env = exp(-t * 95f)
                val sig = sin(2.0 * PI * 1450f * t).toFloat() * 0.5f + (Random.nextFloat() * 2f - 1f) * 0.35f
                pcm[i] = (sig * env * sfxVolume * 0.22f * 32767f).toInt().coerceIn(-32767, 32767).toShort()
            }
            playPcm(pcm)
        }
    }

    fun playFootstep() {
        if (isMuted || sfxVolume <= 0.01f) return
        scope.launch {
            val count = (sampleRate * 0.045f).toInt()
            val pcm = ShortArray(count)
            for (i in 0 until count) {
                val t = i.toFloat() / sampleRate
                val env = exp(-t * 70f)
                val sig = (Random.nextFloat() * 2f - 1f) * 0.45f + sin(2.0 * PI * 110f * t).toFloat() * 0.45f
                pcm[i] = (sig * env * sfxVolume * 0.14f * 32767f).toInt().coerceIn(-32767, 32767).toShort()
            }
            playPcm(pcm)
        }
    }

    private fun playToneSequence(freqs: FloatArray, noteDurSec: Float, amp: Float) {
        if (isMuted || sfxVolume <= 0.01f) return
        scope.launch {
            val perNote = (sampleRate * noteDurSec).toInt()
            val pcm = ShortArray(perNote * freqs.size)
            for (idx in freqs.indices) {
                val f = freqs[idx]
                for (i in 0 until perNote) {
                    val t = i.toFloat() / sampleRate
                    val env = exp(-t * 14f) * (1f - (i.toFloat() / perNote) * 0.25f)
                    val s = sin(2.0 * PI * f * t).toFloat()
                    pcm[idx * perNote + i] = (s * env * sfxVolume * amp * 32767f).toInt().coerceIn(-32767, 32767).toShort()
                }
            }
            playPcm(pcm)
        }
    }

    private fun playPcm(pcm: ShortArray) {
        try {
            val bytesLen = pcm.size * 2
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
                .setBufferSizeInBytes(bytesLen.coerceAtLeast(AudioTrack.getMinBufferSize(sampleRate, AudioFormat.CHANNEL_OUT_MONO, AudioFormat.ENCODING_PCM_16BIT)))
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()
            track.write(pcm, 0, pcm.size)
            track.play()
            val sleepMs = ((pcm.size * 1000L) / sampleRate) + 40L
            Thread.sleep(sleepMs)
            track.stop()
            track.release()
        } catch (_: Throwable) {
            // Gracefully ignore audio focus/emulator track limits
        }
    }
}
