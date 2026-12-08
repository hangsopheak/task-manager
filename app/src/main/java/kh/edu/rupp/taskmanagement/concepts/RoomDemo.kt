package kh.edu.rupp.taskmanagement.concepts

import android.app.Application
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.room3.Dao
import androidx.room3.Database
import androidx.room3.Entity
import androidx.room3.Insert
import androidx.room3.PrimaryKey
import androidx.room3.Query
import androidx.room3.Room
import androidx.room3.RoomDatabase
import androidx.sqlite.driver.AndroidSQLiteDriver
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

@Entity(tableName = "notes")
data class NoteEntity(@PrimaryKey val id: Int, val text: String)

@Dao
interface NoteDao {
    @Insert suspend fun insert(note: NoteEntity)

    @Query("SELECT * FROM notes")
    fun observe(): Flow<List<NoteEntity>>
}

@Database(entities = [NoteEntity::class], version = 1)
abstract class NoteDatabase : RoomDatabase() {
    abstract fun noteDao(): NoteDao
}

class RoomDemoViewModel(app: Application) : AndroidViewModel(app) {
    // the Android driver is the one the Database Inspector can open
    private val db = Room.databaseBuilder(app, NoteDatabase::class.java, "notes.db")
        .setDriver(AndroidSQLiteDriver())
        .build()

    val notes = db.noteDao().observe()

    fun insert(id: Int) {
        viewModelScope.launch {
            db.noteDao().insert(NoteEntity(id, "Note $id"))
        }
    }
}

@Composable
fun RoomDemo(vm: RoomDemoViewModel = viewModel()) {
    // no one asks for the list again after an insert: Room sends the new one
    val notes by vm.notes.collectAsState(initial = emptyList())
    Column(Modifier.padding(16.dp)) {
        Button(onClick = { vm.insert(notes.size + 1) }) { Text("Insert") }
        for (note in notes) {
            Text("${note.id}: ${note.text}")
        }
    }
}
