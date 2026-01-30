package com.example.mywishlistapp

sealed class Screen(val route: String) {
    object HomeScreen : Screen("home")
    object AddScreen : Screen("add")
    object StatsScreen : Screen("stats")
    object OverdueScreen : Screen("overdue")
    object CompletedScreen : Screen("completed")
    object MapPickerScreen : Screen("map_picker")
}
