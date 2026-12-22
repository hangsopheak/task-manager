package kh.edu.rupp.taskmanagement.notifications

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import kh.edu.rupp.taskmanagement.MainActivity
import kh.edu.rupp.taskmanagement.R
import kh.edu.rupp.taskmanagement.data.prefs.UserPrefs
import kotlinx.coroutines.flow.first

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
    fun show(context: Context, id: Int, title: String, text: String, taskId: String?) {
        // Android Studio only trusts a check it can see here, next to notify
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) !=
            PackageManager.PERMISSION_GRANTED
        ) return
        val builder = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(title)
            .setContentText(text)
        if (taskId != null) {
            builder.setContentIntent(openTaskIntent(context, taskId))
            // the tap also takes the reminder out of the shade
            builder.setAutoCancel(true)
        }
        NotificationManagerCompat.from(context).notify(id, builder.build())
    }

    // for code with no screen, like the push: it has to read the switch itself
    suspend fun post(context: Context, id: Int, title: String, text: String, taskId: String?) {
        if (UserPrefs(context).remindersEnabled.first()) {
            show(context, id, title, text, taskId)
        }
    }

    // Android keeps this Intent and sends it when the user taps, even if the app is closed by then
    private fun openTaskIntent(context: Context, taskId: String): PendingIntent {
        val intent = Intent(context, MainActivity::class.java)
            .putExtra("taskId", taskId)
        // one request code per task, or two reminders would share one Intent and open the same task
        return PendingIntent.getActivity(
            context, taskId.hashCode(), intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
    }
}
