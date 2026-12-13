package kh.edu.rupp.taskmanagement.data.export

import android.content.Context
import android.provider.MediaStore
import android.provider.MediaStore.MediaColumns
import androidx.core.content.contentValuesOf
import kh.edu.rupp.taskmanagement.model.Task
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.IOException

class TaskExporter(private val context: Context) {
    suspend fun export(tasks: List<Task>) {
        val csv = toCsv(tasks)
        // writing a file blocks, so it runs on the threads kept for that
        withContext(Dispatchers.IO) {
            // the app's own folder: no permission, and it goes when the app is uninstalled
            val file = File(context.filesDir, "tasks.csv")
            file.writeText(csv)

            // a copy in Downloads: the app owns the file it adds, so again no permission
            val resolver = context.contentResolver
            // the copy from the last export goes first, so Downloads keeps one tasks.csv
            resolver.delete(
                MediaStore.Downloads.EXTERNAL_CONTENT_URI,
                "${MediaColumns.DISPLAY_NAME} = ?",
                arrayOf("tasks.csv")
            )
            val values = contentValuesOf(
                MediaColumns.DISPLAY_NAME to "tasks.csv",
                MediaColumns.MIME_TYPE to "text/csv"
            )
            val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
                ?: throw IOException("Downloads did not accept the file")
            // a missing stream is a failure too, so the user is never told it was saved
            val stream = resolver.openOutputStream(uri)
                ?: throw IOException("Could not open the file in Downloads")
            stream.use { it.write(csv.toByteArray()) }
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
