package com.example.nurpath.presentation.quran.list

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.nurpath.data.QuranRepository
import com.example.nurpath.data.SettingsManager
import kotlinx.coroutines.delay
import kotlin.math.cos
import kotlin.math.sin

// Цветовая палитра для Корана
val QuranGold = Color(0xFFFFD700)
val QuranTeal = Color(0xFF1DE9B6)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SurahListScreen(
    onSurahClick: (Int, Int) -> Unit,
    onBackClick: () -> Unit
) {
    val context = LocalContext.current
    val surahs = remember { QuranRepository(context).getSurahs() }
    val settingsManager = remember { SettingsManager(context) }
    val settings by settingsManager.settingsFlow.collectAsState(initial = null)

    // Для анимации появления
    var isVisible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        delay(100)
        isVisible = true
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            "القرآن الكريم",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 22.sp,
                            letterSpacing = 1.sp
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            "Коран",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Назад")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // Декоративный фон
            QuranBackgroundPattern()

            LazyColumn(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Карточка закладки
                if (settings != null && settings!!.bookmarkSurahId != -1) {
                    item {
                        AnimatedVisibility(
                            visible = isVisible,
                            enter = slideInVertically(
                                animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                                initialOffsetY = { -it }
                            ) + fadeIn()
                        ) {
                            EnhancedBookmarkCard(
                                surahName = settings!!.bookmarkSurahName,
                                ayahNumber = settings!!.bookmarkAyahIndex + 1,
                                onClick = {
                                    onSurahClick(settings!!.bookmarkSurahId, settings!!.bookmarkAyahIndex)
                                }
                            )
                        }
                    }
                }

                // Список сур с волновой анимацией
                itemsIndexed(surahs) { index, surah ->
                    AnimatedVisibility(
                        visible = isVisible,
                        enter = slideInVertically(
                            animationSpec = spring(
                                dampingRatio = Spring.DampingRatioMediumBouncy,
                                stiffness = Spring.StiffnessLow
                            ),
                            initialOffsetY = { it / 2 }
                        ) + fadeIn(
                            animationSpec = tween(
                                durationMillis = 400,
                                delayMillis = index * 30 // Волновой эффект
                            )
                        )
                    ) {
                        EnhancedSurahCard(
                            surah = surah,
                            onClick = { onSurahClick(surah.id, 0) }
                        )
                    }
                }
            }
        }
    }
}

// Декоративный фоновый узор
@Composable
fun QuranBackgroundPattern() {
    val infiniteTransition = rememberInfiniteTransition(label = "pattern")
    val alpha by infiniteTransition.animateFloat(
        initialValue = 0.02f,
        targetValue = 0.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(3000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "alpha"
    )

    Canvas(modifier = Modifier.fillMaxSize()) {
        val patternSize = 100f
        for (x in 0 until (size.width / patternSize).toInt() + 1) {
            for (y in 0 until (size.height / patternSize).toInt() + 1) {
                drawCircle(
                    color = QuranTeal.copy(alpha = alpha),
                    radius = 30f,
                    center = Offset(
                        x * patternSize + patternSize / 2,
                        y * patternSize + patternSize / 2
                    )
                )
            }
        }
    }
}

// Улучшенная карточка закладки
@Composable
fun EnhancedBookmarkCard(
    surahName: String,
    ayahNumber: Int,
    onClick: () -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "bookmark")
    val shimmer by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmer"
    )

    val goldColor = QuranGold // Используем переменную напрямую

    Card(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 8.dp),
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(8.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .drawBehind {
                    // --- ИСПРАВЛЕНИЕ: Используем this.size для ясности ---
                    val width = this.size.width
                    val brush = Brush.horizontalGradient(
                        colors = listOf(
                            goldColor.copy(alpha = 0.1f * shimmer),
                            Color.Transparent,
                            goldColor.copy(alpha = 0.1f * shimmer)
                        ),
                        startX = width * (shimmer - 0.3f),
                        endX = width * (shimmer + 0.3f)
                    )
                    drawRect(brush)
                }
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Иконка с пульсацией
                Box(
                    modifier = Modifier.size(56.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .scale(1f + shimmer * 0.1f)
                            .background(
                                goldColor.copy(alpha = 0.2f),
                                CircleShape
                            )
                            .blur(8.dp)
                    )
                    Icon(
                        Icons.Default.Bookmark,
                        contentDescription = null,
                        tint = goldColor,
                        modifier = Modifier.size(32.dp)
                    )
                }

                Spacer(modifier = Modifier.width(16.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Продолжить чтение",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f),
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = surahName,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Аят №$ayahNumber",
                        style = MaterialTheme.typography.bodyMedium,
                        color = goldColor,
                        fontWeight = FontWeight.Bold
                    )
                }

                Icon(
                    Icons.Default.PlayArrow,
                    contentDescription = null,
                    tint = goldColor,
                    modifier = Modifier.size(32.dp)
                )
            }
        }
    }
}

