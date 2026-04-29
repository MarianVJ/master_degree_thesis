package com.appfactory.cityapp.repositories

import com.appfactory.cityapp.models.Report
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

object ReportFirebaseRepository {
    private val db =
        FirebaseDatabase.getInstance("https://cityapp-7da02-default-rtdb.firebaseio.com/")
            .getReference("reports")

    //Module standard (pasii) de create a unei noi intrari in
    //Firebase
//    fun addReport(report: Report) {
//        val reportId = db.push().key!!
//        db.child(reportId).setValue(report.copy(reportId = reportId))
//    }


    fun addReport(report: Report, onDone: (Boolean) -> Unit) {
        val reportId = db.push().key!!
        LikeManager.createReportLikeList(reportId) { ok ->
            if (ok) {
                db.child(reportId)
                    .setValue(report.copy(reportId = reportId))
                    .addOnCompleteListener { task ->
                        onDone(task.isSuccessful)
                    }
            }
        }
    }

    fun getReports(onDataChange: (List<Report>) -> Unit) {
        db.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val reportList = mutableListOf<Report>()
                snapshot.children.forEach {
                    val report = it.getValue(Report::class.java)
                        ?.let { report -> reportList.add(report) }
                }
                onDataChange(reportList)
            }

            override fun onCancelled(error: DatabaseError) {
            }

        })
    }
}