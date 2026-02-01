package com.example.nurpath.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.nurpath.domain.model.DailyProgress
import com.example.nurpath.domain.model.LearningProgress


// ВАЖНО: Добавили LearningProgress::class в список entities
@Database(entities = [DailyProgress::class, LearningProgress::class], version = 3)
abstract class AppDatabase : RoomDatabase() {
    abstract fun prayerDao(): PrayerDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "nurpath_db"
                )
                    // Если ты меняешь структуру БД (добавляешь таблицы) на живом приложении,
                    // обычно нужна миграция. Для разработки можно использовать fallbackToDestructiveMigration(),
                    // чтобы при изменении БД она просто пересоздавалась (теряя данные), а не крашилась.
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}