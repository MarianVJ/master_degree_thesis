package com.appfactory.cityapp.repositories

import com.appfactory.cityapp.models.Report
import com.google.firebase.firestore.FirebaseFirestore

object LikeManager {

    private val db = FirebaseFirestore.getInstance()


    // Create a Report Like List
    fun createReportLikeList(reportId: String, onDone: (Boolean) -> Unit) {
        val likeRef = db.collection("Reports")
            .document(reportId)
            .collection("Likes")

        likeRef.document("init").set(hashMapOf<String, Any>())
            .addOnCompleteListener { task ->
                onDone(task.isSuccessful)
            }
    }

    // Add a like
    fun likeReport(reportId: String, userId: String) {
        val likeRef = db.collection("Reports")
            .document(reportId)
            .collection("Likes")
            .document(userId)


        likeRef.set(mapOf("liked" to true))// empty document to represent a like
    }

    // Remove a like
    fun unlikeReport(reportId: String, userId: String) {
        val likeRef = db.collection("Reports")
            .document(reportId)
            .collection("Likes")
            .document(userId)

        likeRef.delete()
    }

    // Check if user liked
    fun isLiked(reportId: String, userId: String, callback: (Boolean) -> Unit) {
        val likeRef = db.collection("Reports")
            .document(reportId)
            .collection("Likes")
            .document(userId)

        likeRef.get().addOnSuccessListener { doc ->
            callback(doc.exists())
        }
    }

    // Get total likes
    fun getLikeCount(reportId: String, callback: (Int) -> Unit) {
        db.collection("Reports")
            .document(reportId)
            .collection("Likes")
            .get()
            .addOnSuccessListener { snapshot ->
                // Filter out the "init" placeholder document
                val count = snapshot.documents.count { it.id != "init" }
                callback(count)
            }
    }


    // Function to load the likes for all Reports [PAGE List Reports]
    fun loadReportsWithLikes(onLoaded: (List<Report>) -> Unit) {
        ReportFirebaseRepository.getReports { reports ->

            val updatedReports = mutableListOf<Report>()
            var processed = 0

            reports.forEach { report ->

                LikeManager.getLikeCount(report.reportId) { count ->
                    val updated = report.copy(likes = count.toLong())
                    updatedReports.add(updated)

                    processed++

                    if (processed == reports.size) {
                        onLoaded(updatedReports)
                    }
                }
            }
        }
    }
}