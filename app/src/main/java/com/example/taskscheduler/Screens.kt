package com.example.taskscheduler

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LargeTopAppBar
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TooltipBox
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusManager
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.ModifierLocalBeyondBoundsLayout
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TasksScreen(viewModel: TasksViewModel = hiltViewModel(), bottomBarPadding: PaddingValues) {
    val tasks by viewModel.tasks.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val activeID by viewModel.activeID.collectAsState()
    val status by viewModel.serverStatus.collectAsState()

    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()

    Scaffold(
        modifier = Modifier
            .nestedScroll(scrollBehavior.nestedScrollConnection)
            .padding(bottom = bottomBarPadding.calculateBottomPadding()),
        topBar = {
            LargeTopAppBar(
                title = {
                    val color: Color
                    val indicatorText: String
                    when (status) {
                        ServerStatus.Enabled -> {
                            color = MaterialTheme.colorScheme.primary
                            indicatorText = "Scheduler Enabled"
                        }
                        ServerStatus.Disabled -> {
                            color = MaterialTheme.colorScheme.tertiary
                            indicatorText = "Scheduler Disabled"
                        }
                        ServerStatus.Offline -> {
                            color = MaterialTheme.colorScheme.error
                            indicatorText = "Server Offline"
                        }
                        ServerStatus.Loading -> {
                            color = MaterialTheme.colorScheme.outline
                            indicatorText = "Connecting..."
                        }
                    }
                    ScreenTitleWithIndicator("Tasks", color, indicatorText, modifier = Modifier.padding(horizontal = 24.dp))
                },
                scrollBehavior = scrollBehavior,
                windowInsets = TopAppBarDefaults.windowInsets,
                colors = TopAppBarDefaults.largeTopAppBarColors(),
                modifier = Modifier.padding(horizontal = 0.dp)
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
                    bottom = 0.dp
                )
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize()
            ) {
                items(tasks) { task ->
                    TaskCard(
                        task,
                        task.id == activeID,
                        {}, {}, {}, {}
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CompletedScreen(viewModel: TasksViewModel = hiltViewModel(), bottomBarPadding: PaddingValues) {
    val tasks by viewModel.completed.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val status by viewModel.serverStatus.collectAsState()

    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()

    Scaffold(
        modifier = Modifier
            .nestedScroll(scrollBehavior.nestedScrollConnection)
            .padding(bottom = bottomBarPadding.calculateBottomPadding()),
        topBar = {
            LargeTopAppBar(
                title = {
                    val color: Color
                    val indicatorText: String
                    when (status) {
                        ServerStatus.Enabled -> {
                            color = MaterialTheme.colorScheme.primary
                            indicatorText = "Scheduler Enabled"
                        }
                        ServerStatus.Disabled -> {
                            color = MaterialTheme.colorScheme.tertiary
                            indicatorText = "Scheduler Disabled"
                        }
                        ServerStatus.Offline -> {
                            color = MaterialTheme.colorScheme.error
                            indicatorText = "Server Offline"
                        }
                        ServerStatus.Loading -> {
                            color = MaterialTheme.colorScheme.outline
                            indicatorText = "Connecting..."
                        }
                    }
                    ScreenTitleWithIndicator("Completed", color, indicatorText, modifier = Modifier.padding(horizontal = 24.dp))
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
                    bottom = 0.dp
                )
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize()
            ) {
                items(tasks) { task ->
                    CompletedTaskCard(task)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(viewModel: SettingsViewModel = hiltViewModel(), tasksViewModel: TasksViewModel = hiltViewModel(), bottomBarPadding: PaddingValues) {
    val currentUrl by viewModel.serverUrl.collectAsState()
    var textUrl by remember { mutableStateOf(currentUrl) }
    val status by tasksViewModel.serverStatus.collectAsState()

    LaunchedEffect(currentUrl) {
        textUrl = currentUrl
    }

    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()

    Scaffold(
        modifier = Modifier
            .nestedScroll(scrollBehavior.nestedScrollConnection)
            .padding(bottom = bottomBarPadding.calculateBottomPadding()),
        topBar = {
            LargeTopAppBar(
                title = {
                    val color: Color
                    val indicatorText: String
                    when (status) {
                        ServerStatus.Enabled -> {
                            color = MaterialTheme.colorScheme.primary
                            indicatorText = "Scheduler Enabled"
                        }
                        ServerStatus.Disabled -> {
                            color = MaterialTheme.colorScheme.tertiary
                            indicatorText = "Scheduler Disabled"
                        }
                        ServerStatus.Offline -> {
                            color = MaterialTheme.colorScheme.error
                            indicatorText = "Server Offline"
                        }
                        ServerStatus.Loading -> {
                            color = MaterialTheme.colorScheme.outline
                            indicatorText = "Connecting..."
                        }
                    }
                    ScreenTitleWithIndicator("Settings", color, indicatorText, modifier = Modifier.padding(horizontal = 24.dp))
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
                .padding(innerPadding)
        ) {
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
        }
    }
}