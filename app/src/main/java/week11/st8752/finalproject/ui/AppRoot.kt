package week11.st8752.finalproject.ui
//Shivank Panchhi: 991676387
// Akshaj Rana: 991676952
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.google.firebase.auth.FirebaseAuth
import week11.st8752.finalproject.ui.auth.ForgotPasswordScreen
import week11.st8752.finalproject.ui.auth.LoginScreen
import week11.st8752.finalproject.ui.auth.RegisterScreen

private const val DASHBOARD_ROUTE = "dashboard"

@Composable
fun AppRoot() {
    val navController = rememberNavController()
    val auth = FirebaseAuth.getInstance()

    // is user currently logged in?
    var isLoggedIn by remember { mutableStateOf(auth.currentUser != null) }

    // listen for auth changes
    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { firebaseAuth ->
            isLoggedIn = firebaseAuth.currentUser != null
        }
        auth.addAuthStateListener(listener)
        onDispose {
            auth.removeAuthStateListener(listener)
        }
    }

    val startRoute = if (isLoggedIn) DASHBOARD_ROUTE else Screen.Login.route

    NavHost(
        navController = navController,
        startDestination = startRoute,
        modifier = Modifier
    ) {
        // ---------- LOGIN ----------
        composable(route = Screen.Login.route) {
            LoginScreen(
                onNavigateToRegister = {
                    navController.navigate(Screen.Register.route)
                },
                onNavigateToForgot = {
                    navController.navigate(Screen.ForgotPassword.route)
                },
                onLoginSuccess = {
                    navController.navigate(DASHBOARD_ROUTE) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                }
            )
        }

        // ---------- REGISTER ----------
        composable(route = Screen.Register.route) {
            RegisterScreen(
                onRegisterSuccess = {
                    navController.navigate(DASHBOARD_ROUTE) {
                        popUpTo(Screen.Register.route) { inclusive = true }
                    }
                },
                onBackToLogin = {
                    navController.popBackStack()
                }
            )
        }

        // ---------- FORGOT PASSWORD ----------
        composable(route = Screen.ForgotPassword.route) {
            ForgotPasswordScreen(
                onBackToLogin = {
                    navController.popBackStack()
                }
            )
        }

        // ---------- MAIN APP (DASHBOARD) ----------
        composable(route = DASHBOARD_ROUTE) {
            DashboardScreen(
                onSignOut = {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(DASHBOARD_ROUTE) { inclusive = true }
                    }
                }
            )
        }
    }
}
