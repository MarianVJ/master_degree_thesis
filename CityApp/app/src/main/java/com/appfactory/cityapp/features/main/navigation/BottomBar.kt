package com.appfactory.cityapp.features.main.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Place
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState


// Auxiliary function in order to color the navbar accordingly, even im in deeper UI page
fun getBottomBarRoute(route: String?): String? {
    return when (route) {
        BottomBarScreen.Profile.route -> BottomBarScreen.Profile.route
        "editProfile/{id}/{firstName}/{lastName}/{phone}" -> BottomBarScreen.Profile.route

        // All nested AddReport routes map to AddReport tab
        BottomBarScreen.AddReport.route,
        AddReportScreenNestedRoutes.ReportAddedSuccesfully.route
            -> BottomBarScreen.AddReport.route
        // All other, routes nested needs to be added here

        //++ Inner pages
        ListReportsScreenNestedRoutes.ListReportScreenSecond.route,
        BottomBarScreen.ListReports.route
            -> BottomBarScreen.ListReports.route

        /// To UPDATE when inner routes were added
        BottomBarScreen.InteractiveMap.route -> BottomBarScreen.InteractiveMap.route

        else -> null
    }
}

@Composable
fun BottomBar(navController: NavHostController) {
    val items = listOf(
        BottomBarScreen.InteractiveMap,
        BottomBarScreen.ListReports,
        BottomBarScreen.AddReport,
        BottomBarScreen.Profile
    )

    NavigationBar {
        val navBackStackEntry by navController.currentBackStackEntryAsState()
        val currentRoute = navBackStackEntry?.destination?.route


//        val currentDestination = navController.currentDestination?.route
        items.forEach { screen ->
            NavigationBarItem(
                selected = getBottomBarRoute(currentRoute) == screen.route,
                onClick = {
                    navController.navigate(screen.route) {
                        popUpTo(Graph.HOME) { inclusive = false }
                        launchSingleTop = true
                    }
                },
                icon = { Icon(screen.icon, contentDescription = screen.title) },
                label = { Text(screen.title) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = Color.Blue,       // Icon color when selected
                    selectedTextColor = Color.Blue,       // Label color when selected
                    unselectedIconColor = Color.Gray,     // Icon color when not selected
                    unselectedTextColor = Color.Gray      // Label color when not selected
                )
            )
        }
    }
}


sealed class BottomBarScreen(
    val route: String,
    val title: String,
    val icon: ImageVector
) {
    object AddReport :
        BottomBarScreen("addReport", "Adaugă", Icons.Default.Add)

    object ListReports :
        BottomBarScreen("listReports", "Rapoarte", Icons.Default.List)

    object InteractiveMap :
        BottomBarScreen("interactiveMap", "Hartă", Icons.Filled.Place)

    object Profile : BottomBarScreen("profile", "Profil", Icons.Default.Person)

}


