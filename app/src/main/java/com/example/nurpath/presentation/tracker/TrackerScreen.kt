package com.example.nurpath.presentation.tracker

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.outlined.Circle
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.nurpath.data.TrackerRepository
import com.example.nurpath.domain.model.DailyProgress
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import kotlin.math.*
import kotlin.random.Random

// Адаптивные цвета для сада
@Composable
fun gardenAccentColor() = if (MaterialTheme.colorScheme.surface.luminance() > 0.5f) {
    Color(0xFF00897B)
} else {
    Color(0xFF1DE9B6)
}

@Composable
fun gardenGoldColor() = if (MaterialTheme.colorScheme.surface.luminance() > 0.5f) {
    Color(0xFFD4AF37)
} else {
    Color(0xFFFFD700)
}

fun Color.luminance(): Float {
    return (0.299f * red + 0.587f * green + 0.114f * blue)
}

// Цвета неба
val SkyMorning = listOf(Color(0xFFFFE0B2), Color(0xFF90CAF9))
val SkyDay = listOf(Color(0xFF64B5F6), Color(0xFFE3F2FD))
val SkySunset = listOf(Color(0xFFFF7043), Color(0xFFFFC107), Color(0xFFFF5252))
val SkyNight = listOf(Color(0xFF1A237E), Color(0xFF311B92), Color(0xFF000051))

data class Cloud(val x: Float, val y: Float, val scale: Float, val speed: Float)
data class Butterfly(val x: Float, val y: Float, val angle: Float, val color: Color)

@RequiresApi(Build.VERSION_CODES.O)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TrackerScreen(
    onBackClick: () -> Unit,
    onNavigateToQuran: () -> Unit,
    onNavigateToTasbih: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val repository = remember { TrackerRepository(context) }

    val today = remember { LocalDate.now().toString() }
    val todayFormatted = remember { LocalDate.now().format(DateTimeFormatter.ofPattern("d MMMM")) }

    val progressState by repository.getDayProgress(today).collectAsState(initial = DailyProgress(today))
    val progress = progressState ?: DailyProgress(today)

    val prayerCount = listOf(progress.fajr, progress.dhuhr, progress.asr, progress.maghrib, progress.isha).count { it }
    val treeCount = (progress.quranAyahsRead / 5).coerceAtMost(3)
    val rainLevel = (progress.zikrCount / 33).coerceAtMost(3)

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            "🌺 جنة",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 22.sp
                        )
                        Text(
                            "Мой Райский Сад",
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
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Райский сад
            EnhancedGardenCanvas(
                prayerCount = prayerCount,
                treeCount = treeCount,
                rainLevel = rainLevel,
                date = todayFormatted
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Намазы
            Text(
                "Обязательные молитвы",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.ExtraBold
            )
            Spacer(modifier = Modifier.height(12.dp))

            EnhancedPrayerCheckItem("Фаджр 🌅", progress.fajr) {
                scope.launch { repository.updatePrayer(today, "Фаджр", !progress.fajr) }
            }
            EnhancedPrayerCheckItem("Зухр ☀️", progress.dhuhr) {
                scope.launch { repository.updatePrayer(today, "Зухр", !progress.dhuhr) }
            }
            EnhancedPrayerCheckItem("Аср 🌤️", progress.asr) {
                scope.launch { repository.updatePrayer(today, "Аср", !progress.asr) }
            }
            EnhancedPrayerCheckItem("Магриб 🌇", progress.maghrib) {
                scope.launch { repository.updatePrayer(today, "Магриб", !progress.maghrib) }
            }
            EnhancedPrayerCheckItem("Иша 🌙", progress.isha) {
                scope.launch { repository.updatePrayer(today, "Иша", !progress.isha) }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Дополнительные дела
            Text(
                "Украшаем сад",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.ExtraBold
            )
            Spacer(modifier = Modifier.height(12.dp))

            EnhancedBonusActionCard(
                title = "Читать Коран",
                subtitle = "5 аятов = 1 Дерево (${progress.quranAyahsRead} аятов)",
                icon = Icons.Default.MenuBook,
                color = gardenAccentColor(),
                progress = treeCount,
                max = 3,
                onClick = onNavigateToQuran
            )

            Spacer(modifier = Modifier.height(12.dp))

            EnhancedBonusActionCard(
                title = "Делать Зикр",
                subtitle = "33 зикра = Благодатный дождь (${progress.zikrCount})",
                icon = Icons.Default.WaterDrop,
                color = Color(0xFF42A5F5),
                progress = rainLevel,
                max = 3,
                onClick = onNavigateToTasbih
            )

            Spacer(modifier = Modifier.height(40.dp))
        }
    }
}

