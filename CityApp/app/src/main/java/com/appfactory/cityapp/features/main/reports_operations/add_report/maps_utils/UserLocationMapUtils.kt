package com.appfactory.cityapp.features.main.reports_operations.add_report.maps_utils
import android.Manifest
import android.content.pm.PackageManager
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.core.app.ActivityCompat
import com.google.android.gms.location.LocationServices
import com.google.android.gms.maps.model.LatLng

@Composable
fun rememberUserLocation(): LatLng? {
    val context = LocalContext.current
    var userLocation by remember { mutableStateOf<LatLng?>(null) }

    LaunchedEffect(Unit) {
        val client = LocationServices.getFusedLocationProviderClient(context)

        if (ActivityCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
        ) {
            client.lastLocation.addOnSuccessListener { loc ->
                if (loc != null) {
                    userLocation = LatLng(loc.latitude, loc.longitude)
                }
            }
        }
    }

    return userLocation
}
