package com.hajr.quranacademy.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.media.MediaPlayer
import android.media.MediaRecorder
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.navigation.NavController
import com.hajr.quranacademy.data.AppContainer
import com.hajr.quranacademy.ui.components.QuranText
import com.hajr.quranacademy.ui.components.RoundedCard
import com.hajr.quranacademy.ui.theme.Emerald
import com.hajr.quranacademy.ui.theme.Gold
import java.io.File

/**
 * Recitation practice: record your voice, then listen to it next to the reciter.
 * The app never claims to judge pronunciation or Tajweed — it is a listening exercise.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecitationScreen(container: AppContainer, navController: NavController) {
    val context = LocalContext.current
    var surah by remember { mutableIntStateOf(112) }
    var ayah by remember { mutableIntStateOf(1) }
    var recorder by remember { mutableStateOf<MediaRecorder?>(null) }
    var recording by remember { mutableStateOf(false) }
    var seconds by remember { mutableIntStateOf(0) }
    var recordFile by remember { mutableStateOf<File?>(null) }
    var player by remember { mutableStateOf<MediaPlayer?>(null) }
    var message by remember { mutableStateOf("") }
    var isError by remember { mutableStateOf(false) }

    val surahObj = container.quranRepository.surah(surah)
    val verse = container.quranRepository.ayahText(surah, ayah)

    fun report(text: String, error: Boolean = false) {
        message = text
        isError = error
    }

    fun releaseRecorder() {
        runCatching { recorder?.release() }
        recorder = null
        recording = false
    }

    fun beginRecording() {
        releaseRecorder()
        val file = File(context.filesDir, "recitation_${surah}_${ayah}.m4a")
        try {
            val rec = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) MediaRecorder(context) else @Suppress("DEPRECATION") MediaRecorder()
            rec.apply {
                setAudioSource(MediaRecorder.AudioSource.MIC)
                setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
                setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
                setAudioEncodingBitRate(96_000)
                setAudioSamplingRate(44_100)
                setOutputFile(file.absolutePath)
                prepare()
                start()
            }
            recorder = rec
            recordFile = file
            recording = true
            seconds = 0
            report("جاري التسجيل… اقرأ الآية بصوت واضح")
        } catch (e: SecurityException) {
            releaseRecorder()
            report("لازم تسمح للميكروفون من إعدادات الهاتف باش تسجل تلاوتك", error = true)
        } catch (e: Exception) {
            releaseRecorder()
            report("تعذر بدء التسجيل: ${e.message ?: "خطأ غير معروف"}", error = true)
        }
    }

    fun requestAndRecord() {
        val granted = ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
        if (granted) beginRecording() else permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
    }

    fun endRecording() {
        val hadRecorder = recorder != null
        try {
            if (hadRecorder) recorder?.stop()
            releaseRecorder()
            val file = recordFile
            if (file != null && file.exists() && file.length() > 1024) {
                report("تم حفظ تسجيلك · ${seconds} ثانية")
            } else {
                report("التسجيل كان قصيراً جداً، جرّب مرة أخرى", error = true)
            }
        } catch (e: Exception) {
            releaseRecorder()
            runCatching { recordFile?.delete() }
            recordFile = null
            report("تعذر حفظ التسجيل: ${e.message ?: "جرّب مرة أخرى"}", error = true)
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) beginRecording() else report("بدون إذن الميكروفون ما نقدرش نسجل تلاوتك", error = true)
    }

    fun playUserRecording() {
        val file = recordFile
        if (file == null || !file.exists()) {
            report("ما كاينش تسجيل بعد، سجّل أولا", error = true)
            return
        }
        runCatching { player?.release() }
        try {
            player = MediaPlayer().apply {
                setDataSource(file.absolutePath)
                setOnPreparedListener { it.start() }
                setOnCompletionListener { report("سال التسجيل") }
                setOnErrorListener { _, _, _ ->
                    report("تعذر تشغيل التسجيل", error = true)
                    true
                }
                prepareAsync()
            }
            report("كنشغل تسجيلك…")
        } catch (e: Exception) {
            report("تعذر تشغيل التسجيل: ${e.message ?: "خطأ"}", error = true)
        }
    }

    LaunchedEffect(recording) {
        while (recording) {
            kotlinx.coroutines.delay(1000)
            seconds += 1
            if (seconds >= 120) endRecording()
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            runCatching { recorder?.release() }
            runCatching { player?.release() }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("سجل تلاوتك") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = "رجوع")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Emerald,
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp)
        ) {
            Spacer(Modifier.height(12.dp))
            RoundedCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            "سورة ${surahObj?.name ?: ""} — الآية $ayah",
                            modifier = Modifier.weight(1f),
                            style = MaterialTheme.typography.labelLarge
                        )
                        IconButton(onClick = { if (ayah > 1) ayah-- }) { Text("−") }
                        IconButton(onClick = { if (ayah < (surahObj?.ayahCount ?: 1)) ayah++ }) { Text("+") }
                    }
                    QuranText(verse, fontSize = 24.sp)
                }
            }

            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = { if (recording) endRecording() else requestAndRecord() },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (recording) MaterialTheme.colorScheme.error else Emerald
                    ),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(if (recording) Icons.Outlined.Stop else Icons.Outlined.Mic, contentDescription = null)
                    Text(if (recording) "  إيقاف (${seconds}ث)" else "  ابدأ التسجيل")
                }
                IconButton(onClick = {
                    runCatching { recordFile?.delete() }
                    recordFile = null
                    seconds = 0
                    report("تم حذف التسجيل")
                }) { Icon(Icons.Outlined.Delete, contentDescription = "حذف") }
            }

            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = { playUserRecording() },
                    colors = ButtonDefaults.buttonColors(containerColor = Gold),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Outlined.PlayArrow, contentDescription = null)
                    Text("  تسجيلي")
                }
                Button(
                    onClick = { container.player.playAyah(surah, ayah) },
                    colors = ButtonDefaults.buttonColors(containerColor = Emerald),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Outlined.PlayArrow, contentDescription = null)
                    Text("  القارئ")
                }
            }

            if (message.isNotBlank()) {
                Spacer(Modifier.height(10.dp))
                Text(
                    message,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                )
            }

            Spacer(Modifier.height(16.dp))
            RoundedCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("تنبيه", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "الاستماع لتسجيلك بجانب تلاوة القارئ تمرين سمعي. التطبيق لا يحكم على صحة النطق أو التجويد، ولا يدعي ذلك.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Spacer(Modifier.height(20.dp))
        }
    }
}
