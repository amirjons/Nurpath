package com.example.nurpath.data

import android.content.Context
import com.example.nurpath.data.database.AppDatabase
import com.example.nurpath.domain.model.LearningNode
import com.example.nurpath.domain.model.LearningProgress
import com.example.nurpath.domain.model.LessonState
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class LearningPathRepository(context: Context) {
    private val dao = AppDatabase.getDatabase(context).prayerDao()

    // Берем статический список уроков (как было раньше)
    private val allLessons = LessonRepository.getLessons()

    // Получаем "Живой" список узлов с актуальными статусами
    fun getLearningPath(): Flow<List<LearningNode>> {
        return dao.getAllProgress().map { progressList ->
            val completedIds = progressList.filter { it.isCompleted }.map { it.lessonId }.toSet()

            // Логика:
            // 1. Если урок пройден -> COMPLETED
            // 2. Если предыдущий пройден (или это первый урок) -> CURRENT
            // 3. Иначе -> LOCKED

            var isNextAvailable = true // Первый урок всегда доступен

            allLessons.mapIndexed { index, lesson ->
                val isCompleted = completedIds.contains(lesson.id)

                val state = when {
                    isCompleted -> {
                        isNextAvailable = true // Следующий тоже будет доступен
                        LessonState.COMPLETED
                    }
                    isNextAvailable -> {
                        isNextAvailable = false // Дальше закрываем цепочку
                        LessonState.CURRENT
                    }
                    else -> LessonState.LOCKED
                }

                LearningNode(
                    id = lesson.id,
                    title = lesson.title,
                    description = lesson.description,
                    state = state,
                    position = index + 1
                )
            }
        }
    }

    // Когда пользователь прошел урок
    suspend fun completeLesson(lessonId: Int) {
        dao.updateLessonProgress(LearningProgress(lessonId, true))
    }
}