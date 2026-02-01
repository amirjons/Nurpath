package com.example.nurpath.domain.model

data class AllahName(
    val id: Int,
    val arabic: String,   // Например: ٱلرَّحْمَٰنُ
    val transliteration: String, // Ар-Рахман
    val meaning: String,  // Милостивый
    val description: String // Подробное описание (можно пока короткое)
)