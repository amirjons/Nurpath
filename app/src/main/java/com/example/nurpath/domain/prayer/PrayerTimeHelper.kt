package com.example.nurpath.domain.prayer

import com.batoulapps.adhan.CalculationMethod
import com.batoulapps.adhan.Coordinates
import com.batoulapps.adhan.Madhab
import com.batoulapps.adhan.Prayer
import com.batoulapps.adhan.PrayerTimes
import com.batoulapps.adhan.data.DateComponents
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

object PrayerTimeHelper {

    // Теперь храним имя и реальное время (Date)
    data class PrayerInfo(val name: String, val time: Date)

    // Новая модель для результата
    data class PrayerResult(
        val prayerTimes: List<PrayerInfo>, // Список всех намазов
        val nextPrayer: PrayerInfo?,       // Какой следующий
        val countdown: String              // Строка "ЧЧ:ММ:СС" до него
    )

    fun getPrayerTimes(latitude: Double, longitude: Double, isHanafi: Boolean): List<PrayerInfo> {
        val coordinates = Coordinates(latitude, longitude)
        val date = DateComponents.from(Date())
        val params = CalculationMethod.MUSLIM_WORLD_LEAGUE.parameters
        params.madhab = if (isHanafi) Madhab.HANAFI else Madhab.SHAFI

        val prayerTimes = PrayerTimes(coordinates, date, params)

        return listOf(
            PrayerInfo("Фаджр", prayerTimes.fajr),
            PrayerInfo("Восход", prayerTimes.sunrise),
            PrayerInfo("Зухр", prayerTimes.dhuhr),
            PrayerInfo("Аср", prayerTimes.asr),
            PrayerInfo("Магриб", prayerTimes.maghrib),
            PrayerInfo("Иша", prayerTimes.isha)
        )
    }

    // Эта функция будет считать таймер
    // ... внутри PrayerTimeHelper ...

    fun calculateCountdown(prayerTimes: List<PrayerInfo>): Pair<PrayerInfo?, String> {
        val now = Date()

        // 1. Ищем намаз, который будет ПОЗЖЕ текущего времени
        var nextPrayer = prayerTimes.find { it.time.after(now) }
        var targetTime = nextPrayer?.time?.time

        // 2. Если такого нет (значит, Иша уже прошла, сейчас ночь), то следующий - это ФАДЖР ЗАВТРА
        if (nextPrayer == null) {
            val fajrToday = prayerTimes.first() // Берем Фаджр
            nextPrayer = fajrToday
            // Добавляем 24 часа (86400000 мс) к времени сегодняшнего Фаджра
            targetTime = fajrToday.time.time + 86400000
        }

        // 3. Считаем разницу
        if (targetTime != null) {
            val diff = targetTime - now.time
            val hours = (diff / (1000 * 60 * 60))
            val minutes = (diff / (1000 * 60)) % 60
            val seconds = (diff / 1000) % 60

            return Pair(nextPrayer, String.format("%02d:%02d:%02d", hours, minutes, seconds))
        }

        return Pair(null, "00:00:00")
    }

    // ... (старые классы PrayerInfo, PrayerResult оставляем) ...

    data class RamadanDay(
        val dayIndex: Int,
        val date: String,
        val suhoor: String,
        val iftar: String
    )

    // --- ОБНОВЛЕННАЯ ФУНКЦИЯ КАЛЕНДАРЯ ---
    fun getRamadanCalendar(latitude: Double, longitude: Double, isHanafi: Boolean): List<RamadanDay> {
        val coordinates = Coordinates(latitude, longitude)
        val params = CalculationMethod.MUSLIM_WORLD_LEAGUE.parameters
        params.madhab = if (isHanafi) Madhab.HANAFI else Madhab.SHAFI

        // УСТАНАВЛИВАЕМ ДАТУ НАЧАЛА РАМАДАНА 2026
        val calendar = java.util.Calendar.getInstance()
        calendar.set(2026, java.util.Calendar.FEBRUARY, 18) // 18 Февраля 2026

        val formatterTime = SimpleDateFormat("HH:mm", Locale.getDefault())
        val formatterDate = SimpleDateFormat("d MMM", Locale("ru"))

        val list = mutableListOf<RamadanDay>()

        for (i in 0 until 30) {
            val dateComponents = DateComponents.from(calendar.time)
            val prayerTimes = PrayerTimes(coordinates, dateComponents, params)

            list.add(
                RamadanDay(
                    dayIndex = i + 1,
                    date = formatterDate.format(calendar.time),
                    suhoor = formatterTime.format(prayerTimes.fajr),
                    iftar = formatterTime.format(prayerTimes.maghrib)
                )
            )
            calendar.add(java.util.Calendar.DAY_OF_YEAR, 1)
        }
        return list
    }

    // --- НОВАЯ ФУНКЦИЯ: ДНИ ДО РАМАДАНА ---
    fun getDaysUntilRamadan(): String {
        val now = java.util.Calendar.getInstance()
        val ramadanStart = java.util.Calendar.getInstance()
        ramadanStart.set(2026, java.util.Calendar.FEBRUARY, 18) // Дата начала

        val diffMillis = ramadanStart.timeInMillis - now.timeInMillis

        if (diffMillis < 0) return "Рамадан наступил!"

        val days = diffMillis / (24 * 60 * 60 * 1000)
        return "$days"
    }
}