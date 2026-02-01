package com.example.nurpath.domain.model

data class Question(
    val id: Int,
    val text: String,
    val options: List<String>, // 4 варианта ответа
    val correctOptionIndex: Int, // Индекс правильного (0, 1, 2 или 3)
    val timeLimitSeconds: Int = 15 // Время на этот вопрос
)

data class Lesson(
    val id: Int,
    val title: String,
    val description: String, // Это теория
    val duration: String,
    val category: String,
    val imageRes: Int? = null,
    val audioRes: Int? = null,
    val questions: List<Question> = emptyList(), // <-- НОВОЕ: Вопросы
    val minScoreToPass: Int = 70 // Процент для прохождения
)