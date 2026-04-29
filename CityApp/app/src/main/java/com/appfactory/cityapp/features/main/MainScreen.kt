package com.appfactory.cityapp.features.main

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.appfactory.cityapp.features.main.navigation.BottomBar
import com.appfactory.cityapp.features.main.navigation.HomeNavGraph

@Composable
fun MainScreen(loginNavcontroller: NavController) {
    val navController = rememberNavController()

    Scaffold(
        bottomBar = { BottomBar(navController) }
    ) { innerPadding ->
        Box(Modifier.padding(innerPadding)) {
            HomeNavGraph(navController = navController, loginNavcontroller)
        }
    }
}
