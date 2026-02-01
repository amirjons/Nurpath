package com.example.nurpath.presentation.widget

import android.annotation.SuppressLint
import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.action.clickable
import androidx.glance.action.actionStartActivity
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.*
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.example.nurpath.MainActivity
import com.example.nurpath.data.SettingsManager
import com.example.nurpath.domain.prayer.PrayerTimeHelper
import java.text.SimpleDateFormat
import java.util.Locale

class PrayerWidget : GlanceAppWidget() {

    @SuppressLint("RestrictedApi")
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        provideContent {
            GlanceTheme {
                // 1. Подключаем настройки
                val settingsManager = SettingsManager(context)
                val settings by settingsManager.settingsFlow.collectAsState(initial = null)

                if (settings != null) {
                    // 2. Получаем список намазов (List<PrayerInfo>)
                    val prayers = PrayerTimeHelper.getPrayerTimes(
                        settings!!.lat,
                        settings!!.lon,
                        settings!!.isHanafi
                    )

                    // 3. Определяем индекс следующего намаза
                    val nextPrayerIndex = getNextPrayerIndex(prayers)

                    // 4. Рисуем контент
                    PrayerWidgetContent(
                        cityName = settings!!.cityName,
                        prayers = prayers,
                        nextPrayerIndex = nextPrayerIndex
                    )
                } else {
                    // Экран загрузки
                    Box(
                        modifier = GlanceModifier
                            .fillMaxSize()
                            .background(Color(0xFF0F1724)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Загрузка...",
                            style = TextStyle(color = ColorProvider(Color.White))
                        )
                    }
                }
            }
        }
    }

    // Логика определения следующего намаза
    // Используем PrayerTimeHelper.PrayerInfo
    private fun getNextPrayerIndex(prayers: List<PrayerTimeHelper.PrayerInfo>): Int {
        val now = System.currentTimeMillis()

        // it.time - это объект Date, берем .time чтобы получить Long (миллисекунды)
        return prayers.indexOfFirst { it.time.time > now }.let {
            if (it == -1) 0 else it // Если все прошли (ночь), показываем первый (Фаджр)
        }
    }
}

@SuppressLint("RestrictedApi")
@Composable
fun PrayerWidgetContent(
    cityName: String,
    prayers: List<PrayerTimeHelper.PrayerInfo>,
    nextPrayerIndex: Int
) {
    // Цвета
    val backgroundColor = Color(0xFF0F1724)
    val accentColor = Color(0xFF1DE9B6)
    val highlightColor = Color(0xFF2A3B55)
    val goldColor = Color(0xFFFFD700)

    Column(
        modifier = GlanceModifier
            .fillMaxSize() // Занимаем всю площадь, которую дал Android
            .background(backgroundColor)
            .padding(12.dp)
            .cornerRadius(16.dp)
            .clickable(actionStartActivity<MainActivity>()),
        horizontalAlignment = Alignment.CenterHorizontally,
        // ВАЖНО: Центрируем контент по вертикали, чтобы убрать дыру внизу
        verticalAlignment = Alignment.CenterVertically
    ) {
        // --- ГОРОД ---
        Text(
            text = cityName,
            style = TextStyle(
                color = ColorProvider(Color.White.copy(alpha = 0.7f)),
                fontSize = 12.sp, // Чуть крупнее
                fontWeight = FontWeight.Medium
            )
        )

        // Добавляем небольшой отступ после города
        Spacer(modifier = GlanceModifier.height(12.dp))

        // --- СПИСОК ---
        Column(
            modifier = GlanceModifier.fillMaxWidth(),
            // Распределяем элементы внутри списка, если места много
            verticalAlignment = Alignment.CenterVertically
        ) {
            val formatter = SimpleDateFormat("HH:mm", Locale.getDefault())

            prayers.forEachIndexed { index, prayer ->
                if (prayer.name != "Восход") {
                    val isNext = index == nextPrayerIndex

                    Row(
                        modifier = GlanceModifier
                            .fillMaxWidth()
                            // Увеличиваем вертикальный отступ (было 2.dp, стало 4.dp)
                            // Это визуально растянет список и уберет пустоту
                            .padding(vertical = 4.dp)
                            .background(if (isNext) highlightColor else Color.Transparent)
                            .cornerRadius(8.dp)
                            .padding(horizontal = 8.dp, vertical = 6.dp), // Внутренний отступ плашки
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Название
                        Text(
                            text = prayer.name,
                            style = TextStyle(
                                color = ColorProvider(if (isNext) goldColor else accentColor),
                                fontSize = 14.sp, // Чуть крупнее шрифт
                                fontWeight = if (isNext) FontWeight.Bold else FontWeight.Normal
                            ),
                            modifier = GlanceModifier.defaultWeight()
                        )

                        // Время
                        Text(
                            text = formatter.format(prayer.time),
                            style = TextStyle(
                                color = ColorProvider(Color.White),
                                fontSize = 14.sp, // Чуть крупнее шрифт
                                fontWeight = if (isNext) FontWeight.Bold else FontWeight.Normal
                            )
                        )
                    }
                }
            }
        }
    }
}