package com.example.mywishlistapp

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigation.NavController
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Button
import androidx.compose.ui.unit.dp
import com.example.mywishlistapp.data.Wish
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import java.util.Calendar
import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.runtime.*
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import com.example.mywishlistapp.AlarmScheduler







@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OverdueWishesView(
    viewModel: WishViewModel,
    navController: NavController
) {
    val overdueList by viewModel.overdueWishes.collectAsState(initial = emptyList())
    val context = LocalContext.current
    val calendar = Calendar.getInstance()
    var selectedWish by remember { mutableStateOf<Wish?>(null) }
    val datePickerDialog = DatePickerDialog(
        context,
        { _, year, month, day ->
            calendar.set(year, month, day)

            TimePickerDialog(
                context,
                { _, hour, minute ->
                    calendar.set(Calendar.HOUR_OF_DAY, hour)
                    calendar.set(Calendar.MINUTE, minute)
                    calendar.set(Calendar.SECOND, 0)

                    val newTime = calendar.timeInMillis

                    if (newTime <= System.currentTimeMillis()) {
                        Toast.makeText(
                            context,
                            "Wish can't be rescheduled in past time",
                            Toast.LENGTH_SHORT
                        ).show()
                        return@TimePickerDialog
                    }

                    selectedWish?.let { wish ->

                        viewModel.updateWish(
                            wish.copy(dueDate = newTime)
                        )

                        AlarmScheduler.schedule(
                            context = context,
                            wishId = wish.id,
                            timeInMillis = newTime,
                            title = wish.title,
                            description = wish.description
                        )

                        selectedWish = null
                    }
                },
                calendar.get(Calendar.HOUR_OF_DAY),
                calendar.get(Calendar.MINUTE),
                false
            ).show()

        },
        calendar.get(Calendar.YEAR),
        calendar.get(Calendar.MONTH),
        calendar.get(Calendar.DAY_OF_MONTH)
    )

    Scaffold(
        topBar = {
            AppBarView(
                title = "Overdue Wishes",
                showBackButton = true,
                onBackNavClicked = { navController.navigateUp() }
            )
        }
    ) { padding ->

        if (overdueList.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                Color(0xFF0A1A3F),
                                Color(0xFF0F2A44)
                            )
                        )
                    )
                    .padding(padding)
            ) {
                if (overdueList.isEmpty()) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            "🎉 No overdue wishes",
                            color = Color.White,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                } else {
                    LazyColumn {
                        items(overdueList, key = { it.id }) { wish ->
                            OverdueWishItem(
                                wish = wish,
                                onRescheduleClick = {
                                    selectedWish = wish
                                    datePickerDialog.show()
                                },
                                onDoneClick = {
                                    AlarmScheduler.cancel(context, wish.id)
                                    viewModel.markAsDone(wish)
                                }
                            )
                        }
                    }
                }
            }

        }
    }
}
@Composable
fun OverdueWishItem(
    wish: Wish,
    onRescheduleClick: () -> Unit,
    onDoneClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 8.dp),
        shape = RoundedCornerShape(18.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent)
    ) {
        Box(
            modifier = Modifier
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFFB71C1C), // Deep red
                            Color(0xFFFF7043)  // Soft orange
                        )
                    )
                )
                .padding(16.dp)
        ) {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = wish.title,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleMedium
                    )

                    Text(
                        text = "OVERDUE",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier
                            .background(
                                Color.Black.copy(alpha = 0.25f),
                                RoundedCornerShape(12.dp)
                            )
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = "This wish has passed its due date",
                    color = Color.White.copy(alpha = 0.85f),
                    style = MaterialTheme.typography.bodySmall
                )

                Spacer(modifier = Modifier.height(14.dp))

                // 🔘 Actions
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Button(
                        onClick = onRescheduleClick,
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.White
                        )
                    ) {
                        Text("Reschedule", color = Color.Black)
                    }

                    OutlinedButton(
                        onClick = onDoneClick,
                        modifier = Modifier.weight(1f),
                        border = ButtonDefaults.outlinedButtonBorder.copy(
                            brush = Brush.horizontalGradient(
                                listOf(Color.White, Color.White)
                            )
                        )
                    ) {
                        Text("Done", color = Color.White)
                    }
                }
            }
        }
    }
}


