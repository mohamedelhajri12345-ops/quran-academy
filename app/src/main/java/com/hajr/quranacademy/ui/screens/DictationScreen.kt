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
import androidx.compose.material.icons.outlined.PlayCircle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.hajr.quranacademy.data.AppContainer
import com.hajr.quranacademy.data.local.QuranRepository
import com.hajr.quranacademy.ui.components.QuranText
import com.hajr.quranacademy.ui.components.RoundedCard
import com.hajr.quranacademy.ui.theme.Emerald
import com.hajr.quranacademy.ui.theme.Gold
import kotlin.random.Random

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DictationScreen(container: AppContainer, navController: NavController) {
    // Short verses are used so the exercise stays fair for beginners.
    val candidates = listOf(1 to 1, 1 to 2, 1 to 3, 103 to 1, 103 to 2, 112 to 1, 112 to 2, 113 to 1, 114 to 1, 108 to 1)
    var pair by remember { mutableStateOf(candidates.random()) }
    var answer by remember { mutableStateOf("") }
    var ignoreDiacritics by remember { mutableStateOf(true) }
    var checked by remember { mutableStateOf(false) }

    val reference = container.quranRepository.ayahText(pair.first, pair.second)
    val surahName = container.quranRepository.surah(pair.first)?.name ?: ""
    val diff = QuranRepository.wordDiff(answer, reference, ignoreDiacritics)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("الإملاء القرآني") },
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
            RoundedCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("سورة $surahName — الآية ${pair.second}", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.height(10.dp))
                    Button(
                        onClick = { container.player.playAyah(pair.first, pair.second) },
                        colors = ButtonDefaults.buttonColors(containerColor = Emerald),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Outlined.PlayCircle, contentDescription = null)
                        Text("  استمع للآية")
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "اكتب الآية كما سمعتها في المساحة أدناه، ثم اضغط تحقق.",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(Modifier.height(12.dp))
            OutlinedTextField(
                value = answer,
                onValueChange = { answer = it; checked = false },
                modifier = Modifier.fillMaxWidth().height(160.dp),
                placeholder = { Text("اكتب هنا…") },
                shape = androidx.compose.foundation.shape.RoundedCornerShape(18.dp)
            )

            Spacer(Modifier.height(10.dp))
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = { checked = true },
                    colors = ButtonDefaults.buttonColors(containerColor = Emerald),
                    enabled = answer.isNotBlank()
                ) { Text("تحقق") }
                Button(
                    onClick = {
                        pair = candidates.random()
                        answer = ""
                        checked = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Gold)
                ) { Text("آية أخرى") }
            }

            if (checked) {
                Spacer(Modifier.height(12.dp))
                RoundedCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            if (diff == 0) "مطابق تماماً للنص المعتمد" else "عدد الكلمات المختلفة: $diff",
                            style = MaterialTheme.typography.titleMedium,
                            color = if (diff == 0) Emerald else MaterialTheme.colorScheme.error
                        )
                        Spacer(Modifier.height(10.dp))
                        Text("النص الصحيح", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                        QuranText(reference, fontSize = androidx.compose.ui.unit.TextUnit(23f, androidx.compose.ui.unit.TextUnitType.Sp))
                        Spacer(Modifier.height(8.dp))
                        Text(
                            "المقارنة تعتمد على النص العثماني المعتمد. التشكيل يُهمل عند اختيار الخيار أدناه، ولا يُغيَّر نص الآية إطلاقاً.",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
            Spacer(Modifier.height(20.dp))
        }
    }
}
