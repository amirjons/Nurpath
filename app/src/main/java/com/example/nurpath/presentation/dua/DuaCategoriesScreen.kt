package com.example.nurpath.presentation.dua

import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForwardIos
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import com.example.nurpath.data.DuaRepository
import com.example.nurpath.data.SettingsManager // <-- Добавлен импорт
import com.example.nurpath.presentation.home.AnimatedBackground
import com.example.nurpath.presentation.home.FloatingParticles

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DuaCategoriesScreen(
    onBackClick: () -> Unit,
    onCategoryClick: (Int, String) -> Unit // Передаем ID и Название
) {
    val context = LocalContext.current
    val categories = DuaRepository.categories

    // --- ИСПРАВЛЕНИЕ: Подключаем настройки темы ---
    val settingsManager = remember { SettingsManager(context) }
    val settings by settingsManager.settingsFlow.collectAsState(initial = null)

    val isSystemDark = isSystemInDarkTheme()
    val isDark = settings?.isDarkTheme ?: isSystemDark
    // ---------------------------------------------

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Крепость мусульманина", color = if (isDark) Color.White else Color.Black) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Назад", tint = if (isDark) Color.White else Color.Black)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
            )
        },
        containerColor = if (isDark) Color.Transparent else Color(0xFFF5F5F5)
    ) { padding ->

        Box(modifier = Modifier.fillMaxSize()) {
            // ФОН
            if (isDark) {
                AnimatedBackground()
                FloatingParticles()
            }

            LazyColumn(modifier = Modifier.padding(padding)) {
                items(categories) { category ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                            .clickable { onCategoryClick(category.id, category.title) },
                        colors = CardDefaults.cardColors(
                            containerColor = if (isDark) MaterialTheme.colorScheme.surface.copy(alpha = 0.8f) else Color.White
                        ),
                        elevation = CardDefaults.cardElevation(if (isDark) 0.dp else 2.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(20.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = category.title,
                                style = MaterialTheme.typography.titleMedium,
                                fontFamily = FontFamily.Serif, // Красивый шрифт
                                fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                                modifier = Modifier.weight(1f),
                                color = if (isDark) Color.White else Color.Black
                            )
                            Icon(
                                Icons.AutoMirrored.Filled.ArrowForwardIos,
                                null,
                                modifier = Modifier.size(16.dp),
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        }
    }
}