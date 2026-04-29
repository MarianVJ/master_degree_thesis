package com.appfactory.cityapp.features.main.reports_operations.add_report.maps_utils

import android.Manifest
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.annotation.RequiresPermission
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.maps.model.LatLng


class MapPickerActivity : ComponentActivity() {

    private lateinit var fusedClient: FusedLocationProviderClient

    @RequiresPermission(allOf = [Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION])
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        fusedClient = LocationServices.getFusedLocationProviderClient(this)

//        fusedClient.lastLocation.addOnSuccessListener { location ->
//            val current = if (location != null)
//                LatLng(location.latitude, location.longitude)
//            else null
//
//            setContent {
//                MapPickerScreen(current) { latLng ->
//                    val intent = Intent().apply {
//                        putExtra("lat", latLng.latitude)
//                        putExtra("lng", latLng.longitude)
//                    }
//                    setResult(RESULT_OK, intent)
//                    finish()
//                }
//            }
//        }

        fusedClient.getCurrentLocation(
            Priority.PRIORITY_HIGH_ACCURACY,
            null
        ).addOnSuccessListener { location ->
            val current = if (location != null)
                LatLng(location.latitude, location.longitude)
            else
                LatLng(44.4268, 26.1025) // fallback city center

            setContent {
                MapPickerScreen(current) { latLng ->
                    val intent = Intent().apply {
                        putExtra("lat", latLng.latitude)
                        putExtra("lng", latLng.longitude)
                    }
                    setResult(RESULT_OK, intent)
                    finish()
                }
            }
        }
    }
}


//class MapPickerActivity : ComponentActivity() {
//    override fun onCreate(savedInstanceState: Bundle?) {
//        super.onCreate(savedInstanceState)
//        setContent {
//            MapPickerScreen { latLng ->
//                val intent = Intent().apply {
//                    putExtra("lat", latLng.latitude)
//                    putExtra("lng", latLng.longitude)
//                }
//                setResult(RESULT_OK, intent)
//                finish()
//            }
//        }
//    }
//}