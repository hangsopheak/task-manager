package kh.edu.rupp.taskmanagement.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kh.edu.rupp.taskmanagement.R
import kh.edu.rupp.taskmanagement.data.TaskRepository
import kh.edu.rupp.taskmanagement.model.Priority
import kh.edu.rupp.taskmanagement.model.Task
import kh.edu.rupp.taskmanagement.network.RetrofitClient
import kotlinx.coroutines.launch
import java.io.IOException
import java.time.LocalDate

class TaskViewModel : ViewModel() {
    private val repository = TaskRepository(RetrofitClient.api)

    var uiState by mutableStateOf<TaskUiState>(TaskUiState.Loading)
        private set

    // the one sentence to show the user, kept as a string id so it can be translated
    var message by mutableStateOf<Int?>(null)
        private set

    // the highest id number seen in this run, so an id is never handed out twice, even after a delete
    private var lastNumber = 0

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            // every call to the server shows the spinner, so the user can see the app is waiting
            uiState = TaskUiState.Loading
            try {
                // the server keeps tasks in the order they came, so the newest would be last
                val tasks = repository.getTasks().sortedByDescending { idNumber(it) }
                lastNumber = maxOf(lastNumber, highestNumber(tasks))
                show(tasks)
            } catch (e: IOException) {
                // no answer came back at all: no network, or the call took too long
                uiState = TaskUiState.Error(R.string.error_no_connection)
            } catch (e: Exception) {
                uiState = TaskUiState.Error(R.string.error_server)
            }
        }
    }

    // the tasks on screen now, or none while loading or after an error
    fun currentTasks(): List<Task> {
        val state = uiState
        return if (state is TaskUiState.Success) state.tasks else emptyList()
    }

    fun find(taskId: String?): Task? = currentTasks().firstOrNull { it.id == taskId }

    fun toggle(task: Task) {
        val before = uiState
        viewModelScope.launch {
            uiState = TaskUiState.Loading
            try {
                repository.updateTask(task.copy(isDone = !task.isDone))
                load()
            } catch (e: Exception) {
                // the list comes back as it was, so the user never sees a change that did not happen
                uiState = before
                message = R.string.error_save
            }
        }
    }

    fun delete(task: Task) {
        val before = uiState
        viewModelScope.launch {
            uiState = TaskUiState.Loading
            try {
                repository.deleteTask(task)
                message = R.string.task_deleted
                load()
            } catch (e: Exception) {
                uiState = before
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
        val before = uiState
        viewModelScope.launch {
            uiState = TaskUiState.Loading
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
                load()
            } catch (e: Exception) {
                uiState = before
                message = R.string.error_save
            }
        }
    }

    fun messageShown() {
        message = null
    }

    private fun show(tasks: List<Task>) {
        uiState = if (tasks.isEmpty()) TaskUiState.Empty else TaskUiState.Success(tasks)
    }

    private fun highestNumber(tasks: List<Task>): Int =
        tasks.maxOfOrNull { idNumber(it) } ?: 0

    // "t12" gives 12, and an id the app did not make gives 0
    private fun idNumber(task: Task): Int =
        task.id.removePrefix("t").toIntOrNull() ?: 0
}
