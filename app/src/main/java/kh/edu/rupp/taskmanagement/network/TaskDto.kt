package kh.edu.rupp.taskmanagement.network

import kh.edu.rupp.taskmanagement.model.Priority
import kh.edu.rupp.taskmanagement.model.Task
import kotlinx.serialization.Serializable
import java.time.LocalDate

// what the server sends and receives, one property for each JSON field the app uses
@Serializable
data class TaskDto(
    val id: String,
    val title: String,
    val description: String,
    val dueDate: String,
    val priority: String,
    val isDone: Boolean,
    // the server keeps a place on every task, and the app has none to send yet
    val placeLabel: String? = null,
    val latitude: Double? = null,
    val longitude: Double? = null
)

// the JSON carries the date and the priority as text, and only these two functions know it
fun TaskDto.toTask(): Task = Task(
    id = id,
    title = title,
    description = description,
    dueDate = LocalDate.parse(dueDate),
    priority = Priority.valueOf(priority),
    isDone = isDone,
    placeLabel = placeLabel,
    latitude = latitude,
    longitude = longitude
)

fun Task.toDto(): TaskDto = TaskDto(
    id = id,
    title = title,
    description = description,
    dueDate = dueDate.toString(),
    priority = priority.name,
    isDone = isDone,
    placeLabel = placeLabel,
    latitude = latitude,
    longitude = longitude
)
