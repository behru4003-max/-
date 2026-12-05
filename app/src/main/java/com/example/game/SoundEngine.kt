package com.example.game

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.exp
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.sin

class SoundEngine {
    @Volatile
    var enabled: Boolean = true

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val sampleRate = 22050
    @Volatile
    private var lastThrustMs = 0L
    @Volatile
    private var lastDiamondMs = 0L

    private enum class WaveType { SINE, SAWTOOTH, TRIANGLE }

    fun playThrust(pitchBoost: Float) {
        if (!enabled) return
        val now = System.currentTimeMillis()
        if (now - lastThrustMs < 48L) return
        lastThrustMs = now
        val startFreq = 95.0 + min(pitchBoost.toDouble() * 24.0, 240.0)
        playSweep(WaveType.SAWTOOTH, startFreq, 42.0, 0.13, 0.14f)
    }

    fun playDiamond(type: DiamondType) {
        if (!enabled) return
        val now = System.currentTimeMillis()
        if (now - lastDiamondMs < 35L) return
        lastDiamondMs = now
        val base = when (type) {
            DiamondType.RAINBOW -> 920.0
            DiamondType.GOLD -> 680.0
            DiamondType.BLUE -> 520.0
        }
        playSweep(WaveType.SINE, base, base * 1.8, 0.14, 0.18f)
    }

    fun playPurchase() {
        if (!enabled) return
        playArpeggio(
            freqs = doubleArrayOf(523.25, 659.25, 783.99, 1046.5),
            stepSec = 0.055,
            noteDurSec = 0.20,
            wave = WaveType.TRIANGLE,
            volume = 0.18f
        )
    }

    fun playZoneUp() {
        if (!enabled) return
        playArpeggio(
            freqs = doubleArrayOf(330.0, 440.0, 554.37, 659.25, 880.0),
            stepSec = 0.07,
            noteDurSec = 0.34,
            wave = WaveType.SINE,
            volume = 0.18f
        )
    }

    fun playBlackHoleWarp() {
        if (!enabled) return
        scope.launch {
            val totalSamples = (sampleRate * 0.85).toInt()
            val pcm = ShortArray(totalSamples)
            var phase = 0.0
            for (i in 0 until totalSamples) {
                val t = i.toDouble() / sampleRate
                val freq = if (t < 0.45) {
                    65.0 * (620.0 / 65.0).pow(t / 0.45)
                } else {
                    620.0 * (110.0 / 620.0).pow((t - 0.45) / 0.40)
                }
                phase += 2.0 * PI * freq / sampleRate
                val env = (0.20 * exp(-3.5 * t)).toFloat()
                val sample = waveSample(WaveType.SAWTOOTH, phase) * env
                pcm[i] = (sample.coerceIn(-1f, 1f) * Short.MAX_VALUE).toInt().toShort()
            }
            emitPcm(pcm)
        }
    }

    fun playPortalWarp51k() {
        if (!enabled) return
        playMixedArpeggio(
            freqs = doubleArrayOf(220.0, 311.13, 466.16, 622.25, 932.33, 1244.5),
            stepSec = 0.06,
            noteDurSec = 0.32,
            volume = 0.16f
        )
    }

    fun playAlienGreet() {
        if (!enabled) return
        playArpeggio(
            freqs = doubleArrayOf(587.33, 880.0, 739.99, 1174.66),
            stepSec = 0.05,
            noteDurSec = 0.13,
            wave = WaveType.SINE,
            volume = 0.16f
        )
    }

    fun playMonsterRoar() {
        if (!enabled) return
        playSweep(WaveType.SAWTOOTH, 125.0, 38.0, 0.34, 0.20f)
    }

    fun playSkyCityHarmony() {
        if (!enabled) return
        playArpeggio(
            freqs = doubleArrayOf(523.25, 659.25, 783.99, 987.77, 1174.66, 1567.98),
            stepSec = 0.065,
            noteDurSec = 0.36,
            wave = WaveType.SINE,
            volume = 0.16f
        )
    }

    fun playLanding(impact: Double) {
        if (!enabled) return
        val start = min(130.0, 65.0 + impact * 10.0)
        playSweep(WaveType.TRIANGLE, start, 24.0, 0.34, 0.28f)
    }

    fun release() {
        scope.cancel()
    }

