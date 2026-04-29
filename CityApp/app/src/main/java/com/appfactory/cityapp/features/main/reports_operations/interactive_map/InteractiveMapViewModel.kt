package com.appfactory.cityapp.features.main.reports_operations.interactive_map

import androidx.compose.runtime.*
import androidx.lifecycle.ViewModel
import com.appfactory.cityapp.models.Report
import com.appfactory.cityapp.models.getCategoryNameById
import com.appfactory.cityapp.repositories.LikeManager.loadReportsWithLikes
import com.google.android.gms.maps.model.BitmapDescriptorFactory

class InteractiveMapViewModel : ViewModel() {
    var isLoading by mutableStateOf(true)
    var selectedCategory by mutableStateOf("Toate")
    var selectedReport by mutableStateOf<Report?>(null)
    var mapLoaded by mutableStateOf(false)

    private val _reports = mutableStateListOf<Report>()

    val filteredReports: List<Report>
        get() = if (selectedCategory == "Toate") _reports
        else _reports.filter { getCategoryNameById(it.categoryId) == selectedCategory }

    fun loadReports() {
        loadReportsWithLikes { updatedList ->
            _reports.clear()
            _reports.addAll(updatedList)
            isLoading = false
        }
    }

    fun getMarkerHue(categoryId: String): Float = when (categoryId) {
        "1" -> BitmapDescriptorFactory.HUE_GREEN
        "2" -> BitmapDescriptorFactory.HUE_YELLOW
        "3" -> BitmapDescriptorFactory.HUE_BLUE
        "4" -> BitmapDescriptorFactory.HUE_RED
        "5" -> BitmapDescriptorFactory.HUE_MAGENTA
        "6" -> BitmapDescriptorFactory.HUE_CYAN
        else -> BitmapDescriptorFactory.HUE_AZURE
    }
}