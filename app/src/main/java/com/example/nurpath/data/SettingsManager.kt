package com.example.nurpath.data

import android.content.Context
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import androidx.glance.appwidget.updateAll
import com.example.nurpath.presentation.widget.PrayerWidget
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore by preferencesDataStore(name = "settings")

// Модель для координат
data class UserLocation(val latitude: Double, val longitude: Double)

@Singleton
class SettingsManager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    companion object {
        val IS_DARK_THEME = booleanPreferencesKey("is_dark_theme")
        val IS_HANAFI = booleanPreferencesKey("is_hanafi")
        val CITY_NAME = stringPreferencesKey("city_name")
        val LATITUDE = doublePreferencesKey("latitude")
        val LONGITUDE = doublePreferencesKey("longitude")
        val RECITER_ID = stringPreferencesKey("reciter_id")
        val BOOKMARK_SURAH_ID = intPreferencesKey("bookmark_surah")
        val BOOKMARK_AYAH_INDEX = intPreferencesKey("bookmark_ayah")
        val BOOKMARK_SURAH_NAME = stringPreferencesKey("bookmark_name")
        val IS_FIRST_LAUNCH = booleanPreferencesKey("is_first_launch")
    }

    // --- ВОТ ЭТО НУЖНО ДЛЯ QIBLA VIEWMODEL ---
    val userLocationFlow: Flow<UserLocation> = context.dataStore.data
        .map { preferences ->
            UserLocation(
                latitude = preferences[LATITUDE] ?: 55.7558,
                longitude = preferences[LONGITUDE] ?: 37.6173
            )
        }
    // -----------------------------------------

    val settingsFlow: Flow<UserSettings> = context.dataStore.data
        .map { preferences ->
            UserSettings(
                isDarkTheme = preferences[IS_DARK_THEME] ?: false,
                isHanafi = preferences[IS_HANAFI] ?: false,
                cityName = preferences[CITY_NAME] ?: "Москва (Авто)",
                lat = preferences[LATITUDE] ?: 55.7558,
                lon = preferences[LONGITUDE] ?: 37.6173,
                reciterId = preferences[RECITER_ID] ?: "Alafasy_128kbps",
                bookmarkSurahId = preferences[BOOKMARK_SURAH_ID] ?: -1,
                bookmarkAyahIndex = preferences[BOOKMARK_AYAH_INDEX] ?: 0,
                bookmarkSurahName = preferences[BOOKMARK_SURAH_NAME] ?: "",
                isFirstLaunch = preferences[IS_FIRST_LAUNCH] ?: true
            )
        }

    private suspend fun updateWidgets() {
        try { PrayerWidget().updateAll(context) } catch (e: Exception) { e.printStackTrace() }
    }

    suspend fun saveTheme(isDark: Boolean) { context.dataStore.edit { it[IS_DARK_THEME] = isDark } }
    suspend fun saveMadhab(isHanafi: Boolean) {
        context.dataStore.edit { it[IS_HANAFI] = isHanafi }
        updateWidgets()
    }
    suspend fun saveLocation(name: String, lat: Double, lon: Double) {
        context.dataStore.edit { preferences ->
            preferences[CITY_NAME] = name
            preferences[LATITUDE] = lat
            preferences[LONGITUDE] = lon
        }
        updateWidgets()
    }
    suspend fun saveReciter(id: String) { context.dataStore.edit { it[RECITER_ID] = id } }
    suspend fun saveBookmark(surahId: Int, ayahIndex: Int, surahName: String) {
        context.dataStore.edit { preferences ->
            preferences[BOOKMARK_SURAH_ID] = surahId
            preferences[BOOKMARK_AYAH_INDEX] = ayahIndex
            preferences[BOOKMARK_SURAH_NAME] = surahName
        }
    }
    suspend fun clearBookmark() {
        context.dataStore.edit { preferences ->
            preferences[BOOKMARK_SURAH_ID] = -1
            preferences[BOOKMARK_AYAH_INDEX] = 0
            preferences[BOOKMARK_SURAH_NAME] = ""
        }
    }
    suspend fun setFirstLaunchCompleted() { context.dataStore.edit { it[IS_FIRST_LAUNCH] = false } }
}

annotation class UserSettings(
    val isDarkTheme: Boolean,
    val isHanafi: Boolean,
    val cityName: String,
    val lat: Double,
    val lon: Double,
    val reciterId: String,
    val bookmarkSurahId: Int,
    val bookmarkAyahIndex: Int,
    val bookmarkSurahName: String,
    val isFirstLaunch: Boolean
)
