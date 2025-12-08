package week11.st8752.finalproject
//Shivank Panchhi: 991676387
// Akshaj Rana: 991676952
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import week11.st8752.finalproject.ui.AppRoot
import week11.st8752.finalproject.ui.theme.CollegeMateTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CollegeMateTheme {
                AppRoot()
            }
        }
    }
}
