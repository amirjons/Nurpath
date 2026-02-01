package com.example.nurpath.presentation.learning

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class UserRank(val name: String, val score: Int, val isMe: Boolean = false)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LeaderboardScreen(onBackClick: () -> Unit) {
    // Фейковые данные + Я
    val users = listOf(
        UserRank("Абдулла", 1540),
        UserRank("Фатима", 1420),
        UserRank("Мухаммад", 1350),
        UserRank("Вы (Nur User)", 1200, true), // Твой текущий результат (можно брать из Settings)
        UserRank("Аиша", 1100),
        UserRank("Умар", 980),
        UserRank("Зайнаб", 850)
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Рейтинг", color = Color.White) },
                navigationIcon = { IconButton(onClick = onBackClick) { Icon(Icons.AutoMirrored.Filled.ArrowBack, null, tint = Color.White) } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
            )
        },
        containerColor = Color(0xFF0F1724)
    ) { padding ->
        LazyColumn(
            modifier = Modifier.padding(padding).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                // Кубок
                Box(modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp), contentAlignment = Alignment.Center) {
                    Icon(Icons.Default.EmojiEvents, null, tint = Color(0xFFFFD700), modifier = Modifier.size(80.dp))
                }
            }

            itemsIndexed(users) { index, user ->
                LeaderboardItem(index + 1, user)
            }
        }
    }
}

@Composable
fun LeaderboardItem(rank: Int, user: UserRank) {
    val bgColor = if (user.isMe) Color(0xFF1DE9B6).copy(alpha = 0.2f) else Color(0xFF1E293B)
    val rankColor = when(rank) {
        1 -> Color(0xFFFFD700) // Золото
        2 -> Color(0xFFC0C0C0) // Серебро
        3 -> Color(0xFFCD7F32) // Бронза
        else -> Color.Gray
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = bgColor),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "#$rank",
                fontWeight = FontWeight.Bold,
                color = rankColor,
                fontSize = 18.sp,
                modifier = Modifier.width(40.dp)
            )

            Column(modifier = Modifier.weight(1f)) {
                Text(user.name, color = Color.White, fontWeight = FontWeight.Bold)
            }

            Text("${user.score} XP", color = Color(0xFF1DE9B6), fontWeight = FontWeight.Bold)
        }
    }
}