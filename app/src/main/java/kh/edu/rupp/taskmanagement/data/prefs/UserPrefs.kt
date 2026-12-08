package kh.edu.rupp.taskmanagement.data.prefs

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kh.edu.rupp.taskmanagement.ui.ThemeChoice
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

// declared once for the whole app: two DataStores on the same file crash at run time
private val Context.dataStore by preferencesDataStore(name = "user_prefs")

private val THEME = stringPreferencesKey("theme")

class UserPrefs(private val context: Context) {
    // the value after ?: is the one on first launch, before anything was saved
    val themeChoice: Flow<ThemeChoice> = context.dataStore.data
        .map { ThemeChoice.valueOf(it[THEME] ?: ThemeChoice.SYSTEM.name) }

    suspend fun setThemeChoice(choice: ThemeChoice) {
        context.dataStore.edit { it[THEME] = choice.name }
    }
}
