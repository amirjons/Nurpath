package com.example.nurpath.data.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.nurpath.domain.model.DailyProgress
import com.example.nurpath.domain.model.LearningProgress
import kotlinx.coroutines.flow.Flow

@Dao
interface PrayerDao {
    @Query("SELECT * FROM daily_progress WHERE date = :date")
    fun getProgress(date: String): Flow<DailyProgress?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdate(progress: DailyProgress)

    // Получить историю за последние 7 дней (для визуализации "засыхания" сада)
    @Query("SELECT * FROM daily_progress ORDER BY date DESC LIMIT 7")
    fun getLastWeekProgress(): Flow<List<DailyProgress>>

    @Query("SELECT * FROM learning_progress")
    fun getAllProgress(): Flow<List<LearningProgress>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun updateLessonProgress(progress: LearningProgress)
}