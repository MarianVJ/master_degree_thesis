//package com.appfactory.cityapp.features.main.reports_operations.list_reports
//
//import android.location.Location
//import android.net.Uri
//import android.os.Build
//import android.widget.Toast
//import androidx.annotation.RequiresApi
//import androidx.compose.foundation.border
//import androidx.compose.foundation.layout.Arrangement
//import androidx.compose.foundation.layout.Box
//import androidx.compose.foundation.layout.Column
//import androidx.compose.foundation.layout.Row
//import androidx.compose.foundation.layout.Spacer
//import androidx.compose.foundation.layout.fillMaxSize
//import androidx.compose.foundation.layout.fillMaxWidth
//import androidx.compose.foundation.layout.height
//import androidx.compose.foundation.layout.heightIn
//import androidx.compose.foundation.layout.padding
//import androidx.compose.foundation.layout.size
//import androidx.compose.foundation.rememberScrollState
//import androidx.compose.foundation.shape.RoundedCornerShape
//import androidx.compose.foundation.verticalScroll
//import androidx.compose.material.icons.Icons
//import androidx.compose.material.icons.filled.Favorite
//import androidx.compose.material3.Button
//import androidx.compose.material3.ButtonDefaults
//import androidx.compose.material3.Card
//import androidx.compose.material3.CardDefaults
//import androidx.compose.material3.Icon
//import androidx.compose.material3.IconButton
//import androidx.compose.material3.MaterialTheme
//import androidx.compose.material3.Scaffold
//import androidx.compose.material3.Text
//import androidx.compose.runtime.Composable
//import androidx.compose.runtime.LaunchedEffect
//import androidx.compose.runtime.collectAsState
//import androidx.compose.runtime.getValue
//import androidx.compose.runtime.mutableStateListOf
//import androidx.compose.runtime.mutableStateOf
//import androidx.compose.runtime.remember
//import androidx.compose.runtime.setValue
//import androidx.compose.runtime.toString
//import androidx.compose.ui.Alignment
//import androidx.compose.ui.Modifier
//import androidx.compose.ui.graphics.Color
//import androidx.compose.ui.layout.ContentScale
//import androidx.compose.ui.platform.LocalContext
//import androidx.compose.ui.text.font.FontWeight
//import androidx.compose.ui.unit.dp
//import androidx.compose.ui.unit.sp
//import androidx.lifecycle.viewmodel.compose.viewModel
//import androidx.navigation.NavHostController
//import coil.compose.AsyncImage
//import com.appfactory.cityapp.features.main.reports_operations.add_report.formatDate
//import com.appfactory.cityapp.features.main.reports_operations.add_report.maps_utils.rememberUserLocation
//import com.appfactory.cityapp.models.Report
//import com.appfactory.cityapp.models.User
//import com.appfactory.cityapp.models.getCategoryNameById
//import com.appfactory.cityapp.repositories.ImageViewModel
//import com.appfactory.cityapp.repositories.LikeManager
//import com.appfactory.cityapp.repositories.UserFirebaseRepository
//import com.google.android.gms.maps.model.CameraPosition
//import com.google.android.gms.maps.model.LatLng
//import com.google.firebase.Firebase
//import com.google.firebase.auth.auth
//import com.google.maps.android.compose.GoogleMap
//import com.google.maps.android.compose.MapProperties
//import com.google.maps.android.compose.MapUiSettings
//import com.google.maps.android.compose.Marker
//import com.google.maps.android.compose.MarkerState
//import com.google.maps.android.compose.rememberCameraPositionState
//
//
//@RequiresApi(Build.VERSION_CODES.O)
//@Composable
//fun ListReportsScreenSecond(navController: NavHostController) {
//
//
//    val report = navController.previousBackStackEntry
//        ?.savedStateHandle
//        ?.get<Report>("report") ?: return
//
//    val context = LocalContext.current
//    val imageViewModel: ImageViewModel = viewModel()
//
//    // Collect cached image URL
//    val imageUrl by imageViewModel.getImageUrlFlow(report.imageId)
//        .collectAsState()
//
//    val currentUser = Firebase.auth.currentUser
//    var user by remember { mutableStateOf<User?>(null) }
//
//
//    // The variables used for LIKE feature
//    val currentUserId = Firebase.auth.currentUser?.uid ?: return
//
//    var isLiked by remember { mutableStateOf(false) }
//    var likeCount by remember { mutableStateOf(report.likes.toInt()) }
//    val userLocation = rememberUserLocation()
//
//    // Load if user liked
//    LaunchedEffect(report.reportId) {
//        LikeManager.isLiked(report.reportId, currentUserId) { liked ->
//            isLiked = liked
//        }
//    }
//    LaunchedEffect(report.userCreatorId) {
//        UserFirebaseRepository.getUserById(report.userCreatorId) { fetchedUser ->
//            user = fetchedUser
//        }
//    }
//
//
//    val cameraPositionState = rememberCameraPositionState {
//        position = CameraPosition.fromLatLngZoom(
//            LatLng(report!!.latitude, report!!.longitude),
//            21f
//        )
//    }
//
//
//
//    val scrollState = rememberScrollState()
//
//    Column(
//        modifier = Modifier
//            .padding(16.dp)
//            .verticalScroll(scrollState)
//    ) {
//        Box(
//            modifier = Modifier
//                .fillMaxWidth()
//                .padding(vertical = 12.dp),
//            contentAlignment = Alignment.Center
//        ) {
//            Text(
//                "Report Information",
//                fontSize = 20.sp,
//                fontWeight = FontWeight.Bold,
//                color = Color(0xFF2196F3)
//            )
//        }
//        Spacer(modifier = Modifier.height(8.dp))
//
//        imageUrl?.let {
//            AsyncImage(
//                model = it,
//                contentDescription = "Detalii raport",
//                modifier = Modifier
//                    .fillMaxWidth()
//                    .height(200.dp),
//                contentScale = ContentScale.Fit
//            )
//        }
//        Spacer(modifier = Modifier.height(16.dp))
//
//        // Category Card
//        Card(
//            modifier = Modifier
//                .fillMaxWidth()
//                .padding(vertical = 8.dp)
//                .border(1.dp, Color.Black, shape = RoundedCornerShape(8.dp)),
//            colors = CardDefaults.cardColors(containerColor = Color(0xFFF5F5F5))
//        ) {
//            Column(
//                modifier = Modifier.padding(12.dp),
//                verticalArrangement = Arrangement.spacedBy(8.dp)
//            ) {
//                Row {
//                    Text("Categorie:", fontWeight = FontWeight.Bold)
//                    Text(getCategoryNameById(report!!.categoryId))
//                }
//            }
//        }
//        Spacer(modifier = Modifier.height(8.dp))
//
//        // Description Card
//        Card(
//            modifier = Modifier
//                .fillMaxWidth()
//                .padding(vertical = 8.dp)
//                .border(1.dp, Color.Black, shape = RoundedCornerShape(8.dp)),
//            colors = CardDefaults.cardColors(containerColor = Color(0xFFF5F5F5))
//        ) {
//            Column(
//                modifier = Modifier.padding(12.dp),
//                verticalArrangement = Arrangement.spacedBy(8.dp)
//            ) {
//                Box(
//                    modifier = Modifier
//                        .heightIn(max = 150.dp)        // limit height
//                        .verticalScroll(rememberScrollState())
//                ) {
//                    Row {
//                        Text(
//                            text = "Descriere: ",
//                            fontWeight = FontWeight.Bold
//                        )
//                        Text(report!!.description)
//                    }
//                }
//            }
//        }
//        Spacer(modifier = Modifier.height(8.dp))
//
//
//        // Date Card
//        Card(
//            modifier = Modifier
//                .fillMaxWidth()
//                .padding(vertical = 8.dp)
//                .border(1.dp, Color.Black, shape = RoundedCornerShape(8.dp)),
//            colors = CardDefaults.cardColors(containerColor = Color(0xFFF5F5F5))
//        ) {
//            Column(
//                modifier = Modifier.padding(12.dp),
//                verticalArrangement = Arrangement.spacedBy(8.dp)
//            ) {
//                Row {
//                    Text("Dată creare: ", fontWeight = FontWeight.Bold)
//                    Text(formatDate(report!!.timestamp))
//                }
//            }
//        }
//        Spacer(modifier = Modifier.height(8.dp))
//
//
//        // User Card
//        user?.let { u ->
//
//            Card(
//                modifier = Modifier
//                    .fillMaxWidth()
//                    .padding(vertical = 8.dp)
//                    .border(
//                        1.dp,
//                        Color.Black,
//                        shape = RoundedCornerShape(8.dp)
//                    ),
//                colors = CardDefaults.cardColors(
//                    containerColor = Color(
//                        0xFFF5F5F5
//                    )
//                )
//            ) {
//                Column(
//                    modifier = Modifier.padding(12.dp),
//                    verticalArrangement = Arrangement.spacedBy(8.dp)
//                ) {
//                    Row {
//                        Text("Autor:", fontWeight = FontWeight.Bold)
//                        Text(u.firstName + " " + u.lastName)
//                    }
//                }
//            }
//
//        } ?: Card(
//            modifier = Modifier
//                .fillMaxWidth()
//                .padding(vertical = 8.dp)
//                .border(1.dp, Color.Black, shape = RoundedCornerShape(8.dp)),
//            colors = CardDefaults.cardColors(containerColor = Color(0xFFF5F5F5))
//        ) {
//            Column(
//                modifier = Modifier.padding(12.dp),
//                verticalArrangement = Arrangement.spacedBy(8.dp)
//            ) {
//                Text("Autor: Se încarcă...")
//            }
//        }
//        Spacer(modifier = Modifier.height(8.dp))
//
//
//        //REDUNDANT , considering it was just created
//
//// Likes Card
//        Card(
//            modifier = Modifier
//                .fillMaxWidth()
//                .padding(vertical = 8.dp)
//                .border(1.dp, Color.Black, shape = RoundedCornerShape(8.dp)),
//            colors = CardDefaults.cardColors(containerColor = Color(0xFFF5F5F5))
//        ) {
//            Row(
//                modifier = Modifier
//                    .padding(12.dp)
//                    .fillMaxWidth(),
//                horizontalArrangement = Arrangement.SpaceBetween,
//                verticalAlignment = Alignment.CenterVertically
//            ) {
//
//                // Left side: text + count
//                Row(verticalAlignment = Alignment.CenterVertically) {
//                    Text("Like-uri: ", fontWeight = FontWeight.Bold)
//                    Text(likeCount.toString())
//                }
//
//                // Right side: like icon
//                IconButton(
//                    onClick = {
//                        val userLat = userLocation?.latitude ?: return@IconButton
//                        val userLng = userLocation?.longitude ?: return@IconButton
//
//                        val results = FloatArray(1)
//                        Location.distanceBetween(
//                            userLat, userLng,
//                            report.latitude, report.longitude,
//                            results
//                        )
//                        val distance = results[0]
//
//                        if (distance > 50) {
//                            Toast.makeText(
//                                context,
//                                "Te afli prea departe de locația raportului",
//                                Toast.LENGTH_SHORT
//                            ).show()
//                            return@IconButton
//                        } // too far
//
//                        if (!isLiked) {
//                            LikeManager.likeReport(report.reportId, currentUserId)
//                            isLiked = true
//                            likeCount++
//                        } else {
//                            LikeManager.unlikeReport(report.reportId, currentUserId)
//                            isLiked = false
//                            likeCount--
//                        }
//                    }
//                ) {
//                    Icon(
//                        imageVector = Icons.Default.Favorite,
//                        contentDescription = null,
//                        tint = if (isLiked) Color(0xFF2196F3) else Color.LightGray, // blue when liked
//                        modifier = Modifier.size(28.dp)
//                    )
//                }
//            }
//        }
//
//
//
//
//
//
//        // Location Card
//        Card(
//            modifier = Modifier
//                .fillMaxWidth()
//                .padding(vertical = 8.dp)
//                .border(1.dp, Color.Black, shape = RoundedCornerShape(8.dp)),
//            colors = CardDefaults.cardColors(containerColor = Color(0xFFF5F5F5))
//        ) {
//            Column(
//                modifier = Modifier.padding(12.dp),
//                verticalArrangement = Arrangement.spacedBy(8.dp)
//            ) {
//                Row {
//                    Text("Locație:", fontWeight = FontWeight.Bold)
//                    Text("Locație: ${report!!.address}")
//                }
//            }
//        }
//        Spacer(modifier = Modifier.height(8.dp))
//
//        Box(
//            modifier = Modifier
//                .fillMaxWidth()
//                .height(150.dp)
//        ) {
//            GoogleMap(
//                cameraPositionState = cameraPositionState,
//                properties = MapProperties(
//                    isMyLocationEnabled = true
//                ),
//                uiSettings = MapUiSettings(
//                    myLocationButtonEnabled = true
//                )
//            ) {
//                Marker(
//                    state = MarkerState(
//                        position = LatLng(report!!.latitude, report!!.longitude)
//                    )
//                )
//
//
//            }
//        }
//    }
//}
//
