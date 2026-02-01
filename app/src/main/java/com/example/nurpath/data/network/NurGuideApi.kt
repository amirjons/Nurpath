package com.example.nurpath.data.network

import androidx.media3.common.BuildConfig
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.POST
import java.io.IOException
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.util.concurrent.TimeUnit

// 1. Описываем интерфейс: какие функции есть у нашего сервера
interface NurGuideApi {
    @POST("/ask") // Эндпоинт, который мы создали в воркере
    suspend fun askQuestion(@Body request: ChatRequest): ChatResponse
}

// 2. Создаем сам объект для подключения
object RetrofitClient {
    private const val BASE_URL = "https://nur-guide.a6403610.workers.dev/"

    // Добавьте перехватчик для логирования
    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = if (BuildConfig.DEBUG) {
            HttpLoggingInterceptor.Level.BODY
        } else {
            HttpLoggingInterceptor.Level.BASIC
        }
    }

    // Добавьте перехватчик для обработки ошибок
    private val errorInterceptor = Interceptor { chain ->
        val request = chain.request()
        try {
            val response = chain.proceed(request)
            if (!response.isSuccessful) {
                // Можно добавить обработку специфичных кодов ошибок
                when (response.code) {
                    429 -> throw IOException("Превышен лимит запросов")
                    500 -> throw IOException("Внутренняя ошибка сервера")
                    503 -> throw IOException("Сервис временно недоступен")
                }
            }
            response
        } catch (e: SocketTimeoutException) {
            throw IOException("Таймаут соединения. Проверьте интернет")
        } catch (e: ConnectException) {
            throw IOException("Нет подключения к интернету")
        }
    }

    private val client = OkHttpClient.Builder()
        .addInterceptor(loggingInterceptor)
        .addInterceptor(errorInterceptor) // Добавьте этот перехватчик
        .connectTimeout(30, TimeUnit.SECONDS) // Уменьшено с 60
        .readTimeout(60, TimeUnit.SECONDS)    // Уменьшено с 90
        .writeTimeout(30, TimeUnit.SECONDS)   // Уменьшено с 60
        .retryOnConnectionFailure(true)       // Добавьте повторные попытки
        .build()

    val api: NurGuideApi by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(NurGuideApi::class.java)
    }
}