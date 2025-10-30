package com.example.myapplication

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun ChatScreen(
    userMessage: String,
    botMessage: String,
    onMicClick: () -> Unit,
    onRepeatClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Khu hiển thị hội thoại
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (userMessage.isNotEmpty()) {
                Text(
                    text = "🧑 Bạn: $userMessage",
                    style = MaterialTheme.typography.bodyLarge
                )
            }

            if (botMessage.isNotEmpty()) {
                Text(
                    text = "🤖 Bot: $botMessage",
                    style = MaterialTheme.typography.bodyLarge
                )
            }
        }

        // Các nút điều khiển
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Button(
                onClick = onMicClick,
                modifier = Modifier.weight(1f)
            ) {
                Text("🎤 Nói")
            }

            Button(
                onClick = onRepeatClick,
                modifier = Modifier.weight(1f)
            ) {
                Text("🔊 Nghe lại")
            }
        }
    }
}
