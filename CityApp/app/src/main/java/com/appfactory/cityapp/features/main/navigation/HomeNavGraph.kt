package com.appfactory.cityapp.features.main.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavController
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.appfactory.cityapp.features.main.navigation.nested_navgraphs.addReportNestedNavGraph
import com.appfactory.cityapp.features.main.navigation.nested_navgraphs.listReportsNavGraph
import com.appfactory.cityapp.features.main.navigation.nested_navgraphs.profileNestedNavGraph
import com.appfactory.cityapp.features.main.profile.ProfileScreen
import com.appfactory.cityapp.features.main.reports_operations.add_report.AddReportScreen
import com.appfactory.cityapp.features.main.reports_operations.interactive_map.InteractiveMapScreen
import com.appfactory.cityapp.features.main.reports_operations.list_reports.ListReportsScreen

@Composable
fun HomeNavGraph(navController: NavHostController, loginNavcontroller: NavController) {
    NavHost(
        navController = navController,
        route = Graph.HOME,
        startDestination = BottomBarScreen.Profile.route
    ) {


        // 1 tab
        composable(BottomBarScreen.Profile.route) {
            ProfileScreen(navController, loginNavcontroller)
        }

        profileNestedNavGraph(navController)


        // 2 tab
        composable(BottomBarScreen.AddReport.route) {
            AddReportScreen(navController)
        }
        addReportNestedNavGraph(navController)

        // 3 tab
        composable(BottomBarScreen.ListReports.route) {
            ListReportsScreen(navController) }


       listReportsNavGraph(navController)

        // 4 tab

        composable(BottomBarScreen.InteractiveMap.route) {
            InteractiveMapScreen(navController)
        }
//        interactiveMapNavGraph(navController)

//
//        listReportsNavGraph(navController)
    }
}



