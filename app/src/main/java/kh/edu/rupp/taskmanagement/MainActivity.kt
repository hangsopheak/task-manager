package kh.edu.rupp.taskmanagement

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import kh.edu.rupp.taskmanagement.data.prefs.UserPrefs
import kh.edu.rupp.taskmanagement.navigation.TaskNavigation
import kh.edu.rupp.taskmanagement.ui.theme.TaskManagerTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val prefs = UserPrefs(applicationContext)
        setContent {
            // read above everything else, so a new choice repaints every screen at once
            val themeChoice by prefs.themeChoice.collectAsState(initial = null)
            val choice = themeChoice
            // nothing is drawn until the saved choice arrives, so no screen is painted in the wrong theme first
            if (choice != null) {
                TaskManagerTheme(choice) {
                    // one activity holds the back stack, and every screen on it is a composable
                    TaskNavigation()
                }
            }
        }
    }
}
