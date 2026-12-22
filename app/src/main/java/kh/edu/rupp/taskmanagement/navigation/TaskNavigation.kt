package kh.edu.rupp.taskmanagement.navigation

import androidx.compose.animation.AnimatedContentTransitionScope.SlideDirection
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.material3.adaptive.navigation.BackNavigationBehavior
import androidx.compose.material3.adaptive.navigation3.ListDetailSceneStrategy
import androidx.compose.material3.adaptive.navigation3.rememberListDetailSceneStrategy
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.unit.dp
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation3.ui.NavDisplay
import kh.edu.rupp.taskmanagement.ui.AppScaffold
import kh.edu.rupp.taskmanagement.ui.CalendarScreen
import kh.edu.rupp.taskmanagement.ui.LoginScreen
import kh.edu.rupp.taskmanagement.ui.LoginUiState
import kh.edu.rupp.taskmanagement.ui.LoginViewModel
import kh.edu.rupp.taskmanagement.ui.NoTaskOpen
import kh.edu.rupp.taskmanagement.ui.SettingsScreen
import kh.edu.rupp.taskmanagement.ui.StatsScreen
import kh.edu.rupp.taskmanagement.ui.TaskDetailScreen
import kh.edu.rupp.taskmanagement.ui.TaskFormScreen
import kh.edu.rupp.taskmanagement.ui.TaskGoneScreen
import kh.edu.rupp.taskmanagement.ui.TaskListScreen
import kh.edu.rupp.taskmanagement.ui.TaskUiState
import kh.edu.rupp.taskmanagement.ui.TaskViewModel
import kh.edu.rupp.taskmanagement.ui.components.ErrorView
import kh.edu.rupp.taskmanagement.ui.components.LoadingView

