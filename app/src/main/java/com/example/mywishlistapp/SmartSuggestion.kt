package com.example.mywishlistapp.model
data class SmartSuggestion(
    val id: String,
    val message: String,
    val type: SuggestionType,
    val action: SuggestionAction,
    val shouldNotify : Boolean = false
)

enum class SuggestionType {
    INFO, WARNING, ACTION
}

enum class SuggestionAction {
    OPEN_OVERDUE,
    OPEN_UPCOMING,
    ADD_WISH,
    NONE
}
