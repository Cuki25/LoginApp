package com.example.loginapp.ui.sos

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.AudioTrack
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.sin

/**
 * Generates a continuous dual-tone (950 Hz ↔ 1850 Hz) emergency siren at
 * maximum alarm volume, overriding silent/vibrate mode.
 * Call [startSiren] to begin and [stopSiren] to end.
 */
object SosSirenManager {

    private const val SAMPLE_RATE  = 44_100
    private const val LOW_FREQ     = 950.0
    private const val HIGH_FREQ    = 1_850.0
    private const val CYCLE_FRAMES = SAMPLE_RATE  // 1-second sweep

    private var audioTrack:     AudioTrack? = null
    private var sirenJob:       Job?        = null
    private var originalVolume: Int         = -1
    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())

    fun startSiren(context: Context) {
        val am = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager

        // Save and boost volume
        originalVolume = am.getStreamVolume(AudioManager.STREAM_ALARM)
        try {
            am.setStreamVolume(
                AudioManager.STREAM_ALARM,
                am.getStreamMaxVolume(AudioManager.STREAM_ALARM),
                0
            )
        } catch (e: SecurityException) {
            // DND policy may block volume change — still play at current level
        }

        // Start vibration
        vibrate(context, true)

        // Build AudioTrack with USAGE_ALARM so it plays through silent mode
        val bufferSize = AudioTrack.getMinBufferSize(
            SAMPLE_RATE,
            android.media.AudioFormat.CHANNEL_OUT_MONO,
            android.media.AudioFormat.ENCODING_PCM_16BIT
        ).coerceAtLeast(SAMPLE_RATE * 2)

        val attrs = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_ALARM)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()

        val format = android.media.AudioFormat.Builder()
            .setSampleRate(SAMPLE_RATE)
            .setEncoding(android.media.AudioFormat.ENCODING_PCM_16BIT)
            .setChannelMask(android.media.AudioFormat.CHANNEL_OUT_MONO)
            .build()

        val track = AudioTrack.Builder()
            .setAudioAttributes(attrs)
            .setAudioFormat(format)
            .setBufferSizeInBytes(bufferSize)
            .setTransferMode(AudioTrack.MODE_STREAM)
            .build()

        audioTrack = track
        track.play()

        sirenJob = scope.launch {
            var frame = 0
            val chunk  = ShortArray(2048)
            while (isActive) {
                for (i in chunk.indices) {
                    // Sweep linearly between LOW and HIGH over one second
                    val t    = (frame % CYCLE_FRAMES).toDouble() / CYCLE_FRAMES
                    val freq = if (t < 0.5) LOW_FREQ + (HIGH_FREQ - LOW_FREQ) * (t * 2)
                               else HIGH_FREQ - (HIGH_FREQ - LOW_FREQ) * ((t - 0.5) * 2)
                    val angle = 2.0 * PI * freq * frame / SAMPLE_RATE
                    chunk[i] = (sin(angle) * Short.MAX_VALUE * 0.9).toInt().toShort()
                    frame++
                }
                track.write(chunk, 0, chunk.size)
            }
        }
    }

    fun stopSiren(context: Context) {
        sirenJob?.cancel()
        sirenJob = null

        audioTrack?.apply {
            stop()
            release()
        }
        audioTrack = null

        // Restore volume
        if (originalVolume >= 0) {
            try {
                val am = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
                am.setStreamVolume(AudioManager.STREAM_ALARM, originalVolume, 0)
            } catch (_: SecurityException) {}
            originalVolume = -1
        }

        vibrate(context, false)
    }

    val isPlaying: Boolean get() = sirenJob?.isActive == true

    // ── Vibration helper ──────────────────────────────────────────────────────

    private fun vibrate(context: Context, start: Boolean) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vm = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
            val v  = vm.defaultVibrator
            if (start) {
                val pattern = longArrayOf(0, 300, 100, 300)
                v.vibrate(VibrationEffect.createWaveform(pattern, 0))
            } else v.cancel()
        } else {
            @Suppress("DEPRECATION")
            val v = context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
            if (start) {
                val pattern = longArrayOf(0, 300, 100, 300)
                @Suppress("DEPRECATION")
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
                    v.vibrate(VibrationEffect.createWaveform(pattern, 0))
                else v.vibrate(pattern, 0)
            } else v.cancel()
        }
    }
}
