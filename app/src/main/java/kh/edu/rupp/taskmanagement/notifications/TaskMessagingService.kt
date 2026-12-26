package kh.edu.rupp.taskmanagement.notifications

import android.annotation.SuppressLint
import android.util.Log
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import kotlinx.coroutines.runBlocking

// Android Studio still asks for the older onNewToken, which onRegistered replaces
@SuppressLint("MissingFirebaseInstanceTokenRefresh")
class TaskMessagingService : FirebaseMessagingService() {
    // called after register() and when the ID changes: a real app sends it to its server
    override fun onRegistered(installationId: String) {
        Log.d("FCM", installationId)
    }

    // called for a console message only while the app is open: closed, Android shows it with no code run
    override fun onMessageReceived(msg: RemoteMessage) {
        val title = msg.notification?.title ?: return
        val body = msg.notification?.body ?: ""
        // Firebase calls this off the main thread, so waiting here freezes no screen
        runBlocking {
            TaskReminders.post(this@TaskMessagingService, msg.messageId.hashCode(), title, body, null)
        }
    }
}
