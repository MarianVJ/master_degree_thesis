package com.appfactory.cityapp.models


// imageName  - is the primary key
//            - also used as foreign key in Report table


// imageURL - is the public download link
data class ImageData(
    val imageName: String,
    val imageURL: String
)
