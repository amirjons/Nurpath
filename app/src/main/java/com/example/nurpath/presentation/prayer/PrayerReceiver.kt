package com.example.nurpath.presentation.prayer

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.net.Uri
import android.os.Build
import androidx.core.app.NotificationCompat
import com.example.nurpath.R

class PrayerReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val prayerName = intent.getStringExtra("prayer_name") ?: "Намаз"
        showNotification(context, prayerName)
    }

    private fun showNotification(context: Context, prayerName: String) {
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val channelId = "prayer_channel"

        // --- НОВЫЙ КОД: Путь к нашему файлу с Азаном ---
        val azanSoundUri = Uri.parse("android.resource://${context.packageName}/${R.raw.azan}")

        // 1. Создаем канал уведомлений
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "Время намаза",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Уведомления о времени намаза"

                // --- НОВЫЙ КОД: Привязываем звук к каналу ---
                // Устанавливаем атрибуты звука (важно для новых версий Android)
                val audioAttributes = AudioAttributes.Builder()
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .setUsage(AudioAttributes.USAGE_ALARM) // Используем как будильник
                    .build()
                setSound(azanSoundUri, audioAttributes) // Прикрепляем наш Азан
            }
            notificationManager.createNotificationChannel(channel)
        }

        // 2. Создаем само уведомление
        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.drawable.ic_launcher_foreground) // Позже заменим на красивую иконку
            .setContentTitle(prayerName)
            .setContentText("Настало время молитвы $prayerName")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            // --- ВАЖНО: Для старых версий Android звук указывается здесь ---
            .setSound(azanSoundUri)
            .setAutoCancel(true)
            .build()

        notificationManager.notify(System.currentTimeMillis().toInt(), notification)
    }
}