package com.appfactory.cityapp.features.main.navigation

object Graph {
    const val ROOT = "root_graph"
    const val HOME = "home_graph"




    //i've added my own code from HERE
    const val PROFILE_NESTED = "profile_nested_graph"

    const val ADD_REPORT_NESTED = "add_report_nested_graph"
    const val LIST_REPORTS = "list_reports_nested_graph"
    const val INTERACTIVE_MAP = "interactive_map_nested_graph"
}


//--------------------------------------------------------


// AND FROM HERE
sealed class ProfileNestedScreenRoutes(val route: String) {
    object EditProfile : ProfileNestedScreenRoutes(
        "editProfile/{id}/{firstName}/{lastName}/{phone}"
    )

    // Helper function for building the route with actual values
    fun withArgs(
        id: String,
        firstName: String,
        lastName: String,
        phone: String,
    ): String {
        return "editProfile/$id/$firstName/$lastName/$phone"
    }
}



// Sealed classes
sealed class AddReportScreenNestedRoutes(val route: String) {
    object ReportAddedSuccesfully : AddReportScreenNestedRoutes("reportAddedSuccessfully")
}


sealed class ListReportsScreenNestedRoutes(val route: String) {

    // TODO_COMPLETE daca e nevoie

    object ListReportScreenSecond : ListReportsScreenNestedRoutes("listReportScreenSecond")

}


sealed class InteractiveMapScreenNestedRoutes(val route: String) {

    // TODO_COMPLETE daca e nevoie

    object InteractiveMapScreenSecond : InteractiveMapScreenNestedRoutes("interactiveMapScreenSecond")

}