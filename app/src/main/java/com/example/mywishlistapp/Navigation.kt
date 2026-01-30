package com.example.mywishlistapp

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.mywishlistapp.map.MapPickerView


@Composable
fun Navigation(
    onToggleTheme: () -> Unit,
    viewModel: WishViewModel = viewModel(),
    navController: NavHostController = rememberNavController()
) {
    NavHost(
        navController = navController,
        startDestination = Screen.HomeScreen.route
    ) {

        composable(Screen.HomeScreen.route) {
            HomeView(
                viewModel = viewModel,
                navController = navController,
                onToggleTheme = onToggleTheme
            )
        }
        composable(
            route = Screen.AddScreen.route + "/{id}",
            arguments = listOf(
                navArgument("id") {
                    type = NavType.LongType
                    defaultValue = 0L
                }
            )
        ) { entry ->
            val id = entry.arguments?.getLong("id") ?: 0L
            AddEditDetailView(
                id = id,
                viewModel = viewModel,
                navController = navController
            )
        }
        composable(Screen.StatsScreen.route) {
            StatisticsView(viewModel = viewModel,
                navController = navController)
        }
        composable(Screen.OverdueScreen.route) {
            OverdueWishesView(
                viewModel = viewModel,
                navController = navController
            )
        }
        composable(Screen.MapPickerScreen.route) {
            MapPickerView(
                navController = navController,
                viewModel = viewModel
            )
        }
        composable(Screen.CompletedScreen.route) {
            CompletedWishesView(
                viewModel = viewModel,
                navController = navController
            )
        }



    }
}
