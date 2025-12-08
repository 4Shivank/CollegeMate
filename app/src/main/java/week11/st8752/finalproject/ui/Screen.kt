package week11.st8752.finalproject.ui
//Shivank Panchhi: 991676387
// Akshaj Rana: 991676952
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.ui.graphics.vector.ImageVector

// All app routes
sealed class Screen(
    val route: String,
    val label: String? = null,
    val icon: ImageVector? = null
) {
    // ---------- Auth flow  ----------
    object Login : Screen("auth/login")
    object Register : Screen("auth/register")
    object ForgotPassword : Screen("auth/forgot")   // use this route everywhere

    // ---------- Main app  ----------
    object Home : Screen("home", "Home", Icons.Default.Home)
    object Timetable : Screen("timetable", "Timetable", Icons.Default.Schedule)
    object Attendance : Screen("attendance", "Attendance", Icons.Default.List)
    object Tasks : Screen("tasks", "Tasks", Icons.Default.Assignment)
    object Notes : Screen("notes", "Notes", Icons.Default.Book)

    object StudyBuddy : Screen("studyBuddy", "Study Buddy", Icons.Default.LocationOn)
}

// Screens that should appear in the bottom navigation bar
val bottomNavScreens = listOf(
    Screen.Home,
    Screen.Timetable,
    Screen.Attendance,
    Screen.Tasks,
    Screen.Notes,
    Screen.StudyBuddy
)
