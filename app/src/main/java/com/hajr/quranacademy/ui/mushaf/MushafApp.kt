package com.hajr.quranacademy.ui.mushaf

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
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
import androidx.compose.foundation.layout.safeDrawingPadding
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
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

private val AD_SLOT_HEIGHT = 50.dp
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

    Column(Modifier.fillMaxSize().background(SOFT).safeDrawingPadding()) {
        Box(Modifier.fillMaxWidth().height(AD_SLOT_HEIGHT))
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
    val recitation = remember { SurahRecitation(context, container.quranRepository.quran) }
    val reciteState by recitation.state.collectAsState()

    val recorder = remember { RecorderController(context) }
    var advanceTick by remember { mutableIntStateOf(0) }
    val follower = remember {
        VoiceFollower(
            context = context,
            onProgress = { count -> activeWord = count },
            onError = { status = it },
            onVerseComplete = { advanceTick += 1 }
        )
    }

    LaunchedEffect(advanceTick) {
        if (advanceTick == 0 || !recording) return@LaunchedEffect
        val next = ayahs.firstOrNull { it.number == activeVerse + 1 } ?: return@LaunchedEffect
        activeVerse = next.number
        activeWord = 0
        follower.follow(VerseWords(next.text).words)
        listState.animateScrollToItem((next.number - 1).coerceAtLeast(0))
    }
    fun startSession() {
        recitation.stop()
        val target = ayahs.firstOrNull() ?: return
        // Android lets only one client hold the microphone. The recogniser drives the
        // word highlight, so it owns the mic; the recorder is started only when the
        // device has no speech service (so the learner still gets a recording).
        recording = true
        seconds = 0
        activeVerse = target.number
        activeWord = 0
        if (follower.isAvailable) {
            follower.follow(VerseWords(target.text).words)
            status = "جاري الاستماع… اقرأ والكلمات تضيء"
        } else {
            val started = recorder.start()
            if (started.isFailure) {
                recording = false
                status = "تعذر بدء التسجيل"
                return
            }
            status = "جاري التسجيل (التتبع غير متاح على هذا الجهاز)"
        }
    }

    val micPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) startSession() else status = "لازم تسمح للميكروفون"
    }

    fun stopSession() {
        follower.stop()
        val saved = if (recorder.isRecording) recorder.stop() else null
        recording = false
        status = when {
            saved != null -> "تم حفظ تسجيلك (${seconds} ثانية)"
            seconds > 0 -> "انتهت الجلسة (${seconds} ثانية)"
            else -> "التسجيل قصير جداً"
        }
    }

    LaunchedEffect(recording) {
        while (recording) {
            delay(1000)
            seconds += 1
        }
    }

    LaunchedEffect(reciteState.ayah, reciteState.status) {
        if (reciteState.status == ReciteStatus.PLAYING && reciteState.ayah > 0) {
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

    Column(Modifier.fillMaxSize().background(PAGE).safeDrawingPadding()) {
        // Reserved for the AdMob banner (standard 320x50). Kept empty until ad units exist,
        // so adding ads later does not shift the layout.
        Box(Modifier.fillMaxWidth().height(AD_SLOT_HEIGHT))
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
                                recitation.setReciter(reciter.id)
                                if (recitation.isActive) recitation.play(surahNumber, ayahs.size, reciteState.ayah.coerceAtLeast(1))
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
            ActionButton(
                color = if (recording) Color(0xFFB84E4E) else EMERALD,
                pulsing = recording,
                onClick = {
                    if (recording) stopSession()
                    else if (hasMicrophone(context)) startSession()
                    else micPermission.launch(Manifest.permission.RECORD_AUDIO)
                }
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
            ActionButton(
                color = EMERALD,
                onClick = {
                    if (recitation.isActive) {
                        recitation.stop()
                        status = ""
                    } else {
                        if (recording) stopSession()
                        recitation.setReciter(reciterId)
                        recitation.play(surahNumber, ayahs.size, 1)
                        status = "تلاوة $reciterLabel"
                    }
                }
            ) {
                when (reciteState.status) {
                    ReciteStatus.LOADING -> CircularProgressIndicator(
                        color = Color.White, strokeWidth = 2.5.dp, modifier = Modifier.size(24.dp)
                    )
                    ReciteStatus.PLAYING -> Equaliser()
                    else -> Icon(Icons.Outlined.PlayArrow, contentDescription = "تشغيل التلاوة", tint = Color.White)
                }
            }
        }
    }

}


/** Three animated bars: the universal "audio is playing" indicator. */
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

/** Round action button with a real press animation and an optional pulse while active. */
@Composable
private fun ActionButton(
    color: Color,
    pulsing: Boolean = false,
    onClick: () -> Unit,
    content: @Composable () -> Unit
) {
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    val pressScale by animateFloatAsState(if (pressed) 0.88f else 1f, tween(110), label = "press")
    val pulse by rememberInfiniteTransition(label = "pulse").animateFloat(
        initialValue = 1f,
        targetValue = if (pulsing) 1.14f else 1f,
        animationSpec = infiniteRepeatable(tween(650), RepeatMode.Reverse),
        label = "pulseScale"
    )
    Box(
        modifier = Modifier
            .size(52.dp)
            .scale(pressScale * pulse)
            .background(color, RoundedCornerShape(26.dp))
            .clickable(interactionSource = source, indication = null, onClick = onClick),
        contentAlignment = Alignment.Center
    ) { content() }
}

private fun formatTime(total: Int): String {
    val m = total / 60
    val s = total % 60
    return "%02d:%02d".format(m, s)
}

@Composable
private fun VerseLine(verse: Ayah, activeWord: Int, isActiveVerse: Boolean) {
    // One continuous text run per verse keeps Arabic joining intact. Colour is chosen from
    // the RECITABLE-word index, so waqf marks never shift the highlight.
    val vw = remember(verse.number, verse.text) { VerseWords(verse.text) }
    val styled = buildAnnotatedString {
        var wordIndex = -1
        vw.tokens.forEachIndexed { i, token ->
            val color = if (!vw.isWord[i]) {
                if (isActiveVerse && wordIndex < activeWord) INK else FADED
            } else {
                wordIndex += 1
                when {
                    !isActiveVerse -> FADED
                    wordIndex == activeWord -> GOLD
                    wordIndex < activeWord -> INK
                    else -> FADED
                }
            }
            withStyle(SpanStyle(color = color)) { append(token) }
            if (i < vw.tokens.lastIndex) append(" ")
        }
        append("  ")
        withStyle(SpanStyle(color = EMERALD, fontSize = 20.sp)) {
            append("\u06DD" + arabicNumber(verse.number))
        }
    }
    Text(
        text = styled,
        fontFamily = QuranFont,
        fontSize = 26.sp,
        lineHeight = 46.sp,
        textAlign = TextAlign.Center,
        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp)
    )
}

