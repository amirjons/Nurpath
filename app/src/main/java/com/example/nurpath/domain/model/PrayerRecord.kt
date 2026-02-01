package com.example.nurpath.domain.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "daily_progress")
data class DailyProgress(
    @PrimaryKey val date: String, // "2024-03-15" - это уникальный ключ дня
    val fajr: Boolean = false,
    val dhuhr: Boolean = false,
    val asr: Boolean = false,
    val maghrib: Boolean = false,
    val isha: Boolean = false,
    val quranAyahsRead: Int = 0, // Количество прочитанных аятов
    val zikrCount: Int = 0       // Количество зикров
)