package com.example.stella.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController

import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.stella.ui.theme.StellaTheme
import com.example.stella.ui.workout.RecordWorkoutScreen
import com.example.stella.ui.workout.WorkoutDashboard
import com.example.stella.ui.workout.WorkoutViewModel

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val items = listOf(
        Screen.Workout,
        Screen.Academics,
        Screen.Finance
    )

    Scaffold(
        bottomBar = {
            val navBackStackEntry by navController.currentBackStackEntryAsState()
            val currentDestination = navBackStackEntry?.destination
            val showBottomBar = items.any { it.route == currentDestination?.route }

            if (showBottomBar) {
                NavigationBar {
                    items.forEach { screen ->
                        NavigationBarItem(
                            icon = {
                                Icon(
                                    when (screen) {
                                        Screen.Workout -> Icons.Default.FitnessCenter
                                        Screen.Academics -> Icons.Default.School
                                        Screen.Finance -> Icons.Default.AccountBalanceWallet
                                        else -> Icons.Default.FitnessCenter
                                    },
                                    contentDescription = null
                                )
                            },
                            label = { Text(screen.route.replaceFirstChar { it.uppercase() }) },
                            selected = currentDestination?.hierarchy?.any { it.route == screen.route } == true,
                            onClick = {
                                navController.navigate(screen.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Workout.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.Workout.route) {
                val viewModel: WorkoutViewModel = hiltViewModel()
                WorkoutDashboard(
                    viewModel = viewModel,
                    onRecordWorkout = { navController.navigate(Screen.RecordWorkout.route) }
                )
            }
            composable(Screen.RecordWorkout.route) {
                val viewModel: WorkoutViewModel = hiltViewModel()
                RecordWorkoutScreen(
                    viewModel = viewModel,
                    onFinish = { navController.popBackStack() }
                )
            }
            composable(Screen.Academics.route) { PlaceholderScreen("Academics Tracker") }
            composable(Screen.Finance.route) { PlaceholderScreen("Finance Tracker") }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun AppNavigationPreview() {
    StellaTheme {
        AppNavigation()
    }
}

@Composable
fun PlaceholderScreen(name: String) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text(text = name)
    }
}
