package kh.edu.rupp.taskmanagement.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import kh.edu.rupp.taskmanagement.R
import kh.edu.rupp.taskmanagement.model.Task
import kh.edu.rupp.taskmanagement.ui.components.ErrorView
import kh.edu.rupp.taskmanagement.ui.components.LoadingView
import kh.edu.rupp.taskmanagement.ui.components.MessageBar
import kh.edu.rupp.taskmanagement.ui.components.MonthGrid
import java.time.LocalDate
import java.time.YearMonth

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalendarScreen(
    uiState: TaskUiState,
    onRetry: () -> Unit,
    onToggle: (Task) -> Unit,
    onTaskClick: (String) -> Unit,
    message: Int?,
    onMessageShown: () -> Unit,
    modifier: Modifier = Modifier
) {
    // kept above the when, so the chosen month and day survive the spinner
    var shownMonth by rememberSaveable { mutableStateOf<YearMonth?>(null) }
    var selectedDay by rememberSaveable { mutableStateOf<LocalDate?>(null) }
    // no tasks is still an answer, so the month shows with no dots
    val tasks = if (uiState is TaskUiState.Success) uiState.tasks else emptyList()
    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(title = { Text(stringResource(R.string.calendar_title)) })
        },
        snackbarHost = { MessageBar(message, onDismiss = onMessageShown) }
    ) { innerPadding ->
        Box(
            Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (uiState) {
                TaskUiState.Loading -> LoadingView()
                is TaskUiState.Error -> ErrorView(uiState.message, onRetry)
                TaskUiState.Empty, is TaskUiState.Success -> CalendarContent(
                    tasks = tasks,
                    shownMonth = shownMonth,
                    selectedDay = selectedDay,
                    onShowMonth = { shownMonth = it },
                    onSelectDay = { selectedDay = it },
                    onToggle = onToggle,
                    onTaskClick = onTaskClick
                )
            }
        }
    }
}

@Composable
private fun CalendarContent(
    tasks: List<Task>,
    shownMonth: YearMonth?,
    selectedDay: LocalDate?,
    onShowMonth: (YearMonth) -> Unit,
    onSelectDay: (LocalDate) -> Unit,
    onToggle: (Task) -> Unit,
    onTaskClick: (String) -> Unit
) {
    // open on the earliest due date, never on today, so the fixed sample data is always in view
    val firstDue = tasks.minOfOrNull { it.dueDate } ?: LocalDate.of(2025, 9, 1)
    val month = shownMonth ?: YearMonth.from(firstDue)
    val day = selectedDay ?: firstDue
    // worked out from the one list on every recomposition, never stored beside it
    val markedDays = tasks.map { it.dueDate }.toSet()
    val dayTasks = tasks.filter { it.dueDate == day }
    Column(Modifier.fillMaxSize()) {
        MonthGrid(
            month = month,
            selected = day,
            markedDays = markedDays,
            onPrevious = { onShowMonth(month.minusMonths(1)) },
            onNext = { onShowMonth(month.plusMonths(1)) },
            onSelect = onSelectDay,
            modifier = Modifier.padding(horizontal = 8.dp)
        )
        Text(
            dueDateText(day).uppercase(),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(start = 16.dp, top = 16.dp, end = 16.dp)
        )
        if (dayTasks.isEmpty()) {
            Text(
                stringResource(R.string.calendar_nothing_due),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(16.dp)
            )
        }
        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(dayTasks) { task ->
                TaskItem(
                    task = task,
                    isDone = task.isDone,
                    onToggle = { onToggle(task) },
                    onClick = { onTaskClick(task.id) }
                )
            }
        }
    }
}
