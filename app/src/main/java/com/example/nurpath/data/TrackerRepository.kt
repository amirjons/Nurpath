package com.example.nurpath.data

import android.content.Context
import com.example.nurpath.data.database.AppDatabase
import com.example.nurpath.domain.model.DailyProgress
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull

class TrackerRepository(context: Context) {
    private val dao = AppDatabase.getDatabase(context).prayerDao()

    fun getDayProgress(date: String): Flow<DailyProgress?> = dao.getProgress(date)

    suspend fun updatePrayer(date: String, prayerName: String, isDone: Boolean) {
        val current = dao.getProgress(date).firstOrNull() ?: DailyProgress(date)
        val updated = when(prayerName) {
            "Фаджр" -> current.copy(fajr = isDone)
            "Зухр" -> current.copy(dhuhr = isDone)
            "Аср" -> current.copy(asr = isDone)
            "Магриб" -> current.copy(maghrib = isDone)
            "Иша" -> current.copy(isha = isDone)
            else -> current
        }
        dao.insertOrUpdate(updated)
    }

    suspend fun addQuranProgress(date: String, ayahs: Int) {
        val current = dao.getProgress(date).firstOrNull() ?: DailyProgress(date)
        dao.insertOrUpdate(current.copy(quranAyahsRead = current.quranAyahsRead + ayahs))
    }

    suspend fun addZikrProgress(date: String, count: Int) {
        val current = dao.getProgress(date).firstOrNull() ?: DailyProgress(date)
        dao.insertOrUpdate(current.copy(zikrCount = current.zikrCount + count))
    }
}