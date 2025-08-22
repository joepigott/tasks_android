package com.example.taskscheduler

import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.scrollable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LargeTopAppBar
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarVisuals
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel

sealed class Screen(val route: String, val icon: Int, val label: String) {
    object Tasks : Screen("home", R.drawable.event_list_24px, "Tasks")
    object Completed : Screen("completed", R.drawable.done_all_24px, "Completed")
    object Settings : Screen("settings", R.drawable.settings_24px, "Settings")
}

data class SnackbarVisualsImpl(
    override val message: String,
    val isError: Boolean,
    override val actionLabel: String? = null,
    override val duration: SnackbarDuration = SnackbarDuration.Short,
    override val withDismissAction: Boolean = false
) : SnackbarVisuals

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TasksScreen(viewModel: TasksViewModel = hiltViewModel(), bottomBarPadding: PaddingValues) {
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(key1 = true) {
        viewModel.snackbarEvent.collect { event ->
            snackbarHostState.showSnackbar(
                SnackbarVisualsImpl(
                    message = event.message,
                    isError = event.isError,
                    duration = if (event.isError) SnackbarDuration.Long else SnackbarDuration.Short,
                    withDismissAction = event.isError
                )
            )
        }
    }

    val tasks by viewModel.tasks.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val activeID by viewModel.activeID.collectAsState()
    val status by viewModel.serverStatus.collectAsState()

    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()

    var showTitleDialog by remember { mutableStateOf(false) }
    var taskToEditTitle by remember { mutableStateOf<Task?>(null) }

    var showDeadlineDialogFlow by remember { mutableStateOf(false) }
    var taskToEditDeadline by remember { mutableStateOf<Task?>(null) }

    var showDurationDialog by remember { mutableStateOf(false) }
    var taskToEditDuration by remember { mutableStateOf<Task?>(null) }

    var showPriorityDialog by remember { mutableStateOf(false) }
    var taskToEditPriority by remember { mutableStateOf<Task?>(null) }

    var showAddTaskFlow by remember { mutableStateOf(false) }

    var showDeleteDialog by remember { mutableStateOf(false) }
    var taskToDelete by remember { mutableStateOf<Task?>(null) }

    Scaffold(
        modifier = Modifier
            .nestedScroll(scrollBehavior.nestedScrollConnection)
            .padding(bottom = bottomBarPadding.calculateBottomPadding()),
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState) { data ->
                val isError = (data.visuals as? SnackbarVisualsImpl)?.isError ?: false
                val containerColor: Color
                val color: Color
                if (isError) {
                    containerColor = MaterialTheme.colorScheme.errorContainer
                    color = MaterialTheme.colorScheme.onErrorContainer
                } else {
                    containerColor = MaterialTheme.colorScheme.surfaceContainer
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                }

                Snackbar(
                    snackbarData = data,
                    containerColor = containerColor,
                    contentColor = color,
                    dismissActionContentColor = color,
                    shape = MaterialTheme.shapes.small
                )
            }
        },
        topBar = {
            LargeTopAppBar(
                title = {
                    val color: Color
                    val indicatorText: String
                    when (status) {
                        true -> {
                            color = MaterialTheme.colorScheme.primary
                            indicatorText = "Scheduler Enabled"
                        }
                        false -> {
                            color = MaterialTheme.colorScheme.secondary
                            indicatorText = "Scheduler Disabled"
                        }
                        null -> {
                            color = MaterialTheme.colorScheme.error
                            indicatorText = "Server Offline"
                        }
                    }
                    ScreenTitleWithIndicator("Tasks", color, indicatorText, modifier = Modifier.padding(horizontal = 10.dp))
                },
                scrollBehavior = scrollBehavior,
                colors = TopAppBarDefaults.largeTopAppBarColors(),
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddTaskFlow = true },
            ) {
                Icon(
                    painterResource(R.drawable.add_24px),
                    contentDescription = "Add Task"
                )
            }
        }
    ) { innerPadding ->
        PullToRefreshBox(
            isRefreshing = isLoading,
            onRefresh = { viewModel.refreshTasks() },
            modifier = Modifier
                .fillMaxSize()
                .padding(
                    start = innerPadding.calculateStartPadding(LayoutDirection.Ltr),
                    top = innerPadding.calculateTopPadding(),
                    end = innerPadding.calculateEndPadding(LayoutDirection.Ltr),
                    bottom = 8.dp
                )
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 8.dp)
            ) {
                items(tasks) { task ->
                    TaskCard(
                        task,
                        task.id == activeID,
                        { taskToEditTitle = task; showTitleDialog = true },
                        { taskToEditDeadline = task; showDeadlineDialogFlow = true },
                        { taskToEditDuration = task; showDurationDialog = true },
                        { taskToEditPriority = task; showPriorityDialog = true },
                        { taskToDelete = task; showDeleteDialog = true },
                        { viewModel.completeTask(task) }
                    )
                }
            }
        }
    }

    if (showTitleDialog && taskToEditTitle != null) {
        EditTitleDialog(
            task = taskToEditTitle!!,
            onConfirm = { newTitle ->
                viewModel.updateTitle(taskToEditTitle!!.id, newTitle)
            },
            onDismiss = {
                showTitleDialog = false
                taskToEditTitle = null
            }
        )
    }

    if (showDeleteDialog && taskToDelete != null) {
        DeleteDialog(
            task = taskToDelete!!,
            onConfirm = { id ->
                viewModel.deleteTask(id)
            },
            onDismiss = {
                showDeleteDialog = false
                taskToDelete = null
            }
        )
    }

    if (showDeadlineDialogFlow && taskToEditDeadline != null) {
        EditDeadlineFlow(
            onFinished = { newDeadline ->
                viewModel.updateDeadline(taskToEditDeadline!!.id, newDeadline)
            },
            onDismiss = {
                showDeadlineDialogFlow = false
                taskToEditDeadline = null
            }
        )
    }

    if (showDurationDialog && taskToEditDuration != null) {
        DurationDialog(
            onNext = { duration ->
                viewModel.updateDuration(taskToEditDuration!!.id, duration)
                showDurationDialog = false
                taskToEditDuration = null
            },
            onDismiss = {
                showDurationDialog = false
                taskToEditDuration = null
            }
        )
    }

    if (showPriorityDialog && taskToEditPriority != null) {
        PriorityDialog(
            onConfirm = { priority ->
                viewModel.updatePriority(taskToEditPriority!!.id, priority)
                showPriorityDialog = false
                taskToEditPriority = null
            },
            onDismiss = {
                showPriorityDialog = false
                taskToEditPriority = null
            }
        )
    }

    if (showAddTaskFlow) {
        AddTaskFlow(
            onTaskAdded = { newTask ->
                viewModel.addTask(newTask)
                showAddTaskFlow = false
            },
            onDismiss = { showAddTaskFlow = false }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CompletedScreen(viewModel: TasksViewModel = hiltViewModel(), bottomBarPadding: PaddingValues) {
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(key1 = true) {
        viewModel.snackbarEvent.collect { event ->
            snackbarHostState.showSnackbar(
                SnackbarVisualsImpl(
                    message = event.message,
                    isError = event.isError,
                    duration = if (event.isError) SnackbarDuration.Long else SnackbarDuration.Short,
                    withDismissAction = event.isError
                )
            )
        }
    }

    val tasks by viewModel.completed.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val status by viewModel.serverStatus.collectAsState()

    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()

    var showDeleteDialog by remember { mutableStateOf(false) }
    var taskToDelete by remember { mutableStateOf<Task?>(null) }

    Scaffold(
        modifier = Modifier
            .nestedScroll(scrollBehavior.nestedScrollConnection)
            .padding(bottom = bottomBarPadding.calculateBottomPadding()),
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState) { data ->
                val isError = (data.visuals as? SnackbarVisualsImpl)?.isError ?: false
                val containerColor: Color
                val color: Color
                if (isError) {
                    containerColor = MaterialTheme.colorScheme.errorContainer
                    color = MaterialTheme.colorScheme.onErrorContainer
                } else {
                    containerColor = MaterialTheme.colorScheme.surfaceContainer
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                }

                Snackbar(
                    snackbarData = data,
                    containerColor = containerColor,
                    contentColor = color,
                    dismissActionContentColor = color,
                    shape = MaterialTheme.shapes.small
                )
            }
        },
        topBar = {
            LargeTopAppBar(
                title = {
                    val color: Color
                    val indicatorText: String
                    when (status) {
                        true -> {
                            color = MaterialTheme.colorScheme.primary
                            indicatorText = "Scheduler Enabled"
                        }
                        false -> {
                            color = MaterialTheme.colorScheme.tertiary
                            indicatorText = "Scheduler Disabled"
                        }
                        null -> {
                            color = MaterialTheme.colorScheme.error
                            indicatorText = "Server Offline"
                        }
                    }
                    ScreenTitleWithIndicator("Completed", color, indicatorText, modifier = Modifier.padding(horizontal = 10.dp))
                },
                scrollBehavior = scrollBehavior,
                windowInsets = TopAppBarDefaults.windowInsets,
                colors = TopAppBarDefaults.largeTopAppBarColors()
            )
        }
    ) { innerPadding ->
        PullToRefreshBox(
            isRefreshing = isLoading,
            onRefresh = { viewModel.refreshTasks() },
            modifier = Modifier
                .fillMaxSize()
                .padding(
                    start = innerPadding.calculateStartPadding(LayoutDirection.Ltr),
                    top = innerPadding.calculateTopPadding(),
                    end = innerPadding.calculateEndPadding(LayoutDirection.Ltr),
                    bottom = 8.dp
                )
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 8.dp)
            ) {
                items(tasks) { task ->
                    CompletedTaskCard(task, { viewModel.deleteCompleted(task.id) })
                }
            }
        }
    }

    if (showDeleteDialog && taskToDelete != null) {
        DeleteDialog(
            task = taskToDelete!!,
            onConfirm = { id ->
                viewModel.deleteCompleted(id)
            },
            onDismiss = {
                showDeleteDialog = false
                taskToDelete = null
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(viewModel: SettingsViewModel = hiltViewModel(), tasksViewModel: TasksViewModel = hiltViewModel(), bottomBarPadding: PaddingValues) {
    val snackbarHostState = remember { SnackbarHostState() }
    val scrollState = rememberScrollState()

    LaunchedEffect(key1 = true) {
        tasksViewModel.snackbarEvent.collect { event ->
            snackbarHostState.showSnackbar(
                SnackbarVisualsImpl(
                    message = event.message,
                    isError = event.isError,
                    duration = if (event.isError) SnackbarDuration.Long else SnackbarDuration.Short,
                    withDismissAction = event.isError
                )
            )
        }
    }

    val currentUrl by viewModel.serverUrl.collectAsState()
    var textUrl by remember { mutableStateOf(currentUrl) }

    val status by tasksViewModel.serverStatus.collectAsState()
    val priority by tasksViewModel.priority.collectAsState()

    LaunchedEffect(currentUrl) {
        textUrl = currentUrl
    }

    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()

    Scaffold(
        modifier = Modifier
            .nestedScroll(scrollBehavior.nestedScrollConnection)
            .padding(bottom = bottomBarPadding.calculateBottomPadding()),
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState) { data ->
                val isError = (data.visuals as? SnackbarVisualsImpl)?.isError ?: false
                val containerColor: Color
                val color: Color
                if (isError) {
                    containerColor = MaterialTheme.colorScheme.errorContainer
                    color = MaterialTheme.colorScheme.onErrorContainer
                } else {
                    containerColor = MaterialTheme.colorScheme.surfaceContainer
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                }

                Snackbar(
                    snackbarData = data,
                    containerColor = containerColor,
                    contentColor = color,
                    dismissActionContentColor = color,
                    shape = MaterialTheme.shapes.small
                )
            }
        },
        topBar = {
            LargeTopAppBar(
                title = {
                    val color: Color
                    val indicatorText: String
                    when (status) {
                        true -> {
                            color = MaterialTheme.colorScheme.primary
                            indicatorText = "Scheduler Enabled"
                        }
                        false -> {
                            color = MaterialTheme.colorScheme.tertiary
                            indicatorText = "Scheduler Disabled"
                        }
                        null -> {
                            color = MaterialTheme.colorScheme.error
                            indicatorText = "Server Offline"
                        }
                    }
                    ScreenTitleWithIndicator("Settings", color, indicatorText, modifier = Modifier.padding(horizontal = 10.dp))
                },
                scrollBehavior = scrollBehavior,
                windowInsets = TopAppBarDefaults.windowInsets,
                colors = TopAppBarDefaults.largeTopAppBarColors(),
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(
                    start = innerPadding.calculateStartPadding(LayoutDirection.Ltr) + 24.dp,
                    top = innerPadding.calculateTopPadding() + 24.dp,
                    end = innerPadding.calculateEndPadding(LayoutDirection.Ltr) + 24.dp,
                    bottom = 8.dp
                )
                .scrollable(scrollState, orientation = Orientation.Vertical),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            Text("Scheduler", style = MaterialTheme.typography.titleMedium)

            Row(
                modifier = Modifier
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Enabled")
                Switch(
                    checked = if (status != null) status!! else false,
                    enabled = status != null,
                    onCheckedChange = { tasksViewModel.setStatus(!status!!) },
                    colors = SwitchDefaults.colors(),
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Priority")

                PriorityDropdownSelector(
                    items = listOf(PriorityAlgorithm.FIFO, PriorityAlgorithm.Deadline,
                        PriorityAlgorithm.Shortest, PriorityAlgorithm.Longest, PriorityAlgorithm.Lowest,
                        PriorityAlgorithm.Highest, PriorityAlgorithm.ShortestUrgency(1, 1)),
                    value = priority,
                    onSelected = { priority ->
                        tasksViewModel.setPriorityAlgorithm(priority)
                    }
                )
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

            Text("Server", style = MaterialTheme.typography.titleMedium)

            val focusManager = LocalFocusManager.current
            val keyboardManager = LocalSoftwareKeyboardController.current
            OutlinedTextField(
                value = textUrl ?: "",
                onValueChange = { textUrl = it },
                label = { Text("Server URL") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Uri,
                    imeAction = ImeAction.Done
                ),
                keyboardActions = KeyboardActions(
                    onDone = {
                        textUrl?.let { viewModel.setUrl(it) }
                        tasksViewModel.refreshTasks()
                        keyboardManager?.hide()
                        focusManager.clearFocus()
                    }
                )
            )

            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

            Text("Other", style = MaterialTheme.typography.titleMedium)

            ExternalLinkButton("https://buymeacoffee.com/joepigott") {
                Icon(
                    painterResource(R.drawable.coffee_24px),
                    contentDescription = "Coffee",
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text("Buy me a coffee!")
            }
        }
    }
}