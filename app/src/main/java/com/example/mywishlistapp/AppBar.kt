package com.example.mywishlistapp

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight


private val AppBarGradient = Brush.horizontalGradient(
    colors = listOf(
        Color(0xFF0A1A3F),
        Color(0xFF1E88E5),
        Color(0xFF64B5F6)
    )
)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppBarView(
    title: String,
    showBackButton: Boolean = false,
    showThemeToggle: Boolean = false,
    showStatsIcon: Boolean = false,
    showOverdueIcon: Boolean = false,
    showCompletedIcon: Boolean = false,
    onBackNavClicked: () -> Unit = {},
    onThemeToggle: () -> Unit = {},
    onStatsClick: () -> Unit = {},
    onOverdueClick: () -> Unit = {},
    onCompletedClick: () -> Unit = {}
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(AppBarGradient)
    ) {
        TopAppBar(
            title = {
                Text(
                    text = title,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            },
            navigationIcon = {
                if (showBackButton) {
                    IconButton(onClick = onBackNavClicked) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.White
                        )
                    }
                }
            },
            actions = {

                if (showStatsIcon) {
                    IconButton(onClick = onStatsClick) {
                        Icon(Icons.Default.BarChart, null, tint = Color.White)
                    }
                }

                if (showOverdueIcon) {
                    IconButton(onClick = onOverdueClick) {
                        Icon(Icons.Default.Warning, null, tint = Color.White)
                    }
                }

                if (showCompletedIcon) {
                    IconButton(onClick = onCompletedClick) {
                        Icon(Icons.Default.CheckCircle, null, tint = Color.White)
                    }
                }

                if (showThemeToggle) {
                    IconButton(onClick = onThemeToggle) {
                        Icon(Icons.Default.DarkMode, null, tint = Color.White)
                    }
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = Color.Transparent
            )
        )
    }
}

