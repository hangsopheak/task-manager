package kh.edu.rupp.taskmanagement.ui

import kh.edu.rupp.taskmanagement.model.Task

// the four things that really happen to a list from the server, and the screen draws each one
sealed interface TaskUiState {
    data object Loading : TaskUiState
    data class Success(val tasks: List<Task>) : TaskUiState
    data object Empty : TaskUiState

    // a string id, not the text, so the message can be translated
    data class Error(val message: Int) : TaskUiState
}
