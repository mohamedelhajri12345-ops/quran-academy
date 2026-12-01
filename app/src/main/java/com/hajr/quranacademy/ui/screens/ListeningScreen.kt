package com.hajr.quranacademy.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Pause
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Repeat
import androidx.compose.material3.AssistChip
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.hajr.quranacademy.audio.QuranAudio
import com.hajr.quranacademy.data.AppContainer
import com.hajr.quranacademy.ui.components.QuranText
import com.hajr.quranacademy.ui.components.RoundedCard
import com.hajr.quranacademy.ui.theme.Emerald
import com.hajr.quranacademy.ui.theme.Gold
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ListeningScreen(container: AppContainer, navController: NavController) {
    val playback by container.player.state.collectAsState()
    val lastPosition by remember { container.progressStore.playbackPosition }.collectAsState(initial = 1 to 1)
    val savedReciter by remember { container.progressStore.reciter }.collectAsState(initial = "ar.alafasy")
    val savedSpeed by remember { container.progressStore.playbackSpeed }.collectAsState(initial = 100)
    val scope = rememberCoroutineScope()

    var surah by remember { mutableIntStateOf(lastPosition.first) }
    var fromAyah by remember { mutableIntStateOf(lastPosition.second) }
    var toAyah by remember { mutableIntStateOf(lastPosition.second) }
    var reciterId by remember { mutableStateOf(savedReciter) }

    val surahObj = container.quranRepository.surah(surah)
    val verse = container.quranRepository.ayahText(playback.surah, playback.ayah)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("الاستماع والتكرار") },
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
                .padding(horizontal = 20.dp)
        ) {
            Spacer(Modifier.height(12.dp))

            RoundedCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("القارئ", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        QuranAudio.reciters.take(3).forEach { reciter ->
                            AssistChip(
                                onClick = {
                                    reciterId = reciter.id
                                    container.player.setReciter(reciter.id)
                                    scope.launch { container.progressStore.saveReciter(reciter.id) }
                                },
                                label = { Text(reciter.name, style = MaterialTheme.typography.labelSmall) }
                            )
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        QuranAudio.reciters.drop(3).forEach { reciter ->
                            AssistChip(
                                onClick = {
                                    reciterId = reciter.id
                                    container.player.setReciter(reciter.id)
                                    scope.launch { container.progressStore.saveReciter(reciter.id) }
                                },
                                label = { Text(reciter.name, style = MaterialTheme.typography.labelSmall) }
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            RoundedCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("السورة والآيات", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(10.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("السورة: ${surahObj?.name ?: ""}", modifier = Modifier.weight(1f))
                        IconButton(onClick = { surah = if (surah > 1) surah - 1 else 114; fromAyah = 1; toAyah = 1 }) {
                            Text("−", style = MaterialTheme.typography.titleLarge)
                        }
                        IconButton(onClick = { surah = if (surah < 114) surah + 1 else 1; fromAyah = 1; toAyah = 1 }) {
                            Text("+", style = MaterialTheme.typography.titleLarge)
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("من الآية", modifier = Modifier.weight(1f))
                        IconButton(onClick = { if (fromAyah > 1) fromAyah--; if (toAyah < fromAyah) toAyah = fromAyah }) { Text("−") }
                        Text("$fromAyah", style = MaterialTheme.typography.titleMedium)
                        IconButton(onClick = { if (fromAyah < (surahObj?.ayahCount ?: 1)) fromAyah++ }) { Text("+") }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("إلى الآية", modifier = Modifier.weight(1f))
                        IconButton(onClick = { if (toAyah > fromAyah) toAyah-- }) { Text("−") }
                        Text("$toAyah", style = MaterialTheme.typography.titleMedium)
                        IconButton(onClick = { if (toAyah < (surahObj?.ayahCount ?: 1)) toAyah++ }) { Text("+") }
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            RoundedCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        "سورة ${surahObj?.name ?: ""} — الآية ${playback.ayah}",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(Modifier.height(10.dp))
                    QuranText(verse, fontSize = androidx.compose.ui.unit.TextUnit(24f, androidx.compose.ui.unit.TextUnitType.Sp))
                    Spacer(Modifier.height(14.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        FilledIconButton(
                            onClick = {
                                container.player.playAyah(surah, fromAyah, toAyah)
                                scope.launch { container.progressStore.savePlaybackPosition(surah, fromAyah) }
                            },
                            modifier = Modifier.size(60.dp)
                        ) {
                            Icon(Icons.Outlined.PlayArrow, contentDescription = "تشغيل المقطع")
                        }
                        Spacer(Modifier.size(14.dp))
                        FilledIconButton(
                            onClick = { container.player.toggle() },
                            modifier = Modifier.size(60.dp)
                        ) {
                            Icon(
                                if (playback.isPlaying) Icons.Outlined.Pause else Icons.Outlined.PlayArrow,
                                contentDescription = "تشغيل أو إيقاف"
                            )
                        }
                        Spacer(Modifier.size(14.dp))
                        IconButton(onClick = { container.player.setRepeat(!playback.repeatEnabled) }) {
                            Icon(
                                Icons.Outlined.Repeat,
                                contentDescription = "تكرار",
                                tint = if (playback.repeatEnabled) Gold else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    if (playback.error != null) {
                        Spacer(Modifier.height(8.dp))
                        Text(playback.error!!, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.error)
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            RoundedCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("سرعة التلاوة", style = MaterialTheme.typography.titleMedium)
                    Slider(
                        value = savedSpeed / 100f,
                        onValueChange = {
                            val pct = (it * 100).toInt()
                            container.player.setSpeed(pct / 100f)
                            scope.launch { container.progressStore.setPlaybackSpeed(pct) }
                        },
                        valueRange = 0.5f..1.5f,
                        steps = 3
                    )
                    Text(
                        "التكرار يعمل على المقطع المحدد من الآية $fromAyah إلى $toAyah",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(Modifier.height(12.dp))
            Text(
                "الصوت من شبكة إسلاميك نتوورك المجانية. يعمل التشغيل في الخلفية عبر خدمة الوسائط.",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(24.dp))
        }
    }
}
