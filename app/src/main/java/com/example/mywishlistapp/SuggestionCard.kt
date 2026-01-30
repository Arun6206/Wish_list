package com.example.mywishlistapp

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.mywishlistapp.model.SmartSuggestion
import com.example.mywishlistapp.model.SuggestionType

@Composable
fun SuggestionCard(suggestion: SmartSuggestion) {
    val bgColor = when (suggestion.type) {
        SuggestionType.INFO -> Color(0xFFE3F2FD)
        SuggestionType.WARNING -> Color(0xFFFFEBEE)
        SuggestionType.ACTION -> Color(0xFFE8F5E9)
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        colors = CardDefaults.cardColors(containerColor = bgColor)
    ) {
        Text(
            text = suggestion.message,
            modifier = Modifier.padding(12.dp),
            style = MaterialTheme.typography.bodyMedium
        )
    }
}
