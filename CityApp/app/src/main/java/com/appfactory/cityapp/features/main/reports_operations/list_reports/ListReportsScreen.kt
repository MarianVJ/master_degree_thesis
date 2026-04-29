package com.appfactory.cityapp.features.main.reports_operations.list_reports

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.appfactory.cityapp.features.main.navigation.ListReportsScreenNestedRoutes
import com.appfactory.cityapp.models.Report

@Composable
fun ListReportsScreen(navController: NavHostController) {

    val viewModel: ListReportsViewModel = viewModel()

    LaunchedEffect(Unit) {
        viewModel.loadReports()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .padding(8.dp)
    ) {

        // Sorting & Filtering Row
        Row {

            Column {
                Text(
                    text = "Sortează",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.Gray,
                    modifier = Modifier.padding(bottom = 4.dp)
                )

                DropdownSelectorModern(
                    label = "Sortare",
                    options = viewModel.sortOptions,
                    selectedOption = viewModel.selectedSortLabel,
                    onOptionSelected = viewModel::updateSort
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column {
                Text(
                    text = "Filtrează",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.Gray,
                    modifier = Modifier.padding(bottom = 4.dp)
                )

                DropdownSelectorModern(
                    label = "Filtrează",
                    options = viewModel.categoryOptions,
                    selectedOption = viewModel.selectedCategoryLabel,
                    onOptionSelected = viewModel::updateCategory
                )
            }
        }

        // Reports List
        if (viewModel.isLoading) {
            CircularProgressIndicator(modifier = Modifier.padding(16.dp))
        } else {
            LazyColumn(modifier = Modifier.fillMaxSize()) {
                items(viewModel.filteredReports) { report ->
                    ReportCard(report) {
                        navController.currentBackStackEntry
                            ?.savedStateHandle
                            ?.set("report", report)

                        navController.navigate(
                            ListReportsScreenNestedRoutes.ListReportScreenSecond.route
                        )
                    }
                }
            }
        }
    }
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DropdownSelectorModern(
    label: String,
    options: List<String>,
    selectedOption: String,
    onOptionSelected: (String) -> Unit,
    width: Dp = 140.dp // fixed width
) {
    var expanded by remember { mutableStateOf(false) }

    Box {
        Text(
            text = "$label: $selectedOption",
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier
                .width(width)
                .clickable { expanded = true }
                .background(Color(0xFFE0E0E0), RoundedCornerShape(8.dp))
                .padding(horizontal = 12.dp, vertical = 8.dp)
        )

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier.width(width) // keep dropdown same width
        ) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = { Text(option, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                    onClick = {
                        onOptionSelected(option)
                        expanded = false
                    }
                )
            }
        }
    }
}
