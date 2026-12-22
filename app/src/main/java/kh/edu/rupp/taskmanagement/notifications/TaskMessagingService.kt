package kh.edu.rupp.taskmanagement.notifications

import android.util.Log
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import kotlinx.coroutines.runBlocking

class TaskMessagingService : FirebaseMessagingService() {
    override fun onNewToken(token: String) {
        Log.d("FCM", token)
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
