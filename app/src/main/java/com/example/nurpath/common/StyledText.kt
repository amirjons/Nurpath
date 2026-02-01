package com.example.nurpath.common

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle

@Composable
fun formatDescription(description: String, boldColor: Color = MaterialTheme.colorScheme.primary) = buildAnnotatedString {
    // Разбиваем текст на части: обычный и жирный (внутри **)
    val parts = description.split("**")

    parts.forEachIndexed { index, part ->
        if (index % 2 == 1) {
            // Если индекс нечетный (1, 3, 5...), значит это текст МЕЖДУ звездочками -> Жирный + Цветной
            withStyle(style = SpanStyle(fontWeight = FontWeight.Bold, color = boldColor)) {
                append(part)
            }
        } else {
            // Иначе -> Обычный текст
            // Также обработаем курсив (внутри *)
            val italicParts = part.split("*")
            italicParts.forEachIndexed { iIndex, iPart ->
                if (iIndex % 2 == 1) {
                    withStyle(style = SpanStyle(fontStyle = FontStyle.Italic)) {
                        append(iPart)
                    }
                } else {
                    append(iPart)
                }
            }
        }
    }
}