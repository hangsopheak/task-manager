package kh.edu.rupp.taskmanagement.data.local

import androidx.room3.Entity
import androidx.room3.PrimaryKey
import kh.edu.rupp.taskmanagement.model.Priority
import kh.edu.rupp.taskmanagement.model.Task
import java.time.LocalDate

// one row of the tasks table; the place columns come later, with a migration
@Entity(tableName = "tasks")
data class TaskEntity(
    @PrimaryKey val id: String,
    val title: String,
    val description: String,
    val dueDate: LocalDate,
    val priority: String,
    val isDone: Boolean
)

fun TaskEntity.toTask(): Task = Task(
    id = id,
    title = title,
    description = description,
    dueDate = dueDate,
    priority = Priority.valueOf(priority),
    isDone = isDone,
    // the table has no place columns yet, and no task on the server has a place
    placeLabel = null,
    latitude = null,
    longitude = null
)

fun Task.toEntity(): TaskEntity = TaskEntity(
    id = id,
    title = title,
    description = description,
    dueDate = dueDate,
    priority = priority.name,
    isDone = isDone
)
