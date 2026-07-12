package com.example.stella.ui.navigation

sealed class Screen(val route: String) {
    object Workout : Screen("workout")
    object RecordWorkout : Screen("record_workout")
    object Academics : Screen("academics")
    object Finance : Screen("finance")
}
