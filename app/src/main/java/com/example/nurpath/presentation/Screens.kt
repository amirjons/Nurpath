package com.example.nurpath.presentation

sealed class Screen(val route: String) {
    object Home : Screen("home_screen")      // Главная
    object Learning : Screen("learning_screen") // Обучение
    object Prayer : Screen("prayer_screen")     // Намаз
    object Tasbih : Screen("tasbih_screen")
    object Qibla : Screen("qibla_screen")
    object Names : Screen("names_screen")
    object Settings : Screen("settings_screen")
    object Quran : Screen("quran_screen")
    object Calendar : Screen("calendar_screen")
    object DuaCategories : Screen("dua_categories")
    object DuaList : Screen("dua_list")
    object Halal : Screen("halal_screen")
    object Tracker : Screen("tracker_screen")
    object Quiz : Screen("quiz_screen")
    object Leaderboard : Screen("leaderboard_screen")
    object Mood : Screen("mood_screen")
    // В вашем sealed class Screen или объекте Routes
    object Chat : Screen("chat_screen")
}