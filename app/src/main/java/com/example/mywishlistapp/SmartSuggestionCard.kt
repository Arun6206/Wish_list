package com.example.mywishlistapp
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.mywishlistapp.model.SmartSuggestion
import com.example.mywishlistapp.model.SuggestionAction
import com.example.mywishlistapp.model.SuggestionType

@Composable
fun SmartSuggestionCard(
    suggestion: SmartSuggestion,
    onActionClick: (SuggestionAction) -> Unit,
    onDismiss: () -> Unit,
    onSnooze: () -> Unit
) {
    val backgroundColor = when (suggestion.type) {
        SuggestionType.INFO -> Color(0xFFE3F2FD)
        SuggestionType.WARNING -> Color(0xFFFFEBEE)
        SuggestionType.ACTION -> Color(0xFFE8F5E9)
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        colors = CardDefaults.cardColors(containerColor = backgroundColor)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {

            Text(
                text = suggestion.message,
                style = MaterialTheme.typography.bodyMedium
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                horizontalArrangement = Arrangement.End,
                modifier = Modifier.fillMaxWidth()
            ) {
                TextButton(onClick = onSnooze) {
                    Text("⏳ Snooze")
                }
                TextButton(onClick = onDismiss) {
                    Text("❌ Dismiss")
                }
            }
        }
    }
}
