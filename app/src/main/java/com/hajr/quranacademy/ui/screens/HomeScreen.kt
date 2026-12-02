package com.hajr.quranacademy.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.hajr.quranacademy.data.AppContainer
import com.hajr.quranacademy.data.model.LessonProgress
import com.hajr.quranacademy.data.model.LessonTrack
import com.hajr.quranacademy.data.model.UserProfile
import com.hajr.quranacademy.ui.components.RoundedCard
import com.hajr.quranacademy.ui.components.SectionTitle
import com.hajr.quranacademy.ui.navigation.Routes
import com.hajr.quranacademy.ui.navigation.Tab
import com.hajr.quranacademy.ui.theme.Palette
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

private data class TrackCard(
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val route: String
)

@Composable
fun HomeScreen(container: AppContainer, navController: NavController) {
    val profile by remember { container.progressStore.profile }.collectAsState(initial = UserProfile())
    val memorized by remember { container.progressStore.memorized() }.collectAsState(initial = emptySet())
    val reading by remember { container.progressStore.lessonProgress("reading") }.collectAsState(initial = emptyMap<String, LessonProgress>())
    val tajweed by remember { container.progressStore.lessonProgress("tajweed") }.collectAsState(initial = emptyMap<String, LessonProgress>())

    val readingLessons = remember { container.lessonRepository.lessons(LessonTrack.READING) }
    val tajweedLessons = remember { container.lessonRepository.lessons(LessonTrack.TAJWEED) }
    val allProgress = reading.values + tajweed.values
    val completedIds = allProgress.filter { it.completed }.map { it.lessonId }.toSet()
    val today = LocalDate.now()

    val todayDone = allProgress.count { p ->
        p.completedAt > 0 && Instant.ofEpochMilli(p.completedAt).atZone(ZoneId.systemDefault()).toLocalDate() == today
    }
    val last = allProgress.filter { it.completedAt > 0 }.maxByOrNull { it.completedAt }
    val continueLesson = readingLessons.firstOrNull { it.id == last?.lessonId }
        ?: tajweedLessons.firstOrNull { it.id == last?.lessonId }
        ?: readingLessons.firstOrNull()
    val continueTrack = if (tajweedLessons.any { it.id == continueLesson?.id }) LessonTrack.TAJWEED else LessonTrack.READING

    val week = (6 downTo 0).map { back ->
        val day = today.minusDays(back.toLong())
        val count = allProgress.count { p ->
            p.completedAt > 0 && Instant.ofEpochMilli(p.completedAt).atZone(ZoneId.systemDefault()).toLocalDate() == day
        }
        day to count
    }
    val memorizedSurahs = memorized.map { it.first }.toSet().size

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        HeroHeader(
            name = profile.name,
            streak = profile.streak,
            memorizedVerses = memorized.size,
            goal = profile.dailyGoalAyahs,
            doneToday = todayDone
        )

        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {

            DailyGoalCard(
                goal = profile.dailyGoalAyahs,
                doneToday = todayDone,
                streak = profile.streak,
                onContinue = {
                    continueLesson?.let { navController.navigate(Routes.lesson(continueTrack.name.lowercase(), it.id)) }
                }
            )

            Spacer(Modifier.height(18.dp))
            SectionTitle("تابع التعلم", action = "الأكاديمية") { navController.navigate(Tab.Academy.route) }
            Spacer(Modifier.height(8.dp))
            RoundedCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = if (continueTrack == LessonTrack.TAJWEED) "أكاديمية التجويد" else "تعليم القراءة",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = continueLesson?.title ?: "ابدأ أول درس",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = continueLesson?.summary ?: "اختر درساً من الأكاديمية لتبدأ رحلتك",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2
                    )
                    Spacer(Modifier.height(12.dp))
                    Button(
                        onClick = {
                            continueLesson?.let { navController.navigate(Routes.lesson(continueTrack.name.lowercase(), it.id)) }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Outlined.PlayArrow, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("متابعة الدرس")
                    }
                }
            }

            Spacer(Modifier.height(18.dp))
            SectionTitle("المسارات التعليمية")
            Spacer(Modifier.height(8.dp))
            val tracks = listOf(
                TrackCard("تعليم القراءة", "من الحروف إلى الآيات", Icons.Outlined.MenuBook, Tab.Academy.route),
                TrackCard("أكاديمية التجويد", "أحكام التلاوة", Icons.Outlined.GraphicEq, Tab.Academy.route),
                TrackCard("حفظ القرآن", "خطة حفظ ومراجعة", Icons.Outlined.BookmarkAdd, Routes.MEMORIZATION),
                TrackCard("فهم القرآن", "المفردات والمعاني", Icons.Outlined.ManageSearch, Routes.UNDERSTANDING),
                TrackCard("الاستماع والتلقين", "تلاوات معتمدة", Icons.Outlined.Headphones, Routes.LISTENING),
                TrackCard("مختبر الكتابة", "تدريب الكتابة", Icons.Outlined.Draw, Routes.LAB),
                TrackCard("الإملاء القرآني", "اكتب ما تسمع", Icons.Outlined.HeadsetMic, Routes.DICTATION),
                TrackCard("اختبارات القرآن", "قيّم مستواك", Icons.Outlined.FactCheck, Routes.quiz("reading"))
            )
            tracks.chunked(2).forEach { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    row.forEach { track ->
                        TrackTile(track, Modifier.weight(1f)) { navController.navigate(track.route) }
                    }
                    if (row.size == 1) Spacer(Modifier.weight(1f))
                }
                Spacer(Modifier.height(12.dp))
            }

            Spacer(Modifier.height(6.dp))
            SectionTitle("ملخص الحفظ")
            Spacer(Modifier.height(8.dp))
            RoundedCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    MiniStat(memorized.size.toString(), "آية محفوظة")
                    MiniStat(memorizedSurahs.toString(), "سورة")
                    MiniStat(completedIds.size.toString(), "درس مكتمل")
                }
            }

            Spacer(Modifier.height(18.dp))
            SectionTitle("الأنشطة المقترحة")
            Spacer(Modifier.height(8.dp))
            RoundedCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    val suggestion = when {
                        completedIds.isEmpty() -> "ابدأ بدرس الحروف الهجائية، فهو أساس كل ما بعده."
                        memorized.isEmpty() -> "أتممت دروساً، ابدأ بحفظ سورة قصيرة مثل الفاتحة."
                        memorizedSurahs >= 3 -> "راجع ما حفظت قبل الانتقال إلى سورة جديدة."
                        else -> "واصل من حيث توقفت، وخصص عشر دقائق للمراجعة اليوم."
                    }
                    Text(suggestion, style = MaterialTheme.typography.bodyMedium)
                    Spacer(Modifier.height(12.dp))
                    OutlinedButton(
                        onClick = {
                            if (completedIds.isEmpty()) navController.navigate(Tab.Academy.route)
                            else navController.navigate(Routes.MEMORIZATION)
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("ابدأ النشاط") }
                }
            }

            Spacer(Modifier.height(18.dp))
            SectionTitle("تقدمك هذا الأسبوع")
            Spacer(Modifier.height(8.dp))
            RoundedCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    WeekBars(week)
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = if (week.sumOf { it.second } == 0) "ما سجلت دروساً هذا الأسبوع بعد." else "دروس مكتملة: ${week.sumOf { it.second }}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun HeroHeader(name: String, streak: Int, memorizedVerses: Int, goal: Int, doneToday: Int) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(196.dp)
            .background(Brush.verticalGradient(listOf(Palette.Primary, Palette.Secondary)))
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val stroke = Color(0x22FFFFFF)
            val w = size.width
            val h = size.height
            for (i in 0..3) {
                val inset = i * 26f + 10f
                drawArc(
                    color = stroke,
                    startAngle = 180f,
                    sweepAngle = 180f,
                    useCenter = false,
                    topLeft = Offset(inset, h * 0.22f + inset),
                    size = Size(w - inset * 2, h * 1.1f),
                    style = androidx.compose.ui.graphics.drawscope.Stroke(width = 2f)
                )
            }
            for (i in 0..6) {
                drawLine(
                    color = Color(0x14FFFFFF),
                    start = Offset(w * i / 6f, 0f),
                    end = Offset(w * i / 6f, h),
                    strokeWidth = 1f
                )
            }
        }
        Column(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .padding(20.dp)
        ) {
            Text(
                text = if (name.isBlank()) "مرحباً بك في أكاديمية القرآن" else "مرحباً بك، $name",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = "رحلتك في تعلم كتاب الله تبدأ هنا",
                style = MaterialTheme.typography.bodyMedium,
                color = Color(0xDDE9F1EE)
            )
            Spacer(Modifier.height(14.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                HeroChip(Icons.Outlined.LocalFireDepartment, "$streak يوم")
                HeroChip(Icons.Outlined.BookmarkBorder, "$memorizedVerses آية")
                HeroChip(Icons.Outlined.Flag, "$doneToday/$goal اليوم")
            }
        }
    }
}