@OptIn(ExperimentalMaterial3AdaptiveApi::class)
@Composable
fun TaskNavigation(taskToOpen: String?, onTaskOpened: () -> Unit) {
    // one for the whole activity, so every entry reads the same list and it outlives a rotation
    val taskViewModel: TaskViewModel = viewModel()
    val loginViewModel: LoginViewModel = viewModel()
    // the first key counts only once: after a rotation the saved stack wins
    val firstKey = if (loginViewModel.isSignedIn) TaskList else Login
    // saved across a rotation, because every key on it is @Serializable
    val backStack = rememberNavBackStack(firstKey)
    // the move happens once, when Firebase says yes, and only from the login screen
    LaunchedEffect(loginViewModel.uiState) {
        if (loginViewModel.uiState == LoginUiState.SignedIn && backStack.lastOrNull() == Login) {
            signIn(backStack)
        }
    }
    // a tapped reminder asks for one task, and the id is cleared so the same reminder can ask again
    LaunchedEffect(taskToOpen) {
        if (taskToOpen != null) {
            // with nobody signed in there is no list to open a task from
            if (Login !in backStack) openTask(backStack, taskToOpen)
            onTaskOpened()
        }
    }
    // on a wide window it shows a list entry and a detail entry side by side as one scene
    val listDetail = rememberListDetailSceneStrategy<NavKey>(
        // Back closes the open task, the same as Up, instead of leaving both panes at once
        backNavigationBehavior = BackNavigationBehavior.PopUntilContentChange
    )
    NavDisplay(
        backStack = backStack,
        onBack = { backStack.removeLastOrNull() },
        sceneStrategies = listOf(listDetail),
        // switching tabs is not a step forward, so a tab only fades
        transitionSpec = { fadeIn(tween(FADE_MILLIS)) togetherWith fadeOut(tween(FADE_MILLIS)) },
        popTransitionSpec = { fadeIn(tween(FADE_MILLIS)) togetherWith fadeOut(tween(FADE_MILLIS)) },
        entryProvider = entryProvider {
            entry<Login> {
                LoginScreen(
                    uiState = loginViewModel.uiState,
                    onSignIn = { email, password -> loginViewModel.signIn(email, password) },
                    onCreateAccount = { email, password -> loginViewModel.createAccount(email, password) }
                )
            }
            // the three tabs draw their screen inside AppScaffold, so only they show the bar
            entry<TaskList>(metadata = LIST_PANE) {
                AppScaffold(TopLevelDestination.TASKS, onSelectTab = { selectTab(backStack, it) }) {
                    TaskListScreen(
                        uiState = taskViewModel.uiState,
                        onRetry = { taskViewModel.refresh() },
                        onToggle = { taskViewModel.toggle(it) },
                        onAdd = { backStack.add(AddTask) },
                        onRefresh = { taskViewModel.refresh() },
                        refreshing = taskViewModel.refreshing,
                        onTaskClick = { taskId -> openTask(backStack, taskId) },
                        onOpenSettings = { backStack.add(Settings) },
                        // only the screen on top shows the message, so two panes never show it twice
                        message = if (backStack.lastOrNull() == TaskList) taskViewModel.message else null,
                        onMessageShown = { taskViewModel.messageShown() }
                    )
                }
            }
            entry<TaskDetail>(metadata = CHILD_SLIDE + ListDetailSceneStrategy.detailPane()) { key ->
                val state = taskViewModel.uiState
                val task = taskViewModel.find(key.taskId)
                if (state is TaskUiState.Loading) {
                    LoadingView()
                } else if (state is TaskUiState.Error) {
                    ErrorView(state.message, onRetry = { taskViewModel.refresh() })
                } else if (task != null) {
                    TaskDetailScreen(
                        task = task,
                        onToggle = { taskViewModel.toggle(task) },
                        onBack = { backStack.removeLastOrNull() },
                        onEdit = { backStack.add(EditTask(task.id)) },
                        onDelete = {
                            taskViewModel.delete(task)
                            backStack.removeLastOrNull()
                        },
                        remindersEnabled = taskViewModel.remindersEnabled,
                        message = if (backStack.lastOrNull() == key) taskViewModel.message else null,
                        onMessageShown = { taskViewModel.messageShown() }
                    )
                } else if (key in backStack) {
                    // the key is saved for good and the list is not, so it can outlive its task
                    TaskGoneScreen(onBack = { backStack.removeLastOrNull() })
                }
                // after a delete the key has left the stack as well, so the screen slides away empty
            }
            // the day's tasks are a list too, so a task opened here gets the same right pane
            entry<Calendar>(metadata = LIST_PANE) {
                AppScaffold(TopLevelDestination.CALENDAR, onSelectTab = { selectTab(backStack, it) }) {
                    CalendarScreen(
                        uiState = taskViewModel.uiState,
                        onRetry = { taskViewModel.refresh() },
                        onToggle = { taskViewModel.toggle(it) },
                        onTaskClick = { taskId -> openTask(backStack, taskId) },
                        // a task opened from here comes back here after a delete
                        message = if (backStack.lastOrNull() == Calendar) taskViewModel.message else null,
                        onMessageShown = { taskViewModel.messageShown() }
                    )
                }
            }
            entry<Stats> {
                AppScaffold(TopLevelDestination.STATS, onSelectTab = { selectTab(backStack, it) }) {
                    StatsScreen(taskViewModel.uiState, onRetry = { taskViewModel.refresh() })
                }
            }
            // a child of Tasks, not a tab: it is not drawn in AppScaffold, so it covers the bar
            entry<Settings>(metadata = CHILD_SLIDE) {
                SettingsScreen(
                    email = loginViewModel.email,
                    remindersEnabled = taskViewModel.remindersEnabled,
                    onRemindersEnabledChange = { taskViewModel.changeRemindersEnabled(it) },
                    sortOrder = taskViewModel.sortOrder,
                    onSortOrderChange = { taskViewModel.changeSortOrder(it) },
                    themeChoice = taskViewModel.themeChoice,
                    onThemeChoiceChange = { taskViewModel.changeThemeChoice(it) },
                    onExport = { taskViewModel.exportTasks() },
                    message = if (backStack.lastOrNull() == Settings) taskViewModel.message else null,
                    onMessageShown = { taskViewModel.messageShown() },
                    onSignOut = {
                        loginViewModel.signOut()
                        // two calls in one click, so the display never sees an empty stack
                        backStack.clear()
                        backStack.add(Login)
                    },
                    onBack = { backStack.removeLastOrNull() }
                )
            }
            // the form is a child too, with no pane of its own, so it covers the whole window
            entry<AddTask>(metadata = CHILD_SLIDE) { key ->
                val state = taskViewModel.uiState
                if (state is TaskUiState.Loading) {
                    LoadingView()
                } else if (state is TaskUiState.Error) {
                    ErrorView(state.message, onRetry = { taskViewModel.refresh() })
                } else {
                    TaskFormScreen(
                        task = null,
                        otherTitles = taskViewModel.currentTasks().map { it.title },
                        // a second tap can land while the form slides out, so only the form on top may close
                        onBack = { if (backStack.lastOrNull() == key) backStack.removeLastOrNull() },
                        onSave = { title, description, dueDate, priority ->
                            if (backStack.lastOrNull() == key) {
                                taskViewModel.save(null, title, description, dueDate, priority)
                                // the same call as Back, so Back from the list never opens the form again
                                backStack.removeLastOrNull()
                            }
                        }
                    )
                }
            }
            entry<EditTask>(metadata = CHILD_SLIDE) { key ->
                val state = taskViewModel.uiState
                val task = taskViewModel.find(key.taskId)
                if (state is TaskUiState.Loading) {
                    LoadingView()
                } else if (state is TaskUiState.Error) {
                    ErrorView(state.message, onRetry = { taskViewModel.refresh() })
                } else if (task != null) {
                    // the task being edited keeps its own title, so leave it out of the list
                    TaskFormScreen(
                        task = task,
                        otherTitles = taskViewModel.currentTasks()
                            .filter { it.id != task.id }
                            .map { it.title },
                        onBack = { if (backStack.lastOrNull() == key) backStack.removeLastOrNull() },
                        onSave = { title, description, dueDate, priority ->
                            if (backStack.lastOrNull() == key) {
                                taskViewModel.save(task.id, title, description, dueDate, priority)
                                backStack.removeLastOrNull()
                            }
                        }
                    )
                } else {
                    TaskGoneScreen(onBack = { backStack.removeLastOrNull() })
                }
            }
        }
    )
}

