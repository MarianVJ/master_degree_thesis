package com.appfactory.cityapp.features.main.reports_operations.list_reports

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.appfactory.cityapp.models.Report
import com.appfactory.cityapp.models.ReportCategory
import com.appfactory.cityapp.models.getCategoryNameById
import com.appfactory.cityapp.repositories.LikeManager.loadReportsWithLikes

class ListReportsViewModel : ViewModel() {

    var isLoading by mutableStateOf(true)
        private set

    private val reports = mutableStateListOf<Report>()

    var filteredReports by mutableStateOf<List<Report>>(emptyList())
        private set

    private var selectedSort by mutableStateOf("Date Desc")
    private var selectedCategoryId by mutableStateOf<String?>(null)

    val sortOptions = listOf(
        "Like-uri crescător",
        "Like-uri descrescător",
        "Data crescător",
        "Data descrescător"
    )

    val categoryOptions =
        ReportCategory.values().map { it.displayName } + "Toate"

    val selectedSortLabel: String
        get() = when (selectedSort) {
            "Likes Asc" -> "Like-uri crescător"
            "Likes Desc" -> "Like-uri descrescător"
            "Date Asc" -> "Data crescător"
            else -> "Data descrescător"
        }

    val selectedCategoryLabel: String
        get() = selectedCategoryId?.let { getCategoryNameById(it) } ?: "Toate"

    fun loadReports() {
        loadReportsWithLikes { updatedList ->
            reports.clear()
            reports.addAll(updatedList)
            applySortAndFilter()
            isLoading = false
        }
    }

    fun updateSort(label: String) {
        selectedSort = when (label) {
            "Like-uri crescător" -> "Likes Asc"
            "Like-uri descrescător" -> "Likes Desc"
            "Data crescător" -> "Date Asc"
            else -> "Date Desc"
        }
        applySortAndFilter()
    }

    fun updateCategory(label: String) {
        selectedCategoryId =
            if (label == "Toate") null
            else ReportCategory.values().first { it.displayName == label }.id

        applySortAndFilter()
    }

    private fun applySortAndFilter() {
        var temp = reports.toList()

        selectedCategoryId?.let { id ->
            temp = temp.filter { it.categoryId == id }
        }

        temp = when (selectedSort) {
            "Likes Asc" -> temp.sortedBy { it.likes }
            "Likes Desc" -> temp.sortedByDescending { it.likes }
            "Date Asc" -> temp.sortedBy { it.timestamp }
            else -> temp.sortedByDescending { it.timestamp }
        }

        filteredReports = temp
    }
}