@Composable
private fun HeroChip(icon: ImageVector, label: String) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(Color(0x2EFFFFFF))
            .padding(horizontal = 10.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
        Spacer(Modifier.width(5.dp))
        Text(label, color = Color.White, fontSize = 12.sp)
    }
}

@Composable
private fun DailyGoalCard(goal: Int, doneToday: Int, streak: Int, onContinue: () -> Unit) {
    val ratio = if (goal <= 0) 0f else (doneToday.toFloat() / goal).coerceIn(0f, 1f)
    RoundedCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("هدف اليوم", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text("$doneToday من $goal", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
            }
            Spacer(Modifier.height(10.dp))
            LinearProgressIndicator(
                progress = { ratio },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(8.dp))
            )
            Spacer(Modifier.height(10.dp))
            Text(
                text = if (ratio >= 1f) "أتممت هدف اليوم، بارك الله فيك." else "باقي ${(goal - doneToday).coerceAtLeast(0)} لإتمام هدف اليوم. سلسلتك: $streak يوم.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(12.dp))
            Button(onClick = onContinue, modifier = Modifier.fillMaxWidth()) { Text("متابعة التعلم") }
        }
    }
}

@Composable
private fun TrackTile(track: TrackCard, modifier: Modifier = Modifier, onClick: () -> Unit) {
    RoundedCard(modifier = modifier, onClick = onClick) {
        Column(modifier = Modifier.padding(14.dp)) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant),
                contentAlignment = Alignment.Center
            ) {
                Icon(track.icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
            }
            Spacer(Modifier.height(10.dp))
            Text(track.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(2.dp))
            Text(
                track.subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun MiniStat(value: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun WeekBars(week: List<Pair<LocalDate, Int>>) {
    val max = (week.maxOfOrNull { it.second } ?: 0).coerceAtLeast(1)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(96.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Bottom
    ) {
        week.forEach { (day, count) ->
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Bottom) {
                Box(
                    modifier = Modifier
                        .width(22.dp)
                        .height((12 + (count.toFloat() / max) * 58).dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(if (count > 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant)
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = when (day.dayOfWeek.value) {
                        1 -> "ن"
                        2 -> "ث"
                        3 -> "ر"
                        4 -> "خ"
                        5 -> "ج"
                        6 -> "س"
                        else -> "ح"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}
