package com.appfactory.cityapp.features.main.reports_operations.interactive_map

import android.os.Build
import android.widget.Toast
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.appfactory.cityapp.features.main.reports_operations.add_report.formatDate
import com.appfactory.cityapp.features.main.reports_operations.add_report.maps_utils.rememberUserLocation
import com.appfactory.cityapp.models.Report
import com.appfactory.cityapp.models.User
import com.appfactory.cityapp.models.getCategoryNameById
import com.appfactory.cityapp.repositories.ImageViewModel
import com.appfactory.cityapp.repositories.LikeManager
import com.appfactory.cityapp.repositories.UserFirebaseRepository
import com.google.firebase.Firebase
import com.google.firebase.auth.auth

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun ReportInfoPopup(
    report: Report,
    onClose: () -> Unit
) {
    val SoftBlue = Color(0xFF42A5F5)
    val imageViewModel: ImageViewModel = viewModel()
    val context = LocalContext.current
    // --- State to store the image URL ---
    // Safe async image loading
    val imageUrl by imageViewModel.getImageUrlFlow(report.imageId)
        .collectAsState()

    // User who create Reports
    var user by remember { mutableStateOf<User?>(null) }
    LaunchedEffect(report.userCreatorId) {
        UserFirebaseRepository.getUserById(report.userCreatorId) { fetchedUser ->
            user = fetchedUser
        }
    }

    // The variables used for LIKE feature
    val currentUserId = Firebase.auth.currentUser?.uid ?: return
    var isLiked by remember { mutableStateOf(false) }
    var likeCount by remember { mutableStateOf(report.likes.toInt()) }
    val userLocation = rememberUserLocation()
    // Load if user liked
    LaunchedEffect(report.reportId) {
        LikeManager.isLiked(report.reportId, currentUserId) { liked ->
            isLiked = liked
        }
    }




    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
            .zIndex(5f)
    ) {
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color.White
            ),
            elevation = CardDefaults.cardElevation(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .padding(16.dp)
                    .heightIn(
                        min = 300.dp,                     // optional
                        max = (LocalContext.current.resources.displayMetrics.heightPixels * 0.65f).dp
                    )
                    .verticalScroll(rememberScrollState())
            ) {

                // --- Show image only when URL is loaded ---
                // ... rest of popup
                AsyncImage(
                    model = imageUrl,
                    contentDescription = null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp)
                )

                Spacer(Modifier.height(8.dp))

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
                            Text("Categorie: ", fontWeight = FontWeight.Bold)
                            Text(getCategoryNameById(report!!.categoryId))
                        }
                    }
                }
                Spacer(Modifier.height(4.dp))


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
                                .heightIn(max = 80.dp)        // limit height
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
                            Text("Dată creare: ", fontWeight = FontWeight.Bold)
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
                        Text("Author: Loading...")
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))

                // Like functionality SECTION
                Row(
                    modifier = Modifier
                        .padding(12.dp)
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    // Left side: text + count
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Like-uri❤️:", fontWeight = FontWeight.Bold)
                        Text(likeCount.toString())
                    }

                    // Right side: like icon
                    IconButton(
                        onClick = {
                            val userLat = userLocation?.latitude ?: return@IconButton
                            val userLng = userLocation?.longitude ?: return@IconButton

                            val results = FloatArray(1)
                            android.location.Location.distanceBetween(
                                userLat, userLng,
                                report.latitude, report.longitude,
                                results
                            )
                            val distance = results[0]

                            if (distance > 50) {
                                Toast.makeText(
                                    context,
                                    "Te afli prea departe de locația raportului",
                                    Toast.LENGTH_SHORT
                                ).show()
                                return@IconButton // too far
                            }
                            if (!isLiked) {
                                LikeManager.likeReport(report.reportId, currentUserId)
                                report.likes += 1;
                                isLiked = true
                                likeCount++
                            } else {
                                LikeManager.unlikeReport(report.reportId, currentUserId)
                                isLiked = false
                                report.likes -= 1;
                                likeCount--
                            }
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Default.Favorite,
                            contentDescription = null,
                            tint = if (isLiked) Color(0xFF2196F3) else Color.LightGray, // blue when liked
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }
                /// ---- end of LIKE section
                Spacer(Modifier.height(12.dp))

                Button(
                    onClick = onClose,
                    modifier = Modifier.align(Alignment.End),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SoftBlue,
                        contentColor = Color.White
                    )
                ) {
                    Text("Close")
                }
            }
        }
    }
}
