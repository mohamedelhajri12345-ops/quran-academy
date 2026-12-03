package com.hajr.quranacademy.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.hajr.quranacademy.data.AppContainer
import com.hajr.quranacademy.data.model.UserProfile
import com.hajr.quranacademy.ui.navigation.Routes
import com.hajr.quranacademy.ui.navigation.Tab
import com.hajr.quranacademy.ui.screens.AcademyScreen
import com.hajr.quranacademy.ui.screens.AccountScreen
import com.hajr.quranacademy.ui.screens.CompleteVerseScreen
import com.hajr.quranacademy.ui.screens.DictationScreen
import com.hajr.quranacademy.ui.screens.HomeScreen
import com.hajr.quranacademy.ui.screens.OnboardingScreen
import com.hajr.quranacademy.ui.screens.LabScreen
import com.hajr.quranacademy.ui.screens.LearningScreen
import com.hajr.quranacademy.ui.screens.LessonScreen
import com.hajr.quranacademy.ui.screens.ListeningScreen
import com.hajr.quranacademy.ui.screens.MemorizationScreen
import com.hajr.quranacademy.ui.screens.MushafScreen
import com.hajr.quranacademy.ui.screens.QuizScreen
import com.hajr.quranacademy.ui.screens.ReaderScreen
import com.hajr.quranacademy.ui.screens.RecitationScreen
import com.hajr.quranacademy.ui.screens.UnderstandingScreen
import com.hajr.quranacademy.ui.screens.WordOrderScreen
import com.hajr.quranacademy.ui.screens.WritingLabScreen

@Composable
fun QuranAcademyRoot(container: AppContainer) {
    val profile by container.progressStore.profile.collectAsState(initial = UserProfile())
    if (!profile.onboarded && !OnboardingGate.forceCompleted) {
        OnboardingScreen(container)
        return
    }

    val navController = rememberNavController()
    val backStack by navController.currentBackStackEntryAsState()
    val currentRoute = backStack?.destination?.route
    val showBar = Tab.items.any { it.route == currentRoute }

    Scaffold(
        bottomBar = {
            if (showBar) {
                NavigationBar(containerColor = androidx.compose.material3.MaterialTheme.colorScheme.surface) {
                    Tab.items.forEach { tab ->
                        NavigationBarItem(
                            selected = currentRoute == tab.route,
                            onClick = {
                                navController.navigate(tab.route) {
                                    popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(tab.icon, contentDescription = tab.label) },
                            label = { Text(tab.label) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = androidx.compose.material3.MaterialTheme.colorScheme.primary,
                                selectedTextColor = androidx.compose.material3.MaterialTheme.colorScheme.primary,
                                indicatorColor = androidx.compose.material3.MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
                                unselectedIconColor = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant,
                                unselectedTextColor = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        )
                    }
                }
            }
        }
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = Tab.Home.route,
            modifier = Modifier.padding(padding)
        ) {
            composable(Tab.Home.route) { HomeScreen(container, navController) }
            composable(Tab.Academy.route) { AcademyScreen(container, navController) }
            composable(Tab.Mushaf.route) { MushafScreen(container, navController) }
            composable(Tab.Learning.route) { LearningScreen(container, navController) }
            composable(Tab.Account.route) { AccountScreen(container, navController) }

            composable(
                route = Routes.LESSON,
                arguments = listOf(
                    navArgument("track") { type = NavType.StringType },
                    navArgument("lessonId") { type = NavType.StringType }
                )
            ) { entry ->
                LessonScreen(
                    container = container,
                    navController = navController,
                    track = entry.arguments?.getString("track").orEmpty(),
                    lessonId = entry.arguments?.getString("lessonId").orEmpty()
                )
            }

            composable(
                route = Routes.READER,
                arguments = listOf(
                    navArgument("surah") { type = NavType.IntType },
                    navArgument("ayah") { type = NavType.IntType; defaultValue = 1 }
                )
            ) { entry ->
                ReaderScreen(
                    container = container,
                    navController = navController,
                    surahNumber = entry.arguments?.getInt("surah") ?: 1,
                    startAyah = entry.arguments?.getInt("ayah") ?: 1
                )
            }

            composable(Routes.LISTENING) { ListeningScreen(container, navController) }
            composable(Routes.MEMORIZATION) { MemorizationScreen(container, navController) }
            composable(Routes.LAB) { LabScreen(container, navController) }
            composable(Routes.WRITING_LAB) { WritingLabScreen(container, navController) }
            composable(Routes.DICTATION) { DictationScreen(container, navController) }
            composable(Routes.COMPLETE_VERSE) { CompleteVerseScreen(container, navController) }
            composable(Routes.WORD_ORDER) { WordOrderScreen(container, navController) }
            composable(Routes.RECITATION) { RecitationScreen(container, navController) }
            composable(Routes.UNDERSTANDING) { UnderstandingScreen(container, navController) }

            composable(
                route = Routes.QUIZ,
                arguments = listOf(navArgument("track") { type = NavType.StringType })
            ) { entry ->
                QuizScreen(
                    container = container,
                    navController = navController,
                    track = entry.arguments?.getString("track").orEmpty()
                )
            }
        }
    }
}
