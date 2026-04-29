//package com.appfactory.cityapp.features.main.reports_operations.list_reports
//
//import androidx.compose.foundation.background
//import androidx.compose.foundation.clickable
//import androidx.compose.foundation.layout.Box
//import androidx.compose.foundation.layout.Column
//import androidx.compose.foundation.layout.Row
//import androidx.compose.foundation.layout.Spacer
//import androidx.compose.foundation.layout.fillMaxSize
//import androidx.compose.foundation.layout.padding
//import androidx.compose.foundation.layout.width
//import androidx.compose.foundation.lazy.LazyColumn
//import androidx.compose.foundation.lazy.items
//import androidx.compose.foundation.shape.RoundedCornerShape
//import androidx.compose.material3.Card
//import androidx.compose.material3.CardDefaults
//import androidx.compose.material3.CircularProgressIndicator
//import androidx.compose.material3.DropdownMenu
//import androidx.compose.material3.DropdownMenuItem
//import androidx.compose.material3.ExperimentalMaterial3Api
//import androidx.compose.material3.MaterialTheme
//import androidx.compose.material3.Scaffold
//import androidx.compose.material3.Text
//import androidx.compose.material3.TopAppBar
//import androidx.compose.material3.TopAppBarDefaults
//import androidx.compose.runtime.Composable
//import androidx.compose.runtime.LaunchedEffect
//import androidx.compose.runtime.getValue
//import androidx.compose.runtime.mutableStateListOf
//import androidx.compose.runtime.mutableStateOf
//import androidx.compose.runtime.remember
//import androidx.compose.runtime.setValue
//import androidx.compose.ui.Modifier
//import androidx.compose.ui.graphics.Color
//import androidx.compose.ui.text.style.TextOverflow
//import androidx.compose.ui.unit.Dp
//import androidx.compose.ui.unit.dp
//import androidx.navigation.NavHostController
//import com.appfactory.cityapp.features.main.navigation.AddReportScreenNestedRoutes
//import com.appfactory.cityapp.features.main.navigation.ListReportsScreenNestedRoutes
//import com.appfactory.cityapp.models.Report
//import com.appfactory.cityapp.models.ReportCategory
//import com.appfactory.cityapp.models.getCategoryNameById
//import com.appfactory.cityapp.repositories.LikeManager.loadReportsWithLikes
//import com.appfactory.cityapp.repositories.ReportFirebaseRepository
//
//@OptIn(ExperimentalMaterial3Api::class)
//@Composable
//fun ListReportsScreen(navController: NavHostController) {
//
//    val isLoading = remember { mutableStateOf(true) }
//    val reportsList = remember { mutableStateListOf<Report>() }
//    val filteredReports = remember { mutableStateListOf<Report>() }
//
//    // Sorting & Filtering state
//    val selectedSort = remember { mutableStateOf("Date Desc") }
//    val selectedCategory = remember { mutableStateOf<String?>(null) }
//
//
//
//    fun applySortAndFilter() {
//        var tempList = reportsList.toList()
//        selectedCategory.value?.let { category ->
//            tempList = tempList.filter { it.categoryId == category }
//        }
//        tempList = when (selectedSort.value) {
//            "Likes Asc" -> tempList.sortedBy { it.likes }
//            "Likes Desc" -> tempList.sortedByDescending { it.likes }
//            "Date Asc" -> tempList.sortedBy { it.timestamp }
//            "Date Desc" -> tempList.sortedByDescending { it.timestamp }
//            else -> tempList
//        }
//        filteredReports.clear()
//        filteredReports.addAll(tempList)
//    }
//
//    LaunchedEffect(
//        reportsList.size,
//        selectedSort.value,
//        selectedCategory.value
//    ) {
//        applySortAndFilter()
//    }
//
//    LaunchedEffect(Unit) {
//        loadReportsWithLikes { updatedList ->
//            reportsList.clear()
//            reportsList.addAll(updatedList)
//            isLoading.value = false
//        }
//    }
//
//    Column(modifier = Modifier.fillMaxSize().background(Color.White).padding(8.dp)) {
//
//        // Sorting & Filtering Row
//        Row {
//
//            Column {  // <-- add this
//                Text(
//                    text = "Sortează",
//                    style = MaterialTheme.typography.labelSmall,
//                    color = Color.Gray,
//                    modifier = Modifier.padding(bottom = 4.dp)
//                )
//
//                DropdownSelectorModern(
//                    label = "Sortare",
//                    options = listOf(
//                        "Like-uri crescător",   // Likes Asc
//                        "Like-uri descrescător", // Likes Desc
//                        "Data crescător",       // Date Asc
//                        "Data descrescător"     // Date Desc
//                    ),
//                    selectedOption = selectedSort.value,
//                    onOptionSelected = {
//                        selectedSort.value = it
//
//                    }
//                )
//            }
//
//
//            Spacer(modifier = Modifier.width(16.dp))
//            Column {  // <-- add this
//                Text(
//                    text = "Filtrează",
//                    style = MaterialTheme.typography.labelSmall,
//                    color = Color.Gray,
//                    modifier = Modifier.padding(bottom = 4.dp)
//                )
//
//                DropdownSelectorModern(
//                    label = "Filtrează",
//                    options = ReportCategory.values().map { it.displayName } + "Toate",
//                    selectedOption = selectedCategory.value?.let { getCategoryNameById(it) } ?: "All",
//                    onOptionSelected = { selected ->
//                        selectedCategory.value = if (selected == "Toate") null else ReportCategory.values().first { it.displayName == selected }.id
//
//                    }
//                )
//            }
//
//        }
//
//        // Reports List
//        if (isLoading.value) {
//            CircularProgressIndicator(modifier = Modifier.padding(16.dp))
//        } else {
//            LazyColumn(modifier = Modifier.fillMaxSize()) {
//                items(filteredReports) { report ->
//                    ReportCard(report) {
//                        navController.currentBackStackEntry?.savedStateHandle?.set("report", report)
//                        navController.navigate(ListReportsScreenNestedRoutes.ListReportScreenSecond.route)
//                    }
//                }
//            }
//        }
//    }
//}
//
//@OptIn(ExperimentalMaterial3Api::class)
//@Composable
//fun DropdownSelectorModern(
//    label: String,
//    options: List<String>,
//    selectedOption: String,
//    onOptionSelected: (String) -> Unit,
//    width: Dp = 140.dp // fixed width
//) {
//    var expanded by remember { mutableStateOf(false) }
//
//    Box {
//        Text(
//            text = "$label: $selectedOption",
//            maxLines = 1,
//            overflow = TextOverflow.Ellipsis,
//            modifier = Modifier
//                .width(width)
//                .clickable { expanded = true }
//                .background(Color(0xFFE0E0E0), RoundedCornerShape(8.dp))
//                .padding(horizontal = 12.dp, vertical = 8.dp)
//        )
//
//        DropdownMenu(
//            expanded = expanded,
//            onDismissRequest = { expanded = false },
//            modifier = Modifier.width(width) // keep dropdown same width
//        ) {
//            options.forEach { option ->
//                DropdownMenuItem(
//                    text = { Text(option, maxLines = 1, overflow = TextOverflow.Ellipsis) },
//                    onClick = {
//                        onOptionSelected(option)
//                        expanded = false
//                    }
//                )
//            }
//        }
//    }
//}
