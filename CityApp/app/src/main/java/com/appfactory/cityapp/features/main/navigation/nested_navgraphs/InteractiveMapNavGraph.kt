package com.appfactory.cityapp.features.main.navigation.nested_navgraphs

import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import androidx.navigation.compose.navigation
import com.appfactory.cityapp.features.main.navigation.Graph
import com.appfactory.cityapp.features.main.navigation.InteractiveMapScreenNestedRoutes
import com.appfactory.cityapp.features.main.reports_operations.interactive_map.InteractiveMapScreenSecond


fun NavGraphBuilder.interactiveMapNavGraph(navController: NavHostController) {
    navigation(
        route = Graph.INTERACTIVE_MAP,
        startDestination = InteractiveMapScreenNestedRoutes.InteractiveMapScreenSecond.route
    ) {
        composable(InteractiveMapScreenNestedRoutes.InteractiveMapScreenSecond.route) {
            InteractiveMapScreenSecond(navController)
        }
    }
}