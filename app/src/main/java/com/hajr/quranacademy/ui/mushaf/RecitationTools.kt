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

    fun playLast(onDone: () -> Unit = {}) {
        val target = file ?: return
        if (!target.exists()) return
        stopPlayback()
        runCatching {
            player = MediaPlayer().apply {
                setDataSource(target.absolutePath)
                setOnPreparedListener { it.start() }
                setOnCompletionListener { onDone() }
                prepareAsync()
            }
        }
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
    private val onError: (String) -> Unit
) {
    private var recognizer: SpeechRecognizer? = null
    private var expected: List<String> = emptyList()
    private var lastProgress = 0

    val isAvailable: Boolean get() = SpeechRecognizer.isRecognitionAvailable(context)

    fun follow(verseWords: List<String>) {
        expected = verseWords.map(::normalize)
        lastProgress = 0
        stop()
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
                val text = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                    ?.firstOrNull().orEmpty()
                update(text)
            }
            override fun onError(error: Int) {
                if (error != SpeechRecognizer.ERROR_NO_MATCH && error != SpeechRecognizer.ERROR_SPEECH_TIMEOUT) {
                    onError("تعذر الاستماع لصوتك ($error)")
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
        var index = 0
        for (token in spoken) {
            if (index >= expected.size) break
            if (similar(expected[index], token)) index++
        }
        if (index != lastProgress) {
            lastProgress = index
            onProgress(index)
        }
    }

    fun stop() {
        runCatching { recognizer?.stopListening() }
        runCatching { recognizer?.destroy() }
        recognizer = null
    }

    private fun normalize(word: String): String =
        word.replace(Regex("[\\u0610-\\u061A\\u064B-\\u065F\\u0670\\u06D6-\\u06ED\\u0640]"), "")
            .replace('أ', 'ا').replace('إ', 'ا').replace('آ', 'ا')
            .replace('ى', 'ي').replace('ة', 'ه')
            .replace('ؤ', 'و').replace('ئ', 'ي')
            .trim()

    private fun similar(a: String, b: String): Boolean {
        if (a.isEmpty() || b.isEmpty()) return false
        if (a == b) return true
        if (a.length >= 3 && b.length >= 3 && (a.startsWith(b) || b.startsWith(a))) return true
        return false
    }
}
