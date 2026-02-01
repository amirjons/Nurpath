package com.example.nurpath.presentation.learning

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.nurpath.data.LearningPathRepository
import com.example.nurpath.data.LessonRepository
import com.example.nurpath.domain.model.Question
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun QuizScreen(
    lessonId: Int,
    onQuizFinished: (Boolean, Int) -> Unit, // (Прошел ли, Счет)
    onClose: () -> Unit
) {
    val lesson = remember { LessonRepository.getLessonById(lessonId) }
    val questions = lesson?.questions ?: emptyList()

    // Состояния игры
    var currentQuestionIndex by remember { mutableIntStateOf(0) }
    var score by remember { mutableIntStateOf(0) }
    var timeLeft by remember { mutableFloatStateOf(1f) } // 1.0 = 100% времени
    var isGameOver by remember { mutableStateOf(false) }
    var isWin by remember { mutableStateOf(false) }

    // Для таймера
    var ticks by remember { mutableIntStateOf(0) }
    val maxTime = questions.getOrNull(currentQuestionIndex)?.timeLimitSeconds ?: 15

    // Таймер
    LaunchedEffect(currentQuestionIndex, isGameOver) {
        if (!isGameOver) {
            ticks = 0
            while (ticks < maxTime * 10) { // Обновляем каждые 0.1 сек
                delay(100)
                ticks++
                timeLeft = 1f - (ticks.toFloat() / (maxTime * 10))
            }
            // Время вышло -> Неправильный ответ
            if (!isGameOver) {
                // Переход к следующему (как будто ответил неверно)
                if (currentQuestionIndex < questions.size - 1) {
                    currentQuestionIndex++
                } else {
                    // Конец игры
                    isGameOver = true
                }
            }
        }
    }

    // Проверка победы в конце
    LaunchedEffect(isGameOver) {
        if (isGameOver) {
            val percentage = (score.toFloat() / questions.size) * 100
            isWin = percentage >= lesson!!.minScoreToPass
        }
    }

    if (lesson == null || questions.isEmpty()) return

    if (isGameOver) {
        // ЭКРАН РЕЗУЛЬТАТА
        QuizResultScreen(score, questions.size, isWin, onQuizFinished)
    } else {
        // ЭКРАН ВОПРОСА
        val currentQuestion = questions[currentQuestionIndex]

        Scaffold(
            containerColor = Color(0xFF0F1724)
        ) { padding ->
            Column(
                modifier = Modifier
                    .padding(padding)
                    .padding(16.dp)
                    .fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Шапка: Прогресс и Таймер
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Вопрос ${currentQuestionIndex + 1}/${questions.size}", color = Color.Gray)

                    // Кружок таймера
                    Box(contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(
                            progress = { timeLeft },
                            color = if (timeLeft > 0.3f) Color(0xFF00E676) else Color(0xFFFF5252),
                            modifier = Modifier.size(40.dp)
                        )
                        Text("${maxTime - ticks/10}", color = Color.White, fontSize = 12.sp)
                    }
                }

                Spacer(modifier = Modifier.height(32.dp))

                // Текст вопроса
                Text(
                    text = currentQuestion.text,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.height(120.dp) // Фикс высота
                )

                Spacer(modifier = Modifier.height(32.dp))

                // Варианты ответов
                currentQuestion.options.forEachIndexed { index, text ->
                    QuizOptionButton(
                        text = text,
                        onClick = {
                            if (index == currentQuestion.correctOptionIndex) {
                                score++
                            }
                            // Следующий вопрос
                            if (currentQuestionIndex < questions.size - 1) {
                                currentQuestionIndex++
                            } else {
                                isGameOver = true
                            }
                        }
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                }
            }
        }
    }
}

@Composable
fun QuizOptionButton(text: String, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(60.dp),
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = Color(0xFF1E293B)
        )
    ) {
        Text(text, fontSize = 16.sp, color = Color.White)
    }
}

@Composable
fun QuizResultScreen(score: Int, total: Int, isWin: Boolean, onFinish: (Boolean, Int) -> Unit) {
    val color = if (isWin) Color(0xFF00E676) else Color(0xFFFF5252)
    val title = if (isWin) "Ма ша Аллах!" else "Попробуйте еще раз"

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0F1724)),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = if (isWin) Icons.Default.Check else Icons.Default.Close,
            contentDescription = null,
            tint = color,
            modifier = Modifier.size(100.dp)
        )
        Spacer(modifier = Modifier.height(24.dp))
        Text(title, fontSize = 32.sp, fontWeight = FontWeight.Bold, color = Color.White)
        Spacer(modifier = Modifier.height(16.dp))
        Text("Ваш счет: $score из $total", fontSize = 20.sp, color = Color.Gray)

        Spacer(modifier = Modifier.height(48.dp))

        Button(
            onClick = { onFinish(isWin, score) },
            colors = ButtonDefaults.buttonColors(containerColor = color),
            modifier = Modifier
                .fillMaxWidth(0.7f)
                .height(56.dp)
        ) {
            Text(if (isWin) "Продолжить" else "Повторить", fontSize = 18.sp, color = Color.Black)
        }
    }
}