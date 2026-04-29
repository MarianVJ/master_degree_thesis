package com.appfactory.cityapp.features.main.profile

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.NavHostController
import com.appfactory.cityapp.features.main.navigation.ProfileNestedScreenRoutes
import com.appfactory.cityapp.models.User
import com.appfactory.cityapp.repositories.UserFirebaseRepository
import com.google.firebase.Firebase
import com.google.firebase.auth.auth


@Composable
fun ProfileScreen(
    navController: NavHostController,
    loginNavcontroller: NavController
) {
    val SoftRed = Color(0xFFEF5350)
    val currentUser = Firebase.auth.currentUser
    var phone by remember { mutableStateOf<String?>(null) }

    var user by remember { mutableStateOf<User?>(null) }
    val SoftBlue = Color(0xFF42A5F5) //

    LaunchedEffect(currentUser) {
        currentUser?.let {
            UserFirebaseRepository.getUserById(it.uid) { fetchedUser ->
                user = fetchedUser
            }
        }
    }


    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {

        if (user == null) {
            // Show a loading spinner while user is null
            CircularProgressIndicator()
        } else {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    "Profil utilizator",
                    style = MaterialTheme.typography.headlineMedium
                )

                user?.let { u ->
                    Card(Modifier.padding(16.dp)) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            ProfileItem("Prenume", u.firstName)
                            ProfileItem("Nume", u.lastName)
                            ProfileItem("Email", currentUser?.email ?: "")
                            ProfileItem("Număr de telefon", u.phone)
                        }
                        Button(
                            onClick = {
                                navController.navigate(
                                    ProfileNestedScreenRoutes.EditProfile.withArgs(
                                        user!!.id,
                                        user!!.firstName,
                                        user!!.lastName,
                                        user!!.phone
                                    )
                                )
                            },
                            modifier = Modifier.fillMaxWidth(0.5f),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = SoftBlue,
                                contentColor = Color.White
                            )
                        ) {
                            Text("Editează")
                        }
                    }
                }
                Spacer(modifier = Modifier.height(24.dp))

                Button(
                    onClick = {
                        Firebase.auth.signOut()
                        loginNavcontroller.navigate("login") {
                            popUpTo(0) { inclusive = true }
                        }
                    }, modifier = Modifier
                        .fillMaxWidth(0.5f)  // optional width
                        .align(Alignment.Start),
                    colors = ButtonDefaults.buttonColors(containerColor = SoftRed)
                ) {
                    Text("Deconectare")
                }
            }
        }


    }

}

@Composable
fun ProfileItem(label: String, value: String?) {
    Row {
        Text(
            "$label:",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.primary
        )
        Spacer(Modifier.padding(start = 8.dp))
        Text(value ?: "-", style = MaterialTheme.typography.bodyLarge)
    }
}