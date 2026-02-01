package com.example.nurpath

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import com.example.nurpath.data.SettingsManager
import com.example.nurpath.presentation.AppNavigation
import com.example.nurpath.ui.theme.NurPathTheme
import kotlinx.coroutines.launch
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {

        installSplashScreen()

        super.onCreate(savedInstanceState)

        val settingsManager = SettingsManager(applicationContext)

        setContent {
            val settings by settingsManager.settingsFlow.collectAsState(initial = null)
            val isDark = settings?.isDarkTheme ?: isSystemInDarkTheme()

            // Пока настройки грузятся, можно показать пустой экран или Splash
            if (settings == null) return@setContent

            NurPathTheme(darkTheme = isDark) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    // --- ГЛАВНАЯ ЛОГИКА ---
                    if (settings!!.isFirstLaunch) {
                        // Показываем Онбординг
                        com.example.nurpath.presentation.onboarding.OnboardingScreen(
                            onFinish = {
                                // Когда нажали "Начать", сохраняем, что онбординг пройден
                                kotlinx.coroutines.GlobalScope.launch {
                                    settingsManager.setFirstLaunchCompleted()
                                }
                            }
                        )
                    } else {
                        // Показываем Приложение
                        AppNavigation()
                    }
                }
            }
        }
    }
}