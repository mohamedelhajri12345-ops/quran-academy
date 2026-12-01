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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.hajr.quranacademy.data.AppContainer
import com.hajr.quranacademy.data.model.LessonTrack
import com.hajr.quranacademy.ui.components.QuranText
import com.hajr.quranacademy.ui.components.RoundedCard
import com.hajr.quranacademy.ui.navigation.Routes
import com.hajr.quranacademy.ui.theme.Emerald
import com.hajr.quranacademy.ui.theme.Gold
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LessonScreen(
    container: AppContainer,
    navController: NavController,
    track: String,
    lessonId: String
) {
    val lessonTrack = if (track == "tajweed") LessonTrack.TAJWEED else LessonTrack.READING
    val lesson = container.lessonRepository.lesson(lessonTrack, lessonId)
    val scope = rememberCoroutineScope()
    val answers = remember { mutableStateMapOf<Int, Int>() }
    var submitted by remember { mutableIntStateOf(0) }

    if (lesson == null) {
        Text("لم يتم العثور على الدرس", modifier = Modifier.padding(24.dp))
        return
    }

    val correct = lesson.exercises.indices.count { i -> answers[i] == lesson.exercises[i].answer }
    val total = lesson.exercises.size

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(lesson.title, style = MaterialTheme.typography.titleLarge) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = "رجوع")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Emerald,
                    titleContentColor = androidx.compose.ui.graphics.Color.White,
                    navigationIconContentColor = androidx.compose.ui.graphics.Color.White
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
            Spacer(Modifier.height(14.dp))
            Text(lesson.summary, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.height(12.dp))

            lesson.explanation.forEach { paragraph ->
                Text(paragraph, style = MaterialTheme.typography.bodyLarge)
                Spacer(Modifier.height(10.dp))
            }

            if (lesson.examples.isNotEmpty()) {
                Spacer(Modifier.height(6.dp))
                Text("أمثلة", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                lesson.examples.forEach { ex ->
                    RoundedCard(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            QuranText(ex.text, fontSize = androidx.compose.ui.unit.TextUnit(24f, androidx.compose.ui.unit.TextUnitType.Sp))
                            Spacer(Modifier.height(6.dp))
                            Text(ex.note, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }

            if (lesson.quranRefs.isNotEmpty()) {
                Spacer(Modifier.height(14.dp))
                Text("أمثلة من القرآن", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                lesson.quranRefs.forEach { ref ->
                    val surah = container.quranRepository.surah(ref.surah)
                    val text = container.quranRepository.ayahText(ref.surah, ref.ayah)
                    RoundedCard(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            QuranText(text, fontSize = androidx.compose.ui.unit.TextUnit(23f, androidx.compose.ui.unit.TextUnitType.Sp))
                            Spacer(Modifier.height(8.dp))
                            Text(
                                "سورة ${surah?.name ?: ""} — الآية ${ref.ayah}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                            if (ref.note.isNotBlank()) {
                                Text(ref.note, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Spacer(Modifier.height(8.dp))
                            OutlinedButton(onClick = { navController.navigate(Routes.reader(ref.surah, ref.ayah)) }) {
                                Text("فتح في المصحف")
                            }
                        }
                    }
                }
            }

            if (lesson.exercises.isNotEmpty()) {
                Spacer(Modifier.height(18.dp))
                Text("تمارين", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                lesson.exercises.forEachIndexed { index, exercise ->
                    RoundedCard(modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(exercise.prompt, style = MaterialTheme.typography.titleMedium)
                            Spacer(Modifier.height(6.dp))
                            exercise.options.forEachIndexed { optIndex, option ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    RadioButton(
                                        selected = answers[index] == optIndex,
                                        onClick = { answers[index] = optIndex }
                                    )
                                    Text(option, style = MaterialTheme.typography.bodyMedium)
                                }
                            }
                            if (submitted > index) {
                                val isRight = answers[index] == exercise.answer
                                Text(
                                    if (isRight) "إجابة صحيحة" else "الإجابة الصحيحة: ${exercise.options.getOrNull(exercise.answer) ?: ""}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (isRight) Emerald else MaterialTheme.colorScheme.error
                                )
                                if (exercise.explain.isNotBlank()) {
                                    Text(exercise.explain, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))
                Button(
                    onClick = {
                        submitted = total
                        val score = correct * 100 / maxOf(total, 1)
                        scope.launch {
                            container.progressStore.completeLesson(track, lesson.id, score)
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = Emerald)
                ) { Text(if (submitted == 0) "تصحيح الإجابات" else "أعد المحاولة") }

                if (submitted > 0) {
                    Spacer(Modifier.height(10.dp))
                    RoundedCard(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("نتيجتك: $correct من $total", style = MaterialTheme.typography.titleMedium, color = Gold)
                            Spacer(Modifier.height(4.dp))
                            Text(
                                "تم حفظ تقدمك في هذا الدرس",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(18.dp))
            Button(
                onClick = {
                    scope.launch { container.progressStore.completeLesson(track, lesson.id, correct * 100 / maxOf(total, 1)) }
                    navController.popBackStack()
                },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
            ) { Text("إنهاء الدرس") }
            Spacer(Modifier.height(28.dp))
        }
    }
}
