package kh.edu.rupp.taskmanagement

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kh.edu.rupp.taskmanagement.data.prefs.UserPrefs
import kh.edu.rupp.taskmanagement.navigation.TaskNavigation
import kh.edu.rupp.taskmanagement.ui.theme.TaskManagerTheme

class MainActivity : ComponentActivity() {
    // the task a tapped reminder asked for, until the navigation has opened it
    private var taskToOpen by mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        // Recents starts the app with its old intent again, and that reminder was already opened
        val isFromRecents = (intent.flags and Intent.FLAG_ACTIVITY_LAUNCHED_FROM_HISTORY) != 0
        // the activity keeps its intent across a rotation, so only a fresh start reads it
        if (savedInstanceState == null && !isFromRecents) {
            taskToOpen = intent.getStringExtra("taskId")
        }
        val prefs = UserPrefs(applicationContext)
        setContent {
            // read above everything else, so a new choice repaints every screen at once
            val themeChoice by prefs.themeChoice.collectAsState(initial = null)
            val choice = themeChoice
            // nothing is drawn until the saved choice arrives, so no screen is painted in the wrong theme first
            if (choice != null) {
                TaskManagerTheme(choice) {
                    // one activity holds the back stack, and every screen on it is a composable
                    TaskNavigation(taskToOpen, onTaskOpened = { taskToOpen = null })
                }
            }
        }
    }

    // a tap while the app is open arrives here, because the activity is singleTop
    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        taskToOpen = intent.getStringExtra("taskId")
    }
}
