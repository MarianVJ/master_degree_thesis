package com.appfactory.cityapp.repositories

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.appfactory.cityapp.models.ImageData
import com.google.firebase.Firebase
import com.google.firebase.storage.storage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import java.util.UUID

class ImageViewModel : ViewModel() {

    private val firebaseStorage = Firebase.storage.reference
    private val cache = mutableMapOf<String, MutableStateFlow<String?>>()

    // fileName - primary key


    suspend fun uploadImage(uri: Uri): ImageData? {
        return try {
            val fileName = UUID.randomUUID().toString()
            val fileLocation = firebaseStorage.child(fileName)
            fileLocation.putFile(uri).await()
            val fileURL = fileLocation.downloadUrl.await().toString()
            ImageData(fileName, fileURL)
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    fun getImageUrlFlow(imageId: String): StateFlow<String?> {
        // Return cached StateFlow if exists
        cache[imageId]?.let { return it }

        // Otherwise, create a new StateFlow and cache it
        val stateFlow = MutableStateFlow<String?>(null)
        cache[imageId] = stateFlow

        // Load image URL from Firebase
        viewModelScope.launch {
            try {
                val url = firebaseStorage.child(imageId).downloadUrl.await().toString()
                stateFlow.value = url  // ✅ set value, DO NOT return url
            } catch (_: Exception) { }
        }

        return stateFlow // ✅ return the StateFlow itself
    }

//    fun getImageUrlFlow(imageId: String): StateFlow<String?> {
//        val urlState = MutableStateFlow<String?>(null)
//
//        viewModelScope.launch {
//            try {
//                val url = firebaseStorage.child(imageId).downloadUrl.await().toString()
//                urlState.value = url
//            } catch (_: Exception) { }
//        }
//
//        return urlState
//    }

}