package com.appfactory.cityapp.features.main.navigation.nested_navgraphs

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import androidx.navigation.compose.navigation
import com.appfactory.cityapp.features.main.navigation.AddReportScreenNestedRoutes
import com.appfactory.cityapp.features.main.navigation.Graph
import com.appfactory.cityapp.features.main.reports_operations.add_report.ReportCreationSuccessScreen


@RequiresApi(Build.VERSION_CODES.O)
fun NavGraphBuilder.addReportNestedNavGraph(navController: NavHostController) {
    navigation(
        route = Graph.ADD_REPORT_NESTED,
        startDestination = AddReportScreenNestedRoutes.ReportAddedSuccesfully.route
    ) {
        composable(AddReportScreenNestedRoutes.ReportAddedSuccesfully.route) {
            ReportCreationSuccessScreen(navController)
        }
    }
}


