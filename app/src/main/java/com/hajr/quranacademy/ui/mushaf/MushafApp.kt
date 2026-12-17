package com.hajr.quranacademy.ui.mushaf

import android.Manifest
import android.content.Context
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Stop
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hajr.quranacademy.data.AppContainer
import com.hajr.quranacademy.data.model.Ayah
import com.hajr.quranacademy.ui.theme.QuranFont
import kotlinx.coroutines.delay

@Composable
fun MushafApp(container: AppContainer) {
    val context = LocalContext.current
    LaunchedEffect(Unit) { initAds(context) }
    val interstitial = rememberInterstitial()
    var openSurah by remember { mutableIntStateOf(0) }

    fun leaveSurah() {
        interstitial.showOrContinue(context as? android.app.Activity) { openSurah = 0 }
    }

    BackHandler(enabled = openSurah != 0) { leaveSurah() }

    if (openSurah == 0) {
        SurahPickerScreen(container) { openSurah = it }
    } else {
        MushafPageScreen(container, openSurah, onBack = { leaveSurah() })
    }
}

/* ------------------------------------------------------------------ favourites */

private fun loadFavourites(context: Context): Set<Int> =
    context.getSharedPreferences("mushaf", Context.MODE_PRIVATE)
        .getStringSet("favourites", emptySet())!!
        .mapNotNull { it.toIntOrNull() }
        .toSet()

private fun saveFavourites(context: Context, values: Set<Int>) {
    context.getSharedPreferences("mushaf", Context.MODE_PRIVATE)
        .edit().putStringSet("favourites", values.map { it.toString() }.toSet()).apply()
}

/* ------------------------------------------------------------------ surah list */

