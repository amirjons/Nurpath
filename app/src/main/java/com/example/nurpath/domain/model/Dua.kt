package com.example.nurpath.domain.model

data class DuaCategory(
    val id: Int,
    val title: String,
    val iconRes: Int? = null // Можно добавить иконки потом
)

data class Dua(
    val categoryId: Int,
    val title: String, // Например: "При выходе из дома"
    val arabic: String,
    val transliteration: String,
    val translation: String,
    val source: String // Например: "Тирмизи"
)