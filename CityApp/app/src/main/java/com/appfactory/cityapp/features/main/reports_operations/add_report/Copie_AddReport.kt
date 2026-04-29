//package com.appfactory.cityapp.features.main.reports_operations.add_report
//
//import android.Manifest
//import android.app.Activity.RESULT_OK
//import android.content.Intent
//import android.location.Geocoder
//import android.net.Uri
//import android.widget.Toast
//import androidx.activity.compose.rememberLauncherForActivityResult
//import androidx.activity.result.contract.ActivityResultContracts
//import androidx.annotation.RequiresPermission
//import androidx.compose.foundation.layout.Arrangement
//import androidx.compose.foundation.layout.Box
//import androidx.compose.foundation.layout.Column
//import androidx.compose.foundation.layout.Row
//import androidx.compose.foundation.layout.Spacer
//import androidx.compose.foundation.layout.fillMaxSize
//import androidx.compose.foundation.layout.fillMaxWidth
//import androidx.compose.foundation.layout.height
//import androidx.compose.foundation.layout.padding
//import androidx.compose.foundation.layout.width
//import androidx.compose.foundation.shape.RoundedCornerShape
//import androidx.compose.material3.Button
//import androidx.compose.material3.CircularProgressIndicator
//import androidx.compose.material3.OutlinedTextField
//import androidx.compose.material3.Text
//import androidx.compose.runtime.Composable
//import androidx.compose.runtime.LaunchedEffect
//import androidx.compose.runtime.getValue
//import androidx.compose.runtime.mutableStateOf
//import androidx.compose.runtime.remember
//import androidx.compose.runtime.setValue
//import androidx.compose.ui.Alignment
//import androidx.compose.ui.Modifier
//import androidx.compose.ui.graphics.Color
//import androidx.compose.ui.platform.LocalContext
//import androidx.compose.ui.unit.dp
//import androidx.lifecycle.viewmodel.compose.viewModel
//import androidx.navigation.NavHostController
//import com.appfactory.cityapp.features.main.navigation.AddReportScreenNestedRoutes
//import com.appfactory.cityapp.features.main.reports_operations.add_report.maps_utils.MapPickerActivity
//import com.appfactory.cityapp.features.main.reports_operations.add_report.maps_utils.distanceInMeters
//import com.appfactory.cityapp.models.Report
//import com.appfactory.cityapp.models.ReportCategory
//import com.appfactory.cityapp.repositories.ImageViewModel
//import com.appfactory.cityapp.repositories.LikeManager
//import com.appfactory.cityapp.repositories.ReportFirebaseRepository
//import com.google.accompanist.permissions.ExperimentalPermissionsApi
//import com.google.accompanist.permissions.isGranted
//import com.google.accompanist.permissions.rememberPermissionState
//import com.google.android.gms.location.LocationServices
//import com.google.firebase.Firebase
//import com.google.firebase.auth.auth
//import kotlinx.coroutines.CoroutineScope
//import kotlinx.coroutines.Dispatchers
//import kotlinx.coroutines.launch
//import java.util.Locale
//
//@RequiresPermission(allOf = [Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION])
//@OptIn(ExperimentalPermissionsApi::class)
//@Composable
//fun AddReportScreen(navController: NavHostController) {
//
//    val currentUser = Firebase.auth.currentUser
//    val imageViewModel: ImageViewModel = viewModel()
//    val context = LocalContext.current
//    var imageUri by remember { mutableStateOf<Uri?>(null) }
//
//
//    // --------------------
//    var description by remember { mutableStateOf("") }
//    var selectedCategory by remember { mutableStateOf<ReportCategory?>(null) }
//
//    var location by remember { mutableStateOf<Pair<Double, Double>?>(null) }
//
//    var isLoading by remember { mutableStateOf(false) }
//
//    //--------------------------------
//    // Used to get the user's location and ensure the report is within 50 meters
//    val fusedLocationClient =
//        LocationServices.getFusedLocationProviderClient(context)
//    var currentLocation by remember { mutableStateOf<Pair<Double, Double>?>(null) }
//
//    var locationStatus by remember { mutableStateOf<String?>(null) }
//    var isInRange by remember { mutableStateOf<Boolean?>(null) }
//    val permission =
//        rememberPermissionState(Manifest.permission.ACCESS_FINE_LOCATION)
//
//    LaunchedEffect(Unit) {
//        permission.launchPermissionRequest()
//    }
//
//    if (permission.status.isGranted) {
//        fusedLocationClient.lastLocation.addOnSuccessListener { loc ->
//            if (loc != null) currentLocation = Pair(loc.latitude, loc.longitude)
//        }
//    }
//
//    //--------------------------------
//    // The launcher for picking the location
//
//    val locationLauncher = rememberLauncherForActivityResult(
//        contract = ActivityResultContracts.StartActivityForResult()
//    ) { result ->
//        if (result.resultCode == RESULT_OK) {
//            val lat = result.data?.getDoubleExtra("lat", 0.0) ?: 0.0
//            val lng = result.data?.getDoubleExtra("lng", 0.0) ?: 0.0
//            location = Pair(lat, lng)
//
//            // pick the crt loc
//            currentLocation?.let { phoneLoc ->
//                val d =
//                    distanceInMeters(phoneLoc.first, phoneLoc.second, lat, lng)
//                if (d <= 50f) {
//                    locationStatus = "✅(within 50m)"
//                    isInRange = true
//                } else {
//                    locationStatus = "❌(beyond 50m)"
//                    isInRange = false
//                }
//            }
//        }
//    }
//
//
//    val launcher = rememberLauncherForActivityResult(
//        contract = ActivityResultContracts.GetContent()
//    ) { uri ->
//        uri?.let {
//            imageUri = it
////            imageViewModel.uploadImage(it)
//        }
//    }
//
//
//    // The LAYOUT FROM THIS
//    Column(
//        modifier = Modifier
//            .fillMaxSize()
//            .padding(16.dp),
//        verticalArrangement = Arrangement.spacedBy(32.dp),
//        horizontalAlignment = Alignment.CenterHorizontally
//    ) {
//
//
//        // 1) Upload image
//        Row(
//            verticalAlignment = Alignment.CenterVertically,
//            horizontalArrangement = Arrangement.spacedBy(10.dp)
//        ) { /* Image picker button + preview */
//            Text(
//                text = "Add Report Image",
//                modifier = Modifier.weight(1f)
//            )
//
//            Button(onClick = { launcher.launch("image/*") }) {
//                Text("Upload Image")
//            }
//
//            Box(modifier = Modifier.width(24.dp)) {
//                if (imageUri != null) {
//                    Text("✅", color = Color.Green)
//                }
//            }
//        }
//
//        // 2) Description
//        Row { /* OutlinedTextField for description */
//            OutlinedTextField(
//                value = description,
//                onValueChange = { description = it },
//                label = { Text("Write a description...") },
//                modifier = Modifier
//                    .fillMaxWidth()
//                    .height(80.dp),
//                shape = RoundedCornerShape(12.dp)
//            )
//        }
//
//        // 3) Category
//        Row { /* DropdownMenu for category selection */
//            CategoryDropdown(selectedCategory = selectedCategory) {
//                selectedCategory = it
//            }
//        }
//
//
//        // 4) Location
//        val permissionLauncher = rememberLauncherForActivityResult(
//            ActivityResultContracts.RequestMultiplePermissions()
//        ) { permissions ->
//            if (permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true) {
//                val intent = Intent(context, MapPickerActivity::class.java)
//                locationLauncher.launch(intent)
//            }
//        }
//        Row(
//            verticalAlignment = Alignment.CenterVertically,
//            horizontalArrangement = Arrangement.spacedBy(10.dp)
//        ) {
//            Text(text = "Pick Location", modifier = Modifier.weight(1f))
//            Button(onClick = {
//                permissionLauncher.launch(
//                    arrayOf(
//                        Manifest.permission.ACCESS_FINE_LOCATION,
//                        Manifest.permission.ACCESS_COARSE_LOCATION
//                    )
//                )
//            }) {
//                Text("Select")
//            }
//
//            Box(modifier = Modifier.width(80.dp)) {
//                locationStatus?.let {
//                    Text(
//                        text = it,
//                        color = if (it.contains("within")) Color.Green else Color.Red
//                    )
//                }
//            }
//
//        }
//
//        // Mama fraierilor este intotdeauna gravida
////        Row {
////            location?.let {
////                Text(text = location.toString())
////            }
////        }
//
//        Button(onClick = { /* submit report */
//
//            if (imageUri != null && description != "" && selectedCategory != null
//                && location != null && isInRange == true
//            ) {
//
//                isLoading = true;
//                imageUri?.let {
//
//
//                    CoroutineScope(Dispatchers.Main).launch {
//                        val imageData = imageViewModel.uploadImage(imageUri!!)
//                        if (imageData != null) {
//                            // now add report safely
//                            imageData?.let {
//
//                                // obtain the address, based on location picked
//                                val geocoder =
//                                    Geocoder(context, Locale.getDefault())
//                                val addressText = try {
//                                    val result = geocoder.getFromLocation(
//                                        location!!.first - 0.5f,
//                                        location!!.second,
//                                        1
//                                    )
//                                    result?.firstOrNull()?.getAddressLine(0)
//                                        ?: "Unknown address"
//                                } catch (e: Exception) {
//                                    "Error getting address"
//                                }
//
//                                // Also check the phone location is near , PIN PICKED
//                                var createdReport = Report(
//                                    "",
//                                    imageData.imageName,
//                                    selectedCategory!!.id,
//                                    currentUser!!.uid,
//                                    description,
//                                    location!!.first,
//                                    location!!.second,
//                                    addressText,
//                                    System.currentTimeMillis(),
//                                )
//                                ReportFirebaseRepository.addReport(
//                                    createdReport
//                                ) {
//
//                                    Toast.makeText(
//                                        context,
//                                        "Report Added successfully",
//                                        Toast.LENGTH_SHORT
//                                    ).show()
//
//                                    navController.currentBackStackEntry
//                                        ?.savedStateHandle
//                                        ?.set("report", createdReport)
//
//                                    navController.currentBackStackEntry
//                                        ?.savedStateHandle
//                                        ?.set("imageUri", imageUri)
//
//                                    navController.navigate(
//                                        AddReportScreenNestedRoutes.ReportAddedSuccesfully.route
//                                    ) {
//                                    }
//                                }
//                            }
//
//                        }
//                        isLoading = false
//                    }
//
//
//                }
//
//            } else {
//                if (isInRange == true) {
//                    Toast.makeText(
//                        context,
//                        "Please fill in all fields",
//                        Toast.LENGTH_SHORT
//                    ).show()
//                } else {
//                    Toast.makeText(
//                        context,
//                        "You must be in range of the location you selected",
//                        Toast.LENGTH_SHORT
//                    ).show()
//                }
//            }
//
//
//        }) {
//            Text("Submit Report")
//        }
//
//        if (isLoading) {
//            CircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally))
//        }
//    }
//}
//