// Tasks stays at the bottom with the chosen tab on top, so Back from any tab lands on Tasks
private fun selectTab(backStack: NavBackStack<NavKey>, tab: TopLevelDestination) {
    backStack.retainAll { it == TaskList }
    if (tab.key != TaskList) {
        backStack.add(tab.key)
    }
}

// one open task at a time, so a wide window never hides a pile of them behind the one on screen
private fun openTask(backStack: NavBackStack<NavKey>, taskId: String) {
    backStack.removeAll { it is TaskDetail }
    backStack.add(TaskDetail(taskId))
}

// the login screen leaves the stack for good, so Back from Tasks leaves the app
private fun signIn(backStack: NavBackStack<NavKey>) {
    // two calls in one click, so the display never sees an empty stack
    backStack.clear()
    backStack.add(TaskList)
}

private const val FADE_MILLIS = 400
private const val SLIDE_MILLIS = 500

// the screen on top decides the motion both ways: in from the side, and out the way it came
private val CHILD_SLIDE =
    NavDisplay.transitionSpec {
        slideIntoContainer(SlideDirection.Start, tween(SLIDE_MILLIS)) togetherWith
            slideOutOfContainer(SlideDirection.Start, tween(SLIDE_MILLIS))
    } + NavDisplay.popTransitionSpec {
        slideIntoContainer(SlideDirection.End, tween(SLIDE_MILLIS)) togetherWith
            slideOutOfContainer(SlideDirection.End, tween(SLIDE_MILLIS))
    } + NavDisplay.predictivePopTransitionSpec {
        slideIntoContainer(SlideDirection.End, tween(SLIDE_MILLIS)) togetherWith
            slideOutOfContainer(SlideDirection.End, tween(SLIDE_MILLIS))
    }

// room for the rail and a phone-width list, because the rail is drawn inside the tab screen
@OptIn(ExperimentalMaterial3AdaptiveApi::class)
private val LIST_PANE =
    ListDetailSceneStrategy.listPane(detailPlaceholder = { NoTaskOpen() }) +
        ListDetailSceneStrategy.preferredPaneSize(width = 440.dp)
