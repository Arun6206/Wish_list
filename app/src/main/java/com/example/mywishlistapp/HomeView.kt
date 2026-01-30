package com.example.mywishlistapp

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.mywishlistapp.data.Wish
import com.example.mywishlistapp.notification.SmartSuggestionNotifier
import com.example.mywishlistapp.ui.WishItem

val NavyBlue = Color(0xFF0A1A3F)
val SkyBlue = Color(0xFF64B5F6)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeView(
    navController: NavController,
    viewModel: WishViewModel,
    onToggleTheme: () -> Unit
) {

    val context = LocalContext.current

    val categories = listOf(
        "All",
        "Shopping",
        "Travel",
        "Books",
        "Gadgets",
        "Personal Goals"
    )

    var selectedCategory by remember { mutableStateOf("All") }
    var searchQuery by remember { mutableStateOf("") }

    val wishList by viewModel.futureWishes.collectAsState(initial = emptyList())

    val filteredList = if (selectedCategory == "All") {
        wishList
    } else {
        wishList.filter { it.category == selectedCategory }
    }

    val priorityOrder = mapOf("High" to 1, "Medium" to 2, "Low" to 3)
    val WishItemGradient = Brush.verticalGradient(
        colors = listOf(
            NavyBlue,
            SkyBlue
        )
    )

    val searchedList = filteredList
        .sortedBy { priorityOrder[it.priority] ?: 4 }
        .filter {
            it.title.contains(searchQuery, true) ||
                    it.description.contains(searchQuery, true)
        }

    Scaffold(
        topBar = {
            AppBarView(
                title = "Wish List",
                showStatsIcon = true,
                showOverdueIcon = true,
                showCompletedIcon = true,
                showThemeToggle = true,
                onStatsClick = { navController.navigate(Screen.StatsScreen.route) },
                onOverdueClick = { navController.navigate(Screen.OverdueScreen.route) },
                onCompletedClick = { navController.navigate(Screen.CompletedScreen.route) },
                onThemeToggle = onToggleTheme
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    navController.navigate(Screen.AddScreen.route + "/0L")
                }
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add")
            }
        }
    ) { paddingValues ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {

            val suggestions by viewModel.smartSuggestions.collectAsState()

            LaunchedEffect(suggestions) {
                suggestions.forEach {
                    if (it.shouldNotify && !viewModel.hasNotified(it.id)) {
                        SmartSuggestionNotifier.notify(context, it)
                        viewModel.markSuggestionNotified(it.id)
                    }
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color(0xFF0A1D37),
                                Color(0xFF0F2A44)
                            )
                        )
                    )
                    .padding(vertical = 14.dp)
            ) {
                LazyRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(categories) { category ->

                        val isSelected = selectedCategory == category

                        Box(
                            modifier = Modifier
                                .background(
                                    color = if (isSelected)
                                        Color(0xFF4FC3F7)
                                    else
                                        Color(0xFF81D4FA),
                                    shape = RoundedCornerShape(20.dp)
                                )
                                .clickable { selectedCategory = category }
                                .padding(horizontal = 18.dp, vertical = 10.dp)
                        ) {
                            Text(
                                text = category,
                                color = Color(0xFF0A1D37),
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp)
                    .background(
                        color = Color(0xFF0A1D37),
                        shape = RoundedCornerShape(32.dp)
                    )
                    .padding(6.dp)
            ) {
                TextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = {
                        Text(
                            "Search wishes...",
                            color = Color.Gray
                        )
                    },
                    singleLine = true,
                    leadingIcon = {
                        Icon(
                            Icons.Default.Search,
                            contentDescription = "Search",
                            tint = Color.Gray
                        )
                    },
                    shape = RoundedCornerShape(22.dp),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White,
                        disabledContainerColor = Color.White,
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent,
                        cursorColor = Color(0xFF64B5F6)
                    )
                )
            }


            if (searchedList.isEmpty()) {
                EmptyWishState()
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color(0xFF0A1A3F),
                                    Color(0xFF0F2A44),
                                    Color(0xFF122E4A)
                                )
                            )
                        )
                ) {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(vertical = 8.dp)
                    ) {
                        items(searchedList, key = { it.id }) { wish ->

                            val dismissState = rememberSwipeToDismissBoxState(
                                confirmValueChange = { value ->
                                    if (value == SwipeToDismissBoxValue.EndToStart) {

                                        AlarmScheduler.cancel(
                                            context = context,
                                            wishId = wish.id
                                        )

                                        viewModel.deleteWish(
                                            wish = wish,
                                            context = context
                                        )
                                        true
                                    } else false
                                }
                            )

                            SwipeToDismissBox(
                                state = dismissState,
                                backgroundContent = {
                                    if (dismissState.currentValue != SwipeToDismissBoxValue.Settled) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .background(
                                                    Color.Red,
                                                    RoundedCornerShape(16.dp)
                                                )
                                                .padding(end = 20.dp),
                                            contentAlignment = Alignment.CenterEnd
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Delete,
                                                contentDescription = "Delete",
                                                tint = Color.White
                                            )
                                        }
                                    }
                                }
                            ) {
                                WishItem(
                                    wish = wish,
                                    onClick = {
                                        navController.navigate(
                                            Screen.AddScreen.route + "/${wish.id}"
                                        )
                                    }
                                )
                            }

                        }
                    }
                }
            }
        }
    }
}
    @Composable
    fun EmptyWishState() {
        val alpha by animateFloatAsState(1f, tween(1000))
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 120.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                "😔",

                fontSize = MaterialTheme.typography.displayMedium.fontSize,
                modifier = Modifier.alpha(alpha)
            )
            Spacer(Modifier.height(16.dp))
            Text("No wishes yet", fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            Text("Add your first wish", color = Color.Gray)
        }
    }

    fun priorityColor(priority: String): Color =
        when (priority) {
            "High" -> Color.Red
            "Medium" -> Color(0xFFFF9800)
            "Low" -> Color.Green
            else -> Color.Gray
        }
