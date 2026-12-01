package com.hajr.quranacademy.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Bookmark
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.PlayCircle
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.hajr.quranacademy.data.AppContainer
import com.hajr.quranacademy.ui.components.QuranText
import com.hajr.quranacademy.ui.navigation.Routes
import com.hajr.quranacademy.ui.theme.Emerald
import com.hajr.quranacademy.ui.theme.Gold
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReaderScreen(
    container: AppContainer,
    navController: NavController,
    surahNumber: Int,
    startAyah: Int
) {
    val surah = container.quranRepository.surah(surahNumber)
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    val memorized by remember { container.progressStore.memorized() }.collectAsState(initial = emptySet())
    val playback by container.player.state.collectAsState()

    LaunchedEffect(startAyah) {
        if (startAyah > 1) listState.scrollToItem((startAyah - 1).coerceAtLeast(0))
    }

    if (surah == null) {
        Text("السورة غير موجودة", modifier = Modifier.padding(24.dp))
        return
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("سورة ${surah.name}") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = "رجوع")
                    }
                },
                actions = {
                    IconButton(onClick = { navController.navigate(Routes.LISTENING) }) {
                        Icon(Icons.Outlined.PlayCircle, contentDescription = "استماع")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Emerald,
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White,
                    actionIconContentColor = Color.White
                )
            )
        }
    ) { padding ->
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 18.dp, vertical = 12.dp)
        ) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        "سورة ${surah.name}",
                        style = MaterialTheme.typography.titleLarge,
                        color = Emerald
                    )
                    Text(
                        "${surah.ayahCount} آية · ${if (surah.isMakki) "مكية" else "مدنية"}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(Modifier.height(12.dp))
            }

            items(surah.ayahs) { ayah ->
                val isMemorized = memorized.contains(surahNumber to ayah.number)
                val isPlaying = playback.surah == surahNumber && playback.ayah == ayah.number && playback.isPlaying
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(
                            if (isPlaying) Gold.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surface
                        )
                        .padding(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                ayah.number.toString(),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Row {
                            IconButton(onClick = {
                                container.player.playAyah(surahNumber, ayah.number)
                                scope.launch { container.progressStore.savePlaybackPosition(surahNumber, ayah.number) }
                            }) {
                                Icon(Icons.Outlined.PlayCircle, contentDescription = "تشغيل", tint = Emerald)
                            }
                            IconButton(onClick = {
                                scope.launch {
                                    container.progressStore.setMemorized(surahNumber, ayah.number, !isMemorized)
                                }
                            }) {
                                Icon(
                                    if (isMemorized) Icons.Outlined.Bookmark else Icons.Outlined.BookmarkBorder,
                                    contentDescription = "حفظ",
                                    tint = if (isMemorized) Gold else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    QuranText(ayah.text, textAlign = TextAlign.Right, fontSize = androidx.compose.ui.unit.TextUnit(25f, androidx.compose.ui.unit.TextUnitType.Sp))
                }
            }

            item { Spacer(Modifier.height(30.dp)) }
        }
    }
}
