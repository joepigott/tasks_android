package com.example.taskscheduler

import android.app.Application
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarDefaults
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.taskscheduler.ui.theme.TaskSchedulerTheme
import dagger.hilt.android.AndroidEntryPoint
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class TaskSchedulerApplication : Application() {}

@Composable
fun AppNavHost(navController: NavHostController, bottomBarPadding: PaddingValues) {
    NavHost(navController, startDestination = Screen.Tasks.route) {
        composable(Screen.Tasks.route) { TasksScreen(bottomBarPadding = bottomBarPadding) }
        composable(Screen.Completed.route) { CompletedScreen(bottomBarPadding = bottomBarPadding) }
        composable(Screen.Settings.route) { SettingsScreen(bottomBarPadding = bottomBarPadding) }
    }
}

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TaskSchedulerTheme {
                val navController = rememberNavController()
                val screens = listOf(Screen.Tasks, Screen.Completed, Screen.Settings)

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    bottomBar = {
                        NavigationBar(
                            containerColor = NavigationBarDefaults.containerColor,
                            windowInsets = NavigationBarDefaults.windowInsets
                        ) {
                            val navBackStackEntry by navController.currentBackStackEntryAsState()
                            val currentRoute = navBackStackEntry?.destination?.route

                            screens.forEach { screen ->
                                NavigationBarItem(
                                    icon = { Icon(painterResource(screen.icon), contentDescription = screen.label) },
                                    selected = currentRoute == screen.route,
                                    onClick = {
                                        if (currentRoute != screen.route) {
                                            navController.navigate(screen.route) {
                                                launchSingleTop = true
                                                restoreState = true
                                            }
                                        }
                                    }
                                )
                            }
                        }
                    }
                )
                { innerPadding ->
                    AppNavHost(navController, innerPadding)
                }
            }
        }
    }
}