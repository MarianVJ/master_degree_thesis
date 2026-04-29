package com.appfactory.cityapp.features.main.navigation.nested_navgraphs

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import androidx.navigation.compose.navigation
import com.appfactory.cityapp.features.main.navigation.Graph
import com.appfactory.cityapp.features.main.navigation.ListReportsScreenNestedRoutes
import com.appfactory.cityapp.features.main.reports_operations.list_reports.ListReportsScreenSecond

//fun NavGraphBuilder.listReportsNavGraph(navController: NavHostController) {
//    navigation(
//        route = Graph.LIST_REPORTS,
//        startDestination = "list_reports_main"
//    ) {
//        // THE MAIN PAGE, that coincides
//        composable("list_reports_main") {
//            ListReportsScreen(navController)
//        }
//
//    }
//}


// THIS COULD BE DELETED
@RequiresApi(Build.VERSION_CODES.O)
fun NavGraphBuilder.listReportsNavGraph(navController: NavHostController) {
    navigation(
        route = Graph.LIST_REPORTS,
        startDestination = ListReportsScreenNestedRoutes.ListReportScreenSecond.route
    ) {
        composable(ListReportsScreenNestedRoutes.ListReportScreenSecond.route) {
            ListReportsScreenSecond(navController)
        }
    }
}
