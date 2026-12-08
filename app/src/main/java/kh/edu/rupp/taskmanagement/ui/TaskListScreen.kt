package kh.edu.rupp.taskmanagement.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import kh.edu.rupp.taskmanagement.R
import kh.edu.rupp.taskmanagement.model.Task
import kh.edu.rupp.taskmanagement.ui.components.EmptyView
import kh.edu.rupp.taskmanagement.ui.components.ErrorView
import kh.edu.rupp.taskmanagement.ui.components.FilterChipRow
import kh.edu.rupp.taskmanagement.ui.components.LoadingView
import kh.edu.rupp.taskmanagement.ui.components.MessageBar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskListScreen(
    uiState: TaskUiState,
    onRetry: () -> Unit,
    onToggle: (Task) -> Unit,
    onAdd: () -> Unit,
    onTaskClick: (String) -> Unit,
    onRefresh: () -> Unit,
    refreshing: Boolean,
    onOpenSettings: () -> Unit,
    message: Int?,
    onMessageShown: () -> Unit,
    modifier: Modifier = Modifier
) {
    // kept above the when, so the filter and the scroll position survive the spinner
    var selectedFilter by rememberSaveable { mutableStateOf(TaskFilter.ALL) }
    val listState = rememberLazyListState()
    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.app_name)) },
                actions = {
                    TextButton(onClick = onRefresh) {
                        Text(stringResource(R.string.refresh))
                    }
                    // Settings is opened once in a while, so it gets a gear, not a tab
                    IconButton(onClick = onOpenSettings) {
                        Icon(
                            painterResource(R.drawable.ic_settings),
                            contentDescription = stringResource(R.string.settings_title)
                        )
                    }
                }
            )
        },
        // in the scaffold's own slot, so the scaffold moves it out of the way of the message
        floatingActionButton = {
            // a task can be added to a list or to an empty one, but not before the list has come
            if (uiState is TaskUiState.Success || uiState is TaskUiState.Empty) {
                FloatingActionButton(
                    onClick = onAdd,
                    containerColor = MaterialTheme.colorScheme.secondaryContainer
                ) {
                    Text("+", style = MaterialTheme.typography.headlineSmall)
                }
            }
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
                TaskUiState.Empty -> EmptyView()
                is TaskUiState.Success -> TaskListContent(
                    tasks = uiState.tasks,
                    selectedFilter = selectedFilter,
                    onSelectFilter = { selectedFilter = it },
                    listState = listState,
                    onToggle = onToggle,
                    onTaskClick = onTaskClick
                )
            }
            // the list stays on screen while the server answers, so a thin bar shows the wait
            if (refreshing && uiState !is TaskUiState.Loading) {
                LinearProgressIndicator(Modifier.fillMaxWidth().align(Alignment.TopCenter))
            }
        }
    }
}

@Composable
private fun TaskListContent(
    tasks: List<Task>,
    selectedFilter: TaskFilter,
    onSelectFilter: (TaskFilter) -> Unit,
    listState: LazyListState,
    onToggle: (Task) -> Unit,
    onTaskClick: (String) -> Unit
) {
    // the counts and the visible rows are worked out from the list, never stored beside it
    val doneCount = tasks.count { it.isDone }
    val filterCounts = mapOf(
        TaskFilter.ALL to tasks.size,
        TaskFilter.ACTIVE to tasks.size - doneCount,
        TaskFilter.DONE to doneCount
    )
    val visibleTasks = when (selectedFilter) {
        TaskFilter.ALL -> tasks
        TaskFilter.ACTIVE -> tasks.filter { !it.isDone }
        TaskFilter.DONE -> tasks.filter { it.isDone }
    }
    // the list changes on every tick, but this answer flips only at the last one
    val allDone by remember(tasks) {
        derivedStateOf { tasks.isNotEmpty() && tasks.all { it.isDone } }
    }
    Column(Modifier.fillMaxSize()) {
        Text(
            stringResource(R.string.tasks_done_count, doneCount, tasks.size),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(
                horizontal = dimensionResource(R.dimen.list_padding),
                vertical = dimensionResource(R.dimen.list_spacing)
            )
        )
        // a bouncy pop makes finishing the list feel like an achievement, and the list moves
        // down smoothly instead of jumping
        AnimatedVisibility(
            visible = allDone,
            enter = expandVertically(tween(ALL_DONE_MILLIS)) +
                fadeIn(tween(ALL_DONE_MILLIS)) +
                scaleIn(
                    initialScale = 0.2f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioHighBouncy,
                        stiffness = Spring.StiffnessLow
                    )
                ),
            exit = shrinkVertically() + fadeOut()
        ) {
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer,
                shape = MaterialTheme.shapes.extraLarge,
                modifier = Modifier.padding(horizontal = dimensionResource(R.dimen.list_padding))
            ) {
                Text(
                    stringResource(R.string.tasks_all_done),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.padding(
                        horizontal = dimensionResource(R.dimen.card_padding_horizontal),
                        vertical = dimensionResource(R.dimen.card_padding_vertical)
                    )
                )
            }
        }
        FilterChipRow(
            selected = selectedFilter,
            counts = filterCounts,
            onSelect = onSelectFilter
        )
        LazyColumn(
            modifier = Modifier.weight(1f),
            state = listState,
            contentPadding = PaddingValues(dimensionResource(R.dimen.list_padding)),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.list_spacing))
        ) {
            items(visibleTasks) { task ->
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

private const val ALL_DONE_MILLIS = 500