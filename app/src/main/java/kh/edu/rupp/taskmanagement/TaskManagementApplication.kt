package kh.edu.rupp.taskmanagement

import android.app.Application
import android.util.Log
import com.google.firebase.messaging.FirebaseMessaging
import kh.edu.rupp.taskmanagement.notifications.TaskReminders

// runs once each time the app starts, before any screen, so the channel is always there first
class TaskManagementApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        TaskReminders.createChannel(this)
        // onNewToken runs once per install, so the token is logged at every start as well
        FirebaseMessaging.getInstance().token.addOnSuccessListener { Log.d("FCM", it) }
        // everyone with the app gets the offers, so the server needs no token for them
        FirebaseMessaging.getInstance().subscribeToTopic("promotions")
            .addOnSuccessListener { Log.d("FCM", "joined promotions") }
    }
}
