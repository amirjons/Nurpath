package com.example.nurpath.domain.model

enum class PlaceType {
    FOOD,   // Еда (Кафе, Рестораны)
    MOSQUE  // Мечети, Молельные комнаты
}

data class HalalPlace(
    val id: Int,
    val name: String,
    val address: String,
    val description: String,
    val city: String,       // <-- НОВОЕ: Город
    val category: PlaceType, // <-- НОВОЕ: Еда или Мечеть
    val lat: Double,
    val lon: Double
)