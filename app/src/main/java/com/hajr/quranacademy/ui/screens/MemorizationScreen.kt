package com.hajr.quranacademy.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Bookmark
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.PlayCircle
import androidx.compose.material.icons.outlined.Repeat
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.hajr.quranacademy.data.AppContainer
import com.hajr.quranacademy.ui.components.QuranText
import com.hajr.quranacademy.ui.components.RoundedCard
import com.hajr.quranacademy.ui.theme.Emerald
import com.hajr.quranacademy.ui.theme.Gold
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MemorizationScreen(container: AppContainer, navController: NavController) {
    val memorized by remember { container.progressStore.memorized() }.collectAsState(initial = emptySet())
    val revision by remember { container.progressStore.revisionList() }.collectAsState(initial = emptySet())
    val scope = rememberCoroutineScope()
    var surahNumber by remember { mutableIntStateOf(1) }
    var fromAyah by remember { mutableIntStateOf(1) }
    var toAyah by remember { mutableIntStateOf(1) }

    val surah = container.quranRepository.surah(surahNumber)
    val verses = container.quranRepository.range(surahNumber, fromAyah, toAyah)
    val memorizedInSurah = memorized.count { it.first == surahNumber }
    val total = surah?.ayahCount ?: 1

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("حفظ القرآن") },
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
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                Spacer(Modifier.height(10.dp))
                RoundedCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("سورة ${surah?.name ?: ""}", modifier = Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
                            IconButton(onClick = { surahNumber = if (surahNumber > 1) surahNumber - 1 else 114; fromAyah = 1; toAyah = 1 }) { Text("−") }
                            IconButton(onClick = { surahNumber = if (surahNumber < 114) surahNumber + 1 else 1; fromAyah = 1; toAyah = 1 }) { Text("+") }
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("من", modifier = Modifier.weight(1f))
                            IconButton(onClick = { if (fromAyah > 1) fromAyah-- }) { Text("−") }
                            Text("$fromAyah")
                            IconButton(onClick = { if (fromAyah < total) fromAyah++ }) { Text("+") }
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("إلى", modifier = Modifier.weight(1f))
                            IconButton(onClick = { if (toAyah > fromAyah) toAyah-- }) { Text("−") }
                            Text("$toAyah")
                            IconButton(onClick = { if (toAyah < total) toAyah++ }) { Text("+") }
                        }
                        Spacer(Modifier.height(8.dp))
                        Text("المحفوظ في هذه السورة: $memorizedInSurah من $total", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(Modifier.height(6.dp))
                        LinearProgressIndicator(
                            progress = { memorizedInSurah.toFloat() / total },
                            modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(8.dp))
                        )
                        Spacer(Modifier.height(12.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Button(
                                onClick = {
                                    container.player.playAyah(surahNumber, fromAyah, toAyah)
                                    container.player.setRepeat(true)
                                    scope.launch { container.progressStore.savePlaybackPosition(surahNumber, fromAyah) }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = Emerald),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Outlined.PlayCircle, contentDescription = null)
                                Spacer(Modifier.height(0.dp))
                                Text("  تكرار المقطع")
                            }
                            Button(
                                onClick = {
                                    container.player.setRepeat(false)
                                    scope.launch {
                                        verses.forEach { container.progressStore.setMemorized(surahNumber, it.number, true) }
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = Gold),
                                modifier = Modifier.weight(1f)
                            ) { Text("حفظت المقطع") }
                        }
                    }
                }
                Spacer(Modifier.height(10.dp))
            }

            LazyColumn(contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 20.dp, vertical = 6.dp)) {
                items(verses) { ayah ->
                    val isMem = memorized.contains(surahNumber to ayah.number)
                    val needsRev = revision.contains(surahNumber to ayah.number)
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .background(if (isMem) Gold.copy(alpha = 0.10f) else MaterialTheme.colorScheme.surface)
                            .padding(14.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("آية ${ayah.number}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary, modifier = Modifier.weight(1f))
                            IconButton(onClick = { scope.launch { container.progressStore.setMemorized(surahNumber, ayah.number, !isMem) } }) {
                                Icon(
                                    if (isMem) Icons.Outlined.Bookmark else Icons.Outlined.BookmarkBorder,
                                    contentDescription = "حفظ",
                                    tint = if (isMem) Gold else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            IconButton(onClick = { scope.launch { container.progressStore.setRevision(surahNumber, ayah.number, !needsRev) } }) {
                                Icon(
                                    Icons.Outlined.Repeat,
                                    contentDescription = "مراجعة",
                                    tint = if (needsRev) Emerald else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        QuranText(ayah.text, fontSize = androidx.compose.ui.unit.TextUnit(23f, androidx.compose.ui.unit.TextUnitType.Sp))
                    }
                }
            }
        }
    }
}
