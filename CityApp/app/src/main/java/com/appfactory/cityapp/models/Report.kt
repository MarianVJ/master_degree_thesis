package com.appfactory.cityapp.models

import android.os.Parcelable
import kotlinx.android.parcel.Parcelize

// reportId
//       - is the primary key from Report table


@Parcelize
data class Report(

    val reportId: String = "",
    val imageId: String = "",
    val categoryId: String = "",
    val userCreatorId: String = "",
    val description: String = "",
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val address: String ="",
    val timestamp: Long= 0L,
    var likes: Long=0L
) : Parcelable


