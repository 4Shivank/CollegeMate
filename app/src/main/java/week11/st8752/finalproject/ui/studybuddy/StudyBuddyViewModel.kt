package week11.st8752.finalproject.ui.studybuddy
//Shivank Panchhi: 991676387
// Akshaj Rana: 991676952
import android.annotation.SuppressLint
import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.android.gms.location.LocationServices
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import week11.st8752.finalproject.data.model.LocationData
import week11.st8752.finalproject.data.model.StudyRequest
import week11.st8752.finalproject.data.model.UserProfile
import week11.st8752.finalproject.data.repository.LocationRepository
import week11.st8752.finalproject.data.repository.StudyRequestRepository

class StudyBuddyViewModel : ViewModel() {

    private val firestore = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    private val locationRepo = LocationRepository(firestore, auth)
    private val requestRepo = StudyRequestRepository(firestore, auth)

    private val _otherUsers = MutableStateFlow<List<UserProfile>>(emptyList())
    val otherUsers: StateFlow<List<UserProfile>> = _otherUsers

    private val _incomingRequests = MutableStateFlow<List<StudyRequest>>(emptyList())
    val incomingRequests: StateFlow<List<StudyRequest>> = _incomingRequests

    private val _outgoingRequests = MutableStateFlow<List<StudyRequest>>(emptyList())
    val outgoingRequests: StateFlow<List<StudyRequest>> = _outgoingRequests

    init {
        observeOtherUsers()
        observeRequests()
    }

    private fun observeOtherUsers() {
        viewModelScope.launch {
            locationRepo.ensureMyUserDocExists()
            locationRepo.observeOtherUsers().collectLatest { list ->
                _otherUsers.value = list
            }
        }
    }

    private fun observeRequests() {
        viewModelScope.launch {
            requestRepo.observeIncomingRequests().collectLatest { list ->
                _incomingRequests.value = list
            }
        }
        viewModelScope.launch {
            requestRepo.observeOutgoingRequests().collectLatest { list ->
                _outgoingRequests.value = list
            }
        }
    }

    @SuppressLint("MissingPermission")
    fun updateMyLastLocationOnce(context: Context) {
        val fusedClient = LocationServices.getFusedLocationProviderClient(context)
        fusedClient.lastLocation
            .addOnSuccessListener { loc ->
                if (loc != null) {
                    viewModelScope.launch {
                        locationRepo.updateMyLocation(
                            LocationData(
                                latitude = loc.latitude,
                                longitude = loc.longitude,
                                lastUpdated = System.currentTimeMillis()
                            )
                        )
                    }
                }
            }
    }

    fun sendStudyRequest(toUserId: String, message: String) {
        viewModelScope.launch {
            requestRepo.sendRequest(toUserId, message)
        }
    }

    fun acceptStudyRequest(requestId: String) {
        viewModelScope.launch {
            requestRepo.acceptRequest(requestId)
        }
    }

    fun rejectStudyRequest(requestId: String) {
        viewModelScope.launch {
            requestRepo.rejectRequest(requestId)
        }
    }
}
