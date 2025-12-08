package week11.st8752.finalproject.ui.auth
//Shivank Panchhi: 991676387
// Akshaj Rana: 991676952
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AuthUiState(
    val email: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val infoMessage: String? = null
)

class AuthViewModel(
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState

    fun onEmailChange(value: String) {
        _uiState.update { it.copy(email = value, errorMessage = null, infoMessage = null) }
    }

    fun onPasswordChange(value: String) {
        _uiState.update { it.copy(password = value, errorMessage = null, infoMessage = null) }
    }

    fun onConfirmPasswordChange(value: String) {
        _uiState.update { it.copy(confirmPassword = value, errorMessage = null, infoMessage = null) }
    }

    private fun isValidEmail(email: String): Boolean {
        // Simple email check, enough for assignment
        val regex = Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")
        return regex.matches(email)
    }

    // LOGIN
    fun login(onSuccess: () -> Unit) {
        val state = uiState.value
        if (!isValidEmail(state.email)) {
            _uiState.update { it.copy(errorMessage = "Please enter a valid email.") }
            return
        }
        if (state.password.length < 6) {
            _uiState.update { it.copy(errorMessage = "Password must be at least 6 characters.") }
            return
        }

        _uiState.update { it.copy(isLoading = true, errorMessage = null, infoMessage = null) }

        viewModelScope.launch {
            auth.signInWithEmailAndPassword(state.email.trim(), state.password)
                .addOnCompleteListener { task ->
                    if (task.isSuccessful) {
                        _uiState.update { it.copy(isLoading = false) }
                        onSuccess()
                    } else {
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                errorMessage = task.exception?.localizedMessage
                                    ?: "Login failed"
                            )
                        }
                    }
                }
        }
    }

    // REGISTER
    fun register(onSuccess: () -> Unit) {
        val state = uiState.value
        if (!isValidEmail(state.email)) {
            _uiState.update { it.copy(errorMessage = "Please enter a valid email.") }
            return
        }
        if (state.password.length < 6) {
            _uiState.update { it.copy(errorMessage = "Password must be at least 6 characters.") }
            return
        }
        if (state.password != state.confirmPassword) {
            _uiState.update { it.copy(errorMessage = "Passwords do not match.") }
            return
        }

        _uiState.update { it.copy(isLoading = true, errorMessage = null, infoMessage = null) }

        viewModelScope.launch {
            auth.createUserWithEmailAndPassword(state.email.trim(), state.password)
                .addOnCompleteListener { task ->
                    if (task.isSuccessful) {
                        _uiState.update { it.copy(isLoading = false) }
                        onSuccess()
                    } else {
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                errorMessage = task.exception?.localizedMessage
                                    ?: "Registration failed"
                            )
                        }
                    }
                }
        }
    }

    // FORGOT PASSWORD
    fun sendPasswordReset(onSuccess: () -> Unit) {
        val email = uiState.value.email
        if (!isValidEmail(email)) {
            _uiState.update { it.copy(errorMessage = "Enter a valid email to reset password.") }
            return
        }

        _uiState.update { it.copy(isLoading = true, errorMessage = null, infoMessage = null) }

        viewModelScope.launch {
            auth.sendPasswordResetEmail(email.trim())
                .addOnCompleteListener { task ->
                    if (task.isSuccessful) {
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                infoMessage = "Password reset email sent."
                            )
                        }
                        onSuccess()
                    } else {
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                errorMessage = task.exception?.localizedMessage
                                    ?: "Failed to send reset email"
                            )
                        }
                    }
                }
        }
    }

    fun clearMessages() {
        _uiState.update { it.copy(errorMessage = null, infoMessage = null) }
    }
}
