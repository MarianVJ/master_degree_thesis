//package com.appfactory.cityapp.features.main.reports_operations.interactive_map
//
//
//import android.os.Build
//import androidx.annotation.RequiresApi
//import androidx.compose.foundation.background
//import androidx.compose.foundation.layout.*
//import androidx.compose.foundation.shape.RoundedCornerShape
//import androidx.compose.material3.*
//import androidx.compose.runtime.*
//import androidx.compose.ui.Modifier
//import androidx.compose.ui.graphics.Color
//import androidx.compose.ui.unit.dp
//import androidx.compose.ui.zIndex
//import androidx.navigation.NavHostController
//import com.appfactory.cityapp.features.main.reports_operations.add_report.maps_utils.rememberUserLocation
//import com.appfactory.cityapp.features.main.reports_operations.list_reports.DropdownSelectorModern
//import com.appfactory.cityapp.models.Report
//import com.appfactory.cityapp.models.ReportCategory
//import com.appfactory.cityapp.models.getCategoryNameById
//import com.appfactory.cityapp.repositories.LikeManager.loadReportsWithLikes
//import com.google.android.gms.maps.CameraUpdateFactory
//import com.google.android.gms.maps.model.BitmapDescriptorFactory
//import com.google.android.gms.maps.model.CameraPosition
//import com.google.android.gms.maps.model.LatLng
//import com.google.maps.android.compose.*
//
//@RequiresApi(Build.VERSION_CODES.O)
//@OptIn(ExperimentalMaterial3Api::class)
//@Composable
//fun InteractiveMapScreen(navController: NavHostController) {
//    val isLoading = remember { mutableStateOf(true) }
//    val reportsList = remember { mutableStateListOf<Report>() }
//    var selectedCategory by remember { mutableStateOf("Toate") }
//    val filteredReports = reportsList.filter {
//        selectedCategory == "Toate" || getCategoryNameById(it.categoryId) == selectedCategory
//    }
//    var selectedReport by remember { mutableStateOf<Report?>(null) }
//
//    LaunchedEffect(Unit) {
//        loadReportsWithLikes { updatedList ->
//            reportsList.clear()
//            reportsList.addAll(updatedList)
//            isLoading.value = false
//        }
//    }
//
//    // The variables used for configure the focus to be on user location
//    val userLocation = rememberUserLocation()
//    val cameraPositionState = rememberCameraPositionState()
//
//// Only run if location is available
//    var mapLoaded by remember { mutableStateOf(false) }
//    LaunchedEffect(mapLoaded, userLocation) {
//        if (mapLoaded && userLocation != null) {
//            cameraPositionState.animate(
//                CameraUpdateFactory.newLatLngZoom(userLocation, 17f)
//            )
//        }
//    }
//
//
//    // Colors per category
//    val categoryColors = mapOf(
//        "1" to Color(0xFF4CAF50), // Spații verzi
//        "2" to Color(0xFFFF9800), // Încălcări locuințe
//        "3" to Color(0xFF2196F3), // Întreținerea străzilor
//        "4" to Color(0xFFF44336), // Servicii gunoi
//        "5" to Color(0xFF9C27B0), // Insecte și animale
//        "6" to Color(0xFF607D8B)  // Altele
//    )
//
//    Box(modifier = Modifier.fillMaxSize()) {
//        selectedReport?.let { report ->
//            ReportInfoPopup(
//                report = report,
//                onClose = { selectedReport = null }
//            )
//        }
//
//
//        if (isLoading.value) {
//            CircularProgressIndicator(modifier = Modifier.padding(16.dp))
//        } else {
////            val cameraPositionState = rememberCameraPositionState {
////                position = CameraPosition.fromLatLngZoom(
////                    reportsList.firstOrNull()
////                        ?.let { LatLng(it.latitude, it.longitude) } ?: LatLng(
////                        0.0,
////                        0.0
////                    ),
////                    21f
////                )
////            }
//
//            GoogleMap(
//                modifier = Modifier.fillMaxSize(),
//                cameraPositionState = cameraPositionState,
//                uiSettings = MapUiSettings(
//                    zoomControlsEnabled = true,
//                    myLocationButtonEnabled = true // adds the location button
//                ),
//                properties = MapProperties(
//                    isMyLocationEnabled = true // shows the blue dot for current location
//                ),
//                onMapLoaded = { mapLoaded = true }
//            ) {
//                filteredReports.forEachIndexed { index, report ->
//                    val position = LatLng(report.latitude, report.longitude)
//
//                    val markerHue = when (report.categoryId) {
//                        "1" -> BitmapDescriptorFactory.HUE_GREEN
//                        "2" -> BitmapDescriptorFactory.HUE_YELLOW
//                        "3" -> BitmapDescriptorFactory.HUE_BLUE
//                        "4" -> BitmapDescriptorFactory.HUE_RED
//                        "5" -> BitmapDescriptorFactory.HUE_MAGENTA
//                        "6" -> BitmapDescriptorFactory.HUE_CYAN
//                        else -> BitmapDescriptorFactory.HUE_AZURE
//                    }
//
//                    Marker(
//                        state = MarkerState(position),
//                        title = getCategoryNameById(report.categoryId),
//                        snippet = report.description.take(50),
//                        icon = BitmapDescriptorFactory.fromBitmap(
//                            MarkerIconFactory.createLikesMarker(
//                                report.likes,
//                                markerHue
//                            )
//                        ),
//                        onClick = {
//                            selectedReport = report
//                            true // prevent default Google popup
//                        }
//                    )
//
//                }
//
//            }
//            // Placeholder for top buttons
//            Row(
//                modifier = Modifier
//                    .wrapContentWidth()
//                    .padding(8.dp)
//                    .background(
//                        Color.White.copy(alpha = 0.9f),
//                        RoundedCornerShape(12.dp)
//                    )
//                    .padding(8.dp)
//                    .zIndex(1f)
//            ) {
//                Column {  // <-- add this
//                    Text(
//                        text = "Filtru",
//                        style = MaterialTheme.typography.labelSmall,
//                        color = Color.Gray,
//                        modifier = Modifier.padding(bottom = 4.dp)
//                    )
//
//                    DropdownSelectorModern(
//                        label = "Filtru", // label inside selector can stay same
//                        options = listOf("Toate") + ReportCategory.values().map { it.displayName },
//                        selectedOption = selectedCategory,
//                        onOptionSelected = { selectedCategory = it },
//                        width = 180.dp
//                    )
//                }
//            }
//
//
//        }
//    }
//}
