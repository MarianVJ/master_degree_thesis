package com.appfactory.cityapp.features.main.reports_operations.add_report

import android.net.Uri
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import coil.compose.AsyncImage
import com.appfactory.cityapp.features.main.reports_operations.add_report.maps_utils.rememberUserLocation
import com.appfactory.cityapp.models.Report
import com.appfactory.cityapp.models.User
import com.appfactory.cityapp.models.getCategoryNameById
import com.appfactory.cityapp.repositories.LikeManager
import com.appfactory.cityapp.repositories.UserFirebaseRepository
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.MapProperties
import com.google.maps.android.compose.MapUiSettings
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.MarkerState
import com.google.maps.android.compose.rememberCameraPositionState
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter


@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun ReportCreationSuccessScreen(navController: NavHostController) {
    val report = navController.previousBackStackEntry
        ?.savedStateHandle
        ?.get<Report>("report") ?: return

    val imageUri = navController.previousBackStackEntry
        ?.savedStateHandle
        ?.get<Uri>("imageUri")

    val currentUser = Firebase.auth.currentUser
    var user by remember { mutableStateOf<User?>(null) }

    LaunchedEffect(currentUser) {
        currentUser?.let {
            UserFirebaseRepository.getUserById(it.uid) { fetchedUser ->
                user = fetchedUser
            }
        }
    }


    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(
            LatLng(report!!.latitude, report!!.longitude),
            21f
        )
    }

    var likeCount by remember { mutableStateOf(0) }
    report?.let { r ->
        LaunchedEffect(r.reportId) {
            LikeManager.getLikeCount("r.reportId") { count ->
                likeCount = count
            }
        }
    }
    val userLocation = rememberUserLocation()

    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .padding(16.dp)
            .verticalScroll(scrollState)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                "\uD83C\uDF89 Raportul tău a fost creat!",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF4CAF50)
            )
        }
        Spacer(modifier = Modifier.height(8.dp))

        imageUri?.let {
            AsyncImage(
                model = it,
                contentDescription = "Imagine raport",
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp),
                contentScale = ContentScale.Fit
            )
        }
        Spacer(modifier = Modifier.height(16.dp))

        // Category Card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp)
                .border(1.dp, Color.Black, shape = RoundedCornerShape(8.dp)),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFF5F5F5))
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row {
                    Text("Categorie:", fontWeight = FontWeight.Bold)
                    Text(getCategoryNameById(report!!.categoryId))
                }
            }
        }
        Spacer(modifier = Modifier.height(8.dp))

        // Description Card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp)
                .border(1.dp, Color.Black, shape = RoundedCornerShape(8.dp)),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFF5F5F5))
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .heightIn(max = 150.dp)        // limit height
                        .verticalScroll(rememberScrollState())
                ) {
                    Row {
                        Text(
                            text = "Descriere: ",
                            fontWeight = FontWeight.Bold
                        )
                        Text(report!!.description)
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(8.dp))


        // Date Card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp)
                .border(1.dp, Color.Black, shape = RoundedCornerShape(8.dp)),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFF5F5F5))
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row {
                    Text("Data creării: ", fontWeight = FontWeight.Bold)
                    Text(formatDate(report!!.timestamp))
                }
            }
        }
        Spacer(modifier = Modifier.height(8.dp))


        // User Card
        user?.let { u ->

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
                    .border(
                        1.dp,
                        Color.Black,
                        shape = RoundedCornerShape(8.dp)
                    ),
                colors = CardDefaults.cardColors(
                    containerColor = Color(
                        0xFFF5F5F5
                    )
                )
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row {
                        Text("Autor:", fontWeight = FontWeight.Bold)
                        Text(u.firstName + " " + u.lastName)
                    }
                }
            }

        } ?: Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp)
                .border(1.dp, Color.Black, shape = RoundedCornerShape(8.dp)),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFF5F5F5))
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("Autor: Se încarcă...")
            }
        }
        Spacer(modifier = Modifier.height(8.dp))


        //REDUNDANT , considering it was just created

        // Likes Card
//        Card(
//            modifier = Modifier
//                .fillMaxWidth()
//                .padding(vertical = 8.dp)
//                .border(1.dp, Color.Black, shape = RoundedCornerShape(8.dp)),
//            colors = CardDefaults.cardColors(containerColor = Color(0xFFF5F5F5))
//        ){
//            Column(
//                modifier = Modifier.padding(12.dp),
//                verticalArrangement = Arrangement.spacedBy(8.dp)
//            ) {
//                Row {
//                    Text("Likes:", fontWeight = FontWeight.Bold)
//                    Text(likeCount.toString())
//                }
//            }
//        }
//        Spacer(modifier = Modifier.height(8.dp))


        // Location Card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp)
                .border(1.dp, Color.Black, shape = RoundedCornerShape(8.dp)),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFF5F5F5))
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row {
                    Text("Locație:", fontWeight = FontWeight.Bold)
                    Text("Adresă: ${report!!.address}")
                }
            }
        }
        Spacer(modifier = Modifier.height(8.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(150.dp)
        ) {
            GoogleMap(
                cameraPositionState = cameraPositionState,
                properties = MapProperties(
                    isMyLocationEnabled = true
                ),
                uiSettings = MapUiSettings(
                    myLocationButtonEnabled = true
                )
            ) {
                Marker(
                    state = MarkerState(
                        position = LatLng(report!!.latitude, report!!.longitude)
                    )
                )



            }
        }
    }
}


@RequiresApi(Build.VERSION_CODES.O)
fun formatDate(millis: Long): String {
    val dateTime = LocalDateTime.ofInstant(
        Instant.ofEpochMilli(millis),
        ZoneId.systemDefault()
    )

    val formatter = DateTimeFormatter.ofPattern("dd MMM yyyy, HH:mm")
    return dateTime.format(formatter)
}