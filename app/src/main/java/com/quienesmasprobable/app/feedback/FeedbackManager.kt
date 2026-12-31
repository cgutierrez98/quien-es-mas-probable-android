package com.quienesmasprobable.app.feedback

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.sin

class FeedbackManager(context: Context) {

    private val appContext = context.applicationContext
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    private val vibrator: Vibrator? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        val manager = appContext.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
        manager?.defaultVibrator
    } else {
        @Suppress("DEPRECATION")
        appContext.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
    }

    @Volatile
    var soundEnabled: Boolean = true

    @Volatile
    var hapticsEnabled: Boolean = true

    fun onCardSwipe() {
        vibrate(durationMs = 18L, amplitude = 90)
        playTone(startFreq = 320.0, endFreq = 520.0, durationMs = 65, volume = 0.14f)
    }

    fun onCardBack() {
        vibrate(durationMs = 14L, amplitude = 70)
        playTone(startFreq = 420.0, endFreq = 280.0, durationMs = 60, volume = 0.11f)
    }

    fun onFavorite(added: Boolean) {
        if (added) {
            vibrate(durationMs = 28L, amplitude = 140)
            playTone(startFreq = 523.25, endFreq = 783.99, durationMs = 110, volume = 0.16f)
        } else {
            vibrate(durationMs = 12L, amplitude = 60)
        }
    }

    fun onCountdownTick(number: Int) {
        vibrate(durationMs = 35L, amplitude = if (number == 1) 180 else 120)
        val freq = when (number) {
            3 -> 440.0
            2 -> 523.25
            else -> 659.25
        }
        playTone(startFreq = freq, endFreq = freq, durationMs = 95, volume = 0.18f)
    }

    fun onCountdownGo() {
        if (hapticsEnabled && vibrator?.hasVibrator() == true) {
            runCatching {
                val pattern = longArrayOf(0, 70, 50, 120)
                val amplitudes = intArrayOf(0, 220, 0, 255)
                vibrator?.vibrate(VibrationEffect.createWaveform(pattern, amplitudes, -1))
            }
        }
        playChord(listOf(523.25, 659.25, 783.99, 1046.5), durationMs = 280, volume = 0.18f)
    }

    fun onDeckCompleted() {
        vibrate(durationMs = 55L, amplitude = 200)
        playChord(listOf(392.0, 493.88, 587.33, 783.99), durationMs = 360, volume = 0.17f)
    }

    fun onTap() {
        vibrate(durationMs = 10L, amplitude = 60)
    }

    private fun vibrate(durationMs: Long, amplitude: Int) {
        if (!hapticsEnabled) return
        val vib = vibrator ?: return
        if (!vib.hasVibrator()) return
        runCatching {
            vib.vibrate(VibrationEffect.createOneShot(durationMs, amplitude.coerceIn(1, 255)))
        }
    }

    private fun playTone(
        startFreq: Double,
        endFreq: Double,
        durationMs: Int,
        volume: Float
    ) {
        if (!soundEnabled) return
        scope.launch {
            runCatching {
                val sampleRate = 22050
                val sampleCount = (sampleRate * durationMs) / 1000
                val buffer = ShortArray(sampleCount)
                var phase = 0.0
                for (i in 0 until sampleCount) {
                    val t = i.toFloat() / sampleCount
                    val freq = startFreq + (endFreq - startFreq) * t
                    val envelope = when {
                        t < 0.08f -> t / 0.08f
                        t > 0.72f -> (1f - t) / 0.28f
                        else -> 1f
                    }
                    phase += 2.0 * PI * freq / sampleRate
                    buffer[i] = (sin(phase) * Short.MAX_VALUE * volume * envelope).toInt().toShort()
                }
                writeAudio(buffer, sampleRate)
            }
        }
    }

    private fun playChord(
        freqs: List<Double>,
        durationMs: Int,
        volume: Float
    ) {
        if (!soundEnabled) return
        scope.launch {
            runCatching {
                val sampleRate = 22050
                val sampleCount = (sampleRate * durationMs) / 1000
                val buffer = ShortArray(sampleCount)
                val perNoteVolume = volume / freqs.size
                for (i in 0 until sampleCount) {
                    val t = i.toFloat() / sampleCount
                    val envelope = when {
                        t < 0.05f -> t / 0.05f
                        else -> (1f - t) * (1f - t)
                    }
                    var sum = 0.0
                    for (freq in freqs) {
                        sum += sin(2.0 * PI * freq * i / sampleRate)
                    }
                    buffer[i] = (sum * Short.MAX_VALUE * perNoteVolume * envelope).toInt().toShort()
                }
                writeAudio(buffer, sampleRate)
            }
        }
    }

    private fun writeAudio(buffer: ShortArray, sampleRate: Int) {
        val byteSize = buffer.size * 2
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
            .setBufferSizeInBytes(byteSize)
            .build()

        track.write(buffer, 0, buffer.size)
        track.play()
        val sleepMs = (buffer.size * 1000L / sampleRate) + 40L
        Thread.sleep(sleepMs)
        track.stop()
        track.release()
    }
}
