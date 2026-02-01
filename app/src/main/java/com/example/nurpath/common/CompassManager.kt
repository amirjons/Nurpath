package com.example.nurpath.common

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.util.Log
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

class CompassManager(context: Context) {
    // Получаем менеджер и датчики заранее
    private val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    private val accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
    private val magnetometer = sensorManager.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD)

    fun getAzimuth(): Flow<Float> = callbackFlow {
        // 1. ПРОВЕРКА: Если датчиков нет (например, эмулятор), закрываем поток с ошибкой или логом
        if (accelerometer == null || magnetometer == null) {
            Log.e("CompassManager", "Sensors not found! Accelerometer: $accelerometer, Magnetometer: $magnetometer")
            close(Exception("Device missing sensors"))
            return@callbackFlow
        }

        // 2. ОПТИМИЗАЦИЯ: Создаем массивы один раз, чтобы не нагружать память (GC)
        val gravity = FloatArray(3)
        val geomagnetic = FloatArray(3)
        val r = FloatArray(9)
        val i = FloatArray(9)
        val orientation = FloatArray(3)

        var hasGravity = false
        var hasGeomagnetic = false

        val listener = object : SensorEventListener {
            val alpha = 0.97f // Коэффициент сглаживания

            override fun onSensorChanged(event: SensorEvent) {
                synchronized(this) {
                    if (event.sensor.type == Sensor.TYPE_ACCELEROMETER) {
                        // Ручной Low-Pass Filter без создания новых объектов
                        for (j in 0..2) {
                            gravity[j] = alpha * gravity[j] + (1 - alpha) * event.values[j]
                        }
                        hasGravity = true
                    }

                    if (event.sensor.type == Sensor.TYPE_MAGNETIC_FIELD) {
                        for (j in 0..2) {
                            geomagnetic[j] = alpha * geomagnetic[j] + (1 - alpha) * event.values[j]
                        }
                        hasGeomagnetic = true
                    }

                    if (hasGravity && hasGeomagnetic) {
                        val success = SensorManager.getRotationMatrix(r, i, gravity, geomagnetic)
                        if (success) {
                            SensorManager.getOrientation(r, orientation)
                            // orientation[0] - азимут в радианах
                            var azimuth = Math.toDegrees(orientation[0].toDouble()).toFloat()
                            azimuth = (azimuth + 360) % 360

                            // Отправляем данные
                            trySend(azimuth)
                        }
                    }
                }
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
        }

        // 3. СКОРОСТЬ: Используем GAME для плавности
        sensorManager.registerListener(listener, accelerometer, SensorManager.SENSOR_DELAY_GAME)
        sensorManager.registerListener(listener, magnetometer, SensorManager.SENSOR_DELAY_GAME)

        awaitClose {
            sensorManager.unregisterListener(listener)
        }
    }
}