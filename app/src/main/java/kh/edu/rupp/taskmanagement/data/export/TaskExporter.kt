package kh.edu.rupp.taskmanagement.data.export

import android.content.Context
import kh.edu.rupp.taskmanagement.model.Task
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

class TaskExporter(private val context: Context) {
    suspend fun export(tasks: List<Task>) {
        val csv = toCsv(tasks)
        // writing a file blocks, so it runs on the threads kept for that
        withContext(Dispatchers.IO) {
            // the app's own folder: no permission, and it goes when the app is uninstalled
            val file = File(context.filesDir, "tasks.csv")
            file.writeText(csv)
        }
    }

    private fun toCsv(tasks: List<Task>): String {
        val lines = mutableListOf("id,title,dueDate,priority,isDone")
        for (task in tasks) {
            val values = listOf(
                task.id,
                task.title,
                task.dueDate.toString(),
                task.priority.name,
                task.isDone.toString()
            )
            lines.add(values.joinToString(",") { csvValue(it) })
        }
        return lines.joinToString("\n") + "\n"
    }

    // a comma would start a new column and a line break a new row, so that value goes in double quotes
    private fun csvValue(value: String): String =
        if (value.any { it == ',' || it == '"' || it == '\n' || it == '\r' }) {
            "\"" + value.replace("\"", "\"\"") + "\""
        } else {
            value
        }
}
