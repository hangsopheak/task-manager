package kh.edu.rupp.taskmanagement

import android.app.Application
import com.google.firebase.messaging.FirebaseMessaging
import kh.edu.rupp.taskmanagement.notifications.TaskReminders

// runs once each time the app starts, before any screen, so the channel is always there first
class TaskManagementApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        TaskReminders.createChannel(this)
        // the ID does not come back here: Firebase passes it to onRegistered in TaskMessagingService
        FirebaseMessaging.getInstance().register()
    }
}
