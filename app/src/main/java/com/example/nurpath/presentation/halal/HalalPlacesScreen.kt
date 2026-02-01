package com.example.nurpath.presentation.halal

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColor
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Mosque
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.nurpath.data.HalalRepository
import com.example.nurpath.data.SettingsManager // <-- ВАЖНЫЙ ИМПОРТ
import com.example.nurpath.domain.model.HalalPlace
import com.example.nurpath.domain.model.PlaceType
import kotlin.math.roundToInt
import kotlin.random.Random

// Цвета для Халяль Гида
val HalalOrange = Color(0xFFE65100)
val HalalGreen = Color(0xFF2E7D32)
val DeepDarkBg = Color(0xFF0F1724)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HalalPlacesScreen(
    onBackClick: () -> Unit
) {
    val context = LocalContext.current

    // --- ИСПРАВЛЕНИЕ: ПОДКЛЮЧАЕМ НАСТРОЙКИ ---
    val settingsManager = remember { SettingsManager(context) }
    val settings by settingsManager.settingsFlow.collectAsState(initial = null)

    // Определяем тему: Либо системная, либо принудительная из настроек
    val isSystemDark = isSystemInDarkTheme()
    val isDark = settings?.isDarkTheme ?: isSystemDark
    // ------------------------------------------

    // Данные
    val cities = remember { HalalRepository.getCities() }
    var selectedCity by remember { mutableStateOf(cities.firstOrNull() ?: "Москва") }
    var selectedType by remember { mutableStateOf(PlaceType.FOOD) }

    // Фильтрация
    val filteredPlaces = remember(selectedCity, selectedType) {
        HalalRepository.places.filter { it.city == selectedCity && it.category == selectedType }
    }

    fun openMap(place: HalalPlace) {
        val uri = Uri.parse("geo:${place.lat},${place.lon}?q=${place.lat},${place.lon}(${place.name})")
        val intent = Intent(Intent.ACTION_VIEW, uri)
        try {
            context.startActivity(intent)
        } catch (e: Exception) {
            val webIntent = Intent(Intent.ACTION_VIEW, Uri.parse("https://yandex.ru/maps/?pt=${place.lon},${place.lat}&z=15&l=map"))
            context.startActivity(webIntent)
        }
    }

    // Цвета текста в зависимости от темы
    val textColor = if (isDark) Color.White else Color.Black
    val iconColor = if (isDark) Color.White else Color.Black

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Халяль Гид", color = textColor) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Назад", tint = iconColor)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
            )
        },
        containerColor = if (isDark) DeepDarkBg else Color(0xFFF5F5F5) // Фон Scaffold меняется
    ) { innerPadding ->

        Box(modifier = Modifier.fillMaxSize()) {

            // --- УМНЫЙ ФОН ---
            if (isDark) {
                // В темной теме - красивая анимация
                HalalAnimatedBackground()
            }
            // В светлой теме - просто чистый цвет (уже задан в Scaffold)

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {

                // --- 1. ВЫБОР ГОРОДА ---
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(cities) { city ->
                        HalalFilterChip(
                            label = city,
                            selected = (city == selectedCity),
                            onClick = { selectedCity = city },
                            isDark = isDark // Передаем актуальную тему
                        )
                    }
                }

                // --- 2. ВЫБОР ТИПА ---
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (isDark) Color.White.copy(alpha = 0.1f) else Color.White)
                        .padding(4.dp)
                ) {
                    TypeButton(
                        text = "Заведения",
                        icon = Icons.Default.Restaurant,
                        isSelected = selectedType == PlaceType.FOOD,
                        modifier = Modifier.weight(1f),
                        isDark = isDark, // Передаем актуальную тему
                        onClick = { selectedType = PlaceType.FOOD }
                    )
                    TypeButton(
                        text = "Мечети",
                        icon = Icons.Default.Mosque,
                        isSelected = selectedType == PlaceType.MOSQUE,
                        modifier = Modifier.weight(1f),
                        isDark = isDark, // Передаем актуальную тему
                        onClick = { selectedType = PlaceType.MOSQUE }
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                // --- 3. СПИСОК МЕСТ ---
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    if (filteredPlaces.isEmpty()) {
                        item {
                            Box(modifier = Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                                Text(
                                    text = "В этом разделе пока пусто.",
                                    color = if (isDark) Color.Gray else Color.DarkGray
                                )
                            }
                        }
                    }

                    items(filteredPlaces) { place ->
                        HalalPlaceItem(
                            place = place,
                            isDark = isDark, // Передаем актуальную тему
                            onMapClick = { openMap(place) }
                        )
                    }
                }
            }
        }
    }
}

