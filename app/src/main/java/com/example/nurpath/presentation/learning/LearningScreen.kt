package com.example.nurpath.presentation.learning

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
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.nurpath.data.LearningPathRepository
import com.example.nurpath.domain.model.LearningNode
import com.example.nurpath.domain.model.LessonState
import kotlinx.coroutines.delay
import kotlin.random.Random

// --- ПРЕМИУМ ПАЛИТРА ---
val NeonTeal = Color(0xFF00FFC3)
val DeepSpace = Color(0xFF0B101A)
val GlowGold = Color(0xFFFFD700)
val GlassWhite = Color(0xFFFFFFFF).copy(alpha = 0.1f)
val LockedGray = Color(0xFF2C3E50)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LearningScreen(
    onLessonClick: (Int) -> Unit
) {
    val context = LocalContext.current
    val repository = remember { LearningPathRepository(context) }
    // Получаем плоский список узлов (как раньше, но с правильными статусами)
    val nodes by repository.getLearningPath().collectAsState(initial = emptyList())

    // Группируем узлы по модулям (используя данные из LessonRepository)
    val modules = remember(nodes) {
        val allModules = com.example.nurpath.data.LessonRepository.modules
        allModules.map { module ->
            // Находим соответствующие ноды для этого модуля
            val moduleNodes = nodes.filter { node ->
                module.lessons.any { it.id == node.id }
            }
            // Модуль открыт, если ПЕРВЫЙ урок в нем открыт (не LOCKED)
            val isUnlocked = moduleNodes.firstOrNull()?.state != LessonState.LOCKED

            Triple(module, moduleNodes, isUnlocked)
        }
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Путь Света", fontWeight = FontWeight.ExtraBold, fontSize = 22.sp, letterSpacing = 1.sp, color = Color.White)
                        Text("Ваш личный план", style = MaterialTheme.typography.labelSmall, color = NeonTeal.copy(alpha = 0.8f))
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = Color.Transparent)
            )
        },
        containerColor = DeepSpace
    ) { innerPadding ->
        Box(modifier = Modifier.fillMaxSize()) {
            AtmosphericBackground()

            if (nodes.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator(color = NeonTeal) }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize().padding(innerPadding),
                    contentPadding = PaddingValues(bottom = 40.dp)
                ) {
                    modules.forEach { (module, moduleNodes, isUnlocked) ->
                        // ЗАГОЛОВОК МОДУЛЯ
                        item {
                            ModuleHeader(module.title, module.description, isUnlocked)
                        }

                        if (isUnlocked) {
                            // УРОКИ МОДУЛЯ
                            itemsIndexed(moduleNodes) { index, node ->
                                val isLeft = index % 2 == 0
                                val alignment = if (isLeft) Alignment.CenterStart else Alignment.CenterEnd
                                val horizontalPadding = 60.dp

                                Box(modifier = Modifier.fillMaxWidth().height(160.dp)) {
                                    // Линия (соединяем внутри модуля)
                                    if (index < moduleNodes.size - 1) {
                                        PathConnector(isLeft, node.state, moduleNodes[index + 1].state)
                                    }
                                    // Линия к следующему модулю (от последнего урока)
                                    else if (modules.indexOfFirst { it.first.id == module.id } < modules.size - 1) {
                                        // Рисуем длинную линию вниз (упрощенно)
                                        // PathConnector(...)
                                    }

                                    Box(modifier = Modifier.align(alignment).padding(horizontal = horizontalPadding)) {
                                        PremiumLearningNode(
                                            node = node,
                                            isLeftAligned = isLeft,
                                            onClick = { if (node.state != LessonState.LOCKED) onLessonClick(node.id) }
                                        )
                                    }
                                }
                            }
                        } else {
                            // Если модуль закрыт - показываем заглушку
                            item {
                                Box(modifier = Modifier.fillMaxWidth().height(100.dp), contentAlignment = Alignment.Center) {
                                    Icon(Icons.Default.Lock, null, tint = Color.Gray.copy(alpha = 0.5f), modifier = Modifier.size(40.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ModuleHeader(title: String, desc: String, isUnlocked: Boolean) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(20.dp)
            .background(
                if (isUnlocked) NeonTeal.copy(alpha = 0.1f) else Color.Gray.copy(alpha = 0.1f),
                RoundedCornerShape(16.dp)
            )
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = title,
            color = if (isUnlocked) GlowGold else Color.Gray,
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp
        )
        Text(
            text = desc,
            color = Color.White.copy(alpha = 0.7f),
            fontSize = 12.sp,
            textAlign = TextAlign.Center
        )
    }
}

// --- КРАСИВЫЙ СОЕДИНИТЕЛЬНЫЙ ЛУЧ ---
@Composable
fun PathConnector(isStartLeft: Boolean, currentState: LessonState, nextState: LessonState) {
    // Цвет линии зависит от статуса
    val startColor = if (currentState == LessonState.LOCKED) LockedGray else if (currentState == LessonState.COMPLETED) GlowGold else NeonTeal
    val endColor = if (nextState == LessonState.LOCKED) LockedGray else if (nextState == LessonState.COMPLETED) GlowGold else NeonTeal

    // Анимация "течения" света по линии, если путь открыт
    val infiniteTransition = rememberInfiniteTransition(label = "lineFlow")
    val dashPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 40f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "phase"
    )

    Canvas(modifier = Modifier.fillMaxSize()) {
        val path = Path()
        // Координаты (центры кругов)
        val startX = if (isStartLeft) 100.dp.toPx() else size.width - 100.dp.toPx()
        val endX = if (isStartLeft) size.width - 100.dp.toPx() else 100.dp.toPx()

        val startY = 40.dp.toPx() // Центр текущего
        val endY = size.height + 40.dp.toPx() // Центр следующего

        path.moveTo(startX, startY)
        path.cubicTo(
            startX, size.height * 0.5f,
            endX, size.height * 0.5f,
            endX, endY
        )

        // Рисуем свечение (тень линии)
        if (currentState != LessonState.LOCKED) {
            drawPath(
                path = path,
                color = startColor.copy(alpha = 0.4f),
                style = Stroke(width = 12.dp.toPx(), cap = StrokeCap.Round)
            )
        }

        // Рисуем саму линию
        drawPath(
            path = path,
            brush = Brush.verticalGradient(listOf(startColor, endColor)),
            style = Stroke(
                width = 6.dp.toPx(),
                cap = StrokeCap.Round,
                // Если путь закрыт - делаем пунктир, если открыт - сплошная (или анимированная)
                pathEffect = if (currentState == LessonState.LOCKED) {
                    PathEffect.dashPathEffect(floatArrayOf(15f, 15f), 0f)
                } else if (currentState == LessonState.CURRENT) {
                    PathEffect.dashPathEffect(floatArrayOf(20f, 10f), dashPhase)
                } else {
                    null
                }
            )
        )
    }
}

// --- ПРЕМИУМ УЗЕЛ (КРУГ УРОКА) ---
@Composable
fun PremiumLearningNode(
    node: LearningNode,
    isLeftAligned: Boolean,
    onClick: () -> Unit
) {
    // Пульсация для текущего урока
    val infiniteTransition = rememberInfiniteTransition(label = "nodePulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = if (node.state == LessonState.CURRENT) 1.1f else 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scale"
    )

    val mainColor = when (node.state) {
        LessonState.COMPLETED -> GlowGold
        LessonState.CURRENT -> NeonTeal
        LessonState.LOCKED -> LockedGray
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.width(120.dp) // Ограничиваем ширину текста
    ) {
        // Кнопка-Сфера
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(80.dp)
                .scale(pulseScale)
                .clickable(
                    enabled = node.state != LessonState.LOCKED,
                    onClick = onClick
                )
        ) {
            // 1. Внешнее свечение (Glow)
            if (node.state != LessonState.LOCKED) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            brush = Brush.radialGradient(
                                colors = listOf(mainColor.copy(alpha = 0.5f), Color.Transparent)
                            )
                        )
                        .blur(16.dp)
                )
            }

            // 2. Стеклянная сфера
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(
                        brush = Brush.linearGradient(
                            colors = if (node.state == LessonState.LOCKED) {
                                listOf(Color(0xFF2C3E50), Color(0xFF000000))
                            } else {
                                listOf(mainColor.copy(alpha = 0.8f), mainColor.copy(alpha = 0.3f))
                            }
                        )
                    )
                    .drawBehind {
                        // Блик сверху (эффект стекла)
                        drawCircle(
                            color = Color.White.copy(alpha = 0.3f),
                            radius = size.width / 4,
                            center = center.copy(y = center.y - size.height / 3)
                        )
                    },
                contentAlignment = Alignment.Center
            ) {
                // Иконка
                Icon(
                    imageVector = when (node.state) {
                        LessonState.COMPLETED -> Icons.Default.Check
                        LessonState.CURRENT -> Icons.Default.PlayArrow
                        LessonState.LOCKED -> Icons.Default.Lock
                    },
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(28.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Название урока (на подложке)
        Box(
            modifier = Modifier
                .background(
                    color = if (node.state == LessonState.CURRENT) mainColor.copy(alpha = 0.2f) else GlassWhite,
                    shape = RoundedCornerShape(8.dp)
                )
                .padding(horizontal = 8.dp, vertical = 4.dp)
        ) {
            Text(
                text = node.title,
                color = if (node.state == LessonState.LOCKED) Color.Gray else Color.White,
                fontWeight = if (node.state == LessonState.CURRENT) FontWeight.Bold else FontWeight.Normal,
                fontSize = 13.sp,
                textAlign = TextAlign.Center,
                lineHeight = 16.sp
            )
        }
    }
}

// --- АТМОСФЕРНЫЙ ФОН ---
@Composable
fun AtmosphericBackground() {
    // Градиент
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF0F2027), Color(0xFF203A43), Color(0xFF2C5364))
                )
            )
    )

    // Плавающие частицы
    val particles = remember { List(25) { ParticleData(Random.nextFloat(), Random.nextFloat(), Random.nextFloat()) } }

    Canvas(modifier = Modifier.fillMaxSize()) {
        particles.forEach { p ->
            drawCircle(
                color = Color.White.copy(alpha = p.alpha * 0.3f),
                radius = p.size * 3.dp.toPx(),
                center = Offset(
                    x = p.x * size.width,
                    y = p.y * size.height
                )
            )
        }
    }
}

private data class ParticleData(val x: Float, val y: Float, val alpha: Float, val size: Float = Random.nextFloat() + 1f)