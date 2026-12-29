package com.example.audio

import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.PlaybackParams
import android.os.Build
import android.util.Log
import com.example.data.VoiceClip
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.io.File

private const val TAG = "AudioPlayerController"

data class PlaybackState(
    val activeClip: VoiceClip? = null,
    val isPlaying: Boolean = false,
    val positionMs: Long = 0L,
    val durationMs: Long = 0L,
    val speed: Float = 1.0f,
    val error: String? = null,
)

class AudioPlayerController(
    private val scope: CoroutineScope,
) {
    private var mediaPlayer: MediaPlayer? = null
    private var progressJob: Job? = null

    private val _state = MutableStateFlow(PlaybackState())
    val state: StateFlow<PlaybackState> = _state.asStateFlow()

    fun toggleClip(clip: VoiceClip) {
        val current = _state.value
        if (current.activeClip?.id == clip.id && mediaPlayer != null) {
            if (current.isPlaying) pause() else resume()
            return
        }
        playClip(clip)
    }

    fun playClip(clip: VoiceClip) {
        val file = File(clip.filePath)
        if (!file.exists()) {
            _state.update {
                it.copy(
                    activeClip = clip,
                    isPlaying = false,
                    error = "Audio file not found on device.",
                )
            }
            return
        }

        releasePlayerOnly()

        val speed = _state.value.speed
        try {
            val player = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .build()
                )
                setDataSource(file.absolutePath)
                setOnPreparedListener { mp ->
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && speed != 1.0f) {
                        runCatching {
                            mp.playbackParams = PlaybackParams().setSpeed(speed)
                        }
                    }
                    mp.start()
                    _state.update {
                        it.copy(
                            activeClip = clip,
                            isPlaying = true,
                            positionMs = 0L,
                            durationMs = mp.duration.toLong().coerceAtLeast(clip.durationMs),
                            error = null,
                        )
                    }
                    startProgressTicker()
                }
                setOnCompletionListener { mp ->
                    stopProgressTicker()
                    _state.update {
                        it.copy(
                            isPlaying = false,
                            positionMs = mp.duration.toLong().coerceAtLeast(it.durationMs),
                        )
                    }
                }
                setOnErrorListener { _, what, extra ->
                    Log.e(TAG, "MediaPlayer error what=$what extra=$extra")
                    stopProgressTicker()
                    _state.update {
                        it.copy(
                            isPlaying = false,
                            error = "Playback failed (code $what).",
                        )
                    }
                    true
                }
                prepareAsync()
            }
            mediaPlayer = player
            _state.update {
                it.copy(
                    activeClip = clip,
                    positionMs = 0L,
                    durationMs = clip.durationMs,
                    error = null,
                )
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to start audio playback", e)
            _state.update {
                it.copy(
                    activeClip = clip,
                    isPlaying = false,
                    error = e.localizedMessage ?: "Unable to play audio.",
                )
            }
        }
    }

    fun setActiveClipPreview(clip: VoiceClip) {
        if (_state.value.activeClip?.id == clip.id) return
        stop()
        _state.value = PlaybackState(
            activeClip = clip,
            isPlaying = false,
            positionMs = 0L,
            durationMs = clip.durationMs,
            speed = _state.value.speed,
        )
    }

    fun pause() {
        runCatching {
            if (mediaPlayer?.isPlaying == true) {
                mediaPlayer?.pause()
            }
        }
        stopProgressTicker()
        _state.update { it.copy(isPlaying = false) }
    }

    fun resume() {
        val player = mediaPlayer
        val activeClip = _state.value.activeClip
        if (player == null) {
            if (activeClip != null) playClip(activeClip)
            return
        }
        runCatching {
            val pos = player.currentPosition
            val dur = player.duration
            if (dur > 0 && pos >= dur - 80) {
                player.seekTo(0)
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                runCatching {
                    player.playbackParams = PlaybackParams().setSpeed(_state.value.speed)
                }
            }
            player.start()
            _state.update { it.copy(isPlaying = true, error = null) }
            startProgressTicker()
        }.onFailure { e ->
            Log.e(TAG, "Resume failed", e)
            if (activeClip != null) playClip(activeClip)
        }
    }

    fun seekTo(positionMs: Long) {
        val player = mediaPlayer
        val duration = _state.value.durationMs
        val clamped = positionMs.coerceIn(0L, duration.coerceAtLeast(0L))
        if (player != null) {
            runCatching { player.seekTo(clamped.toInt()) }
        }
        _state.update { it.copy(positionMs = clamped) }
    }

    fun skipBy(deltaMs: Long) {
        seekTo(_state.value.positionMs + deltaMs)
    }

    fun setSpeed(speed: Float) {
        _state.update { it.copy(speed = speed) }
        val player = mediaPlayer ?: return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && _state.value.isPlaying) {
            runCatching {
                player.playbackParams = PlaybackParams().setSpeed(speed)
            }
        }
    }

    fun stop() {
        releasePlayerOnly()
        _state.update {
            it.copy(
                activeClip = null,
                isPlaying = false,
                positionMs = 0L,
                durationMs = 0L,
                error = null,
            )
        }
    }

    private fun startProgressTicker() {
        stopProgressTicker()
        progressJob = scope.launch {
            while (isActive) {
                val player = mediaPlayer ?: break
                val playing = runCatching { player.isPlaying }.getOrDefault(false)
                if (!playing) break
                val pos = runCatching { player.currentPosition.toLong() }.getOrDefault(0L)
                val dur = runCatching { player.duration.toLong() }.getOrDefault(_state.value.durationMs)
                _state.update {
                    it.copy(
                        positionMs = pos.coerceAtLeast(0L),
                        durationMs = dur.coerceAtLeast(it.durationMs),
                    )
                }
                delay(60L)
            }
        }
    }

    private fun stopProgressTicker() {
        progressJob?.cancel()
        progressJob = null
    }

    private fun releasePlayerOnly() {
        stopProgressTicker()
        mediaPlayer?.let { mp ->
            runCatching {
                if (mp.isPlaying) mp.stop()
                mp.reset()
                mp.release()
            }
        }
        mediaPlayer = null
    }

    fun release() {
        releasePlayerOnly()
    }
}
