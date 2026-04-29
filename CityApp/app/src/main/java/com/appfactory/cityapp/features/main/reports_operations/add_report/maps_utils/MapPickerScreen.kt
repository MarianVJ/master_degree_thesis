package com.appfactory.cityapp.features.main.reports_operations.add_report.maps_utils

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.MapProperties
import com.google.maps.android.compose.MapUiSettings
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.MarkerState
import com.google.maps.android.compose.rememberCameraPositionState


@Composable
fun MapPickerScreen(
    lastKnownLocation: LatLng?,     // ← add this
    onLocationSelected: (LatLng) -> Unit
) {
    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(
            lastKnownLocation ?: LatLng(0.0, 0.0),
            38f
        )
    }


    var selectedLatLng by remember { mutableStateOf<LatLng?>(null) }

    Box(Modifier.fillMaxSize()) {
        GoogleMap(
            modifier = Modifier.fillMaxSize(),
            cameraPositionState = cameraPositionState,
            properties = MapProperties(isMyLocationEnabled = true),
            uiSettings = MapUiSettings(myLocationButtonEnabled = true),
            onMapClick = { latLng -> selectedLatLng = latLng }
        ) {
            selectedLatLng?.let {
                Marker(state = MarkerState(position = it), title = "Selected Location")
            }
        }

        FloatingActionButton(
            onClick = { selectedLatLng?.let(onLocationSelected) },
            modifier = Modifier.align(Alignment.BottomEnd).padding(16.dp)
        ) {
            Icon(Icons.Default.Check, null)
        }
    }
}

//@Composable
//fun MapPickerScreen(onLocationSelected: (LatLng) -> Unit) {
//    var selectedLatLng by remember { mutableStateOf<LatLng?>(null) }
//
//    Box(modifier = Modifier.fillMaxSize()) {
//        GoogleMap(
//            modifier = Modifier.fillMaxSize(),
//            onMapClick = { latLng -> selectedLatLng = latLng }
//        ) {
//            selectedLatLng?.let {
//                Marker(state = MarkerState(position = it), title = "Selected Location")
//            }
//        }
//
//        FloatingActionButton(
//            onClick = { selectedLatLng?.let { onLocationSelected(it) } },
//            modifier = Modifier
//                .align(Alignment.BottomEnd)
//                .padding(16.dp)
//        ) {
//            Icon(Icons.Default.Check, contentDescription = "Confirm Location")
//        }
//    }
//}