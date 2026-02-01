package com.example.nurpath.presentation

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.nurpath.presentation.detail.LessonDetailScreen // Импорт нового экрана
import com.example.nurpath.presentation.home.HomeScreen
import com.example.nurpath.presentation.learning.LearningScreen
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import com.example.nurpath.data.LearningPathRepository
import com.example.nurpath.presentation.chat.ChatScreen
import com.example.nurpath.presentation.learning.LeaderboardScreen
import kotlinx.coroutines.launch

@RequiresApi(Build.VERSION_CODES.S)
@Composable
fun AppNavigation() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Screen.Home.route
    ) {
        // 1. Главная
        composable(route = Screen.Home.route) {
            HomeScreen(
                onNavigateToLearning = {
                    navController.navigate(Screen.Learning.route)
                },
                onNavigateToTasbih = { navController.navigate(Screen.Tasbih.route) },
                onNavigateToQibla = {navController.navigate(Screen.Qibla.route)},
                onNavigateToNames = { navController.navigate(Screen.Names.route) },
                onNavigateToSettings = {navController.navigate(Screen.Settings.route)},
                onNavigateToQuran = { navController.navigate(Screen.Quran.route) },
                onNavigateToCalendar = {navController.navigate(Screen.Calendar.route)},
                onNavigateToDua = {navController.navigate(Screen.DuaCategories.route)},
                onNavigateToHalal = { navController.navigate(Screen.Halal.route) },
                onNavigateToTracker = {navController.navigate(Screen.Tracker.route)},
                onNavigateToMood = { navController.navigate(Screen.Mood.route) },
                onNavigateToChat = { navController.navigate("chat_screen") }
            )
        }

        // 2. Список уроков
        composable(route = Screen.Learning.route) {
            LearningScreen(
                onLessonClick = { lessonId ->
                    // ПЕРЕХОДИМ НА ДЕТАЛИ: добавляем ID к маршруту
                    // Пример: "lesson_detail/3"
                    navController.navigate("lesson_detail/$lessonId")
                }
            )
        }

        // 3. Детали урока (НОВЫЙ БЛОК)
        composable(
            route = "lesson_detail/{lessonId}", // {lessonId} - это переменная
            arguments = listOf(navArgument("lessonId") { type = NavType.IntType }) // Говорим, что это число
        ) { backStackEntry ->
            // Получаем ID из маршрута
            val id = backStackEntry.arguments?.getInt("lessonId") ?: 0

            // Открываем экран
            LessonDetailScreen(
                lessonId = id,
                onBackClick = { navController.popBackStack() },
                onStartQuiz = { id -> navController.navigate("quiz_screen/$id") } // Кнопка Назад
            )
        }

        // 2. Добавь экран Теста
        composable(
            route = "quiz_screen/{lessonId}",
            arguments = listOf(navArgument("lessonId") { type = NavType.IntType })
        ) { entry ->
            val id = entry.arguments?.getInt("lessonId") ?: 1
            val context = LocalContext.current
            val pathRepository = remember { LearningPathRepository(context) }
            val scope = rememberCoroutineScope()

            com.example.nurpath.presentation.learning.QuizScreen(
                lessonId = id,
                onClose = { navController.popBackStack() },
                onQuizFinished = { isWin, score ->
                    if (isWin) {
                        scope.launch {
                            // Если выиграл - открываем следующий урок!
                            pathRepository.completeLesson(id)
                            navController.popBackStack() // Возврат в меню
                            navController.popBackStack() // Возврат из урока
                        }
                    } else {
                        // Если проиграл - просто закрываем тест (можно переиграть)
                        navController.popBackStack()
                    }
                }
            )
        }

// 3. Добавь экран Лидеров (кнопку для него можно добавить в меню Home или Learning)
        composable(Screen.Leaderboard.route) {
            LeaderboardScreen(onBackClick = { navController.popBackStack() })
        }

        // Экран 4: Тасбих
        composable(route = Screen.Tasbih.route) {
            com.example.nurpath.presentation.tasbih.TasbihScreen(
                onBackClick = { navController.popBackStack() }
            )
        }

        // Экран 5: Кибла
        composable(route = Screen.Qibla.route) {
            com.example.nurpath.presentation.qibla.QiblaScreen(
                onBackClick = { navController.popBackStack() }
            )
        }

        // Экран 6: Имена Аллаха
        composable(route = Screen.Names.route) {
            com.example.nurpath.presentation.names.NamesScreen(
                onBackClick = { navController.popBackStack() }
            )
        }

        // Экран 7: Настройки
        composable(route = Screen.Settings.route) {
            com.example.nurpath.presentation.settings.SettingsScreen(
                onBackClick = { navController.popBackStack() }
            )
        }

        // 8. Экран со списком Сур
        composable(route = Screen.Quran.route) {
            com.example.nurpath.presentation.quran.list.SurahListScreen(
                onSurahClick = { surahId, verseIndex -> // <-- Принимаем теперь два параметра
                    navController.navigate("surah_detail/$surahId/$verseIndex") // <-- Передаем индекс
                },
                onBackClick = { navController.popBackStack() }
            )
        }

        // 9. Экран с Аятами
        composable(
            // Добавили /{scrollIndex}
            route = "surah_detail/{surahId}/{scrollIndex}",
            arguments = listOf(
                navArgument("surahId") { type = NavType.IntType },
                navArgument("scrollIndex") { type = NavType.IntType } // <-- Новый аргумент
            )
        ) { backStackEntry ->
            val id = backStackEntry.arguments?.getInt("surahId") ?: 1
            val scrollIndex = backStackEntry.arguments?.getInt("scrollIndex") ?: 0 // <-- Получаем индекс

            com.example.nurpath.presentation.quran.detail.QuranPagerScreen(
                initialSurahId = id,
                initialAyahIndex = scrollIndex,
                navController = navController
            )
        }

        // Замени старый блок рамадана на этот:
        composable(route = Screen.Calendar.route) {
            // У нас minSdk 26, так что проверка версии не обязательна, но для чистоты:
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                com.example.nurpath.presentation.calendar.IslamicCalendarScreen(
                    onBackClick = { navController.popBackStack() }
                )
            }
        }

        // Категории Дуа
        composable(route = Screen.DuaCategories.route) {
            com.example.nurpath.presentation.dua.DuaCategoriesScreen(
                onBackClick = { navController.popBackStack() },
                onCategoryClick = { id, title ->
                    navController.navigate("dua_list/$id/$title")
                }
            )
        }

        // Список Дуа
        composable(
            route = "dua_list/{catId}/{catTitle}",
            arguments = listOf(
                navArgument("catId") { type = NavType.IntType },
                navArgument("catTitle") { type = NavType.StringType }
            )
        ) { entry ->
            val id = entry.arguments?.getInt("catId") ?: 0
            val title = entry.arguments?.getString("catTitle") ?: "Дуа"

            com.example.nurpath.presentation.dua.DuaListScreen(
                categoryId = id,
                categoryTitle = title,
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(route = Screen.Halal.route) {
            com.example.nurpath.presentation.halal.HalalPlacesScreen(
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(route = Screen.Tracker.route) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                com.example.nurpath.presentation.tracker.TrackerScreen(
                    onBackClick = { navController.popBackStack() },
                    onNavigateToQuran = { navController.navigate(Screen.Quran.route) }, // <-- НОВОЕ
                    onNavigateToTasbih = { navController.navigate(Screen.Tasbih.route) } // <-- НОВОЕ
                )
            }
        }

        composable(route = Screen.Mood.route) {
            com.example.nurpath.presentation.mood.MoodScreen(
                onBackClick = { navController.popBackStack() } // Кнопка "Назад" вернет в меню
            )
        }

        composable("chat_screen") {
            ChatScreen(onBackClick = { navController.popBackStack() })
        }
    }
}