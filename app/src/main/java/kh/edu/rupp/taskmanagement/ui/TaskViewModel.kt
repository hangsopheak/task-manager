package kh.edu.rupp.taskmanagement.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kh.edu.rupp.taskmanagement.R
import kh.edu.rupp.taskmanagement.data.TaskRepository
import kh.edu.rupp.taskmanagement.network.RetrofitClient
import kotlinx.coroutines.launch
import java.io.IOException

class TaskViewModel : ViewModel() {
    private val repository = TaskRepository(RetrofitClient.api)

    var uiState by mutableStateOf<TaskUiState>(TaskUiState.Loading)
        private set

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            // every call to the server shows the spinner, so the user can see the app is waiting
            uiState = TaskUiState.Loading
            uiState = try {
                val tasks = repository.getTasks()
                if (tasks.isEmpty()) TaskUiState.Empty else TaskUiState.Success(tasks)
            } catch (e: IOException) {
                // no answer came back at all: no network, or the call took too long
                TaskUiState.Error(R.string.error_no_connection)
            } catch (e: Exception) {
                TaskUiState.Error(R.string.error_server)
            }
        }
    }
}