// ПРЕМИАЛЬНЫЙ РАЙСКИЙ САД
@Composable
fun EnhancedGardenCanvas(prayerCount: Int, treeCount: Int, rainLevel: Int, date: String) {
    val infiniteTransition = rememberInfiniteTransition(label = "garden")

    // Анимации
    val wind by infiniteTransition.animateFloat(
        initialValue = -8f, targetValue = 8f,
        animationSpec = infiniteRepeatable(tween(3000, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "wind"
    )

    val cloudOffset by infiniteTransition.animateFloat(
        initialValue = 0f, targetValue = 1000f,
        animationSpec = infiniteRepeatable(tween(40000, easing = LinearEasing), RepeatMode.Restart),
        label = "clouds"
    )

    val rainY by infiniteTransition.animateFloat(
        initialValue = 0f, targetValue = 1000f,
        animationSpec = infiniteRepeatable(tween(800, easing = LinearEasing), RepeatMode.Restart),
        label = "rain"
    )

    val butterfliesTime by infiniteTransition.animateFloat(
        initialValue = 0f, targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(6000, easing = LinearEasing), RepeatMode.Restart),
        label = "butterflies"
    )

    val sunPulse by infiniteTransition.animateFloat(
        initialValue = 1f, targetValue = 1.1f,
        animationSpec = infiniteRepeatable(tween(2000, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "sun"
    )

    val goldColor = gardenGoldColor()

    Card(
        modifier = Modifier.fillMaxWidth().height(350.dp),
        shape = RoundedCornerShape(28.dp),
        elevation = CardDefaults.cardElevation(12.dp)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height

                // 1. НЕБО (зависит от намазов)
                val skyColors = when (prayerCount) {
                    0 -> listOf(Color(0xFFBDBDBD), Color(0xFFE0E0E0)) // Серое небо
                    in 1..2 -> SkyMorning
                    in 3..4 -> SkyDay
                    5 -> SkySunset // Золотой закат при 5 намазах!
                    else -> SkyDay
                }
                drawRect(brush = Brush.verticalGradient(skyColors))

                // 2. СОЛНЦЕ/ЛУНА
                if (prayerCount >= 3) {
                    val sunX = w * 0.85f
                    val sunY = h * 0.15f

                    // Свечение
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                Color(0xFFFFF9C4).copy(alpha = 0.4f),
                                Color.Transparent
                            ),
                            radius = 60f * sunPulse
                        ),
                        radius = 60f * sunPulse,
                        center = Offset(sunX, sunY)
                    )

                    // Солнце
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(Color(0xFFFFF176), Color(0xFFFFD54F)),
                            center = Offset(sunX, sunY)
                        ),
                        radius = 35f,
                        center = Offset(sunX, sunY)
                    )
                }

                // 3. ОБЛАКА
                val clouds = listOf(
                    Cloud(0.2f, 0.1f, 1f, 1f),
                    Cloud(0.6f, 0.15f, 0.8f, 0.7f),
                    Cloud(0.85f, 0.08f, 1.2f, 0.9f)
                )

                clouds.forEach { cloud ->
                    val cloudX = ((cloud.x * w + cloudOffset * cloud.speed) % (w + 200f)) - 100f
                    val cloudY = h * cloud.y

                    // Рисуем облако из кругов
                    listOf(
                        Offset(0f, 0f) to 25f,
                        Offset(-20f, 5f) to 20f,
                        Offset(20f, 5f) to 20f,
                        Offset(-10f, -5f) to 18f,
                        Offset(10f, -5f) to 18f
                    ).forEach { (offset, radius) ->
                        drawCircle(
                            color = Color.White.copy(alpha = 0.7f),
                            radius = radius * cloud.scale,
                            center = Offset(cloudX + offset.x, cloudY + offset.y)
                        )
                    }
                }

                // 4. ГОРЫ НА ЗАДНЕМ ПЛАНЕ
                val mountain1 = Path().apply {
                    moveTo(0f, h * 0.6f)
                    lineTo(w * 0.3f, h * 0.4f)
                    lineTo(w * 0.6f, h * 0.6f)
                    close()
                }
                drawPath(mountain1, color = Color(0xFF78909C).copy(alpha = 0.5f))

                val mountain2 = Path().apply {
                    moveTo(w * 0.4f, h * 0.6f)
                    lineTo(w * 0.7f, h * 0.35f)
                    lineTo(w, h * 0.6f)
                    close()
                }
                drawPath(mountain2, color = Color(0xFF90A4AE).copy(alpha = 0.4f))

                // 5. ЗЕМЛЯ
                val groundColor = if (prayerCount == 0) {
                    Color(0xFF8D6E63) // Сухая земля
                } else {
                    Color(0xFF66BB6A) // Зеленая трава
                }

                val hillPath = Path().apply {
                    moveTo(0f, h * 0.65f)
                    cubicTo(w * 0.25f, h * 0.6f, w * 0.5f, h * 0.7f, w * 0.75f, h * 0.62f)
                    cubicTo(w * 0.85f, h * 0.6f, w * 0.95f, h * 0.68f, w, h * 0.65f)
                    lineTo(w, h)
                    lineTo(0f, h)
                    close()
                }

                drawPath(
                    hillPath,
                    brush = Brush.verticalGradient(
                        colors = listOf(groundColor, groundColor.copy(alpha = 0.8f)),
                        startY = h * 0.65f,
                        endY = h
                    )
                )

                // Текстура травы
                if (prayerCount > 0) {
                    val grassRand = Random(42)
                    repeat(100) {
                        val gx = grassRand.nextFloat() * w
                        val gy = h * (0.65f + grassRand.nextFloat() * 0.35f)
                        drawLine(
                            color = Color(0xFF4CAF50).copy(alpha = 0.3f),
                            start = Offset(gx, gy),
                            end = Offset(gx + wind * 0.5f, gy - 15f),
                            strokeWidth = 2f
                        )
                    }
                }

                // 6. ЦВЕТЫ (по одному на каждый намаз)
                val flowerPositions = listOf(
                    Pair(0.15f, 0.75f),
                    Pair(0.35f, 0.78f),
                    Pair(0.55f, 0.72f),
                    Pair(0.73f, 0.76f),
                    Pair(0.88f, 0.74f)
                )

                flowerPositions.forEachIndexed { index, (xPos, yPos) ->
                    if (index < prayerCount) {
                        val fx = w * xPos
                        val fy = h * yPos

                        // Стебель
                        drawLine(
                            color = Color(0xFF558B2F),
                            start = Offset(fx, fy + 20f),
                            end = Offset(fx + wind, fy - 30f),
                            strokeWidth = 3f,
                            cap = StrokeCap.Round
                        )

                        // Листья
                        drawCircle(
                            color = Color(0xFF7CB342),
                            radius = 6f,
                            center = Offset(fx + wind - 10f, fy)
                        )
                        drawCircle(
                            color = Color(0xFF7CB342),
                            radius = 6f,
                            center = Offset(fx + wind + 10f, fy)
                        )

                        // Цветок (разные типы)
                        val flowerColor = when (index) {
                            0 -> Color(0xFFE91E63) // Розовый
                            1 -> Color(0xFFFF5722) // Оранжевый
                            2 -> Color(0xFFFFC107) // Желтый
                            3 -> Color(0xFF9C27B0) // Фиолетовый
                            4 -> Color(0xFFFF6B9D) // Ярко-розовый
                            else -> Color(0xFFE91E63)
                        }

                        // Лепестки (5 лепестков)
                        repeat(5) { petal ->
                            val angle = (petal * 72f + butterfliesTime * 0.2f) * (PI / 180f).toFloat()
                            val px = fx + wind + cos(angle) * 15f
                            val py = fy - 30f + sin(angle) * 15f

                            drawCircle(
                                color = flowerColor,
                                radius = 8f,
                                center = Offset(px, py)
                            )
                        }

                        // Серединка
                        drawCircle(
                            color = Color(0xFFFDD835),
                            radius = 8f,
                            center = Offset(fx + wind, fy - 30f)
                        )
                    }
                }

                // 7. ДЕРЕВЬЯ (из Корана)
                val treePositions = listOf(
                    Triple(0.12f, 0.68f, 1f),
                    Triple(0.48f, 0.66f, 1.2f),
                    Triple(0.82f, 0.7f, 0.9f)
                )

                for (i in 0 until treeCount) {
                    val (xPos, yPos, scale) = treePositions[i]
                    val tx = w * xPos
                    val ty = h * yPos

                    // Тень дерева
                    val shadowPath = Path().apply {
                        addOval(
                            androidx.compose.ui.geometry.Rect(
                                left = tx - 30f * scale,
                                top = ty + 40f,
                                right = tx + 30f * scale,
                                bottom = ty + 50f
                            )
                        )
                    }
                    drawPath(shadowPath, color = Color.Black.copy(alpha = 0.15f))

                    // Ствол
                    val trunkPath = Path().apply {
                        moveTo(tx - 8f * scale, ty + 40f)
                        lineTo(tx - 10f * scale, ty)
                        lineTo(tx + 10f * scale, ty)
                        lineTo(tx + 8f * scale, ty + 40f)
                        close()
                    }
                    drawPath(
                        trunkPath,
                        brush = Brush.linearGradient(
                            colors = listOf(Color(0xFF5D4037), Color(0xFF8D6E63))
                        )
                    )

                    // Крона (многослойная)
                    // Слой 1 (темнее)
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(Color(0xFF2E7D32), Color(0xFF1B5E20))
                        ),
                        radius = 50f * scale,
                        center = Offset(tx, ty - 40f)
                    )

                    // Слой 2 (светлее)
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(Color(0xFF43A047), Color(0xFF2E7D32))
                        ),
                        radius = 40f * scale,
                        center = Offset(tx - 15f * scale, ty - 50f)
                    )

                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(Color(0xFF4CAF50), Color(0xFF388E3C))
                        ),
                        radius = 35f * scale,
                        center = Offset(tx + 15f * scale, ty - 55f)
                    )

                    // Яблоки на дереве
                    val applePositions = listOf(
                        Offset(-20f, -40f),
                        Offset(15f, -50f),
                        Offset(-5f, -60f)
                    )
                    applePositions.forEach { (ax, ay) ->
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(Color(0xFFFF5252), Color(0xFFD32F2F))
                            ),
                            radius = 5f * scale,
                            center = Offset(tx + ax * scale, ty + ay * scale)
                        )
                    }
                }

                // 8. БАБОЧКИ (если есть цветы)
                if (prayerCount > 0) {
                    val butterflies = listOf(
                        Butterfly(0.3f, 0.5f, 0f, Color(0xFFFF6B9D)),
                        Butterfly(0.6f, 0.45f, 120f, Color(0xFF9C27B0)),
                        Butterfly(0.8f, 0.55f, 240f, Color(0xFFFFC107))
                    )

                    butterflies.forEach { butterfly ->
                        val bx = w * butterfly.x + cos(butterfliesTime * PI / 180f + butterfly.angle).toFloat() * 50f
                        val by = h * butterfly.y + sin(butterfliesTime * PI / 180f * 2f + butterfly.angle).toFloat() * 30f

                        // Левое крыло
                        val leftWing = Path().apply {
                            moveTo(bx, by)
                            cubicTo(bx - 10f, by - 15f, bx - 15f, by - 5f, bx - 8f, by + 5f)
                            close()
                        }
                        drawPath(leftWing, color = butterfly.color)

                        // Правое крыло
                        val rightWing = Path().apply {
                            moveTo(bx, by)
                            cubicTo(bx + 10f, by - 15f, bx + 15f, by - 5f, bx + 8f, by + 5f)
                            close()
                        }
                        drawPath(rightWing, color = butterfly.color)

                        // Тело
                        drawLine(
                            color = Color.Black,
                            start = Offset(bx, by - 5f),
                            end = Offset(bx, by + 8f),
                            strokeWidth = 2f
                        )
                    }
                }

                // 9. ДОЖДЬ (из зикра)
                if (rainLevel > 0) {
                    val rainCount = rainLevel * 30
                    val rainRand = Random(42)

                    repeat(rainCount) {
                        val rx = rainRand.nextFloat() * w
                        val baseY = rainRand.nextFloat() * h
                        val ry = (baseY + rainY) % h

                        drawLine(
                            brush = Brush.verticalGradient(
                                colors = listOf(
                                    Color(0xFFBBDEFB).copy(alpha = 0.6f),
                                    Color(0xFF90CAF9).copy(alpha = 0.3f)
                                )
                            ),
                            start = Offset(rx, ry),
                            end = Offset(rx - 2f, ry + 25f),
                            strokeWidth = 2f,
                            cap = StrokeCap.Round
                        )
                    }

                    // Водопад при максимальном зикре
                    if (rainLevel == 3) {
                        val waterfallX = w * 0.9f
                        val waterfallY = h * 0.5f

                        // Поток воды
                        for (i in 0..10) {
                            drawLine(
                                brush = Brush.verticalGradient(
                                    colors = listOf(
                                        Color(0xFF81D4FA).copy(alpha = 0.7f),
                                        Color(0xFF4FC3F7).copy(alpha = 0.5f)
                                    )
                                ),
                                start = Offset(waterfallX + i * 3f, waterfallY),
                                end = Offset(waterfallX + i * 3f, h * 0.7f),
                                strokeWidth = 3f,
                                cap = StrokeCap.Round
                            )
                        }
                    }
                }

                // 10. ЗВЕЗДЫ (при 5 намазах - звездное небо!)
                if (prayerCount == 5) {
                    val starRand = Random(100)
                    repeat(50) {
                        val sx = starRand.nextFloat() * w
                        val sy = starRand.nextFloat() * h * 0.4f
                        val starSize = starRand.nextFloat() * 3f + 1f

                        val starAlpha = (sin(butterfliesTime * PI / 180f + it).toFloat() * 0.3f + 0.7f)

                        drawCircle(
                            color = Color(0xFFFFF9C4).copy(alpha = starAlpha),
                            radius = starSize,
                            center = Offset(sx, sy)
                        )
                    }
                }
            }

            // Дата и прогресс поверх сада
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .align(Alignment.TopStart)
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color.Black.copy(alpha = 0.4f)
                ) {
                    Text(
                        text = date,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = goldColor.copy(alpha = 0.9f)
                ) {
                    Text(
                        text = "$prayerCount/5 намазов",
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }
        }
    }
}

