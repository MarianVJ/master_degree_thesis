import android.content.Context
import android.location.Location
import android.widget.Toast
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.appfactory.cityapp.models.Report
import com.appfactory.cityapp.models.User
import com.appfactory.cityapp.repositories.ImageViewModel
import com.appfactory.cityapp.repositories.LikeManager
import com.appfactory.cityapp.repositories.UserFirebaseRepository
import com.google.android.gms.maps.model.LatLng
import com.google.firebase.auth.auth
import com.google.firebase.Firebase

class ListReportsScreenSecondViewModel(
    private val report: Report,
    private val imageViewModel: ImageViewModel
) : ViewModel() {

    val imageUrl = imageViewModel.getImageUrlFlow(report.imageId)

    var user by mutableStateOf<User?>(null)
        private set

    private val currentUserId: String = Firebase.auth.currentUser?.uid ?: ""

    var isLiked by mutableStateOf(false)
        private set

    var likeCount by mutableStateOf(report.likes.toInt())
        private set

    /** Call this when the screen opens */
    fun init() {
        // Load if the user liked
        LikeManager.isLiked(report.reportId, currentUserId) { liked ->
            isLiked = liked
        }

        // Load report creator user
        UserFirebaseRepository.getUserById(report.userCreatorId) { fetchedUser ->
            user = fetchedUser
        }
    }

    fun onLikeClicked(
        context: Context,
        userLocation: LatLng?
    ) {
        val userLat = userLocation?.latitude ?: return
        val userLng = userLocation.longitude

        val results = FloatArray(1)
        Location.distanceBetween(
            userLat,
            userLng,
            report.latitude,
            report.longitude,
            results
        )

        val distance = results[0]

        if (distance > 50) {
            Toast.makeText(
                context,
                "Te afli prea departe de locația raportului",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        if (!isLiked) {
            LikeManager.likeReport(report.reportId, currentUserId)
            isLiked = true
            likeCount++
        } else {
            LikeManager.unlikeReport(report.reportId, currentUserId)
            isLiked = false
            likeCount--
        }
    }
}

class ListReportsScreenSecondViewModelFactory(
    private val report: Report,
    private val imageViewModel: ImageViewModel
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ListReportsScreenSecondViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return ListReportsScreenSecondViewModel(report, imageViewModel) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
