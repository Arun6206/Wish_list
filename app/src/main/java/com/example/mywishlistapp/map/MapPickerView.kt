package com.example.mywishlistapp.map

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.mywishlistapp.WishViewModel
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MapPickerView(
    viewModel: WishViewModel,
    navController: NavController
) {
    var selectedLatLng by remember { mutableStateOf<LatLng?>(null) }
    var radius by remember { mutableStateOf(200f) } // meters

    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(
            LatLng(20.5937, 78.9629), // India center
            5f
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Select Location") },
                navigationIcon = {
                    IconButton(onClick = { navController.navigateUp() }) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                }
            )
        },
        bottomBar = {
            Button(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                enabled = selectedLatLng != null,
                onClick = {
                    selectedLatLng?.let {
                        viewModel.setLocation(
                            lat = it.latitude,
                            lng = it.longitude,
                            radius = radius
                        )
                        navController.navigateUp()
                    }
                }
            ) {
                Text("Save Location")
            }
        }
    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {

            GoogleMap(
                modifier = Modifier.weight(1f),
                cameraPositionState = cameraPositionState,
                onMapClick = { latLng ->
                    selectedLatLng = latLng
                }
            ) {

                selectedLatLng?.let { latLng ->

                    Marker(
                        state = MarkerState(position = latLng),
                        title = "Selected Location"
                    )

                    Circle(
                        center = latLng,
                        radius = radius.toDouble(),
                        strokeColor = MaterialTheme.colorScheme.primary,
                        fillColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.2f),
                        strokeWidth = 2f
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {

                Text(
                    text = "Radius: ${radius.toInt()} meters",
                    style = MaterialTheme.typography.bodyMedium
                )

                Slider(
                    value = radius,
                    onValueChange = { radius = it },
                    valueRange = 100f..1000f
                )
            }
        }
    }
}
