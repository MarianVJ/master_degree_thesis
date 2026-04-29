package com.appfactory.cityapp.features.main.reports_operations.list_reports

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.appfactory.cityapp.models.Report
import com.appfactory.cityapp.models.getCategoryNameById
import com.appfactory.cityapp.repositories.ImageViewModel

@Composable
fun ReportCard(
    report: Report,
    onClick: () -> Unit
) {
    val imageViewModel: ImageViewModel = viewModel()
    // 🔥 Load the Firebase URL asynchronously
    // Call your flow function once
    val imageUrlFlow = remember(report.imageId) {
        imageViewModel.getImageUrlFlow(report.imageId)
    }
    val imageUrl by imageUrlFlow.collectAsState()

    Card(
        modifier = Modifier
            .padding(horizontal = 12.dp, vertical = 8.dp)
            .fillMaxWidth()
            .clickable { onClick() },
        elevation = CardDefaults.cardElevation(4.dp),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {

        Row(modifier = Modifier.padding(12.dp)) {

            // IMAGE (thumbnail)
            AsyncImage(
                model = imageUrl,   // 🔥 now using real Firebase URL
                contentDescription = null,
                modifier = Modifier
                    .size(80.dp)
                    .clip(RoundedCornerShape(10.dp)),
                contentScale = ContentScale.Crop
            )

            Spacer(Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {

                // CATEGORY
                Text(
                    text = getCategoryNameById(report.categoryId),
                    style = MaterialTheme.typography.titleMedium
                )

                // DESCRIPTION
                Text(
                    text = report.description,
                    maxLines = 2,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.Gray
                )

                // ADDRESS
                Text(
                    text = "📍 ${report.address}",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.Gray
                )

                Spacer(Modifier.height(6.dp))

                // LIKES + TIME
                Row {
                    Text("❤️ ${report.likes}")
                    Spacer(Modifier.width(12.dp))
                    Text(timeAgo(report.timestamp), color = Color.Gray)
                }
            }
        }
    }
}


fun timeAgo(timestamp: Long): String {
    val now = System.currentTimeMillis()
    val diff = now - timestamp

    val minutes = diff / 60000
    val hours = minutes / 60
    val days = hours / 24

    return when {
        minutes < 1 -> "Acum"
        minutes < 60 -> "$minutes min"
        hours < 24 -> "$hours h"
        else -> "$days zile"
    }
}