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
    suspend fun refresh(): List<Task> {
        val tasks = api.getTasks().map { it.toTask() }
        dao.upsertAll(tasks.map { it.toEntity() })
        // a task gone from the server is gone from the table too, so the two lists match
        if (tasks.isEmpty()) dao.deleteAll() else dao.deleteMissing(tasks.map { it.id })
        return tasks
    }

    // the server first, so a failed call leaves the table as it was
    suspend fun addTask(task: Task) {
        api.addTask(task.toDto())
        dao.upsert(task.toEntity())
    }

    suspend fun updateTask(task: Task) {
        api.updateTask(task.id, task.toDto())
        dao.upsert(task.toEntity())
    }

    suspend fun deleteTask(task: Task) {
        api.deleteTask(task.id)
        // the row goes now, not at the next refresh
        dao.delete(task.toEntity())
    }
}
