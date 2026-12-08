package com.hajr.quranacademy.ui.mushaf

import android.Manifest
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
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
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.GraphicEq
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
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

private val AD_SLOT_HEIGHT = 50.dp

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

/* ------------------------------------------------------------------ surah list */

@Composable
private fun SurahPickerScreen(container: AppContainer, onOpen: (Int) -> Unit) {
    val surahs = remember { container.quranRepository.surahs }
    var query by remember { mutableStateOf("") }
    val shown = remember(query, surahs) {
        val q = query.trim()
        if (q.isEmpty()) surahs
        else surahs.filter { it.name.contains(q) || it.number.toString() == q }
    }

    Column(Modifier.fillMaxSize().background(Brand.Cream).safeDrawingPadding()) {
        // mint band with a faint star lattice and the gold search field
        Box(Modifier.fillMaxWidth().background(Brand.Mint)) {
            StarPattern(modifier = Modifier.matchParentSize(), color = Color.White.copy(alpha = 0.6f))
            Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp)) {
                BannerSlot(Modifier, height = 50)
                Spacer(Modifier.height(8.dp))
                MushafTitle(Modifier.align(Alignment.CenterHorizontally))
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text("ابحث عن سورة", color = Brand.Muted) },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = Brand.Gold) },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Brand.Gold,
                        unfocusedBorderColor = Brand.Gold.copy(alpha = 0.55f),
                        focusedContainerColor = Color.White.copy(alpha = 0.75f),
                        unfocusedContainerColor = Color.White.copy(alpha = 0.6f),
                        cursorColor = Brand.Gold,
                        focusedTextColor = Brand.Ink,
                        unfocusedTextColor = Brand.Ink
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
        OrnamentDivider()

        Box(Modifier.fillMaxWidth().weight(1f).background(Brand.Cream)) {
            StarPattern(modifier = Modifier.matchParentSize(), color = Color.White.copy(alpha = 0.5f), cell = 58.dp, radius = 8.dp)
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(shown, key = { it.number }) { surah ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Brand.Paper, RoundedCornerShape(18.dp))
                            .border(1.dp, Brand.GoldSoft, RoundedCornerShape(18.dp))
                            .clickable { onOpen(surah.number) }
                            .padding(horizontal = 14.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        NumberSeal(surah.number)
                        Spacer(Modifier.width(14.dp))
                        Column(Modifier.weight(1f)) {
                            Text(
                                text = surah.name,
                                fontFamily = QuranFont,
                                fontSize = 24.sp,
                                color = Brand.Ink
                            )
                            Text(
                                text = "${surah.ayahCount} آيات · ${if (surah.isMakki) "مكية" else "مدنية"}",
                                color = Brand.Muted,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            }
        }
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

    LaunchedEffect(advanceTick) {
        if (advanceTick == 0 || !tracking) return@LaunchedEffect
        val next = ayahs.firstOrNull { it.number == readingVerse + 1 } ?: return@LaunchedEffect
        completedVerse = readingVerse
        readingVerse = next.number
        activeWord = 0
        follower.follow(VerseWords(next.text).words)
        listState.animateScrollToItem((next.number - 1).coerceAtLeast(0))
    }

    // The reciter drives the page: the verse scrolls into view and its words light up
    // in step with the audio position, exactly like the learner's own recitation.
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

    // word the reciter is on right now
    val reciterWord: Int = run {
        if (reciteState.status != ReciteStatus.PLAYING) return@run -1
        val verse = ayahs.firstOrNull { it.number == reciteState.ayah } ?: return@run -1
        val count = VerseWords(verse.text).words.size
        if (count == 0) -1 else (reciteState.fraction * count).toInt().coerceIn(0, count - 1)
    }

    Column(Modifier.fillMaxSize().background(Brand.Paper).safeDrawingPadding()) {
        BannerSlot(Modifier, height = 50)
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { if (tracking) stopTracking(); if (recordingAudio) stopRecording(); onBack() }) {
                Icon(Icons.AutoMirrored.Outlined.ArrowForward, contentDescription = "رجوع", tint = Brand.Emerald)
            }
            Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = surah?.name ?: "",
                    fontFamily = QuranFont,
                    fontSize = 22.sp,
                    color = Brand.Gold
                )
            }
            Box {
                Row(
                    modifier = Modifier
                        .background(Brand.Mint, RoundedCornerShape(12.dp))
                        .border(1.dp, Brand.Gold.copy(alpha = 0.6f), RoundedCornerShape(12.dp))
                        .clickable { menuOpen = true }
                        .padding(horizontal = 10.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(reciterLabel, color = Brand.Emerald, fontSize = 12.sp)
                    Text(" ▾", color = Brand.Gold, fontSize = 12.sp)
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
        }
        OrnamentDivider(color = Brand.Gold.copy(alpha = 0.5f))

        LazyColumn(
            state = listState,
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 10.dp)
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
                Spacer(Modifier.height(10.dp))
            }
        }

        if (status.isNotBlank()) {
            Text(
                text = status,
                color = Brand.Muted,
                fontSize = 12.sp,
                modifier = Modifier.padding(horizontal = 18.dp, vertical = 2.dp)
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // microphone: tap follows your voice, long press records audio only
            GoldRing(pulsing = tracking) {
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .background(if (tracking) Brand.Emerald else Color.White, CircleShape)
                        .pointerInput(tracking, recordingAudio) {
                            detectTapGestures(
                                onTap = {
                                    when {
                                        tracking -> stopTracking()
                                        recordingAudio -> stopRecording()
                                        hasMicrophone(context) -> startTracking()
                                        else -> micPermission.launch(Manifest.permission.RECORD_AUDIO)
                                    }
                                },
                                onLongPress = {
                                    if (!tracking && !recordingAudio) {
                                        if (hasMicrophone(context)) startRecording()
                                        else micPermission.launch(Manifest.permission.RECORD_AUDIO)
                                    }
                                }
                            )
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (tracking || recordingAudio) Icons.Outlined.Stop else Icons.Outlined.Mic,
                        contentDescription = "تسجيل",
                        tint = if (tracking) Color.White else Brand.Emerald
                    )
                }
            }
            Column(Modifier.weight(1f)) {
                Text(
                    text = if (tracking || recordingAudio) formatTime(seconds) else "اضغط للقراءة",
                    color = Brand.Ink,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = if (tracking) "التلوين يتبع صوتك" else "ضغطة مطولة: تسجيل صوتي",
                    color = Brand.Muted,
                    fontSize = 11.sp
                )
            }
            // play your own recording
            GoldRing {
                IconButton(
                    onClick = {
                        recitation.stop()
                        val played = recorder.playLast()
                        status = if (played) "تسجيلي" else "ما كاينش تسجيل — اضغط مطولاً على الميكروفون"
                    },
                    modifier = Modifier.size(52.dp).background(Color.White, CircleShape)
                ) {
                    Icon(Icons.Outlined.PlayArrow, contentDescription = "تسجيلي", tint = Brand.Gold)
                }
            }
            // reciter: spinner while buffering, animated bars while reciting
            GoldRing {
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .background(Brand.Emerald, CircleShape)
                        .clickable {
                            if (recitation.isActive) {
                                recitation.stop()
                                status = ""
                            } else {
                                if (tracking) stopTracking()
                                if (recordingAudio) stopRecording()
                                recitation.setReciter(reciterId)
                                recitation.play(surahNumber, ayahs.size, 1)
                                status = "تلاوة $reciterLabel"
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    when (reciteState.status) {
                        ReciteStatus.LOADING -> CircularProgressIndicator(
                            color = Color.White, strokeWidth = 2.5.dp, modifier = Modifier.size(22.dp)
                        )
                        ReciteStatus.PLAYING -> Equaliser()
                        else -> Icon(Icons.Outlined.PlayArrow, contentDescription = "تشغيل التلاوة", tint = Color.White)
                    }
                }
            }
        }
    }
}

