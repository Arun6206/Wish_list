package com.example.mywishlistapp

import android.Manifest
import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.content.pm.PackageManager
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.mywishlistapp.data.Wish
import com.example.mywishlistapp.util.WishCategory
import com.google.android.gms.location.LocationServices
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditDetailView(
    id: Long,
    viewModel: WishViewModel,
    navController: NavController
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    val priorities = listOf("High", "Medium", "Low")
    val calendar = Calendar.getInstance()

    val fusedLocationClient =
        LocationServices.getFusedLocationProviderClient(context)

    val datePickerDialog = DatePickerDialog(
        context,
        { _, year, month, day ->
            calendar.set(year, month, day)
            viewModel.onWishDateChange(calendar.timeInMillis)
        },
        calendar.get(Calendar.YEAR),
        calendar.get(Calendar.MONTH),
        calendar.get(Calendar.DAY_OF_MONTH)
    ).apply {
        datePicker.minDate = System.currentTimeMillis()
    }

    val timePickerDialog = TimePickerDialog(
        context,
        { _, hour, minute ->
            calendar.set(Calendar.HOUR_OF_DAY, hour)
            calendar.set(Calendar.MINUTE, minute)
            calendar.set(Calendar.SECOND, 0)
            viewModel.onWishDateChange(calendar.timeInMillis)
        },
        calendar.get(Calendar.HOUR_OF_DAY),
        calendar.get(Calendar.MINUTE),
        false
    )

    LaunchedEffect(id) {
        if (id != 0L) {
            val wish = viewModel.getWishById(id).first()
            viewModel.loadWish(wish)
        } else {
            viewModel.resetStates()
        }
    }

    Scaffold(
        topBar = {
            AppBarView(
                title = if (id != 0L) "Update Wish" else "Add Wish",
                showBackButton = true,
                onBackNavClicked = { navController.navigateUp() }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color(0xFF0A1A3F),
                            Color(0xFF0F2A44),
                            Color(0xFF122E4A)
                        )
                    )
                )
                .padding(padding)
        ) {

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                shape = RoundedCornerShape(22.dp),
                elevation = CardDefaults.cardElevation(12.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color.White.copy(alpha = 0.08f)
                )
            ) {

                LazyColumn(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {

                    item {
                        WishTextField(
                            label = "Title",
                            value = viewModel.wishTitleState,
                            onValueChanged = viewModel::onWishTitleChange
                        )
                    }

                    item {
                        WishTextField(
                            label = "Description",
                            value = viewModel.wishDescriptionState,
                            onValueChanged = viewModel::onWishDescriptionChange,
                            singleLine = false
                        )
                    }

                    item {
                        CategoryDropdown(
                            selectedCategory = viewModel.wishCategoryState,
                            onCategorySelected = viewModel::onWishCategoryChange
                        )
                    }

                    item {
                        Text(
                            text = "Schedule",
                            color = Color.White,
                            style = MaterialTheme.typography.labelLarge
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {

                            PremiumButton(
                                text = viewModel.wishDateState?.let {
                                    "📅 " + SimpleDateFormat(
                                        "dd MMM yyyy",
                                        Locale.getDefault()
                                    ).format(Date(it))
                                } ?: "📅 Select Date",
                                modifier = Modifier.weight(1f),
                                onClick = { datePickerDialog.show() }
                            )

                            PremiumButton(
                                text = viewModel.wishDateState?.let {
                                    "⏰ " + SimpleDateFormat(
                                        "hh:mm a",
                                        Locale.getDefault()
                                    ).format(Date(it))
                                } ?: "⏰ Select Time",
                                modifier = Modifier.weight(1f),
                                onClick = { timePickerDialog.show() }
                            )
                        }
                    }


                    item {
                        Text("Priority", color = Color.White)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            priorities.forEach {
                                FilterChip(
                                    selected = viewModel.wishPriorityState == it,
                                    onClick = { viewModel.onWishPriorityChange(it) },
                                    label = { Text(it) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = Color(0xFF64B5F6),
                                        selectedLabelColor = Color.Black,
                                        containerColor = Color.White.copy(alpha = 0.15f),
                                        labelColor = Color.White
                                    )
                                )
                            }
                        }
                    }

                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("📍 Location Reminder", color = Color.White)
                            Switch(
                                checked = viewModel.isLocationReminderState,
                                onCheckedChange = viewModel::onLocationToggleChange
                            )
                        }
                    }

                    if (viewModel.isLocationReminderState) {
                        item {
                            PremiumButton(
                                text = "📍 Use Current Location",
                                onClick = {
                                    if (
                                        context.checkSelfPermission(
                                            Manifest.permission.ACCESS_FINE_LOCATION
                                        ) != PackageManager.PERMISSION_GRANTED
                                    ) {
                                        Toast.makeText(
                                            context,
                                            "Location permission not granted",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                        return@PremiumButton
                                    }

                                    fusedLocationClient.lastLocation.addOnSuccessListener {
                                        it?.let {
                                            viewModel.setLocation(it.latitude, it.longitude)
                                        }
                                    }
                                }
                            )
                        }
                    }

                    item {
                        PremiumCTAButton(
                            text = if (id != 0L) "Update Wish" else "Add Wish"
                        ) {
                            scope.launch {
                                val time = viewModel.wishDateState
                                if (time == null || time <= System.currentTimeMillis()) {
                                    snackbarHostState.showSnackbar("Past time not allowed")
                                    return@launch
                                }

                                if (
                                    viewModel.wishTitleState.isBlank() ||
                                    viewModel.wishDescriptionState.isBlank() ||
                                    viewModel.wishCategoryState.isBlank()
                                ) {
                                    snackbarHostState.showSnackbar("Fill all fields")
                                    return@launch
                                }

                                val wish = Wish(
                                    id = if (id != 0L) id else 0L,
                                    title = viewModel.wishTitleState.trim(),
                                    description = viewModel.wishDescriptionState.trim(),
                                    category = viewModel.wishCategoryState,
                                    priority = viewModel.wishPriorityState,
                                    dueDate = time,
                                    isLocationReminder = viewModel.isLocationReminderState,
                                    latitude = viewModel.latitudeState,
                                    longitude = viewModel.longitudeState,
                                    radius = viewModel.radiusState ?: 100f
                                )

                                if (id != 0L)
                                    viewModel.updateWishWithReminder(wish, context)
                                else
                                    viewModel.addWishWithReminder(wish, context)

                                navController.navigateUp()
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun WishTextField(
    label: String,
    value: String,
    onValueChanged: (String) -> Unit,
    singleLine: Boolean = true
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChanged,
        label = { Text(label) },
        modifier = Modifier.fillMaxWidth(),
        singleLine = singleLine,
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = Color(0xFF64B5F6),
            unfocusedBorderColor = Color.White.copy(alpha = 0.4f),
            focusedLabelColor = Color(0xFF64B5F6),
            unfocusedLabelColor = Color.White.copy(alpha = 0.7f),
            focusedTextColor = Color.White,
            unfocusedTextColor = Color.White,
            cursorColor = Color(0xFF64B5F6)
        )
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategoryDropdown(
    selectedCategory: String,
    onCategorySelected: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded }
    ) {
        OutlinedTextField(
            value = selectedCategory,
            onValueChange = {},
            readOnly = true,
            label = { Text("Category") },
            trailingIcon = {
                ExposedDropdownMenuDefaults.TrailingIcon(expanded)
            },
            modifier = Modifier
                .menuAnchor()
                .fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Color(0xFF64B5F6),
                unfocusedBorderColor = Color.White.copy(alpha = 0.4f),
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White,
                focusedLabelColor = Color(0xFF64B5F6),
                unfocusedLabelColor = Color.White.copy(alpha = 0.7f)
            )
        )


        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            WishCategory.values().forEach { category ->
                DropdownMenuItem(
                    text = { Text(category.displayName) },
                    onClick = {
                        onCategorySelected(category.displayName)
                        expanded = false
                    }
                )
            }
        }
    }
}
@Composable
fun PremiumButton(
    text: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        modifier = modifier.height(48.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = Color.White.copy(alpha = 0.15f)
        )
    ) {
        Text(text, color = Color.White)
    }
}


@Composable
fun PremiumCTAButton(text: String, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(54.dp),
        shape = RoundedCornerShape(18.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = Color(0xFF64B5F6)
        )
    ) {
        Text(text, fontWeight = FontWeight.Bold, color = Color.Black)
    }
}
