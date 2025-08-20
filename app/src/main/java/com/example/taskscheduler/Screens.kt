package com.example.taskscheduler

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LargeTopAppBar
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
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

    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()

    Scaffold(
        modifier = Modifier
            .nestedScroll(scrollBehavior.nestedScrollConnection)
            .padding(bottom = bottomBarPadding.calculateBottomPadding()),
        topBar = {
            LargeTopAppBar(
                title = { Text("Tasks") },
                scrollBehavior = scrollBehavior,
                windowInsets = TopAppBarDefaults.windowInsets,
                colors = TopAppBarDefaults.largeTopAppBarColors()
            )
        }
    ) { innerPadding ->
        if (isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.surfaceContainer
                )
            }
        } else if (tasks.isEmpty()) {
            Text("no tasks")
        } else {
            LazyColumn(
                modifier = Modifier.padding(innerPadding)
            ) {
                items(tasks) { task ->
                    TaskCard(
                        task,
                        task.id == activeID,
                        {}, {}, {}, {},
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
    val activeID by viewModel.activeID.collectAsState()

    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()

    Scaffold(
        modifier = Modifier
            .nestedScroll(scrollBehavior.nestedScrollConnection)
            .padding(bottom = bottomBarPadding.calculateBottomPadding()),
        topBar = {
            LargeTopAppBar(
                title = { Text("Completed") },
                scrollBehavior = scrollBehavior,
                windowInsets = TopAppBarDefaults.windowInsets,
                colors = TopAppBarDefaults.largeTopAppBarColors()
            )
        }
    ) { innerPadding ->
        if (isLoading) {
            Text("loading")
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.surfaceContainer
                )
            }
        } else if (tasks.isEmpty()) {
            Text("no tasks")
        } else {
            Text("tasks")
            LazyColumn(
                modifier = Modifier.padding(innerPadding)
            ) {
                items(tasks) { task ->
                    TaskCard(
                        task,
                        task.id == activeID,
                        {}, {}, {}, {},
                    )
                }
            }
        }
    }
}

@Composable
fun SettingsScreen(viewModel: SettingsViewModel = hiltViewModel(), bottomBarPadding: PaddingValues) {

}