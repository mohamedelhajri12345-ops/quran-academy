package com.hajr.quranacademy.ui.screens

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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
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

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun WordOrderScreen(container: AppContainer, navController: NavController) {
    val pool = listOf(1 to 2, 112 to 1, 112 to 2, 103 to 1, 103 to 2, 108 to 1, 114 to 1)
    var pair by remember { mutableStateOf(pool.random()) }
    val correctWords = remember(pair) {
        container.quranRepository.ayahText(pair.first, pair.second).split(" ").filter { it.isNotBlank() }
    }
    val shuffled = remember(pair) { correctWords.shuffled() }
    val chosen = remember(pair) { mutableStateListOf<String>() }
    var checked by remember { mutableStateOf(false) }

    val isCorrect = chosen.toList() == correctWords

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("ترتيب الكلمات") },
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
            Text(
                "سورة ${container.quranRepository.surah(pair.first)?.name ?: ""} — الآية ${pair.second}",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(Modifier.height(10.dp))

            RoundedCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text("ترتيبك", style = MaterialTheme.typography.labelSmall)
                    Spacer(Modifier.height(6.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        chosen.forEach { word ->
                            AssistChip(
                                onClick = { chosen.remove(word) },
                                label = { Text(word, style = MaterialTheme.typography.bodyMedium) }
                            )
                        }
                    }
                    if (chosen.isEmpty()) {
                        Text(
                            "اضغط على الكلمات بالترتيب الصحيح",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Spacer(Modifier.height(12.dp))
            Text("الكلمات المتاحة", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(6.dp))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                shuffled.forEach { word ->
                    AssistChip(
                        onClick = { if (chosen.size < correctWords.size) chosen.add(word) },
                        label = { Text(word, style = MaterialTheme.typography.bodyMedium) }
                    )
                }
            }

            Spacer(Modifier.height(14.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = { checked = true },
                    enabled = chosen.size == correctWords.size,
                    colors = ButtonDefaults.buttonColors(containerColor = Emerald),
                    modifier = Modifier.weight(1f)
                ) { Text("تحقق") }
                Button(
                    onClick = {
                        pair = pool.random()
                        chosen.clear()
                        checked = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Gold),
                    modifier = Modifier.weight(1f)
                ) { Text("آية أخرى") }
            }

            if (checked) {
                Spacer(Modifier.height(12.dp))
                RoundedCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            if (isCorrect) "ترتيب صحيح" else "الترتيب الصحيح هو:",
                            style = MaterialTheme.typography.titleMedium,
                            color = if (isCorrect) Emerald else MaterialTheme.colorScheme.error
                        )
                        Spacer(Modifier.height(8.dp))
                        QuranText(correctWords.joinToString(" "), fontSize = androidx.compose.ui.unit.TextUnit(23f, androidx.compose.ui.unit.TextUnitType.Sp))
                    }
                }
            }
            Spacer(Modifier.height(20.dp))
        }
    }
}
