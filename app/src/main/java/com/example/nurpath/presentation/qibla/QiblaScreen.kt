package com.example.nurpath.presentation.qibla

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.batoulapps.adhan.Coordinates
import com.batoulapps.adhan.Qibla
import com.example.nurpath.common.CompassManager
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin
import androidx.hilt.navigation.compose.hiltViewModel // <--- Вот это исправит ошибку hiltViewModel()
import androidx.compose.runtime.collectAsState // <--- Для collectAsState
import androidx.compose.runtime.getValue // <--- Для работы "by"
import kotlin.math.abs // <--- Для abs()

// Цвета для Киблы
val QiblaGold = Color(0xFFFFD700)
val QiblaGreen = Color(0xFF00A86B)
val QiblaTeal = Color(0xFF1DE9B6)


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QiblaScreen(
    onBackClick: () -> Unit,
    viewModel: QiblaViewModel = hiltViewModel() // Инжектим ViewModel
) {
    val context = LocalContext.current

    // 1. Получаем направление на Каабу из настроек пользователя
    val qiblaDirection by viewModel.qiblaDirection.collectAsState()

    // 2. Получаем текущий поворот телефона (Азимут)
    // Важно: remember, чтобы не пересоздавать менеджер
    val compassManager = remember { CompassManager(context) }
    val azimuth by compassManager.getAzimuth().collectAsState(initial = 0f)

    // 3. Вычисляем, куда должна смотреть стрелка
    // qiblaDirection - куда надо (географически)
    // azimuth - куда смотрим сейчас
    // Разница - это угол поворота стрелки на экране
    val targetRotation = qiblaDirection - azimuth

    // Анимация вращения стрелки
    val animatedRotation by animateFloatAsState(
        targetValue = targetRotation,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "rotation"
    )

    // Вычисляем, насколько телефон "смотрит" на Каабу
    // Если azimuth (куда смотрим) почти равен qiblaDirection (куда надо), то разница близка к 0
    val offsetFromQibla = abs((azimuth - qiblaDirection + 360) % 360)
    val accuracy = if (offsetFromQibla > 180) 360 - offsetFromQibla else offsetFromQibla

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("القبلة", fontWeight = FontWeight.ExtraBold, fontSize = 22.sp)
                        Text(
                            "Направление на Каабу",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Назад")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
        ) {
            QiblaBackgroundPattern()

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Верхняя часть
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(top = 16.dp)) {
                    Text(
                        text = if (accuracy < 5) "Вы направлены верно!" else "Поверните телефон",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    AccuracyIndicator(accuracy) // Твой компонент
                }

                // Компас
                Box(contentAlignment = Alignment.Center, modifier = Modifier.weight(1f)) {
                    PremiumCompass(
                        rotation = animatedRotation, // Вращаем стрелку
                        accuracy = accuracy,         // Меняем цвет (зеленый/желтый)
                        azimuth = azimuth            // Вращаем диск с буквами N/S/E/W
                    )
                }

                // Нижняя часть
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(bottom = 16.dp)) {
                    Text(
                        text = "${qiblaDirection.toInt()}°",
                        fontSize = 32.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = QiblaGold
                    )
                    Text(
                        text = "Угол Киблы для вашего города",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                }
            }
        }
    }
}

// Декоративный фон
@Composable
fun QiblaBackgroundPattern() {
    val infiniteTransition = rememberInfiniteTransition(label = "bg")
    val rotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(60000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "rotation"
    )

    Canvas(modifier = Modifier.fillMaxSize()) {
        val centerX = size.width / 2
        val centerY = size.height / 2

        for (i in 0 until 8) {
            val angle = (i * 45f + rotation) * (PI / 180f).toFloat()
            val radius = size.minDimension * 0.6f
            val x = centerX + radius * cos(angle)
            val y = centerY + radius * sin(angle)

            drawCircle(
                color = QiblaTeal.copy(alpha = 0.03f),
                radius = 80f,
                center = Offset(x, y)
            )
        }
    }
}

// Индикатор точности
@Composable
fun AccuracyIndicator(accuracy: Float) {
    val color = when {
        accuracy < 5f -> QiblaGreen
        accuracy < 15f -> QiblaGold
        else -> Color.Red
    }

    val text = when {
        accuracy < 5f -> "Точно направлено ✓"
        accuracy < 15f -> "Почти точно"
        else -> "Поверните еще"
    }

    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val alpha by infiniteTransition.animateFloat(
        initialValue = 0.5f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "alpha"
    )

    Surface(
        shape = CircleShape,
        color = color.copy(alpha = 0.2f * alpha),
        modifier = Modifier.padding(8.dp)
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 24.dp, vertical = 12.dp),
            color = color,
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp
        )
    }
}

