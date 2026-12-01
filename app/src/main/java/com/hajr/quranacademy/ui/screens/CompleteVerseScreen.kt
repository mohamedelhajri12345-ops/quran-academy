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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.hajr.quranacademy.data.AppContainer
import com.hajr.quranacademy.ui.components.QuranText
import com.hajr.quranacademy.ui.components.RoundedCard
import com.hajr.quranacademy.ui.theme.Emerald
import com.hajr.quranacademy.ui.theme.Gold

private data class VersePuzzle(
    val surah: Int,
    val ayah: Int,
    val display: String,
    val options: List<String>,
    val answerIndex: Int,
    val fullText: String
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CompleteVerseScreen(container: AppContainer, navController: NavController) {
    fun buildPuzzle(): VersePuzzle {
        val pool = listOf(1 to 2, 1 to 5, 1 to 6, 112 to 2, 112 to 3, 113 to 2, 114 to 2, 103 to 3, 108 to 2)
        val (s, a) = pool.random()
        val text = container.quranRepository.ayahText(s, a)
        val words = text.split(" ").filter { it.isNotBlank() }
        val hideIndex = if (words.size > 2) (1 until words.size).random() else 0
        val hidden = words.getOrElse(hideIndex) { "" }
        val sameSurahWords = container.quranRepository.surah(s)?.ayahs
            ?.flatMap { it.text.split(" ") }
            ?.map { it.trim() }
            ?.filter { it.isNotBlank() && it != hidden && it.length > 2 }
            ?.distinct()
            ?.shuffled()
            ?.take(3)
            .orEmpty()
        val options = (sameSurahWords + hidden).shuffled()
        val display = words.mapIndexed { i, w -> if (i == hideIndex) "⬜" else w }.joinToString(" ")
        return VersePuzzle(s, a, display, options, options.indexOf(hidden), text)
    }

    var puzzle by remember { mutableStateOf(buildPuzzle()) }
    var selected by remember { mutableStateOf(-1) }
    var checked by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("أكمل الآية") },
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
            Spacer(Modifier.height(14.dp))
            RoundedCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        "سورة ${container.quranRepository.surah(puzzle.surah)?.name ?: ""} — الآية ${puzzle.ayah}",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(Modifier.height(10.dp))
                    QuranText(puzzle.display, fontSize = androidx.compose.ui.unit.TextUnit(24f, androidx.compose.ui.unit.TextUnitType.Sp))
                }
            }

            Spacer(Modifier.height(14.dp))
            puzzle.options.forEachIndexed { index, option ->
                OutlinedButton(
                    onClick = { selected = index; checked = false },
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                    colors = androidx.compose.material3.ButtonDefaults.outlinedButtonColors(
                        containerColor = if (selected == index) Gold.copy(alpha = 0.2f) else Color.Transparent
                    )
                ) { Text(option, style = MaterialTheme.typography.bodyLarge) }
            }

            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = { checked = true },
                    enabled = selected >= 0,
                    colors = ButtonDefaults.buttonColors(containerColor = Emerald),
                    modifier = Modifier.weight(1f)
                ) { Text("تحقق") }
                Button(
                    onClick = { puzzle = buildPuzzle(); selected = -1; checked = false },
                    colors = ButtonDefaults.buttonColors(containerColor = Gold),
                    modifier = Modifier.weight(1f)
                ) { Text("تمرين آخر") }
            }

            if (checked) {
                Spacer(Modifier.height(12.dp))
                RoundedCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            if (selected == puzzle.answerIndex) "إجابة صحيحة" else "الإجابة الصحيحة: ${puzzle.options.getOrNull(puzzle.answerIndex)}",
                            style = MaterialTheme.typography.titleMedium,
                            color = if (selected == puzzle.answerIndex) Emerald else MaterialTheme.colorScheme.error
                        )
                        Spacer(Modifier.height(8.dp))
                        QuranText(puzzle.fullText, fontSize = androidx.compose.ui.unit.TextUnit(23f, androidx.compose.ui.unit.TextUnitType.Sp))
                    }
                }
            }
            Spacer(Modifier.height(20.dp))
        }
    }
}
