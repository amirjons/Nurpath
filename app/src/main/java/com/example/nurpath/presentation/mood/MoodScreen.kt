package com.example.nurpath.presentation.mood

import androidx.compose.animation.*
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.nurpath.data.MoodItem
import com.example.nurpath.data.MoodRepository
import com.example.nurpath.data.VerseData
import com.example.nurpath.presentation.home.AnimatedBackground
import com.example.nurpath.presentation.home.FloatingParticles
import com.example.nurpath.data.SettingsManager

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MoodScreen(onBackClick: () -> Unit) {
    val moods = MoodRepository.moods
    val context = LocalContext.current

    val settingsManager = remember { SettingsManager(context) }
    val settings by settingsManager.settingsFlow.collectAsState(initial = null)

    val isSystemDark = isSystemInDarkTheme()
    val isDark = settings?.isDarkTheme ?: isSystemDark

    // Состояние для выбранной эмоции
    var selectedMood by remember { mutableStateOf<MoodItem?>(null) }
    // Состояние для конкретного случайного аята
    var selectedVerse by remember { mutableStateOf<VerseData?>(null) }

    // Анимация появления
    var isVisible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { isVisible = true }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Аптечка для души",
                        color = if (isDark) Color.White else Color.Black,
                        fontFamily = FontFamily.Serif, // Красивый шрифт
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Назад", tint = if (isDark) Color.White else Color.Black)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
            )
        },
        containerColor = if (isDark) Color.Transparent else Color(0xFFF5F5F5)
    ) { innerPadding ->

        Box(modifier = Modifier.fillMaxSize()) {
            // ФОН
            if (isDark) {
                AnimatedBackground()
                FloatingParticles()
            }

            Column(
                modifier = Modifier
                    .padding(innerPadding)
                    .fillMaxSize()
                    .padding(16.dp)
            ) {
                Text(
                    text = "Как вы себя чувствуете?",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.ExtraBold,
                    fontFamily = FontFamily.Serif, // Красивый шрифт
                    color = if (isDark) Color.White else Color.Black
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Выберите состояние, чтобы найти исцеление в Словах Аллаха.",
                    style = MaterialTheme.typography.bodyMedium,
                    fontSize = 16.sp,
                    color = if (isDark) Color.White.copy(alpha = 0.7f) else Color.Gray
                )
                Spacer(modifier = Modifier.height(24.dp))

                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    itemsIndexed(moods) { index, mood ->
                        AnimatedVisibility(
                            visible = isVisible,
                            enter = slideInVertically(
                                animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                                initialOffsetY = { it / 2 }
                            ) + fadeIn(animationSpec = tween(500, delayMillis = index * 50))
                        ) {
                            MoodCard(mood, isDark) {
                                // --- ЛОГИКА РАНДОМА ---
                                if (mood.verses.isNotEmpty()) {
                                    selectedVerse = mood.verses.random() // Выбираем случайный аят
                                    selectedMood = mood
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Диалог с лекарством
    if (selectedMood != null && selectedVerse != null) {
        RemedyDialog(
            mood = selectedMood!!,
            verse = selectedVerse!!,
            onDismiss = {
                selectedMood = null
                selectedVerse = null
            }
        )
    }
}

@Composable
fun MoodCard(mood: MoodItem, isDark: Boolean, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(120.dp) // Чуть выше для красоты
            .clickable { onClick() },
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isDark) mood.color.copy(alpha = 0.15f) else Color.White
        ),
        elevation = CardDefaults.cardElevation(if (isDark) 0.dp else 4.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = mood.emoji, fontSize = 40.sp) // Эмодзи покрупнее
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = mood.title,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Serif, // Красивый шрифт
                fontSize = 18.sp,
                color = if (isDark) Color.White else Color.Black
            )
        }
    }
}

@Composable
fun RemedyDialog(
    mood: MoodItem,
    verse: VerseData,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Альхамдулиллях", fontWeight = FontWeight.Bold)
            }
        },
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(mood.emoji, fontSize = 28.sp)
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = mood.title,
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Bold
                )
            }
        },
        text = {
            Column {
                // Арабский текст в красивой рамке
                Card(
                    colors = CardDefaults.cardColors(containerColor = mood.color.copy(alpha = 0.1f)),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = verse.arabic,
                        fontSize = 28.sp, // Крупный арабский
                        lineHeight = 44.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        color = MaterialTheme.colorScheme.primary,
                        fontFamily = FontFamily.Serif // Serif отлично подходит для арабского
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Перевод
                Text(
                    text = verse.translation,
                    style = MaterialTheme.typography.bodyLarge,
                    fontSize = 18.sp,
                    lineHeight = 26.sp,
                    fontStyle = FontStyle.Italic, // Курсив для перевода
                    fontFamily = FontFamily.Serif,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Источник
                Text(
                    text = "— ${verse.source}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    )
}