// Улучшенная карточка намаза
@Composable
fun EnhancedPrayerCheckItem(name: String, isDone: Boolean, onClick: () -> Unit) {
    var isPressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.97f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "scale"
    )

    val accentColor = gardenAccentColor()
    val goldColor = gardenGoldColor()

    Card(
        onClick = {
            isPressed = true
            onClick()
        },
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .scale(scale),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isDone)
                accentColor.copy(alpha = 0.15f)
            else
                MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(if (isDone) 4.dp else 2.dp)
    ) {
        Row(
            modifier = Modifier.padding(20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                name,
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold
            )

            Box(contentAlignment = Alignment.Center) {
                if (isDone) {
                    val infiniteTransition = rememberInfiniteTransition(label = "check")
                    val pulseAlpha by infiniteTransition.animateFloat(
                        initialValue = 0.3f,
                        targetValue = 0.6f,
                        animationSpec = infiniteRepeatable(
                            animation = tween(1000, easing = FastOutSlowInEasing),
                            repeatMode = RepeatMode.Reverse
                        ),
                        label = "pulse"
                    )

                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .scale(1.2f)
                            .background(goldColor.copy(alpha = pulseAlpha), CircleShape)
                            .blur(8.dp)
                    )
                }

                Icon(
                    imageVector = if (isDone) Icons.Default.CheckCircle else Icons.Outlined.Circle,
                    contentDescription = null,
                    tint = if (isDone) goldColor else Color.Gray.copy(alpha = 0.5f),
                    modifier = Modifier.size(32.dp)
                )
            }
        }
    }

    LaunchedEffect(isPressed) {
        if (isPressed) {
            kotlinx.coroutines.delay(100)
            isPressed = false
        }
    }
}

// Улучшенная карточка доп. действий
@Composable
fun EnhancedBonusActionCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    color: Color,
    progress: Int,
    max: Int,
    onClick: () -> Unit
) {
    var isPressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.97f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "scale"
    )

    Card(
        onClick = {
            isPressed = true
            onClick()
        },
        modifier = Modifier
            .fillMaxWidth()
            .scale(scale),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        ),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Row(
            modifier = Modifier.padding(20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .background(
                        Brush.radialGradient(
                            colors = listOf(color.copy(alpha = 0.3f), color.copy(alpha = 0.1f))
                        ),
                        CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    icon,
                    contentDescription = null,
                    tint = color,
                    modifier = Modifier.size(28.dp)
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    title,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 16.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                )
            }

            // Прогресс индикатор
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                repeat(max) { index ->
                    Box(
                        modifier = Modifier
                            .size(12.dp)
                            .background(
                                if (index < progress) color else Color.Gray.copy(alpha = 0.3f),
                                CircleShape
                            )
                    )
                }
            }
        }
    }

    LaunchedEffect(isPressed) {
        if (isPressed) {
            kotlinx.coroutines.delay(100)
            isPressed = false
        }
    }
}