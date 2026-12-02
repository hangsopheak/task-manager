package kh.edu.rupp.taskmanagement.model

import java.time.LocalDate

data class Task(
    val id: String,
    val title: String,
    val description: String,
    val dueDate: LocalDate,
    val priority: Priority,
    val isDone: Boolean,
    // null until a later session adds the place, but carried along so a save never drops it
    val placeLabel: String? = null,
    val latitude: Double? = null,
    val longitude: Double? = null
)
