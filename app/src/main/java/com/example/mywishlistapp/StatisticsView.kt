package com.example.mywishlistapp

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Brush

import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController




@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StatisticsView(
    viewModel: WishViewModel,
    navController: NavController
) {
    val wishList by viewModel.getAllWishes.collectAsState(initial = emptyList())

    val total = wishList.size
    val high = wishList.count { it.priority == "High" }
    val medium = wishList.count { it.priority == "Medium" }
    val low = wishList.count { it.priority == "Low" }

    Scaffold(
        topBar = {
            AppBarView(
                title = "Statistics",
                showBackButton = true,
                onBackNavClicked = {
                    navController.navigateUp()
                }
            )


        }
    ) { paddingValues ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0xFF0A1A3F), Color(0xFF0F2A44))
                    )
                )
                .padding(paddingValues)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        )
        {

            AnimatedStatCard(
                title = "Total Wishes",
                value = total,
                color = Color.Gray,
                delayMillis = 0
            )

            AnimatedStatCard(
                title = "High Priority",
                value = high,
                color = Color.Red,
                delayMillis = 100
            )

            AnimatedStatCard(
                title = "Medium Priority",
                value = medium,
                color = Color(0xFFFF9800),
                delayMillis = 200
            )

            AnimatedStatCard(
                title = "Low Priority",
                value = low,
                color = Color.Green,
                delayMillis = 300
            )
        }
    }
}
@Composable
fun AnimatedStatCard(
    title: String,
    value: Int,
    color: Color,
    delayMillis: Int
) {
    var startAnimation by remember { mutableStateOf(false) }

    val offsetY by animateDpAsState(
        targetValue = if (startAnimation) 0.dp else 40.dp,
        animationSpec = tween(durationMillis = 600, delayMillis = delayMillis),
        label = ""
    )

    val alpha by animateFloatAsState(
        targetValue = if (startAnimation) 1f else 0f,
        animationSpec = tween(durationMillis = 600, delayMillis = delayMillis),
        label = ""
    )

    val animatedValue by animateIntAsState(
        targetValue = value,
        animationSpec = tween(durationMillis = 800, delayMillis = delayMillis),
        label = ""
    )

    LaunchedEffect(Unit) {
        startAnimation = true
    }

    val gradient = when (title) {
        "Total Wishes" -> listOf(Color(0xFF0A1A3F), Color(0xFF64B5F6))
        "High Priority" -> listOf(Color(0xFFD32F2F), Color(0xFFFF5252))
        "Medium Priority" -> listOf(Color(0xFFFF9800), Color(0xFFFFEB3B))
        "Low Priority" -> listOf(Color(0xFF2E7D32), Color(0xFF81C784))
        else -> listOf(color, color)
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .offset(y = offsetY)
            .alpha(alpha),
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent)
    ) {
        Box(
            modifier = Modifier
                .background(
                    brush = Brush.horizontalGradient(gradient)
                )
                .padding(18.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = title,
                        color = Color.White.copy(alpha = 0.85f),
                        style = MaterialTheme.typography.labelLarge
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Updated in real-time",
                        color = Color.White.copy(alpha = 0.6f),
                        style = MaterialTheme.typography.labelSmall
                    )
                }

                Text(
                    text = animatedValue.toString(),
                    color = Color.White,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
