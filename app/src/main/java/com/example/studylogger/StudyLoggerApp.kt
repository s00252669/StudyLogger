package com.example.studylogger

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController

enum class StudyScreen(val title: String) {
    Home(title = "Study Log")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudyLoggerApp(viewModel: StudyViewModel = viewModel()) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()

    val currentScreen = StudyScreen.valueOf(
        backStackEntry?.destination?.route ?: StudyScreen.Home.name
    )

    val sessions by viewModel.sessions.collectAsState()

    val title = currentScreen.title

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(title) }
            )
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = StudyScreen.Home.name,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(route = StudyScreen.Home.name) {
                HomeScreen(
                    sessions = sessions,
                    onSessionClicked = { } // the Detail screen comes in a later step
                )
            }
        }
    }
}