package com.example.mywishlistapp.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.mywishlistapp.data.Wish

private val NavyBlue = Color(0xFF0A1A3F)
private val SkyBlue = Color(0xFF64B5F6)

@Composable
fun WishItem(
    wish: Wish,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        shape = RoundedCornerShape(18.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        )
    ) {
        Column(Modifier.padding(16.dp)) {

            Text(
                wish.title,
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleMedium
            )

            Spacer(Modifier.height(4.dp))

            Text(
                wish.description,
                color = Color.Gray,
                style = MaterialTheme.typography.bodyMedium
            )

            Spacer(Modifier.height(8.dp))

            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    wish.category,
                    color = Color(0xFF0A1A3F),
                    fontSize = MaterialTheme.typography.labelSmall.fontSize
                )

                Text(
                    wish.priority,
                    color = priorityColor(wish.priority),
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }

}

@Composable
fun priorityColor(priority: String): Color {
    return when (priority.lowercase()) {
        "high" -> Color.Red
        "medium" -> Color(0xFFFFC107)
        "low" -> Color(0xFF4CAF50)
        else -> Color.White
    }
}
