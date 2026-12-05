package com.hajr.quranacademy.ui.mushaf

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.GraphicEq
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Stop
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hajr.quranacademy.data.AppContainer
import com.hajr.quranacademy.data.model.Ayah
import com.hajr.quranacademy.ui.theme.QuranFont
import kotlinx.coroutines.delay

private val ARABIC_DIGITS = charArrayOf('٠', '١', '٢', '٣', '٤', '٥', '٦', '٧', '٨', '٩')
private fun arabicNumber(value: Int): String =
    value.toString().map { ARABIC_DIGITS[it - '0'] }.joinToString("")

private val PAGE = Color.White
private val INK = Color(0xFF1B2C2A)
private val FADED = Color(0xFFB2B6B4)
private val GOLD = Color(0xFFC9A227)
private val EMERALD = Color(0xFF075B46)
private val SOFT = Color(0xFFF1F5F4)
private val MUTED = Color(0xFF64736F)

@Composable
fun MushafApp(container: AppContainer) {
    var openSurah by remember { mutableIntStateOf(0) }
    if (openSurah == 0) {
        SurahPickerScreen(container) { openSurah = it }
    } else {
        MushafPageScreen(container, openSurah) { openSurah = 0 }
    }
}

@Composable
private fun SurahPickerScreen(container: AppContainer, onOpen: (Int) -> Unit) {
    val surahs = remember { container.quranRepository.surahs }
    var query by remember { mutableStateOf("") }
    val shown = remember(query, surahs) {
        val q = query.trim()
        if (q.isEmpty()) surahs
        else surahs.filter { it.name.contains(q) || it.number.toString() == q }
    }

    Column(Modifier.fillMaxSize().background(SOFT)) {
        Text(
            text = "المصحف",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = EMERALD,
            modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 22.dp, bottom = 6.dp)
        )
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            placeholder = { Text("ابحث عن سورة") },
            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)
        )
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(shown, key = { it.number }) { surah ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color.White, RoundedCornerShape(18.dp))
                        .clickable { onOpen(surah.number) }
                        .padding(horizontal = 16.dp, vertical = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .background(SOFT, RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(arabicNumber(surah.number), color = EMERALD, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    }
                    Spacer(Modifier.width(14.dp))
                    Column(Modifier.weight(1f)) {
                        Text(surah.name, color = INK, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                        Text(
                            text = "${arabicNumber(surah.ayahCount)} آية · ${if (surah.isMakki) "مكية" else "مدنية"}",
                            color = MUTED,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MushafPageScreen(container: AppContainer, surahNumber: Int, onBack: () -> Unit) {
    val context = LocalContext.current
    val surah = remember(surahNumber) { container.quranRepository.surah(surahNumber) }
    val ayahs = surah?.ayahs.orEmpty()
    val listState = rememberLazyListState()

    var reciterId by remember { mutableStateOf(RECITERS.first().id) }
    var menuOpen by remember { mutableStateOf(false) }
    var recording by remember { mutableStateOf(false) }
    var seconds by remember { mutableIntStateOf(0) }
    var status by remember { mutableStateOf("") }
    var activeVerse by remember { mutableIntStateOf(-1) }
    var activeWord by remember { mutableIntStateOf(-1) }
    var loadingAudio by remember { mutableStateOf(false) }

    val recorder = remember { RecorderController(context) }
    val follower = remember {
        VoiceFollower(
            context = context,
            onProgress = { count -> activeWord = count },
            onError = { status = it }
        )
    }
    val micPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) startSession() else status = "لازم تسمح للميكروفون"
    }

    fun startSession() {
        val target = ayahs.firstOrNull() ?: return
        val started = recorder.start()
        if (started.isFailure) {
            status = "تعذر بدء التسجيل"
            return
        }
        recording = true
        seconds = 0
        activeVerse = target.number
        activeWord = 0
        follower.follow(target.text.split(" ").filter { it.isNotBlank() })
        status = "جاري التسجيل… اقرأ والكلمات تضيء"
    }

    fun stopSession() {
        val saved = recorder.stop()
        follower.stop()
        recording = false
        status = if (saved != null) "تم حفظ تسجيلك (${seconds} ثانية)" else "التسجيل قصير جداً"
    }

    LaunchedEffect(recording) {
        while (recording) {
            delay(1000)
            seconds += 1
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            follower.stop()
            recorder.release()
        }
    }

    val reciterLabel = RECITERS.firstOrNull { it.id == reciterId }?.label ?: ""

    Column(Modifier.fillMaxSize().background(PAGE)) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { if (recording) stopSession(); onBack() }) {
                Icon(Icons.AutoMirrored.Outlined.ArrowForward, contentDescription = "رجوع", tint = EMERALD)
            }
            Text(
                text = "سورة ${surah?.name ?: ""}",
                color = EMERALD,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                modifier = Modifier.weight(1f)
            )
            Box {
                Row(
                    modifier = Modifier
                        .background(EMERALD, RoundedCornerShape(10.dp))
                        .clickable { menuOpen = true }
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(reciterLabel, color = Color.White, fontSize = 12.sp)
                    Text(" ▾", color = Color.White, fontSize = 12.sp)
                }
                DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                    RECITERS.forEach { reciter ->
                        DropdownMenuItem(
                            text = { Text(reciter.label) },
                            onClick = {
                                reciterId = reciter.id
                                container.player.setReciter(reciter.id)
                                menuOpen = false
                            }
                        )
                    }
                }
            }
        }

        LazyColumn(
            state = listState,
            modifier = Modifier.weight(1f).background(PAGE),
            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 6.dp)
        ) {
            items(ayahs, key = { it.number }) { verse ->
                VerseLine(
                    verse = verse,
                    activeWord = if (activeVerse == verse.number) activeWord else -1,
                    isActiveVerse = activeVerse == verse.number
                )
                Spacer(Modifier.height(6.dp))
            }
        }

        if (status.isNotBlank()) {
            Text(
                text = status,
                color = MUTED,
                fontSize = 12.sp,
                modifier = Modifier.padding(horizontal = 18.dp, vertical = 4.dp)
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .background(if (recording) Color(0xFFB84E4E) else EMERALD, RoundedCornerShape(26.dp))
                    .clickable {
                        if (recording) stopSession()
                        else if (hasMicrophone(context)) startSession()
                        else micPermission.launch(Manifest.permission.RECORD_AUDIO)
                    },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (recording) Icons.Outlined.Stop else Icons.Outlined.Mic,
                    contentDescription = null,
                    tint = Color.White
                )
            }
            Column(Modifier.weight(1f)) {
                Text(
                    text = if (recording) formatTime(seconds) else "اضغط للتسجيل",
                    color = INK,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = if (recording) "التلوين يتبع صوتك" else "الكلمات تضيء مع تلاوتك",
                    color = MUTED,
                    fontSize = 11.sp
                )
            }
            if (recording) {
                IconButton(onClick = { stopSession() }) {
                    Icon(Icons.Outlined.Delete, contentDescription = "إيقاف", tint = MUTED)
                }
            } else {
                IconButton(onClick = {
                    recorder.playLast()
                    status = "تسجيلي"
                }) {
                    Icon(Icons.Outlined.PlayArrow, contentDescription = "تسجيلي", tint = GOLD)
                }
            }
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .background(EMERALD, RoundedCornerShape(26.dp))
                    .clickable {
                        loadingAudio = true
                        container.player.setReciter(reciterId)
                        container.player.playAyah(surahNumber, if (activeVerse > 0) activeVerse else 1)
                        status = "تلاوة $reciterLabel"
                    },
                contentAlignment = Alignment.Center
            ) {
                if (loadingAudio) {
                    CircularProgressIndicator(color = Color.White, strokeWidth = 2.dp, modifier = Modifier.size(22.dp))
                } else {
                    Icon(Icons.Outlined.GraphicEq, contentDescription = "القارئ", tint = Color.White)
                }
            }
        }
    }

    LaunchedEffect(container.player.state.value.isPlaying) {
        loadingAudio = false
    }
}

private fun formatTime(total: Int): String {
    val m = total / 60
    val s = total % 60
    return "%02d:%02d".format(m, s)
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun VerseLine(verse: Ayah, activeWord: Int, isActiveVerse: Boolean) {
    // Words are derived from the verse itself on every recomposition, so switching
    // surahs can never show another surah's text.
    val words = verse.text.split(" ").filter { it.isNotBlank() }
    FlowRow(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.Center
    ) {
        words.forEachIndexed { index, word ->
            val color = when {
                !isActiveVerse -> FADED
                index == activeWord -> GOLD
                index < activeWord -> INK
                else -> FADED
            }
            Text(
                text = word,
                fontFamily = QuranFont,
                fontSize = 25.sp,
                lineHeight = 42.sp,
                color = color,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 2.dp)
            )
        }
        Text(
            text = " ۝" + arabicNumber(verse.number),
            fontFamily = QuranFont,
            fontSize = 18.sp,
            color = EMERALD,
            modifier = Modifier.padding(start = 4.dp)
        )
    }
}
