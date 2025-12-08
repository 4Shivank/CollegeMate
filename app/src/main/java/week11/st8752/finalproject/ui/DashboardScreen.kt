package week11.st8752.finalproject.ui
//Shivank Panchhi: 991676387
// Akshaj Rana: 991676952
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import week11.st8752.finalproject.ui.attendance.AttendanceScreen
import week11.st8752.finalproject.ui.home.HomeScreen
import week11.st8752.finalproject.ui.notes.NotesScreen
import week11.st8752.finalproject.ui.studybuddy.StudyBuddyScreen
import week11.st8752.finalproject.ui.tasks.TasksScreen
import week11.st8752.finalproject.ui.timetable.TimetableScreen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    onSignOut: () -> Unit
) {
    val navController = rememberNavController()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("College Mate") },
                actions = {
                    IconButton(onClick = {
                        Firebase.auth.signOut()
                        onSignOut()
                    }) {
                        Icon(
                            imageVector = Icons.Filled.ExitToApp,
                            contentDescription = "Sign Out"
                        )
                    }
                }
            )
        },
        bottomBar = {
            NavigationBar {
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentDestination = navBackStackEntry?.destination

                bottomNavScreens.forEach { screen ->
                    NavigationBarItem(
                        icon = {
                            // Make sure the lambda always returns Unit, not Unit?
                            val iv = screen.icon
                            if (iv != null) {
                                Icon(
                                    imageVector = iv,
                                    contentDescription = screen.label
                                )
                            }
                        },
                        label = {
                            Text(text = screen.label ?: "")
                        },
                        selected = currentDestination
                            ?.hierarchy
                            ?.any { it.route == screen.route } == true,
                        onClick = {
                            navController.navigate(screen.route) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Home.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.Home.route) { HomeScreen() }
            composable(Screen.Timetable.route) { TimetableScreen() }
            composable(Screen.Attendance.route) { AttendanceScreen() }
            composable(Screen.Tasks.route) { TasksScreen() }
            composable(Screen.Notes.route) { NotesScreen() }
            composable(Screen.StudyBuddy.route) { StudyBuddyScreen() }
        }
    }
}