private fun formatTime(total: Int): String = "%02d:%02d".format(total / 60, total % 60)

/* ------------------------------------------------------------------ pieces */

@Composable
private fun GoldRing(pulsing: Boolean = false, content: @Composable () -> Unit) {
    val pulse by rememberInfiniteTransition(label = "ring").animateFloat(
        initialValue = 1f,
        targetValue = if (pulsing) 1.12f else 1f,
        animationSpec = infiniteRepeatable(tween(700), RepeatMode.Reverse),
        label = "ringPulse"
    )
    Box(
        modifier = Modifier
            .scale(pulse)
            .size(60.dp)
            .border(2.dp, Brand.Gold, CircleShape)
            .padding(4.dp),
        contentAlignment = Alignment.Center
    ) { content() }
}

@Composable
private fun Equaliser() {
    val t = rememberInfiniteTransition(label = "eq")
    val bars = listOf(380, 520, 440).mapIndexed { i, ms ->
        t.animateFloat(
            initialValue = 0.35f, targetValue = 1f,
            animationSpec = infiniteRepeatable(tween(ms), RepeatMode.Reverse),
            label = "bar$i"
        )
    }
    Row(
        modifier = Modifier.size(24.dp),
        horizontalArrangement = Arrangement.spacedBy(3.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically
    ) {
        bars.forEach { h ->
            Box(Modifier.width(4.dp).height((22 * h.value).dp).background(Color.White, RoundedCornerShape(2.dp)))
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
                !vw.isWord[i] -> if (isRead) Brand.Ink else Brand.Faded
                else -> {
                    wordIndex += 1
                    when {
                        isRead -> Brand.Ink
                        !isCurrent -> Brand.Faded
                        wordIndex == activeWord -> Brand.Gold
                        wordIndex < activeWord -> Brand.Ink
                        else -> Brand.Faded
                    }
                }
            }
            withStyle(SpanStyle(color = color)) { append(token) }
            if (i < vw.tokens.lastIndex) append(" ")
        }
        append("  ")
        withStyle(SpanStyle(color = Brand.Gold, fontSize = 22.sp)) {
            append("\u06DD" + verse.number)
        }
    }
    Text(
        text = styled,
        fontFamily = QuranFont,
        fontSize = 30.sp,
        lineHeight = 60.sp,
        textAlign = TextAlign.Center,
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)
    )
}
