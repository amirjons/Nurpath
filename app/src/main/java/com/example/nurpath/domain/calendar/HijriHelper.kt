package com.example.nurpath.domain.calendar

import android.os.Build
import androidx.annotation.RequiresApi
import java.time.LocalDate
import java.time.chrono.HijrahDate
import java.time.format.DateTimeFormatter
import java.util.Locale

object HijriHelper {

    data class IslamicEvent(
        val title: String,
        val hijriDate: String, // "1 Рамадан"
        val gregorianDate: String, // "18 Февраля"
        val description: String
    )

    // Массив названий месяцев на русском (стандартные могут быть на английском)
    private val hijriMonths = listOf(
        "Мухаррам", "Сафар", "Раби уль-Авваль", "Раби ус-Сани",
        "Джумада аль-Уля", "Джумада ас-Сани", "Раджаб", "Шаабан",
        "Рамадан", "Шавваль", "Зуль-Када", "Зуль-Хиджа"
    )

    @RequiresApi(Build.VERSION_CODES.O)
    fun getTodayHijri(): String {
        val today = HijrahDate.now()
        // monthValue возвращает 1..12, а массив 0..11
        val monthName = hijriMonths[today.get(java.time.temporal.ChronoField.MONTH_OF_YEAR) - 1]
        val day = today.get(java.time.temporal.ChronoField.DAY_OF_MONTH)
        val year = today.get(java.time.temporal.ChronoField.YEAR)

        return "$day $monthName $year"
    }

    @RequiresApi(Build.VERSION_CODES.O)
    fun getUpcomingEvents(): List<IslamicEvent> {
        val today = HijrahDate.now()
        val currentYear = today.get(java.time.temporal.ChronoField.YEAR)

        // Список событий (Месяц (1-12), День, Название, Описание)
        val eventsData = listOf(
            Triple(1, 1, "Исламский Новый Год") to "Начало месяца Мухаррам",
            Triple(1, 10, "День Ашура") to "День поминовения пророков",
            Triple(3, 12, "Мавлид ан-Наби") to "День рождения Пророка Мухаммада ﷺ",
            Triple(7, 27, "Ночь Мирадж") to "Ночь вознесения Пророка ﷺ",
            Triple(9, 1, "Начало Рамадана") to "Первый день обязательного поста",
            Triple(9, 21, "Ночь Могущества") to "Ляйлят уль-Кадр (примерная дата)",
            Triple(10, 1, "Ураза-Байрам") to "Ид аль-Фитр, праздник разговения",
            Triple(12, 9, "День Арафа") to "Самый важный день Хаджа",
            Triple(12, 10, "Курбан-Байрам") to "Ид аль-Адха, праздник жертвоприношения"
        )

        val result = mutableListOf<IslamicEvent>()
        val formatter = DateTimeFormatter.ofPattern("d MMMM yyyy", Locale("ru"))

        for ((data, desc) in eventsData) {
            val (month, day, title) = data

            // Пытаемся создать дату в текущем году Хиджры
            var eventDate = HijrahDate.of(currentYear, month, day)

            // Если это событие уже прошло в этом году, берем следующий год
            if (eventDate.isBefore(today)) {
                eventDate = HijrahDate.of(currentYear + 1, month, day)
            }

            // Конвертируем в обычную дату (LocalDate)
            val gregorianDate = LocalDate.from(eventDate)

            result.add(
                IslamicEvent(
                    title = title,
                    hijriDate = "$day ${hijriMonths[month - 1]}",
                    gregorianDate = gregorianDate.format(formatter),
                    description = desc
                )
            )
        }

        // Сортируем по дате (ближайшие сверху)
        return result.sortedBy {
            LocalDate.parse(it.gregorianDate, formatter)
        }
    }
}