    private fun playSweep(
        wave: WaveType,
        startFreq: Double,
        endFreq: Double,
        durationSec: Double,
        volume: Float
    ) {
        scope.launch {
            val totalSamples = (sampleRate * durationSec).toInt().coerceAtLeast(128)
            val pcm = ShortArray(totalSamples)
            var phase = 0.0
            val ratio = (endFreq / startFreq).coerceAtLeast(0.01)
            for (i in 0 until totalSamples) {
                val u = i.toDouble() / totalSamples
                val freq = startFreq * ratio.pow(u)
                phase += 2.0 * PI * freq / sampleRate
                val env = (volume * (1.0 - u) * exp(-2.8 * u)).toFloat()
                val s = waveSample(wave, phase) * env
                pcm[i] = (s.coerceIn(-1f, 1f) * Short.MAX_VALUE).toInt().toShort()
            }
            emitPcm(pcm)
        }
    }

    private fun playArpeggio(
        freqs: DoubleArray,
        stepSec: Double,
        noteDurSec: Double,
        wave: WaveType,
        volume: Float
    ) {
        scope.launch {
            val totalSec = stepSec * (freqs.size - 1) + noteDurSec
            val totalSamples = (sampleRate * totalSec).toInt().coerceAtLeast(256)
            val mix = FloatArray(totalSamples)
            val noteSamples = (sampleRate * noteDurSec).toInt()
            for (idx in freqs.indices) {
                val startIdx = (idx * stepSec * sampleRate).toInt()
                val freq = freqs[idx]
                for (j in 0 until noteSamples) {
                    val pos = startIdx + j
                    if (pos >= totalSamples) break
                    val u = j.toDouble() / noteSamples
                    val phase = 2.0 * PI * freq * j / sampleRate
                    val env = (volume * exp(-4.0 * u) * (1.0 - u)).toFloat()
                    mix[pos] += waveSample(wave, phase) * env
                }
            }
            val pcm = ShortArray(totalSamples) { i ->
                (mix[i].coerceIn(-1f, 1f) * Short.MAX_VALUE).toInt().toShort()
            }
            emitPcm(pcm)
        }
    }

    private fun playMixedArpeggio(
        freqs: DoubleArray,
        stepSec: Double,
        noteDurSec: Double,
        volume: Float
    ) {
        scope.launch {
            val totalSec = stepSec * (freqs.size - 1) + noteDurSec
            val totalSamples = (sampleRate * totalSec).toInt().coerceAtLeast(256)
            val mix = FloatArray(totalSamples)
            val noteSamples = (sampleRate * noteDurSec).toInt()
            for (idx in freqs.indices) {
                val startIdx = (idx * stepSec * sampleRate).toInt()
                val freq = freqs[idx]
                val wave = if (idx % 2 == 0) WaveType.SAWTOOTH else WaveType.TRIANGLE
                for (j in 0 until noteSamples) {
                    val pos = startIdx + j
                    if (pos >= totalSamples) break
                    val u = j.toDouble() / noteSamples
                    val phase = 2.0 * PI * freq * j / sampleRate
                    val env = (volume * exp(-3.8 * u) * (1.0 - u)).toFloat()
                    mix[pos] += waveSample(wave, phase) * env
                }
            }
            val pcm = ShortArray(totalSamples) { i ->
                (mix[i].coerceIn(-1f, 1f) * Short.MAX_VALUE).toInt().toShort()
            }
            emitPcm(pcm)
        }
    }

    private fun waveSample(wave: WaveType, phase: Double): Float {
        val norm = ((phase / (2.0 * PI)) % 1.0 + 1.0) % 1.0
        return when (wave) {
            WaveType.SINE -> sin(phase).toFloat()
            WaveType.SAWTOOTH -> (2.0 * norm - 1.0).toFloat()
            WaveType.TRIANGLE -> (1.0 - 4.0 * abs(norm - 0.5)).toFloat()
        }
    }

    private suspend fun emitPcm(pcm: ShortArray) {
        var track: AudioTrack? = null
        try {
            val byteSize = pcm.size * 2
            track = AudioTrack.Builder()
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
                .setBufferSizeInBytes(byteSize)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()

            if (track.state == AudioTrack.STATE_INITIALIZED) {
                track.write(pcm, 0, pcm.size)
                track.play()
                val playMs = (pcm.size * 1000L / sampleRate) + 45L
                delay(playMs)
                track.stop()
            }
        } catch (_: Throwable) {
            // Gracefully ignore audio errors on headless/muted devices
        } finally {
            try {
                track?.release()
            } catch (_: Throwable) {
            }
        }
    }
}
