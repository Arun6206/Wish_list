package com.example.mywishlistapp.notification

import android.content.Context
import com.example.mywishlistapp.NotificationUtil
import com.example.mywishlistapp.model.SmartSuggestion
import com.example.mywishlistapp.model.SuggestionType

object SmartSuggestionNotifier {

    fun notify(context: Context, suggestion: SmartSuggestion) {

        val title = when (suggestion.type) {
            SuggestionType.INFO -> "💡 Smart Tip"
            SuggestionType.WARNING -> "⚠️ Attention Needed"
            SuggestionType.ACTION -> "🚀 Suggested Action"
        }

        NotificationUtil.showNotification(
            context = context,
            title = title,
            message = suggestion.message
        )
    }
}
