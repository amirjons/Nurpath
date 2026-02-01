package com.example.nurpath.presentation.settings

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LocationCity
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.nurpath.data.SettingsManager
import kotlinx.coroutines.launch
import androidx.compose.material.icons.filled.AccessTime

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    onBackClick: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope() // Для запуска сохранения
    val settingsManager = remember { SettingsManager(context) }

    // Считываем текущие настройки (подписываемся на изменения)
    val settings by settingsManager.settingsFlow.collectAsState(initial = null)

    // Состояния для диалога выбора города
    var showCityDialog by remember { mutableStateOf(false) }

    // Список городов (Для MVP хардкодим. Потом можно сделать поиск)
    val cities = listOf(
        Triple("Москва", 55.7558, 37.6173),
        Triple("Казань", 55.7887, 49.1221),
        Triple("Махачкала", 42.9831, 47.5046),
        Triple("Грозный", 43.3169, 45.6985),
        Triple("Уфа", 54.7388, 55.9721),
        Triple("Санкт-Петербург", 59.9343, 30.3351),
        Triple("Ташкент", 41.2995, 69.2401),
        Triple("Алматы", 43.2220, 76.8512),
        Triple("Бишкек", 42.8746, 74.5698),
        Triple("Душанбе", 38.5598, 68.7870),
        Triple("Астана", 51.1694, 71.4491)
    )

    // Если настройки еще не загрузились, показываем крутилку
    if (settings == null) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
        return
    }

    // Диалог выбора города
    if (showCityDialog) {
        AlertDialog(
            onDismissRequest = { showCityDialog = false },
            title = { Text("Выберите город") },
            text = {
                LazyColumn(modifier = Modifier.height(300.dp)) {
                    items(cities) { city ->
                        ListItem(
                            headlineContent = { Text(city.first) },
                            modifier = Modifier.clickable {
                                // СОХРАНЯЕМ ВЫБРАННЫЙ ГОРОД
                                scope.launch {
                                    settingsManager.saveLocation(city.first, city.second, city.third)
                                    showCityDialog = false
                                }
                            }
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showCityDialog = false }) { Text("Отмена") }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Настройки") },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Назад")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .padding(16.dp)
        ) {
            SettingsSectionTitle("Основные")

            // 1. Местоположение
            SettingsItem(
                title = "Местоположение",
                subtitle = settings!!.cityName, // Берем из сохраненных
                icon = Icons.Default.LocationCity,
                onClick = { showCityDialog = true }
            )

            HorizontalDivider()

            // 2. Темная тема
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(72.dp)
                    .clickable {
                        // Меняем тему при клике на строку
                        scope.launch { settingsManager.saveTheme(!settings!!.isDarkTheme) }
                    }
                    .padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.DarkMode, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.width(16.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = "Темная тема", fontWeight = FontWeight.SemiBold)
                    Text(text = "Переключить оформление", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                // Свитч меняет сохраненное значение
                Switch(
                    checked = settings!!.isDarkTheme,
                    onCheckedChange = { isChecked ->
                        scope.launch { settingsManager.saveTheme(isChecked) }
                    }
                )
            }

            HorizontalDivider()

            // Пункт 3: Ханафитский мазхаб
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(72.dp)
                    .clickable {
                        scope.launch { settingsManager.saveMadhab(!settings!!.isHanafi) }
                    }
                    .padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Иконка часов или молитвы
                Icon(Icons.Default.AccessTime, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.width(16.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = "Аср по Ханафи", fontWeight = FontWeight.SemiBold)
                    Text(text = "Позднее время Асра", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Switch(
                    checked = settings!!.isHanafi,
                    onCheckedChange = { isChecked ->
                        scope.launch { settingsManager.saveMadhab(isChecked) }
                    }
                )
            }

            Spacer(modifier = Modifier.height(24.dp))
            SettingsSectionTitle("О приложении")
            Text("Версия 1.0.0", modifier = Modifier.padding(start = 8.dp), color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

// (Вспомогательные функции SettingsSectionTitle и SettingsItem оставь те же, что были)
@Composable
fun SettingsSectionTitle(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.primary,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.padding(vertical = 8.dp, horizontal = 8.dp)
    )
}

@Composable
fun SettingsItem(
    title: String,
    subtitle: String,
    icon: ImageVector,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(72.dp)
            .clickable { onClick() }
            .padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
        Spacer(modifier = Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, fontWeight = FontWeight.SemiBold)
            Text(text = subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}