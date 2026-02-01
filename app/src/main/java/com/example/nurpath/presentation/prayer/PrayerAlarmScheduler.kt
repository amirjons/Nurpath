package com.example.nurpath.presentation.prayer

import android.annotation.SuppressLint
import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.annotation.RequiresApi
import com.example.nurpath.domain.prayer.PrayerTimeHelper
import java.util.Calendar

class PrayerAlarmScheduler(private val context: Context) {

    private val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

    @RequiresApi(Build.VERSION_CODES.S)
    @SuppressLint("ScheduleExactAlarm")
    fun schedulePrayers(latitude: Double, longitude: Double, isHanafi: Boolean) {

        // --- ИСПРАВЛЕНО: Используем новую функцию getPrayerTimes ---
        val prayers = PrayerTimeHelper.getPrayerTimes(latitude, longitude, isHanafi)

        prayers.forEach { prayerInfo -> // prayerInfo - это теперь объект PrayerInfo

            // --- ИСПРАВЛЕНО: prayerInfo.time - это уже объект Date, парсить не нужно ---
            val calendar = Calendar.getInstance().apply {
                time = prayerInfo.time // Просто присваиваем время
            }

            // Если время уже прошло сегодня - не ставим будильник
            if (calendar.timeInMillis > System.currentTimeMillis()) {
                // --- ИСПРАВЛЕНО: Передаем prayerInfo.name ---
                scheduleNotification(prayerInfo.name, calendar.timeInMillis)
            }
        }
    }

    @RequiresApi(Build.VERSION_CODES.S)
    @SuppressLint("ScheduleExactAlarm")
    private fun scheduleNotification(prayerName: String, timeInMillis: Long) {
        val intent = Intent(context, PrayerReceiver::class.java).apply {
            putExtra("prayer_name", prayerName)
        }

        val pendingIntent = PendingIntent.getBroadcast(
            context,
            prayerName.hashCode(),
            intent,
            // --- ИСПРАВЛЕНО ---
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // Проверяем, есть ли разрешение на точный будильник
        if (alarmManager.canScheduleExactAlarms()) {
            alarmManager.setExactAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                timeInMillis,
                pendingIntent
            )
        }
    }
}