package week11.st8752.finalproject.ui.timetable
//Shivank Panchhi: 991676387
// Akshaj Rana: 991676952
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.launch
import java.time.DayOfWeek

// Data Model for a Class
@RequiresApi(Build.VERSION_CODES.O)
data class CourseClass(
    val courseName: String = "",
    val professorName: String = "",
    val roomNumber: String = "",
    val time: String = "",
    val day: DayOfWeek = DayOfWeek.MONDAY
)

// ViewModel to manage state and data
@RequiresApi(Build.VERSION_CODES.O)
class TimetableViewModel : ViewModel() {

    // --- Firebase Setup ---
    private val firestore = FirebaseFirestore.getInstance()

    private val classesCollection = "classes"

    // --- State Variables  ---
    var selectedDay by mutableStateOf(DayOfWeek.MONDAY)
        private set

    var isShowingAddDialog by mutableStateOf(false)
        private set
    private var _allClasses by mutableStateOf<List<CourseClass>>(emptyList())
    var classesForSelectedDay by mutableStateOf<List<CourseClass>>(emptyList())
        private set

    // Handler to catch exceptions in coroutine launch blocks
    private val coroutineExceptionHandler = CoroutineExceptionHandler { _, throwable ->
        println("Coroutine Exception: ${throwable.message}")
        hideAddDialog()
    }

    // --- Initialization ---

    init {
        fetchClassesFromFirestore()
    }

    // --- Data Fetching and Filtering ---

    private fun fetchClassesFromFirestore() {
        // Updated to use the corrected property name
        firestore.collection(classesCollection)
            .addSnapshotListener { snapshot, e ->
                // ... (rest of the logic remains the same)
                if (e != null) {
                    println("Listen failed: $e")
                    return@addSnapshotListener
                }

                if (snapshot != null) {
                    _allClasses = snapshot.documents.mapNotNull { document ->
                        document.toObject(CourseClass::class.java)
                    }
                    classesForSelectedDay = getClassesByDay(selectedDay)
                }
            }
    }

    private fun getClassesByDay(day: DayOfWeek): List<CourseClass> {
        return _allClasses.filter { it.day == day }.sortedBy { it.time }
    }

    // --- UI/State Control  ---

    fun selectDay(day: DayOfWeek) {
        selectedDay = day
        classesForSelectedDay = getClassesByDay(day)
    }

    fun showAddDialog() {
        isShowingAddDialog = true
    }

    fun hideAddDialog() {
        isShowingAddDialog = false
    }

    // --- Firestore Write Operation ---

    fun addClass(newClass: CourseClass) {
        viewModelScope.launch(coroutineExceptionHandler) {

            // Updated to use the corrected property name
            firestore.collection(classesCollection)
                .add(newClass)
                .addOnSuccessListener {
                    println("Class added successfully to Firestore!")
                    hideAddDialog()
                }
                .addOnFailureListener { e ->
                    println("🔥 ERROR: Firestore write failed! Details: $e")
                    hideAddDialog()
                }
        }
    }
}