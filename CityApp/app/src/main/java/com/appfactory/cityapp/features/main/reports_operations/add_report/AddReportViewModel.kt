package com.appfactory.cityapp.features.main.reports_operations.add_report

import android.content.Context
import android.location.Geocoder
import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.appfactory.cityapp.features.main.reports_operations.add_report.maps_utils.distanceInMeters
import com.appfactory.cityapp.models.Report
import com.appfactory.cityapp.models.ReportCategory
import com.appfactory.cityapp.repositories.ImageViewModel
import com.appfactory.cityapp.repositories.ReportFirebaseRepository
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import androidx.lifecycle.viewModelScope
import java.util.Locale
import androidx.lifecycle.ViewModelProvider

class AddReportViewModel(
    private val imageViewModel: ImageViewModel = ImageViewModel()
) : ViewModel() {

    private val currentUser = Firebase.auth.currentUser!!

    var imageUri by mutableStateOf<Uri?>(null)
        private set

    var description by mutableStateOf("")
        private set

    var selectedCategory by mutableStateOf<ReportCategory?>(null)
        private set

    var location by mutableStateOf<Pair<Double, Double>?>(null)
        private set

    var currentLocation by mutableStateOf<Pair<Double, Double>?>(null)
        private set

    var locationStatus by mutableStateOf<String?>(null)
        private set

    var isInRange by mutableStateOf<Boolean?>(null)
        private set

    var isLoading by mutableStateOf(false)
        private set

    fun updateImageUri(uri: Uri) {
        imageUri = uri
    }

    fun updateDescription(text: String) {
        description = text
    }

    fun setCategory(category: ReportCategory) {
        selectedCategory = category
    }

    fun setCurrentLocation(lat: Double, lng: Double) {
        currentLocation = lat to lng
    }

    fun setPickedLocation(lat: Double, lng: Double) {
        location = lat to lng
        currentLocation?.let { phoneLoc ->
            val d = distanceInMeters(phoneLoc.first, phoneLoc.second, lat, lng)
            if (d <= 50f) {
                locationStatus = "✅ În raza de 50 m"
                isInRange = true
            } else {
                locationStatus = "❌ În afara razei de 50 m"
                isInRange = false
            }
        }
    }

    private fun canSubmit(): Boolean =
        imageUri != null &&
                description.isNotBlank() &&
                selectedCategory != null &&
                location != null &&
                isInRange == true

    private fun hasAllFields(): Boolean =
        imageUri != null &&
                description.isNotBlank() &&
                selectedCategory != null &&
                location != null
    fun submitReport(
        context: Context,
        onSuccess: (Report) -> Unit,
        onError: (String) -> Unit
    ) {
        when {
            !hasAllFields() -> {
                onError("Vă rugăm să completați toate câmpurile")
                return
            }

            isInRange != true -> {
                onError("Trebuie să fiți în raza locației selectate")
                return
            }
        }

        isLoading = true

        viewModelScope.launch(Dispatchers.Main) {
            val imageData = imageViewModel.uploadImage(imageUri!!)
                ?: run {
                    isLoading = false
                    onError("Încărcarea imaginii a eșuat")
                    return@launch
                }

            val addressText = try {
                Geocoder(context, Locale.getDefault())
                    .getFromLocation(location!!.first, location!!.second, 1)
                    ?.firstOrNull()
                    ?.getAddressLine(0) ?: "Adresă necunoscută"
            } catch (e: Exception) {
                "Eroare la obținerea adresei"
            }

            val createdReport = Report(
                "",
                imageData.imageName,
                selectedCategory!!.id,
                currentUser!!.uid,
                description,
                location!!.first,
                location!!.second,
                addressText,
                System.currentTimeMillis()
            )


            ReportFirebaseRepository.addReport(createdReport) {
                isLoading = false
                onSuccess(createdReport)
            }
        }
    }
}





class AddReportViewModelFactory(
    private val imageViewModel: ImageViewModel
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(AddReportViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return AddReportViewModel(imageViewModel) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}