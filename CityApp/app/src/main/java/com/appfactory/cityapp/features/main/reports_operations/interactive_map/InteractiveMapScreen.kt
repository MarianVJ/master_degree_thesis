package com.appfactory.cityapp.features.main.reports_operations.interactive_map

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.appfactory.cityapp.features.main.reports_operations.add_report.maps_utils.rememberUserLocation
import com.appfactory.cityapp.features.main.reports_operations.list_reports.DropdownSelectorModern
import com.appfactory.cityapp.models.ReportCategory
import com.appfactory.cityapp.models.getCategoryNameById
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.*

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun InteractiveMapScreen(
    navController: NavHostController,
    viewModel: InteractiveMapViewModel = viewModel()
) {
    val userLocation = rememberUserLocation()
    val cameraPositionState = rememberCameraPositionState()

    LaunchedEffect(Unit) { viewModel.loadReports() }

    LaunchedEffect(viewModel.mapLoaded, userLocation) {
        if (viewModel.mapLoaded && userLocation != null) {
            cameraPositionState.animate(CameraUpdateFactory.newLatLngZoom(userLocation, 17f))
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        if (viewModel.isLoading) {
            CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
        } else {
            GoogleMap(
                modifier = Modifier.fillMaxSize(),
                cameraPositionState = cameraPositionState,
                onMapLoaded = { viewModel.mapLoaded = true },
                properties = MapProperties(isMyLocationEnabled = true),
                uiSettings = MapUiSettings(zoomControlsEnabled = true, myLocationButtonEnabled = true)
            ) {
                viewModel.filteredReports.forEach { report ->
                    // CACHING BITMAP: Only refreshes if likes change
                    val markerIcon = remember(report.reportId, report.likes) {
                        BitmapDescriptorFactory.fromBitmap(
                            MarkerIconFactory.createLikesMarker(report.likes, viewModel.getMarkerHue(report.categoryId))
                        )
                    }

                    Marker(
                        state = MarkerState(position = LatLng(report.latitude, report.longitude)),
                        title = getCategoryNameById(report.categoryId),
                        icon = markerIcon,
                        onClick = {
                            viewModel.selectedReport = report
                            true
                        }
                    )
                }
            }

            // Top Filter Row
            FilterOverlay(
                selected = viewModel.selectedCategory,
                onSelect = { viewModel.selectedCategory = it }
            )
        }

        viewModel.selectedReport?.let { report ->
            ReportInfoPopup(report = report, onClose = { viewModel.selectedReport = null })
        }
    }
}

@Composable
fun FilterOverlay(selected: String, onSelect: (String) -> Unit) {
    Row(
        modifier = Modifier.padding(8.dp).zIndex(1f)
            .background(Color.White.copy(alpha = 0.9f), RoundedCornerShape(12.dp)).padding(8.dp)
    ) {
        Column {
            Text("Filtru", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
            DropdownSelectorModern(
                label = "Filtru",
                options = listOf("Toate") + ReportCategory.values().map { it.displayName },
                selectedOption = selected,
                onOptionSelected = onSelect,
                width = 180.dp
            )
        }
    }
}