package com.hajr.quranacademy.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.hajr.quranacademy.data.AppContainer
import kotlinx.coroutines.launch

/**
 * Five-step learner onboarding (Part 3 of the 2.0 specification).
 * Every answer is stored locally in DataStore; nothing is sent anywhere.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OnboardingScreen(container: AppContainer) {
    val scope = rememberCoroutineScope()
    var step by remember { mutableIntStateOf(0) }

    var ageGroup by remember { mutableStateOf("") }
    var readingLevel by remember { mutableStateOf("") }
    val goals = remember { mutableStateOf(setOf<String>()) }
    val methods = remember { mutableStateOf(setOf<String>()) }
    var dailyMinutes by remember { mutableIntStateOf(10) }

    val steps = listOf(
        "من أنت؟" to "هذه الإجابات تغيّر طريقة العرض والتمارين. لا نطلب تاريخ ميلاد.",
        "مستواك في القراءة" to "اختر أقرب وصف لحالتك الآن.",
        "أهدافك" to "يمكنك اختيار أكثر من هدف.",
        "كيف تحب أن تتعلم؟" to "يمكنك اختيار أكثر من طريقة.",
        "جدولك اليومي" to "كم دقيقة تريد أن تتعلم كل يوم؟"
    )

    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp)) {
            LinearProgressIndicator(
                progress = { (step + 1f) / steps.size },
                modifier = Modifier.fillMaxWidth().height(6.dp)
            )
            Spacer(Modifier.height(22.dp))
            Text(
                text = "أكاديمية القرآن",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.secondary
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = steps[step].first,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = steps[step].second,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(20.dp))

            when (step) {
                0 -> Chips(
                    options = listOf("طفل 5–7", "طفل 8–12", "مراهق 13–17", "بالغ 18+", "أفضل عدم التحديد"),
                    selected = setOf(ageGroup),
                    onToggle = { ageGroup = it }
                )
                1 -> Chips(
                    options = listOf(
                        "مبتدئ تماماً", "أعرف الحروف", "قراءة أولية",
                        "قراءة متوسطة", "قارئ جيد", "متقدم"
                    ),
                    selected = setOf(readingLevel),
                    onToggle = { readingLevel = it }
                )
                2 -> Chips(
                    options = listOf(
                        "تعلم الحروف", "القراءة من الصفر", "تحسين النطق", "أحكام التجويد",
                        "حفظ سور قصيرة", "حفظ القرآن كاملاً", "مراجعة المحفوظ",
                        "فهم المفردات", "التفسير", "الوقف والابتداء", "الطلاقة"
                    ),
                    selected = goals.value,
                    onToggle = { goals.value = goals.value.toggle(it) }
                )
                3 -> Chips(
                    options = listOf(
                        "بالسامع", "بالكتابة", "بالقراءة",
                        "بالتمارين", "بالتكرار", "بالاختبارات"
                    ),
                    selected = methods.value,
                    onToggle = { methods.value = methods.value.toggle(it) }
                )
                else -> Chips(
                    options = listOf("5", "10", "15", "20", "30", "45"),
                    selected = setOf(dailyMinutes.toString()),
                    onToggle = { dailyMinutes = it.toIntOrNull() ?: 10 },
                    suffix = " دقيقة"
                )
            }

            Spacer(Modifier.height(28.dp))
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (step > 0) {
                    OutlinedButton(onClick = { step-- }, modifier = Modifier.weight(1f)) {
                        Text("السابق")
                    }
                }
                Button(
                    onClick = {
                        if (step < steps.size - 1) {
                            step++
                        } else {
                            scope.launch {
                                container.progressStore.saveOnboarding(
                                    ageGroup = ageGroup.ifBlank { "غير محدد" },
                                    readingLevel = readingLevel.ifBlank { "غير محدد" },
                                    goals = goals.value.toList(),
                                    methods = methods.value.toList(),
                                    dailyMinutes = dailyMinutes
                                )
                            }
                        }
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Text(if (step < steps.size - 1) "التالي" else "ابدأ التعلم")
                }
            }
            Spacer(Modifier.height(10.dp))
            Text(
                text = "خطوة ${step + 1} من ${steps.size}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

private fun Set<String>.toggle(value: String): Set<String> =
    if (contains(value)) this - value else this + value

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Chips(
    options: List<String>,
    selected: Set<String>,
    onToggle: (String) -> Unit,
    suffix: String = ""
) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        options.forEach { option ->
            FilterChip(
                selected = selected.contains(option),
                onClick = { onToggle(option) },
                label = { Text(option + suffix) },
                shape = RoundedCornerShape(14.dp)
            )
        }
    }
}
