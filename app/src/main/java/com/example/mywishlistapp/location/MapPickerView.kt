package com.example.mywishlistapp.location

import com.example.mywishlistapp.AppBarView
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.mywishlistapp.WishViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MapPickerView(
    navController: NavController,
    viewModel: WishViewModel
) {

    // Temporary dummy values (next step me Google Map add hoga)
    val dummyLat = 28.6139
    val dummyLng = 77.2090
    val dummyRadius = 200f

    Scaffold(
        topBar = {
            AppBarView(
                title = "Pick Location",
                showBackButton = true,
                onBackNavClicked = { navController.navigateUp() }
            )
        }
    ) { padding ->

        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
        ) {

            Text("🗺️ Map will be here", style = MaterialTheme.typography.titleMedium)

            Spacer(modifier = Modifier.height(20.dp))

            Button(
                modifier = Modifier.fillMaxWidth(),
                onClick = {
                    viewModel.setLocation(
                        lat = dummyLat,
                        lng = dummyLng,
                        radius = dummyRadius
                    )

                    navController.navigateUp()
                }
            ) {
                Text("✅ Confirm Location")
            }
        }
    }
}
