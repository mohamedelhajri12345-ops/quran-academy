package com.hajr.quranacademy.ui.screens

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
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.DeleteForever
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Logout
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.hajr.quranacademy.data.AppContainer
import com.hajr.quranacademy.data.model.UserProfile
import com.hajr.quranacademy.ui.components.IconBadge
import com.hajr.quranacademy.ui.components.RoundedCard
import com.hajr.quranacademy.ui.theme.Emerald
import com.hajr.quranacademy.ui.theme.Gold
import kotlinx.coroutines.launch

@Composable
fun AccountScreen(container: AppContainer, navController: NavController) {
    val profile by remember { container.progressStore.profile }.collectAsState(initial = UserProfile())
    val dark by remember { container.progressStore.darkTheme }.collectAsState(initial = false)
    val scope = rememberCoroutineScope()

    var name by remember(profile.name) { mutableStateOf(profile.name) }
    var email by remember(profile.email) { mutableStateOf(profile.email) }
    var goal by remember(profile.dailyGoalAyahs) { mutableStateOf(profile.dailyGoalAyahs.toString()) }
    var showDelete by remember { mutableStateOf(false) }
    var savedMessage by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(bottom = 26.dp)
    ) {
        Spacer(Modifier.height(18.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconBadge(Icons.Outlined.Person, Gold)
            Spacer(Modifier.height(0.dp))
            Column(modifier = Modifier.padding(start = 14.dp)) {
                Text(profile.name.ifBlank { "مستخدم جديد" }, style = MaterialTheme.typography.titleLarge)
                Text(
                    if (profile.email.isBlank()) "لم تُضف بريداً بعد" else profile.email,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Spacer(Modifier.height(18.dp))
        Text("الملف الشخصي", style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("الاسم") },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            singleLine = true
        )
        Spacer(Modifier.height(10.dp))
        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text("البريد الإلكتروني") },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            singleLine = true
        )
        Spacer(Modifier.height(10.dp))
        OutlinedTextField(
            value = goal,
            onValueChange = { goal = it.filter { ch -> ch.isDigit() } },
            label = { Text("الهدف اليومي (عدد الآيات)") },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            singleLine = true
        )
        Spacer(Modifier.height(12.dp))
        Button(
            onClick = {
                scope.launch {
                    container.progressStore.saveProfile(name.trim(), email.trim())
                    container.progressStore.setDailyGoal(goal.toIntOrNull() ?: 5)
                    savedMessage = "تم الحفظ"
                }
            },
            colors = ButtonDefaults.buttonColors(containerColor = Emerald),
            modifier = Modifier.fillMaxWidth()
        ) { Text("حفظ التغييرات") }
        if (savedMessage.isNotBlank()) {
            Spacer(Modifier.height(8.dp))
            Text(savedMessage, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
        }

        Spacer(Modifier.height(20.dp))
        Text("الإعدادات", style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(8.dp))
        RoundedCard(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Outlined.DarkMode, contentDescription = null, tint = Emerald)
                Text("الوضع الليلي", modifier = Modifier.weight(1f).padding(start = 12.dp))
                Switch(
                    checked = dark,
                    onCheckedChange = { scope.launch { container.progressStore.setDarkTheme(it) } }
                )
            }
        }

        Spacer(Modifier.height(20.dp))
        Text("الخصوصية والبيانات", style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(8.dp))
        RoundedCard(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.Lock, contentDescription = null, tint = Emerald)
                    Text(
                        "تقدمك محفوظ على جهازك فقط. لا يُرسل أي شيء إلى خادم في هذه النسخة.",
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(start = 12.dp)
                    )
                }
                Spacer(Modifier.height(12.dp))
                Button(
                    onClick = { showDelete = true },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Outlined.DeleteForever, contentDescription = null)
                    Text("  حذف الحساب والبيانات")
                }
            }
        }

        Spacer(Modifier.height(20.dp))
        RoundedCard(modifier = Modifier.fillMaxWidth()) {
            Row(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Outlined.Info, contentDescription = null, tint = Gold)
                Column(modifier = Modifier.padding(start = 12.dp)) {
                    Text("أكاديمية القرآن", style = MaterialTheme.typography.titleMedium)
                    Text(
                        "الإصدار 1.0.0 · النص العثماني المعتمد · بلا إعلانات",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        Spacer(Modifier.height(20.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Outlined.Logout, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(
                "لا يوجد تسجيل خروج لأن الحساب محلي. يمكنك حذف البيانات في أي وقت.",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(start = 10.dp)
            )
        }
    }

    if (showDelete) {
        AlertDialog(
            onDismissRequest = { showDelete = false },
            title = { Text("حذف الحساب والبيانات") },
            text = { Text("سيتم حذف الاسم والبريد والتقدم والمحفوظات والتسجيلات من هذا الجهاز نهائياً. لا يمكن التراجع.") },
            confirmButton = {
                TextButton(onClick = {
                    scope.launch {
                        container.progressStore.saveProfile("", "")
                        container.progressStore.setDailyGoal(5)
                        showDelete = false
                        savedMessage = "تم حذف البيانات"
                    }
                }) { Text("حذف") }
            },
            dismissButton = { TextButton(onClick = { showDelete = false }) { Text("إلغاء") } }
        )
    }
}
