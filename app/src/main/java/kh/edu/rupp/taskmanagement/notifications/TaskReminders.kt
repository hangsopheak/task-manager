package kh.edu.rupp.taskmanagement.notifications

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import kh.edu.rupp.taskmanagement.R

private const val CHANNEL_ID = "reminders"

object TaskReminders {
    // safe to call on every start: a channel that already exists is left as the user set it
    fun createChannel(context: Context) {
        val channel = NotificationChannel(
            CHANNEL_ID,
            context.getString(R.string.channel_reminders),
            NotificationManager.IMPORTANCE_HIGH
        )
        NotificationManagerCompat.from(context).createNotificationChannel(channel)
    }

    // the one place a notification is built, and the same id again replaces the one on screen
    fun show(context: Context, id: Int, title: String, text: String) {
        // Android Studio only trusts a check it can see here, next to notify
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) !=
            PackageManager.PERMISSION_GRANTED
        ) return
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(title)
            .setContentText(text)
            .build()
        NotificationManagerCompat.from(context).notify(id, notification)
    }
}