@Composable
private fun SurahPickerScreen(container: AppContainer, onOpen: (Int) -> Unit) {
    val context = LocalContext.current
    val surahs = remember { container.quranRepository.surahs }
    var query by remember { mutableStateOf("") }
    var favouritesOnly by remember { mutableStateOf(false) }
    var favourites by remember { mutableStateOf(loadFavourites(context)) }

    val shown = remember(query, surahs, favouritesOnly, favourites) {
        val q = query.trim()
        surahs.filter { surah ->
            (!favouritesOnly || surah.number in favourites) &&
                (q.isEmpty() || surah.name.contains(q) || surah.number.toString() == q)
        }
    }

    Column(Modifier.fillMaxSize().background(Brand.Paper).safeDrawingPadding()) {
        Column(Modifier.fillMaxWidth().background(Brand.GreenPale).padding(horizontal = 14.dp, vertical = 10.dp)) {
            BannerSlot(Modifier, height = 50)
            Spacer(Modifier.height(10.dp))
            // the search box stands alone, in its own rounded card
            Box(
                Modifier
                    .fillMaxWidth()
                    .background(Color.White, RoundedCornerShape(18.dp))
                    .border(2.dp, Brand.Green, RoundedCornerShape(18.dp))
                    .padding(horizontal = 12.dp, vertical = 2.dp)
            ) {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text("ابحث عن سورة", color = Brand.Muted) },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = Brand.GreenDeep) },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color.Transparent,
                        unfocusedBorderColor = Color.Transparent,
                        focusedContainerColor = Color.Transparent,
                        unfocusedContainerColor = Color.Transparent,
                        cursorColor = Brand.GreenDeep,
                        focusedTextColor = Brand.Ink,
                        unfocusedTextColor = Brand.Ink
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip("الكل", !favouritesOnly) { favouritesOnly = false }
                FilterChip("المفضلة", favouritesOnly) { favouritesOnly = true }
            }
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(shown, key = { it.number }) { surah ->
                val isFavourite = surah.number in favourites
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color.White, RoundedCornerShape(18.dp))
                        .border(1.dp, Brand.Green.copy(alpha = 0.55f), RoundedCornerShape(18.dp))
                        .clickable { onOpen(surah.number) }
                        .padding(horizontal = 14.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    NumberSeal(surah.number)
                    Spacer(Modifier.width(14.dp))
                    Column(Modifier.weight(1f)) {
                        Text(surah.name, fontFamily = QuranFont, fontSize = 26.sp, color = Brand.Ink)
                        Text(
                            text = "${arabicNumber(surah.ayahCount)} آيات · ${if (surah.isMakki) "مكية" else "مدنية"}",
                            color = Brand.Muted,
                            fontSize = 12.sp
                        )
                    }
                    IconButton(onClick = {
                        favourites = if (isFavourite) favourites - surah.number else favourites + surah.number
                        saveFavourites(context, favourites)
                    }) {
                        Icon(
                            imageVector = if (isFavourite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                            contentDescription = "مفضلة",
                            tint = if (isFavourite) Brand.GreenDeep else Brand.Muted
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FilterChip(label: String, selected: Boolean, onClick: () -> Unit) {
    Box(
        Modifier
            .background(if (selected) Brand.Green else Color.White, RoundedCornerShape(14.dp))
            .border(1.5.dp, if (selected) Brand.GreenDeep else Brand.Green.copy(alpha = 0.5f), RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 8.dp)
    ) {
        Text(
            text = label,
            color = if (selected) Brand.Ink else Brand.Muted,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

/* ------------------------------------------------------------------ reading page */

@Composable
private fun MushafPageScreen(container: AppContainer, surahNumber: Int, onBack: () -> Unit) {
    val context = LocalContext.current
    val surah = remember(surahNumber) { container.quranRepository.surah(surahNumber) }
    val ayahs = surah?.ayahs.orEmpty()
    val listState = rememberLazyListState()

    var reciterId by remember { mutableStateOf(RECITERS.first().id) }
    var menuOpen by remember { mutableStateOf(false) }
    var tracking by remember { mutableStateOf(false) }
    var recordingAudio by remember { mutableStateOf(false) }
    var playingOwn by remember { mutableStateOf(false) }
    var seconds by remember { mutableIntStateOf(0) }
    var status by remember { mutableStateOf("") }
    var readingVerse by remember { mutableIntStateOf(0) }
    var activeWord by remember { mutableIntStateOf(-1) }
    var completedVerse by remember { mutableIntStateOf(0) }
    var advanceTick by remember { mutableIntStateOf(0) }

    val recorder = remember { RecorderController(context) }
    val recitation = remember { SurahRecitation(context, container.quranRepository.quran) }
    val reciteState by recitation.state.collectAsState()

    val follower = remember {
        VoiceFollower(
            context = context,
            onProgress = { count -> activeWord = count },
            onError = { status = it },
            onVerseComplete = { advanceTick += 1 }
        )
    }

    fun startTracking() {
        recitation.stop()
        playingOwn = false
        val target = ayahs.firstOrNull() ?: return
        completedVerse = 0
        readingVerse = target.number
        activeWord = 0
        tracking = true
        seconds = 0
        if (follower.isAvailable) {
            follower.follow(VerseWords(target.text).words)
            status = "اقرأ والكلمات تضيء مع صوتك"
        } else {
            status = "التعرف على الصوت غير متاح على هذا الجهاز"
        }
    }

    fun stopTracking() {
        follower.stop()
        tracking = false
        if (readingVerse > 0) completedVerse = readingVerse - 1
        status = if (seconds > 0) "توقفت بعد $seconds ثانية" else ""
    }

    fun startRecording() {
        recitation.stop()
        follower.stop()
        tracking = false
        playingOwn = false
        val started = recorder.start()
        recordingAudio = started.isSuccess
        seconds = 0
        status = if (recordingAudio) "جاري التسجيل الصوتي…" else "تعذر بدء التسجيل"
    }

    fun stopRecording() {
        val saved = recorder.stop()
        recordingAudio = false
        status = if (saved != null) "تم حفظ تسجيلك ($seconds ثانية)" else "التسجيل قصير جداً"
    }

    val micPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) startTracking() else status = "لازم تسمح للميكروفون"
    }

    LaunchedEffect(tracking, recordingAudio) {
        while (tracking || recordingAudio) {
            delay(1000)
            seconds += 1
        }
    }

    LaunchedEffect(playingOwn) {
        if (playingOwn) {
            delay(4000)
            playingOwn = false
        }
    }

    LaunchedEffect(advanceTick) {
        if (advanceTick == 0 || !tracking) return@LaunchedEffect
        val next = ayahs.firstOrNull { it.number == readingVerse + 1 } ?: return@LaunchedEffect
        completedVerse = readingVerse
        readingVerse = next.number
        activeWord = 0
        follower.follow(VerseWords(next.text).words)
        listState.animateScrollToItem((next.number - 1).coerceAtLeast(0))
    }

    LaunchedEffect(reciteState.status) {
        if (reciteState.status == ReciteStatus.ERROR) {
            status = "تعذر تشغيل التلاوة، تحقق من اتصالك بالإنترنت"
        }
    }

    LaunchedEffect(reciteState.ayah, reciteState.status) {
        if (reciteState.status == ReciteStatus.PLAYING && reciteState.ayah > 0) {
            completedVerse = reciteState.ayah - 1
            readingVerse = reciteState.ayah
            listState.animateScrollToItem((reciteState.ayah - 1).coerceAtLeast(0))
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            follower.stop()
            recorder.release()
            recitation.release()
        }
    }

    val reciterLabel = RECITERS.firstOrNull { it.id == reciterId }?.label ?: ""

    val reciterWord: Int = run {
        if (reciteState.status != ReciteStatus.PLAYING) return@run -1
        val verse = ayahs.firstOrNull { it.number == reciteState.ayah } ?: return@run -1
        val count = VerseWords(verse.text).words.size
        if (count == 0) -1 else (reciteState.fraction * count).toInt().coerceIn(0, count - 1)
    }

    Column(Modifier.fillMaxSize().background(Brand.Paper).safeDrawingPadding()) {
        BannerSlot(Modifier, height = 50)
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 6.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { if (tracking) stopTracking(); if (recordingAudio) stopRecording(); onBack() }) {
                Icon(Icons.AutoMirrored.Outlined.ArrowForward, contentDescription = "رجوع", tint = Brand.Emerald)
            }
            Text(
                text = surah?.name ?: "",
                fontFamily = QuranFont,
                fontSize = 28.sp,
                color = Brand.Gold,
                textAlign = TextAlign.Center,
                modifier = Modifier.weight(1f)
            )
            Spacer(Modifier.width(48.dp))
        }

        LazyColumn(
            state = listState,
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 8.dp)
        ) {
            items(ayahs, key = { it.number }) { verse ->
                VerseLine(
                    verse = verse,
                    activeWord = when {
                        readingVerse == verse.number && tracking -> activeWord
                        readingVerse == verse.number && reciteState.status == ReciteStatus.PLAYING -> reciterWord
                        else -> -1
                    },
                    isCurrent = readingVerse == verse.number,
                    isRead = verse.number <= completedVerse
                )
                Spacer(Modifier.height(12.dp))
            }
        }

        // ---- player: one rounded rectangle, separated from the phone edge
        Column(
            modifier = Modifier
                .padding(horizontal = 12.dp, vertical = 8.dp)
                .fillMaxWidth()
                .background(Color.White, RoundedCornerShape(24.dp))
                .border(2.dp, Brand.Green, RoundedCornerShape(24.dp))
                .padding(horizontal = 14.dp, vertical = 12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box {
                    Row(
                        modifier = Modifier
                            .background(Brand.GreenPale, RoundedCornerShape(12.dp))
                            .border(1.dp, Brand.GreenDeep.copy(alpha = 0.6f), RoundedCornerShape(12.dp))
                            .clickable { menuOpen = true }
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(reciterLabel, color = Brand.Ink, fontSize = 12.sp)
                        Text(" ▾", color = Brand.GreenDeep, fontSize = 12.sp)
                    }
                    DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                        RECITERS.forEach { reciter ->
                            DropdownMenuItem(
                                text = { Text(reciter.label) },
                                onClick = {
                                    reciterId = reciter.id
                                    recitation.setReciter(reciter.id)
                                    if (recitation.isActive) {
                                        recitation.play(surahNumber, ayahs.size, reciteState.ayah.coerceAtLeast(1))
                                    }
                                    menuOpen = false
                                }
                            )
                        }
                    }
                }
                Spacer(Modifier.weight(1f))
                Text(
                    text = when {
                        tracking || recordingAudio -> formatTime(seconds)
                        reciteState.status == ReciteStatus.PLAYING -> "تلاوة"
                        playingOwn -> "تسجيلي"
                        else -> "جاهز"
                    },
                    color = Brand.Muted,
                    fontSize = 12.sp
                )
            }
            Spacer(Modifier.height(8.dp))
            Waveform(
                active = tracking || recordingAudio || playingOwn || reciteState.status != ReciteStatus.IDLE,
                color = when {
                    tracking -> Brand.Gold
                    playingOwn -> Brand.Ink
                    recordingAudio -> Brand.Gold
                    else -> Brand.GreenDeep
                }
            )
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // microphone: tap follows your voice, long press records audio only
                PlayerButton(
                    color = Brand.Green,
                    pulsing = tracking,
                    icon = if (tracking || recordingAudio) Icons.Outlined.Stop else Icons.Outlined.Mic,
                    tint = Brand.Ink,
                    onLongClick = {
                        if (!tracking && !recordingAudio) {
                            if (hasMicrophone(context)) startRecording()
                            else micPermission.launch(Manifest.permission.RECORD_AUDIO)
                        }
                    }
                ) {
                    when {
                        tracking -> stopTracking()
                        recordingAudio -> stopRecording()
                        hasMicrophone(context) -> startTracking()
                        else -> micPermission.launch(Manifest.permission.RECORD_AUDIO)
                    }
                }
                PlayerButton(
                    color = Color.White,
                    border = Brand.Gold,
                    pulsing = playingOwn,
                    icon = Icons.Outlined.PlayArrow,
                    tint = Brand.Gold
                ) {
                    recitation.stop()
                    val played = recorder.playLast { playingOwn = false }
                    playingOwn = played
                    status = if (played) "تسجيلي" else "ما كاينش تسجيل — اضغط مطولاً على الميكروفون"
                }
                PlayerButton(
                    color = Brand.GreenDeep,
                    pulsing = reciteState.status == ReciteStatus.PLAYING,
                    icon = Icons.Outlined.PlayArrow,
                    tint = Color.White,
                    loading = reciteState.status == ReciteStatus.LOADING
                ) {
                    if (recitation.isActive) {
                        recitation.stop()
                        status = ""
                    } else {
                        if (tracking) stopTracking()
                        if (recordingAudio) stopRecording()
                        playingOwn = false
                        recitation.setReciter(reciterId)
                        recitation.play(surahNumber, ayahs.size, 1)
                        status = "تلاوة $reciterLabel"
                    }
                }
            }
            if (status.isNotBlank()) {
                Spacer(Modifier.height(6.dp))
                Text(status, color = Brand.Muted, fontSize = 11.sp)
            }
        }
    }

    // long press on the microphone records audio only
    LaunchedEffect(Unit) { /* handled inside PlayerButton via combinedClickable */ }
}

