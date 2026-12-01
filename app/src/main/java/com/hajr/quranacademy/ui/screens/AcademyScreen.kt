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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Headphones
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Psychology
import androidx.compose.material.icons.outlined.RecordVoiceOver
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.Translate
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.hajr.quranacademy.data.AppContainer
import com.hajr.quranacademy.ui.components.IconBadge
import com.hajr.quranacademy.ui.components.RoundedCard
import com.hajr.quranacademy.ui.components.SectionTitle
import com.hajr.quranacademy.ui.navigation.Routes
import com.hajr.quranacademy.ui.navigation.Tab
import com.hajr.quranacademy.ui.theme.Gold
import com.hajr.quranacademy.ui.theme.Teal

@Composable
fun AcademyScreen(container: AppContainer, navController: NavController) {
    val readingProgress by remember {
        container.progressStore.lessonProgress("reading")
    }.collectAsState(initial = emptyMap())
    val tajweedProgress by remember {
        container.progressStore.lessonProgress("tajweed")
    }.collectAsState(initial = emptyMap())

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(bottom = 28.dp)
    ) {
        item {
            Column(modifier = Modifier.padding(20.dp)) {
                Text("الأكاديمية", style = MaterialTheme.typography.headlineMedium)
                Text(
                    "مسارات متدرجة لتعلم القراءة والتجويد والحفظ",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        item {
            SectionTitle("المسارات")
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                TrackCard("تعليم القراءة", "${readingProgress.count { it.value.completed }}/10", Icons.Outlined.School, Modifier.weight(1f)) {
                    navController.navigate(Routes.quiz("reading"))
                }
                TrackCard("تعليم التجويد", "${tajweedProgress.count { it.value.completed }}/10", Icons.Outlined.RecordVoiceOver, Modifier.weight(1f)) {
                    navController.navigate(Routes.quiz("tajweed"))
                }
            }
        }

        item {
            SectionTitle("أدوات تعليمية")
            Column(modifier = Modifier.padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                ToolRow("المصحف التفاعلي", "قراءة وعلامات مرجعية", Icons.Outlined.MenuBook) {
                    navController.navigate(Tab.Mushaf.route)
                }
                ToolRow("الاستماع والتكرار", "قارئ واحد وخمسة قراء", Icons.Outlined.Headphones) {
                    navController.navigate(Routes.LISTENING)
                }
                ToolRow("فهم القرآن", "معاني الكلمات والتفسير", Icons.Outlined.Translate) {
                    navController.navigate(Routes.UNDERSTANDING)
                }
                ToolRow("مختبر القرآن التفاعلي", "كتابة وإملاء وترتيب", Icons.Outlined.Psychology) {
                    navController.navigate(Routes.LAB)
                }
            }
        }

        item {
            SectionTitle("تعليم القراءة")
            Spacer(Modifier.height(4.dp))
        }

        items(container.lessonRepository.readingLessons) { lesson ->
            val done = readingProgress[lesson.id]?.completed == true
            LessonRow(
                index = lesson.order,
                title = lesson.title,
                summary = lesson.summary,
                done = done
            ) { navController.navigate(Routes.lesson("reading", lesson.id)) }
        }

        item {
            SectionTitle("تعليم التجويد")
            Spacer(Modifier.height(4.dp))
        }

        items(container.lessonRepository.tajweedLessons) { lesson ->
            val done = tajweedProgress[lesson.id]?.completed == true
            LessonRow(
                index = lesson.order,
                title = lesson.title,
                summary = lesson.summary,
                done = done
            ) { navController.navigate(Routes.lesson("tajweed", lesson.id)) }
        }

        item {
            SectionTitle("الحفظ والمراجعة")
            Column(modifier = Modifier.padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                ToolRow("حفظ القرآن", "تحديد سورة وآيات وورد يومي", Icons.Outlined.Lightbulb) {
                    navController.navigate(Routes.MEMORIZATION)
                }
                ToolRow("اختبار شامل", "أسئلة تقييم مع نتيجة فورية", Icons.Outlined.CheckCircle) {
                    navController.navigate(Routes.quiz("reading"))
                }
            }
        }
    }
}

@Composable
private fun TrackCard(title: String, progress: String, icon: androidx.compose.ui.graphics.vector.ImageVector, modifier: Modifier = Modifier, onClick: () -> Unit) {
    RoundedCard(modifier = modifier, onClick = onClick) {
        Column(modifier = Modifier.padding(16.dp)) {
            IconBadge(icon, Gold)
            Spacer(Modifier.height(10.dp))
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text(progress, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun ToolRow(title: String, subtitle: String, icon: androidx.compose.ui.graphics.vector.ImageVector, onClick: () -> Unit) {
    RoundedCard(modifier = Modifier.fillMaxWidth(), onClick = onClick) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconBadge(icon, Teal)
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium)
                Text(subtitle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun LessonRow(index: Int, title: String, summary: String, done: Boolean, onClick: () -> Unit) {
    RoundedCard(modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 5.dp), onClick = onClick) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                if (done) Icons.Outlined.CheckCircle else Icons.Outlined.School,
                contentDescription = null,
                tint = if (done) Teal else MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(22.dp)
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text("$index. $title", style = MaterialTheme.typography.titleMedium)
                Text(summary, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}