/** Round action button with a real press animation and an optional pulse while active. */
@Composable
private fun ActionButton(
    color: Color,
    pulsing: Boolean = false,
    onClick: () -> Unit,
    content: @Composable () -> Unit
) {
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    val pressScale by animateFloatAsState(if (pressed) 0.88f else 1f, tween(110), label = "press")
    val pulse by rememberInfiniteTransition(label = "pulse").animateFloat(
        initialValue = 1f,
        targetValue = if (pulsing) 1.14f else 1f,
        animationSpec = infiniteRepeatable(tween(650), RepeatMode.Reverse),
        label = "pulseScale"
    )
    Box(
        modifier = Modifier
            .size(52.dp)
            .scale(pressScale * pulse)
            .background(color, RoundedCornerShape(26.dp))
            .clickable(interactionSource = source, indication = null, onClick = onClick),
        contentAlignment = Alignment.Center
    ) { content() }
}

private fun formatTime(total: Int): String {
    val m = total / 60
    val s = total % 60
    return "%02d:%02d".format(m, s)
}

@Composable
private fun VerseLine(verse: Ayah, activeWord: Int, isActiveVerse: Boolean) {
    // One continuous text run per verse: Arabic shaping, joining and diacritics stay intact,
    // lines wrap naturally and stay balanced. Words are coloured with span styles only.
    val words = verse.text.split(" ").filter { it.isNotBlank() }
    val styled = buildAnnotatedString {
        words.forEachIndexed { index, word ->
            val color = when {
                !isActiveVerse -> FADED
                index == activeWord -> GOLD
                index < activeWord -> INK
                else -> FADED
            }
            withStyle(SpanStyle(color = color)) { append(word) }
            if (index < words.lastIndex) append(" ")
        }
        append("  ")
        withStyle(SpanStyle(color = EMERALD, fontSize = 20.sp)) {
            append("\u06DD" + arabicNumber(verse.number))
        }
    }
    Text(
        text = styled,
        fontFamily = QuranFont,
        fontSize = 26.sp,
        lineHeight = 46.sp,
        textAlign = TextAlign.Center,
        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp)
    )
}
