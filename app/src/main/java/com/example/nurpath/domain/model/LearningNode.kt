package com.example.nurpath.domain.model

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class LessonState {
    LOCKED,     // Замок (серый)
    CURRENT,    // Текущий (пульсирует, цветной)
    COMPLETED   // Пройден (галочка, золотой)
}

@Entity(tableName = "learning_progress")
data class LearningProgress(
    @PrimaryKey val lessonId: Int,
    val isCompleted: Boolean = false
)

// Модель для отрисовки на экране (объединяет данные урока и его статус)
data class LearningNode(
    val id: Int,
    val title: String,
    val description: String,
    val state: LessonState,
    val position: Int // Порядковый номер 1, 2, 3...
)