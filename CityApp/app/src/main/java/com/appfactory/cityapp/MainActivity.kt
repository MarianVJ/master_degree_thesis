package com.appfactory.cityapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.appfactory.cityapp.features.auth.LoginScreen
import com.appfactory.cityapp.features.auth.MfaScreen
import com.appfactory.cityapp.features.auth.PhoneLoginScreen
import com.appfactory.cityapp.features.auth.SignupScreen
import com.appfactory.cityapp.features.main.HomeScreen
import com.appfactory.cityapp.features.main.MainScreen
import com.appfactory.cityapp.ui.theme.CityAppTheme
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.auth

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        FirebaseApp.initializeApp(this)
        setContent {
            CityAppTheme {
                CityApp()
            }
        }
    }
}

@Composable
fun CityApp() {
    val navController = rememberNavController()
    val currentUser = Firebase.auth.currentUser

    NavHost(
        navController = navController,
        startDestination = if (currentUser != null) "main" else "login"
    ) {
        composable("login") { LoginScreen(navController) }
        composable("signup") { SignupScreen(navController) }
        composable("home") { HomeScreen(navController) }
        composable("phone") { PhoneLoginScreen(navController) }

        composable("mfa") { MfaScreen(navController) }

        composable ("main"){ MainScreen(navController) }
    }
}

@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    Text(
        text = "Hello $name!",
        modifier = modifier
    )
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    CityAppTheme {
        Greeting("Android")
    }
}