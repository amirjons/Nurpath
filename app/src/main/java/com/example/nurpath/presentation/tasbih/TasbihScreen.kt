package com.example.nurpath.presentation.tasbih

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.*
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

// Цвета для Тасбиха
val TasbihGold = Color(0xFFFFD700)
val TasbihTeal = Color(0xFF1DE9B6)
val TasbihPurple = Color(0xFF9C27B0)

data class Particle(
    val id: Int,
    val angle: Float,
    val speed: Float,
    val size: Float,
    val color: Color
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TasbihScreen(
    onBackClick: () -> Unit
) {
    var count by remember { mutableIntStateOf(0) }
    var target by remember { mutableIntStateOf(33) }
    var particles by remember { mutableStateOf<List<Particle>>(emptyList()) }
    var showCelebration by remember { mutableStateOf(false) }

    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()

    var isPressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.92f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "scale"
    )

    // Прогресс (0.0 - 1.0)
    val progress = if (target == 0) 0f else (count.toFloat() / target.toFloat()).coerceIn(0f, 1f)

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            "التسبيح",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 22.sp
                        )
                        Text(
                            "Электронные четки",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Назад")
                    }
                },
                actions = {
                    IconButton(
                        onClick = {
                            count = 0
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        }
                    ) {
                        Icon(Icons.Default.Refresh, "Сброс", tint = TasbihTeal)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
        ) {
            // Декоративный фон
            TasbihBackgroundPattern()

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Верхняя часть - переключатели режимов
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(top = 16.dp)
                ) {
                    Text(
                        text = "Выберите цель",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    PremiumTargetSelector(
                        selectedTarget = target,
                        onTargetChange = {
                            target = it
                            count = 0
                        }
                    )
                }

                // Центральная часть - главная кнопка
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.weight(1f)
                ) {
                    // Частицы
                    ParticleEffect(particles)

                    // Основная кнопка с прогресс-кольцом
                    PremiumTasbihButton(
                        count = count,
                        progress = progress,
                        scale = scale,
                        onClick = {
                            isPressed = true
                            count++
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)

                            // Создаем частицы при нажатии
                            val newParticles = List(8) { i ->
                                Particle(
                                    id = Random.nextInt(),
                                    angle = i * 45f,
                                    speed = Random.nextFloat() * 2f + 1f,
                                    size = Random.nextFloat() * 8f + 4f,
                                    color = if (i % 2 == 0) TasbihGold else TasbihTeal
                                )
                            }
                            particles = newParticles

                            // Убираем частицы через время
                            scope.launch {
                                delay(800)
                                particles = emptyList()
                            }

                            // Если достигли цели
                            if (target != 0 && count == target) {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                showCelebration = true
                                scope.launch {
                                    delay(2000)
                                    showCelebration = false
                                    count = 0
                                }
                            }
                        }
                    )

                    // Празднование достижения цели
                    // ИСПРАВЛЕНО: AnimatedVisibility теперь внутри BoxScope (этот Box имеет contentAlignment=Center)
                    androidx.compose.animation.AnimatedVisibility(
                        visible = showCelebration,
                        enter = scaleIn(spring(dampingRatio = Spring.DampingRatioMediumBouncy)),
                        exit = scaleOut(),
                        modifier = Modifier.align(Alignment.Center) // Явное выравнивание
                    ) {
                        CelebrationEffect()
                    }
                }

                // Нижняя часть - подсказка
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(bottom = 16.dp)
                ) {
                    if (target != 0) {
                        Text(
                            text = "${count} / ${target}",
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            color = TasbihTeal
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                    Text(
                        text = "Нажимайте на круг для зикра",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                    )
                }
            }

            LaunchedEffect(isPressed) {
                if (isPressed) {
                    delay(100)
                    isPressed = false
                }
            }
        }
    }
}

// Декоративный фон
@Composable
fun TasbihBackgroundPattern() {
    val infiniteTransition = rememberInfiniteTransition(label = "bg")
    val rotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(40000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "rotation"
    )

    Canvas(modifier = Modifier.fillMaxSize()) {
        val centerX = size.width / 2
        val centerY = size.height / 2

        for (i in 0 until 6) {
            val angle = (i * 60f + rotation) * (PI / 180f).toFloat()
            val radius = size.minDimension * 0.4f
            val x = centerX + radius * cos(angle)
            val y = centerY + radius * sin(angle)

            drawCircle(
                color = TasbihTeal.copy(alpha = 0.04f),
                radius = 60f,
                center = Offset(x, y)
            )
        }
    }
}

// Премиум переключатель целей
@Composable
fun PremiumTargetSelector(
    selectedTarget: Int,
    onTargetChange: (Int) -> Unit
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier
            .background(
                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                RoundedCornerShape(20.dp)
            )
            .padding(6.dp)
    ) {
        TargetOption(33, selectedTarget == 33, "33") { onTargetChange(33) }
        TargetOption(99, selectedTarget == 99, "99") { onTargetChange(99) }
        TargetOption(0, selectedTarget == 0, "∞") { onTargetChange(0) }
    }
}

