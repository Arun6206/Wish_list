package com.example.mywishlistapp.ui.map

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController

import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.*

import com.example.mywishlistapp.AppBarView
import com.example.mywishlistapp.WishViewModel

@Composable
fun MapPickerScreen(
    navController: NavController,
    viewModel: WishViewModel
) {
    val context = LocalContext.current

    var selectedLatLng by remember {
        mutableStateOf<LatLng?>(null)
    }

    var radius by remember {
        mutableStateOf(viewModel.radiusState ?: 200f)
    }

    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(
            LatLng(20.5937, 78.9629), // India center
            5f
        )
    }

    Scaffold(
        topBar = {
            AppBarView(
                title = "Select Location",
                showBackButton = true,
                onBackNavClicked = { navController.navigateUp() }
            )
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

                // this is our marker on map
                selectedLatLng?.let { latLng ->
                    Marker(
                        state = MarkerState(position = latLng),
                        title = "Selected Location"
                    )

                    // 🔵 Radius Circle
                    Circle(
                        center = latLng,
                        radius = radius.toDouble(),
                        strokeColor = Color.Blue,
                        fillColor = Color.Blue.copy(alpha = 0.2f),
                        strokeWidth = 3f
                    )
                }
            }

            // 🎚 Radius Slider
            Text(
                text = "Radius: ${radius.toInt()} meters",
                modifier = Modifier.padding(8.dp)
            )

            Slider(
                value = radius,
                onValueChange = { radius = it },
                valueRange = 100f..1000f,
                steps = 8,
                modifier = Modifier.padding(horizontal = 16.dp)
            )

            // ✅ Confirm Button
            Button(
                onClick = {
                    if (selectedLatLng == null) {
                        Toast.makeText(
                            context,
                            "Please select a location",
                            Toast.LENGTH_SHORT
                        ).show()
                        return@Button
                    }

                    viewModel.setLocation(
                        lat = selectedLatLng!!.latitude,
                        lng = selectedLatLng!!.longitude,
                        radius = radius
                    )

                    navController.navigateUp()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Text("Confirm Location")
            }
        }
    }
}
