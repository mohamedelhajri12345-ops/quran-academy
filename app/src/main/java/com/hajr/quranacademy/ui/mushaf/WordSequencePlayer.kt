package com.hajr.quranacademy.ui.mushaf

import android.media.MediaPlayer
import android.util.Log

/**
 * Plays the word-by-word recitation files of one verse in order and reports which
 * word is currently being recited, so the reader can highlight it in real time.
 * Using the per-word files (not an estimated timer) keeps the highlight exact.
 */
class WordSequencePlayer(
    private val onWordStart: (Int) -> Unit,
    private val onFinished: () -> Unit
) {
    private var player: MediaPlayer? = null
    private var urls: List<String> = emptyList()
    private var index = 0
    private var stopped = false

    fun play(verseUrls: List<String>, startAt: Int = 0) {
        release()
        stopped = false
        urls = verseUrls
        index = startAt.coerceIn(0, (verseUrls.size - 1).coerceAtLeast(0))
        if (urls.isEmpty()) {
            onFinished()
            return
        }
        startCurrent()
    }

    private fun startCurrent() {
        if (stopped) return
        if (index >= urls.size) {
            onFinished()
            return
        }
        onWordStart(index)
        val mp = MediaPlayer()
        player = mp
        try {
            mp.setDataSource(urls[index])
            mp.setOnPreparedListener { it.start() }
            mp.setOnCompletionListener {
                it.release()
                index += 1
                startCurrent()
            }
            mp.setOnErrorListener { failedPlayer, what, extra ->
                Log.w("WordSequencePlayer", "word audio failed ($what/$extra) at $index")
                runCatching { failedPlayer.release() }
                index += 1
                startCurrent()
                true
            }
            mp.prepareAsync()
        } catch (e: Exception) {
            Log.w("WordSequencePlayer", "cannot play word $index", e)
            runCatching { mp.release() }
            index += 1
            startCurrent()
        }
    }

    fun stop() {
        stopped = true
        release()
    }

    private fun release() {
        runCatching { player?.release() }
        player = null
    }
}
