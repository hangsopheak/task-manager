package kh.edu.rupp.taskmanagement.data.local

import androidx.room3.ColumnTypeConverter
import java.time.LocalDate

// SQLite has no date type, so the date is stored as text, the same text the server sends
class Converters {
    @ColumnTypeConverter
    fun fromDate(date: LocalDate): String = date.toString()

    @ColumnTypeConverter
    fun toDate(text: String): LocalDate = LocalDate.parse(text)
}
