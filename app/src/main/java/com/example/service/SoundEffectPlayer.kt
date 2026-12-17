package com.example.service

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.os.Build
import android.util.LruCache
import com.example.model.CelebrationChimeStyle
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

/**
 * Generates crisp offline chime & sparkle ("cling") sound effects via AudioTrack PCM synthesis
 * with bounded LRU PCM caching, cancellable coroutine playback, and deterministic resource release.
 */
class SoundEffectPlayer {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val trackLock = Any()
    private var activeJob: Job? = null
    private var activeTrack: AudioTrack? = null

    // Cache synthesized PCM buffers (2 styles max ~= 45 KB total) so chimes are never re-synthesized
    private val pcmCache = object : LruCache<CelebrationChimeStyle, ShortArray>(2) {}

    private val _isPlayingChime = MutableStateFlow(false)
    val isPlayingChime: StateFlow<Boolean> = _isPlayingChime.asStateFlow()

    fun playCelebrationChime(style: CelebrationChimeStyle) {
        if (style == CelebrationChimeStyle.VOICE_ONLY || style == CelebrationChimeStyle.SILENT) {
            return
        }
        if (Build.FINGERPRINT.equals("robolectric", ignoreCase = true)) {
            return
        }
        stop()

        activeJob = scope.launch {
            _isPlayingChime.value = true
            try {
                val sampleRate = SAMPLE_RATE
                val pcm = getOrCreatePcm(style, sampleRate) ?: return@launch
                if (!isActive) return@launch
                playPcmBuffer(sampleRate, pcm)
            } catch (_: Throwable) {
                // Ignore playback errors cleanly without leaking AudioTrack
            } finally {
                stopActiveTrack()
                _isPlayingChime.value = false
            }
        }
    }

    private fun getOrCreatePcm(style: CelebrationChimeStyle, sampleRate: Int): ShortArray? {
        pcmCache.get(style)?.let { return it }
        val notes = when (style) {
            CelebrationChimeStyle.CRYSTAL -> listOf(
                NoteSpec(freqHz = 1046.50, startSec = 0.00, durationSec = 0.24, gain = 0.34),
                NoteSpec(freqHz = 1318.51, startSec = 0.08, durationSec = 0.26, gain = 0.36),
                NoteSpec(freqHz = 1567.98, startSec = 0.16, durationSec = 0.28, gain = 0.38),
                NoteSpec(freqHz = 2093.00, startSec = 0.25, durationSec = 0.45, gain = 0.42),
            )
            CelebrationChimeStyle.SAKURA -> listOf(
                NoteSpec(freqHz = 523.25, startSec = 0.00, durationSec = 0.22, gain = 0.32),
                NoteSpec(freqHz = 587.33, startSec = 0.08, durationSec = 0.22, gain = 0.32),
                NoteSpec(freqHz = 659.25, startSec = 0.16, durationSec = 0.24, gain = 0.34),
                NoteSpec(freqHz = 783.99, startSec = 0.24, durationSec = 0.26, gain = 0.35),
                NoteSpec(freqHz = 1046.50, startSec = 0.33, durationSec = 0.48, gain = 0.38),
            )
            else -> emptyList()
        }
        if (notes.isEmpty()) return null
        return synthesizeChimePcm(sampleRate, notes).also { pcmCache.put(style, it) }
    }

    private fun synthesizeChimePcm(sampleRate: Int, notes: List<NoteSpec>): ShortArray {
        val totalDurationSec = notes.maxOf { it.startSec + it.durationSec } + 0.05
        val totalSamples = (totalDurationSec * sampleRate).toInt().coerceAtLeast(1)
        val mix = DoubleArray(totalSamples)

        for (note in notes) {
            val startIdx = (note.startSec * sampleRate).toInt()
            val lengthSamples = (note.durationSec * sampleRate).toInt()
            val attackSamples = (0.008 * sampleRate).toInt().coerceAtLeast(1)
            for (i in 0 until lengthSamples) {
                val idx = startIdx + i
                if (idx >= totalSamples) break
                val t = i.toDouble() / sampleRate
                val attack = if (i < attackSamples) i.toDouble() / attackSamples else 1.0
                val decay = exp(-5.8 * t / note.durationSec)
                val wave = 0.72 * sin(2.0 * PI * note.freqHz * t) +
                    0.20 * sin(2.0 * PI * (note.freqHz * 2.0) * t) +
                    0.08 * sin(2.0 * PI * (note.freqHz * 3.0) * t)
                mix[idx] += note.gain * attack * decay * wave
            }
        }

        return ShortArray(totalSamples) { i ->
            val clamped = mix[i].coerceIn(-0.95, 0.95)
            (clamped * Short.MAX_VALUE).toInt().toShort()
        }
    }

    private suspend fun playPcmBuffer(sampleRate: Int, pcm: ShortArray) {
        val byteSize = pcm.size * 2
        val minBuf = AudioTrack.getMinBufferSize(
            sampleRate,
            AudioFormat.CHANNEL_OUT_MONO,
            AudioFormat.ENCODING_PCM_16BIT,
        ).coerceAtLeast(byteSize)

        val track = AudioTrack.Builder()
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build()
            )
            .setAudioFormat(
                AudioFormat.Builder()
                    .setSampleRate(sampleRate)
                    .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                    .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                    .build()
            )
            .setBufferSizeInBytes(maxOf(byteSize, minBuf))
            .setTransferMode(AudioTrack.MODE_STATIC)
            .build()

        synchronized(trackLock) {
            activeTrack = track
        }
        track.write(pcm, 0, pcm.size)
        track.play()

        val durationMs = (pcm.size * 1000L / sampleRate) + 40L
        delay(durationMs)
    }

    private fun stopActiveTrack() {
        val trackToRelease = synchronized(trackLock) {
            val current = activeTrack
            activeTrack = null
            current
        } ?: return
        runCatching {
            if (trackToRelease.playState == AudioTrack.PLAYSTATE_PLAYING) {
                trackToRelease.stop()
            }
        }
        runCatching {
            trackToRelease.release()
        }
    }

    fun stop() {
        activeJob?.cancel()
        activeJob = null
        stopActiveTrack()
        _isPlayingChime.value = false
    }

    fun trimCache() {
        pcmCache.evictAll()
    }

    fun release() {
        stop()
        trimCache()
        scope.cancel()
    }

    private data class NoteSpec(
        val freqHz: Double,
        val startSec: Double,
        val durationSec: Double,
        val gain: Double,
    )

    companion object {
        private const val SAMPLE_RATE = 24_000
    }
}
