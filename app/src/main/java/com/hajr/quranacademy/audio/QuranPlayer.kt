package com.hajr.quranacademy.audio

import android.content.Context
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import com.hajr.quranacademy.data.model.Quran
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class PlaybackState(
    val surah: Int = 1,
    val ayah: Int = 1,
    val isPlaying: Boolean = false,
    val speed: Float = 1f,
    val repeatEnabled: Boolean = false,
    val rangeEnd: Int = 0,
    val error: String? = null
)

/**
 * Verse-level Quran player built on Media3 ExoPlayer.
 * Supports single verse playback, verse/range repeat and playback speed.
 * All state is exposed as a StateFlow so the UI never reads player internals directly.
 */
class QuranPlayer(
    private val context: Context,
    private val quran: Quran,
    private val scope: CoroutineScope
) {
    private val _state = MutableStateFlow(PlaybackState())
    val state: StateFlow<PlaybackState> = _state.asStateFlow()

    private var reciterId: String = QuranAudio.reciters.first().id
    private var monitor: Job? = null

    private val player: ExoPlayer = ExoPlayer.Builder(context).build().apply {
        addListener(object : Player.Listener {
            override fun onPlaybackStateChanged(playbackState: Int) {
                if (playbackState == Player.STATE_ENDED) handleEnded()
            }

            override fun onPlayerError(error: androidx.media3.common.PlaybackException) {
                _state.value = _state.value.copy(
                    isPlaying = false,
                    error = "تعذر تشغيل التلاوة. تحقق من اتصالك بالإنترنت."
                )
            }
        })
    }

    fun setReciter(id: String) {
        reciterId = id
        if (_state.value.isPlaying) playAyah(_state.value.surah, _state.value.ayah)
    }

    fun playAyah(surah: Int, ayah: Int, rangeEnd: Int = 0) {
        _state.value = _state.value.copy(
            surah = surah, ayah = ayah, rangeEnd = rangeEnd,
            isPlaying = true, error = null
        )
        player.setMediaItem(MediaItem.fromUri(QuranAudio.ayahUrl(quran, reciterId, surah, ayah)))
        player.prepare()
        player.play()
        startMonitor()
    }

    fun toggle() {
        val s = _state.value
        if (player.isPlaying) {
            player.pause()
            _state.value = s.copy(isPlaying = false)
        } else {
            if (player.mediaItemCount == 0) playAyah(s.surah, s.ayah, s.rangeEnd)
            else { player.play(); _state.value = s.copy(isPlaying = true) }
        }
    }

    fun stop() {
        player.stop()
        monitor?.cancel()
        _state.value = _state.value.copy(isPlaying = false)
    }

    fun setRepeat(enabled: Boolean) {
        _state.value = _state.value.copy(repeatEnabled = enabled)
    }

    fun setSpeed(value: Float) {
        val v = value.coerceIn(0.5f, 1.5f)
        player.setPlaybackSpeed(v)
        _state.value = _state.value.copy(speed = v)
    }

    /** Plays the whole surah as one continuous track (used in listening mode). */
    fun playSurah(surah: Int) {
        _state.value = _state.value.copy(surah = surah, ayah = 1, rangeEnd = 0, isPlaying = true, error = null)
        player.setMediaItem(MediaItem.fromUri(QuranAudio.surahUrl(reciterId, surah)))
        player.prepare()
        player.play()
        startMonitor()
    }

    private fun handleEnded() {
        val s = _state.value
        val end = if (s.rangeEnd >= s.ayah) s.rangeEnd else s.ayah
        if (!s.repeatEnabled) {
            _state.value = s.copy(isPlaying = false)
            return
        }
        val next = if (s.ayah < end) s.ayah + 1 else s.ayah
        playAyah(s.surah, next, end)
    }

    private fun startMonitor() {
        monitor?.cancel()
        monitor = scope.launch(Dispatchers.Main) {
            while (player.isPlaying || player.playbackState == Player.STATE_BUFFERING) {
                delay(500)
            }
        }
    }

    fun release() {
        monitor?.cancel()
        player.release()
    }
}