@Composable
fun TargetOption(value: Int, isSelected: Boolean, label: String, onClick: () -> Unit) {
    val scale by animateFloatAsState(
        targetValue = if (isSelected) 1f else 0.95f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "scale"
    )

    Surface(
        onClick = onClick,
        modifier = Modifier.scale(scale),
        shape = RoundedCornerShape(16.dp),
        color = if (isSelected)
            TasbihTeal
        else
            Color.Transparent,
        shadowElevation = if (isSelected) 4.dp else 0.dp
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .padding(horizontal = 20.dp, vertical = 12.dp)
                .widthIn(min = 80.dp)
        ) {
            Text(
                text = label,
                fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Medium,
                color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface,
                fontSize = 14.sp,
                lineHeight = 18.sp
            )
        }
    }
}

// Премиум кнопка Тасбиха
@Composable
fun PremiumTasbihButton(
    count: Int,
    progress: Float,
    scale: Float,
    onClick: () -> Unit
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier.size(300.dp)
    ) {
        // Внешнее свечение
        Box(
            modifier = Modifier
                .size(300.dp)
                .scale(1f + (1f - scale) * 2f)
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            TasbihGold.copy(alpha = 0.3f),
                            Color.Transparent
                        )
                    ),
                    CircleShape
                )
                .blur(30.dp)
        )

        // Прогресс-кольцо
        ProgressRing(progress)

        // Главная кнопка
        Surface(
            onClick = onClick,
            modifier = Modifier
                .size(240.dp)
                .scale(scale),
            shape = CircleShape,
            color = Color.Transparent,
            shadowElevation = 12.dp
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                MaterialTheme.colorScheme.primaryContainer,
                                MaterialTheme.colorScheme.primary.copy(alpha = 0.8f)
                            )
                        )
                    )
            ) {
                // Декоративный узор внутри кнопки
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val centerX = size.width / 2
                    val centerY = size.height / 2

                    for (i in 0 until 12) {
                        val angle = i * 30f * (PI / 180f).toFloat()
                        val startRadius = size.width * 0.3f
                        val endRadius = size.width * 0.45f

                        val x1 = centerX + startRadius * cos(angle)
                        val y1 = centerY + startRadius * sin(angle)
                        val x2 = centerX + endRadius * cos(angle)
                        val y2 = centerY + endRadius * sin(angle)

                        drawLine(
                            color = Color.White.copy(alpha = 0.1f),
                            start = Offset(x1, y1),
                            end = Offset(x2, y2),
                            strokeWidth = 2f
                        )
                    }
                }

                // Счетчик
                Text(
                    text = "$count",
                    fontSize = 80.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White,
                    letterSpacing = 2.sp
                )
            }
        }
    }
}

// Прогресс-кольцо
@Composable
fun ProgressRing(progress: Float) {
    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = spring(dampingRatio = Spring.DampingRatioLowBouncy),
        label = "progress"
    )

    Canvas(modifier = Modifier.size(270.dp)) {
        val strokeWidth = 12.dp.toPx()
        val radius = (size.width - strokeWidth) / 2

        // Фоновое кольцо
        drawCircle(
            color = Color.White.copy(alpha = 0.1f),
            radius = radius,
            style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
        )

        // Прогресс
        if (progress > 0) {
            drawArc(
                brush = Brush.sweepGradient(
                    colors = listOf(
                        TasbihTeal,
                        TasbihGold,
                        TasbihPurple,
                        TasbihTeal
                    )
                ),
                startAngle = -90f,
                sweepAngle = 360f * animatedProgress,
                useCenter = false,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
                topLeft = Offset(strokeWidth / 2, strokeWidth / 2),
                size = size.copy(
                    width = size.width - strokeWidth,
                    height = size.height - strokeWidth
                )
            )
        }
    }
}

// Эффект частиц
@Composable
fun ParticleEffect(particles: List<Particle>) {
    particles.forEach { particle ->
        AnimatedParticle(particle)
    }
}

@Composable
fun AnimatedParticle(particle: Particle) {
    var distance by remember { mutableFloatStateOf(0f) }
    val alpha by animateFloatAsState(
        targetValue = if (distance > 100f) 0f else 1f,
        animationSpec = tween(800),
        label = "alpha"
    )

    LaunchedEffect(particle.id) {
        while (distance < 120f) {
            distance += particle.speed * 2f
            delay(16)
        }
    }

    val angle = particle.angle * (PI / 180f).toFloat()
    val offsetX = distance * cos(angle)
    val offsetY = distance * sin(angle)

    Box(
        modifier = Modifier
            .offset(offsetX.dp, offsetY.dp)
            .size(particle.size.dp)
            .alpha(alpha)
            .background(particle.color, CircleShape)
            .blur(2.dp)
    )
}

// Эффект празднования
@Composable
fun CelebrationEffect() {
    val infiniteTransition = rememberInfiniteTransition(label = "celebration")
    val rotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "rotation"
    )

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier.size(320.dp)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val centerX = size.width / 2
            val centerY = size.height / 2

            for (i in 0 until 16) {
                val angle = (i * 22.5f + rotation) * (PI / 180f).toFloat()
                val radius = size.width * 0.4f
                val x = centerX + radius * cos(angle)
                val y = centerY + radius * sin(angle)

                drawCircle(
                    color = if (i % 2 == 0) TasbihGold else TasbihTeal,
                    radius = 6f,
                    center = Offset(x, y)
                )
            }
        }

        Surface(
            shape = RoundedCornerShape(16.dp),
            color = TasbihGold,
            shadowElevation = 8.dp
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(24.dp)
            ) {
                Text(
                    "🎉",
                    fontSize = 48.sp
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    "Ма ша Аллах!",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White
                )
            }
        }
    }
}