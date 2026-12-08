package kh.edu.rupp.taskmanagement.data

import kh.edu.rupp.taskmanagement.data.local.TaskDao
import kh.edu.rupp.taskmanagement.data.local.toEntity
import kh.edu.rupp.taskmanagement.data.local.toTask
import kh.edu.rupp.taskmanagement.model.Task
import kh.edu.rupp.taskmanagement.network.TaskApi
import kh.edu.rupp.taskmanagement.network.toDto
import kh.edu.rupp.taskmanagement.network.toTask
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

// the one place that knows where tasks come from, so no screen ever sees Retrofit or Room
class TaskRepository(private val api: TaskApi, private val dao: TaskDao) {
    // the screen draws from the table, and Room sends a new list after every change to it
    fun observeTasks(): Flow<List<Task>> =
        dao.observeAll().map { rows -> rows.map { it.toTask() } }

    // nothing is caught here: a failed call throws, and the caller decides what the user reads
    suspend fun getTasks(): List<Task> = api.getTasks().map { it.toTask() }

    suspend fun saveTasks(tasks: List<Task>) {
        dao.upsertAll(tasks.map { it.toEntity() })
    }

    suspend fun addTask(task: Task) {
        api.addTask(task.toDto())
    }

    suspend fun updateTask(task: Task) {
        api.updateTask(task.id, task.toDto())
    }

    suspend fun deleteTask(task: Task) {
        api.deleteTask(task.id)
        // copying the server's list only adds and replaces rows, so a delete must reach Room too
        dao.delete(task.toEntity())
    }
}
