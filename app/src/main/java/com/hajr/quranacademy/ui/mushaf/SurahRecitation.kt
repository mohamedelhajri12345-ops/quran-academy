package com.hajr.quranacademy.ui.mushaf

import android.content.Context
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import com.hajr.quranacademy.audio.QuranAudio
import com.hajr.quranacademy.data.model.Quran
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** Explicit playback phases so the UI can show spinner, equaliser or idle truthfully. */
enum class ReciteStatus { IDLE, LOADING, PLAYING, ERROR }

data class ReciteState(
    val status: ReciteStatus = ReciteStatus.IDLE,
    val ayah: Int = 0
)

/**
 * Plays a whole surah as ONE continuous playlist (every verse queued), so recitation
 * flows from verse to verse without gaps or re-starts. The status mirrors the real
 * player: LOADING while buffering, PLAYING only when audio is actually coming out.
 */
class SurahRecitation(
    context: Context,
    private val quran: Quran
) {
    private val _state = MutableStateFlow(ReciteState())
    val state: StateFlow<ReciteState> = _state.asStateFlow()

    private var reciterId = QuranAudio.reciters.first().id

    private val player: ExoPlayer = ExoPlayer.Builder(context).build().apply {
        addListener(object : Player.Listener {
            override fun onPlaybackStateChanged(playbackState: Int) = publish()
            override fun onIsPlayingChanged(isPlaying: Boolean) = publish()
            override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) = publish()
            override fun onPlayerError(error: PlaybackException) {
                _state.value = ReciteState(ReciteStatus.ERROR, _state.value.ayah)
            }
        })
    }

    private fun publish() {
        val ayah = player.currentMediaItemIndex + 1
        val status = when {
            player.playbackState == Player.STATE_ENDED -> ReciteStatus.IDLE
            player.playbackState == Player.STATE_IDLE && !player.playWhenReady -> ReciteStatus.IDLE
            player.isPlaying -> ReciteStatus.PLAYING
            player.playWhenReady && player.playbackState == Player.STATE_BUFFERING -> ReciteStatus.LOADING
            player.playWhenReady -> ReciteStatus.LOADING
            else -> ReciteStatus.IDLE
        }
        _state.value = ReciteState(status, if (status == ReciteStatus.IDLE) 0 else ayah)
    }

    fun setReciter(id: String) {
        reciterId = id
    }

    /** Queues verses [from]..[ayahCount] of the surah and starts at [from]. */
    fun play(surah: Int, ayahCount: Int, from: Int = 1) {
        val items = (1..ayahCount).map {
            MediaItem.fromUri(QuranAudio.ayahUrl(quran, reciterId, surah, it))
        }
        player.setMediaItems(items, (from - 1).coerceIn(0, ayahCount - 1), 0L)
        player.prepare()
        player.playWhenReady = true
        _state.value = ReciteState(ReciteStatus.LOADING, from)
    }

    fun stop() {
        player.playWhenReady = false
        player.stop()
        player.clearMediaItems()
        _state.value = ReciteState(ReciteStatus.IDLE, 0)
    }

    val isActive: Boolean
        get() = _state.value.status == ReciteStatus.PLAYING || _state.value.status == ReciteStatus.LOADING

    fun release() {
        runCatching { player.release() }
    }
}
