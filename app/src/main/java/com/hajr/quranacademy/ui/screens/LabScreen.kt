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
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material.icons.outlined.Reorder
import androidx.compose.material.icons.outlined.Spellcheck
import androidx.compose.material.icons.outlined.TextFields
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.hajr.quranacademy.data.AppContainer
import com.hajr.quranacademy.ui.components.IconBadge
import com.hajr.quranacademy.ui.components.RoundedCard
import com.hajr.quranacademy.ui.navigation.Routes
import com.hajr.quranacademy.ui.theme.Emerald
import com.hajr.quranacademy.ui.theme.Gold
import com.hajr.quranacademy.ui.theme.Teal

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LabScreen(container: AppContainer, navController: NavController) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("مختبر القرآن التفاعلي") },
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
                .padding(20.dp)
        ) {
            Text(
                "أدوات تطبيقية للكتابة والإملاء والترتيب والتلاوة",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(16.dp))

            LabCard("الكتابة القرآنية", "تتبع الحروف وكتابة الكلمات والآيات", Icons.Outlined.Edit, Gold) {
                navController.navigate(Routes.WRITING_LAB)
            }
            Spacer(Modifier.height(10.dp))
            LabCard("الإملاء القرآني", "استمع واكتب الآية ثم قارنها بالنص المعتمد", Icons.Outlined.Spellcheck, Teal) {
                navController.navigate(Routes.DICTATION)
            }
            Spacer(Modifier.height(10.dp))
            LabCard("أكمل الآية", "اختر الكلمة الناقصة من الآية", Icons.Outlined.TextFields, Emerald) {
                navController.navigate(Routes.COMPLETE_VERSE)
            }
            Spacer(Modifier.height(10.dp))
            LabCard("ترتيب الكلمات", "أعد ترتيب كلمات الآية", Icons.Outlined.Reorder, Gold) {
                navController.navigate(Routes.WORD_ORDER)
            }
            Spacer(Modifier.height(10.dp))
            LabCard("سجل تلاوتك", "سجل صوتك وقارنه بتلاوة القارئ", Icons.Outlined.Mic, Teal) {
                navController.navigate(Routes.RECITATION)
            }

            Spacer(Modifier.height(20.dp))
            RoundedCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("ملاحظة صريحة", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "التطبيق لا يصحح النطق أو التجويد تلقائياً. مقارنة تسجيلك بتلاوة القارئ أداة تدريب للسمع فقط، وليست حكماً على صحة التلاوة.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun LabCard(title: String, subtitle: String, icon: ImageVector, tint: Color, onClick: () -> Unit) {
    RoundedCard(modifier = Modifier.fillMaxWidth(), onClick = onClick) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconBadge(icon, tint)
            Spacer(Modifier.height(0.dp))
            Column(modifier = Modifier.weight(1f).padding(start = 14.dp)) {
                Text(title, style = MaterialTheme.typography.titleMedium)
                Text(subtitle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}
