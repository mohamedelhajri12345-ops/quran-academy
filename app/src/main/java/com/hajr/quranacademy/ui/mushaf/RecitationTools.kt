package com.hajr.quranacademy.ui.mushaf

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.media.MediaPlayer
import android.media.MediaRecorder
import android.os.Build
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.util.Log
import androidx.core.content.ContextCompat
import java.io.File

/** The four reciters offered in the reader. */
data class ReciterOption(val id: String, val label: String)

val RECITERS = listOf(
    ReciterOption("ar.alafasy", "العفاسي"),
    ReciterOption("ar.mahermuaiqly", "المعيقلي"),
    ReciterOption("ar.husary", "الحصري"),
    ReciterOption("ar.abdulbasitmurattal", "عبد الباسط")
)

fun hasMicrophone(context: Context): Boolean =
    ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) ==
        PackageManager.PERMISSION_GRANTED

/**
 * Records the learner's recitation to a private file and plays it back.
 * Permission handling and the full lifecycle live here so screens stay simple.
 */
class RecorderController(private val context: Context) {

    private var recorder: MediaRecorder? = null
    private var player: MediaPlayer? = null
    var file: File? = null
        private set

    val isRecording: Boolean get() = recorder != null

    fun start(): Result<File> = runCatching {
        stopPlayback()
        releaseRecorder()
        val target = File(context.filesDir, "recitation_${System.currentTimeMillis()}.m4a")
        val rec = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) MediaRecorder(context)
        else @Suppress("DEPRECATION") MediaRecorder()
        rec.apply {
            setAudioSource(MediaRecorder.AudioSource.MIC)
            setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
            setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
            setAudioEncodingBitRate(96_000)
            setAudioSamplingRate(44_100)
            setOutputFile(target.absolutePath)
            prepare()
            start()
        }
        recorder = rec
        file = target
        target
    }

    fun stop(): File? {
        val target = file
        try {
            recorder?.stop()
        } catch (e: Exception) {
            Log.w("RecorderController", "stop failed", e)
        }
        releaseRecorder()
        return target?.takeIf { it.exists() && it.length() > 1024 }
    }

    fun playLast(onDone: () -> Unit = {}): Boolean {
        val target = file ?: return false
        if (!target.exists() || target.length() < 1024) return false
        stopPlayback()
        return runCatching {
            player = MediaPlayer().apply {
                setDataSource(target.absolutePath)
                setOnPreparedListener { it.start() }
                setOnCompletionListener { onDone() }
                prepareAsync()
            }
        }.isSuccess
    }

    fun stopPlayback() {
        runCatching { player?.release() }
        player = null
    }

    fun release() {
        releaseRecorder()
        stopPlayback()
    }

    private fun releaseRecorder() {
        runCatching { recorder?.release() }
        recorder = null
    }
}

/**
 * Follows the learner's voice with the platform speech recogniser and reports how many
 * words of the verse have been recognised so far. It is an aid, not a Tajweed judgement:
 * Arabic recognition quality depends on the device.
 */
