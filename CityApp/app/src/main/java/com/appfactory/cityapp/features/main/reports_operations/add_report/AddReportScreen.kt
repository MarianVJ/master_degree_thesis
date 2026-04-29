package com.appfactory.cityapp.features.main.reports_operations.add_report

import android.Manifest
import android.app.Activity.RESULT_OK
import android.content.Intent
import android.location.Geocoder
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.RequiresPermission
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.appfactory.cityapp.features.main.navigation.AddReportScreenNestedRoutes
import com.appfactory.cityapp.features.main.reports_operations.add_report.maps_utils.MapPickerActivity
import com.appfactory.cityapp.features.main.reports_operations.add_report.maps_utils.distanceInMeters
import com.appfactory.cityapp.models.Report
import com.appfactory.cityapp.models.ReportCategory
import com.appfactory.cityapp.repositories.ImageViewModel
import com.appfactory.cityapp.repositories.LikeManager
import com.appfactory.cityapp.repositories.ReportFirebaseRepository
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState
import com.google.android.gms.location.LocationServices
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.Locale

@RequiresPermission(allOf = [Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION])
@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun AddReportScreen(navController: NavHostController) {

    val imageViewModel: ImageViewModel = viewModel()
    val viewModel: AddReportViewModel = viewModel(
        factory = AddReportViewModelFactory(imageViewModel)
    )

    val context = LocalContext.current

    val permission =
        rememberPermissionState(Manifest.permission.ACCESS_FINE_LOCATION)
    LaunchedEffect(Unit) { permission.launchPermissionRequest() }

    val fusedLocationClient =
        LocationServices.getFusedLocationProviderClient(context)
    if (permission.status.isGranted) {
        fusedLocationClient.lastLocation.addOnSuccessListener { loc ->
            loc?.let { viewModel.setCurrentLocation(it.latitude, it.longitude) }
        }
    }

    val locationLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK) {
            val lat = result.data?.getDoubleExtra("lat", 0.0) ?: 0.0
            val lng = result.data?.getDoubleExtra("lng", 0.0) ?: 0.0
            viewModel.setPickedLocation(lat, lng)
        }
    }

    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri -> uri?.let { viewModel.updateImageUri(it) } }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text("Adăugare imagine raport", modifier = Modifier.width(160.dp))

            //
            Button(
                onClick = { launcher.launch("image/*") },
                modifier = Modifier.width(160.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF90CAF9), // light blue
                    contentColor = Color.White
                )
            ) { Text("Încărcare imagine") }


            Box(modifier = Modifier.width(24.dp)) {
                if (viewModel.imageUri != null) Text(
                    "✅",
                    color = Color.Green
                )
            }
        }

        Row {
            OutlinedTextField(
                value = viewModel.description,
                onValueChange = viewModel::updateDescription,
                label = { Text("Introduceți o descriere...") },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(80.dp),
                shape = RoundedCornerShape(12.dp)
            )
        }

        Row {
            CategoryDropdown(selectedCategory = viewModel.selectedCategory) {
                viewModel.setCategory(
                    it
                )
            }
        }

        val permissionLauncher = rememberLauncherForActivityResult(
            ActivityResultContracts.RequestMultiplePermissions()
        ) { permissions ->
            if (permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true) {
                val intent = Intent(context, MapPickerActivity::class.java)
                locationLauncher.launch(intent)
            }
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text("Selectare locație", modifier = Modifier.width(160.dp))
            Button(
                onClick = {
                    permissionLauncher.launch(
                        arrayOf(
                            Manifest.permission.ACCESS_FINE_LOCATION,
                            Manifest.permission.ACCESS_COARSE_LOCATION
                        )
                    )
                }, modifier = Modifier.width(160.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF90CAF9), // light blue
                    contentColor = Color.White
                )
            ) { Text("Selectează") }
            Box(modifier = Modifier.width(80.dp)) {
                viewModel.locationStatus?.let {
                    Text(
                        if (it.contains("În raza")) "✅" else "❌",
                        color = if (it.contains("În raza")) Color.Green else Color.Red
                    )
                }
            }
        }

        Button(
            onClick = {
                viewModel.submitReport(
                    context,
                    onSuccess = { report ->
                        Toast.makeText(
                            context,
                            "Raportul a fost adăugat cu succes",
                            Toast.LENGTH_SHORT
                        ).show()
                        navController.currentBackStackEntry?.savedStateHandle?.set(
                            "report",
                            report
                        )
                        navController.currentBackStackEntry?.savedStateHandle?.set(
                            "imageUri",
                            viewModel.imageUri
                        )
                        navController.navigate(AddReportScreenNestedRoutes.ReportAddedSuccesfully.route) {}
                    },
                    onError = {
                        Toast.makeText(context, it, Toast.LENGTH_SHORT).show()
                    }
                )
            },
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF4CAF50), // green
                contentColor = Color.White
            )
        ) { Text("Trimite raportul") }

        if (viewModel.isLoading) CircularProgressIndicator(
            modifier = Modifier.align(
                Alignment.CenterHorizontally
            )
        )
    }
}
