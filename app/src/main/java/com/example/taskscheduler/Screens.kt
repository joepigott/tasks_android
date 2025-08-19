package com.example.taskscheduler

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.res.painterResource
import androidx.hilt.navigation.compose.hiltViewModel

sealed class Screen(val route: String, val icon: Int, val label: String) {
    object Tasks : Screen("home", R.drawable.event_list_24px, "Tasks")
    object Completed : Screen("completed", R.drawable.done_all_24px, "Completed")
    object Settings : Screen("settings", R.drawable.settings_24px, "Settings")
}

@Composable
fun TasksScreen(viewModel: TasksViewModel = hiltViewModel()) {

}