class VoiceFollower(
    private val context: Context,
    private val onProgress: (Int) -> Unit,
    private val onError: (String) -> Unit,
    private val onVerseComplete: () -> Unit = {}
) {
    private var recognizer: SpeechRecognizer? = null
    private var expected: List<String> = emptyList()
    private var lastProgress = 0
    @Volatile private var active = false
    private val handler = android.os.Handler(android.os.Looper.getMainLooper())

    val isAvailable: Boolean get() = SpeechRecognizer.isRecognitionAvailable(context)

    fun follow(verseWords: List<String>) {
        expected = verseWords.map(::normalize)
        lastProgress = 0
        active = true
        listen()
    }

    private fun listen() {
        if (!active) return
        runCatching { recognizer?.destroy() }
        recognizer = null
        if (!isAvailable) {
            onError("التعرف على الصوت غير متاح على هذا الجهاز")
            return
        }
        val rec = SpeechRecognizer.createSpeechRecognizer(context)
        recognizer = rec
        rec.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) {}
            override fun onBeginningOfSpeech() {}
            override fun onRmsChanged(rmsdB: Float) {}
            override fun onBufferReceived(buffer: ByteArray?) {}
            override fun onEndOfSpeech() {}
            override fun onPartialResults(partialResults: Bundle?) {
                val text = partialResults?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                    ?.firstOrNull().orEmpty()
                update(text)
            }
            override fun onResults(results: Bundle?) {
                val list = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION).orEmpty()
                // try every alternative: Arabic recognisers often rank the right one second
                list.forEach { update(it) }
                if (active) handler.postDelayed({ listen() }, 150)
            }
            override fun onError(error: Int) {
                val recoverable = error == SpeechRecognizer.ERROR_NO_MATCH ||
                    error == SpeechRecognizer.ERROR_SPEECH_TIMEOUT ||
                    error == SpeechRecognizer.ERROR_RECOGNIZER_BUSY
                if (recoverable && active) {
                    handler.postDelayed({ listen() }, 250)
                } else if (error == SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS) {
                    this@VoiceFollower.onError("لازم تسمح للميكروفون")
                } else if (active) {
                    handler.postDelayed({ listen() }, 600)
                }
            }
            override fun onEvent(eventType: Int, params: Bundle?) {}
        })
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "ar-SA")
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 3)
        }
        runCatching { rec.startListening(intent) }
            .onFailure { onError("تعذر بدء الاستماع") }
    }

    private fun update(recognizedText: String) {
        val spoken = recognizedText.split(" ").map(::normalize).filter { it.isNotBlank() }
        if (spoken.isEmpty()) return
        var index = lastProgress
        var cursor = 0
        while (cursor < spoken.size && index < expected.size) {
            val target = expected[index]
            val names = spelledOut(target)
            // Muqatta'at: "الم" may arrive as one token or as "الف لام ميم".
            if (target.length in 2..5 && names.size == target.length &&
                cursor + names.size <= spoken.size &&
                names.indices.all { similar(names[it], spoken[cursor + it]) }
            ) {
                index += 1
                cursor += names.size
                continue
            }
            val window = minOf(index + 2, expected.size - 1)
            val hit = (index..window).firstOrNull { similar(expected[it], spoken[cursor]) }
            if (hit != null) {
                index = hit + 1
            }
            cursor += 1
        }
        if (index > lastProgress) {
            lastProgress = index
            onProgress(index)
            if (index >= expected.size) onVerseComplete()
        }
    }

    fun stop() {
        active = false
        handler.removeCallbacksAndMessages(null)
        runCatching { recognizer?.stopListening() }
        runCatching { recognizer?.destroy() }
        recognizer = null
    }

    private fun normalize(word: String): String =
        word.replace(Regex("[\\u0610-\\u061A\\u064B-\\u065F\\u0670\\u06D6-\\u06ED\\u0640\\u08D3-\\u08FF]"), "")
            .replace('ٱ', 'ا').replace('أ', 'ا').replace('إ', 'ا').replace('آ', 'ا')
            .replace('ى', 'ي').replace('ة', 'ه')
            .replace('ؤ', 'و').replace('ئ', 'ي')
            .replace(Regex("[^\\u0621-\\u064A]"), "")
            .trim()

    /**
     * Opening letters (e.g. الم) are recited by letter NAME, and recognisers return them
     * spelled out ("الف لام ميم") or as the plain letters. Accept both.
     */
    private val letterNames = mapOf(
        'ا' to "الف", 'ب' to "باء", 'ت' to "تاء", 'ث' to "ثاء", 'ج' to "جيم", 'ح' to "حاء",
        'خ' to "خاء", 'د' to "دال", 'ذ' to "ذال", 'ر' to "راء", 'ز' to "زاي", 'س' to "سين",
        'ش' to "شين", 'ص' to "صاد", 'ض' to "ضاد", 'ط' to "طاء", 'ظ' to "ظاء", 'ع' to "عين",
        'غ' to "غين", 'ف' to "فاء", 'ق' to "قاف", 'ك' to "كاف", 'ل' to "لام", 'م' to "ميم",
        'ن' to "نون", 'ه' to "هاء", 'و' to "واو", 'ي' to "ياء"
    )

    private fun spelledOut(word: String): List<String> =
        word.mapNotNull { letterNames[it] }

    private fun similar(a: String, b: String): Boolean {
        if (a.isEmpty() || b.isEmpty()) return false
        if (a == b) return true
        val longest = maxOf(a.length, b.length)
        if (longest <= 2) return false
        return editDistance(a, b) <= if (longest >= 6) 2 else 1
    }

    private fun editDistance(a: String, b: String): Int {
        val dp = IntArray(b.length + 1) { it }
        for (i in 1..a.length) {
            var prev = dp[0]
            dp[0] = i
            for (j in 1..b.length) {
                val tmp = dp[j]
                dp[j] = minOf(dp[j] + 1, dp[j - 1] + 1, prev + if (a[i - 1] == b[j - 1]) 0 else 1)
                prev = tmp
            }
        }
        return dp[b.length]
    }
}


/** A recitable word has at least one Arabic letter; stop marks (ۛ ۖ ۗ) are not words. */
private val ARABIC_LETTER = Regex("[\\u0621-\\u064A\\u0671]")

/**
 * Splits a verse into display tokens and tells which of them are recitable words.
 * The highlight index always counts recitable words only, so display and matching
 * can never drift apart because of waqf marks.
 */
class VerseWords(text: String) {
    val tokens: List<String> = text.split(" ").filter { it.isNotBlank() }
    val isWord: List<Boolean> = tokens.map { ARABIC_LETTER.containsMatchIn(it) }
    val words: List<String> = tokens.filterIndexed { i, _ -> isWord[i] }

    /** Maps a recitable-word index to the token index used for drawing. */
    fun tokenIndexOfWord(wordIndex: Int): Int {
        var seen = -1
        for (i in tokens.indices) {
            if (isWord[i]) seen++
            if (seen == wordIndex) return i
        }
        return -1
    }
}
