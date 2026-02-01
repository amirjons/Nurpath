package com.example.nurpath.data.network

import com.google.gson.annotations.SerializedName

// То, что мы отправляем на сервер
data class ChatRequest(
    @SerializedName("query") val query: String,
    @SerializedName("deviceId") val deviceId: String,   // ID устройства
    @SerializedName("isPro") val isPro: Boolean,
    @SerializedName("localContext") val localContext: String? = null,// Статус подписки
    @SerializedName("history") val history: List<HistoryMessage> = emptyList()
)

// Простая модель для отправки истории
data class HistoryMessage(
    @SerializedName("text") val text: String,
    @SerializedName("isUser") val isUser: Boolean
)

// То, что сервер отвечает
data class ChatResponse(
    @SerializedName("answer") val answer: String,
    @SerializedName("sources") val sources: List<Source>,
    @SerializedName("isLimitReached") val isLimitReached: Boolean = false,
    @SerializedName("remainingRequests") val remainingRequests: Int? = null,
    @SerializedName("isQuickResponse") val isQuickResponse: Boolean = false, // Новое поле
    @SerializedName("isLocationResponse") val isLocationResponse: Boolean = false, // Новое поле
    @SerializedName("queryId") val queryId: String? = null // Новое поле
)

// Источник
data class Source(
    @SerializedName("type") val type: String?, // "quran", "hadith", "tafsir"
    @SerializedName("name") val name: String,  // Название суры, сборника или тафсира
    @SerializedName("number") val number: String, // Измените Any на String
    @SerializedName("text") val text: String,
    @SerializedName("score") val score: String? = null // Добавьте поле score (опционально)
)