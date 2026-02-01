package com.example.nurpath.presentation.detail

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.nurpath.common.formatDescription
import com.example.nurpath.data.LearningPathRepository
import com.example.nurpath.data.LessonRepository
import kotlinx.coroutines.launch
import com.example.nurpath.common.formatDescription

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LessonDetailScreen(
    lessonId: Int,
    onBackClick: () -> Unit,
    onStartQuiz: (Int) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    // Подключаем репозиторий для сохранения прогресса
    val pathRepository = remember { LearningPathRepository(context) }

    val lesson = LessonRepository.getLessonById(lessonId)

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Урок") },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Назад"
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        if (lesson != null) {
            Column(
                modifier = Modifier
                    .padding(innerPadding)
                    .fillMaxSize()
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                Text(
                    text = lesson.category.uppercase(),
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = lesson.title,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    lineHeight = 34.sp
                )
                Spacer(modifier = Modifier.height(16.dp))

                if (lesson.imageRes != null) {
                    Image(
                        painter = painterResource(id = lesson.imageRes),
                        contentDescription = null,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp)),
                        contentScale = ContentScale.FillWidth
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                }

                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    shape = MaterialTheme.shapes.small
                ) {
                    Text(
                        text = "⏱ Время чтения: ${lesson.duration}",
                        modifier = Modifier.padding(8.dp),
                        fontSize = 14.sp
                    )
                }
                Spacer(modifier = Modifier.height(24.dp))

                if (lesson.audioRes != null) {
                    AudioPlayer(audioResId = lesson.audioRes)
                    Spacer(modifier = Modifier.height(24.dp))
                }

                val styledText = formatDescription(
                    description = lesson.description,
                    boldColor = MaterialTheme.colorScheme.primary // Жирный текст будет цветом темы
                )

                Text(
                    text = styledText,
                    fontSize = 18.sp,
                    lineHeight = 28.sp,
                    color = MaterialTheme.colorScheme.onBackground
                )

                Spacer(modifier = Modifier.height(40.dp))

                Button(
                    onClick = { onStartQuiz(lessonId) }, // Переход на тест
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                ) {
                    Text("Пройти тест", fontSize = 18.sp)
                }

                Spacer(modifier = Modifier.height(24.dp))
            }
        } else {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Урок не найден :(")
            }
        }
    }
}