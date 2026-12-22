package kh.edu.rupp.taskmanagement.ui

import android.Manifest
import android.content.Context
import android.content.Intent
import android.provider.Settings
import androidx.activity.compose.LocalActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.app.ActivityCompat
import androidx.lifecycle.compose.LifecycleResumeEffect
import kh.edu.rupp.taskmanagement.R
import kh.edu.rupp.taskmanagement.data.sampleTasks
import kh.edu.rupp.taskmanagement.model.Task
import kh.edu.rupp.taskmanagement.notifications.TaskReminders
import kh.edu.rupp.taskmanagement.notifications.hasPermission
import kh.edu.rupp.taskmanagement.ui.components.ConfirmDeleteDialog
import kh.edu.rupp.taskmanagement.ui.components.MessageBar
import kh.edu.rupp.taskmanagement.ui.theme.TaskManagerTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskDetailScreen(
    task: Task,
    onToggle: () -> Unit,
    onBack: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    remindersEnabled: Boolean,
    message: Int?,
    onMessageShown: () -> Unit,
    modifier: Modifier = Modifier
) {
    // whether the question is on screen belongs to this screen, and it survives a rotation
    var isDeleteAsked by rememberSaveable { mutableStateOf(false) }
    // the screen's own message, shown in the same bar as the view model's
    var reminderMessage by rememberSaveable { mutableStateOf<Int?>(null) }
    // once the switch is on again, "reminders are off" is no longer true
    LaunchedEffect(remindersEnabled) {
        if (remindersEnabled) reminderMessage = null
    }
    var isRationaleShown by rememberSaveable { mutableStateOf(false) }
    // true after a no that Android will not let the app ask about again
    var isDeniedForGood by rememberSaveable { mutableStateOf(false) }
    val context = LocalContext.current
    val activity = LocalActivity.current
    var isAllowed by remember { mutableStateOf(hasPermission(context)) }
    // the user can change the answer in Settings, so read it again each time the screen comes back
    LifecycleResumeEffect(Unit) {
        isAllowed = hasPermission(context)
        onPauseOrDispose { }
    }
    val reminderText = stringResource(R.string.reminder_text, dueDateText(task.dueDate))
    // the id comes from the task, so a reminder for another task does not replace this one
    val postReminder = {
        TaskReminders.show(context, task.id.hashCode(), task.title, reminderText, task.id)
    }
    val shareText = stringResource(R.string.share_text, task.title, dueDateText(task.dueDate))
    // called right after a no: true means the app may explain and ask once more, false means never again
    val onDenied = {
        val mayExplain = activity != null && ActivityCompat.shouldShowRequestPermissionRationale(
            activity, Manifest.permission.POST_NOTIFICATIONS
        )
        // both are set each time, so the card from an earlier no does not stay on screen
        isRationaleShown = mayExplain
        isDeniedForGood = !mayExplain
    }
    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) postReminder() else onDenied()
    }
    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.task_detail_title)) },
                navigationIcon = {
                    // Up and system back do the same thing: leave this destination
                    IconButton(onClick = onBack) {
                        Icon(
                            painterResource(R.drawable.ic_arrow_back),
                            contentDescription = stringResource(R.string.back)
                        )
                    }
                },
                actions = {
                    TextButton(onClick = { shareTask(context, shareText) }) {
                        Text(stringResource(R.string.share))
                    }
                    TextButton(onClick = onEdit) {
                        Text(stringResource(R.string.edit))
                    }
                    TextButton(onClick = { isDeleteAsked = true }) {
                        Text(stringResource(R.string.delete))
                    }
                }
            )
        },
        snackbarHost = {
            if (reminderMessage != null) {
                MessageBar(reminderMessage, onDismiss = { reminderMessage = null })
            } else {
                MessageBar(message, onDismiss = onMessageShown)
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                // a phone on its side is too short for everything here, so the rest scrolls
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
        ) {
            Spacer(Modifier.height(8.dp))
            Text(task.title, style = MaterialTheme.typography.headlineSmall)
            Spacer(Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    priorityLabel(task.priority),
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.secondary
                )
                Text(
                    "·",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.outline
                )
                Text(
                    stringResource(R.string.task_due, dueDateText(task.dueDate)),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(Modifier.height(16.dp))
            // the detail screen has the room to show the description in full
            Text(task.description, style = MaterialTheme.typography.bodyLarge)
            Spacer(Modifier.weight(1f))
            Card(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 72.dp)
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        stringResource(R.string.task_done),
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.weight(1f)
                    )
                    // the same event the list card sends, so the two screens cannot disagree
                    Switch(checked = task.isDone, onCheckedChange = { onToggle() })
                }
            }
            Spacer(Modifier.height(16.dp))
            FilledTonalButton(onClick = {
                reminderMessage = null
                // the switch is read first, so an app the user has turned off never asks for anything
                if (!remindersEnabled) {
                    reminderMessage = R.string.reminders_off
                } else if (hasPermission(context)) {
                    postReminder()
                } else {
                    // asked here, when the user wants a reminder, and never at launch
                    launcher.launch(Manifest.permission.POST_NOTIFICATIONS)
                }
            }) {
                Icon(
                    painterResource(R.drawable.ic_notification),
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
                Text(stringResource(R.string.remind_me), Modifier.padding(start = 8.dp))
            }
            Spacer(Modifier.height(24.dp))
            if (isDeniedForGood && !isAllowed) {
                NotificationsOffCard(onOpenSettings = { openNotificationSettings(context) })
                Spacer(Modifier.height(24.dp))
            }
        }
        if (isRationaleShown) {
            RationaleDialog(
                onContinue = {
                    isRationaleShown = false
                    launcher.launch(Manifest.permission.POST_NOTIFICATIONS)
                },
                onDismiss = { isRationaleShown = false }
            )
        }
        if (isDeleteAsked) {
            ConfirmDeleteDialog(
                onConfirm = {
                    isDeleteAsked = false
                    onDelete()
                },
                onDismiss = { isDeleteAsked = false }
            )
        }
    }
}