// --- КОМПОНЕНТЫ ДИЗАЙНА ---

@Composable
fun HalalAnimatedBackground() {
    val infiniteTransition = rememberInfiniteTransition(label = "bg")
    val offset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(20000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "offset"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF1A237E).copy(alpha = 0.4f), // Темно-синий
                        DeepDarkBg,
                        Color(0xFF004D40).copy(alpha = 0.4f)  // Темно-зеленый
                    ),
                    startY = offset * 1000,
                    endY = offset * 2000 + 1000
                )
            )
    )
}

@Composable
fun HalalFilterChip(label: String, selected: Boolean, onClick: () -> Unit, isDark: Boolean) {
    val backgroundColor = if (selected) {
        if (isDark) HalalGreen else HalalOrange
    } else {
        if (isDark) Color.White.copy(alpha = 0.1f) else Color.White
    }

    val contentColor = if (selected) {
        Color.White
    } else {
        if (isDark) Color.White else Color.Black
    }

    Box(
        modifier = Modifier
            .height(36.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(backgroundColor)
            .clickable { onClick() }
            .padding(horizontal = 16.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(text = label, color = contentColor, fontWeight = if(selected) FontWeight.Bold else FontWeight.Normal)
    }
}

@Composable
fun TypeButton(
    text: String,
    icon: ImageVector,
    isSelected: Boolean,
    modifier: Modifier = Modifier,
    isDark: Boolean,
    onClick: () -> Unit
) {
    val activeColor = if (isDark) HalalGreen else HalalOrange
    val inactiveColor = if (isDark) Color.White else Color.Black

    val bgColor by animateColorAsState(
        targetValue = if (isSelected) activeColor else Color.Transparent,
        label = "bg"
    )

    val contentColor by animateColorAsState(
        targetValue = if (isSelected) Color.White else inactiveColor,
        label = "content"
    )

    Box(modifier = modifier
        .height(40.dp)
        .clip(RoundedCornerShape(8.dp))
        .background(bgColor)
        .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(imageVector = icon, contentDescription = null, tint = contentColor, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text(text = text, fontWeight = FontWeight.SemiBold, color = contentColor)
        }
    }
}

@Composable
fun HalalPlaceItem(place: HalalPlace, isDark: Boolean, onMapClick: () -> Unit) {
    val cardBg = if (isDark) Color(0xFF1E293B) else Color.White
    val titleColor = if (isDark) Color.White else Color.Black
    val descColor = if (isDark) Color.Gray else Color.DarkGray
    val accentColor = if (place.category == PlaceType.MOSQUE) HalalGreen else HalalOrange

    Card(
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(if (isDark) 4.dp else 2.dp),
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = cardBg)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = place.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = titleColor
                    )
                    Spacer(modifier = Modifier.height(4.dp))

                    // Тип заведения (шильдик)
                    Surface(
                        color = accentColor.copy(alpha = 0.15f),
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = if (place.category == PlaceType.MOSQUE) "Мечеть" else "Еда",
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                            style = MaterialTheme.typography.labelSmall,
                            color = accentColor
                        )
                    }
                }

                // Иконка категории
                Icon(
                    imageVector = if (place.category == PlaceType.MOSQUE) Icons.Default.Mosque else Icons.Default.Restaurant,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(24.dp)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Адрес
            Row(verticalAlignment = Alignment.Top) {
                Icon(Icons.Default.LocationOn, null, tint = descColor, modifier = Modifier.size(16.dp).padding(top = 2.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(place.address, style = MaterialTheme.typography.bodyMedium, color = titleColor.copy(alpha = 0.9f))
            }

            Spacer(modifier = Modifier.height(8.dp))
            Text(place.description, style = MaterialTheme.typography.bodySmall, color = descColor)

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = onMapClick,
                modifier = Modifier.fillMaxWidth().height(44.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = accentColor)
            ) {
                Icon(Icons.Default.Map, null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Показать на карте")
            }
        }
    }
}