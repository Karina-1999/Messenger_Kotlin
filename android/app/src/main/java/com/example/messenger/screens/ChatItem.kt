
package com.example.messenger.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Preview
@Composable
fun ChatItem(
    name: String = "Пользователь",
    lastMessage: String = "Привет! Как дела?",
    time: String = "12:45",
    onClick: () -> Unit = {}
) {
    val firstLetter = name
        .trim()
        .take(1)
        .uppercase()
        .ifEmpty { "?" }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .background(Color(0xFFE3DFCE))
            .drawBehind {
                val strokeWidth = 1.dp.toPx()
                val y = size.height - strokeWidth / 2

                drawLine(
                    color = Color(0xFF4C050C).copy(alpha = 0.25f),
                    start = Offset(84.dp.toPx(), y),
                    end = Offset(size.width - 16.dp.toPx(), y),
                    strokeWidth = strokeWidth
                )
            }
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Аватар
        Box(
            modifier = Modifier
                .size(56.dp)
                .clip(CircleShape)
                .background(Color(0xFFB6AEA0)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = firstLetter,
                color = Color(0xFF4C050C),
                fontWeight = FontWeight.Bold,
                fontSize = 22.sp
            )
        }

        // Имя и последнее сообщение
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(vertical = 2.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = name,
                color = Color(0xFF4C050C),
                fontWeight = FontWeight.SemiBold,
                fontSize = 17.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Text(
                text = lastMessage.ifBlank { "Нет сообщений" },
                color = Color(0xFF766E64),
                fontSize = 14.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        // Время
        Text(
            text = time,
            color = Color(0xFF766E64),
            fontSize = 12.sp,
            maxLines = 1,
            modifier = Modifier.align(Alignment.Top)
        )
    }
}
