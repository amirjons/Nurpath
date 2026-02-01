package com.example.nurpath.domain.model

data class Surah(
    val id: Int,
    val name: String,
    val transliteration: String,
    val translation: String,
    val total_verses: Int,
    val verses: List<Ayah> // Сура содержит "склеенные" аяты
)