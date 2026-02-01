package com.example.nurpath.data

import android.content.Context
import com.example.nurpath.domain.model.Ayah
import com.example.nurpath.domain.model.Surah
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class QuranRepository(private val context: Context) {

    // Временные классы, которые точно повторяют структуру твоих JSON файлов.
    private data class TempAyah(val id: Int, val text: String, val transliteration: String?, val translation: String?)
    private data class TempSurah(val id: Int, val name: String, val transliteration: String, val translation: String, val total_verses: Int, val verses: List<TempAyah>)

    // Ленивая загрузка: "склеиваем" данные один раз при первом обращении.
    private val allSurahs: List<Surah> by lazy {
        try {
            // Читаем оба файла
            val fullJson = context.assets.open("quran_full.json").bufferedReader().use { it.readText() }
            val ruJson = context.assets.open("quran_ru.json").bufferedReader().use { it.readText() }

            val type = object : TypeToken<List<TempSurah>>() {}.type
            val surahsFull: List<TempSurah> = Gson().fromJson(fullJson, type)
            val surahsRussian: List<TempSurah> = Gson().fromJson(ruJson, type)

            // Для быстрого поиска превращаем русский список в карту (Map)
            val russianSurahsMap = surahsRussian.associateBy { it.id }

            // Проходим по основному списку (с транслитерацией) и "склеиваем" его с русским
            surahsFull.map { surahFull ->
                val surahRussian = russianSurahsMap[surahFull.id]
                val russianAyahsMap = surahRussian?.verses?.associateBy { it.id }

                val mergedVerses = surahFull.verses.map { ayahFull ->
                    val ayahRussian = russianAyahsMap?.get(ayahFull.id)
                    Ayah(
                        id = ayahFull.id,
                        text = ayahFull.text,
                        transliteration = ayahFull.transliteration ?: "",
                        translation = ayahRussian?.translation ?: "Перевод не найден"
                    )
                }

                Surah(
                    id = surahFull.id,
                    name = surahFull.name,
                    transliteration = surahFull.transliteration,
                    translation = surahRussian?.translation ?: surahFull.translation,
                    total_verses = surahFull.total_verses,
                    verses = mergedVerses
                )
            }
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }

    // Эта функция просто возвращает уже готовый "склеенный" список сур
    fun getSurahs(): List<Surah> {
        return allSurahs
    }

    // Эта функция находит нужную суру и возвращает ее "склеенные" аяты
    fun getAyahsForSurah(surahId: Int): List<Ayah> {
        return allSurahs.find { it.id == surahId }?.verses ?: emptyList()
    }
    fun getSurahById(id: Int): Surah? {
        return allSurahs.find { it.id == id }
    }
}