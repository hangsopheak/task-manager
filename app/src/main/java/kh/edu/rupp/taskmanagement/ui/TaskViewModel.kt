package kh.edu.rupp.taskmanagement.ui

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kh.edu.rupp.taskmanagement.R
import kh.edu.rupp.taskmanagement.data.TaskRepository
import kh.edu.rupp.taskmanagement.data.export.TaskExporter
import kh.edu.rupp.taskmanagement.data.local.DatabaseProvider
import kh.edu.rupp.taskmanagement.data.prefs.UserPrefs
import kh.edu.rupp.taskmanagement.model.Priority
import kh.edu.rupp.taskmanagement.model.Task
import kh.edu.rupp.taskmanagement.network.RetrofitClient
import kotlinx.coroutines.launch
import java.io.IOException
import java.time.LocalDate

// an AndroidViewModel, because opening the database needs the app's Context
class TaskViewModel(app: Application) : AndroidViewModel(app) {
    private val repository = TaskRepository(RetrofitClient.api, DatabaseProvider.get(app).taskDao())
    private val prefs = UserPrefs(app)
    private val exporter = TaskExporter(app)

    var uiState by mutableStateOf<TaskUiState>(TaskUiState.Loading)
        private set

    // the one sentence to show the user, kept as a string id so it can be translated
    var message by mutableStateOf<Int?>(null)
        private set

    // what Settings shows as chosen; DataStore keeps the real value
    var sortOrder by mutableStateOf(SortOrder.TITLE)
        private set

    var themeChoice by mutableStateOf(ThemeChoice.SYSTEM)
        private set

    var remindersEnabled by mutableStateOf(true)
        private set

    // the highest id number seen in this run, so an id is never handed out twice, even after a delete
    private var lastNumber = 0

    // true while a call to the server is out, so the screen can show that it is waiting
    var refreshing by mutableStateOf(false)
        private set

    // the newest list Room sent, in no particular order
    private var savedTasks = emptyList<Task>()

    // false until the server has answered once, so Room's first empty list is not read as "no tasks"
    private var synced = false

    init {
        watchTasks()
        watchPrefs()
        refresh()
    }

    // the only place the list comes from: every change to the table arrives here
    private fun watchTasks() {
        viewModelScope.launch {
            repository.observeTasks().collect { tasks ->
                lastNumber = maxOf(lastNumber, highestNumber(tasks))
                savedTasks = tasks
                show()
            }
        }
    }

    // a new sort order draws the list again, a new theme only changes the colours
    private fun watchPrefs() {
        viewModelScope.launch {
            prefs.sortOrder.collect {
                sortOrder = it
                show()
            }
        }
        viewModelScope.launch {
            prefs.themeChoice.collect { themeChoice = it }
        }
        viewModelScope.launch {
            prefs.remindersEnabled.collect { remindersEnabled = it }
        }
    }

    // the server's list is copied into Room, and the collect above draws it
    fun refresh() {
        viewModelScope.launch {
            // a retry from the error screen shows the spinner again, so the tap has an answer
            if (uiState is TaskUiState.Error) uiState = TaskUiState.Loading
            refreshing = true
            try {
                repository.refresh()
                synced = true
                // a refresh that worked makes an old "could not refresh" untrue
                if (message == R.string.error_refresh) message = null
                // an empty answer may change nothing in Room, so draw the list here as well
                show()
            } catch (e: IOException) {
                // no answer came back at all: no network, or the call took too long
                failed(R.string.error_no_connection)
            } catch (e: Exception) {
                failed(R.string.error_server)
            } finally {
                refreshing = false
            }
        }
    }

    // saved tasks are still worth seeing, so the error screen is only for an empty table
    private fun failed(error: Int) {
        if (uiState is TaskUiState.Success) {
            message = R.string.error_refresh
        } else {
            uiState = TaskUiState.Error(error)
        }
    }

    // the tasks on screen now, or none while loading or after an error
    fun currentTasks(): List<Task> {
        val state = uiState
        return if (state is TaskUiState.Success) state.tasks else emptyList()
    }

    fun find(taskId: String?): Task? = currentTasks().firstOrNull { it.id == taskId }

    // no spinner and no reload: the list changes when Room does, and a failed call changes nothing
    fun toggle(task: Task) {
        viewModelScope.launch {
            try {
                repository.updateTask(task.copy(isDone = !task.isDone))
            } catch (e: Exception) {
                message = R.string.error_save
            }
        }
    }

    fun delete(task: Task) {
        viewModelScope.launch {
            try {
                repository.deleteTask(task)
                message = R.string.task_deleted
            } catch (e: Exception) {
                message = R.string.error_save
            }
        }
    }

    // one function for both jobs: an id that is already here is an edit, anything else is new
    fun save(
        taskId: String?,
        title: String,
        description: String,
        dueDate: LocalDate,
        priority: Priority
    ) {
        val old = find(taskId)
        viewModelScope.launch {
            try {
                if (old != null) {
                    val edited = old.copy(
                        title = title,
                        description = description,
                        dueDate = dueDate,
                        priority = priority
                    )
                    repository.updateTask(edited)
                } else {
                    // the app makes the id, so a task keeps the same one on the phone and on the server
                    lastNumber += 1
                    val task = Task(
                        id = "t$lastNumber",
                        title = title,
                        description = description,
                        dueDate = dueDate,
                        priority = priority,
                        isDone = false
                    )
                    repository.addTask(task)
                }
                message = R.string.task_saved
            } catch (e: Exception) {
                message = R.string.error_save
            }
        }
    }

    fun changeSortOrder(order: SortOrder) {
        viewModelScope.launch { prefs.setSortOrder(order) }
    }

    fun changeThemeChoice(choice: ThemeChoice) {
        viewModelScope.launch { prefs.setThemeChoice(choice) }
    }

    fun changeRemindersEnabled(enabled: Boolean) {
        viewModelScope.launch { prefs.setRemindersEnabled(enabled) }
    }

    // the tasks from Room, in the order the user chose
    fun exportTasks() {
        viewModelScope.launch {
            try {
                exporter.export(currentTasks())
                message = R.string.export_saved
            } catch (e: Exception) {
                message = R.string.error_export
            }
        }
    }

    fun messageShown() {
        message = null
    }

    // the one place that draws the list: Room's tasks, in the order the user chose
    private fun show() {
        // an empty table before the first answer only means nothing was saved yet
        if (savedTasks.isEmpty() && !synced) return
        val tasks = sorted(savedTasks, sortOrder)
        uiState = if (tasks.isEmpty()) TaskUiState.Empty else TaskUiState.Success(tasks)
    }

    private fun sorted(tasks: List<Task>, order: SortOrder): List<Task> =
        when (order) {
            SortOrder.DUE_DATE -> tasks.sortedBy { it.dueDate }
            // HIGH is the last priority in the enum, so the highest comes first
            SortOrder.PRIORITY -> tasks.sortedByDescending { it.priority }
            SortOrder.TITLE -> tasks.sortedBy { it.title.lowercase() }
        }

    private fun highestNumber(tasks: List<Task>): Int =
        tasks.maxOfOrNull { idNumber(it) } ?: 0

    // "t12" gives 12, and an id the app did not make gives 0
    private fun idNumber(task: Task): Int =
        task.id.removePrefix("t").toIntOrNull() ?: 0
}
