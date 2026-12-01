package com.hajr.quranacademy.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.hajr.quranacademy.data.AppContainer
import com.hajr.quranacademy.ui.components.ProgressRow
import com.hajr.quranacademy.ui.components.RoundedCard
import com.hajr.quranacademy.ui.components.SectionTitle
import com.hajr.quranacademy.ui.components.StatPill
import com.hajr.quranacademy.ui.navigation.Routes

@Composable
fun LearningScreen(container: AppContainer, navController: NavController) {
    val profile by remember { container.progressStore.profile }.collectAsState(initial = com.hajr.quranacademy.data.model.UserProfile())
    val memorized by remember { container.progressStore.memorized() }.collectAsState(initial = emptySet())
    val reading by remember { container.progressStore.lessonProgress("reading") }.collectAsState(initial = emptyMap())
    val tajweed by remember { container.progressStore.lessonProgress("tajweed") }.collectAsState(initial = emptyMap())

    val readingDone = reading.values.count { it.completed }
    val tajweedDone = tajweed.values.count { it.completed }
    val totalLessons = container.lessonRepository.readingLessons.size + container.lessonRepository.tajweedLessons.size
    val totalDone = readingDone + tajweedDone
    val level = when {
        totalDone >= 18 -> "متقدم"
        totalDone >= 12 -> "متوسط"
        totalDone >= 5 -> "مبتدئ متقدم"
        else -> "مبتدئ"
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(bottom = 24.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text("تعلمي", style = MaterialTheme.typography.headlineMedium)
            Text(
                "لوحة تقدمك الشخصية",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            StatPill("المستوى", level, Modifier.weight(1f))
            StatPill("الدروس", "$totalDone", Modifier.weight(1f))
            StatPill("المحفوظ", "${memorized.size}", Modifier.weight(1f))
        }

        SectionTitle("تفصيل التقدم")
        RoundedCard(modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp)) {
            Column(modifier = Modifier.padding(18.dp)) {
                ProgressRow("تعليم القراءة", readingDone / 10f, "$readingDone من 10")
                ProgressRow("تعليم التجويد", tajweedDone / 10f, "$tajweedDone من 10")
                ProgressRow("الأكاديمية", totalDone.toFloat() / totalLessons, "$totalDone من $totalLessons")
                ProgressRow("الحفظ", (memorized.size.toFloat() / 6236f), "${memorized.size} آية")
            }
        }

        SectionTitle("سلسلة الأيام")
        RoundedCard(modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp)) {
            Column(modifier = Modifier.padding(18.dp)) {
                Text("${profile.streak} يوم متتابع", style = MaterialTheme.typography.headlineSmall)
                Text(
                    if (profile.streak >= 3) "استمر، السلسلة تبني عادة الحفظ" else "افتح التطبيق كل يوم لبناء السلسلة",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        SectionTitle("الإنجازات")
        RoundedCard(modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp)) {
            Column(modifier = Modifier.padding(18.dp)) {
                AchievementLine("البداية", totalDone >= 1)
                AchievementLine("المثابر", profile.streak >= 3)
                AchievementLine("حافظ عشر آيات", memorized.size >= 10)
                AchievementLine("متقن الأكاديمية", totalDone >= 10)
            }
        }

        SectionTitle("الاختبارات")
        RoundedCard(modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp), onClick = { navController.navigate(Routes.quiz("reading")) }) {
            Column(modifier = Modifier.padding(18.dp)) {
                Text("اختبار القراءة والتجويد", style = MaterialTheme.typography.titleMedium)
                Text("أسئلة متعددة مع نتيجة فورية", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        Spacer(Modifier.height(20.dp))
    }
}

@Composable
private fun AchievementLine(title: String, unlocked: Boolean) {
    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
        Text(if (unlocked) "مفتوح" else "مغلق", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
        Spacer(Modifier.height(0.dp))
        Text("   $title", style = MaterialTheme.typography.bodyMedium)
    }
}