// Премиальный компас
@Composable
fun PremiumCompass(
    rotation: Float,
    accuracy: Float,
    azimuth: Float
) {
    val infiniteTransition = rememberInfiniteTransition(label = "compass")

    // Пульсация ауры
    val auraPulse by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "aura"
    )

    // Вращение внешнего кольца
    val ringRotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(30000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "ring"
    )

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier.size(320.dp)
    ) {
        // Внешняя аура (светящаяся)
        Box(
            modifier = Modifier
                .size(320.dp)
                .scale(auraPulse)
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            QiblaGold.copy(alpha = 0.3f),
                            Color.Transparent
                        )
                    ),
                    CircleShape
                )
                .blur(40.dp)
        )

        // Внешнее декоративное кольцо
        Canvas(
            modifier = Modifier
                .size(300.dp)
                .rotate(ringRotation)
        ) {
            val radius = size.width / 2
            val strokeWidth = 2f

            // Рисуем сегменты
            for (i in 0 until 36) {
                val startAngle = i * 10f
                drawArc(
                    color = QiblaGold.copy(alpha = 0.3f),
                    startAngle = startAngle,
                    sweepAngle = 5f,
                    useCenter = false,
                    style = Stroke(width = strokeWidth),
                    topLeft = Offset(strokeWidth, strokeWidth),
                    size = size.copy(
                        width = size.width - strokeWidth * 2,
                        height = size.height - strokeWidth * 2
                    )
                )
            }
        }

        // Основной круг компаса
        Surface(
            modifier = Modifier.size(280.dp),
            shape = CircleShape,
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 16.dp
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                MaterialTheme.colorScheme.surfaceVariant,
                                MaterialTheme.colorScheme.surface
                            )
                        )
                    )
            ) {
                // Стороны света
                CompassDirections(azimuth)

                // Главная стрелка
                QiblaArrow(rotation, accuracy)
            }
        }
    }
}

// Стороны света
@Composable
fun BoxScope.CompassDirections(azimuth: Float) {
    Canvas(modifier = Modifier.fillMaxSize()) {
        val centerX = size.width / 2
        val centerY = size.height / 2
        val radius = size.width / 2 - 40.dp.toPx()

        val directions = listOf("N", "E", "S", "W")
        val angles = listOf(0f, 90f, 180f, 270f)

        directions.forEachIndexed { index, direction ->
            val angle = (angles[index] - azimuth) * (PI / 180f).toFloat()
            val x = centerX + radius * sin(angle)
            val y = centerY - radius * cos(angle)

            drawCircle(
                color = if (direction == "N") QiblaGold else Color.Gray.copy(alpha = 0.5f),
                radius = 20f,
                center = Offset(x, y)
            )
        }
    }

    // Текстовые метки (статичные для простоты)
    Text(
        "N",
        modifier = Modifier
            .align(Alignment.TopCenter)
            .padding(top = 16.dp),
        fontWeight = FontWeight.ExtraBold,
        color = QiblaGold,
        fontSize = 20.sp
    )
}

// Стрелка Киблы
@Composable
fun QiblaArrow(rotation: Float, accuracy: Float) {
    val arrowColor = when {
        accuracy < 5f -> QiblaGreen
        accuracy < 15f -> QiblaGold
        else -> MaterialTheme.colorScheme.primary
    }

    Canvas(
        modifier = Modifier
            .size(140.dp)
            .rotate(rotation)
    ) {
        val centerX = size.width / 2
        val centerY = size.height / 2
        val arrowHeight = size.height * 0.7f
        val arrowWidth = size.width * 0.3f

        // Тень стрелки
        val shadowPath = Path().apply {
            moveTo(centerX, centerY - arrowHeight / 2 + 5f)
            lineTo(centerX + arrowWidth / 2 + 2f, centerY + arrowHeight / 2 + 5f)
            lineTo(centerX, centerY + arrowHeight / 4 + 5f)
            lineTo(centerX - arrowWidth / 2 - 2f, centerY + arrowHeight / 2 + 5f)
            close()
        }
        drawPath(shadowPath, color = Color.Black.copy(alpha = 0.2f))

        // Главная стрелка (градиент)
        val arrowPath = Path().apply {
            moveTo(centerX, centerY - arrowHeight / 2)
            lineTo(centerX + arrowWidth / 2, centerY + arrowHeight / 2)
            lineTo(centerX, centerY + arrowHeight / 4)
            lineTo(centerX - arrowWidth / 2, centerY + arrowHeight / 2)
            close()
        }

        drawPath(
            arrowPath,
            brush = Brush.verticalGradient(
                colors = listOf(
                    arrowColor,
                    arrowColor.copy(alpha = 0.7f)
                )
            )
        )

        // Контур стрелки
        drawPath(
            arrowPath,
            color = Color.White.copy(alpha = 0.8f),
            style = Stroke(width = 3f)
        )

        // Центральная точка
        drawCircle(
            color = Color.White,
            radius = 12f,
            center = Offset(centerX, centerY)
        )
        drawCircle(
            color = arrowColor,
            radius = 8f,
            center = Offset(centerX, centerY)
        )
    }
}