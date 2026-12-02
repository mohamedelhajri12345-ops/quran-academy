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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.Headphones
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.hajr.quranacademy.data.AppContainer
import com.hajr.quranacademy.data.model.LessonTrack
import com.hajr.quranacademy.data.model.UserProfile
import com.hajr.quranacademy.ui.components.IconBadge
import com.hajr.quranacademy.ui.components.ProgressRow
import com.hajr.quranacademy.ui.components.QuranText
import com.hajr.quranacademy.ui.components.RoundedCard
import com.hajr.quranacademy.ui.components.SectionTitle
import com.hajr.quranacademy.ui.components.StatPill
import com.hajr.quranacademy.ui.navigation.Routes
import com.hajr.quranacademy.ui.navigation.Tab
import com.hajr.quranacademy.ui.theme.Emerald
import com.hajr.quranacademy.ui.theme.Gold
import java.time.LocalTime

@Composable
fun HomeScreen(container: AppContainer, navController: NavController) {
    val profile by remember { container.progressStore.profile }.collectAsState(initial = UserProfile())
    val memorized by remember { container.progressStore.memorized() }.collectAsState(initial = emptySet())
    val readingProgress by remember {
        container.progressStore.lessonProgress("reading")
    }.collectAsState(initial = emptyMap())
    val tajweedProgress by remember {
        container.progressStore.lessonProgress("tajweed")
    }.collectAsState(initial = emptyMap())

    val quran = container.quranRepository.quran
    val readingLessons = container.lessonRepository.readingLessons
    val tajweedLessons = container.lessonRepository.tajweedLessons

    val completedReading = readingProgress.values.count { it.completed }
    val completedTajweed = tajweedProgress.values.count { it.completed }
    val totalLessons = readingLessons.size + tajweedLessons.size
    val totalDone = completedReading + completedTajweed
    val overall = if (totalLessons == 0) 0f else totalDone.toFloat() / totalLessons

    val nextLesson = container.lessonRepository.nextLesson(
        LessonTrack.READING, readingProgress.filterValues { it.completed }.keys
    ) ?: container.lessonRepository.nextLesson(
        LessonTrack.TAJWEED, tajweedProgress.filterValues { it.completed }.keys
    )

    val hour = LocalTime.now().hour
    val greeting = if (hour < 12) "صباح الخير" else "مساء الخير"
    // Safe lookup: an empty or partial data set must never crash the home screen.
    val dailyAyah = quran.surahs.getOrNull(1)?.ayahs?.getOrNull(254)
        ?: quran.surahs.firstOrNull()?.ayahs?.firstOrNull()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(bottom = 24.dp)
    ) {
        // Header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp))
                .background(Emerald)
                .padding(horizontal = 20.dp, vertical = 24.dp)
        ) {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            "$greeting${if (profile.name.isNotBlank()) "، ${profile.name}" else ""}",
                            style = MaterialTheme.typography.headlineSmall,
                            color = androidx.compose.ui.graphics.Color.White
                        )
                        Text(
                            "هدف اليوم: ${profile.dailyGoalAyahs} آيات",
                            style = MaterialTheme.typography.bodyMedium,
                            color = androidx.compose.ui.graphics.Color.White.copy(alpha = 0.85f)
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(androidx.compose.ui.graphics.Color.White.copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Outlined.LocalFireDepartment, null, tint = Gold)
                    }
                }
                Spacer(Modifier.height(18.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    StatPill("الدروس", "$totalDone", Modifier.weight(1f))
                    StatPill("المحفوظ", "${memorized.size}", Modifier.weight(1f))
                    StatPill("السلسلة", "${profile.streak}", Modifier.weight(1f))
                }
            }
        }

        SectionTitle("متابعة التعلم")
        RoundedCard(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
            onClick = {
                if (nextLesson != null) {
                    val track = if (readingLessons.any { it.id == nextLesson.id }) "reading" else "tajweed"
                    navController.navigate(Routes.lesson(track, nextLesson.id))
                } else {
                    navController.navigate(Tab.Academy.route)
                }
            }
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconBadge(Icons.Outlined.School)
                Spacer(Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        nextLesson?.title ?: "أكملت جميع دروس الأكاديمية",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        nextLesson?.summary ?: "يمكنك مراجعة الدروس أو بدء اختبار جديد",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Icon(Icons.Outlined.PlayArrow, null, tint = MaterialTheme.colorScheme.primary)
            }
        }

        SectionTitle("درس اليوم")
        RoundedCard(modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp)) {
            Column(modifier = Modifier.padding(18.dp)) {
                Text("سورة البقرة — آية الكرسي", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.height(12.dp))
                if (dailyAyah != null) {
                    QuranText(
                        dailyAyah.text,
                        fontSize = androidx.compose.ui.unit.TextUnit(24f, androidx.compose.ui.unit.TextUnitType.Sp)
                    )
                } else {
                    Text("جارٍ تحميل النص القرآني…", style = MaterialTheme.typography.bodyMedium)
                }
                Spacer(Modifier.height(12.dp))
                Button(
                    onClick = { navController.navigate(Routes.reader(2, 255)) },
                    colors = ButtonDefaults.buttonColors(containerColor = Emerald),
                    modifier = Modifier.fillMaxWidth()
                ) { Text("فتح في المصحف") }
            }
        }

        SectionTitle("التقدم")
        RoundedCard(modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp)) {
            Column(modifier = Modifier.padding(18.dp)) {
                ProgressRow(
                    label = "الأكاديمية",
                    value = overall,
                    caption = "$totalDone من $totalLessons"
                )
                ProgressRow(
                    label = "الحفظ",
                    value = (memorized.size.toFloat() / 6236f).coerceIn(0f, 1f),
                    caption = "${memorized.size} آية"
                )
            }
        }

        SectionTitle("وصول سريع")
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            QuickCard("المصحف", Icons.Outlined.MenuBook, Modifier.weight(1f)) {
                navController.navigate(Tab.Mushaf.route)
            }
            QuickCard("الاستماع", Icons.Outlined.Headphones, Modifier.weight(1f)) {
                navController.navigate(Routes.LISTENING)
            }
            QuickCard("المختبر", Icons.Outlined.AutoStories, Modifier.weight(1f)) {
                navController.navigate(Routes.LAB)
            }
        }

        SectionTitle("الإنجازات")
        RoundedCard(modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp)) {
            Column(modifier = Modifier.padding(16.dp)) {
                AchievementRow("البداية", "أكمل أول درس", completedReading + completedTajweed >= 1)
                AchievementRow("المثابر", "حافظ على سلسلة ٣ أيام", profile.streak >= 3)
                AchievementRow("الحافظ", "احفظ ١٠ آيات", memorized.size >= 10)
                AchievementRow("المتقن", "أكمل خمسة دروس", totalDone >= 5)
            }
        }
    }
}

@Composable
private fun QuickCard(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    RoundedCard(modifier = modifier, onClick = onClick) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(vertical = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            IconBadge(icon)
            Spacer(Modifier.height(8.dp))
            Text(label, style = MaterialTheme.typography.labelLarge)
        }
    }
}

@Composable
private fun AchievementRow(title: String, description: String, unlocked: Boolean) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            Icons.Outlined.Verified,
            null,
            tint = if (unlocked) Gold else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f)
        )
        Spacer(Modifier.width(12.dp))
        Column {
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Medium)
            Text(description, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
