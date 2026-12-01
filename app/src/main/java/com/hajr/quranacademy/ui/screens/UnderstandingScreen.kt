package com.hajr.quranacademy.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Search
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.hajr.quranacademy.data.AppContainer
import com.hajr.quranacademy.ui.components.QuranText
import com.hajr.quranacademy.ui.components.RoundedCard
import com.hajr.quranacademy.ui.theme.Emerald

private data class WordMeaning(val word: String, val meaning: String, val exampleSurah: Int, val exampleAyah: Int)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UnderstandingScreen(container: AppContainer, navController: NavController) {
    var query by remember { mutableStateOf("") }

    // Short, widely agreed meanings. Full tafsir must be taken from approved scholarly sources,
    // which the app links to instead of paraphrasing.
    val glossary = remember {
        listOf(
            WordMeaning("ٱلْحَمْدُ", "الثناء والشكر لله", 1, 2),
            WordMeaning("ٱلْعَٰلَمِينَ", "جميع الخلائق", 1, 2),
            WordMeaning("ٱلرَّحْمَٰنِ", "ذو الرحمة الواسعة لجميع الخلق", 1, 3),
            WordMeaning("ٱلرَّحِيمِ", "ذو الرحمة الخاصة بالمؤمنين", 1, 3),
            WordMeaning("مَٰلِكِ يَوْمِ ٱلدِّينِ", "المتصرف وحده في يوم الجزاء", 1, 4),
            WordMeaning("ٱلصَّمَدُ", "السيد الذي تُقصد إليه الحاجات", 112, 2),
            WordMeaning("ٱلْفَلَقِ", "الصبح", 113, 1),
            WordMeaning("ٱلْوَسْوَاسِ", "حديث النفس والشيطان بما يدعو إلى الشر", 114, 4),
            WordMeaning("ٱلْخَنَّاسِ", "الذي يتأخر ويتراجع إذا ذُكر الله", 114, 4),
            WordMeaning("ٱلْقَلْقَلَةُ", "اضطراب الصوت عند حرف القلقلة", 112, 2)
        )
    }

    val filtered = glossary.filter { query.isBlank() || it.word.contains(query) || it.meaning.contains(query) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("فهم القرآن") },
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
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            Column(modifier = Modifier.padding(horizontal = 18.dp)) {
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("ابحث عن كلمة أو معنى") },
                    leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                    shape = RoundedCornerShape(18.dp),
                    singleLine = true
                )
                Spacer(Modifier.height(10.dp))
                Text(
                    "معانٍ مختصرة لكلمات متكررة. للتفسير الكامل يُرجع إلى المصادر المعتمدة.",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            LazyColumn(contentPadding = androidx.compose.foundation.layout.PaddingValues(18.dp)) {
                items(filtered) { item ->
                    RoundedCard(modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp)) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row {
                                Text(item.word, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                                Text("سورة ${container.quranRepository.surah(item.exampleSurah)?.name ?: ""}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(item.meaning, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Spacer(Modifier.height(8.dp))
                            QuranText(
                                container.quranRepository.ayahText(item.exampleSurah, item.exampleAyah),
                                fontSize = androidx.compose.ui.unit.TextUnit(22f, androidx.compose.ui.unit.TextUnitType.Sp)
                            )
                        }
                    }
                }
            }
        }
    }
}
