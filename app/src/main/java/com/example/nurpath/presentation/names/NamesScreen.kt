package com.example.nurpath.presentation.names

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.nurpath.data.NamesRepository
import com.example.nurpath.domain.model.AllahName

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NamesScreen(
    onBackClick: () -> Unit
) {
    val namesList = NamesRepository.names

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("99 Имен Аллаха") },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Назад")
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = Color(0xFF00695C), // Оставим зеленый (он красивый и в темной теме)
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White
                )
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background), // <--- ИСПРАВЛЕНО (Фон темы)
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(namesList) { name ->
                NameItem(name)
            }
        }
    }
}

@Composable
fun NameItem(name: AllahName) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant // <--- ИСПРАВЛЕНО (Адаптивный цвет карточки)
        ),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Кружок с номером
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(40.dp)
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f), CircleShape) // <--- ИСПРАВЛЕНО
            ) {
                Text(
                    text = "${name.id}",
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary // <--- ИСПРАВЛЕНО (Цвет текста темы)
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            // Тексты (Транскрипция и перевод)
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = name.transliteration,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = MaterialTheme.colorScheme.onSurface // <--- ИСПРАВЛЕНО (Цвет текста на поверхности)
                )
                Text(
                    text = name.meaning,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant // <--- ИСПРАВЛЕНО (Вторичный текст)
                )
            }

            // Арабский текст (справа, крупно)
            Text(
                text = name.arabic,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary, // <--- ИСПРАВЛЕНО
                textAlign = TextAlign.End
            )
        }
    }
}