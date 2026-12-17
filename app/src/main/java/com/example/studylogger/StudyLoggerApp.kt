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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.navigation.NavType
import androidx.navigation.navArgument
enum class StudyScreen(val title: String) {
    Home(title = "Study Log"),
    Detail(title="Session"),
    AddEdit(title = "New Session")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudyLoggerApp(viewModel: StudyViewModel = viewModel()) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val route = backStackEntry?.destination?.route ?: StudyScreen.Home.name
    val currentScreen = StudyScreen.valueOf(
       route.substringBefore("/"))


    val sessions by viewModel.sessions.collectAsState()

    val title = if (currentScreen == StudyScreen.AddEdit && viewModel.form.id != 0) {
        "Edit Session"
    } else {
        currentScreen.title
    }


    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(title) },
                navigationIcon = {
                    if(currentScreen != StudyScreen.Home) {
                        IconButton(onClick = {navController.navigateUp()}) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back"
                            )
                        }
                    }
                }
            )
        },
        floatingActionButton = {
            if (currentScreen ==StudyScreen.Home) {
            FloatingActionButton(onClick = {
                viewModel.startNewSession()
                navController.navigate(StudyScreen.AddEdit.name)
            }) {
                Icon(imageVector = Icons.Filled.Add, contentDescription= "Add Session")
            }
            }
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
                    onSessionClicked = { session ->
                        navController.navigate("${StudyScreen.Detail.name}/${session.id}")
                    }
                )
            }
            composable(
                route = "${StudyScreen.Detail.name}/{sessionId}",
                arguments = listOf(navArgument("sessionId") { type = NavType.IntType })
            ) { entry ->
                val sessionId = entry.arguments?.getInt("sessionId") ?: 0
                val session = sessions.find { it.id == sessionId }
                DetailScreen(
                    session = session,
                    onEditClicked = { s ->
                        viewModel.startEditing(s)
                        navController.navigate(StudyScreen.AddEdit.name)
                    },
                    onDeleteClicked = { s ->
                        viewModel.deleteSession(s)
                        navController.navigateUp()
                    }
                )
            }
            composable(route = StudyScreen.AddEdit.name) {
                AddEditScreen(
                    form = viewModel.form,
                    isFormValid = viewModel.isFormValid(),
                    onFormChange = { viewModel.updateForm(it) },
                    onAddPhotoClicked = { },
                            onCancelClicked = { navController.navigateUp() },
                    onSaveClicked = {
                        viewModel.saveSession()
                        navController.navigateUp()
                    }
                )
            }

        }
    }
}