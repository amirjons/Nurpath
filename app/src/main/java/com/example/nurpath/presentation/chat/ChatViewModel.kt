package com.example.nurpath.presentation.chat

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.nurpath.data.HalalRepository
import com.example.nurpath.data.SettingsManager
import com.example.nurpath.data.network.ChatRequest
import com.example.nurpath.data.network.RetrofitClient
import com.example.nurpath.data.network.Source
import com.example.nurpath.domain.model.PlaceType
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.util.UUID
import kotlin.math.*
import android.util.Log
import com.example.nurpath.data.network.HistoryMessage // Не забудьте импорт
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import javax.net.ssl.SSLHandshakeException

data class ChatUiMessage(
    val text: String,
    val isUser: Boolean,
    val sources: List<Source> = emptyList(),
    val isError: Boolean = false
)

class ChatViewModel(
    private val settingsManager: SettingsManager
) : ViewModel() {

    private val _messages = MutableStateFlow<List<ChatUiMessage>>(emptyList())
    val messages = _messages.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading = _isLoading.asStateFlow()

    private val deviceId = UUID.randomUUID().toString()
    private val isPro = false

    // ChatViewModel.kt - обновите функцию sendMessage
    // ChatViewModel.kt - обновите логику определения намерений
    fun sendMessage(query: String) {
        Log.d("ChatViewModel", "📤 sendMessage called with: '$query'")

        if (query.isBlank()) return

        val userMsg = ChatUiMessage(text = query, isUser = true)
        Log.d("ChatViewModel", "📤 Adding user message: ${userMsg.text.take(50)}...")
        _messages.value = _messages.value + userMsg
        _isLoading.value = true

        viewModelScope.launch {
            Log.d("ChatViewModel", "🚀 Launching coroutine")
            try {
                var localContext: String? = null
                val lowerQuery = query.lowercase()
                Log.d("ChatViewModel", "🔍 Processing query: '$lowerQuery'")

                // УПРОЩЕННАЯ ЛОГИКА - временно убираем все проверки мест
                // Просто отправляем запрос без localContext
                Log.d("ChatViewModel", "📋 Setting localContext = null")

                val historyToSend = _messages.value
                    .filter { !it.isError }
                    .takeLast(3)
                    .map { HistoryMessage(it.text, it.isUser) }

                Log.d("ChatViewModel", "📦 History size: ${historyToSend.size}")

                val request = ChatRequest(
                    query = query,
                    deviceId = deviceId,
                    isPro = isPro,
                    localContext = null, // ВСЕГДА null для теста
                    history = historyToSend
                )

                Log.d("ChatViewModel", "📤 Sending request to server...")

                val response = RetrofitClient.api.askQuestion(request)

                Log.d("ChatViewModel", "✅ Response received!")
                Log.d("ChatViewModel", "📄 Answer preview: ${response.answer.take(100)}...")
                Log.d("ChatViewModel", "📊 Sources count: ${response.sources?.size ?: 0}")
                Log.d("ChatViewModel", "🎯 isQuickResponse: ${response.isQuickResponse}")
                Log.d("ChatViewModel", "🎯 isLocationResponse: ${response.isLocationResponse}")
                Log.d("ChatViewModel", "🎯 isLimitReached: ${response.isLimitReached}")

                when {
                    response.isLimitReached -> {
                        Log.d("ChatViewModel", "🚫 Limit reached")
                        val limitMsg = ChatUiMessage("🚫 ${response.answer}", false, isError = true)
                        _messages.value = _messages.value + limitMsg
                    }
                    response.isQuickResponse -> {
                        Log.d("ChatViewModel", "⚡ Quick response")
                        val quickMsg = ChatUiMessage(response.answer, false, emptyList())
                        _messages.value = _messages.value + quickMsg
                    }
                    response.isLocationResponse -> {
                        Log.d("ChatViewModel", "📍 Location response")
                        val locationMsg = ChatUiMessage(response.answer, false, emptyList())
                        _messages.value = _messages.value + locationMsg
                    }
                    else -> {
                        Log.d("ChatViewModel", "🤖 Normal AI response")
                        val botMsg = ChatUiMessage(
                            text = response.answer,
                            isUser = false,
                            sources = response.sources ?: emptyList()
                        )
                        _messages.value = _messages.value + botMsg

                        response.remainingRequests?.let { remaining ->
                            Log.d("ChatViewModel", "📊 Remaining requests: $remaining")
                        }
                    }
                }

                Log.d("ChatViewModel", "📈 Total messages now: ${_messages.value.size}")

            } catch (e: Exception) {
                Log.e("ChatViewModel", "💥 ERROR: ${e.javaClass.simpleName}", e)
                Log.e("ChatViewModel", "💥 Message: ${e.message}")

                val errorMessage = when (e) {
                    is SocketTimeoutException -> "Таймаут соединения"
                    is UnknownHostException -> "Нет интернета"
                    is SSLHandshakeException -> "Ошибка SSL"
                    else -> "Ошибка: ${e.localizedMessage ?: "неизвестная"}"
                }

                val errorMsg = ChatUiMessage(errorMessage, false, isError = true)
                _messages.value = _messages.value + errorMsg
            } finally {
                Log.d("ChatViewModel", "🏁 Finishing request")
                _isLoading.value = false
            }
        }
    }
}

// Функция расчета расстояния
fun calculateDistance(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Int {
    val r = 6371000.0 // Радиус Земли
    val dLat = Math.toRadians(lat2 - lat1)
    val dLon = Math.toRadians(lon2 - lon1)
    val a = sin(dLat / 2).pow(2) + cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) * sin(dLon / 2).pow(2)
    val c = 2 * atan2(sqrt(a), sqrt(1 - a))
    return (r * c).toInt()
}