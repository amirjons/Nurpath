package com.example.nurpath.domain.model

data class Ayah(
    val id: Int, // Номер аята внутри суры
    val text: String,
    val transliteration: String,
    val translation: String // Русский перевод
)