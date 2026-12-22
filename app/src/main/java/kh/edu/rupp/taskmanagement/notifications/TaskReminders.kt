package kh.edu.rupp.taskmanagement.notifications

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import androidx.core.app.NotificationManagerCompat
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
}
