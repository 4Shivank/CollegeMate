package week11.st8752.finalproject.ui.attendance
//Shivank Panchhi: 991676387
// Akshaj Rana: 991676952
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import week11.st8752.finalproject.data.model.AttendanceRecord
import week11.st8752.finalproject.data.repository.AttendanceRepository

data class AttendanceUiState(
    val isLoading: Boolean = false,
    val records: List<AttendanceRecord> = emptyList(),
    val error: String? = null
)

class AttendanceViewModel(
    private val repository: AttendanceRepository = AttendanceRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(AttendanceUiState())
    val uiState: StateFlow<AttendanceUiState> = _uiState

    init {
        observeAttendance()
    }

    private fun observeAttendance() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            try {
                repository.getAttendance().collect { list ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            records = list,
                            error = null
                        )
                    }
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        error = e.message ?: "Failed to load attendance"
                    )
                }
            }
        }
    }

    fun addRecord(courseName: String, present: Boolean) {
        if (courseName.isBlank()) {
            _uiState.update { it.copy(error = "Course name is required") }
            return
        }

        viewModelScope.launch {
            try {
                repository.addRecord(courseName.trim(), present)
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(error = e.message ?: "Failed to add attendance")
                }
            }
        }
    }

    fun deleteRecord(id: String) {
        viewModelScope.launch {
            try {
                repository.deleteRecord(id)
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(error = e.message ?: "Failed to delete attendance")
                }
            }
        }
    }

    fun clearError() {
        _uiState.update { it.copy(error = null) }
    }
}
