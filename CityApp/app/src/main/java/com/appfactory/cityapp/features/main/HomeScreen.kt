package com.appfactory.cityapp.features.main

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.appfactory.cityapp.repositories.UserFirebaseRepository
import com.appfactory.cityapp.repositories.UserFirebaseRepository.getUserPhoneById
import com.google.firebase.Firebase
import com.google.firebase.auth.auth

// jorascuvlad@gmail.com
// parolanoua

@Composable
fun HomeScreen(navController: NavController) {

    val currentUser = Firebase.auth.currentUser
    var phone by remember { mutableStateOf<String?>(null) }


    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {


        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                "Welcome to the home screen",
                style = MaterialTheme.typography.headlineMedium
            )
            currentUser?.let {
                Spacer(modifier = Modifier.height(8.dp))
                Text("User ID: ${it.email}")
                Spacer(modifier = Modifier.height(8.dp))
                UserFirebaseRepository.getUserPhoneById(currentUser.uid) { it ->
                    phone = it
                }
                Text("Phone: ${phone}")


            }
            Spacer(modifier = Modifier.height(24.dp))

            Button(onClick = {
                Firebase.auth.signOut()
                navController.navigate("login") {
                    popUpTo(0) { inclusive = true }
                }
            }) {
                Text("Logout")
            }
        }

    }
}