private fun formatTime(total: Int): String = "%02d:%02d".format(total / 60, total % 60)

@Composable
private fun PlayerButton(
    color: Color,
    border: Color? = null,
    pulsing: Boolean = false,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    tint: Color,
    loading: Boolean = false,
    onLongClick: (() -> Unit)? = null,
    onClick: () -> Unit
) {
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    val scale by animateFloatAsState(if (pressed) 0.86f else 1f, tween(110), label = "press")
    val ring by animateFloatAsState(if (pulsing) 1f else 0f, tween(260), label = "ring")
    Box(
        modifier = Modifier
            .scale(scale)
            .size(50.dp)
            .background(color, CircleShape)
            .border(if (border != null) 2.dp else 0.dp, border ?: Color.Transparent, CircleShape)
            .pointerInput(onClick, onLongClick) {
                detectTapGestures(
                    onTap = { onClick() },
                    onLongPress = { onLongClick?.invoke() }
                )
            },
        contentAlignment = Alignment.Center
    ) {
        if (loading) {
            CircularProgressIndicator(color = tint, strokeWidth = 2.5.dp, modifier = Modifier.size(22.dp))
        } else {
            Icon(icon, contentDescription = null, tint = tint)
        }
    }
}

/** One continuous text run per verse: Arabic joining stays intact and colour is per word. */
@Composable
private fun VerseLine(verse: Ayah, activeWord: Int, isCurrent: Boolean, isRead: Boolean) {
    val vw = remember(verse.number, verse.text) { VerseWords(verse.text) }
    val styled = buildAnnotatedString {
        var wordIndex = -1
        vw.tokens.forEachIndexed { i, token ->
            val color = when {
                !vw.isWord[i] -> if (isRead) Brand.Ink else Brand.Half
                else -> {
                    wordIndex += 1
                    when {
                        isRead -> Brand.Ink
                        !isCurrent -> Brand.Half
                        wordIndex == activeWord -> Brand.Gold
                        wordIndex < activeWord -> Brand.Ink
                        else -> Brand.Half
                    }
                }
            }
            withStyle(SpanStyle(color = color)) { append(token) }
            if (i < vw.tokens.lastIndex) append(" ")
        }
        append("  ")
        withStyle(SpanStyle(color = Brand.GreenDeep, fontSize = 24.sp)) {
            append("\u06DD" + arabicNumber(verse.number))
        }
    }
    Text(
        text = styled,
        fontFamily = QuranFont,
        fontSize = 34.sp,
        lineHeight = 68.sp,
        textAlign = TextAlign.Center,
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)
    )
}
