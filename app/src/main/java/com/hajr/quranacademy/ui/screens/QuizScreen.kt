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
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.hajr.quranacademy.data.AppContainer
import com.hajr.quranacademy.data.model.LessonTrack
import com.hajr.quranacademy.ui.components.RoundedCard
import com.hajr.quranacademy.ui.theme.Emerald
import com.hajr.quranacademy.ui.theme.Gold
import kotlinx.coroutines.launch

private data class QuizQuestion(
    val prompt: String,
    val options: List<String>,
    val answer: Int,
    val explain: String
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuizScreen(container: AppContainer, navController: NavController, track: String) {
    val lessonTrack = if (track == "tajweed") LessonTrack.TAJWEED else LessonTrack.READING
    val scope = rememberCoroutineScope()

    val questions = remember(track) {
        val fromLessons = container.lessonRepository.lessons(lessonTrack)
            .flatMap { it.exercises }
            .filter { it.options.size >= 2 }
            .shuffled()
            .take(10)
            .map { QuizQuestion(it.prompt, it.options, it.answer, it.explain) }
        fromLessons
    }

    val answers = remember { mutableStateMapOf<Int, Int>() }
    var submitted by remember { mutableStateOf(false) }
    var attempt by remember { mutableIntStateOf(1) }

    val score = questions.indices.count { answers[it] == questions[it].answer }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (track == "tajweed") "اختبار التجويد" else "اختبار القراءة") },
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
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp)
        ) {
            Spacer(Modifier.height(12.dp))

            if (questions.isEmpty()) {
                Text("لا توجد أسئلة متاحة في هذا المسار بعد.", modifier = Modifier.padding(20.dp))
                return@Column
            }

            if (submitted) {
                RoundedCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("نتيجتك", style = MaterialTheme.typography.labelLarge)
                        Text("$score من ${questions.size}", style = MaterialTheme.typography.headlineMedium, color = Emerald)
                        Spacer(Modifier.height(6.dp))
                        Text(
                            "المحاولة رقم $attempt — تم حفظ النتيجة",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(12.dp))
                        Button(
                            onClick = {
                                answers.clear()
                                submitted = false
                                attempt += 1
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Gold)
                        ) { Text("إعادة الاختبار") }
                    }
                }
                Spacer(Modifier.height(12.dp))
            }

            questions.forEachIndexed { index, question ->
                RoundedCard(modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp)) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text("${index + 1}. ${question.prompt}", style = MaterialTheme.typography.titleMedium)
                        Spacer(Modifier.height(6.dp))
                        question.options.forEachIndexed { optIndex, option ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 2.dp)
                                    .background(
                                        if (submitted && optIndex == question.answer) Emerald.copy(alpha = 0.10f)
                                        else Color.Transparent,
                                        RoundedCornerShape(10.dp)
                                    ),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(
                                    selected = answers[index] == optIndex,
                                    onClick = { if (!submitted) answers[index] = optIndex }
                                )
                                Text(option, style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                        if (submitted) {
                            val right = answers[index] == question.answer
                            Text(
                                if (right) "صحيح" else "الصحيح: ${question.options[question.answer]}",
                                style = MaterialTheme.typography.labelLarge,
                                color = if (right) Emerald else MaterialTheme.colorScheme.error
                            )
                            if (question.explain.isNotBlank()) {
                                Text(
                                    question.explain,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(14.dp))
            if (!submitted) {
                Button(
                    onClick = {
                        submitted = true
                        scope.launch {
                            container.progressStore.recordQuiz(track, score, questions.size)
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = Emerald)
                ) { Text("إنهاء الاختبار وحساب النتيجة") }
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}
