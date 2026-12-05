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
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.GraphicEq
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material.icons.outlined.Pause
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Stop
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hajr.quranacademy.data.AppContainer
import com.hajr.quranacademy.data.model.Ayah
import com.hajr.quranacademy.ui.theme.QuranFont

/** Word-by-word recitation files used for exact highlighting. */
private fun wordUrl(surah: Int, ayah: Int, wordIndex: Int): String =
    "https://audio.qurancdn.com/wbw/%03d_%03d_%03d.mp3".format(surah, ayah, wordIndex)

private val ARABIC_DIGITS = charArrayOf('٠', '١', '٢', '٣', '٤', '٥', '٦', '٧', '٨', '٩')

private fun arabicNumber(value: Int): String =
    value.toString().map { ARABIC_DIGITS[it - '0'] }.joinToString("")

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MushafScreen(container: AppContainer) {
    val surahs = remember { container.quranRepository.surahs }
    var surahNumber by remember { mutableIntStateOf(1) }
    var query by remember { mutableStateOf("") }
    var playingSurah by remember { mutableIntStateOf(-1) }
    var playingAyah by remember { mutableIntStateOf(-1) }
    var activeWord by remember { mutableIntStateOf(-1) }
    var isPlaying by remember { mutableStateOf(false) }
    val context = LocalContext.current
    var reciterId by remember { mutableStateOf(RECITERS.first().id) }
    var recording by remember { mutableStateOf(false) }
    var status by remember { mutableStateOf("") }
    val recorder = remember { RecorderController(context) }
    val follower = remember {
        VoiceFollower(
            context = context,
            onProgress = { activeWord = it },
            onError = { status = it }
        )
    }
    val micPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) {
            recording = recorder.start().isSuccess
            status = if (recording) "جاري التسجيل…" else "تعذر بدء التسجيل"
        } else {
            status = "لازم تسمح للميكروفون"
        }
    }

    val listState = rememberLazyListState()
    val surah = remember(surahNumber) { container.quranRepository.surah(surahNumber) }
    val ayahs = surah?.ayahs.orEmpty()

    val player = remember {
        WordSequencePlayer(
            onWordStart = { activeWord = it },
            onFinished = {
                // continue with the next verse of the same surah
                val next = playingAyah + 1
                if (next <= ayahs.size) {
                    playingAyah = next
                    activeWord = -1
                } else {
                    isPlaying = false
                    playingAyah = -1
                    activeWord = -1
                }
            }
        )
    }

    fun playAyah(number: Int) {
        val verse = ayahs.firstOrNull { it.number == number } ?: return
        val words = verse.text.split(" ").filter { it.isNotBlank() }
        playingSurah = surahNumber
        playingAyah = number
        isPlaying = true
        player.play(words.indices.map { wordUrl(surahNumber, number, it + 1) })
    }

    // Chain to the next verse once the current one ends.
    LaunchedEffect(playingAyah, isPlaying) {
        if (isPlaying && playingAyah > 0 && activeWord == -1 && playingAyah <= ayahs.size) {
            val verse = ayahs.firstOrNull { it.number == playingAyah }
            if (verse != null) {
                val words = verse.text.split(" ").filter { it.isNotBlank() }
                if (words.isNotEmpty()) {
                    player.play(words.indices.map { wordUrl(surahNumber, playingAyah, it + 1) })
                }
            }
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            player.stop()
            follower.stop()
            recorder.release()
        }
    }

    val filtered = remember(query) {
        if (query.isBlank()) surahs
        else surahs.filter { it.name.contains(query) || it.number.toString() == query.trim() }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            placeholder = { Text("ابحث باسم السورة أو رقمها") },
            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            shape = RoundedCornerShape(16.dp)
        )

        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(filtered, key = { it.number }) { item ->
                val selected = item.number == surahNumber
                Box(
                    modifier = Modifier
                        .background(
                            if (selected) Color(0xFF075B46) else Color(0xFFF1F5F4),
                            RoundedCornerShape(12.dp)
                        )
                        .clickable {
                            surahNumber = item.number
                            player.stop()
                            isPlaying = false
                            playingAyah = -1
                            activeWord = -1
                        }
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = item.name,
                        color = if (selected) Color.White else Color(0xFF1B2C2A),
                        fontSize = 13.sp
                    )
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "سورة ${surah?.name ?: ""}",
                fontWeight = FontWeight.Bold,
                color = Color(0xFF075B46),
                modifier = Modifier.weight(1f)
            )
            IconButton(onClick = {
                if (isPlaying) {
                    player.stop()
                    isPlaying = false
                    activeWord = -1
                } else {
                    playAyah(if (playingAyah > 0) playingAyah else 1)
                }
            }) {
                Icon(
                    imageVector = if (isPlaying) Icons.Outlined.Pause else Icons.Outlined.PlayArrow,
                    contentDescription = null,
                    tint = Color(0xFF075B46)
                )
            }
        }

        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            items(RECITERS, key = { it.id }) { reciter ->
                val selected = reciter.id == reciterId
                Box(
                    modifier = Modifier
                        .background(
                            if (selected) Color(0xFF103D35) else Color(0xFFE8EFEC),
                            RoundedCornerShape(10.dp)
                        )
                        .clickable {
                            reciterId = reciter.id
                            container.player.setReciter(reciter.id)
                        }
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Text(
                        reciter.label,
                        color = if (selected) Color.White else Color(0xFF1B2C2A),
                        fontSize = 12.sp
                    )
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            IconButton(onClick = {
                val verse = if (playingAyah > 0) playingAyah else 1
                container.player.setReciter(reciterId)
                container.player.playAyah(surahNumber, verse)
                status = "تلاوة القارئ"
            }) {
                Icon(Icons.Outlined.GraphicEq, contentDescription = "القارئ", tint = Color(0xFF075B46))
            }
            IconButton(onClick = {
                if (recording) {
                    val saved = recorder.stop()
                    recording = false
                    status = if (saved != null) "تم حفظ تسجيلك" else "التسجيل قصير جداً"
                } else if (hasMicrophone(context)) {
                    recording = recorder.start().isSuccess
                    status = if (recording) "جاري التسجيل…" else "تعذر بدء التسجيل"
                } else {
                    micPermission.launch(Manifest.permission.RECORD_AUDIO)
                }
            }) {
                Icon(
                    if (recording) Icons.Outlined.Stop else Icons.Outlined.Mic,
                    contentDescription = "تسجيل",
                    tint = if (recording) Color(0xFFB84E4E) else Color(0xFF075B46)
                )
            }
            IconButton(onClick = {
                recorder.playLast()
                status = "تسجيلي"
            }) {
                Icon(Icons.Outlined.PlayArrow, contentDescription = "تسجيلي", tint = Color(0xFF075B46))
            }
            IconButton(onClick = {
                val verse = ayahs.firstOrNull { it.number == (if (playingAyah > 0) playingAyah else 1) }
                if (verse == null) {
                    status = "اختر آية أولاً"
                } else {
                    activeWord = 0
                    follower.follow(verse.text.split(" ").filter { it.isNotBlank() })
                    status = "استمع لصوتك… الكلمات غادي تضيء"
                }
            }) {
                Icon(Icons.Outlined.Mic, contentDescription = "تابع صوتي", tint = Color(0xFFB89A5A))
            }
        }

        if (status.isNotBlank()) {
            Text(
                text = status,
                color = Color(0xFF64736F),
                fontSize = 12.sp,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 2.dp)
            )
        }

        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .background(Color.White),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 20.dp, vertical = 8.dp)
        ) {
            items(ayahs, key = { it.number }) { verse ->
                val isActive = playingSurah == surahNumber && playingAyah == verse.number
                VerseLine(
                    verse = verse,
                    activeWord = if (isActive) activeWord else -1,
                    onClick = { playAyah(verse.number) }
                )
                Spacer(Modifier.height(2.dp))
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun VerseLine(verse: Ayah, activeWord: Int, onClick: () -> Unit) {
    val words = remember(verse.number) { verse.text.split(" ").filter { it.isNotBlank() } }
    FlowRow(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.Center
    ) {
        words.forEachIndexed { index, word ->
            val color = when {
                index == activeWord -> Color(0xFFC9A227)
                activeWord >= 0 && index < activeWord -> Color(0xFF1B2C2A)
                else -> Color(0x4D1B2C2A)
            }
            Text(
                text = word,
                fontFamily = QuranFont,
                fontSize = 26.sp,
                lineHeight = 44.sp,
                color = color,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 2.dp)
            )
        }
        Text(
            text = " ۝" + arabicNumber(verse.number),
            fontFamily = QuranFont,
            fontSize = 20.sp,
            color = Color(0xFF075B46),
            modifier = Modifier.padding(start = 4.dp)
        )
    }
}
