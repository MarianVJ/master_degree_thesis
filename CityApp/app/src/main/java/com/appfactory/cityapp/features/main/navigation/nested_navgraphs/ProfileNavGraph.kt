package com.appfactory.cityapp.features.main.navigation.nested_navgraphs

import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.compose.navigation
import androidx.navigation.navArgument
import com.appfactory.cityapp.features.main.navigation.Graph
import com.appfactory.cityapp.features.main.navigation.ProfileNestedScreenRoutes
import com.appfactory.cityapp.features.main.profile.EditProfileScreen
import com.appfactory.cityapp.models.User


fun NavGraphBuilder.profileNestedNavGraph(navController: NavHostController) {
    navigation(
        route = Graph.PROFILE_NESTED,
        startDestination = ProfileNestedScreenRoutes.EditProfile.route
    ) {
        composable(
            route = ProfileNestedScreenRoutes.EditProfile.route,
            arguments = listOf(
                navArgument("id") { type = NavType.StringType },
                navArgument("firstName") { type = NavType.StringType },
                navArgument("lastName") { type = NavType.StringType },
                navArgument("phone") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val args = backStackEntry.arguments!!

            val user = User(
                id = args.getString("id") ?: "",
                firstName = args.getString("firstName") ?: "",
                lastName = args.getString("lastName") ?: "",
                phone = args.getString("phone") ?: "",
            )

            EditProfileScreen(navController, user)
        }
    }
}