// Улучшенная карточка суры
@Composable
fun EnhancedSurahCard(
    surah: com.example.nurpath.domain.model.Surah,
    onClick: () -> Unit
) {
    var isPressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.97f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "scale"
    )

    val goldColor = QuranGold
    val tealColor = QuranTeal

    Card(
        onClick = {
            isPressed = true
            onClick()
        },
        modifier = Modifier
            .fillMaxWidth()
            .scale(scale),
        shape = RoundedCornerShape(18.dp),
        elevation = CardDefaults.cardElevation(4.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Анимированная исламская звезда
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(52.dp)
            ) {
                AnimatedIslamicStar(surah.id)
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = surah.transliteration,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = surah.translation,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                    )
                    Text(
                        text = " • ",
                        color = tealColor
                    )
                    Text(
                        text = "${surah.total_verses} аятов",
                        style = MaterialTheme.typography.bodySmall,
                        color = tealColor,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Арабское название
            Text(
                text = surah.name,
                style = MaterialTheme.typography.titleLarge,
                color = goldColor,
                fontWeight = FontWeight.Bold,
                fontSize = 24.sp
            )
        }
    }

    LaunchedEffect(isPressed) {
        if (isPressed) {
            delay(150)
            isPressed = false
        }
    }
}

// Анимированная исламская звезда с номером суры
@Composable
fun AnimatedIslamicStar(number: Int) {
    val infiniteTransition = rememberInfiniteTransition(label = "star")
    val pulse by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )

    // Используем переменные вместо функций
    val tealColor = QuranTeal
    val goldColor = QuranGold

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier.size(52.dp)
    ) {
        // Светящийся фон
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .scale(pulse)
                .alpha(0.3f)
        ) {
            val path = createStarPath(size.width / 2, size.width / 2, size.width / 2)
            drawPath(path, color = tealColor, style = Fill)
        }

        // Основная звезда
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .scale(0.85f)
        ) {
            val path = createStarPath(size.width / 2, size.width / 2, size.width / 2)
            drawPath(
                path,
                color = goldColor.copy(alpha = 0.2f),
                style = Fill
            )
            drawPath(
                path,
                color = goldColor,
                style = Stroke(width = 2f)
            )
        }

        // Номер суры
        Text(
            text = "$number",
            color = MaterialTheme.colorScheme.onSurface,
            fontWeight = FontWeight.ExtraBold,
            fontSize = if (number > 99) 13.sp else 16.sp
        )
    }
}

// Функция создания пути звезды
fun createStarPath(centerX: Float, centerY: Float, radius: Float): Path {
    val path = Path()
    val points = 8
    val angleStep = (2 * Math.PI / points).toFloat()

    for (i in 0 until points) {
        val angle = i * angleStep - Math.PI.toFloat() / 2
        val x = centerX + radius * cos(angle)
        val y = centerY + radius * sin(angle)

        if (i == 0) {
            path.moveTo(x, y)
        } else {
            path.lineTo(x, y)
        }
    }
    path.close()
    return path
}