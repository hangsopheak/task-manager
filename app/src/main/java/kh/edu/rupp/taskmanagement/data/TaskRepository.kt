package kh.edu.rupp.taskmanagement.data

import kh.edu.rupp.taskmanagement.model.Task
import kh.edu.rupp.taskmanagement.network.TaskApi
import kh.edu.rupp.taskmanagement.network.toDto
import kh.edu.rupp.taskmanagement.network.toTask

// the one place that knows where tasks come from, so no screen ever sees Retrofit
class TaskRepository(private val api: TaskApi) {
    // nothing is caught here: a failed call throws, and the caller decides what the user reads
    suspend fun getTasks(): List<Task> = api.getTasks().map { it.toTask() }

    suspend fun addTask(task: Task) {
        api.addTask(task.toDto())
    }

    suspend fun updateTask(task: Task) {
        api.updateTask(task.id, task.toDto())
    }

    suspend fun deleteTask(task: Task) {
        api.deleteTask(task.id)
    }
}