// says why before the system dialog comes back, because a second no is the last one
@Composable
private fun RationaleDialog(onContinue: () -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.allow_reminders_title)) },
        text = { Text(stringResource(R.string.allow_reminders_message)) },
        confirmButton = {
            TextButton(onClick = onContinue) {
                Text(stringResource(R.string.continue_ask))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.not_now))
            }
        }
    )
}

@Composable
private fun NotificationsOffCard(onOpenSettings: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.errorContainer,
            contentColor = MaterialTheme.colorScheme.onErrorContainer
        )
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    stringResource(R.string.notifications_off_title),
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    stringResource(R.string.notifications_off_message),
                    style = MaterialTheme.typography.bodyMedium
                )
            }
            TextButton(onClick = onOpenSettings) {
                Text(stringResource(R.string.open_settings))
            }
        }
    }
}

// names a job and not an app: Android lists every app that can take plain text
private fun shareTask(context: Context, text: String) {
    val send = Intent(Intent.ACTION_SEND)
        .setType("text/plain")
        .putExtra(Intent.EXTRA_TEXT, text)
    context.startActivity(Intent.createChooser(send, null))
}

// the app cannot turn notifications on itself, so it opens the page where the user can
private fun openNotificationSettings(context: Context) {
    val intent = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
        .putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
    context.startActivity(intent)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskGoneScreen(onBack: () -> Unit, modifier: Modifier = Modifier) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.task_detail_title)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            painterResource(R.drawable.ic_arrow_back),
                            contentDescription = stringResource(R.string.back)
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        Text(
            stringResource(R.string.task_gone),
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier
                .padding(innerPadding)
                .padding(16.dp)
        )
    }
}

// the right pane on a wide screen while no task is open
@Composable
fun NoTaskOpen(modifier: Modifier = Modifier) {
    Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text(
            stringResource(R.string.no_task_open),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Preview(showBackground = true)
@Composable
fun TaskDetailScreenPreview() {
    TaskManagerTheme {
        TaskDetailScreen(
            sampleTasks.first(),
            onToggle = {},
            onBack = {},
            onEdit = {},
            onDelete = {},
            remindersEnabled = true,
            message = null,
            onMessageShown = {}
        )
    }
}
